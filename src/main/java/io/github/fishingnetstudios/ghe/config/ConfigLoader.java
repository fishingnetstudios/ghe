package io.github.fishingnetstudios.ghe.config;

import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.Dictionary;
import io.github.fishingnetstudios.config.blueprint.ClassProperty;
import io.github.fishingnetstudios.config.blueprint.ClassSchema;
import io.github.fishingnetstudios.config.context.Context;
import io.github.fishingnetstudios.config.context.ElementScope;
import io.github.fishingnetstudios.config.context.PropertyScope;
import io.github.fishingnetstudios.config.context.Scope;
import io.github.fishingnetstudios.config.error.ContextException;
import io.github.fishingnetstudios.config.type.TypeResolver;
import io.github.fishingnetstudios.ghe.concurrent.Prepared;
import io.github.fishingnetstudios.ghe.config.internal.YamlNode;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import org.jetbrains.annotations.ApiStatus;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * Loads a fresh Config model and collects checks for the caller's Paper owner.
 * Configuration models and their scalar adapters must work on detached data.
 * Custom scalar adapters may be called during both input checking and Config mapping.
 * {@snippet :
 * ConfigLoader loader = new ConfigLoader(factory);
 * CompletableFuture<Settings> settings = loader.loadAsync(file, Settings.class, worker, owner);
 * }
 *
 * @since 0.1.0
 */
public final class ConfigLoader {
    private final ConfigFactory factory;
    private final YamlTreeValidator treeValidator;

    /**
     * Creates a loader using the factory's current schemas, adapters and naming policy.
     *
     * @since 0.1.0
     */
    public ConfigLoader(ConfigFactory factory) {
        this(checkNotNull(factory, "factory"), new YamlTreeValidator(factory, Map.of()));
    }

    private ConfigLoader(ConfigFactory factory, YamlTreeValidator treeValidator) {
        this.factory = factory;
        this.treeValidator = treeValidator;
    }

    /**
     * Returns a loader with the given validator for completed instances of the specified class.
     *
     * @since 0.1.0
     */
    public <T> ConfigLoader withValidator(Class<T> type, ModelValidator<? super T> validator) {
        return new ConfigLoader(factory, treeValidator.withValidator(
                checkNotNull(type, "type"), checkNotNull(validator, "validator")));
    }

    /**
     * Copies a bundled resource only when the destination is missing. The stream is closed before publication.
     * A competing creator wins. Call on an I/O worker and supply a fresh stream.
     *
     * @since 0.1.0
     */
    public static void copyDefault(Path file, Supplier<? extends InputStream> resource) {
        checkNotNull(file, "file");
        checkNotNull(resource, "resource");
        if (Files.exists(file)) {
            return;
        }
        try {
            Path directory = file.toAbsolutePath().getParent();
            Files.createDirectories(directory);
            Path temporary = Files.createTempFile(directory, ".ghe-", ".tmp");
            try {
                try (InputStream stream = resource.get()) {
                    if (stream == null) {
                        throw new IOException("bundled resource is missing");
                    }
                    Files.copy(stream, temporary, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
                try {
                    Files.move(temporary, file);
                } catch (FileAlreadyExistsException ignored) {
                    // Another creator installed the file while we were reading the resource.
                }
            } finally {
                Files.deleteIfExists(temporary);
            }
        } catch (IOException failure) {
            throw new ConfigException("ghe.config.default_copy", Map.of(), file, "",
                    "could not install bundled defaults: " + failure.getMessage(), failure);
        }
    }

    /**
     * Reads and validates synchronously. The caller must own any live checks and
     * account for blocking file I/O. Null YAML properties are treated as omissions.
     *
     * @since 0.1.0
     */
    public <T> T load(Path file, Class<T> type) {
        return prepare(file, type).validate();
    }

    /**
     * Loads on a worker and completes after the required checks on the supplied owner.
     *
     * @since 0.1.0
     */
    public <T> CompletableFuture<T> loadAsync(Path file, Class<T> type, Executor worker, Executor owner) {
        checkNotNull(file, "file");
        checkNotNull(type, "type");
        return Prepared.loadAsync(worker, owner, () -> prepare(file, type));
    }

    /**
     * Reads and validates detached data, leaving any live checks for the caller's owner.
     *
     * @since 0.1.0
     */
    public <T> Prepared<T> prepare(Path file, Class<T> type) {
        checkNotNull(type, "type");
        return prepare(YamlNode.read(checkNotNull(file, "file")), type);
    }

    @ApiStatus.Internal
    public <T> Prepared<T> prepare(YamlNode node, Class<T> type) {
        Prepared.Builder candidate = new Prepared.Builder();
        Context mapping = factory.getContextProvider().provideDenormalizationContext(factory);
        Map<Dictionary, YamlNode> sources = new IdentityHashMap<>();
        try {
            treeValidator.validateInput(node, type);
            T model = type.cast(factory.getDenormalizer().denormalize(mapping, node.simple(sources), type));
            if (model == null) {
                throw node.expected(type.getSimpleName(), null);
            }
            treeValidator.validateModel(node, model, type, candidate);
            return candidate.build(model);
        } catch (ConfigException failure) {
            throw failure;
        } catch (ContextException failure) {
            YamlNode origin = find(node, sources, failure.getContext());
            throw YamlTreeValidator.invalid(origin, failure);
        } catch (RuntimeException failure) {
            throw node.expected("a valid " + type.getSimpleName(), failure);
        }
    }

    @ApiStatus.Internal
    public YamlNode overlay(YamlNode base, YamlNode patch, Type type) {
        if (!base.isSection() || !patch.isSection()) {
            return patch;
        }
        Class<?> raw = YamlTreeValidator.raw(type);
        ClassSchema schema = treeValidator.isModel(raw) ? factory.getSchema(raw) : null;
        Map<String, YamlNode> result = new LinkedHashMap<>(base.section());
        Set<ClassProperty> supplied = new HashSet<>();
        for (Map.Entry<String, YamlNode> entry : patch.section().entrySet()) {
            String name = entry.getKey();
            ClassProperty property = schema == null ? null : schema.property(name);
            YamlNode old;
            Type childType;
            if (property == null) {
                old = result.get(name);
                childType = Map.class.isAssignableFrom(raw) ? YamlTreeValidator.argument(type, 1) : Object.class;
            } else {
                if (!supplied.add(property)) {
                    throw entry.getValue().expected("one spelling for " + property.name(), null);
                }
                old = ValidationContext.supplied(base, property);
                result.keySet().removeIf(existing -> schema.property(existing) == property);
                childType = TypeResolver.of(type).resolve(property.type());
            }
            result.put(name, old == null ? entry.getValue() : overlay(old, entry.getValue(), childType));
        }
        return patch.with(result);
    }

    private static YamlNode find(YamlNode root, Map<Dictionary, YamlNode> sources, Context context) {
        YamlNode node = root;
        for (Scope scope : context.getScopes()) {
            if (scope instanceof PropertyScope property) {
                YamlNode parent = sources.getOrDefault(property.getContainer(), node);
                String setting = property.getSetting().isEmpty() ? property.getProperty().name() : property.getSetting();
                node = parent.isSection() ? parent.section().getOrDefault(setting, parent.child(setting))
                        : parent.child(setting);
            } else if (scope instanceof ElementScope element && node.value() instanceof List<?>) {
                node = node.list().get(element.getIndex());
            }
        }
        return node;
    }
}

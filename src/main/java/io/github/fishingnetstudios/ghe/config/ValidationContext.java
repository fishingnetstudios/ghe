package io.github.fishingnetstudios.ghe.config;

import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.blueprint.ClassProperty;
import io.github.fishingnetstudios.config.blueprint.ClassSchema;
import io.github.fishingnetstudios.ghe.concurrent.Prepared;
import io.github.fishingnetstudios.ghe.config.internal.YamlNode;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * Provides the active schema's source locations and defers live checks.
 *
 * @since 0.1.0
 */
public final class ValidationContext {
    private final ConfigFactory factory;
    private final YamlNode node;
    private final ClassSchema schema;
    private final Prepared.Builder candidate;

    ValidationContext(ConfigFactory factory, YamlNode node, ClassSchema schema, Prepared.Builder candidate) {
        this.factory = factory;
        this.node = node;
        this.schema = schema;
        this.candidate = candidate;
    }

    /**
     * Returns whether the property was provided at this model's source path.
     *
     * @since 0.1.0
     */
    public boolean supplied(String field) {
        return source(field).value() != null;
    }

    /**
     * Reports a failed constraint using the supplied spelling of a Java field.
     *
     * @since 0.1.0
     */
    public ConfigException error(String field, String key, Map<String, String> arguments, String english) {
        return error(field, key, arguments, english, null);
    }

    /**
     * Reports a field failure while retaining the exception from the underlying API.
     *
     * @since 0.1.0
     */
    public ConfigException error(String field, String key, Map<String, String> arguments, String english,
                                 @Nullable Throwable cause) {
        YamlNode source = source(field);
        return new ConfigException(key, arguments, source.file(), source.path(), english, cause);
    }

    /**
     * Reports a failed constraint on a literal dictionary entry of the specified Java field.
     *
     * @since 0.1.0
     */
    public ConfigException entryError(String field, String entry, String key, Map<String, String> arguments,
                                      String english) {
        return entryError(field, entry, key, arguments, english, null);
    }

    /**
     * Reports a dictionary failure while retaining the exception from the underlying API.
     *
     * @since 0.1.0
     */
    public ConfigException entryError(String field, String entry, String key, Map<String, String> arguments,
                                      String english, @Nullable Throwable cause) {
        checkNotNull(entry, "entry");
        YamlNode map = source(field);
        YamlNode child = map.isSection() ? map.section().getOrDefault(entry, map.child(entry)) : map.child(entry);
        return new ConfigException(key, arguments, child.file(), child.path(), english, cause);
    }

    /**
     * Reports a constraint failure at a supplied list element using its original source path.
     *
     * @since 0.1.0
     */
    public ConfigException elementError(String field, int index, String key, Map<String, String> arguments,
                                        String english) {
        YamlNode element = source(field).list().get(index);
        return new ConfigException(key, arguments, element.file(), element.path(), english, null);
    }

    /**
     * Runs a read-only check on the owner before the candidate becomes available.
     *
     * @since 0.1.0
     */
    public void checkOnOwner(Runnable check) {
        candidate.checkOnOwner(check);
    }

    /**
     * Resolves the child context of a nested model using the same factory and source spelling.
     *
     * @since 0.1.0
     */
    public ValidationContext child(String field) {
        ClassProperty property = property(field);
        return new ValidationContext(factory, source(field), factory.getSchema(property.field().getType()), candidate);
    }

    private YamlNode source(String field) {
        ClassProperty property = property(field);
        YamlNode supplied = supplied(node, property);
        return supplied == null ? node.child(property.name()) : supplied;
    }

    private ClassProperty property(String field) {
        checkNotNull(field, "field");
        for (ClassProperty property : schema.properties()) {
            if (property.field().getName().equals(field)) {
                return property;
            }
        }
        throw new IllegalArgumentException("Unknown configuration field: " + field);
    }

    static @Nullable YamlNode supplied(YamlNode node, ClassProperty property) {
        if (node.isSection()) {
            for (Map.Entry<String, YamlNode> entry : node.section().entrySet()) {
                if (entry.getKey().equals(property.name()) || property.aliases().contains(entry.getKey())) {
                    return entry.getValue();
                }
            }
        }
        return null;
    }
}

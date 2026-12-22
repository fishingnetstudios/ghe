package io.github.fishingnetstudios.ghe.i18n;

import io.github.fishingnetstudios.ghe.concurrent.Prepared;
import io.github.fishingnetstudios.ghe.config.ConfigLoader;
import io.github.fishingnetstudios.ghe.config.internal.YamlNode;
import io.github.fishingnetstudios.ghe.text.TextTemplate;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

/**
 * Host-scoped localized values. Treat typed Config values as read-only. Dictionary
 * and list containers are immutable, and dictionary keys retain their exact spelling.
 * {@snippet :
 * Translations<Messages> messages = Translations.load(loader, Messages.class,
 *     defaults, Map.of(Locale.forLanguageTag("vi"), vietnamese));
 * TextTemplate template = messages.select(player.locale()).welcome();
 * }
 *
 * @since 0.1.0
 */
public final class Translations<T> {
    private final T defaults;
    private final Map<Locale, T> localized;

    private Translations(T defaults, Map<Locale, T> localized) {
        this.defaults = defaults;
        this.localized = Map.copyOf(localized);
    }

    /**
     * Selects by specific locale, language and then the default.
     *
     * @since 0.1.0
     */
    public T select(Locale locale) {
        Locale specific = normalized(checkNotNull(locale, "locale"));
        T value = localized.get(specific);
        return value != null ? value : localized.getOrDefault(language(specific), defaults);
    }

    /**
     * Loads and validates a typed catalog on the current owner, including blocking reads.
     *
     * @since 0.1.0
     */
    public static <T> Translations<T> load(ConfigLoader loader, Class<T> type,
                                           Path defaults, Map<Locale, Path> overrides) {
        return prepare(loader, type, defaults, overrides).validate();
    }

    /**
     * Loads a typed catalog on a worker and runs deferred checks on the provided owner.
     *
     * @since 0.1.0
     */
    public static <T> CompletableFuture<Translations<T>> loadAsync(ConfigLoader loader, Class<T> type,
            Path defaults, Map<Locale, Path> overrides, Executor worker, Executor owner) {
        checkNotNull(loader, "loader");
        checkNotNull(type, "type");
        checkNotNull(defaults, "defaults");
        Map<Locale, Path> files = files(overrides);
        return Prepared.loadAsync(worker, owner, () -> prepare(loader, type, defaults, files));
    }

    /**
     * Prepares every effective typed locale, including the independent default.
     *
     * @since 0.1.0
     */
    public static <T> Prepared<Translations<T>> prepare(ConfigLoader loader, Class<T> type,
                                                       Path defaults, Map<Locale, Path> overrides) {
        checkNotNull(loader, "loader");
        checkNotNull(type, "type");
        Map<Locale, Path> files = files(overrides);
        YamlNode base = YamlNode.read(checkNotNull(defaults, "defaults"));
        Prepared.Builder candidate = new Prepared.Builder();
        T defaultValue = candidate.include(loader.prepare(base, type));
        Map<Locale, T> variants = new LinkedHashMap<>();
        Map<Locale, YamlNode> layers = new LinkedHashMap<>();
        for (Locale locale : ordered(files)) {
            Path file = files.get(locale);
            if (!Files.notExists(file)) {
                YamlNode inherited = layers.getOrDefault(language(locale), base);
                YamlNode merged = loader.overlay(inherited, YamlNode.read(file), type);
                variants.put(locale, candidate.include(loader.prepare(merged, type)));
                layers.put(locale, merged);
            }
        }
        return candidate.build(new Translations<>(defaultValue, variants));
    }

    /**
     * Loads a dynamic catalog with nested maps, lists and TextTemplate leaves.
     *
     * @since 0.1.0
     */
    public static Translations<Map<String, Object>> dictionary(Path defaults, Map<Locale, Path> overrides) {
        Map<Locale, Path> files = files(overrides);
        YamlNode base = YamlNode.read(checkNotNull(defaults, "defaults"));
        Map<String, Object> defaultValue = dictionary(base);
        Map<Locale, Map<String, Object>> variants = new LinkedHashMap<>();
        for (Locale locale : ordered(files)) {
            Path file = files.get(locale);
            if (!Files.notExists(file)) {
                Map<String, Object> inherited = variants.getOrDefault(language(locale), defaultValue);
                variants.put(locale, overlay(inherited, YamlNode.read(file)));
            }
        }
        return new Translations<>(defaultValue, variants);
    }

    /**
     * Loads a dynamic catalog with the supplied worker. The result contains detached data.
     *
     * @since 0.1.0
     */
    public static CompletableFuture<Translations<Map<String, Object>>> dictionaryAsync(
            Path defaults, Map<Locale, Path> overrides, Executor worker) {
        checkNotNull(defaults, "defaults");
        Map<Locale, Path> files = files(overrides);
        return Prepared.loadAsync(worker, Runnable::run, () -> new Prepared.Builder().build(dictionary(defaults, files)));
    }

    private static Map<Locale, Path> files(Map<Locale, Path> overrides) {
        checkNotNull(overrides, "overrides");
        Map<Locale, Path> files = new LinkedHashMap<>();
        overrides.forEach((locale, file) -> {
            Locale key = normalized(checkNotNull(locale, "locale"));
            checkArgument(!key.getLanguage().isEmpty(), "An override must specify a language");
            checkArgument(files.putIfAbsent(key, checkNotNull(file, "file")) == null,
                    "Duplicate locale %s", key);
        });
        return files;
    }

    private static List<Locale> ordered(Map<Locale, Path> files) {
        return files.keySet().stream().sorted(Comparator.comparing(Locale::toLanguageTag)).toList();
    }

    private static Locale language(Locale locale) {
        return Locale.of(locale.getLanguage());
    }

    private static Locale normalized(Locale locale) {
        return locale.stripExtensions();
    }

    private static Map<String, Object> dictionary(YamlNode node) {
        return overlay(Map.of(), node);
    }

    private static Map<String, Object> overlay(Map<String, Object> inherited, YamlNode patch) {
        Map<String, Object> values = new LinkedHashMap<>(inherited);
        patch.section().forEach((key, child) -> {
            Object prior = values.get(key);
            Object value;
            if (prior instanceof Map<?, ?> mapping) {
                @SuppressWarnings("unchecked")
                Map<String, Object> old = (Map<String, Object>) mapping;
                value = overlay(old, child);
            } else {
                value = dictionaryValue(child);
                if (prior instanceof List<?> && !(value instanceof List<?>)) {
                    throw child.expected("a list", null);
                }
                if (prior instanceof TextTemplate && !(value instanceof TextTemplate)) {
                    throw child.expected("a translation string", null);
                }
            }
            values.put(key, value);
        });
        return Collections.unmodifiableMap(values);
    }

    private static Object dictionaryValue(YamlNode node) {
        return switch (node.value()) {
            case String text -> new TextTemplate(text);
            case List<?> ignored -> node.list().stream().map(Translations::dictionaryValue).toList();
            case Map<?, ?> ignored -> dictionary(node);
            default -> throw node.expected("a translation string, list or mapping", null);
        };
    }
}

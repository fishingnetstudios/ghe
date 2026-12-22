package io.github.fishingnetstudios.ghe.config;

import java.nio.file.Path;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * A configuration failure with a stable translation key and an English fallback.
 *
 * @since 0.1.0
 */
public final class ConfigException extends RuntimeException {
    private final String key;
    private final Map<String, String> arguments;
    private final Path file;
    private final String propertyPath;

    /**
     * Creates a diagnostic and preserves its underlying cause when available.
     *
     * @since 0.1.0
     */
    public ConfigException(String key, Map<String, String> arguments, Path file, String propertyPath,
                           String english, @Nullable Throwable cause) {
        super(file + (propertyPath.isEmpty() ? "" : " → " + propertyPath) + ": " + english, cause);
        this.key = checkNotNull(key, "key");
        this.arguments = Map.copyOf(checkNotNull(arguments, "arguments"));
        this.file = checkNotNull(file, "file");
        this.propertyPath = propertyPath;
    }

    /**
     * Returns the stable translation key.
     *
     * @since 0.1.0
     */
    public String key() {
        return key;
    }

    /**
     * Returns immutable literal diagnostic arguments.
     *
     * @since 0.1.0
     */
    public Map<String, String> arguments() {
        return arguments;
    }

    /**
     * Returns the source file.
     *
     * @since 0.1.0
     */
    public Path file() {
        return file;
    }

    /**
     * Returns the source property path, or an empty string for a file-level failure.
     *
     * @since 0.1.0
     */
    public String propertyPath() {
        return propertyPath;
    }
}

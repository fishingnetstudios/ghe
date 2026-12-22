package io.github.fishingnetstudios.ghe.config;

/**
 * Checks a completed model, including defaults. Implementations used by concurrent loads must be thread-safe.
 *
 * @since 0.1.0
 */
@FunctionalInterface
public interface ModelValidator<T> {
    /**
     * Checks detached data and registers any required owner checks.
     *
     * @since 0.1.0
     */
    void validate(T value, ValidationContext context);
}

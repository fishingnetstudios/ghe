package io.github.fishingnetstudios.ghe.config.internal;

import io.github.fishingnetstudios.ghe.config.ValidationContext;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public interface GheModel {
    default void validate(ValidationContext context) {
    }
}

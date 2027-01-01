package io.github.fishingnetstudios.ghe.config.internal;

import java.util.Locale;
import org.jetbrains.annotations.ApiStatus;

/**
 * A Ghe schema family with one string discriminator declared on its instantiable base.
 * Each direct subclass is a registered Config shape.
 * @since 0.1.1
 */
@ApiStatus.Internal
public interface GheShape extends GheModel {
  static String token(String value) {
    return value.strip().toLowerCase(Locale.ROOT);
  }
}

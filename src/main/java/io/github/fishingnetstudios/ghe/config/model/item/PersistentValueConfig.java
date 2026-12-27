package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;

/**
 * One scalar or array under a persistent data key. Specify exactly one field.
 *
 * @since 0.1.0
 */
public final class PersistentValueConfig implements GheModel {
  @Describe({"Persistent BYTE value, for example 1.", "Requires Paper 1.21.4 or later."})
  @Optional
  private @Nullable Byte byteValue;

  @Describe({"Persistent SHORT value, for example 20.", "Requires Paper 1.21.4 or later."})
  @Optional
  private @Nullable Short shortValue;

  @Describe({"Persistent INTEGER value, for example 42.", "Requires Paper 1.21.4 or later."})
  @Optional
  private @Nullable Integer integer;

  @Describe({"Persistent LONG value, for example 1000.", "Requires Paper 1.21.4 or later."})
  @Optional
  private @Nullable Long longValue;

  @Describe({"Persistent FLOAT value, for example 1.25.", "Requires Paper 1.21.4 or later."})
  @Optional
  private @Nullable Float floatValue;

  @Describe({"Persistent DOUBLE value, for example 2.5.", "Requires Paper 1.21.4 or later."})
  @Optional
  private @Nullable Double doubleValue;

  @Describe({"Persistent BOOLEAN value, for example true.", "Requires Paper 1.21.4 or later."})
  @Optional
  private @Nullable Boolean booleanValue;

  @Describe({"Persistent STRING value, for example spawn.", "Requires Paper 1.21.4 or later."})
  @Optional
  private @Nullable String string;

  @Describe({"Persistent BYTE_ARRAY value, for example [1, 2].", "Requires Paper 1.21.4 or later."})
  @Optional
  private @Nullable byte[] bytes;

  @Describe({
    "Persistent INTEGER_ARRAY value, for example [10, 20].",
    "Requires Paper 1.21.4 or later."
  })
  @Optional
  private @Nullable int[] integers;

  @Describe({
    "Persistent LONG_ARRAY value, for example [10, 20].",
    "Requires Paper 1.21.4 or later."
  })
  @Optional
  private @Nullable long[] longs;

  private PersistentValueConfig() {}

  @Override
  public void validate(ValidationContext context) {
    if (Stream.of(
                byteValue,
                shortValue,
                integer,
                longValue,
                floatValue,
                doubleValue,
                booleanValue,
                string,
                bytes,
                integers,
                longs)
            .filter(Objects::nonNull)
            .count()
        != 1) {
      throw context.error(
          "string",
          "ghe.config.item.persistent_value",
          Map.of(),
          "expected exactly one persistent value type for this key.");
    }
  }

  /**
   * Returns the validated scalar or a detached copy of its array.
   * @since 0.1.0
   */
  public Object value() {
    if (bytes != null) return bytes.clone();
    if (integers != null) return integers.clone();
    if (longs != null) return longs.clone();
    return Stream.of(
            byteValue,
            shortValue,
            integer,
            longValue,
            floatValue,
            doubleValue,
            booleanValue,
            string)
        .filter(Objects::nonNull)
        .findFirst()
        .orElseThrow();
  }

  void write(PersistentDataContainer container, NamespacedKey key) {
    if (byteValue != null) {
      container.set(key, PersistentDataType.BYTE, byteValue);
    } else if (shortValue != null) {
      container.set(key, PersistentDataType.SHORT, shortValue);
    } else if (integer != null) {
      container.set(key, PersistentDataType.INTEGER, integer);
    } else if (longValue != null) {
      container.set(key, PersistentDataType.LONG, longValue);
    } else if (floatValue != null) {
      container.set(key, PersistentDataType.FLOAT, floatValue);
    } else if (doubleValue != null) {
      container.set(key, PersistentDataType.DOUBLE, doubleValue);
    } else if (booleanValue != null) {
      container.set(key, PersistentDataType.BOOLEAN, booleanValue);
    } else if (string != null) {
      container.set(key, PersistentDataType.STRING, string);
    } else if (bytes != null) {
      container.set(key, PersistentDataType.BYTE_ARRAY, bytes.clone());
    } else if (integers != null) {
      container.set(key, PersistentDataType.INTEGER_ARRAY, integers.clone());
    } else if (longs != null) {
      container.set(key, PersistentDataType.LONG_ARRAY, longs.clone());
    }
  }
}

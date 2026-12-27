package io.github.fishingnetstudios.ghe.interaction.menu;

import java.util.LinkedHashMap;
import java.util.Map;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.Nullable;
import static com.google.common.base.Preconditions.*;

/** Detached menu or component values. Array values are copied in both directions.
 * @since 0.1.0
 */
public final class Metadata {
    public static final Metadata EMPTY = new Metadata(Map.of());
    private final Map<NamespacedKey, Object> values = new LinkedHashMap<>();

    public Metadata(Map<NamespacedKey, ?> source) {
        checkNotNull(source, "source").forEach((key, value) ->
                values.put(checkNotNull(key, "key"), copy(checkNotNull(value, "value"))));
    }

    public <T> @Nullable T get(NamespacedKey key, Class<T> type) {
        Object value = values.get(checkNotNull(key, "key"));
        return checkNotNull(type, "type").cast(value == null ? null : copy(value));
    }

    private static Object copy(Object value) {
        return switch (value) {
            case byte[] bytes -> bytes.clone();
            case int[] integers -> integers.clone();
            case long[] longs -> longs.clone();
            case String s -> s;
            case Boolean b -> b;
            case Byte b -> b;
            case Short s -> s;
            case Integer i -> i;
            case Long l -> l;
            case Float f when Float.isFinite(f) -> f;
            case Double d when Double.isFinite(d) -> d;
            default -> throw new IllegalArgumentException("Expected finite scalar or byte/int/long array");
        };
    }
}

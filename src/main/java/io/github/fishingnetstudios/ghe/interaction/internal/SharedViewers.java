package io.github.fishingnetstudios.ghe.interaction.internal;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Main-thread reservations scoped to the standalone plugin's class loader. */
public final class SharedViewers {
  private static final Map<UUID, Object> viewers = new HashMap<>();
  private static boolean enabled;

  private SharedViewers() {}

  public static void enable() {
    enabled = true;
  }

  public static void disable() {
    enabled = false;
    viewers.clear();
  }

  public static boolean claim(UUID id, Object queue) {
    if (!enabled) return true;
    Object current = viewers.putIfAbsent(id, queue);
    return current == null || current == queue;
  }

  public static boolean occupied(UUID id) {
    return enabled && viewers.containsKey(id);
  }

  public static void release(UUID id, Object queue) {
    viewers.remove(id, queue);
  }
}

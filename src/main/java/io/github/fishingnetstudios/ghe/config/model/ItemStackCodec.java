package io.github.fishingnetstudios.ghe.config.model;

import static com.google.common.base.Preconditions.*;

import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;

/**
 * Captures detached YAML values for {@link ItemStackConfig}. Works on the server owner.
 * @since 0.1.0
 */
public final class ItemStackCodec {
  private static final int LIMIT = 1024 * 1024;

  private ItemStackCodec() {}

  /**
   * Copies an item without taking ownership. Uses the structured component schema only
   * when rebuilding it preserves the exact stack. Otherwise stores Paper's complete snapshot.
   * {@snippet :
   * Map<String,Object> icon = ItemStackCodec.capture(player.getInventory().getItemInMainHand());
   * }
   * @return an immutable mapping for the host YAML writer
   * @throws IllegalArgumentException for an empty item or a snapshot larger than one MiB
   * @since 0.1.0
   */
  public static Map<String, Object> capture(ItemStack source) {
    ItemStack item = checkNotNull(source, "source").clone();
    checkArgument(!item.isEmpty(), "Expected a nonempty icon");
    String key = item.getType().getKey().asString();
    if (item.getAmount() <= item.getMaxStackSize()) {
      try {
        // Treat the server's command syntax only as a candidate. Never persist it unchecked.
        Map<NamespacedKey, String> components = parse(item.getItemMeta().getAsComponentString());
        ItemStack rebuilt = new ItemStack(item.getType());
        ItemComponents.apply(rebuilt, item.getType().getKey(), components, null);
        rebuilt.setAmount(item.getAmount());
        if (item.equals(rebuilt)) {
          Map<String, Object> fields = new LinkedHashMap<>();
          fields.put("material", key);
          if (item.getAmount() != 1) fields.put("amount", item.getAmount());
          if (!components.isEmpty()) {
            Map<String, String> values = new LinkedHashMap<>();
            components.forEach((name, value) -> values.put(name.asString(), value));
            fields.put("components", Map.copyOf(values));
          }
          return Map.copyOf(fields);
        }
      } catch (IllegalArgumentException | IllegalStateException unsupported) {
        // The server cannot express this patch using the structured schema.
      }
    }
    byte[] bytes = item.serializeAsBytes();
    checkArgument(bytes.length <= LIMIT, "Item snapshot exceeds one MiB");
    checkState(item.equals(restore(bytes)), "Paper could not round-trip %s", key);
    return Map.of("serialized", Base64.getEncoder().encodeToString(bytes));
  }

  static Map<NamespacedKey, String> parse(String patch) {
    if (patch.isEmpty() || patch.equals("[]")) return Map.of();
    checkArgument(patch.startsWith("[") && patch.endsWith("]"), "Invalid component patch");
    Map<NamespacedKey, String> result = new LinkedHashMap<>();
    int start = 1, depth = 0;
    char quote = 0;
    for (int i = 1; i < patch.length(); i++) {
      char c = patch.charAt(i);
      if (quote != 0) {
        if (c == '\\') i++;
        else if (c == quote) quote = 0;
      } else if (c == '"' || c == '\'') quote = c;
      else if (c == '{' || c == '[' || c == '(') depth++;
      else if (depth == 0 && (c == ',' || i == patch.length() - 1)) {
        String part = patch.substring(start, i).strip();
        boolean remove = part.startsWith("!");
        int equals = part.indexOf('=');
        checkArgument(remove || equals > 0, "Expected a component assignment");
        String name = remove ? part.substring(1) : part.substring(0, equals);
        String value = remove ? "@remove" : part.substring(equals + 1);
        NamespacedKey key = NamespacedKey.fromString(name);
        checkArgument(
            key != null
                && ItemComponents.singleValue(value)
                && result.putIfAbsent(key, value) == null,
            "Invalid component %s",
            name);
        start = i + 1;
      } else if (c == '}' || c == ']' || c == ')') depth--;
    }
    checkArgument(start == patch.length(), "Incomplete component patch");
    return result;
  }

  static byte[] decode(String data) {
    checkArgument(
        data != null && !data.isBlank() && data.length() <= 4 * ((LIMIT + 2) / 3),
        "Expected Base64 data up to one MiB");
    byte[] bytes = Base64.getDecoder().decode(data);
    checkArgument(bytes.length <= LIMIT, "Snapshot exceeds one MiB");
    return bytes;
  }

  static ItemStack restore(byte[] bytes) {
    ItemStack item = ItemStack.deserializeBytes(bytes);
    checkArgument(!item.isEmpty(), "Empty item snapshot");
    return item;
  }
}

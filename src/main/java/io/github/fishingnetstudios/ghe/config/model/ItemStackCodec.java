package io.github.fishingnetstudios.ghe.config.model;

import static com.google.common.base.Preconditions.*;

import io.github.fishingnetstudios.ghe.text.TextTemplate;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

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
        Map<String, Object> fields = new LinkedHashMap<>();
        ItemMeta meta = item.getItemMeta();
        Map<NamespacedKey, String> components =
            new LinkedHashMap<>(parse(meta.getAsComponentString()));
        ItemStack rebuilt = new ItemStack(item.getType());
        ItemMeta target = rebuilt.getItemMeta();
        // Old command syntax can round-trip on its source server but change meaning on
        // upgrade. In particular 1.21.4 stores JSON-in-SNBT for component text.
        Component name = meta.displayName();
        if (name != null) {
          String text = template(name);
          fields.put("name", text);
          target.displayName(new TextTemplate(text).render());
          components.remove(NamespacedKey.minecraft("custom_name"));
        }
        List<Component> lore = meta.lore();
        if (lore != null && !lore.isEmpty()) {
          List<String> lines = lore.stream().map(ItemStackCodec::template).toList();
          fields.put("lore", lines);
          target.lore(lines.stream().map(line -> new TextTemplate(line).render()).toList());
          components.remove(NamespacedKey.minecraft("lore"));
        }
        if (meta.hasEnchants()) {
          Map<String, Integer> levels = new LinkedHashMap<>();
          meta.getEnchants()
              .forEach((enchantment, level) -> {
                checkArgument(
                    level >= enchantment.getStartLevel()
                        && level <= enchantment.getMaxLevel()
                        && enchantment.canEnchantItem(rebuilt),
                    "Nonstandard enchantment");
                levels.put(enchantment.getKey().asString(), level);
                target.addEnchant(enchantment, level, false);
              });
          fields.put("enchantments", Map.copyOf(levels));
          components.remove(NamespacedKey.minecraft("enchantments"));
        }
        checkState(rebuilt.setItemMeta(target), "Cannot apply captured metadata");
        // Nested stacks and version-dependent payloads need Paper's DataVersion migration.
        checkArgument(
            components.keySet().stream().allMatch(ItemStackCodec::portable),
            "Version-dependent component");
        ItemComponents.apply(rebuilt, item.getType().getKey(), components, null);
        rebuilt.setAmount(item.getAmount());
        if (item.equals(rebuilt)) {
          fields.put("material", key);
          if (item.getAmount() != 1) fields.put("amount", item.getAmount());
          if (!components.isEmpty()) {
            Map<String, String> values = new LinkedHashMap<>();
            components.forEach((component, value) -> values.put(component.asString(), value));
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

  static String template(Component value) {
    if (value instanceof TextComponent text
        && value.children().isEmpty()
        && value.style().isEmpty()) {
      return text.content().replace("\\", "\\\\").replace("<", "\\<");
    }
    String source = MiniMessage.miniMessage().serialize(value);
    checkArgument(
        !MiniMessage.miniMessage().stripTags(source).contains("<"), "Literal tag in styled text");
    return source;
  }

  private static boolean portable(NamespacedKey key) {
    return switch (key.asString()) {
      case "minecraft:damage",
          "minecraft:max_damage",
          "minecraft:max_stack_size",
          "minecraft:enchantment_glint_override",
          "minecraft:rarity",
          "minecraft:repair_cost",
          "minecraft:custom_data",
          "minecraft:item_model" ->
          true;
      default -> false;
    };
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

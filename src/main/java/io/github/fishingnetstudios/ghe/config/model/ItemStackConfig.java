package io.github.fishingnetstudios.ghe.config.model;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ModelChecks;
import io.github.fishingnetstudios.ghe.config.model.item.ItemMetaConfig;
import io.github.fishingnetstudios.ghe.text.TextTemplate;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.registry.RegistryKey;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.Nullable;

/**
 * A detached item definition that renders a fresh stack for each use.
 *
 * @since 0.1.0
 */
public final class ItemStackConfig implements GheModel {
  @Describe({
    "Item material key, for example minecraft:compass.",
    "Requires Paper 1.21.4 or later."
  })
  @Optional
  private NamespacedKey material;

  @Describe(
      "Complete Base64 Paper item snapshot. Mutually exclusive with all structured properties.")
  @Optional
  private @Nullable String serialized;

  @Describe({
    "Stack size up to the configured limit (default 1).",
    "Requires Paper 1.21.4 or later."
  })
  @Optional
  private int amount = 1;

  @Describe({"Optional MiniMessage display name.", "Requires Paper 1.21.4 or later."})
  @Optional
  private @Nullable TextTemplate name;

  @Describe({"MiniMessage lore lines (default empty).", "Requires Paper 1.21.4 or later."})
  @Optional
  private List<TextTemplate> lore = List.of();

  @Describe({"Enchantment keys and levels (default empty).", "Requires Paper 1.21.4 or later."})
  @Optional
  private Map<NamespacedKey, Integer> enchantments = Map.of();

  @Describe({
    "Typed metadata edits, for example {glint: true}. Omitted settings preserve material defaults.",
    "Requires Paper 1.21.4 or later."
  })
  @Optional
  private @Nullable ItemMetaConfig meta;

  @Describe({
    "Map each component key to the SNBT value after '=' in a Minecraft /give assignment. Quote it"
        + " as a YAML string.",
    "Preserve SNBT quotes and escapes, for example minecraft:custom_data: '{message:\"Hello ="
        + " world\"}'.",
    "Ghe also accepts '@remove' to suppress a component or '@reset' to restore the material"
        + " default.",
    "Requires Paper 1.21.4 or later. Each component key and value must be supported by the running"
        + " server."
  })
  @Optional
  private Map<NamespacedKey, String> components = Map.of();

  private ItemStackConfig() {}

  @Override
  public void validate(ValidationContext context) {
    if (context.supplied("serialized")) {
      if (List.of("material", "amount", "name", "lore", "enchantments", "meta", "components")
          .stream()
          .anyMatch(context::supplied)) {
        throw context.error(
            "serialized",
            "ghe.item.mixed",
            Map.of(),
            "expected either serialized or structured item fields.");
      }
      try {
        byte[] bytes = ItemStackCodec.decode(serialized);
        context.checkOnOwner(() -> {
          try {
            ItemStackCodec.restore(bytes);
          } catch (RuntimeException failure) {
            throw context.error(
                "serialized",
                "ghe.item.invalid",
                Map.of(),
                "expected a valid Paper item snapshot.",
                failure);
          }
        });
      } catch (IllegalArgumentException failure) {
        throw context.error(
            "serialized",
            "ghe.item.invalid",
            Map.of(),
            "expected a bounded Base64 item snapshot.",
            failure);
      }
      return;
    }
    if (material == null)
      throw context.error("material", "ghe.item.missing", Map.of(), "expected an item material.");
    if (amount <= 0) {
      throw context.error(
          "amount",
          "ghe.config.item.amount_positive",
          Map.of("actual", Integer.toString(amount)),
          "expected at least one item, got " + amount + ".");
    }
    components.forEach((key, value) -> {
      boolean conflict =
          switch (key.asString()) {
            case "minecraft:custom_name" -> name != null;
            case "minecraft:lore" -> context.supplied("lore");
            case "minecraft:enchantments" -> context.supplied("enchantments");
            default -> meta != null && meta.writes(key.asString());
          };
      if (conflict || !ItemComponents.singleValue(value)) {
        throw context.entryError(
            "components",
            key.asString(),
            "ghe.config.item.component",
            Map.of("component", key.asString()),
            conflict
                ? "this component is already configured by an item property."
                : "expected one nonempty component value.");
      }
    });
    context.checkOnOwner(() -> {
      ItemType type = ModelChecks.lookup(RegistryKey.ITEM, material);
      if (type == null || material.asString().equals("minecraft:air")) {
        throw context.error(
            "material",
            "ghe.config.item.material",
            Map.of("key", material.asString()),
            "expected an item material other than air.");
      }
      ItemStack sample = type.createItemStack();
      for (Map.Entry<NamespacedKey, Integer> entry : enchantments.entrySet()) {
        NamespacedKey key = entry.getKey();
        int level = entry.getValue();
        Enchantment enchantment = ModelChecks.lookup(RegistryKey.ENCHANTMENT, key);
        if (enchantment == null) {
          throw context.entryError(
              "enchantments",
              key.asString(),
              "ghe.config.item.enchantment",
              Map.of("key", key.asString()),
              "unknown enchantment " + key + ".");
        }
        if (level < enchantment.getStartLevel()
            || level > enchantment.getMaxLevel()
            || !enchantment.canEnchantItem(sample)) {
          throw context.entryError(
              "enchantments",
              key.asString(),
              "ghe.config.item.enchantment_level",
              Map.of("key", key.asString()),
              "expected a supported level for this item and enchantment.");
        }
      }
      try {
        configure(sample, context, new TagResolver[0]);
      } catch (IllegalStateException | IllegalArgumentException invalid) {
        throw context.error(
            "meta",
            "ghe.config.item.metadata",
            Map.of("material", material.asString()),
            "cannot apply item metadata: " + invalid.getMessage(),
            invalid);
      }
      if (amount > sample.getMaxStackSize()) {
        throw amountError(context, sample.getMaxStackSize());
      }
    });
  }

  private RuntimeException amountError(ValidationContext context, int max) {
    return context.error(
        "amount",
        "ghe.config.item.amount_range",
        Map.of("actual", Integer.toString(amount), "min", "1", "max", Integer.toString(max)),
        "expected 1–" + max + " items, got " + amount + ".");
  }

  /**
   * Renders a fresh stack on the server owner. The caller may mutate it independently.
   * {@snippet :
   * ItemStack icon = definition.render(Placeholder.unparsed("warp", warpName));
   * }
   *
   * @since 0.1.0
   */
  public ItemStack render(TagResolver... placeholders) {
    checkNotNull(placeholders, "placeholders");
    for (TagResolver placeholder : placeholders) {
      checkNotNull(placeholder, "placeholder");
    }
    if (serialized != null) return ItemStackCodec.restore(ItemStackCodec.decode(serialized));
    ItemType type = ModelChecks.resolve(RegistryKey.ITEM, material);
    ItemStack item = type.createItemStack();
    configure(item, null, placeholders);
    checkState(amount <= item.getMaxStackSize(), "Stack size changed for %s", material);
    item.setAmount(amount);
    return item;
  }

  private void configure(
      ItemStack item, @Nullable ValidationContext context, TagResolver[] placeholders) {
    if (meta != null || name != null || !lore.isEmpty() || !enchantments.isEmpty()) {
      ItemMeta target = item.getItemMeta();
      checkState(target != null, "Item %s does not support metadata", material);
      if (name != null) {
        target.displayName(name.render(placeholders));
      }
      if (!lore.isEmpty()) {
        target.lore(lore.stream().map(line -> line.render(placeholders)).toList());
      }
      enchantments.forEach((key, level) ->
          target.addEnchant(ModelChecks.resolve(RegistryKey.ENCHANTMENT, key), level, false));
      if (meta != null) {
        meta.apply(item, target, placeholders, context == null ? null : context.child("meta"));
      }
      checkState(item.setItemMeta(target), "Could not apply metadata for %s", material);
    }
    if (meta != null) {
      meta.applyComponents(item, placeholders, context == null ? null : context.child("meta"));
    }
    ItemComponents.apply(item, material, components, context);
    Integer limit = item.getData(DataComponentTypes.MAX_DAMAGE);
    Integer damage = item.getData(DataComponentTypes.DAMAGE);
    checkState(limit == null || item.getMaxStackSize() == 1, "Damageable items cannot stack");
    checkState(
        damage == null || damage == 0 || (limit != null && damage <= limit),
        "Damage requires sufficient durability");
  }
}

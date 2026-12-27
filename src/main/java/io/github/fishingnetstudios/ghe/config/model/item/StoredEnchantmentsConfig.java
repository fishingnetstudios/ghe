package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ModelChecks;
import io.papermc.paper.registry.RegistryKey;
import java.util.Map;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;

/**
 * Enchantments stored in an enchanted book.
 *
 * @since 0.1.0
 */
public final class StoredEnchantmentsConfig implements GheModel {
  @Describe({
    "Enchantment keys and legal levels, for example {minecraft:sharpness: 3}.",
    "Requires Paper 1.21.4 or later."
  })
  @Validate("not-null")
  private Map<NamespacedKey, Integer> levels;

  private StoredEnchantmentsConfig() {}

  @Override
  public void validate(ValidationContext context) {
    context.checkOnOwner(() ->
        levels.forEach((key, level) -> {
          Enchantment enchantment = ModelChecks.lookup(RegistryKey.ENCHANTMENT, key);
          if (enchantment == null
              || level < enchantment.getStartLevel()
              || level > enchantment.getMaxLevel()) {
            throw context.entryError(
                "levels",
                key.asString(),
                "ghe.config.item.stored_enchantment",
                Map.of("key", key.asString()),
                "expected a registered enchantment and a supported level.");
          }
        }));
  }

  void apply(EnchantmentStorageMeta target) {
    levels.forEach((key, level) ->
        target.addStoredEnchant(ModelChecks.resolve(RegistryKey.ENCHANTMENT, key), level, false));
  }
}

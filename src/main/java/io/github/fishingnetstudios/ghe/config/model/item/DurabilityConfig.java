package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import java.util.Map;
import org.bukkit.inventory.meta.Damageable;
import org.jetbrains.annotations.Nullable;

/**
 * Damage already taken and the maximum durability of a single item.
 *
 * @since 0.1.0
 */
public final class DurabilityConfig implements GheModel {
    @Describe({"Durability points already spent. Set 0 for a fresh item.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Integer damage;

    @Describe({
            "Maximum durability in points. Omit to preserve the material limit.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable Integer maxDamage;

    private DurabilityConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (maxDamage != null && maxDamage < 1) {
            throw context.error("maxDamage", "ghe.config.item.max_damage", Map.of(), "expected a positive durability limit.");
        }
        if (damage != null && (damage < 0 || maxDamage != null && damage > maxDamage)) {
            throw context.error("damage", "ghe.config.item.damage", Map.of(), "expected damage within the durability limit.");
        }
    }

    void apply(Damageable target) {
        if (maxDamage != null) {
            target.setMaxDamage(maxDamage);
        }
        if (damage != null) {
            target.setDamage(damage);
        }
    }
}

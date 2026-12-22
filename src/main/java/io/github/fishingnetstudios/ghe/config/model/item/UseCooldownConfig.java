package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import java.util.Map;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.UseCooldownComponent;
import org.jetbrains.annotations.Nullable;

/**
 * Delay reuse of an item or a group of items.
 *
 * @since 0.1.0
 */
public final class UseCooldownConfig implements GheModel {
    @Describe({"Positive duration in seconds, for example 1.5.", "Requires Paper 1.21.4 or later."})
    private float seconds;

    @Describe({
            "Shared cooldown key, for example warps:travel. Omit for the item default.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable NamespacedKey group;

    private UseCooldownConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (!Float.isFinite(seconds) || seconds <= 0) {
            throw context.error("seconds", "ghe.config.item.cooldown", Map.of(), "expected finite positive seconds.");
        }
    }

    void apply(ItemMeta target) {
        UseCooldownComponent cooldown = target.getUseCooldown();
        cooldown.setCooldownSeconds(seconds);
        if (group != null) {
            cooldown.setCooldownGroup(group);
        }
        target.setUseCooldown(cooldown);
    }
}

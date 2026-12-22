package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.model.FireworkEffectConfig;
import org.bukkit.inventory.meta.FireworkEffectMeta;

/**
 * Explosion pattern on a firework star.
 *
 * @since 0.1.0
 */
public final class FireworkStarConfig implements GheModel {
    @Describe({"Shape, colors, fade colors, trail and flicker.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private FireworkEffectConfig effect;

    private FireworkStarConfig() {
    }

    void apply(FireworkEffectMeta target) {
        target.setEffect(effect.create());
    }
}

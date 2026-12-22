package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import org.bukkit.DyeColor;
import org.bukkit.inventory.meta.ShieldMeta;

/**
 * Shield base dye. Use the banner section for pattern layers.
 *
 * @since 0.1.0
 */
public final class ShieldConfig implements GheModel {
    @Describe({"Background dye, for example red.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private DyeColor baseColor;

    private ShieldConfig() {
    }

    void apply(ShieldMeta target) {
        target.setBaseColor(baseColor);
    }
}

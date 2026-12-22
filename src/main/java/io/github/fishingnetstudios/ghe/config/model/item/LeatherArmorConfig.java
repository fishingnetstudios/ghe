package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import org.bukkit.Color;
import org.bukkit.inventory.meta.LeatherArmorMeta;

/**
 * Dye for leather and colorable armor, including horse armor.
 *
 * @since 0.1.0
 */
public final class LeatherArmorConfig implements GheModel {
    @Describe({"RGB dye, for example '#804020'.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private Color color;

    private LeatherArmorConfig() {
    }

    void apply(LeatherArmorMeta target) {
        target.setColor(color);
    }
}

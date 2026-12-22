package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import org.bukkit.DyeColor;
import org.bukkit.block.banner.Pattern;
import org.bukkit.entity.TropicalFish;
import org.bukkit.inventory.meta.TropicalFishBucketMeta;

/**
 * Tropical fish species and dyes.
 *
 * @since 0.1.0
 */
public final class TropicalFishBucketConfig implements GheModel {
    @Describe({"Fish pattern, for example kob.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private TropicalFish.Pattern pattern;

    @Describe({"Body dye, for example orange.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private DyeColor bodyColor;

    @Describe({"Marking dye, for example white.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private DyeColor patternColor;

    private TropicalFishBucketConfig() {
    }

    void apply(TropicalFishBucketMeta target) {
        target.setPattern(pattern);
        target.setBodyColor(bodyColor);
        target.setPatternColor(patternColor);
    }
}

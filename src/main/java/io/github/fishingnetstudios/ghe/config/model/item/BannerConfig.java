package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import java.util.List;
import org.bukkit.inventory.meta.BannerMeta;

/**
 * Banner layers, in drawing order. Also applies to shields.
 *
 * @since 0.1.0
 */
public final class BannerConfig implements GheModel {
    @Describe({"Ordered patterns. Use [] to clear the layers.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private List<BannerLayerConfig> patterns;

    private BannerConfig() {
    }

    void apply(BannerMeta target) {
        target.setPatterns(patterns.stream().map(BannerLayerConfig::create).toList());
    }
}

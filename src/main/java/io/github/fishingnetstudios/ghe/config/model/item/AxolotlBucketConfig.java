package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import org.bukkit.entity.Axolotl;
import org.bukkit.inventory.meta.AxolotlBucketMeta;

/**
 * Axolotl variant stored in a bucket.
 *
 * @since 0.1.0
 */
public final class AxolotlBucketConfig implements GheModel {
    @Describe({"Axolotl color variant, for example lucy or blue.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private Axolotl.Variant variant;

    private AxolotlBucketConfig() {
    }

    void apply(AxolotlBucketMeta target) {
        target.setVariant(variant);
    }
}

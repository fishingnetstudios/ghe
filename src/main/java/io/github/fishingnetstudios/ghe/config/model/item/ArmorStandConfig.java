package io.github.fishingnetstudios.ghe.config.model.item;

import com.destroystokyo.paper.inventory.meta.ArmorStandMeta;
import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import org.jetbrains.annotations.Nullable;

/**
 * Armor stand display options. Omitted flags preserve the defaults.
 *
 * @since 0.1.0
 */
public final class ArmorStandConfig implements GheModel {
    @Describe({"Hide the stand but keep its equipment visible.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean invisible;

    @Describe({"Remove the stone base.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean noBasePlate;

    @Describe({"Display both arms.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean showArms;

    @Describe({"Use the small stand model.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean small;

    @Describe({"Use the marker hitbox.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean marker;

    private ArmorStandConfig() {
    }

    void apply(ArmorStandMeta target) {
        if (invisible != null) {
            target.setInvisible(invisible);
        }
        if (noBasePlate != null) {
            target.setNoBasePlate(noBasePlate);
        }
        if (showArms != null) {
            target.setShowArms(showArms);
        }
        if (small != null) {
            target.setSmall(small);
        }
        if (marker != null) {
            target.setMarker(marker);
        }
    }
}

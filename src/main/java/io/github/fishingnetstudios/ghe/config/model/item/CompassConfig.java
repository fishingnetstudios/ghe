package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.model.LocationConfig;
import org.bukkit.inventory.meta.CompassMeta;
import org.jetbrains.annotations.Nullable;

/**
 * Lodestone compass target and tracking behavior.
 *
 * @since 0.1.0
 */
public final class CompassConfig implements GheModel {
    @Describe({"World key and block coordinates. The world must be loaded.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private LocationConfig lodestone;

    @Describe({
            "Check that a lodestone still exists. Set false for a virtual destination.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable Boolean tracked;

    private CompassConfig() {
    }

    void apply(CompassMeta target) {
        target.setLodestone(lodestone.resolve());
        if (tracked != null) {
            target.setLodestoneTracked(tracked);
        }
    }
}

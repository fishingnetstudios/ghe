package io.github.fishingnetstudios.ghe.config.model;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import java.util.Map;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

/**
 * Ordered minimum and maximum vectors.
 *
 * @since 0.1.0
 */
public final class BoundingBoxConfig implements GheModel {
    @Describe("Minimum corner.")
    @Validate("not-null")
    private VectorConfig min;

    @Describe("Maximum corner.")
    @Validate("not-null")
    private VectorConfig max;

    private BoundingBoxConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        Vector low = min.create();
        Vector high = max.create();
        if (low.getX() > high.getX() || low.getY() > high.getY() || low.getZ() > high.getZ()) {
            throw context.error("max", "ghe.config.bounds_order", Map.of(),
                    "every maximum coordinate must be at least its minimum.");
        }
    }

    /**
     * Creates a fresh mutable bounding box.
     *
     * @since 0.1.0
     */
    public BoundingBox create() {
        return BoundingBox.of(min.create(), max.create());
    }
}

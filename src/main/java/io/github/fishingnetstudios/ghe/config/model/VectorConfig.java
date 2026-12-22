package io.github.fishingnetstudios.ghe.config.model;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import org.bukkit.util.Vector;

/**
 * Three finite coordinates for a detached vector.
 *
 * @since 0.1.0
 */
public final class VectorConfig implements GheModel {
    @Describe("Finite X coordinate.")
    private double x;

    @Describe("Finite Y coordinate.")
    private double y;

    @Describe("Finite Z coordinate.")
    private double z;

    private VectorConfig() {
    }

    /**
     * Creates a fresh mutable vector.
     *
     * @since 0.1.0
     */
    public Vector create() {
        return new Vector(x, y, z);
    }
}

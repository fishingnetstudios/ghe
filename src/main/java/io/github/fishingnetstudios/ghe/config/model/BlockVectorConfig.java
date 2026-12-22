package io.github.fishingnetstudios.ghe.config.model;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import org.bukkit.util.BlockVector;

/**
 * Three integer block coordinates.
 *
 * @since 0.1.0
 */
public final class BlockVectorConfig implements GheModel {
    @Describe("Integer X block coordinate.")
    private int x;

    @Describe("Integer Y block coordinate.")
    private int y;

    @Describe("Integer Z block coordinate.")
    private int z;

    private BlockVectorConfig() {
    }

    /**
     * Creates a fresh mutable block vector.
     *
     * @since 0.1.0
     */
    public BlockVector create() {
        return new BlockVector(x, y, z);
    }
}

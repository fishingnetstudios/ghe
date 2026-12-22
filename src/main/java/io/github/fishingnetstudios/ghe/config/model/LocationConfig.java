package io.github.fishingnetstudios.ghe.config.model;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;

import static com.google.common.base.Preconditions.checkState;

/**
 * A world key and coordinates resolved on demand.
 *
 * @since 0.1.0
 */
public final class LocationConfig implements GheModel {
    @Describe({"World key, for example minecraft:overworld.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private NamespacedKey world;

    @Describe({"Finite X coordinate.", "Requires Paper 1.21.4 or later."})
    private double x;

    @Describe({"Finite Y coordinate.", "Requires Paper 1.21.4 or later."})
    private double y;

    @Describe({"Finite Z coordinate.", "Requires Paper 1.21.4 or later."})
    private double z;

    @Describe({"Yaw in degrees (default 0).", "Requires Paper 1.21.4 or later."})
    @Optional
    private float yaw = 0;

    @Describe({"Pitch in degrees (default 0).", "Requires Paper 1.21.4 or later."})
    @Optional
    private float pitch = 0;

    private LocationConfig() {
    }

    /**
     * Creates a fresh location on the world owner. Fails if the world is unavailable.
     *
     * @since 0.1.0
     */
    public Location resolve() {
        World loaded = Bukkit.getWorld(world);
        checkState(loaded != null, "World %s is unavailable", world);
        return new Location(loaded, x, y, z, yaw, pitch);
    }
}

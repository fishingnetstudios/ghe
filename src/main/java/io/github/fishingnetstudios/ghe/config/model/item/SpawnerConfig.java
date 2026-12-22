package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import java.util.Map;
import org.bukkit.block.CreatureSpawner;
import org.jetbrains.annotations.Nullable;

/**
 * Settings applied to the unplaced spawner snapshot.
 *
 * @since 0.1.0
 */
public final class SpawnerConfig implements GheModel {
    @Describe({
            "Initial delay in ticks, for example 20. Use -1 for a random delay.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable Integer delay;

    @Describe({"Minimum delay between waves in ticks, for example 100.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Integer minSpawnDelay;

    @Describe({"Maximum delay in ticks, for example 400.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Integer maxSpawnDelay;

    @Describe({"Spawn attempts per wave, for example 3.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Integer spawnCount;

    @Describe({"Nearby mob limit, for example 6.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Integer maxNearbyEntities;

    @Describe({"Activation distance in blocks, for example 16.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Integer requiredPlayerRange;

    @Describe({"Horizontal spawn range in blocks, for example 4.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Integer spawnRange;

    private SpawnerConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        range(context, "delay", delay, -1);
        range(context, "minSpawnDelay", minSpawnDelay, 0);
        range(context, "maxSpawnDelay", maxSpawnDelay, 1);
        range(context, "spawnCount", spawnCount, 0);
        range(context, "maxNearbyEntities", maxNearbyEntities, 0);
        range(context, "requiredPlayerRange", requiredPlayerRange, 0);
        range(context, "spawnRange", spawnRange, 0);
        if (minSpawnDelay != null && maxSpawnDelay != null && minSpawnDelay > maxSpawnDelay) {
            throw context.error("maxSpawnDelay", "ghe.config.item.spawner_delay", Map.of(),
                    "maximum delay must be at least the minimum delay.");
        }
    }

    private static void range(ValidationContext context, String field, @Nullable Integer value, int minimum) {
        if (value != null && (value < minimum || value > Short.MAX_VALUE)) {
            throw context.error(field, "ghe.config.item.spawner_range", Map.of("minimum", Integer.toString(minimum)),
                    "expected a value from " + minimum + " to 32767.");
        }
    }

    void apply(CreatureSpawner state) {
        // Both setters check the other bound, so widen the existing range first when necessary.
        if (maxSpawnDelay != null && maxSpawnDelay > state.getMaxSpawnDelay()) {
            state.setMaxSpawnDelay(maxSpawnDelay);
        }
        if (minSpawnDelay != null) {
            state.setMinSpawnDelay(minSpawnDelay);
        }
        if (maxSpawnDelay != null && maxSpawnDelay != state.getMaxSpawnDelay()) {
            state.setMaxSpawnDelay(maxSpawnDelay);
        }
        if (delay != null) {
            state.setDelay(delay);
        }
        if (spawnCount != null) {
            state.setSpawnCount(spawnCount);
        }
        if (maxNearbyEntities != null) {
            state.setMaxNearbyEntities(maxNearbyEntities);
        }
        if (requiredPlayerRange != null) {
            state.setRequiredPlayerRange(requiredPlayerRange);
        }
        if (spawnRange != null) {
            state.setSpawnRange(spawnRange);
        }
    }
}

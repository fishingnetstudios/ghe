package io.github.fishingnetstudios.ghe.config.model;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import java.util.Map;
import org.bukkit.block.spawner.SpawnRule;

/**
 * Bounds for block and sky light.
 *
 * @since 0.1.0
 */
public final class SpawnRuleConfig implements GheModel {
    @Describe("Minimum block light from 0 to 15.")
    private int minBlockLight;

    @Describe("Maximum block light from 0 to 15.")
    private int maxBlockLight;

    @Describe("Minimum sky light from 0 to 15.")
    private int minSkyLight;

    @Describe("Maximum sky light from 0 to 15.")
    private int maxSkyLight;

    private SpawnRuleConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        checkLight(context, "minBlockLight", minBlockLight);
        checkLight(context, "maxBlockLight", maxBlockLight);
        checkLight(context, "minSkyLight", minSkyLight);
        checkLight(context, "maxSkyLight", maxSkyLight);
        checkOrder(context, "maxBlockLight", minBlockLight, maxBlockLight);
        checkOrder(context, "maxSkyLight", minSkyLight, maxSkyLight);
    }

    private static void checkLight(ValidationContext context, String field, int value) {
        if (value < 0 || value > 15) {
            throw context.error(field, "ghe.config.light_range", Map.of("actual", Integer.toString(value)),
                    "expected light from 0 to 15, got " + value + ".");
        }
    }

    private static void checkOrder(ValidationContext context, String field, int min, int max) {
        if (min > max) {
            throw context.error(field, "ghe.config.light_order", Map.of("min", Integer.toString(min)),
                    "maximum light must be at least " + min + ".");
        }
    }

    /**
     * Creates a fresh mutable spawn rule.
     *
     * @since 0.1.0
     */
    public SpawnRule create() {
        return new SpawnRule(minBlockLight, maxBlockLight, minSkyLight, maxSkyLight);
    }
}

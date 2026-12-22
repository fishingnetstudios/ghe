package io.github.fishingnetstudios.ghe.config.model;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import java.util.List;
import java.util.Map;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;

/**
 * A firework shape and color lists.
 *
 * @since 0.1.0
 */
public final class FireworkEffectConfig implements GheModel {
    @Describe({"Firework shape, for example ball.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private FireworkEffect.Type shape;

    @Describe({"At least one primary color, for example #FF9900.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private List<Color> colors;

    @Describe({"Fade colors (default empty).", "Requires Paper 1.21.4 or later."})
    @Optional
    private List<Color> fadeColors = List.of();

    @Describe({"Twinkle after the burst (default false).", "Requires Paper 1.21.4 or later."})
    @Optional
    private boolean flicker = false;

    @Describe({"Leave a trail (default false).", "Requires Paper 1.21.4 or later."})
    @Optional
    private boolean trail = false;

    private FireworkEffectConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (colors.isEmpty()) {
            throw context.error("colors", "ghe.config.firework_colors", Map.of(), "expected at least one primary color.");
        }
    }

    /**
     * Creates an immutable firework effect.
     *
     * @since 0.1.0
     */
    public FireworkEffect create() {
        return FireworkEffect.builder().with(shape).withColor(colors).withFade(fadeColors)
                .flicker(flicker).trail(trail).build();
    }
}

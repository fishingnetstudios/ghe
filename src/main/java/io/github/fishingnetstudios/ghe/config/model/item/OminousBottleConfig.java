package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import java.util.Map;
import org.bukkit.inventory.meta.OminousBottleMeta;

/**
 * Bad Omen strength on an ominous bottle.
 *
 * @since 0.1.0
 */
public final class OminousBottleConfig implements GheModel {
    @Describe({"Zero-based amplifier from 0 to 4.", "Requires Paper 1.21.4 or later."})
    private int amplifier;

    private OminousBottleConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (amplifier < 0 || amplifier > 4) {
            throw context.error("amplifier", "ghe.config.item.omen", Map.of(), "expected an amplifier from 0 to 4.");
        }
    }

    void apply(OminousBottleMeta target) {
        target.setAmplifier(amplifier);
    }
}

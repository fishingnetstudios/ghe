package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.model.FireworkEffectConfig;
import java.util.List;
import java.util.Map;
import org.bukkit.inventory.meta.FireworkMeta;
import org.jetbrains.annotations.Nullable;

/**
 * Rocket flight and explosions.
 *
 * @since 0.1.0
 */
public final class FireworkConfig implements GheModel {
    @Describe({"Flight power from 0 to 255, about half a second per level.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Integer power;

    @Describe({"Ordered explosions. Use [] for a rocket without explosions.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable List<FireworkEffectConfig> effects;

    private FireworkConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (power != null && (power < 0 || power > 255)) {
            throw context.error("power", "ghe.config.item.power", Map.of(), "expected power from 0 to 255.");
        }
        if (effects != null && effects.size() > 256) {
            throw context.error("effects", "ghe.config.item.explosions", Map.of(), "expected at most 256 explosions.");
        }
    }

    void apply(FireworkMeta target) {
        if (power != null) {
            target.setPower(power);
        }
        if (effects != null) {
            target.clearEffects();
            target.addEffects(effects.stream().map(FireworkEffectConfig::create).toList());
        }
    }
}

package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import java.util.List;
import org.bukkit.inventory.meta.SuspiciousStewMeta;

/**
 * Effects applied when the stew is eaten.
 *
 * @since 0.1.0
 */
public final class SuspiciousStewConfig implements GheModel {
    @Describe({
            "Ordered effect keys and durations. Use [] to remove all effects.",
            "Requires Paper 1.21.4 or later."
    })
    @Validate("not-null")
    private List<StewEffectConfig> effects;

    private SuspiciousStewConfig() {
    }

    void apply(SuspiciousStewMeta target) {
        target.clearCustomEffects();
        effects.forEach(effect -> target.addCustomEffect(effect.create(), true));
    }
}

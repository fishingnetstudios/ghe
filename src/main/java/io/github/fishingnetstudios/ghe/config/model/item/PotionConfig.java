package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ModelChecks;
import io.github.fishingnetstudios.ghe.config.model.PotionEffectConfig;
import io.papermc.paper.registry.RegistryKey;
import java.util.List;
import org.bukkit.Color;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.meta.PotionMeta;
import org.jetbrains.annotations.Nullable;

/**
 * Potion, tipped arrow or splash potion contents.
 *
 * @since 0.1.0
 */
public final class PotionConfig implements GheModel {
    @Describe({"Base potion type, for example minecraft:swiftness.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable NamespacedKey base;

    @Describe({"Custom potion RGB tint, for example '#00AAFF'.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Color color;

    @Describe({"Translation key suffix for the potion name.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable String customName;

    @Describe({
            "Custom effects. Later entries replace earlier effects of the same type.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable List<PotionEffectConfig> effects;

    private PotionConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (base != null) {
            context.checkOnOwner(() -> ModelChecks.registered(context, "base", RegistryKey.POTION, base));
        }
    }

    void apply(PotionMeta target) {
        if (base != null) {
            target.setBasePotionType(ModelChecks.resolve(RegistryKey.POTION, base));
        }
        if (color != null) {
            target.setColor(color);
        }
        if (customName != null) {
            target.setCustomPotionName(customName);
        }
        if (effects != null) {
            target.clearCustomEffects();
            effects.forEach(effect -> target.addCustomEffect(effect.resolve(), true));
        }
    }
}

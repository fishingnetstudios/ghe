package io.github.fishingnetstudios.ghe.config.model;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ModelChecks;
import io.papermc.paper.registry.RegistryKey;
import java.util.Map;
import org.bukkit.NamespacedKey;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/**
 * A potion effect with a registry key resolved on the server.
 *
 * @since 0.1.0
 */
public final class PotionEffectConfig implements GheModel {
    @Describe({"Potion effect key, for example minecraft:speed.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private NamespacedKey effect;

    @Describe({"Duration in ticks, or -1 for infinite.", "Requires Paper 1.21.4 or later."})
    private int duration;

    @Describe({"Zero-based amplifier from 0 to 255 (default 0).", "Requires Paper 1.21.4 or later."})
    @Optional
    private int amplifier = 0;

    @Describe({"Ambient effect flag (default false).", "Requires Paper 1.21.4 or later."})
    @Optional
    private boolean ambient = false;

    @Describe({"Show particles (default true).", "Requires Paper 1.21.4 or later."})
    @Optional
    private boolean particles = true;

    @Describe({"Show an icon (default true).", "Requires Paper 1.21.4 or later."})
    @Optional
    private boolean icon = true;

    private PotionEffectConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (duration != -1 && duration <= 0) {
            throw context.error("duration", "ghe.config.effect_duration", Map.of(),
                    "expected positive ticks or -1 for infinite duration.");
        }
        if (amplifier < 0 || amplifier > 255) {
            throw context.error("amplifier", "ghe.config.effect_amplifier", Map.of(),
                    "expected a zero-based amplifier from 0 to 255.");
        }
        context.checkOnOwner(() -> ModelChecks.registered(context, "effect", RegistryKey.MOB_EFFECT, effect));
    }

    /**
     * Resolves the current effect type and creates an effect on the server owner.
     *
     * @since 0.1.0
     */
    public PotionEffect resolve() {
        PotionEffectType type = ModelChecks.resolve(RegistryKey.MOB_EFFECT, effect);
        return new PotionEffect(type, duration, amplifier, ambient, particles, icon);
    }
}

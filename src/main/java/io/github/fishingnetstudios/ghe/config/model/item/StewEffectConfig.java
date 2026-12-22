package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ModelChecks;
import io.papermc.paper.potion.SuspiciousEffectEntry;
import io.papermc.paper.registry.RegistryKey;
import java.util.Map;
import org.bukkit.NamespacedKey;

/**
 * A stew effect has a duration and no amplifier.
 *
 * @since 0.1.0
 */
public final class StewEffectConfig implements GheModel {
    @Describe({"Effect key, for example minecraft:speed.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private NamespacedKey effect;

    @Describe({"Duration in ticks, or -1 for infinite.", "Requires Paper 1.21.4 or later."})
    private int duration;

    private StewEffectConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (duration != -1 && duration <= 0) {
            throw context.error("duration", "ghe.config.item.stew_duration", Map.of(), "expected positive ticks or -1.");
        }
        context.checkOnOwner(() -> ModelChecks.registered(context, "effect", RegistryKey.MOB_EFFECT, effect));
    }

    SuspiciousEffectEntry create() {
        return SuspiciousEffectEntry.create(ModelChecks.resolve(RegistryKey.MOB_EFFECT, effect), duration);
    }
}

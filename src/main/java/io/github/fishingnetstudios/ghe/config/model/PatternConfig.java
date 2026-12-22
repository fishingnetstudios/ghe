package io.github.fishingnetstudios.ghe.config.model;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ModelChecks;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.DyeColor;
import org.bukkit.NamespacedKey;
import org.bukkit.block.banner.Pattern;

/**
 * A single layer in an ordered banner pattern list.
 *
 * @since 0.1.0
 */
public final class PatternConfig implements GheModel {
    @Describe("Dye color, for example white.")
    @Validate("not-null")
    private DyeColor color;

    @Describe("Banner pattern key, for example minecraft:stripe_center.")
    @Validate("not-null")
    private NamespacedKey pattern;

    private PatternConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        context.checkOnOwner(() -> ModelChecks.registered(context, "pattern", RegistryKey.BANNER_PATTERN, pattern));
    }

    /**
     * Resolves a fresh banner pattern on the server owner.
     *
     * @since 0.1.0
     */
    public Pattern resolve() {
        return new Pattern(color, ModelChecks.resolve(RegistryKey.BANNER_PATTERN, pattern));
    }
}

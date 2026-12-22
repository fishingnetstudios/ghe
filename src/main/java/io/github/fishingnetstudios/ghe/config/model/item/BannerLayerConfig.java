package io.github.fishingnetstudios.ghe.config.model.item;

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
 * A single colored banner pattern.
 *
 * @since 0.1.0
 */
public final class BannerLayerConfig implements GheModel {
    @Describe({"Pattern registry key, for example minecraft:stripe_center.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private NamespacedKey pattern;

    @Describe({"Dye name, for example light_blue.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private DyeColor color;

    private BannerLayerConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        context.checkOnOwner(() -> ModelChecks.registered(context, "pattern", RegistryKey.BANNER_PATTERN, pattern));
    }

    Pattern create() {
        return new Pattern(color, ModelChecks.resolve(RegistryKey.BANNER_PATTERN, pattern));
    }
}

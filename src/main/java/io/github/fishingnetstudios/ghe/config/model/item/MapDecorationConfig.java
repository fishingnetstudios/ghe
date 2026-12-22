package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ModelChecks;
import io.papermc.paper.datacomponent.item.MapDecorations;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.NamespacedKey;

/**
 * One map marker with world coordinates and rotation.
 *
 * @since 0.1.0
 */
public final class MapDecorationConfig implements GheModel {
    @Describe({"Map decoration key, for example minecraft:red_marker.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private NamespacedKey type;

    @Describe({"World X coordinate in blocks, for example 12.5.", "Requires Paper 1.21.4 or later."})
    private double x;

    @Describe({"World Z coordinate in blocks, for example -42.", "Requires Paper 1.21.4 or later."})
    private double z;

    @Describe({"Rotation in degrees, for example 90. Defaults to 0.", "Requires Paper 1.21.4 or later."})
    @Optional
    private float rotation;

    private MapDecorationConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        context.checkOnOwner(() -> ModelChecks.registered(context, "type", RegistryKey.MAP_DECORATION_TYPE, type));
    }

    MapDecorations.DecorationEntry create() {
        return MapDecorations.decorationEntry(ModelChecks.resolve(RegistryKey.MAP_DECORATION_TYPE, type), x, z, rotation);
    }
}

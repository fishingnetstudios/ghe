package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ModelChecks;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.MapDecorations;
import io.papermc.paper.registry.RegistryKey;
import java.util.Map;
import org.bukkit.Color;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.MapMeta;
import org.jetbrains.annotations.Nullable;

import static com.google.common.base.Preconditions.checkState;

/**
 * Filled map settings. References an existing map without allocating one.
 *
 * @since 0.1.0
 */
public final class MapConfig implements GheModel {
    @Describe({"Nonnegative saved map ID, for example 5.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Integer id;

    @Describe({"Scale this map during crafting.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean scaling;

    @Describe({
            "Inventory tint such as '#2288AA'.",
            "Requires Paper 1.21.4 or later. Map tint was removed in Paper 26.3."
    })
    @Optional
    private @Nullable Color color;

    @Describe({
            "Marker IDs and positions, for example {home: {type: minecraft:red_marker, x: 8, z: 16}}.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable Map<String, MapDecorationConfig> decorations;

    private MapConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (id != null && id < 0) {
            throw context.error("id", "ghe.config.item.map_id", Map.of(), "expected a nonnegative map ID.");
        }
        if (color != null) {
            context.checkOnOwner(() -> ModelChecks.registered(context, "color", RegistryKey.DATA_COMPONENT_TYPE,
                    NamespacedKey.minecraft("map_color")));
        }
    }

    void applyDecorations(ItemStack stack) {
        if (decorations != null) {
            MapDecorations.Builder builder = MapDecorations.mapDecorations();
            decorations.forEach((id, marker) -> builder.put(id, marker.create()));
            stack.setData(DataComponentTypes.MAP_DECORATIONS, builder.build());
        }
    }

    void apply(MapMeta target) {
        if (id != null) {
            target.setMapId(id);
        }
        if (scaling != null) {
            target.setScaling(scaling);
        }
        if (color != null) {
            target.setColor(color);
            checkState(target.hasColor(), "Map colors are unsupported on this server");
        }
    }
}

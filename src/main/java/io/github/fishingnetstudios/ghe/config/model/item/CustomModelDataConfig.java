package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import java.util.List;
import java.util.Map;
import org.bukkit.Color;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.jetbrains.annotations.Nullable;

/**
 * Model selectors in resource pack index order.
 *
 * @since 0.1.0
 */
public final class CustomModelDataConfig implements GheModel {
    @Describe({"Numeric selectors, for example [42.0].", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable List<Float> floats;

    @Describe({"Boolean selectors, for example [true, false].", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable List<Boolean> flags;

    @Describe({"String selectors, for example [spawn].", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable List<String> strings;

    @Describe({"Tint selectors, for example ['#77AAFF'].", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable List<Color> colors;

    private CustomModelDataConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (floats != null && floats.stream().anyMatch(value -> !Float.isFinite(value))) {
            throw context.error("floats", "ghe.config.item.model_floats", Map.of(), "expected finite numbers.");
        }
    }

    void apply(ItemMeta target) {
        CustomModelDataComponent value = target.getCustomModelDataComponent();
        if (floats != null) {
            value.setFloats(floats);
        }
        if (flags != null) {
            value.setFlags(flags);
        }
        if (strings != null) {
            value.setStrings(strings);
        }
        if (colors != null) {
            value.setColors(colors);
        }
        target.setCustomModelDataComponent(value);
    }
}

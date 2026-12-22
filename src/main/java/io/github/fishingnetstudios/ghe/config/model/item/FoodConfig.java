package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import java.util.Map;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.FoodComponent;
import org.jetbrains.annotations.Nullable;

/**
 * Nutritional properties of a consumable.
 *
 * @since 0.1.0
 */
public final class FoodConfig implements GheModel {
    @Describe({"Hunger points restored, for example 4.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Integer nutrition;

    @Describe({"Saturation points restored, for example 2.4.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Float saturation;

    @Describe({"Allow consumption even when full.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean alwaysEdible;

    private FoodConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (nutrition != null && nutrition < 0) {
            throw context.error("nutrition", "ghe.config.item.nutrition", Map.of(), "expected nonnegative hunger.");
        }
        if (saturation != null && (!Float.isFinite(saturation) || saturation < 0)) {
            throw context.error("saturation", "ghe.config.item.saturation", Map.of(),
                    "expected finite nonnegative saturation.");
        }
    }

    void apply(ItemMeta target) {
        FoodComponent value = target.getFood();
        if (nutrition != null) {
            value.setNutrition(nutrition);
        }
        if (saturation != null) {
            value.setSaturation(saturation);
        }
        if (alwaysEdible != null) {
            value.setCanAlwaysEat(alwaysEdible);
        }
        target.setFood(value);
    }
}

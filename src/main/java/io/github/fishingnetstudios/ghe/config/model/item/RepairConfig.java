package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import java.util.Map;
import org.bukkit.inventory.meta.Repairable;

/**
 * Anvil prior work penalty.
 *
 * @since 0.1.0
 */
public final class RepairConfig implements GheModel {
    @Describe({
            "Nonnegative repair penalty in levels, for example 2. Set 0 to clear it.",
            "Requires Paper 1.21.4 or later."
    })
    private int cost;

    private RepairConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (cost < 0) {
            throw context.error("cost", "ghe.config.item.repair_cost", Map.of(), "expected a nonnegative repair cost.");
        }
    }

    void apply(Repairable target) {
        target.setRepairCost(cost);
    }
}

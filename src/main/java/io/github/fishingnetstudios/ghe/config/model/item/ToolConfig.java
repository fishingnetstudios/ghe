package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ItemComponentAccess;
import java.util.List;
import java.util.Map;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.ToolComponent;
import org.jetbrains.annotations.Nullable;

/**
 * Mining speed, wear and ordered tool rules.
 *
 * @since 0.1.0
 */
public final class ToolConfig implements GheModel {
    @Describe({"Nonnegative speed for unmatched blocks. Normal speed is 1.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Float defaultMiningSpeed;

    @Describe({"Durability cost per block. Set 0 to avoid wear.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Integer damagePerBlock;

    @Describe({"Replacement rules in priority order. Use [] to remove rules.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable List<ToolRuleConfig> rules;

    @Describe({"Allow breaking blocks in creative mode, for example false.", "Requires Paper 1.21.5 or later."})
    @Optional
    private @Nullable Boolean canDestroyBlocksInCreative;

    private ToolConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (canDestroyBlocksInCreative != null && !ItemComponentAccess.supportsCreative()) {
            throw context.error("canDestroyBlocksInCreative", "ghe.config.item.creative", Map.of(),
                    "creative block breaking is unavailable on this server.");
        }
        if (defaultMiningSpeed != null && (!Float.isFinite(defaultMiningSpeed) || defaultMiningSpeed < 0)) {
            throw context.error("defaultMiningSpeed", "ghe.config.item.speed", Map.of(), "expected finite nonnegative speed.");
        }
        if (damagePerBlock != null && damagePerBlock < 0) {
            throw context.error("damagePerBlock", "ghe.config.item.wear", Map.of(), "expected nonnegative durability cost.");
        }
    }

    void applyCreative(ItemStack stack) {
        if (canDestroyBlocksInCreative != null) {
            ItemComponentAccess.creative(stack, canDestroyBlocksInCreative);
        }
    }

    void apply(ItemMeta target) {
        ToolComponent tool = target.getTool();
        if (defaultMiningSpeed != null) {
            tool.setDefaultMiningSpeed(defaultMiningSpeed);
        }
        if (damagePerBlock != null) {
            tool.setDamagePerBlock(damagePerBlock);
        }
        if (rules != null) {
            tool.setRules(List.of());
            rules.forEach(rule -> rule.addTo(tool));
        }
        target.setTool(tool);
    }
}

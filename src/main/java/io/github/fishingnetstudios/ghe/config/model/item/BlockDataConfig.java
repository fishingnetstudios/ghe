package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import java.util.Map;
import java.util.StringJoiner;
import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockDataMeta;

import static com.google.common.base.Preconditions.checkState;

/**
 * Block properties checked against the item material.
 *
 * @since 0.1.0
 */
public final class BlockDataConfig implements GheModel {
    @Describe({
            "Literal block state names and quoted values, for example {facing: north, waterlogged: 'false'}.",
            "Requires Paper 1.21.4 or later."
    })
    @Validate("not-null")
    private Map<String, String> properties;

    private BlockDataConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        properties.forEach((name, value) -> {
            if (!name.matches("[a-z0-9_]+") || !value.matches("[a-z0-9_]+")) {
                throw context.entryError("properties", name, "ghe.config.item.block_property", Map.of("name", name),
                        "expected a lowercase block property name and value.");
            }
        });
    }

    void apply(BlockDataMeta target, ItemStack stack) {
        checkState(stack.getType().isBlock(), "Expected a block item");
        StringJoiner state = new StringJoiner(",", "[", "]");
        properties.forEach((key, value) -> state.add(key + "=" + value));
        target.setBlockData(Bukkit.createBlockData(stack.getType(), properties.isEmpty() ? null : state.toString()));
    }
}

package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.model.ItemStackConfig;
import java.util.Map;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.inventory.Inventory;

import static com.google.common.base.Preconditions.checkState;

/**
 * A zero-based slot in a block inventory.
 *
 * @since 0.1.0
 */
public final class ContainerSlotConfig implements GheModel {
    @Describe({"Zero-based slot, for example 0 for the first slot.", "Requires Paper 1.21.4 or later."})
    private int slot;

    @Describe({"Item definition rendered for the same viewer.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private ItemStackConfig item;

    private ContainerSlotConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (slot < 0) {
            throw context.error("slot", "ghe.config.item.slot", Map.of(), "expected a nonnegative slot.");
        }
    }

    int slot() {
        return slot;
    }

    void apply(Inventory inventory, TagResolver[] placeholders) {
        checkState(slot < inventory.getSize(), "Slot %s exceeds container size %s", slot, inventory.getSize());
        inventory.setItem(slot, item.render(placeholders));
    }
}

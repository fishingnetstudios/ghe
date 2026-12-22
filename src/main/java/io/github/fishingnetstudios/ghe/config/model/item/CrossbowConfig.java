package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.model.ItemStackConfig;
import java.util.List;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CrossbowMeta;

import static com.google.common.base.Preconditions.checkState;

/**
 * A loaded crossbow with arrows or rockets.
 *
 * @since 0.1.0
 */
public final class CrossbowConfig implements GheModel {
    @Describe({"Each projectile must have an amount of 1. Use [] to unload.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private List<ItemStackConfig> projectiles;

    private CrossbowConfig() {
    }

    void apply(CrossbowMeta target, TagResolver[] placeholders) {
        List<ItemStack> charged = projectiles.stream().map(item -> item.render(placeholders)).toList();
        for (ItemStack projectile : charged) {
            checkState(projectile.getAmount() == 1, "Each projectile must have amount 1");
        }
        target.setChargedProjectiles(charged);
    }
}

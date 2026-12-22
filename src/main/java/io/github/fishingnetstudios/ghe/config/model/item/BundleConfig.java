package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.model.ItemStackConfig;
import java.util.List;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.inventory.meta.BundleMeta;

/**
 * Items stored inside a bundle, in display order.
 *
 * @since 0.1.0
 */
public final class BundleConfig implements GheModel {
    @Describe({"Nested item definitions. An empty list clears the bundle.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private List<ItemStackConfig> items;

    private BundleConfig() {
    }

    void apply(BundleMeta target, TagResolver[] placeholders) {
        target.setItems(items.stream().map(item -> item.render(placeholders)).toList());
    }
}

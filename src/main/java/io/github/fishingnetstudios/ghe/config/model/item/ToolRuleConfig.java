package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ModelChecks;
import io.papermc.paper.registry.RegistryKey;
import java.util.List;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.inventory.meta.components.ToolComponent;
import org.jetbrains.annotations.Nullable;

import static com.google.common.base.Preconditions.checkState;

/**
 * A mining rule for a nonempty set of blocks.
 *
 * @since 0.1.0
 */
public final class ToolRuleConfig implements GheModel {
    @Describe({
            "Block registry keys, for example [minecraft:stone, minecraft:andesite].",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable List<NamespacedKey> blocks;

    @Describe({
            "Block tag instead of blocks, for example minecraft:mineable/pickaxe without a leading hash.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable NamespacedKey tag;

    @Describe({"Nonnegative speed multiplier. Omit to inherit speed.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Float speed;

    @Describe({"Explicit true or false for harvesting drops. Omit to inherit.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean correctForDrops;

    private ToolRuleConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if ((blocks == null) == (tag == null)) {
            throw context.error("blocks", "ghe.config.item.block_source", Map.of(), "specify either blocks or tag.");
        }
        if (blocks != null && (blocks.isEmpty() || blocks.stream().distinct().count() != blocks.size())) {
            throw context.error("blocks", "ghe.config.item.blocks", Map.of(), "expected at least one unique block key.");
        }
        if (speed != null && (!Float.isFinite(speed) || speed < 0)) {
            throw context.error("speed", "ghe.config.item.speed", Map.of(), "expected finite nonnegative mining speed.");
        }
        context.checkOnOwner(() -> {
            if (blocks != null) {
                blocks.forEach(key -> ModelChecks.registered(context, "blocks", RegistryKey.BLOCK, key));
            } else if (Bukkit.getTag(Tag.REGISTRY_BLOCKS, tag, Material.class) == null) {
                throw context.error("tag", "ghe.config.item.block_tag", Map.of("key", tag.asString()),
                        "unknown block tag " + tag + ".");
            }
        });
    }

    void addTo(ToolComponent tool) {
        if (tag != null) {
            Tag<Material> resolved = Bukkit.getTag(Tag.REGISTRY_BLOCKS, tag, Material.class);
            checkState(resolved != null, "Unknown block tag %s", tag);
            tool.addRule(resolved, speed, correctForDrops);
            return;
        }
        List<Material> materials = blocks.stream()
                .map(key -> ModelChecks.resolve(RegistryKey.BLOCK, key).asMaterial()).toList();
        tool.addRule(materials, speed, correctForDrops);
    }
}

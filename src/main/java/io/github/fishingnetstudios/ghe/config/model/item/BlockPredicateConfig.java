package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ModelChecks;
import io.papermc.paper.block.BlockPredicate;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.set.RegistryKeySet;
import io.papermc.paper.registry.set.RegistrySet;
import io.papermc.paper.registry.tag.TagKey;
import java.util.List;
import java.util.Map;
import org.bukkit.NamespacedKey;
import org.bukkit.block.BlockType;
import org.jetbrains.annotations.Nullable;

/**
 * A block set used by an Adventure mode item predicate.
 *
 * @since 0.1.0
 */
public final class BlockPredicateConfig implements GheModel {
    @Describe({
            "Block keys to match, for example [minecraft:stone, minecraft:dirt]. Choose blocks or tag.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable List<NamespacedKey> blocks;

    @Describe({"Block tag without #, for example minecraft:logs.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable NamespacedKey tag;

    private BlockPredicateConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if ((blocks == null) == (tag == null) || blocks != null && blocks.isEmpty()) {
            throw context.error("blocks", "ghe.config.item.predicate", Map.of(),
                    "expected a nonempty block list or one block tag.");
        }
        context.checkOnOwner(() -> {
            if (tag != null) {
                if (!RegistryAccess.registryAccess().getRegistry(RegistryKey.BLOCK)
                        .hasTag(TagKey.create(RegistryKey.BLOCK, tag))) {
                    throw context.error("tag", "ghe.config.item.block_tag", Map.of("key", tag.asString()),
                            "unknown block tag " + tag + ".");
                }
            } else {
                blocks.forEach(key -> ModelChecks.registered(context, "blocks", RegistryKey.BLOCK, key));
            }
        });
    }

    BlockPredicate create() {
        RegistryKeySet<BlockType> keys = tag != null
                ? RegistryAccess.registryAccess().getRegistry(RegistryKey.BLOCK).getTag(TagKey.create(RegistryKey.BLOCK, tag))
                : RegistrySet.keySetFromValues(RegistryKey.BLOCK,
                        blocks.stream().map(key -> ModelChecks.resolve(RegistryKey.BLOCK, key)).toList());
        return BlockPredicate.predicate().blocks(keys).build();
    }
}

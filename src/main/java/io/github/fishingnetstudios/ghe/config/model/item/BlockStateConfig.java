package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.internal.ModelChecks;
import io.github.fishingnetstudios.ghe.text.TextTemplate;
import io.papermc.paper.block.TileStateInventoryHolder;
import io.papermc.paper.registry.RegistryKey;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.DyeColor;
import org.bukkit.NamespacedKey;
import org.bukkit.block.BlockState;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.block.sign.SignSide;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.jetbrains.annotations.Nullable;

import static com.google.common.base.Preconditions.checkState;

/**
 * Edit the detached block state of a container, sign or spawner.
 *
 * @since 0.1.0
 */
public final class BlockStateConfig implements GheModel {
    @Describe({"Replace the snapshot inventory. Use [] to empty it.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable List<ContainerSlotConfig> contents;

    @Describe({"Up to four MiniMessage lines on the front of a sign.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable List<TextTemplate> front;

    @Describe({"Up to four MiniMessage lines on the back of a sign.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable List<TextTemplate> back;

    @Describe({"Spawner entity type, for example minecraft:zombie.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable NamespacedKey spawnedType;

    @Describe({"Front sign dye, for example blue.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable DyeColor frontColor;

    @Describe({"Back sign dye, for example black.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable DyeColor backColor;

    @Describe({"Make front text glow, for example true.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean frontGlowing;

    @Describe({"Make back text glow, for example false.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean backGlowing;

    @Describe({"Prevent sign edits with wax, for example true.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean waxed;

    @Describe({
            "Spawner timing and ranges, for example {delay: 20, spawn-count: 2}.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable SpawnerConfig spawner;

    private BlockStateConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (contents != null && contents.stream().map(ContainerSlotConfig::slot).distinct().count() != contents.size()) {
            throw context.error("contents", "ghe.config.item.duplicate_slot", Map.of(), "expected unique slots.");
        }
        if (front != null && front.size() > 4 || back != null && back.size() > 4) {
            throw context.error(front != null && front.size() > 4 ? "front" : "back",
                    "ghe.config.item.sign", Map.of(), "a sign side has four lines.");
        }
        if (spawnedType != null) {
            context.checkOnOwner(() -> ModelChecks.registered(context, "spawnedType", RegistryKey.ENTITY_TYPE, spawnedType));
        }
    }

    void apply(BlockStateMeta target, TagResolver[] placeholders) {
        BlockState state = target.getBlockState();
        if (contents != null) {
            checkState(state instanceof TileStateInventoryHolder, "Expected an inventory block");
            Inventory inventory = ((TileStateInventoryHolder) state).getSnapshotInventory();
            inventory.clear();
            contents.forEach(entry -> entry.apply(inventory, placeholders));
        }
        if (front != null || back != null || frontColor != null || backColor != null
                || frontGlowing != null || backGlowing != null || waxed != null) {
            checkState(state instanceof Sign, "Expected a sign");
            Sign sign = (Sign) state;
            writeSide(sign.getSide(Side.FRONT), front, frontColor, frontGlowing, placeholders);
            writeSide(sign.getSide(Side.BACK), back, backColor, backGlowing, placeholders);
            if (waxed != null) {
                sign.setWaxed(waxed);
            }
        }
        if (spawnedType != null) {
            checkState(state instanceof CreatureSpawner, "Expected a spawner");
            ((CreatureSpawner) state).setSpawnedType(ModelChecks.resolve(RegistryKey.ENTITY_TYPE, spawnedType));
        }
        if (spawner != null) {
            checkState(state instanceof CreatureSpawner, "Expected a spawner");
            spawner.apply((CreatureSpawner) state);
        }
        target.setBlockState(state);
    }

    private static void writeSide(SignSide side, @Nullable List<TextTemplate> lines, @Nullable DyeColor color,
                                  @Nullable Boolean glowing, TagResolver[] placeholders) {
        if (color != null) {
            side.setColor(color);
        }
        if (glowing != null) {
            side.setGlowingText(glowing);
        }
        if (lines != null) {
            for (int i = 0; i < 4; i++) {
                side.line(i, i < lines.size() ? lines.get(i).render(placeholders) : Component.empty());
            }
        }
    }
}

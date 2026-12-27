package io.github.fishingnetstudios.ghe.interaction.menu;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletionStage;
import java.util.function.Function;
import java.util.function.IntFunction;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;
import static com.google.common.base.Preconditions.*;

/**
 * Content source for one region. Eager collections support incremental changes. Lazy sources
 * return detached data and render icons only on the owner. Page numbers are zero based.
 * {@snippet :
 * Region pets = Region.eager(true, player -> availablePets(player));
 * }
 * @since 0.1.0
 */
public final class Region {
    private static final List<Material> GLASS = List.of(Material.RED_STAINED_GLASS,
            Material.ORANGE_STAINED_GLASS, Material.YELLOW_STAINED_GLASS, Material.LIME_STAINED_GLASS,
            Material.CYAN_STAINED_GLASS, Material.BLUE_STAINED_GLASS, Material.PURPLE_STAINED_GLASS);

    public record Entry(String key, Function<Player, ItemStack> icon, Metadata metadata) {
        public Entry {
            checkNotNull(key);
            checkNotNull(icon);
            checkNotNull(metadata);
        }
    }

    public record Request(UUID viewer, int page, int capacity) {}

    public record Page(List<Entry> entries, boolean hasNext) {
        public Page {
            entries = List.copyOf(entries);
        }
    }

    final boolean keyed;
    final @Nullable Function<Player, List<Entry>> eager;
    final @Nullable Function<Request, CompletionStage<Page>> lazy;
    final IntFunction<ItemStack> loading;
    final long timeout;

    private Region(boolean keyed, Function<Player, List<Entry>> eager,
                   Function<Request, CompletionStage<Page>> lazy, long timeout, IntFunction<ItemStack> loading) {
        this.keyed = keyed;
        this.eager = eager;
        this.lazy = lazy;
        this.timeout = timeout;
        this.loading = loading;
    }

    public static Region eager(boolean keyed, Function<Player, List<Entry>> provider) {
        return new Region(keyed, checkNotNull(provider), null, 0, Region::glass);
    }

    public static Region lazy(boolean keyed, long timeoutTicks, Function<Request, CompletionStage<Page>> provider) {
        checkArgument(timeoutTicks > 0, "Expected positive page timeout in ticks");
        return new Region(keyed, null, checkNotNull(provider), timeoutTicks, Region::glass);
    }

    public Region loadingItem(IntFunction<ItemStack> renderer) {
        return new Region(keyed, eager, lazy, timeout, checkNotNull(renderer));
    }

    private static ItemStack glass(int frame) {
        ItemStack stack = new ItemStack(GLASS.get(Math.floorMod(frame, GLASS.size())));
        stack.editMeta(meta -> meta.displayName(Component.text("Loading…")));
        return stack;
    }
}

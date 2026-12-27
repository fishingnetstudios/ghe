package io.github.fishingnetstudios.ghe.interaction.menu;

import io.github.fishingnetstudios.ghe.interaction.Medium;
import io.github.fishingnetstudios.ghe.interaction.Flow;
import io.github.fishingnetstudios.ghe.interaction.Transition;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;
import static com.google.common.base.Preconditions.*;

/**
 * Reusable menu definition. Build on the owner. Each invocation has independent contents.
 * {@snippet :
 * Menu<String> menu = Menu.<String>builder(Component.text("Pets"), "....D....")
 *     .button('D', new ItemStack(Material.BONE), "pets:dog")
 *     .action("pets:dog", click -> Decision.go(Transition.complete("dog"))).build();
 * }
 * @since 0.1.0
 */
public final class Menu<O> {
    /** Identifies inventory interactions. @since 0.1.0 */
    public Medium medium() { return Medium.MENU; }

    public record Decision<T>(Kind kind, @Nullable Transition<T> transition) {
        public enum Kind { PASS, STAY, TRANSFER, NAVIGATE }
        public Decision {
            checkArgument((checkNotNull(kind) == Kind.NAVIGATE) == (transition != null), "Invalid navigation decision");
        }
        public static <T> Decision<T> pass() { return new Decision<>(Kind.PASS, null); }
        public static <T> Decision<T> stay() { return new Decision<>(Kind.STAY, null); }
        public static <T> Decision<T> transfer() { return new Decision<>(Kind.TRANSFER, null); }
        public static <T> Decision<T> go(Transition<T> next) { return new Decision<>(Kind.NAVIGATE, next); }
    }

    public record Click<T>(MenuSession<T> session, Player player, int slot, char symbol,
                           @Nullable String action, @Nullable String target, ClickType type,
                           Metadata menu, Metadata metadata, MenuSession.Address address) {}

    public record Rules(boolean place, boolean take, int limit, Predicate<ItemStack> filter) {
        public Rules {
            checkArgument(limit >= 1 && limit <= 99, "Stack limit must be 1–99");
            checkNotNull(filter, "filter");
        }
    }

    public record Cell(Function<Player, ItemStack> icon, @Nullable String action, Metadata metadata,
                       @Nullable Rules rules, @Nullable String region, @Nullable String target) {
        public Cell {
            checkNotNull(icon, "icon");
            checkNotNull(metadata, "metadata");
            if (action != null) key(action);
            if (region != null) key(region);
            if (target != null) key(target);
            checkArgument(!navigation(action) || rules == null && region == null, "Page controls must be protected");
            checkArgument(target == null || navigation(action), "Only navigation accepts a target");
        }
    }

    static boolean navigation(String action) {
        return "ghe:next-page".equals(action) || "ghe:previous-page".equals(action);
    }

    private static final Pattern KEY = Pattern.compile("[a-z0-9._-]+:[a-z0-9/._-]+");

    static void key(String name) {
        checkArgument(KEY.matcher(checkNotNull(name)).matches(),
                "Expected explicit lowercase namespace:path, got %s", name);
    }

    final Component title;
    final String layout;
    final Metadata metadata;
    final Map<Character, Cell> cells;
    final Map<String, Region> regions;
    final Map<Integer, Function<Click<O>, Decision<O>>> slots;
    final Map<String, Function<Click<O>, Decision<O>>> actions;
    final Function<Click<O>, Decision<O>> handler;
    final Consumer<MenuSession<O>> initialize;
    final Consumer<Throwable> failure;
    final Predicate<Movement> before;
    final Consumer<Movement> after;
    final Consumer<Movement> blocked;
    final Recovery removal;
    final Recovery overflow;

    public record Movement(Player player, MenuSession.Address address, boolean placing, ItemStack item) {}

    /** Returning true accepts ownership of the entire supplied stack. @since 0.1.0 */
    @FunctionalInterface
    public interface Recovery {
        boolean accept(Player player, MenuSession.Address address, ItemStack item);
    }

    private Menu(Builder<O> builder) {
        title = builder.title;
        layout = builder.layout;
        metadata = builder.metadata;
        cells = Map.copyOf(builder.cells);
        slots = Map.copyOf(builder.slots);
        actions = Map.copyOf(builder.actions);
        regions = Map.copyOf(builder.regions);
        handler = builder.handler;
        initialize = builder.initialize;
        failure = builder.failure;
        before = builder.before;
        after = builder.after;
        blocked = builder.blocked;
        removal = builder.removal;
        overflow = builder.overflow;
        for (char symbol : layout.toCharArray()) {
            checkArgument(symbol == '.' || cells.containsKey(symbol), "Missing component %s", symbol);
        }
        cells.forEach((symbol, cell) -> {
            String name = cell.action;
            if (name != null) {
                boolean valid = name.startsWith("ghe:") ? navigation(name) || name.equals("ghe:close")
                        || name.equals("ghe:interrupt") : actions.containsKey(name);
                checkArgument(valid, "Unbound action %s at %s", name, symbol);
            }
            if (cell.region != null) checkArgument(regions.containsKey(cell.region), "Unknown region %s", cell.region);
            if (navigation(name)) {
                checkArgument(cell.target == null ? regions.size() == 1 : regions.containsKey(cell.target),
                        "Missing or ambiguous region for %s", symbol);
            }
        });
        for (String id : regions.keySet()) {
            checkArgument(layout.chars().anyMatch(ch -> ch != '.' && id.equals(cells.get((char) ch).region)),
                    "No content slots for %s", id);
        }
    }

    public static <T> Builder<T> builder(Component title, String... rows) {
        return new Builder<>(title, List.of(rows));
    }

    public MenuSession<O> session() { return new MenuSession<>(this); }

    public <I> Flow<I, O> flow() { return (player, input) -> session(); }

    public static final class Builder<T> {
        private final Component title;
        private final String layout;
        private Metadata metadata = Metadata.EMPTY;
        private final Map<Character, Cell> cells = new HashMap<>();
        private final Map<String, Region> regions = new HashMap<>();
        private final Map<Integer, Function<Click<T>, Decision<T>>> slots = new HashMap<>();
        private final Map<String, Function<Click<T>, Decision<T>>> actions = new HashMap<>();
        private Function<Click<T>, Decision<T>> handler = click -> Decision.pass();
        private Consumer<MenuSession<T>> initialize = session -> {};
        private Consumer<Throwable> failure = error -> java.util.logging.Logger.getLogger(Menu.class.getName())
                .log(java.util.logging.Level.WARNING, "Page load failed", error);
        private Predicate<Movement> before = move -> true;
        private Consumer<Movement> after = move -> {};
        private Consumer<Movement> blocked = move -> {};
        private Recovery removal = (player, address, item) -> false;
        private Recovery overflow = (player, address, item) -> false;

        private Builder(Component title, List<String> rows) {
            this.title = checkNotNull(title);
            checkArgument(!rows.isEmpty() && rows.size() <= 6 && rows.stream().allMatch(row -> row.length() == 9),
                    "Expected one to six rows of nine symbols");
            layout = String.join("", rows);
        }

        public Builder<T> metadata(Metadata value) {
            metadata = checkNotNull(value);
            return this;
        }

        public Builder<T> button(char symbol, ItemStack icon, @Nullable String action) {
            ItemStack template = checkNotNull(icon).clone();
            return cell(symbol, new Cell(player -> template.clone(), action, Metadata.EMPTY, null, null, null));
        }

        public Builder<T> cell(char symbol, Cell cell) {
            checkArgument(symbol != '.' && !cells.containsKey(symbol), "Reserved or duplicate symbol %s", symbol);
            cells.put(symbol, checkNotNull(cell));
            return this;
        }

        public Builder<T> region(String id, Region region) {
            key(id);
            regions.put(id, checkNotNull(region));
            return this;
        }

        public Builder<T> action(String name, Function<Click<T>, Decision<T>> callback) {
            key(name);
            actions.put(name, checkNotNull(callback));
            return this;
        }

        public Builder<T> slot(int slot, Function<Click<T>, Decision<T>> callback) {
            checkElementIndex(slot, layout.length());
            slots.put(slot, checkNotNull(callback));
            return this;
        }

        public Builder<T> onClick(Function<Click<T>, Decision<T>> callback) {
            handler = checkNotNull(callback);
            return this;
        }

        public Builder<T> onOpen(Consumer<MenuSession<T>> callback) {
            initialize = checkNotNull(callback);
            return this;
        }

        public Builder<T> onFailure(Consumer<Throwable> callback) {
            failure = checkNotNull(callback);
            return this;
        }

        public Builder<T> transactions(Predicate<Movement> pre, Consumer<Movement> post, Consumer<Movement> denied) {
            before = checkNotNull(pre);
            after = checkNotNull(post);
            blocked = checkNotNull(denied);
            return this;
        }

        public Builder<T> recovery(Recovery removed, Recovery excess) {
            removal = checkNotNull(removed);
            overflow = checkNotNull(excess);
            return this;
        }

        public Menu<T> build() { return new Menu<>(this); }
    }
}

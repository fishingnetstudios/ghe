package io.github.fishingnetstudios.ghe.config.model;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.config.model.item.PersistentValueConfig;
import io.github.fishingnetstudios.ghe.interaction.menu.Menu;
import io.github.fishingnetstudios.ghe.interaction.menu.Metadata;
import io.github.fishingnetstudios.ghe.text.TextTemplate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.Nullable;

/**
 * Chest layout for host action and region binding. Render placeholders on the owner.
 * {@snippet :
 * Menu<String> pets = selection.<String>builder().action("pets:dog", handler).build();
 * }
 * @since 0.1.0
 */
public final class MenuConfig implements GheModel {
    @Describe({"MiniMessage inventory title."})
    private TextTemplate title;
    @Describe({"One to six rows of nine symbols. A dot leaves the slot empty."})
    private List<String> layout;
    @Describe({"Local symbols with shared appearance and behavior."})
    private Map<String, Cell> components;
    @Optional
    @Describe({"Typed host values separate from item data. Defaults to empty."})
    private Map<NamespacedKey, PersistentValueConfig> metadata = Map.of();

    private MenuConfig() {}

    @Override
    public void validate(ValidationContext context) {
        for (String symbol : components.keySet()) {
            if (symbol.length() != 1 || symbol.equals(".")) {
                throw context.entryError("components", symbol, "ghe.menu.symbol", Map.of("symbol", symbol),
                        "expected one symbol other than a dot.");
            }
        }
        if (layout.isEmpty() || layout.size() > 6) {
            throw context.error("layout", "ghe.menu.rows", Map.of(), "expected one to six rows.");
        }
        for (int i = 0; i < layout.size(); i++) {
            String row = layout.get(i);
            if (row.length() != 9 || row.chars().anyMatch(c -> c != '.' && !components.containsKey(String.valueOf((char) c)))) {
                throw context.error("layout", "ghe.menu.row", Map.of("index", Integer.toString(i)),
                        "expected nine declared symbols or dots in row " + i + ".");
            }
        }
    }

    public <O> Menu.Builder<O> builder(TagResolver... placeholders) {
        TagResolver[] tags = placeholders.clone();
        Menu.Builder<O> builder = Menu.<O>builder(title.render(tags), layout.toArray(String[]::new))
                .metadata(values(metadata));
        components.forEach((symbol, cell) -> builder.cell(symbol.charAt(0), new Menu.Cell(
                player -> cell.item == null ? null : cell.item.render(tags), key(cell.action), values(cell.metadata),
                cell.editable == null ? null : cell.editable.rules(), key(cell.region), key(cell.target))));
        return builder;
    }

    private static @Nullable String key(@Nullable NamespacedKey value) {
        return value == null ? null : value.asString();
    }

    private static Metadata values(Map<NamespacedKey, PersistentValueConfig> settings) {
        Map<NamespacedKey, Object> result = new HashMap<>();
        settings.forEach((name, value) -> result.put(name, value.value()));
        return new Metadata(result);
    }

    public static final class Cell implements GheModel {
        @Optional @Describe({"Rendered background. Defaults to empty."})
        private @Nullable ItemStackConfig item;
        @Optional @Describe({"Host or Ghe action key."})
        private @Nullable NamespacedKey action;
        @Optional @Describe({"Content region key."})
        private @Nullable NamespacedKey region;
        @Optional @Describe({"Navigation target. Required with multiple regions."})
        private @Nullable NamespacedKey target;
        @Optional @Describe({"Editable foreground rules. Omit to protect."})
        private @Nullable Editing editable;
        @Optional @Describe({"Typed host values. Defaults to empty."})
        private Map<NamespacedKey, PersistentValueConfig> metadata = Map.of();

        private Cell() {}

        @Override
        public void validate(ValidationContext context) {
            boolean control = "ghe:next-page".equals(key(action)) || "ghe:previous-page".equals(key(action));
            if (control && (editable != null || region != null) || !control && target != null) {
                throw context.error("action", "ghe.menu.control", Map.of(),
                        "only protected navigation buttons outside content regions can target a page.");
            }
        }
    }

    public static final class Editing implements GheModel {
        @Optional @Describe({"Allow insertion. Defaults to true."})
        private boolean place = true;
        @Optional @Describe({"Allow withdrawal. Defaults to true."})
        private boolean take = true;
        @Optional @Describe({"Stack limit from 1 to 99, capped by item max. Defaults to 99."})
        private int limit = 99;
        @Optional @Describe({"Accepted material keys. Omit for all, use [] for none."})
        private @Nullable List<NamespacedKey> materials;

        private Editing() {}

        @Override
        public void validate(ValidationContext context) {
            if (limit < 1 || limit > 99) {
                throw context.error("limit", "ghe.menu.limit", Map.of(), "expected 1 to 99.");
            }
        }

        private Menu.Rules rules() {
            return new Menu.Rules(place, take, limit, item -> materials == null || materials.contains(item.getType().getKey()));
        }
    }
}

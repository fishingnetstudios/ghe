package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.text.TextTemplate;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.WrittenBookContent;
import io.papermc.paper.text.Filtered;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.jetbrains.annotations.Nullable;

import static com.google.common.base.Preconditions.checkState;

/**
 * Signed book with viewer-specific MiniMessage pages.
 *
 * @since 0.1.0
 */
public final class WrittenBookConfig implements GheModel {
    @Describe({"Literal plain-text title, up to 32 characters.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private String title;

    @Describe({"Literal plain-text author, for example Archivist.", "Requires Paper 1.21.4 or later."})
    @Validate("not-null")
    private String author;

    @Describe({"Copy generation, for example original or copy_of_original.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable BookMeta.Generation generation;

    @Describe({
            "Up to 100 pages in reading order. Supports MiniMessage styling and host-supplied placeholders at render time.",
            "Requires Paper 1.21.4 or later."
    })
    @Validate("not-null")
    private List<TextTemplate> pages;

    @Describe({"Literal plain-text title for filtered readers, up to 32 characters.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable String filteredTitle;

    @Describe({"Whether dynamic content is already resolved, for example true.", "Requires Paper 1.21.4 or later."})
    @Optional
    private @Nullable Boolean resolved;

    @Describe({
            "One replacement per original page. Supports MiniMessage styling and host-supplied placeholders at render time.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable List<TextTemplate> filteredPages;

    private WrittenBookConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (filteredPages != null && (filteredPages.size() != pages.size())) {
            throw context.error("filteredPages", "ghe.config.item.filtered_pages", Map.of(),
                    "expected one valid filtered page per original page.");
        }
        if (filteredTitle != null && filteredTitle.length() > 32) {
            throw context.error("filteredTitle", "ghe.config.item.filtered_title", Map.of(),
                    "expected at most 32 characters.");
        }
        if (title.isBlank() || title.length() > 32) {
            throw context.error("title", "ghe.config.item.title", Map.of(), "expected a title of 1–32 characters.");
        }
        if (author.isBlank()) {
            throw context.error("author", "ghe.config.item.author", Map.of(), "expected a nonblank author.");
        }
        if (pages.size() > 100) {
            throw context.error("pages", "ghe.config.item.pages", Map.of(), "expected at most 100 pages.");
        }
    }

    void write(ItemStack stack, TagResolver[] placeholders) {
        checkState(stack.getType() == Material.WRITTEN_BOOK, "Expected a signed book");
        WrittenBookContent.Builder book = WrittenBookContent.writtenBookContent(Filtered.of(title, filteredTitle), author);
        if (generation != null) {
            book.generation(generation.ordinal());
        }
        if (resolved != null) {
            book.resolved(resolved);
        }
        for (int i = 0; i < pages.size(); i++) {
            Component filtered = filteredPages == null ? null : filteredPages.get(i).render(placeholders);
            book.addFilteredPage(Filtered.of(pages.get(i).render(placeholders), filtered));
        }
        stack.setData(DataComponentTypes.WRITTEN_BOOK_CONTENT, book.build());
    }
}

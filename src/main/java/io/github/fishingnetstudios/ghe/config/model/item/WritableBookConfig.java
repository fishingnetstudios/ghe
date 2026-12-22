package io.github.fishingnetstudios.ghe.config.model.item;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.config.meta.Validate;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.WritableBookContent;
import io.papermc.paper.text.Filtered;
import java.util.List;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import static com.google.common.base.Preconditions.checkState;

/**
 * Unsigned book and quill with plain text pages.
 *
 * @since 0.1.0
 */
public final class WritableBookConfig implements GheModel {
    @Describe({
            "Up to 100 literal plain-text pages of 1024 characters each. MiniMessage tags and host placeholders are kept as typed.",
            "Requires Paper 1.21.4 or later."
    })
    @Validate("not-null")
    private List<String> pages;

    @Describe({
            "One literal plain-text replacement per original page, for example [Welcome]. MiniMessage tags and host placeholders are kept as typed.",
            "Requires Paper 1.21.4 or later."
    })
    @Optional
    private @Nullable List<String> filteredPages;

    private WritableBookConfig() {
    }

    @Override
    public void validate(ValidationContext context) {
        if (filteredPages != null && (filteredPages.size() != pages.size()
                || filteredPages.stream().anyMatch(page -> page.length() > 1024))) {
            throw context.error("filteredPages", "ghe.config.item.filtered_pages", Map.of(),
                    "expected one valid filtered page per original page.");
        }
        if (pages.size() > 100 || pages.stream().anyMatch(page -> page.length() > 1024)) {
            throw context.error("pages", "ghe.config.item.writable_pages", Map.of(), "expected up to 100 pages of 1024 characters.");
        }
    }

    void write(ItemStack stack) {
        checkState(stack.getType() == Material.WRITABLE_BOOK, "Expected a writable book");
        WritableBookContent.Builder book = WritableBookContent.writeableBookContent();
        for (int i = 0; i < pages.size(); i++) {
            book.addFilteredPage(Filtered.of(pages.get(i), filteredPages == null ? null : filteredPages.get(i)));
        }
        stack.setData(DataComponentTypes.WRITABLE_BOOK_CONTENT, book.build());
    }
}

package io.github.fishingnetstudios.ghe.interaction;

import io.github.fishingnetstudios.ghe.interaction.text.BookPrompt;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerEditBookEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;

final class BookPromptSession extends TextPromptSession {
    private final BookPrompt prompt;
    private String token;
    private int bookSlot = -1;
    private NamespacedKey tag;

    BookPromptSession(BookPrompt prompt, String initial) {
        super(prompt, initial);
        this.prompt = prompt;
    }

    @Override
    void show() {
        token = UUID.randomUUID().toString();
        Player player = player();
        bookSlot = player.getInventory().firstEmpty();
        if (bookSlot < 0 || bookSlot > 8) {
            bookSlot = -1;
            submit(Transition.interrupt(InterruptionReason.NO_FREE_HOTBAR_SLOT));
            return;
        }
        tag = new NamespacedKey(plugin(), "prompt");
        ItemStack book = new ItemStack(Material.WRITABLE_BOOK);
        book.editMeta(BookMeta.class, meta -> {
            meta.getPersistentDataContainer().set(tag, PersistentDataType.STRING, token);
            if (!initial.isEmpty()) meta.addPages(Component.text(initial));
            meta.displayName(prompt.bookTitle());
        });
        player.getInventory().setItem(bookSlot, book);
        sendInstructions(prompt.messages());
    }

    boolean issued(@Nullable ItemStack item) {
        return tag != null && item != null && item.getType() == Material.WRITABLE_BOOK
                && token.equals(item.getPersistentDataContainer().get(tag, PersistentDataType.STRING));
    }

    void book(PlayerEditBookEvent event) {
        if (!token.equals(event.getPreviousBookMeta()
                .getPersistentDataContainer().get(tag, PersistentDataType.STRING))) return;
        Player player = player();
        int slot = issued(player.getInventory().getItemInMainHand()) ? player.getInventory().getHeldItemSlot() : 40;
        if (!issued(player.getInventory().getItem(slot))) return;
        String value = event.getNewBookMeta().pages().stream()
                .map(PlainTextComponentSerializer.plainText()::serialize)
                .collect(java.util.stream.Collectors.joining("\n"));
        event.setCancelled(true);
        dispatch(openCount(), () -> {
            if (issued(player.getInventory().getItem(slot))) answer(value);
            else submit(Transition.interrupt(InterruptionReason.BOOK_REPLACED));
        });
    }

    @Override
    protected void close() {
        Player player = player();
        if (bookSlot >= 0) {
            if (issued(player.getItemOnCursor())) player.setItemOnCursor(null);
            for (int i = 0; i < player.getInventory().getSize(); i++) {
                if (issued(player.getInventory().getItem(i))) player.getInventory().setItem(i, null);
            }
            bookSlot = -1;
        }
    }
}

package io.github.fishingnetstudios.ghe.interaction.text;

import io.github.fishingnetstudios.ghe.interaction.Medium;
import java.util.List;
import net.kyori.adventure.text.Component;

import static com.google.common.base.Preconditions.*;

/** Issues a temporary writable book in a free hotbar slot and removes it on close. @since 0.1.0 */
public record BookPrompt(Component bookTitle, List<Component> messages,
                         int maxLength, long timeoutTicks) implements TextPrompt {
    public BookPrompt {
        checkNotNull(bookTitle, "bookTitle");
        messages = CommandPrompt.instructions(List.copyOf(checkNotNull(messages, "messages")), null);
        checkArgument(maxLength > 0 && timeoutTicks > 0, "Expected positive length and timeout");
    }

    @Override
    public Medium medium() { return Medium.BOOK; }
}

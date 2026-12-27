package io.github.fishingnetstudios.ghe.interaction.text;

import io.github.fishingnetstudios.ghe.interaction.Medium;
import java.util.List;
import net.kyori.adventure.text.Component;

import static com.google.common.base.Preconditions.*;

/** Captures one ordinary asynchronous chat reply. Other plugins may relay it. @since 0.1.0 */
public record ChatPrompt(List<Component> messages,
                         int maxLength, long timeoutTicks) implements TextPrompt {
    public ChatPrompt {
        messages = CommandPrompt.instructions(List.copyOf(checkNotNull(messages, "messages")), null);
        checkArgument(maxLength > 0 && timeoutTicks > 0, "Expected positive length and timeout");
    }

    @Override
    public Medium medium() { return Medium.CHAT; }
}

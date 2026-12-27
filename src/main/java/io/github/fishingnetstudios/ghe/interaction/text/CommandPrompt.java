package io.github.fishingnetstudios.ghe.interaction.text;

import io.github.fishingnetstudios.ghe.interaction.Medium;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.jetbrains.annotations.Nullable;

import static com.google.common.base.Preconditions.*;

/** Suggests a host command with a token unique to each opening. @since 0.1.0 */
public record CommandPrompt(List<Component> messages,
                            int maxLength, long timeoutTicks) implements TextPrompt {
    public CommandPrompt {
        messages = List.copyOf(checkNotNull(messages, "messages"));
        checkArgument(maxLength > 0 && timeoutTicks > 0, "Expected positive length and timeout");
    }

    @Override
    public Medium medium() { return Medium.COMMAND; }

    private static boolean marked(Component component) {
        return REPLY.equals(component.clickEvent()) || component.children().stream().anyMatch(CommandPrompt::marked);
    }

    private static Component resolve(Component component, @Nullable ClickEvent suggestion) {
        Component result = REPLY.equals(component.clickEvent()) ? component.clickEvent(suggestion) : component;
        if (result.children().isEmpty()) return result;
        return result.children(result.children().stream().map(child -> resolve(child, suggestion)).toList());
    }

    /** Resolves reply markers for this opening without changing the template. @since 0.1.0 */
    public List<Component> instructions(@Nullable ClickEvent suggestion) {
        return instructions(messages, suggestion);
    }

    static List<Component> instructions(List<Component> messages, @Nullable ClickEvent suggestion) {
        if (messages.stream().anyMatch(CommandPrompt::marked)) {
            return messages.stream().map(message -> resolve(message, suggestion)).toList();
        }
        if (suggestion == null) return messages;
        return messages.stream().map(message -> message.clickEvent() == null
                ? message.clickEvent(suggestion) : message).toList();
    }
}

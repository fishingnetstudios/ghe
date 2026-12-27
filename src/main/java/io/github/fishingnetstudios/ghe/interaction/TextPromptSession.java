package io.github.fishingnetstudios.ghe.interaction;

import io.github.fishingnetstudios.ghe.interaction.text.TextPrompt;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import static com.google.common.base.Preconditions.*;

abstract class TextPromptSession extends Session<String> {
    final String initial;
    private final int maxLength;
    private final long timeoutTicks;

    TextPromptSession(TextPrompt prompt, String initial) {
        this.initial = checkNotNull(initial, "initial");
        maxLength = prompt.maxLength();
        timeoutTicks = prompt.timeoutTicks();
        checkArgument(initial.length() <= maxLength, "Initial text too long");
    }

    static @Nullable TextPromptSession activeFor(InteractionService service, Player player) {
        Session<?> session = service.current(player);
        return session instanceof TextPromptSession prompt && prompt.active() ? prompt : null;
    }

    @Override
    protected final void open() {
        scheduleTimeout(timeoutTicks);
        show();
    }

    abstract void show();

    final void sendInstructions(List<Component> messages) {
        for (Component message : messages) {
            if (!active()) return;
            player().sendMessage(message);
        }
    }

    final void answer(String value) {
        if (value == null || value.isBlank()) submit(Transition.cancel());
        else if (value.length() > maxLength) submit(Transition.interrupt(InterruptionReason.INPUT_TOO_LONG));
        else submit(Transition.complete(value));
    }

    @Override
    protected final void suspend(boolean retain) { close(); }
}

package io.github.fishingnetstudios.ghe.interaction;

import io.github.fishingnetstudios.ghe.interaction.text.CommandPrompt;
import java.util.UUID;
import net.kyori.adventure.text.event.ClickEvent;

final class CommandPromptSession extends TextPromptSession {
    private final CommandPrompt prompt;
    private final String route;
    private String token;

    CommandPromptSession(CommandPrompt prompt, String initial, String route) {
        super(prompt, initial);
        this.prompt = prompt;
        this.route = route;
    }

    @Override
    void show() {
        token = UUID.randomUUID().toString();
        sendInstructions(prompt.instructions(ClickEvent.suggestCommand(route + " " + token + " " + initial)));
    }

    boolean reply(String key, String value) {
        if (!token.equals(key)) return false;
        answer(value);
        return true;
    }
}

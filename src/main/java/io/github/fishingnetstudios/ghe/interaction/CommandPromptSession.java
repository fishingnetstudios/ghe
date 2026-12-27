package io.github.fishingnetstudios.ghe.interaction;

import io.github.fishingnetstudios.ghe.interaction.text.CommandPrompt;
import java.security.SecureRandom;
import java.util.Base64;
import net.kyori.adventure.text.event.ClickEvent;

final class CommandPromptSession extends TextPromptSession {
    private static final int COMMAND_LIMIT = 256;
    private static final int TOKEN_BYTES = 6;
    private static final int TOKEN_LENGTH = TOKEN_BYTES * 8 / 6;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();

    private final CommandPrompt prompt;
    private final String route;
    private String token;

    CommandPromptSession(CommandPrompt prompt, String initial, String route) {
        super(prompt, initial);
        this.prompt = prompt;
        this.route = route;
    }

    static int capacity(String route) {
        // The client counts the leading slash and both spaces in "/route token text".
        return Math.max(0, COMMAND_LIMIT - route.length() - TOKEN_LENGTH - 2);
    }

    @Override
    void show() {
        byte[] bytes = new byte[TOKEN_BYTES];
        RANDOM.nextBytes(bytes);
        token = ENCODER.encodeToString(bytes);
        sendInstructions(prompt.instructions(ClickEvent.suggestCommand(route + " " + token + " " + initial)));
    }

    boolean reply(String key, String value) {
        if (!token.equals(key)) return false;
        answer(value);
        return true;
    }
}

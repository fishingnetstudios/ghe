package io.github.fishingnetstudios.ghe.interaction;

import io.github.fishingnetstudios.ghe.interaction.text.ChatPrompt;


final class ChatPromptSession extends TextPromptSession {
    private final ChatPrompt prompt;

    ChatPromptSession(ChatPrompt prompt, String initial) {
        super(prompt, initial);
        this.prompt = prompt;
    }

    @Override
    void show() {
        service().capture(this);
        sendInstructions(prompt.messages());
    }
}

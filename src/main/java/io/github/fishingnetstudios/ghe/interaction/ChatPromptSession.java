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
        long count = openCount();
        service().registerChatReply(player(), message -> dispatch(count, () -> answer(message)));
        sendInstructions(prompt.messages());
    }
}

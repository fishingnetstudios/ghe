package io.github.fishingnetstudios.ghe.config.model;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.interaction.TextPrompt;
import io.github.fishingnetstudios.ghe.text.TextTemplate;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

/**
 * Ordered prompt settings. Bind the rendered definition before publishing.
 * @since 0.1.0
 */
public final class TextPromptConfig implements GheModel {
    @Optional @Describe({"Ordered sign, book, command or chat choices. Defaults to command."})
    private List<TextPrompt.Medium> mediums = List.of(TextPrompt.Medium.COMMAND);
    @Optional @Describe({"Limit in UTF-16 units. Defaults to 64."})
    private int maxLength = 64;
    @Optional @Describe({"Timeout in ticks. Defaults to 1200."})
    private long timeoutTicks = 1200;
    @Optional @Describe({"Sign instructions."})
    private Sign sign = new Sign();
    @Optional @Describe({"Writable book settings."})
    private Book book = new Book();
    @Optional @Describe({"Reply instructions."})
    private Chat chat = new Chat();

    private TextPromptConfig() {}

    @Override
    public void validate(ValidationContext context) {
        if (maxLength < 1 || timeoutTicks < 1) {
            throw context.error(maxLength < 1 ? "maxLength" : "timeoutTicks", "ghe.prompt.positive",
                    Map.of(), "expected a positive value.");
        }
        if (mediums.isEmpty()) {
            throw context.error("mediums", "ghe.prompt.empty", Map.of(), "expected at least one medium.");
        }
    }

    private TextPrompt.Medium resolveMedium(TextPrompt.Medium value) {
        return value == TextPrompt.Medium.CHAT && !chat.ordinary ? TextPrompt.Medium.COMMAND : value;
    }

    public TextPrompt render(TagResolver... tags) {
        TagResolver replies = TagResolver.builder().resolver(TagResolver.resolver("reply", Tag.styling(TextPrompt.REPLY)))
                .resolvers(tags).build();
        return new TextPrompt(mediums.stream().map(this::resolveMedium).toList(), book.title.render(tags),
                chat.messages.stream().map(message -> message.render(replies)).toList(),
                sign.lines.stream().map(line -> line.render(tags)).toList(), sign.captureInputUntilIndex,
                maxLength, timeoutTicks);
    }

    public static final class Chat {
        @Optional @Describe({"Enable ordinary chat capture for chat entries. Defaults to command replies."})
        private boolean ordinary;
        @Optional @Describe({"Ordered MiniMessage instructions. Defaults to one line, Enter your reply.",
                "Use <reply>Click here</reply> to suggest a command only on that part."})
        private List<TextTemplate> messages = List.of(new TextTemplate("Enter your reply"));
    }

    public static final class Book {
        @Optional @Describe({"Writable book title."})
        private TextTemplate title = new TextTemplate("Enter text");
    }

    public static final class Sign implements GheModel {
        @Optional @Describe({"Up to four sign lines. Every captured line must be an empty string.",
                "Omitting the list or supplying [] leaves one empty input line."})
        private List<TextTemplate> lines = List.of();
        @Optional @Describe({"Last captured line, inclusive and zero-based. Defaults to 0 even for an empty list."})
        private int captureInputUntilIndex;

        @Override
        public void validate(ValidationContext context) {
            if (lines.size() > 4) {
                throw context.error("lines", "ghe.prompt.lines", Map.of("actual", Integer.toString(lines.size())),
                        "expected at most four sign lines.");
            }
            int last = Math.max(0, lines.size() - 1);
            if (captureInputUntilIndex < 0 || captureInputUntilIndex > last) {
                throw context.error("captureInputUntilIndex", "ghe.prompt.capture_index",
                        Map.of("max", Integer.toString(last), "actual", Integer.toString(captureInputUntilIndex)),
                        "expected an inclusive line index from 0 to " + last + ".");
            }
            for (int i = 0; i < lines.size() && i <= captureInputUntilIndex; i++) {
                if (!lines.get(i).source().isEmpty()) {
                    throw context.elementError("lines", i, "ghe.prompt.input_line", Map.of("index", Integer.toString(i)),
                            "expected an empty string for a captured sign line.");
                }
            }
        }
    }
}

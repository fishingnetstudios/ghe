package io.github.fishingnetstudios.ghe.config.model;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import io.github.fishingnetstudios.ghe.config.internal.GheModel;
import io.github.fishingnetstudios.ghe.interaction.Medium;
import io.github.fishingnetstudios.ghe.interaction.text.BookPrompt;
import io.github.fishingnetstudios.ghe.interaction.text.ChatPrompt;
import io.github.fishingnetstudios.ghe.interaction.text.CommandPrompt;
import io.github.fishingnetstudios.ghe.interaction.text.DialogPrompt;
import io.github.fishingnetstudios.ghe.interaction.text.SignPrompt;
import io.github.fishingnetstudios.ghe.interaction.text.TextPrompt;
import io.github.fishingnetstudios.ghe.interaction.text.TextPromptSelector;
import io.github.fishingnetstudios.ghe.text.TextTemplate;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.Nullable;

/**
 * Ordered prompt settings. Bind the rendered definition before publishing.
 * @since 0.1.0
 */
public final class TextPromptConfig implements GheModel {
  @Optional
  @Describe({"Ordered dialog, sign, book, command or chat choices. Defaults to command."})
  private List<Medium> mediums = List.of(Medium.COMMAND);

  @Optional
  @Describe({"Limit in UTF-16 units. Defaults to 64."})
  private int maxLength = 64;

  @Optional
  @Describe({"Timeout in ticks for non-dialog prompts. Defaults to 1200."})
  private long timeoutTicks = 1200;

  @Optional
  @Describe({"Sign instructions."})
  private Sign sign = new Sign();

  @Optional
  @Describe({"Writable book settings."})
  private Book book = new Book();

  @Optional
  @Describe({"Ordinary chat settings."})
  private Chat chat = new Chat();

  @Optional
  @Describe({"Suggested command instructions."})
  private Command command = new Command();

  @Optional
  @Describe("Dialog labels and independent optional timeout.")
  private Dialog dialog = new Dialog();

  private TextPromptConfig() {}

  @Override
  public void validate(ValidationContext context) {
    if (maxLength < 1 || timeoutTicks < 1) {
      throw context.error(
          maxLength < 1 ? "maxLength" : "timeoutTicks",
          "ghe.prompt.positive",
          Map.of(),
          "expected a positive value.");
    }
    if (mediums.isEmpty()) {
      throw context.error("mediums", "ghe.prompt.empty", Map.of(), "expected at least one medium.");
    }
    int menu = mediums.indexOf(Medium.MENU);
    if (menu >= 0) {
      throw context.elementError(
          "mediums",
          menu,
          "ghe.prompt.medium",
          Map.of("medium", "menu"),
          "expected dialog, sign, command, chat or book.");
    }
  }

  private Medium resolveMedium(Medium value) {
    return value == Medium.CHAT && !chat.ordinary ? Medium.COMMAND : value;
  }

  private static List<Component> instructions(List<TextTemplate> templates, TagResolver resolver) {
    return templates.stream().map(message -> message.render(resolver)).toList();
  }

  /** Renders ordered choices without opening a session. @since 0.1.0 */
  public TextPromptSelector render(TagResolver... tags) {
    TagResolver replies =
        TagResolver.builder()
            .resolver(TagResolver.resolver("reply", Tag.styling(TextPrompt.REPLY)))
            .resolvers(tags)
            .build();
    List<Component> chatMessages = instructions(chat.messages, replies);
    // Older files used chat.messages for all three non-sign prompts.
    boolean legacy = sign.messages == null && book.messages == null && command.messages == null;
    List<Component> bookMessages =
        book.messages != null
            ? instructions(book.messages, replies)
            : legacy
                ? chatMessages
                : List.of(
                    Component.text("Open the book in your hotbar and click Done after editing."));
    List<Component> commandMessages =
        command.messages != null
            ? instructions(command.messages, replies)
            : legacy ? chatMessages : List.of(Component.text("Enter your reply"));
    List<Component> signMessages =
        sign.messages == null ? List.of() : instructions(sign.messages, replies);
    List<Component> lines = sign.lines.stream().map(line -> line.render(tags)).toList();
    Component title = book.title.render(tags);
    return new TextPromptSelector(
        mediums.stream()
            .map(this::resolveMedium)
            .<TextPrompt>map(medium ->
                switch (medium) {
                  case DIALOG ->
                      new DialogPrompt(
                          dialog.title.render(tags),
                          dialog.label.render(tags),
                          dialog.submit.render(tags),
                          dialog.cancel.render(tags),
                          maxLength,
                          dialog.timeoutTicks == null ? 0 : dialog.timeoutTicks);
                  case SIGN ->
                      new SignPrompt(
                          lines,
                          sign.captureInputUntilIndex,
                          signMessages,
                          maxLength,
                          timeoutTicks);
                  case COMMAND -> new CommandPrompt(commandMessages, maxLength, timeoutTicks);
                  case CHAT -> new ChatPrompt(chatMessages, maxLength, timeoutTicks);
                  case BOOK -> new BookPrompt(title, bookMessages, maxLength, timeoutTicks);
                  case MENU -> throw new IllegalArgumentException("MENU cannot receive text");
                })
            .toList());
  }

  /** Single-field dialog settings. @since 0.1.1 */
  public static final class Dialog implements GheModel {
    @Optional
    @Describe("Dialog heading.")
    private TextTemplate title = new TextTemplate("Enter text");

    @Optional
    @Describe("Input label.")
    private TextTemplate label = new TextTemplate("Text");

    @Optional
    @Describe("Submit button.")
    private TextTemplate submit = new TextTemplate("Submit");

    @Optional
    @Describe("Exit button.")
    private TextTemplate cancel = new TextTemplate("Cancel");

    @Optional
    @Describe("Positive ticks per opening. Omit for unlimited time.")
    private @Nullable Long timeoutTicks;

    @Override
    public void validate(ValidationContext context) {
      if (timeoutTicks != null && timeoutTicks < 1)
        throw context.error(
            "timeoutTicks", "ghe.dialog.timeout", Map.of(), "expected positive ticks.");
    }
  }

  public static final class Chat {
    @Optional
    @Describe({"Enable ordinary chat capture for chat entries. Defaults to command replies."})
    private boolean ordinary;

    @Optional
    @Describe({"Ordinary chat instructions. Legacy files also use these for books and commands."})
    private List<TextTemplate> messages = List.of(new TextTemplate("Enter your reply"));
  }

  public static final class Command {
    @Optional
    @Describe({
      "Suggested command messages. Use <reply>Click here</reply> to mark the clickable text."
    })
    private @Nullable List<TextTemplate> messages;
  }

  public static final class Book {
    @Optional
    @Describe({"Instructions sent after placing the temporary book in the hotbar."})
    private @Nullable List<TextTemplate> messages;

    @Optional
    @Describe({"Display name of the temporary book. Players do not need to sign it."})
    private TextTemplate title = new TextTemplate("Enter text");
  }

  public static final class Sign implements GheModel {
    @Optional
    @Describe({"Chat instructions for the sign editor. Defaults to no messages."})
    private @Nullable List<TextTemplate> messages;

    @Optional
    @Describe({
      "Up to four sign lines. Every captured line must be an empty string.",
      "Omitting the list or supplying [] leaves one empty input line."
    })
    private List<TextTemplate> lines = List.of();

    @Optional
    @Describe({
      "Last captured line, inclusive and zero-based. Defaults to 0 even for an empty list."
    })
    private int captureInputUntilIndex;

    @Override
    public void validate(ValidationContext context) {
      if (lines.size() > 4) {
        throw context.error(
            "lines",
            "ghe.prompt.lines",
            Map.of("actual", Integer.toString(lines.size())),
            "expected at most four sign lines.");
      }
      int last = Math.max(0, lines.size() - 1);
      if (captureInputUntilIndex < 0 || captureInputUntilIndex > last) {
        throw context.error(
            "captureInputUntilIndex",
            "ghe.prompt.capture_index",
            Map.of(
                "max", Integer.toString(last), "actual", Integer.toString(captureInputUntilIndex)),
            "expected an inclusive line index from 0 to " + last + ".");
      }
      for (int i = 0; i < lines.size() && i <= captureInputUntilIndex; i++) {
        if (!lines.get(i).source().isEmpty()) {
          throw context.elementError(
              "lines",
              i,
              "ghe.prompt.input_line",
              Map.of("index", Integer.toString(i)),
              "expected an empty string for a captured sign line.");
        }
      }
    }
  }
}

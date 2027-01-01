package io.github.fishingnetstudios.ghe.interaction.text;

import static org.junit.jupiter.api.Assertions.*;

import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.Dictionary;
import io.github.fishingnetstudios.config.NamingPolicy;
import io.github.fishingnetstudios.config.SchemalessDictionary;
import io.github.fishingnetstudios.ghe.config.ConfigException;
import io.github.fishingnetstudios.ghe.config.ConfigLoader;
import io.github.fishingnetstudios.ghe.config.adapter.GheAdapters;
import io.github.fishingnetstudios.ghe.config.model.TextPromptConfig;
import io.github.fishingnetstudios.ghe.interaction.Medium;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TextPromptTest {
  @TempDir Path directory;

  private TextPromptSelector load(String yaml, boolean kebab) throws IOException {
    ConfigFactory factory =
        GheAdapters.register(new ConfigFactory.Builder())
            .useNamingPolicy(kebab ? NamingPolicy.KEBAB_CASE : NamingPolicy.DEFAULT)
            .build();
    Path file = Files.writeString(directory.resolve("prompt.yml"), yaml);
    return new ConfigLoader(factory)
        .load(file, TextPromptConfig.class)
        .render(Placeholder.unparsed("subject", "dog"));
  }

  @Test
  void instructionsBelongToTheSelectedMedium() throws IOException {
    for (boolean kebab : List.of(false, true)) {
      List<TextPrompt> prompts =
          load(
                  """
                  mediums: [sign, book, chat, command]
                  sign: {messages: ['Sign']}
                  book: {messages: ['Book']}
                  chat: {ordinary: true, messages: ['Chat']}
                  command: {messages: ['<reply>Click here</reply>']}
                  """,
                  kebab)
              .prompts();
      assertEquals(
          List.of(Component.text("Sign")),
          assertInstanceOf(SignPrompt.class, prompts.get(0)).messages());
      assertEquals(
          List.of(Component.text("Book")),
          assertInstanceOf(BookPrompt.class, prompts.get(1)).messages());
      assertEquals(
          List.of(Component.text("Chat")),
          assertInstanceOf(ChatPrompt.class, prompts.get(2)).messages());
      ClickEvent click = ClickEvent.suggestCommand("/warps reply token ");
      assertEquals(
          List.of(Component.text("Click here").clickEvent(click)),
          assertInstanceOf(CommandPrompt.class, prompts.get(3)).instructions(click));
      List<TextPrompt> legacy =
          load("mediums: [sign, book, command]\nchat: {messages: ['Old']}", kebab).prompts();
      assertTrue(assertInstanceOf(SignPrompt.class, legacy.get(0)).messages().isEmpty());
      assertEquals(
          List.of(Component.text("Old")),
          assertInstanceOf(BookPrompt.class, legacy.get(1)).messages());
      assertEquals(
          List.of(Component.text("Old")),
          assertInstanceOf(CommandPrompt.class, legacy.get(2)).messages());
      assertTrue(
          assertInstanceOf(
                  BookPrompt.class,
                  load("mediums: [book]\nbook: {messages: []}", kebab).prompts().getFirst())
              .messages()
              .isEmpty());
      ConfigException invalid =
          assertThrows(ConfigException.class, () -> load("sign: {messages: {bad: value}}", kebab));
      assertTrue(invalid.getMessage().contains("sign.messages"));
    }
  }

  @Test
  void mediumEnumsRoundTripInOrderAndRejectUnknownEntries() throws IOException {
    for (boolean kebab : List.of(false, true)) {
      ConfigFactory factory =
          GheAdapters.register(new ConfigFactory.Builder())
              .useNamingPolicy(kebab ? NamingPolicy.KEBAB_CASE : NamingPolicy.DEFAULT)
              .build();
      Path file =
          Files.writeString(
              directory.resolve("prompt.yml"),
              "mediums: [BoOk, sign, chat, command]\n"
                  + "chat: {ordinary: true}\n"
                  + "book: {title: 'Pet story', messages: [Book]}\n"
                  + "sign: {messages: [Sign]}\n"
                  + "command: {messages: [Command]}");
      TextPromptConfig settings = new ConfigLoader(factory).load(file, TextPromptConfig.class);
      Dictionary normalized = new SchemalessDictionary();
      factory.getNormalizer().normalizeToDictionary(settings, normalized);
      TextPromptConfig restored =
          (TextPromptConfig)
              factory.getDenormalizer().denormalize(normalized, TextPromptConfig.class);
      assertEquals(
          List.of(Medium.BOOK, Medium.SIGN, Medium.CHAT, Medium.COMMAND),
          restored.render().mediums());
      assertEquals(
          Component.text("Pet story"),
          assertInstanceOf(BookPrompt.class, restored.render().prompts().getFirst()).bookTitle());
      assertEquals(settings.render().prompts(), restored.render().prompts());
      assertEquals(List.of(Medium.COMMAND), load("{}", kebab).mediums());
      assertThrows(ConfigException.class, () -> load("mediums: []", kebab));
      ConfigException menu =
          assertThrows(ConfigException.class, () -> load("mediums: [command, MeNu]", kebab));
      assertTrue(menu.getMessage().contains("mediums[1]"), menu.getMessage());
      ConfigException invalid =
          assertThrows(ConfigException.class, () -> load("mediums: [book, unknown]", kebab));
      DialogPrompt dialog =
          assertInstanceOf(
              DialogPrompt.class, load("mediums: [DiAlOg, book]", kebab).prompts().getFirst());
      assertEquals(0, dialog.timeoutTicks());
      String timeout = kebab ? "timeout-ticks" : "timeoutTicks";
      assertEquals(
          55,
          load("mediums: [dialog]\ndialog: {" + timeout + ": 55}", kebab)
              .prompts()
              .getFirst()
              .timeoutTicks());
      assertThrows(
          ConfigException.class,
          () -> load("mediums: [book, dialog]\ndialog: {" + timeout + ": 0}", kebab));
      assertTrue(invalid.getMessage().contains("mediums[1]"), invalid.getMessage());
    }
  }

  private SignPrompt sign(String yaml, boolean kebab) throws IOException {
    return assertInstanceOf(
        SignPrompt.class, load("mediums: [sign]\n" + yaml, kebab).prompts().getFirst());
  }

  @Test
  void omittedAndEmptyLinesAlwaysCaptureFirstLine() throws IOException {
    for (String sign : List.of("{}", "{lines: []}", "{lines: ['']}", "{lines: ['', '^ Name']}")) {
      SignPrompt prompt = sign("sign: " + sign, true);
      assertEquals(0, prompt.captureInputUntilIndex());
      assertEquals(Component.empty(), prompt.signLine(0));
      assertEquals(Component.empty(), prompt.signLine(3));
      assertEquals(
          "Buddy", prompt.capture(List.of(Component.text("Buddy"), Component.text("^ Name"))));
    }
  }

  @Test
  void inclusiveCapturePreservesNewlinesAndExcludesHints() throws IOException {
    for (boolean kebab : List.of(false, true)) {
      String key = kebab ? "capture-input-until-index" : "captureInputUntilIndex";
      String prefix = "sign:\n  lines: ['', '', '', 'hint']\n  " + key + ": ";
      List<Component> submitted =
          List.of(
              Component.text("one"),
              Component.empty(),
              Component.text("three"),
              Component.text("hint"));
      assertEquals("one\n\nthree", sign(prefix + 2, kebab).capture(submitted));
      assertEquals(
          "one\n\nthree\nhint", sign(prefix.replace("hint", "") + 3, kebab).capture(submitted));
      for (String invalid : List.of(prefix + -1, prefix + 4, "sign: {" + key + ": 1}")) {
        ConfigException failure = assertThrows(ConfigException.class, () -> load(invalid, kebab));
        assertTrue(failure.getMessage().contains(key), failure.getMessage());
      }
    }
  }

  @Test
  void rejectOversizedSignsAndNonemptyInputAtEveryCapturedIndex() throws IOException {
    for (boolean kebab : List.of(false, true)) {
      String key = kebab ? "capture-input-until-index" : "captureInputUntilIndex";
      ConfigException size =
          assertThrows(
              ConfigException.class, () -> load("sign: {lines: ['', '', '', '', '']}", kebab));
      assertTrue(size.getMessage().contains("sign.lines"));
      for (int i = 0; i < 4; i++) {
        String[] lines = {"''", "''", "''", "''"};
        lines[i] = List.of("'hint'", "' '", "'<red>'", "'<subject>'").get(i);
        String yaml = "sign: {lines: [" + String.join(", ", lines) + "], " + key + ": 3}";
        ConfigException failure = assertThrows(ConfigException.class, () -> load(yaml, kebab));
        assertTrue(failure.getMessage().contains("sign.lines[" + i + "]"), failure.getMessage());
      }
      assertThrows(ConfigException.class, () -> load("sign: {lines: ['hint']}", kebab));
    }
  }

  @Test
  void selectorCopiesAlternativesAndKeepsPerPromptSettings() {
    List<Component> messages = new java.util.ArrayList<>(List.of(Component.text("Reply")));
    List<TextPrompt> choices =
        new java.util.ArrayList<>(
            List.of(new CommandPrompt(messages, 32, 100), new ChatPrompt(messages, 64, 200)));
    TextPromptSelector selector = new TextPromptSelector(choices);
    choices.clear();
    messages.clear();
    assertEquals(List.of(Medium.COMMAND, Medium.CHAT), selector.mediums());
    CommandPrompt command = assertInstanceOf(CommandPrompt.class, selector.prompts().getFirst());
    assertEquals(List.of(Component.text("Reply")), command.messages());
    assertEquals(32, command.maxLength());
    assertEquals(200, selector.prompts().getLast().timeoutTicks());
    assertThrows(IllegalArgumentException.class, () -> new TextPromptSelector(List.of()));
    assertThrows(IllegalArgumentException.class, () -> new ChatPrompt(List.of(), 0, 200));
    assertThrows(
        IllegalArgumentException.class, () -> new BookPrompt(Component.empty(), List.of(), 32, 0));
  }

  @Test
  void javaConstructionEnforcesSignLayout() {
    Component blank = Component.empty();
    Component hint = Component.text("Name");
    assertThrows(
        IllegalArgumentException.class, () -> new SignPrompt(List.of(blank, hint), 1, 64, 200));
    assertThrows(
        IllegalArgumentException.class,
        () -> new SignPrompt(List.of(blank, blank, blank, blank, hint), 0, 64, 200));
  }

  @Test
  void bindOnlyMarkedPartsAndKeepOtherCommands() throws IOException {
    CommandPrompt prompt =
        assertInstanceOf(
            CommandPrompt.class,
            load(
                    """
                    chat:
                      messages:
                        - "Name your <subject>"
                        - "Please <reply>click</reply> here"
                        - "<click:suggest_command:'/help'>Help</click>"
                    """,
                    true)
                .prompts()
                .getFirst());
    ClickEvent reply = ClickEvent.suggestCommand("/pets reply token ");
    List<Component> lines = prompt.instructions(reply);
    assertEquals(Component.text("Name your dog"), lines.getFirst());
    assertNull(lines.get(1).clickEvent());
    assertTrue(
        lines.get(1).children().stream().anyMatch(child -> reply.equals(child.clickEvent())));
    assertEquals(ClickEvent.suggestCommand("/help"), lines.getLast().clickEvent());
    assertTrue(
        prompt.instructions(null).get(1).children().stream()
            .allMatch(child -> child.clickEvent() == null));
    assertNotEquals(lines, prompt.instructions(ClickEvent.suggestCommand("/pets reply other ")));
    assertEquals(
        reply,
        new CommandPrompt(List.of(Component.text("Click")), 64, 200)
            .instructions(reply)
            .getFirst()
            .clickEvent());
  }
}

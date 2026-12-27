package io.github.fishingnetstudios.ghe.interaction;

import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.Dictionary;
import io.github.fishingnetstudios.config.NamingPolicy;
import io.github.fishingnetstudios.config.SchemalessDictionary;
import io.github.fishingnetstudios.ghe.config.ConfigException;
import io.github.fishingnetstudios.ghe.config.ConfigLoader;
import io.github.fishingnetstudios.ghe.config.adapter.GheAdapters;
import io.github.fishingnetstudios.ghe.config.model.TextPromptConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class TextPromptTest {
    @TempDir Path directory;

    private TextPrompt load(String yaml, boolean kebab) throws IOException {
        ConfigFactory factory = GheAdapters.register(new ConfigFactory.Builder())
                .useNamingPolicy(kebab ? NamingPolicy.KEBAB_CASE : NamingPolicy.DEFAULT).build();
        Path file = Files.writeString(directory.resolve("prompt.yml"), yaml);
        return new ConfigLoader(factory).load(file, TextPromptConfig.class)
                .render(Placeholder.unparsed("subject", "dog"));
    }

    @Test
    void mediumEnumsRoundTripInOrderAndRejectUnknownEntries() throws IOException {
        for (boolean kebab : List.of(false, true)) {
            ConfigFactory factory = GheAdapters.register(new ConfigFactory.Builder())
                    .useNamingPolicy(kebab ? NamingPolicy.KEBAB_CASE : NamingPolicy.DEFAULT).build();
            Path file = Files.writeString(directory.resolve("prompt.yml"),
                    "mediums: [BoOk, sign, chat, command]\nchat: {ordinary: true}\nbook: {title: 'Pet story'}");
            TextPromptConfig settings = new ConfigLoader(factory).load(file, TextPromptConfig.class);
            Dictionary normalized = new SchemalessDictionary();
            factory.getNormalizer().normalizeToDictionary(settings, normalized);
            TextPromptConfig restored = (TextPromptConfig) factory.getDenormalizer()
                    .denormalize(normalized, TextPromptConfig.class);
            assertEquals(List.of(TextPrompt.Medium.BOOK, TextPrompt.Medium.SIGN,
                    TextPrompt.Medium.CHAT, TextPrompt.Medium.COMMAND), restored.render().mediums());
            assertEquals(Component.text("Pet story"), restored.render().bookTitle());
            assertEquals(List.of(TextPrompt.Medium.COMMAND), load("{}", kebab).mediums());
            assertThrows(ConfigException.class, () -> load("mediums: []", kebab));
            ConfigException invalid = assertThrows(ConfigException.class,
                    () -> load("mediums: [book, dialog]", kebab));
            assertTrue(invalid.getMessage().contains("mediums[1]"), invalid.getMessage());
        }
    }

    @Test
    void omittedAndEmptyLinesAlwaysCaptureFirstLine() throws IOException {
        for (String sign : List.of("{}", "{lines: []}", "{lines: ['']}", "{lines: ['', '^ Name']}")) {
            TextPrompt prompt = load("sign: " + sign, true);
            assertEquals(0, prompt.captureInputUntilIndex());
            assertEquals(Component.empty(), prompt.signLine(0));
            assertEquals(Component.empty(), prompt.signLine(3));
            assertEquals("Buddy", prompt.capture(List.of(Component.text("Buddy"), Component.text("^ Name"))));
        }
    }

    @Test
    void inclusiveCapturePreservesNewlinesAndExcludesHints() throws IOException {
        for (boolean kebab : List.of(false, true)) {
            String key = kebab ? "capture-input-until-index" : "captureInputUntilIndex";
            String prefix = "sign:\n  lines: ['', '', '', 'hint']\n  " + key + ": ";
            List<Component> submitted = List.of(Component.text("one"), Component.empty(),
                    Component.text("three"), Component.text("hint"));
            assertEquals("one\n\nthree", load(prefix + 2, kebab).capture(submitted));
            assertEquals("one\n\nthree\nhint", load(prefix.replace("hint", "") + 3, kebab).capture(submitted));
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
            ConfigException size = assertThrows(ConfigException.class,
                    () -> load("sign: {lines: ['', '', '', '', '']}", kebab));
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
    void javaConstructionEnforcesSignLayout() {
        Component blank = Component.empty();
        Component hint = Component.text("Name");
        assertThrows(IllegalArgumentException.class, () -> new TextPrompt(List.of(TextPrompt.Medium.SIGN),
                blank, List.of(), List.of(blank, hint), 1, 64, 200));
        assertThrows(IllegalArgumentException.class, () -> new TextPrompt(List.of(TextPrompt.Medium.SIGN),
                blank, List.of(), List.of(blank, blank, blank, blank, hint), 0, 64, 200));
    }

    @Test
    void bindOnlyMarkedPartsAndKeepOtherCommands() throws IOException {
        TextPrompt prompt = load("""
                chat:
                  messages:
                    - "Name your <subject>"
                    - "Please <reply>click</reply> here"
                    - "<click:suggest_command:'/help'>Help</click>"
                """, true);
        ClickEvent reply = ClickEvent.suggestCommand("/pets reply token ");
        List<Component> lines = prompt.instructions(reply);
        assertEquals(Component.text("Name your dog"), lines.getFirst());
        assertNull(lines.get(1).clickEvent());
        assertTrue(lines.get(1).children().stream().anyMatch(child -> reply.equals(child.clickEvent())));
        assertEquals(ClickEvent.suggestCommand("/help"), lines.getLast().clickEvent());
        assertTrue(prompt.instructions(null).get(1).children().stream().allMatch(child -> child.clickEvent() == null));
        assertNotEquals(lines, prompt.instructions(ClickEvent.suggestCommand("/pets reply other ")));
        assertEquals(reply, load("chat: {messages: ['Click']}", true).instructions(reply).getFirst().clickEvent());
    }
}

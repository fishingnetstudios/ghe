package io.github.fishingnetstudios.ghe.interaction.menu;

import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.NamingPolicy;
import io.github.fishingnetstudios.ghe.config.ConfigException;
import io.github.fishingnetstudios.ghe.config.ConfigLoader;
import io.github.fishingnetstudios.ghe.config.adapter.GheAdapters;
import io.github.fishingnetstudios.ghe.config.model.MenuConfig;
import io.github.fishingnetstudios.ghe.config.model.TextPromptConfig;
import io.github.fishingnetstudios.ghe.interaction.Medium;
import io.github.fishingnetstudios.ghe.interaction.text.TextPromptSelector;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;
import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class MenuTest {
    @TempDir Path directory;

    private ConfigLoader loader(UnaryOperator<String> policy) {
        return new ConfigLoader(GheAdapters.register(new ConfigFactory.Builder()).useNamingPolicy(policy).build());
    }

    @Test
    void symbolsMetadataAndPromptPreferences() throws IOException {
        for (UnaryOperator<String> policy : List.of(NamingPolicy.DEFAULT, NamingPolicy.KEBAB_CASE)) {
            ConfigLoader loader = loader(policy);
            Path file = Files.writeString(directory.resolve("menu.yml"), """
                    title: Pets
                    layout: ["..D.D...."]
                    metadata:
                      pets:count: {integer: 0}
                    components:
                      D:
                        action: pets:dog
                        editable: {place: false, limit: 1}
                        metadata:
                          pets:type: {string: dog}
                    """);
            MenuConfig model = loader.load(file, MenuConfig.class);
            assertThrows(IllegalArgumentException.class, () -> model.builder().build());
            Menu<String> menu = model.<String>builder().action("pets:dog", click -> Menu.Decision.stay()).build();
            assertEquals(0, menu.metadata.get(NamespacedKey.fromString("pets:count"), Integer.class));
            assertEquals(Medium.MENU, menu.medium());
            MenuSession<String> session = menu.session();
            assertSame(session.cell(2), session.cell(4));
            assertNotEquals(session.address(2), session.address(4));
            assertFalse(session.cell(2).rules().place());
            assertEquals("dog", session.cell(2).metadata().get(NamespacedKey.fromString("pets:type"), String.class));
            String field = policy == NamingPolicy.DEFAULT ? "maxLength" : "max-length";
            Files.writeString(file, "mediums: [SIGN, book, chat]\n" + field + ": 32");
            TextPromptSelector prompt = loader.load(file, TextPromptConfig.class).render();
            assertEquals(32, prompt.prompts().getFirst().maxLength());
            assertEquals(List.of(Medium.SIGN, Medium.BOOK, Medium.COMMAND), prompt.mediums());
            Files.writeString(file, "mediums: [chat]\nchat: {ordinary: true}");
            assertEquals(List.of(Medium.CHAT), loader.load(file, TextPromptConfig.class).render().mediums());
            Files.writeString(file, field + ": 0");
            assertThrows(ConfigException.class, () -> loader.load(file, TextPromptConfig.class));
        }
    }

    @Test
    void rejectAmbiguityAndEditableControls() throws IOException {
        Path file = Files.writeString(directory.resolve("bad.yml"), """
                title: Pets
                layout: ["..D.D...."]
                components:
                  D:
                    action: ghe:next-page
                    editable: {take: true}
                """);
        assertThrows(ConfigException.class, () -> loader(NamingPolicy.DEFAULT).load(file, MenuConfig.class));
        assertThrows(IllegalArgumentException.class, () -> Menu.builder(Component.empty(), "D........")
                .cell('D', new Menu.Cell(player -> null, "ghe:next-page", Metadata.EMPTY, null, null, null)).build());
        assertThrows(IllegalArgumentException.class, () -> Menu.key("dog:"));
        assertThrows(IllegalArgumentException.class, () -> Menu.key("Pets:dog"));
    }

    @Test
    void independentKeyedAndPositionalRegions() {
        Region.Entry apple = new Region.Entry("apple", player -> null, Metadata.EMPTY);
        Region.Entry pear = new Region.Entry("pear", player -> null, Metadata.EMPTY);
        Region.Entry lime = new Region.Entry("lime", player -> null, Metadata.EMPTY);
        Menu<String> menu = Menu.<String>builder(Component.empty(), "KKP......")
                .cell('K', new Menu.Cell(player -> null, null, Metadata.EMPTY, null, "pets:key", null))
                .cell('P', new Menu.Cell(player -> null, null, Metadata.EMPTY, null, "pets:index", null))
                .region("pets:key", Region.eager(true, player -> List.of()))
                .region("pets:index", Region.eager(false, player -> List.of()))
                .build();
        MenuSession<String> session = menu.session();
        session.edit("pets:key", entries -> entries.addAll(List.of(apple, pear, lime)));
        session.edit("pets:index", entries -> entries.add(apple));
        assertEquals("0", session.address(2).key());
        MenuSession.Address first = session.address(0);
        session.filter("pets:key", entry -> entry != apple);
        assertEquals("pear", session.address(0).key());
        session.edit("pets:key", entries -> entries.addFirst(entries.removeLast()));
        session.filter("pets:key", entry -> true);
        assertEquals(first, session.address(1));
        assertThrows(IllegalArgumentException.class, () -> session.edit("pets:key", entries -> entries.add(apple)));
        assertEquals(first, session.address(1));
        assertNull(menu.session().address(0));
        session.edit("pets:key", List::clear);
        assertNull(session.address(0));
        assertEquals("0", session.address(2).key());
    }

    @Test
    void metadataDefensivelyCopies() {
        NamespacedKey key = NamespacedKey.fromString("pets:ids");
        int[] ids = {1, 2};
        Metadata data = new Metadata(Map.of(key, ids));
        ids[0] = 3;
        data.get(key, int[].class)[1] = 4;
        assertArrayEquals(new int[]{1, 2}, data.get(key, int[].class));
        assertThrows(IllegalArgumentException.class, () -> new Metadata(Map.of(key, Double.NaN)));
    }
}

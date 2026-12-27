package io.github.fishingnetstudios.ghe.interaction.menu;

import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.NamingPolicy;
import io.github.fishingnetstudios.ghe.config.ConfigException;
import io.github.fishingnetstudios.ghe.config.ConfigLoader;
import io.github.fishingnetstudios.ghe.config.adapter.GheAdapters;
import io.github.fishingnetstudios.ghe.config.model.MenuConfig;
import io.github.fishingnetstudios.ghe.config.model.TextPromptConfig;
import io.github.fishingnetstudios.ghe.interaction.Medium;
import io.github.fishingnetstudios.ghe.interaction.menu.MenuSession.Address;
import io.github.fishingnetstudios.ghe.interaction.text.TextPromptSelector;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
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
    void naturalOrderAgreesWithIdentityAcrossAddressKinds() {
        List<Address> ordered = List.of(new Address.Fixed(2), new Address.Fixed(10),
                new Address.Keyed("pets:a", "z"), new Address.Positional("pets:b", 2),
                new Address.Positional("pets:b", 10), new Address.Keyed("pets:b", "01"),
                new Address.Keyed("pets:b", "1"), new Address.Keyed("pets:b", "Cat"),
                new Address.Keyed("pets:b", "cat"));
        TreeSet<Address> sorted = new TreeSet<>(ordered.reversed());
        assertEquals(ordered, List.copyOf(sorted));
        assertEquals(new HashSet<>(ordered), sorted);
        for (int i = 0; i < ordered.size(); i++) {
            Address left = ordered.get(i);
            for (int j = 0; j < ordered.size(); j++) {
                Address right = ordered.get(j);
                assertEquals(Integer.compare(i, j), Integer.signum(left.compareTo(right)));
                assertEquals(left.equals(right), left.compareTo(right) == 0);
            }
        }
        assertFalse(sorted.add(new Address.Keyed("pets:b", "01")));
        assertFalse(sorted.add(new Address.Fixed(10)));
        assertFalse(sorted.add(new Address.Positional("pets:b", 2)));
    }

    @Test
    void invalidAddressesAreRejectedAtConstruction() {
        assertThrows(IllegalArgumentException.class, () -> new Address.Fixed(-1));
        assertThrows(IllegalArgumentException.class, () -> new Address.Fixed(54));
        assertThrows(IllegalArgumentException.class, () -> new Address.Positional("pets:list", -1));
        assertThrows(IllegalArgumentException.class, () -> new Address.Positional("list", 0));
        assertThrows(IllegalArgumentException.class, () -> new Address.Keyed("Pets:list", "apple"));
        assertThrows(IllegalArgumentException.class, () -> new Address.Keyed("pets:list", " "));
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
        assertEquals(new Address.Fixed(3), session.address(3));
        assertThrows(IllegalStateException.class, () -> session.removeEntry("pets:key", "apple"));
        assertEquals(new Address.Positional("pets:index", 0), session.address(2));
        session.edit("pets:index", entries -> entries.add(pear));
        session.filter("pets:index", entry -> entry == pear);
        assertEquals(new Address.Positional("pets:index", 1), session.address(2));
        session.filter("pets:index", entry -> true);
        Address first = session.address(0);
        session.filter("pets:key", entry -> entry != apple);
        assertEquals(new Address.Keyed("pets:key", "pear"), session.address(0));
        session.edit("pets:key", entries -> entries.addFirst(entries.removeLast()));
        session.filter("pets:key", entry -> true);
        assertEquals(first, session.address(1));
        assertThrows(IllegalArgumentException.class, () -> session.edit("pets:key", entries -> entries.add(apple)));
        assertEquals(first, session.address(1));
        assertNull(menu.session().address(0));
        session.edit("pets:key", List::clear);
        assertNull(session.address(0));
        assertEquals(new Address.Positional("pets:index", 0), session.address(2));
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

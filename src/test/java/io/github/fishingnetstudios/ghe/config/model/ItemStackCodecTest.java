package io.github.fishingnetstudios.ghe.config.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import org.bukkit.NamespacedKey;
import org.junit.jupiter.api.Test;

final class ItemStackCodecTest {
  @Test
  void preservesNestedValuesAndExplicitRemoval() {
    Map<NamespacedKey, String> patch =
        ItemStackCodec.parse(
            """
            [minecraft:custom_data={list:[1,2],label:'a,b=c'},!minecraft:food,minecraft:damage=5]\
            """);
    assertEquals("{list:[1,2],label:'a,b=c'}", patch.get(NamespacedKey.minecraft("custom_data")));
    assertEquals("@remove", patch.get(NamespacedKey.minecraft("food")));
    assertEquals("5", patch.get(NamespacedKey.minecraft("damage")));
    assertTrue(ItemStackCodec.parse("[]").isEmpty());
  }

  @Test
  void preservesLiteralTemplateTags() {
    net.kyori.adventure.text.Component name =
        net.kyori.adventure.text.Component.text("<warp> & <red>");
    String source = ItemStackCodec.template(name);
    assertEquals(
        name,
        new io.github.fishingnetstudios.ghe.text.TextTemplate(source)
            .render(
                net.kyori.adventure.text.minimessage.tag.resolver.Placeholder.unparsed(
                    "warp", "market")));
  }

  @Test
  void rejectsIncompletePatchesAndInvalidSnapshots() {
    for (String patch : java.util.List.of("[a={]", "[a=1,a=2]", "[a=]", "[b]"))
      assertThrows(IllegalArgumentException.class, () -> ItemStackCodec.parse(patch));
    for (String value : java.util.List.of("", "!", "a".repeat(1500000)))
      assertThrows(IllegalArgumentException.class, () -> ItemStackCodec.decode(value));
  }
}

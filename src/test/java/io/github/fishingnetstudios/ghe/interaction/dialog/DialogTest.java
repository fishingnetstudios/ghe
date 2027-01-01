package io.github.fishingnetstudios.ghe.interaction.dialog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.NamingPolicy;
import io.github.fishingnetstudios.config.SchemalessDictionary;
import io.github.fishingnetstudios.ghe.config.ConfigException;
import io.github.fishingnetstudios.ghe.config.ConfigLoader;
import io.github.fishingnetstudios.ghe.config.adapter.GheAdapters;
import io.github.fishingnetstudios.ghe.config.model.dialog.DialogConfig;
import io.github.fishingnetstudios.ghe.config.model.dialog.input.BooleanInputConfig;
import io.github.fishingnetstudios.ghe.config.model.dialog.input.DialogInputConfig;
import io.github.fishingnetstudios.ghe.config.model.dialog.input.NumberRangeInputConfig;
import io.github.fishingnetstudios.ghe.config.model.dialog.input.SingleOptionInputConfig;
import io.github.fishingnetstudios.ghe.config.model.dialog.input.TextInputConfig;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.AfterAction;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Cancel;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Submit;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Type;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogInput.Range;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogInput.Text;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DialogTest {
  @TempDir Path folder;
  private static final Component LABEL = Component.text("Test");
  private static final String YAML =
      """
      type: MULTI_action
      title: Form
      body: [{type: plain_message, contents: Help}]
      inputs:
        - {type: text, key: MyName, label: Name, initial: '', maxLength: 12}
        - {type: boolean, key: shared, label: Public, initial: false}
        - {type: number_range, key: seconds, label: Seconds, start: 20, end: 0, step: 2, initial: 0}
        - type: single_option
          key: category
          label: Category
          options: [{id: Town, initial: true}, {id: Shop}]
      actions:
        - {label: OK, action: {type: submit, id: Create}}
        - {label: Copy, action: {type: copy_to_clipboard, value: test}}
      exitAction: {label: Back, action: {type: cancel}}
      """;

  @Test
  void inputShapesAreFactoryScoped() throws Exception {
    ConfigFactory factory = GheAdapters.register(new ConfigFactory.Builder()).build();
    ConfigFactory other = GheAdapters.register(new ConfigFactory.Builder()).build();
    GheAdapters.registerShapes(factory);
    Path file =
        Files.writeString(
            folder.resolve("inputs.yml"), YAML.replace("type: text", "type: ' TeXt '"));
    ConfigException missing =
        assertThrows(
            ConfigException.class, () -> new ConfigLoader(other).load(file, DialogConfig.class));
    assertEquals("type", missing.propertyPath());
    List<Class<?>> shapes = new ArrayList<>();
    ConfigLoader loader =
        new ConfigLoader(factory)
            .withValidator(
                DialogInputConfig.class, (input, context) -> shapes.add(input.getClass()));
    DialogDefinition screen = loader.load(file, DialogConfig.class).render();
    assertEquals(
        List.of(
            TextInputConfig.class,
            BooleanInputConfig.class,
            NumberRangeInputConfig.class,
            SingleOptionInputConfig.class),
        shapes);
    assertEquals(0f, assertInstanceOf(Range.class, screen.inputs().get(2)).initial());
    Files.writeString(file, YAML.replace("step: 2, initial: 0", "step: 2"));
    assertNull(
        assertInstanceOf(
                Range.class, loader.load(file, DialogConfig.class).render().inputs().get(2))
            .initial());
  }

  @Test
  void rejectWrongInputPropertiesBeforeMapping() throws Exception {
    for (UnaryOperator<String> policy : List.of(NamingPolicy.DEFAULT, NamingPolicy.KEBAB_CASE)) {
      ConfigFactory factory =
          GheAdapters.register(new ConfigFactory.Builder()).useNamingPolicy(policy).build();
      GheAdapters.registerShapes(factory);
      ConfigLoader loader = new ConfigLoader(factory);
      String limit = policy.apply("maxLength");
      Path file = folder.resolve("wrong.yml");
      String prefix =
          "type: notice\n"
              + "title: Inputs\n"
              + "inputs:\n"
              + "  - {type: text, key: first, label: First}\n"
              + "  - {key: second, label: Second, ";
      Map<String, String> invalid =
          Map.ofEntries(
              Map.entry("width: 40", "type"),
              Map.entry("type: unknown", "type"),
              Map.entry("type: true", "type"),
              Map.entry("type: boolean, " + limit + ": 4", limit),
              Map.entry("type: boolean, width: 50", "width"),
              Map.entry("type: boolean, initial: 'false'", "initial"),
              Map.entry("type: text, initial: 2", "initial"),
              Map.entry("type: text, step: 1", "step"),
              Map.entry("type: single_option, initial: true", "initial"),
              Map.entry("type: single_option, options: []", "options"),
              Map.entry("type: number_range, start: 0", "end"),
              Map.entry("type: number_range, start: 0, end: 2, initial: '1'", "initial"));
      for (Map.Entry<String, String> entry : invalid.entrySet()) {
        Files.writeString(file, prefix + entry.getKey() + "}\n");
        ConfigException error =
            assertThrows(
                ConfigException.class, () -> loader.load(file, DialogConfig.class), entry.getKey());
        assertEquals("inputs[1]." + entry.getValue(), error.propertyPath(), entry.getKey());
      }
    }
  }

  @Test
  void nestedLimits() throws Exception {
    ConfigFactory factory =
        GheAdapters.register(new ConfigFactory.Builder())
            .useNamingPolicy(NamingPolicy.KEBAB_CASE)
            .build();
    GheAdapters.registerShapes(factory);
    ConfigLoader loader = new ConfigLoader(factory);
    Path file = folder.resolve("limits.yml");
    String valid =
        """
        type: notice
        title: Limits
        body:
          - {type: plain_message, contents: Hello, width: 1024}
          - {type: item, item: {material: minecraft:stone}, width: 256, height: 256, description: {contents: Details, width: 1024}}
        inputs:
          - {type: text, key: name, label: Name, width: 1, max-length: 2, initial: '😀', multiline: {max-lines: 1, height: 512}}
          - {type: number_range, key: amount, label: Amount, start: 0, end: 1, step: 0.25}
        button: {label: OK, width: 1024, action: {type: submit, id: save}}
        """;
    loader.prepare(Files.writeString(file, valid), DialogConfig.class);
    Map<String, String> invalid =
        Map.ofEntries(
            Map.entry("body[0].width", valid.replace("Hello, width: 1024", "Hello, width: 1025")),
            Map.entry("body[1].width", valid.replace("width: 256", "width: 257")),
            Map.entry("body[1].height", valid.replace("height: 256", "height: 257")),
            Map.entry(
                "body[1].description.width",
                valid.replace("Details, width: 1024", "Details, width: 1025")),
            Map.entry("inputs[0].key", valid.replace("key: name", "key: ''")),
            Map.entry("inputs[0].width", valid.replace("Name, width: 1,", "Name, width: 0,")),
            Map.entry("inputs[0].max-length", valid.replace("max-length: 2", "max-length: 0")),
            Map.entry(
                "inputs[0].multiline.max-lines", valid.replace("max-lines: 1", "max-lines: 0")),
            Map.entry("inputs[0].multiline.height", valid.replace("height: 512", "height: 513")),
            Map.entry("button.width", valid.replace("OK, width: 1024", "OK, width: 1025")),
            Map.entry("button.action.id", valid.replace("id: save", "id: '  '")));
    for (Map.Entry<String, String> entry : invalid.entrySet()) {
      Files.writeString(file, entry.getValue());
      ConfigException error =
          assertThrows(
              ConfigException.class,
              () -> loader.prepare(file, DialogConfig.class),
              entry.getKey());
      assertEquals(entry.getKey(), error.propertyPath());
    }
  }

  @Test
  void schemaAndResponse() throws Exception {
    for (boolean kebab : List.of(false, true)) {
      ConfigFactory factory =
          GheAdapters.register(new ConfigFactory.Builder())
              .useNamingPolicy(kebab ? NamingPolicy.KEBAB_CASE : NamingPolicy.DEFAULT)
              .build();
      GheAdapters.registerShapes(factory);
      ConfigLoader loader = new ConfigLoader(factory);
      String yaml =
          kebab
              ? YAML.replace("maxLength", "max-length").replace("exitAction", "exit-action")
              : YAML;
      Path file = Files.writeString(folder.resolve("dialog.yml"), yaml);
      DialogConfig config = loader.load(file, DialogConfig.class);
      DialogDefinition screen = config.render();
      assertEquals(0, screen.timeoutTicks());
      assertInstanceOf(Cancel.class, screen.exitAction().action());
      assertEquals(new Submit("Create"), screen.actions().getFirst().action());
      SchemalessDictionary normalized = new SchemalessDictionary();
      factory.getNormalizer().normalizeToDictionary(config, normalized);
      DialogConfig copy =
          (DialogConfig) factory.getDenormalizer().denormalize(normalized, DialogConfig.class);
      assertEquals(screen, copy.render());
      Map<String, Object> raw =
          new HashMap<>(Map.of("MyName", "", "shared", false, "seconds", 0f, "category", "Town"));
      DialogResponse response = new DialogResponse("Create", screen.inputs(), raw);
      raw.put("MyName", "changed");
      assertEquals("", response.text("MyName"));
      assertFalse(response.bool("shared"));
      assertEquals(0f, response.number("seconds"));
      assertEquals("Town", response.option("category"));
      assertThrows(IllegalArgumentException.class, () -> response.text("category"));
      assertThrows(UnsupportedOperationException.class, () -> response.values().clear());
      for (Object invalid : List.of(3f, Float.NaN, Float.POSITIVE_INFINITY, 21f, "2", 2)) {
        raw.put("seconds", invalid);
        assertThrows(
            IllegalArgumentException.class,
            () -> new DialogResponse("Create", screen.inputs(), raw));
      }
      for (String broken :
          List.of(
              yaml.replace("initial: false", "initial: 'false'"),
              yaml.replace("key: shared", "key: MyName"),
              yaml.replace("id: Shop", "id: Town"),
              yaml.replace("step: 2", "step: 0"),
              yaml.replace("start: 20", "start: 1e999"),
              yaml.replace("type: submit", "type: unsupported"))) {
        Files.writeString(file, broken);
        assertThrows(ConfigException.class, () -> loader.load(file, DialogConfig.class), broken);
      }
      String width = kebab ? "button-width" : "buttonWidth";
      String timeout = kebab ? "timeout-ticks" : "timeoutTicks";
      for (String setting :
          List.of("columns: 0", width + ": 0", width + ": 1025", timeout + ": 0")) {
        Files.writeString(file, yaml + setting + "\n");
        ConfigException error =
            assertThrows(ConfigException.class, () -> loader.load(file, DialogConfig.class));
        assertEquals(setting.substring(0, setting.indexOf(':')), error.propertyPath());
      }
      Files.writeString(file, yaml + "columns: 1\n" + timeout + ": 90\n");
      assertEquals(90, loader.load(file, DialogConfig.class).render().timeoutTicks());
      Files.writeString(file, yaml);
      assertEquals(0, loader.load(file, DialogConfig.class).render().timeoutTicks());
    }
  }

  @Test
  void rangeUsesMidpointAndTextCountsUtf16() {
    Range slider = new Range("x", LABEL, 200, "format", 11, 1, null, 2f);
    assertTrue(slider.accepts(8f));
    assertFalse(slider.accepts(7f));
    Text input = new Text("name", LABEL, 200, true, "", 2, null);
    assertTrue(input.accepts("🐶"));
    assertFalse(input.accepts("🐶a"));
    assertThrows(
        IllegalArgumentException.class,
        () -> DialogDefinition.builder(Type.NOTICE, LABEL).input(input).input(input).build());
    assertThrows(
        IllegalArgumentException.class,
        () -> DialogDefinition.builder(Type.NOTICE, LABEL).afterAction(AfterAction.NONE).build());
    assertThrows(
        IllegalArgumentException.class,
        () -> DialogDefinition.builder(Type.CONFIRMATION, LABEL).build());
  }
}

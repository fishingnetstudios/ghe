package io.github.fishingnetstudios.ghe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.Dictionary;
import io.github.fishingnetstudios.config.NamingPolicy;
import io.github.fishingnetstudios.config.SchemalessDictionary;
import io.github.fishingnetstudios.config.meta.Name;
import io.github.fishingnetstudios.ghe.concurrent.Prepared;
import io.github.fishingnetstudios.ghe.config.ConfigException;
import io.github.fishingnetstudios.ghe.config.ConfigLoader;
import io.github.fishingnetstudios.ghe.config.adapter.GheAdapters;
import io.github.fishingnetstudios.ghe.config.model.AttributeModifierConfig;
import io.github.fishingnetstudios.ghe.config.model.BlockVectorConfig;
import io.github.fishingnetstudios.ghe.config.model.BoundingBoxConfig;
import io.github.fishingnetstudios.ghe.config.model.FireworkEffectConfig;
import io.github.fishingnetstudios.ghe.config.model.ItemStackConfig;
import io.github.fishingnetstudios.ghe.config.model.SoundConfig;
import io.github.fishingnetstudios.ghe.config.model.SpawnRuleConfig;
import io.github.fishingnetstudios.ghe.config.model.item.ItemMetaConfig;
import io.github.fishingnetstudios.ghe.i18n.Diagnostics;
import io.github.fishingnetstudios.ghe.i18n.Translations;
import io.github.fishingnetstudios.ghe.text.TextTemplate;
import io.papermc.paper.datapack.DatapackSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.UnaryOperator;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Color;
import org.bukkit.NamespacedKey;
import org.bukkit.block.spawner.SpawnRule;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class FoundationTest {
  @TempDir private Path directory;

  @Test
  void nestedSchemasRoundTripIndependentlyWithBothNamingPolicies() throws IOException {
    for (boolean kebab : List.of(true, false)) {
      String min = kebab ? "min-block-light" : "minBlockLight";
      String max = kebab ? "max-block-light" : "maxBlockLight";
      String skyMin = kebab ? "min-sky-light" : "minSkyLight";
      String skyMax = kebab ? "max-sky-light" : "maxSkyLight";
      ConfigFactory factory =
          GheAdapters.register(new ConfigFactory.Builder())
              .useNamingPolicy(kebab ? NamingPolicy.KEBAB_CASE : NamingPolicy.DEFAULT)
              .build();
      ConfigLoader loader = new ConfigLoader(factory);
      String yaml = "rule: {%s: 2, %s: 7, %s: 0, %s: 15}".formatted(min, max, skyMin, skyMax);
      RuleSettings initial = loader.load(file("settings.yml", yaml), RuleSettings.class);
      assertEquals(new SpawnRule(2, 7, 0, 15), initial.rule.create());
      Dictionary normalized = new SchemalessDictionary();
      factory.getNormalizer().normalizeToDictionary(initial, normalized);
      Dictionary nested = assertInstanceOf(Dictionary.class, normalized.get("rule"));
      assertEquals(2, nested.get(min));
      assertFalse(nested.containsKey(kebab ? "minBlockLight" : "min-block-light"));
      RuleSettings reloaded =
          (RuleSettings) factory.getDenormalizer().denormalize(normalized, RuleSettings.class);
      assertEquals(initial.rule.create(), reloaded.rule.create());
      ConfigException reversed =
          assertThrows(
              ConfigException.class,
              () ->
                  loader.load(
                      file("settings.yml", yaml.replace(": 7", ": 1")), RuleSettings.class));
      assertEquals("rule." + max, reversed.propertyPath());
    }
  }

  @Test
  void scalarAdaptersPreserveValuesAndRejectInvalidSuppliedOptions() throws IOException {
    Locale previous = Locale.getDefault();
    try {
      Locale.setDefault(Locale.forLanguageTag("tr-TR"));
      ConfigFactory factory = GheAdapters.register(new ConfigFactory.Builder()).build();
      ConfigLoader loader = new ConfigLoader(factory);
      SoundConfig value =
          loader.load(
              file(
                  "sound.yml",
                  """
                  sound: warps:menu/open
                  source: ' VoIcE '
                  volume: 0
                  """),
              SoundConfig.class);
      assertEquals("warps:menu/open", value.create().name().asString());
      assertEquals(0.0f, value.create().volume());
      Dictionary normalized = new SchemalessDictionary();
      factory.getNormalizer().normalizeToDictionary(value, normalized);
      assertEquals("voice", normalized.get("source"));
      assertEquals(
          DatapackSource.BUILT_IN,
          factory.getDenormalizer().denormalize(" BuILt_In ", DatapackSource.class));
      assertEquals("built_in", factory.getNormalizer().normalize(DatapackSource.BUILT_IN));
      Color color = (Color) factory.getDenormalizer().denormalize("#7fa0b1fE", Color.class);
      assertEquals("#7FA0B1FE", factory.getNormalizer().normalize(color));
      ConfigException key =
          assertThrows(
              ConfigException.class,
              () -> loader.load(file("sound.yml", "sound: Warps:menu/open"), SoundConfig.class));
      assertEquals("sound", key.propertyPath());
      ConfigException source =
          assertThrows(
              ConfigException.class,
              () ->
                  loader.load(
                      file("sound.yml", "sound: warps:menu/open\nsource: unknowable"),
                      SoundConfig.class));
      assertEquals("source", source.propertyPath());
      assertInstanceOf(RuntimeException.class, source.getCause());
    } finally {
      Locale.setDefault(previous);
    }
    assertEquals(
        "<bold>Guest</bold>",
        new TextTemplate("<name>").plain(Placeholder.unparsed("name", "<bold>Guest</bold>")));
  }

  @Test
  void validationDistinguishesMissingMalformedAndExplicitValues() throws IOException {
    ConfigLoader loader = loader();
    assertEquals(
        0.0f,
        loader
            .load(file("sound.yml", "sound: test:bell\npitch: 0"), SoundConfig.class)
            .create()
            .pitch());
    assertEquals(
        1.0f,
        loader.load(file("sound.yml", "sound: test:bell"), SoundConfig.class).create().pitch());
    loader.prepare(file("item.yml", "material: minecraft:compass"), ItemStackConfig.class);
    ConfigException amount =
        assertThrows(
            ConfigException.class,
            () ->
                loader.prepare(
                    file("item.yml", "material: minecraft:compass\namount: 0"),
                    ItemStackConfig.class));
    assertEquals("amount", amount.propertyPath());
    assertEquals("ghe.config.item.amount_positive", amount.key());
    assertTrue(Diagnostics.format(amount, Locale.ENGLISH).contains("got 0"));
    assertPath(loader, BlockVectorConfig.class, "{x: 1, y: 0.5, z: 2}", "y");
    assertPath(
        loader,
        ItemStackConfig.class,
        "{material: minecraft:compass, enchantments: {MINECRAFT:luck: 1}}",
        "enchantments.MINECRAFT:luck");
    assertPath(
        loader,
        ItemStackConfig.class,
        "{material: minecraft:compass, durability: 4}",
        "durability");
    assertPath(
        loader,
        BoundingBoxConfig.class,
        "{min: {x: 2, y: 0, z: 0}, max: {x: 1, y: 1, z: 1}}",
        "max");
    assertPath(loader, FireworkEffectConfig.class, "{shape: ball, colors: []}", "colors");
    assertPath(
        loader,
        FireworkEffectConfig.class,
        "{shape: ball, colors: ['#123456', 'wrong']}",
        "colors[1]");
  }

  public record Result(boolean success) {
    public static final Result DENIED = new Result(false);
    public static final Result BLOCKED = new Result(false);
    public static final String LABEL = "ignored";
  }

  @Test
  void constantNamesDistinguishEqualSingletonsAndRejectUnlistedInstances() {
    ConfigFactory factory =
        GheAdapters.registerConstants(new ConfigFactory.Builder(), Result.class).build();
    assertSame(Result.BLOCKED, factory.getDenormalizer().denormalize("Blocked", Result.class));
    assertEquals("blocked", factory.getNormalizer().normalize(Result.BLOCKED));
    assertEquals("denied", factory.getNormalizer().normalize(Result.DENIED));
    assertThrows(
        IllegalArgumentException.class, () -> factory.getNormalizer().normalize(new Result(false)));
    assertThrows(
        IllegalArgumentException.class,
        () -> GheAdapters.registerConstants(new ConfigFactory.Builder(), Object.class));
  }

  @Test
  void slotGroupsRoundTripAndRejectInvalidOverridesDuringPreparation() throws IOException {
    for (boolean kebab : List.of(false, true)) {
      ConfigFactory factory =
          GheAdapters.register(new ConfigFactory.Builder())
              .useNamingPolicy(kebab ? NamingPolicy.KEBAB_CASE : NamingPolicy.DEFAULT)
              .build();
      ConfigLoader loader = new ConfigLoader(factory);
      String field = kebab ? "slot-group" : "slotGroup";
      String defaults =
          """
          modifier:
            key: test:travel
            amount: 1.5
            operation: add_number
          """;
      String prefix = defaults + "  " + field + ": ";
      ModifierSettings settings =
          loader.load(file("modifier.yml", prefix + "'  OfFhAnD  '"), ModifierSettings.class);
      assertEquals(EquipmentSlotGroup.OFFHAND, settings.modifier.resolve().getSlotGroup());
      Dictionary normalized = new SchemalessDictionary();
      factory.getNormalizer().normalizeToDictionary(settings, normalized);
      assertEquals(
          "offhand", assertInstanceOf(Dictionary.class, normalized.get("modifier")).get(field));
      ModifierSettings copy =
          (ModifierSettings)
              factory.getDenormalizer().denormalize(normalized, ModifierSettings.class);
      assertEquals(EquipmentSlotGroup.OFFHAND, copy.modifier.resolve().getSlotGroup());
      for (String invalid : List.of("unknown", "saddle", "''", "42", "false", "[]", "'null'")) {
        assertPath(loader, ModifierSettings.class, prefix + invalid, "modifier." + field);
      }
      ModifierSettings omitted =
          loader.load(file("modifier.yml", prefix + "null"), ModifierSettings.class);
      assertEquals(EquipmentSlotGroup.ANY, omitted.modifier.resolve().getSlotGroup());
      ModifierSettings reset = loader.load(file("modifier.yml", defaults), ModifierSettings.class);
      assertEquals(EquipmentSlotGroup.ANY, reset.modifier.resolve().getSlotGroup());
    }
  }

  @Test
  void nestedHostValidationUsesTheSuppliedAliasesAndMapKeys() throws IOException {
    ConfigLoader loader =
        loader()
            .withValidator(
                Window.class,
                (window, context) -> {
                  if (window.start > window.end) {
                    throw context.error("end", "test.order", Map.of(), "invalid order.");
                  }
                });
    assertPath(
        loader,
        WindowList.class,
        "ranges: [{start: 1, stop: 2}, {start: 9, stop: 5}]",
        "ranges[1].stop");
    assertPath(
        loader,
        WindowMap.class,
        "ranges: {test:night.time: {start: 9, stop: 5}}",
        "ranges.test:night.time.stop");
  }

  @Test
  void catalogsValidateEachLayerAndRespectLiteralKeysAndEmptyValues() throws IOException {
    Path defaults =
        file("default.yml", "travel: {arrived: Arrived, detail: Details, hints: [One, Two]}");
    Path vi = file("vi.yml", "travel: {arrived: Đã đến}");
    Path vn = file("vi-VN.yml", "travel: {detail: '', hints: []}");
    Locale vietnamese = Locale.forLanguageTag("vi-VN");
    Map<Locale, Path> overrides = Map.of(Locale.of("vi"), vi, vietnamese, vn);
    Translations<Messages> typed = Translations.load(loader(), Messages.class, defaults, overrides);
    assertEquals("Đã đến", typed.select(vietnamese).travel.arrived.source());
    assertEquals("", typed.select(vietnamese).travel.detail.source());
    assertTrue(typed.select(vietnamese).travel.hints.isEmpty());
    assertEquals("Arrived", typed.select(Locale.FRENCH).travel.arrived.source());
    Translations<Map<String, Object>> dictionary = Translations.dictionary(defaults, overrides);
    Map<?, ?> travel = assertInstanceOf(Map.class, dictionary.select(vietnamese).get("travel"));
    assertEquals(new TextTemplate("Đã đến"), travel.get("arrived"));
    assertEquals(new TextTemplate(""), travel.get("detail"));
    assertEquals(List.of(), travel.get("hints"));
    Path literal = file("literal.yml", "'ghe.config.example': 'A'\ncase: {S: 'upper', s: 'lower'}");
    assertEquals(
        new TextTemplate("A"),
        Translations.dictionary(literal, Map.of()).select(Locale.US).get("ghe.config.example"));

    file("vi.yml", "travel: {detail: false}");
    ConfigException malformed =
        assertThrows(
            ConfigException.class,
            () -> Translations.load(loader(), Messages.class, defaults, overrides));
    assertEquals(vi, malformed.file());
    assertEquals("travel.detail", malformed.propertyPath());
    assertThrows(ConfigException.class, () -> Translations.dictionary(defaults, overrides));
    assertThrows(
        ConfigException.class,
        () ->
            Translations.load(
                loader(), Messages.class, file("incomplete.yml", "travel: {}"), overrides));
  }

  @Test
  void duplicateYamlKeysFailWithSafeSourceLocationAndOriginalCause() throws IOException {
    Path yaml = file("duplicate.yml", "x: 1\ny: 2\nz: 3\nx: 4");
    ConfigException failure =
        assertThrows(ConfigException.class, () -> loader().load(yaml, BlockVectorConfig.class));
    assertEquals("ghe.config.yaml_location", failure.key());
    assertEquals(yaml, failure.file());
    assertEquals("4", failure.arguments().get("line"));
    assertFalse(failure.getMessage().contains("x: 4"));
    assertInstanceOf(RuntimeException.class, failure.getCause());
  }

  @Test
  void deferredChecksGateCompletionAndDispatchFailuresPropagate() {
    Deque<Runnable> worker = new ArrayDeque<>();
    Deque<Runnable> owner = new ArrayDeque<>();
    IllegalStateException checkFailure = new IllegalStateException("fake registry rejected a key");
    CompletableFuture<String> failing =
        Prepared.loadAsync(
            worker::add,
            owner::add,
            () -> {
              Prepared.Builder prepared = new Prepared.Builder();
              prepared.checkOnOwner(() -> {
                throw checkFailure;
              });
              return prepared.build("candidate");
            });
    assertFalse(failing.isDone());
    worker.remove().run();
    assertFalse(failing.isDone());
    owner.remove().run();
    assertEquals(checkFailure, assertThrows(CompletionException.class, failing::join).getCause());

    RejectedExecutionException rejection = new RejectedExecutionException("owner closed");
    CompletableFuture<String> rejected =
        Prepared.loadAsync(
            Runnable::run,
            task -> {
              throw rejection;
            },
            () -> new Prepared.Builder().build("candidate"));
    assertEquals(rejection, assertThrows(CompletionException.class, rejected::join).getCause());

    CompletableFuture<String> cancelled =
        Prepared.loadAsync(
            worker::add,
            owner::add,
            () -> {
              throw new AssertionError("cancelled I/O ran");
            });
    assertTrue(cancelled.cancel(false));
    worker.remove().run();
    assertTrue(owner.isEmpty());
  }

  private static ConfigLoader loader() {
    return new ConfigLoader(GheAdapters.register(new ConfigFactory.Builder()).build());
  }

  @Test
  void itemMetadataRespectsFactoryNamesAndExplicitValues() throws IOException {
    for (UnaryOperator<String> policy : List.of(NamingPolicy.DEFAULT, NamingPolicy.KEBAB_CASE)) {
      ConfigFactory factory =
          GheAdapters.register(new ConfigFactory.Builder()).useNamingPolicy(policy).build();
      ConfigLoader loader = new ConfigLoader(factory);
      String model = policy == NamingPolicy.DEFAULT ? "customModelData" : "custom-model-data";
      String limit = policy == NamingPolicy.DEFAULT ? "maxStackSize" : "max-stack-size";
      String yaml =
          """
          glint: true
          damage: 1
          %s: 1
          %s:
            floats: [2.5]
            strings: []
            flags: [true, false]
            colors: ['#ff9900']
          equippable: {slot: HEAD, swappable: false}
          """
              .formatted(limit, model);
      ItemMetaConfig initial = loader.load(file("meta.yml", yaml), ItemMetaConfig.class);
      Dictionary normalized = new SchemalessDictionary();
      factory.getNormalizer().normalizeToDictionary(initial, normalized);
      assertEquals(true, normalized.get("glint"));
      assertEquals(1, normalized.get("damage"));
      assertEquals(1, normalized.get(limit));
      Dictionary selectors = assertInstanceOf(Dictionary.class, normalized.get(model));
      assertEquals(0, assertInstanceOf(Object[].class, selectors.get("strings")).length);
      Object roundTrip = factory.getDenormalizer().denormalize(normalized, ItemMetaConfig.class);
      Dictionary result = new SchemalessDictionary();
      factory.getNormalizer().normalizeToDictionary(roundTrip, result);
      assertEquals(normalized.get("glint"), result.get("glint"));
      assertEquals(normalized.get(limit), result.get(limit));
      assertPath(
          loader,
          ItemStackConfig.class,
          "material: minecraft:stone\nmeta: {" + limit + ": 100}",
          "meta." + limit);
    }
  }

  @Test
  void itemComponentsRejectConflictsAndMalformedValuesBeforeOwnerChecks() throws IOException {
    ConfigLoader loader =
        new ConfigLoader(GheAdapters.register(new ConfigFactory.Builder()).build());
    String item = "material: minecraft:compass\n";
    loader.prepare(
        file(
            "item.yml",
            item
                + """
                meta: {glint: false}
                components:
                  minecraft:custom_data: '{label:"a,b",nested:[1,2]}'
                  minecraft:rarity: '@reset'
                  minecraft:item_model: '@remove'
                """),
        ItemStackConfig.class);
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "meta: {glint: false}\ncomponents: {minecraft:enchantment_glint_override: 'true'}",
        "components.minecraft:enchantment_glint_override");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "meta: {damage: 0}\ncomponents: {minecraft:damage: '2'}",
        "components.minecraft:damage");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "lore: []\ncomponents: {minecraft:lore: '@remove'}",
        "components.minecraft:lore");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "components: {minecraft:rarity: 'rare,minecraft:damage=1'}",
        "components.minecraft:rarity");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "components: {minecraft:custom_data: '{bad]'}",
        "components.minecraft:custom_data");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "meta: {equippable: {shearable: false}}",
        "meta.equippable.shearable");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "meta: {food: {nutrition: -1}}",
        "meta.food.nutrition");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "meta: {maxDamage: 10, maxStackSize: 2}",
        "meta.maxStackSize");
    assertPath(loader, ItemStackConfig.class, item + "meta: {glint: 'false'}", "meta.glint");
  }

  @Test
  void everyWarpItemExamplePreparesWithoutServerAccess() throws IOException {
    ConfigFactory factory =
        GheAdapters.register(new ConfigFactory.Builder())
            .useNamingPolicy(NamingPolicy.KEBAB_CASE)
            .build();
    ConfigLoader loader = new ConfigLoader(factory);
    int count = 0;
    for (String line : Files.readAllLines(Path.of("examples/warps/items.yml"))) {
      if (!line.isBlank() && !line.startsWith("#")) {
        String[] entry = line.split(": ", 2);
        loader.prepare(file(entry[0] + ".yml", entry[1]), ItemStackConfig.class);
        count++;
      }
    }
    assertTrue(count >= 30);
  }

  @Test
  void specializedItemSchemasReportNestedSourcePaths() throws IOException {
    ConfigLoader loader =
        new ConfigLoader(
            GheAdapters.register(new ConfigFactory.Builder())
                .useNamingPolicy(NamingPolicy.KEBAB_CASE)
                .build());
    String item = "material: minecraft:stone\nmeta:\n  ";
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "skull: {profile: {uuid: bad}}",
        "meta.skull.profile.uuid");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "armor-trim: {material: minecraft:gold}",
        "meta.armor-trim.pattern");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "tool: {rules: [{blocks: [], speed: 2}]}",
        "meta.tool.rules[0].blocks");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "bundle: {items: [{material: minecraft:stone, amount: 0}]}",
        "meta.bundle.items[0].amount");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "use-cooldown: {seconds: 0}",
        "meta.use-cooldown.seconds");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "ominous-bottle: {amplifier: 5}",
        "meta.ominous-bottle.amplifier");
    assertPath(
        loader, ItemStackConfig.class, item + "firework: {power: 256}", "meta.firework.power");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "axolotl-bucket: {variant: purple}",
        "meta.axolotl-bucket.variant");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "map: {id: 4}\ncomponents: {minecraft:map_id: '1'}",
        "components.minecraft:map_id");
  }

  @Test
  void typedComponentValidationRejectsConflictsAndUnavailableCapabilities() throws IOException {
    ConfigLoader loader =
        new ConfigLoader(
            GheAdapters.register(new ConfigFactory.Builder())
                .useNamingPolicy(NamingPolicy.KEBAB_CASE)
                .build());
    String item = "material: minecraft:stone\nmeta:\n  ";
    assertPath(loader, ItemStackConfig.class, item + "enchantable: 0", "meta.enchantable");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "can-break: [{blocks: [], tag: minecraft:logs}]",
        "meta.can-break[0].blocks");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "tool: {can-destroy-blocks-in-creative: false}",
        "meta.tool.can-destroy-blocks-in-creative");
    assertPath(
        loader, ItemStackConfig.class, item + "hidden-components: []", "meta.hidden-components");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "damage-resistant-types: [minecraft:lava]",
        "meta.damage-resistant-types");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "written-book: {title: A, author: B, pages: [Page], filtered-pages: []}",
        "meta.written-book.filtered-pages");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "block-state: {spawner: {min-spawn-delay: 41, max-spawn-delay: 40}}",
        "meta.block-state.spawner.max-spawn-delay");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "use-remainder: {material: minecraft:stone, amount: 0}",
        "meta.use-remainder.amount");
    assertPath(
        loader,
        ItemStackConfig.class,
        item + "hide-tooltip: false\ncomponents: {minecraft:hide_tooltip: '@reset'}",
        "components.minecraft:hide_tooltip");
    assertPath(
        loader, ItemStackConfig.class, item + "item-flags: [missing_flag]", "meta.item-flags[0]");
  }

  @Test
  void adventurePredicatesRoundTripWithIndependentFactories() throws IOException {
    for (boolean kebab : List.of(false, true)) {
      ConfigFactory factory =
          GheAdapters.register(new ConfigFactory.Builder())
              .useNamingPolicy(kebab ? NamingPolicy.KEBAB_CASE : NamingPolicy.DEFAULT)
              .build();
      ConfigLoader loader = new ConfigLoader(factory);
      String field = kebab ? "canPlaceOn" : "can-place-on";
      String expected = kebab ? "can-place-on" : "canPlaceOn";
      ItemMetaConfig meta =
          new Prepared.Builder()
              .include(
                  loader.prepare(
                      file("predicate.yml", expected + ": [{tag: minecraft:logs}]"),
                      ItemMetaConfig.class));
      Dictionary normalized = new SchemalessDictionary();
      factory.getNormalizer().normalizeToDictionary(meta, normalized);
      assertFalse(normalized.containsKey(field));
      Object[] predicates = assertInstanceOf(Object[].class, normalized.get(expected));
      assertEquals("minecraft:logs", assertInstanceOf(Dictionary.class, predicates[0]).get("tag"));
      assertInstanceOf(
          ItemMetaConfig.class,
          factory.getDenormalizer().denormalize(normalized, ItemMetaConfig.class));
    }
  }

  private Path file(String name, String value) throws IOException {
    return Files.writeString(directory.resolve(name), value);
  }

  @Test
  void rejectsMixedAndMalformedItemSnapshots() throws IOException {
    ConfigLoader loader = loader();
    assertPath(
        loader,
        ItemStackConfig.class,
        "{material: minecraft:stone, serialized: 'AA=='}",
        "serialized");
    assertPath(loader, ItemStackConfig.class, "{serialized: 'AA==', amount: 1}", "serialized");
    assertPath(loader, ItemStackConfig.class, "{serialized: '??'}", "serialized");
    assertPath(loader, ItemStackConfig.class, "{}", "material");
  }

  private void assertPath(ConfigLoader loader, Class<?> type, String yaml, String expected)
      throws IOException {
    Path path = file("invalid.yml", yaml);
    ConfigException failure =
        assertThrows(ConfigException.class, () -> loader.prepare(path, type), yaml);
    assertEquals(expected, failure.propertyPath());
    assertEquals(path, failure.file());
  }

  private static final class ModifierSettings {
    private AttributeModifierConfig modifier;
  }

  private static final class RuleSettings {
    private SpawnRuleConfig rule;
  }

  private static final class Window {
    private int start;

    @Name({"end", "stop"})
    private int end;
  }

  private static final class WindowList {
    private List<Window> ranges;
  }

  private static final class WindowMap {
    private Map<NamespacedKey, Window> ranges;
  }

  private static final class Messages {
    private Travel travel;
  }

  private static final class Travel {
    private TextTemplate arrived;
    private TextTemplate detail;
    private List<TextTemplate> hints;
  }
}

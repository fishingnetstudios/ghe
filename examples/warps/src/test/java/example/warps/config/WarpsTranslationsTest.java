package example.warps.config;

import static org.junit.jupiter.api.Assertions.*;

import io.github.fishingnetstudios.ghe.i18n.Translations;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class WarpsTranslationsTest {
  @TempDir Path folder;

  @Test
  void bundledCatalogsLoadWithoutInheritingMissingKeys() throws Exception {
    Map<Locale, Path> messages = WarpsConfig.locales(folder, "messages");
    Map<Locale, Path> labels = WarpsConfig.locales(folder, "menus/labels");
    Map<Locale, Path> adventure = WarpsConfig.locales(folder, "dialogs/labels");
    assertEquals(messages.keySet(), labels.keySet());
    assertEquals(labels.keySet(), adventure.keySet());
    Path adventureDefaults = Path.of(getClass().getResource("/dialogs/labels.yml").toURI());
    java.util.Set<String> adventureKeys =
        Translations.dictionary(adventureDefaults, Map.of()).select(Locale.ENGLISH).keySet();
    Path defaults = Path.of(getClass().getResource("/menus/labels.yml").toURI());
    java.util.Set<String> keys =
        Translations.dictionary(defaults, Map.of()).select(Locale.ENGLISH).keySet();
    for (Locale locale : messages.keySet()) {
      if (locale.equals(Locale.forLanguageTag("vi-VN"))) continue;
      assertEquals(
          keys,
          Translations.dictionary(labels.get(locale), Map.of()).select(locale).keySet(),
          locale.toString());
      assertEquals(
          adventureKeys,
          Translations.dictionary(adventure.get(locale), Map.of()).select(locale).keySet(),
          locale.toString());
      Messages text =
          Translations.load(WarpsConfig.loader(), Messages.class, messages.get(locale), Map.of())
              .select(locale);
      assertNotNull(text.arrived());
      assertNotNull(text.cooldown());
      assertNotNull(text.failed());
      assertNotNull(text.unavailable());
    }
    Path vietnamese = labels.get(Locale.of("vi"));
    Files.writeString(vietnamese, "title: Custom");
    Files.writeString(folder.resolve("menus/labels-vi-VN.yml"), "back: Regional");
    Translations<Map<String, Object>> catalog =
        Translations.dictionary(defaults, WarpsConfig.locales(folder, "menus/labels"));
    Map<String, Object> regional = catalog.select(Locale.forLanguageTag("vi-VN"));
    assertEquals(
        "Custom",
        ((io.github.fishingnetstudios.ghe.text.TextTemplate) regional.get("title")).plain());
    assertEquals(
        "Regional",
        ((io.github.fishingnetstudios.ghe.text.TextTemplate) regional.get("back")).plain());
    assertEquals(catalog.select(Locale.FRENCH), catalog.select(Locale.CANADA_FRENCH));

    Path adventureVietnamese = adventure.get(Locale.of("vi"));
    Files.writeString(adventureVietnamese, "adventure: Tuỳ chỉnh");
    Files.writeString(folder.resolve("dialogs/labels-vi-VN.yml"), "plan: Kế hoạch");
    Translations<Map<String, Object>> adventureCatalog =
        Translations.dictionary(adventureDefaults, WarpsConfig.locales(folder, "dialogs/labels"));
    Map<String, Object> adventureRegional = adventureCatalog.select(Locale.forLanguageTag("vi-VN"));
    assertEquals(
        new io.github.fishingnetstudios.ghe.text.TextTemplate("Tuỳ chỉnh"),
        adventureRegional.get("adventure"));
    assertEquals(
        new io.github.fishingnetstudios.ghe.text.TextTemplate("Kế hoạch"),
        adventureRegional.get("plan"));
    assertEquals(adventureKeys, adventureRegional.keySet());
  }

  @Test
  void chineseScriptTakesPrecedenceOverRegion() {
    for (String tag : java.util.List.of("zh", "zh-CN", "zh-SG", "zh-Hans-TW"))
      assertEquals("zh-Hans", Snapshot.catalogLocale(Locale.forLanguageTag(tag)).toLanguageTag());
    for (String tag : java.util.List.of("zh-TW", "zh-HK", "zh-MO", "zh-Hant-CN"))
      assertEquals("zh-Hant", Snapshot.catalogLocale(Locale.forLanguageTag(tag)).toLanguageTag());
  }
}

package example.warps.config;

import static com.google.common.base.Preconditions.*;

import example.warps.storage.WarpData;
import example.warps.warp.Effects;
import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.NamingPolicy;
import io.github.fishingnetstudios.ghe.concurrent.Prepared;
import io.github.fishingnetstudios.ghe.config.ConfigLoader;
import io.github.fishingnetstudios.ghe.config.adapter.GheAdapters;
import io.github.fishingnetstudios.ghe.i18n.Translations;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

/** Shares the Warps schema settings between the plugin and ConfigDoc CLI. */
public final class WarpsConfig {
  private static final List<String> LANGUAGES =
      List.of(
          "cs", "de", "es", "fi", "fr", "hi", "id", "it", "ja", "ko", "ms", "nl", "pl", "pt", "ru",
          "sv", "ta", "tr", "vi", "zh-Hans", "zh-Hant");

  private WarpsConfig() {}

  public static ConfigLoader loader() {
    return new ConfigLoader(createFactory())
        .withValidator(
            Settings.Warp.class,
            (warp, ctx) -> {
              if (warp.cooldownSeconds() < 0)
                throw ctx.error(
                    "cooldownSeconds",
                    "warps.config.cooldown",
                    Map.of(),
                    "expected nonnegative seconds.");
              if (warp.particle() != null)
                ctx.checkOnOwner(() -> {
                  if (!Effects.simple(warp.particle()))
                    throw ctx.error(
                        "particle",
                        "warps.config.particle",
                        Map.of("key", warp.particle().asString()),
                        "expected a registered particle requiring no extra data.");
                });
            })
        .withValidator(
            Defaults.class,
            (defaults, ctx) -> {
              if (defaults.cooldown() < 0)
                throw ctx.error(
                    "cooldownSeconds",
                    "warps.config.cooldown",
                    Map.of(),
                    "expected nonnegative seconds.");
              ctx.checkOnOwner(() -> {
                if (!Effects.simple(NamespacedKey.fromString(defaults.particle())))
                  throw ctx.error(
                      "particle", "warps.config.particle", Map.of(), "expected a simple particle.");
                if (Effects.sounds().get(NamespacedKey.fromString(defaults.sound())) == null)
                  throw ctx.error(
                      "sound", "warps.config.sound", Map.of(), "expected a registered sound.");
              });
            });
  }

  public static Prepared<Snapshot> prepare(
      JavaPlugin plugin, ConfigLoader loader, Path folder, boolean dialogs) {
    for (String path :
        List.of("warps.yml", "settings.yml", "messages.yml", "menus/warps.yml", "menus/labels.yml"))
      ConfigLoader.copyDefault(folder.resolve(path), () -> plugin.getResource(path));
    Map<Locale, Path> messageFiles = locales(folder, "messages");
    Map<Locale, Path> labelFiles = locales(folder, "menus/labels");
    Prepared.Builder builder = new Prepared.Builder();
    WarpData data = WarpData.read(builder, loader, folder.resolve("warps.yml"));
    Defaults defaults =
        builder.include(loader.prepare(folder.resolve("settings.yml"), Defaults.class));
    Screens screens =
        builder.include(loader.prepare(folder.resolve("menus/warps.yml"), Screens.class));
    Translations<Messages> messages =
        builder.include(
            Translations.prepare(
                loader, Messages.class, folder.resolve("messages.yml"), messageFiles));
    Translations<Map<String, Object>> labels =
        Translations.dictionary(folder.resolve("menus/labels.yml"), labelFiles);
    List<Locale> locales = new ArrayList<>(labelFiles.keySet());
    locales.add(Locale.ENGLISH);
    boolean hasDialog =
        screens
            .input()
            .render()
            .mediums()
            .contains(io.github.fishingnetstudios.ghe.interaction.Medium.DIALOG);
    for (Locale locale : locales) {
      Map<String, Object> values = labels.select(locale);
      if (hasDialog)
        checkArgument(
            values.get("dialog") instanceof io.github.fishingnetstudios.ghe.text.TextTemplate,
            "menus/labels.yml: expected text for dialog (%s)",
            locale);
      for (String key :
          List.of(
              "title",
              "previous",
              "next",
              "create",
              "search",
              "clear",
              "close",
              "confirm",
              "back",
              "input",
              "sign",
              "chat",
              "command",
              "book",
              "hotbar",
              "no-sign",
              "retry",
              "icon",
              "particle",
              "sound",
              "preview",
              "skip",
              "deposit",
              "use-item",
              "failed",
              "missing",
              "saved",
              "denied",
              "name",
              "invalid-name",
              "cooldown",
              "save",
              "discard",
              "editor",
              "here",
              "travel",
              "edit",
              "delete",
              "all",
              "ambient",
              "block",
              "entity",
              "item",
              "music",
              "other"))
        checkArgument(
            values.get(key) instanceof io.github.fishingnetstudios.ghe.text.TextTemplate,
            "menus/labels.yml: expected text for %s (%s)",
            key,
            locale);
    }
    AdventureScreens adventure =
        dialogs && screens.adventureRegion()
            ? AdventureScreens.load(builder, loader, folder, Set.copyOf(locales))
            : null;
    return builder.build(new Snapshot(data, messages, labels, defaults, screens, adventure));
  }

  static Map<Locale, Path> locales(Path folder, String base) {
    Map<Locale, Path> files = new LinkedHashMap<>();
    for (String tag : LANGUAGES) {
      String path = base + "-" + tag + ".yml";
      ConfigLoader.copyDefault(
          folder.resolve(path), () -> WarpsConfig.class.getResourceAsStream("/" + path));
      files.put(Locale.forLanguageTag(tag), folder.resolve(path));
    }
    files.put(Locale.forLanguageTag("vi-VN"), folder.resolve(base + "-vi-VN.yml"));
    return files;
  }

  static ConfigFactory createFactory() {
    ConfigFactory factory =
        GheAdapters.register(new ConfigFactory.Builder())
            .useNamingPolicy(NamingPolicy.KEBAB_CASE)
            .build();
    GheAdapters.registerShapes(factory);
    return factory;
  }
}

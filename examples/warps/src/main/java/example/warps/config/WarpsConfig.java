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
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

/** Shares the Warps schema settings between the plugin and ConfigDoc CLI. */
public final class WarpsConfig {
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

  public static Prepared<Snapshot> prepare(JavaPlugin plugin, ConfigLoader loader, Path folder) {
    for (String path :
        List.of(
            "warps.yml",
            "settings.yml",
            "messages.yml",
            "messages-vi.yml",
            "menus/warps.yml",
            "menus/labels.yml",
            "menus/labels-vi.yml"))
      ConfigLoader.copyDefault(folder.resolve(path), () -> plugin.getResource(path));
    Prepared.Builder builder = new Prepared.Builder();
    WarpData data = WarpData.read(builder, loader, folder.resolve("warps.yml"));
    Defaults defaults =
        builder.include(loader.prepare(folder.resolve("settings.yml"), Defaults.class));
    Screens screens =
        builder.include(loader.prepare(folder.resolve("menus/warps.yml"), Screens.class));
    Translations<Messages> messages =
        builder.include(
            Translations.prepare(
                loader,
                Messages.class,
                folder.resolve("messages.yml"),
                locales(folder, "messages")));
    Translations<Map<String, Object>> labels =
        Translations.dictionary(
            folder.resolve("menus/labels.yml"), locales(folder, "menus/labels"));
    for (Locale locale : List.of(Locale.ENGLISH, Locale.of("vi"), Locale.forLanguageTag("vi-VN"))) {
      Map<String, Object> values = labels.select(locale);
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
    return builder.build(new Snapshot(data, messages, labels, defaults, screens));
  }

  private static Map<Locale, Path> locales(Path folder, String base) {
    return Map.of(
        Locale.of("vi"),
        folder.resolve(base + "-vi.yml"),
        Locale.forLanguageTag("vi-VN"),
        folder.resolve(base + "-vi-VN.yml"));
  }

  static ConfigFactory createFactory() {
    return GheAdapters.register(new ConfigFactory.Builder())
        .useNamingPolicy(NamingPolicy.KEBAB_CASE)
        .build();
  }
}

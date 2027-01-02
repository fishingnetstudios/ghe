package example.warps.config;

import example.warps.storage.WarpData;
import io.github.fishingnetstudios.ghe.i18n.Translations;
import java.util.Locale;
import java.util.Map;
import org.bukkit.entity.Player;

public record Snapshot(
    WarpData data,
    Translations<Messages> messages,
    Translations<Map<String, Object>> labels,
    Defaults defaults,
    Screens screens,
    @org.jetbrains.annotations.Nullable AdventureScreens adventure) {
  public Map<String, Settings.Warp> warps() {
    return data.settings().warps();
  }

  static Locale catalogLocale(Locale locale) {
    if (!locale.getLanguage().equals("zh")) return locale;
    return switch (locale.getScript()) {
      case "Hans", "Hant" -> Locale.forLanguageTag("zh-" + locale.getScript());
      default ->
          switch (locale.getCountry()) {
            case "TW", "HK", "MO" -> Locale.forLanguageTag("zh-Hant");
            default -> Locale.forLanguageTag("zh-Hans");
          };
    };
  }

  public Messages messages(Player player) {
    return messages.select(catalogLocale(player.locale()));
  }

  public String label(Player player, String id) {
    return ((io.github.fishingnetstudios.ghe.text.TextTemplate)
            labels.select(catalogLocale(player.locale())).get(id))
        .plain();
  }

  public Snapshot withData(WarpData replacement) {
    return new Snapshot(replacement, messages, labels, defaults, screens, adventure);
  }
}

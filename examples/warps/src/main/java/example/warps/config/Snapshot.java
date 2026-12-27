package example.warps.config;

import example.warps.storage.WarpData;
import io.github.fishingnetstudios.ghe.i18n.Translations;
import java.util.Map;
import org.bukkit.entity.Player;

public record Snapshot(
    WarpData data,
    Translations<Messages> messages,
    Translations<Map<String, Object>> labels,
    Defaults defaults,
    Screens screens) {
  public Map<String, Settings.Warp> warps() {
    return data.settings().warps();
  }

  public String label(Player player, String id) {
    return ((io.github.fishingnetstudios.ghe.text.TextTemplate)
            labels.select(player.locale()).get(id))
        .plain();
  }

  public Snapshot withData(WarpData replacement) {
    return new Snapshot(replacement, messages, labels, defaults, screens);
  }
}

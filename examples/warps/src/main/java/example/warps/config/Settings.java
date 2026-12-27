package example.warps.config;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.config.meta.Optional;
import io.github.fishingnetstudios.ghe.config.model.ItemStackConfig;
import io.github.fishingnetstudios.ghe.config.model.LocationConfig;
import io.github.fishingnetstudios.ghe.config.model.SoundConfig;
import java.util.Map;

public final class Settings {
  @Describe({
    "Named warp destinations. Each map key is the exact name used in the travel command.",
    "For example, /warps spawn uses the spawn entry."
  })
  private Map<String, Warp> warps;

  public Map<String, Warp> warps() {
    return Map.copyOf(warps);
  }

  public static final class Warp {
    @Describe({
      "World and coordinates where the player arrives.",
      "For example, destination: {world: 'minecraft:overworld', x: 0.5, y: 100, z: 0.5}"
    })
    private LocationConfig destination;

    @Describe({
      "Display-only icon. Use <warp> in the MiniMessage name or lore.",
      "For example, icon: {material: 'minecraft:compass', name: '<green><warp></green>'}"
    })
    private ItemStackConfig icon;

    @Describe({
      "Sound played for the player after successful travel.",
      "For example, arrival: {sound: 'minecraft:entity.enderman.teleport', source: player}"
    })
    private SoundConfig arrival;

    @Describe({
      "Cooldown in seconds before the player can use any warp again. Defaults to 10.",
      "Use 0 for no cooldown. For example, cooldown-seconds: 30"
    })
    @Optional
    private int cooldownSeconds = 10;

    @Optional
    @Describe("Optional arrival particle key without extra data, e.g. minecraft:portal.")
    private org.bukkit.NamespacedKey particle;

    public org.bukkit.NamespacedKey particle() {
      return particle;
    }

    public LocationConfig destination() {
      return destination;
    }

    public ItemStackConfig icon() {
      return icon;
    }

    public SoundConfig arrival() {
      return arrival;
    }

    public int cooldownSeconds() {
      return cooldownSeconds;
    }
  }
}

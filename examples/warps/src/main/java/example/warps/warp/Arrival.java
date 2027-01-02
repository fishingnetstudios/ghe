package example.warps.warp;

import static com.google.common.base.Preconditions.*;

import example.warps.config.Settings;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

/** One trip's effects. Preview and successful arrival use the same player-only rendering. */
public record Arrival(boolean sound, Style style, float intensity) {
  public static final Arrival DEFAULT = new Arrival(true, Style.DEFAULT, 100);

  public enum Style {
    DEFAULT,
    PORTAL,
    SPARKS
  }

  public Arrival {
    checkNotNull(style, "style");
    checkArgument(intensity >= 0 && intensity <= 100, "Expected intensity in 0..100");
  }

  public int count() {
    return Math.round(12 * intensity / 100);
  }

  public @Nullable NamespacedKey particle(Settings.Warp destination) {
    return switch (style) {
      case DEFAULT -> destination.particle();
      case PORTAL -> NamespacedKey.minecraft("portal");
      case SPARKS -> NamespacedKey.minecraft("electric_spark");
    };
  }

  public void play(Player player, Settings.Warp destination) {
    if (sound) player.playSound(destination.arrival().create());
    Effects.show(player, particle(destination), count());
  }
}

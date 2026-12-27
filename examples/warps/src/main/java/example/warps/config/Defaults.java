package example.warps.config;

import io.github.fishingnetstudios.config.meta.Describe;
import org.bukkit.NamespacedKey;

public final class Defaults {
  @Describe("Cooldown for new warps in seconds. Zero disables the cooldown.")
  private int cooldownSeconds;

  @Describe("Sound key used when a manager skips the sound picker.")
  private NamespacedKey sound;

  @Describe("Particle key used when skipping the particle picker.")
  private NamespacedKey particle;

  public int cooldown() {
    return cooldownSeconds;
  }

  public String sound() {
    return sound.asString();
  }

  public String particle() {
    return particle.asString();
  }
}

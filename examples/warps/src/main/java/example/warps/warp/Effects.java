package example.warps.warp;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public final class Effects {
  private Effects() {}

  public static Registry<Sound> sounds() {
    return RegistryAccess.registryAccess().getRegistry(RegistryKey.SOUND_EVENT);
  }

  public static Particle particle(NamespacedKey key) {
    return RegistryAccess.registryAccess().getRegistry(RegistryKey.PARTICLE_TYPE).get(key);
  }

  public static boolean simple(NamespacedKey key) {
    Particle value = particle(key);
    return value != null && value.getDataType() == Void.class;
  }

  public static void show(Player player, NamespacedKey key) {
    show(player, key, 12);
  }

  static void show(Player player, NamespacedKey key, int count) {
    if (count > 0 && key != null && simple(key))
      player.spawnParticle(particle(key), player.getLocation(), count);
  }
}

package example.warps.warp;

import com.mojang.brigadier.Command;
import example.warps.config.Messages;
import example.warps.config.Settings;
import example.warps.config.Snapshot;
import io.papermc.paper.threadedregions.scheduler.EntityScheduler;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class TravelService {
  private final JavaPlugin plugin;
  private final Supplier<Snapshot> currentSnapshot;
  private final Map<UUID, Travel> travels = new ConcurrentHashMap<>();

  public TravelService(JavaPlugin plugin, Supplier<Snapshot> currentSnapshot) {
    this.plugin = plugin;
    this.currentSnapshot = currentSnapshot;
  }

  public void close() {
    travels.clear();
  }

  public int travel(Player player, String name, Settings.Warp warp, Snapshot snapshot) {
    UUID id = player.getUniqueId();
    Messages messages = snapshot.messages().select(player.locale());
    long now = System.nanoTime();
    travels.values().removeIf(travel -> travel.finished && travel.deadline - now <= 0);
    Travel current = travels.get(id);
    if (current != null) {
      if (!current.finished) {
        player.sendMessage(Component.text("Warp travel is already in progress."));
      } else {
        long seconds = TimeUnit.NANOSECONDS.toSeconds(current.deadline - now - 1) + 1;
        player.sendMessage(
            messages.cooldown().render(Placeholder.unparsed("seconds", Long.toString(seconds))));
      }
      return 0;
    }
    Location destination;
    try {
      destination = warp.destination().resolve();
    } catch (IllegalStateException unavailable) {
      player.sendMessage(messages.unavailable().render());
      return 0;
    }
    Travel travel = new Travel(now + TimeUnit.SECONDS.toNanos(warp.cooldownSeconds()));
    travels.put(id, travel);
    EntityScheduler scheduler = player.getScheduler();
    try {
      player
          .teleportAsync(destination)
          .whenComplete((success, failure) -> {
            try {
              boolean scheduled =
                  scheduler.execute(
                      plugin,
                      () -> {
                        if (currentSnapshot.get() == null
                            || currentSnapshot.get().screens() != snapshot.screens()
                            || travels.get(id) != travel
                            || !player.isOnline()) {
                          travels.remove(id, travel);
                          return;
                        }
                        if (failure != null || !Boolean.TRUE.equals(success)) {
                          travels.remove(id, travel);
                          player.sendMessage(messages.failed().render());
                        } else {
                          travel.finished = true;
                          if (!player.getWorld().equals(destination.getWorld())) return;
                          player.sendMessage(
                              messages.arrived().render(Placeholder.unparsed("warp", name)));
                          player.playSound(warp.arrival().create());
                          Effects.show(player, warp.particle());
                        }
                      },
                      () -> travels.remove(id, travel),
                      1);
              if (!scheduled) {
                travels.remove(id, travel);
              }
            } catch (RuntimeException rejected) {
              travels.remove(id, travel);
              if (currentSnapshot.get() == snapshot) {
                plugin
                    .getLogger()
                    .log(Level.FINE, "Warp feedback could not be scheduled.", rejected);
              }
            }
          });
      return Command.SINGLE_SUCCESS;
    } catch (RuntimeException failure) {
      travels.remove(id, travel);
      player.sendMessage(messages.failed().render());
      return 0;
    }
  }

  private static final class Travel {
    private final long deadline;
    private volatile boolean finished;

    private Travel(long deadline) {
      this.deadline = deadline;
    }
  }
}

package example.warps;

import static com.google.common.base.Preconditions.*;

import example.warps.command.WarpCommand;
import example.warps.config.Settings;
import example.warps.config.Snapshot;
import example.warps.config.WarpsConfig;
import example.warps.interaction.Departure;
import example.warps.interaction.menu.WarpMenus;
import example.warps.storage.Change;
import example.warps.warp.Arrival;
import example.warps.warp.TravelService;
import io.github.fishingnetstudios.ghe.concurrent.Prepared;
import io.github.fishingnetstudios.ghe.config.ConfigException;
import io.github.fishingnetstudios.ghe.config.ConfigLoader;
import io.github.fishingnetstudios.ghe.i18n.Diagnostics;
import io.github.fishingnetstudios.ghe.interaction.InteractionService;
import io.github.fishingnetstudios.ghe.interaction.InvocationResult;
import io.github.fishingnetstudios.ghe.version.MinecraftVersion;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.threadedregions.scheduler.AsyncScheduler;
import io.papermc.paper.threadedregions.scheduler.GlobalRegionScheduler;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class WarpsPlugin extends JavaPlugin {
  private final ConfigLoader loader = WarpsConfig.loader();
  private final TravelService travel = new TravelService(this, this::snapshot);
  private volatile Snapshot active;
  private InteractionService interactions;
  private WarpMenus menus;
  private Executor worker, owner;
  private Path folder;
  private CompletableFuture<Void> tail = CompletableFuture.completedFuture(null);
  private volatile boolean accepting;
  private long request;

  public Snapshot snapshot() {
    return active;
  }

  @Override
  public void onEnable() {
    folder = getDataFolder().toPath();
    AsyncScheduler async = getServer().getAsyncScheduler();
    GlobalRegionScheduler global = getServer().getGlobalRegionScheduler();
    worker = task -> async.runNow(this, ignored -> task.run());
    owner = task -> global.execute(this, task);
    accepting = true;
    getLifecycleManager()
        .registerEventHandler(
            LifecycleEvents.COMMANDS,
            event ->
                event
                    .registrar()
                    .register(new WarpCommand(this).build(), "Browse and manage warps"));
    reload();
  }

  public boolean available(CommandSender sender) {
    if (active == null) {
      sender.sendMessage(Component.text("Warp configuration is unavailable."));
      return false;
    }
    if (!sender.hasPermission("warps.use")) {
      sender.sendMessage(Component.text("You cannot use warps."));
      return false;
    }
    return true;
  }

  public int travel(Player player, String name) {
    if (!available(player)) return 0;
    Settings.Warp warp = active.warps().get(name);
    if (warp == null) {
      player.sendMessage(Component.text(active.label(player, "missing")));
      return 0;
    }
    return travel.travel(player, name, warp, active, Arrival.DEFAULT);
  }

  public boolean reply(Player player, String token, String text) {
    return active != null
        && player.hasPermission("warps.use")
        && interactions.reply(player, token, text);
  }

  public void open(Player player) {
    interactions.end(player);
    interactions.open(
        player,
        menus.list(),
        player.getUniqueId(),
        result -> {
          if (!(result instanceof InvocationResult.Success<Departure>(Departure departure))
              || !player.isOnline()
              || !accepting) return;
          switch (departure) {
            case Departure.Direct(String name) -> travel(player, name);
            case Departure.Trip trip -> {
              if (!available(player)) return;
              if (!trip.current(active)) {
                player.sendMessage(Component.text(active.label(player, "denied")));
                return;
              }
              travel.travel(
                  player, trip.name(), active.warps().get(trip.name()), active, trip.arrival());
            }
            case Departure.Guide guide -> {
              // The root callback still holds the viewer queue until it returns.
              WarpMenus source = menus;
              boolean scheduled =
                  player
                      .getScheduler()
                      .execute(
                          this,
                          () -> {
                            if (accepting
                                && menus == source
                                && player.isOnline()
                                && available(player)
                                && interactions.dialogs().supported()) {
                              try {
                                interactions.dialogs().show(player, guide.screen());
                              } catch (IllegalStateException occupied) {
                                getLogger().log(Level.FINE, "Could not open the guide", occupied);
                              }
                            }
                          },
                          null,
                          1);
              if (!scheduled) getLogger().fine("Viewer retired before the guide could open.");
            }
          }
        });
  }

  // All queue entries begin and finish on the Paper owner. A rejected entry cannot poison the
  // queue.
  private void enqueue(Supplier<CompletableFuture<Void>> operation) {
    tail =
        tail.thenComposeAsync(
                ignored -> accepting ? operation.get() : CompletableFuture.completedFuture(null),
                owner)
            .exceptionally(error -> {
              if (accepting) report(error);
              return null;
            });
  }

  public void reload() {
    long id = ++request;
    boolean dialogs = MinecraftVersion.current().isAtLeast(new MinecraftVersion(1, 21, 7));
    enqueue(() ->
        Prepared.loadAsync(worker, owner, () -> WarpsConfig.prepare(this, loader, folder, dialogs))
            .handleAsync(
                (snapshot, error) -> {
                  if (!accepting || request != id) return null;
                  if (error != null) {
                    report(error);
                    return null;
                  }
                  InteractionService service =
                      interactions == null ? new InteractionService(this) : interactions;
                  try {
                    WarpMenus next = new WarpMenus(this, service, snapshot);
                    menus = next;
                  } catch (RuntimeException invalid) {
                    if (interactions == null) service.close();
                    throw invalid;
                  }
                  interactions = service;
                  active = snapshot;
                  service.invalidate();
                  getLogger().info("Loaded " + snapshot.warps().size() + " warps.");
                  return null;
                },
                owner));
  }

  public void save(Player player, Change change) {
    Snapshot submitted = active;
    Path file = folder.resolve("warps.yml");
    enqueue(() -> {
      Snapshot before = active;
      if (!authorized(player, submitted, change)) return CompletableFuture.completedFuture(null);
      return Prepared.loadAsync(worker, owner, () -> before.data().prepare(file, loader, change))
          .thenComposeAsync(
              candidate -> {
                checkState(
                    accepting && active == before && authorized(player, submitted, change),
                    "Warp save cancelled");
                return CompletableFuture.runAsync(
                        () -> {
                          checkState(accepting, "Plugin disabled");
                          candidate.commit(file, before.data().yaml());
                        },
                        worker)
                    .thenRunAsync(
                        () -> {
                          if (!accepting || active != before) return;
                          active = before.withData(candidate);
                          menus.refresh();
                          if (player.isOnline())
                            player.sendMessage(Component.text(active.label(player, "saved")));
                        },
                        owner);
              },
              owner)
          .exceptionallyAsync(
              error -> {
                if (accepting) {
                  report(error);
                  if (player.isOnline())
                    player.sendMessage(Component.text(active.label(player, "failed")));
                }
                return null;
              },
              owner);
    });
  }

  private boolean authorized(Player player, Snapshot submitted, Change change) {
    if (!player.isOnline()) return false;
    if (active.screens() == submitted.screens()
        && player.hasPermission("warps.use")
        && player.hasPermission(change.permission())) return true;
    player.sendMessage(Component.text(active.label(player, "denied")));
    return false;
  }

  private void report(Throwable failure) {
    Throwable cause = failure;
    while (cause instanceof CompletionException && cause.getCause() != null)
      cause = cause.getCause();
    if (cause instanceof ConfigException config)
      getLogger().warning(Diagnostics.format(config, Locale.getDefault()));
    else getLogger().log(Level.WARNING, "Warp operation failed.", cause);
  }

  @Override
  public void onDisable() {
    accepting = false;
    request++;
    active = null;
    tail.cancel(false);
    if (interactions != null) interactions.close();
    travel.close();
  }
}

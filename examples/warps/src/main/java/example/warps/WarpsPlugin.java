package example.warps;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.github.fishingnetstudios.ghe.concurrent.Prepared;
import io.github.fishingnetstudios.ghe.config.ConfigException;
import io.github.fishingnetstudios.ghe.config.ConfigLoader;
import io.github.fishingnetstudios.ghe.config.model.MenuConfig;
import io.github.fishingnetstudios.ghe.config.model.TextPromptConfig;
import io.github.fishingnetstudios.ghe.i18n.Diagnostics;
import io.github.fishingnetstudios.ghe.i18n.Translations;
import io.github.fishingnetstudios.ghe.interaction.Flow;
import io.github.fishingnetstudios.ghe.interaction.InteractionService;
import io.github.fishingnetstudios.ghe.interaction.InterruptionReason;
import io.github.fishingnetstudios.ghe.interaction.InvocationResult;
import io.github.fishingnetstudios.ghe.interaction.Transition;
import io.github.fishingnetstudios.ghe.interaction.menu.Menu;
import io.github.fishingnetstudios.ghe.interaction.text.TextPromptSelector;
import io.github.fishingnetstudios.ghe.item.ItemTag;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.threadedregions.scheduler.AsyncScheduler;
import io.papermc.paper.threadedregions.scheduler.EntityScheduler;
import io.papermc.paper.threadedregions.scheduler.GlobalRegionScheduler;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public final class WarpsPlugin extends JavaPlugin {
  private final Object publication = new Object();
  private final Map<UUID, Travel> travels = new ConcurrentHashMap<>();
  private final ConfigLoader loader =
      new ConfigLoader(WarpsConfig.createFactory())
          .withValidator(
              Settings.Warp.class,
              (warp, context) -> {
                if (warp.cooldownSeconds() < 0) {
                  throw context.error(
                      "cooldownSeconds",
                      "warps.config.cooldown",
                      Map.of(),
                      "expected a nonnegative cooldown in seconds.");
                }
              });

  private volatile ConfigSnapshot active;
  private CompletableFuture<ConfigSnapshot> pending;
  private long request;
  private boolean accepting;
  private ItemTag<String, String> warpTag;
  private InteractionService interactions;

  @Override
  public void onEnable() {
    synchronized (publication) {
      accepting = true;
    }
    warpTag = new ItemTag<>(new NamespacedKey(this, "warp"), PersistentDataType.STRING);
    getLifecycleManager()
        .registerEventHandler(
            LifecycleEvents.COMMANDS,
            event -> {
              event.registrar().register(warpsCommand(), "Travel to a configured warp");
              event
                  .registrar()
                  .register(
                      Commands.literal("warpspet")
                          .requires(source ->
                              source.getSender() instanceof Player player
                                  && player.hasPermission("warps.pet"))
                          .executes(context -> pets((Player) context.getSource().getSender()))
                          .then(
                              Commands.literal("reply")
                                  .then(
                                      Commands.argument("token", StringArgumentType.word())
                                          .then(
                                              Commands.argument(
                                                      "name", StringArgumentType.greedyString())
                                                  .executes(context ->
                                                      active != null
                                                              && interactions.reply(
                                                                  (Player)
                                                                      context
                                                                          .getSource()
                                                                          .getSender(),
                                                                  StringArgumentType.getString(
                                                                      context, "token"),
                                                                  StringArgumentType.getString(
                                                                      context, "name"))
                                                          ? 1
                                                          : 0))))
                          .build(),
                      "Spawn a named dog");
            });
    reload();
  }

  private int pets(Player player) {
    ConfigSnapshot snapshot = active;
    if (snapshot == null) return 0;
    interactions.end(player);
    interactions.open(
        player,
        snapshot.pets().flow,
        player.getUniqueId(),
        result -> {
          if (result instanceof InvocationResult.Success<String>(String name)
              && validName(name)
              && active == snapshot
              && player.isOnline()
              && player.hasPermission("warps.pet")) {
            player
                .getWorld()
                .spawn(
                    player.getLocation(),
                    org.bukkit.entity.Wolf.class,
                    dog -> {
                      dog.setOwner(player);
                      dog.customName(Component.text(name));
                      dog.setCustomNameVisible(true);
                    });
          }
        });
    return Command.SINGLE_SUCCESS;
  }

  private static boolean validName(String name) {
    return !name.isBlank()
        && name.length() <= 32
        && name.chars().noneMatch(Character::isISOControl);
  }

  private static final class Pets {
    private MenuConfig selection;
    private TextPromptConfig naming;
    private transient Flow<UUID, String> flow;

    private void bind(InteractionService service) {
      TextPromptSelector prompts = naming.render();
      Flow<String, String> names = prompts.bind(service, "/warpspet reply");
      flow =
          selection
              .<String>builder()
              .action(
                  "pets:dog",
                  click -> {
                    String type =
                        click.metadata().get(NamespacedKey.fromString("pets:type"), String.class);
                    if (!"dog".equals(type)) return Menu.Decision.stay();
                    return Menu.Decision.go(
                        Transition.push(
                            names,
                            "",
                            true,
                            result ->
                                switch (result) {
                                  case InvocationResult.Success<String>(String name) ->
                                      Transition.complete(name);
                                  case InvocationResult.Cancelled<String> ignored ->
                                      Transition.resume();
                                  case InvocationResult.Interrupted<String>(
                                          InterruptionReason reason) ->
                                      Transition.interrupt(reason);
                                }));
                  })
              .action(
                  "pets:rename",
                  click -> {
                    ItemStack sword = click.session().foreground(click.address());
                    if (sword == null || !click.type().isRightClick()) return Menu.Decision.pass();
                    if (!sword.getType().name().endsWith("_SWORD")) return Menu.Decision.stay();
                    return Menu.Decision.go(
                        Transition.push(
                            names,
                            "",
                            true,
                            result -> {
                              if (result instanceof InvocationResult.Success<String>(String name)
                                  && validName(name)
                                  && click.player().hasPermission("warps.pet")) {
                                ItemStack renamed = sword.clone();
                                renamed.editMeta(meta -> meta.displayName(Component.text(name)));
                                click.session().update(click.address(), sword, renamed);
                              }
                              return Transition.resume();
                            }));
                  })
              .build()
              .flow();
    }
  }

  private LiteralCommandNode<CommandSourceStack> warpsCommand() {
    return Commands.literal("warps")
        .executes(context -> listWarps(context.getSource().getSender()))
        .then(
            Commands.literal("reload")
                .executes(context -> reloadWarps(context.getSource().getSender())))
        .then(
            Commands.literal("icon")
                .executes(context -> useWarp(context.getSource().getSender(), "icon", false))
                .then(
                    Commands.argument("name", StringArgumentType.greedyString())
                        .executes(context ->
                            useWarp(
                                context.getSource().getSender(),
                                StringArgumentType.getString(context, "name"),
                                true))))
        .then(
            Commands.argument("name", StringArgumentType.greedyString())
                .executes(context ->
                    useWarp(
                        context.getSource().getSender(),
                        StringArgumentType.getString(context, "name"),
                        false)))
        .build();
  }

  private int reloadWarps(CommandSender sender) {
    if (!sender.hasPermission("warps.reload")) {
      sender.sendMessage(Component.text("You do not have permission to reload warps."));
      return 0;
    }
    reload();
    sender.sendMessage(Component.text("Warp configuration reload started."));
    return Command.SINGLE_SUCCESS;
  }

  private int listWarps(CommandSender sender) {
    ConfigSnapshot snapshot = activeConfig(sender);
    if (snapshot == null) {
      return 0;
    }
    String names = String.join(", ", snapshot.warps().keySet().stream().sorted().toList());
    sender.sendMessage(Component.text("Warps: " + names));
    return Command.SINGLE_SUCCESS;
  }

  private ConfigSnapshot activeConfig(CommandSender sender) {
    ConfigSnapshot snapshot = active;
    if (snapshot == null) {
      sender.sendMessage(Component.text("Warp configuration is unavailable."));
      return null;
    }
    if (!sender.hasPermission("warps.use")) {
      sender.sendMessage(Component.text("You do not have permission to use warps."));
      return null;
    }
    return snapshot;
  }

  private int useWarp(CommandSender sender, String name, boolean giveIcon) {
    ConfigSnapshot snapshot = activeConfig(sender);
    if (snapshot == null) {
      return 0;
    }
    if (!(sender instanceof Player player)) {
      sender.sendMessage(Component.text("Only players can travel or collect a warp icon."));
      return 0;
    }
    if (giveIcon && !sender.hasPermission("warps.icon")) {
      sender.sendMessage(Component.text("You do not have permission to collect a warp icon."));
      return 0;
    }
    Settings.Warp warp = snapshot.warps().get(name);
    if (warp == null) {
      sender.sendMessage(Component.text("Unknown warp: " + name));
      return 0;
    }
    if (!giveIcon) {
      return travel(player, name, warp, snapshot);
    }
    ItemStack icon = warp.icon().render(Placeholder.unparsed("warp", name));
    if (warpTag.set(icon, name) && player.getInventory().addItem(icon).isEmpty()) {
      return Command.SINGLE_SUCCESS;
    }
    player.sendMessage(Component.text("Unable to give the warp icon."));
    return 0;
  }

  private void reload() {
    long id;
    CompletableFuture<ConfigSnapshot> previous;
    synchronized (publication) {
      if (!accepting) {
        return;
      }
      id = ++request;
      previous = pending;
      pending = null;
    }
    if (previous != null) {
      previous.cancel(false);
    }
    Path folder = getDataFolder().toPath();
    AsyncScheduler worker = getServer().getAsyncScheduler();
    GlobalRegionScheduler owner = getServer().getGlobalRegionScheduler();
    CompletableFuture<ConfigSnapshot> next =
        Prepared.loadAsync(
            task -> worker.runNow(this, ignored -> task.run()),
            task -> owner.execute(this, task),
            () -> prepare(folder));
    synchronized (publication) {
      pending = next;
    }
    next.whenComplete((snapshot, failure) -> finish(id, snapshot, failure));
  }

  private Prepared<ConfigSnapshot> prepare(Path folder) {
    Path settings = folder.resolve("warps.yml");
    Path messages = folder.resolve("messages.yml");
    Path vietnamese = folder.resolve("messages-vi.yml");
    ConfigLoader.copyDefault(settings, () -> getResource("warps.yml"));
    ConfigLoader.copyDefault(messages, () -> getResource("messages.yml"));
    ConfigLoader.copyDefault(vietnamese, () -> getResource("messages-vi.yml"));
    Prepared.Builder candidate = new Prepared.Builder();
    Settings prepared = candidate.include(loader.prepare(settings, Settings.class));
    Translations<Messages> translations =
        candidate.include(
            Translations.prepare(
                loader,
                Messages.class,
                messages,
                Map.of(
                    Locale.of("vi"),
                    vietnamese,
                    Locale.forLanguageTag("vi-VN"),
                    folder.resolve("messages-vi-VN.yml"))));
    Path petsFile = folder.resolve("pets.yml");
    ConfigLoader.copyDefault(petsFile, () -> getResource("pets.yml"));
    Pets pets = candidate.include(loader.prepare(petsFile, Pets.class));
    return candidate.build(new ConfigSnapshot(prepared.warps(), translations, pets));
  }

  private void finish(long id, ConfigSnapshot snapshot, Throwable failure) {
    synchronized (publication) {
      if (!accepting || id != request) return;
    }
    InteractionService started = null;
    if (failure == null) {
      try {
        if (interactions == null) started = new InteractionService(this);
        snapshot.pets().bind(started == null ? interactions : started);
      } catch (RuntimeException invalid) {
        failure = invalid;
      }
    }
    boolean current;
    synchronized (publication) {
      current = accepting && id == request;
      if (current) pending = null;
      if (current && failure == null) {
        if (started != null) interactions = started;
        active = snapshot;
      }
    }
    if (started != null && (!current || failure != null)) started.close();
    if (!current) return;
    if (failure == null) {
      interactions.invalidate();
      getLogger().info("Loaded " + snapshot.warps().size() + " warps.");
      return;
    }
    Throwable cause = failure instanceof CompletionException ? failure.getCause() : failure;
    if (cause instanceof ConfigException config) {
      getLogger().warning(Diagnostics.format(config, Locale.getDefault()));
    } else {
      getLogger().log(Level.WARNING, "Could not load warp configuration.", cause);
    }
  }

  private int travel(Player player, String name, Settings.Warp warp, ConfigSnapshot snapshot) {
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
                      this,
                      () -> {
                        if (active != snapshot || travels.get(id) != travel || !player.isOnline()) {
                          travels.remove(id, travel);
                          return;
                        }
                        if (failure != null || !Boolean.TRUE.equals(success)) {
                          travels.remove(id, travel);
                          player.sendMessage(messages.failed().render());
                        } else {
                          travel.finished = true;
                          player.sendMessage(
                              messages.arrived().render(Placeholder.unparsed("warp", name)));
                          player.playSound(warp.arrival().create());
                        }
                      },
                      () -> travels.remove(id, travel),
                      1);
              if (!scheduled) {
                travels.remove(id, travel);
              }
            } catch (RuntimeException rejected) {
              travels.remove(id, travel);
              if (active == snapshot) {
                getLogger().log(Level.FINE, "Warp feedback could not be scheduled.", rejected);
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

  @Override
  public void onDisable() {
    CompletableFuture<ConfigSnapshot> outstanding;
    synchronized (publication) {
      accepting = false;
      request++;
      outstanding = pending;
      pending = null;
      active = null;
    }
    if (outstanding != null) {
      outstanding.cancel(false);
    }
    if (interactions != null) interactions.close();
    travels.clear();
  }

  private record ConfigSnapshot(
      Map<String, Settings.Warp> warps, Translations<Messages> messages, Pets pets) {}

  private static final class Travel {
    private final long deadline;
    private volatile boolean finished;

    private Travel(long deadline) {
      this.deadline = deadline;
    }
  }
}

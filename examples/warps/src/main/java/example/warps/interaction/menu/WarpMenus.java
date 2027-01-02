package example.warps.interaction.menu;

import static com.google.common.base.Preconditions.*;
import static example.warps.interaction.menu.Controls.*;

import example.warps.WarpsPlugin;
import example.warps.config.Settings;
import example.warps.config.Snapshot;
import example.warps.interaction.Departure;
import example.warps.interaction.dialog.WarpAdventure;
import example.warps.interaction.editor.WarpEditor;
import example.warps.interaction.picker.Pickers;
import example.warps.interaction.prompt.InputSelector;
import example.warps.storage.Change;
import example.warps.warp.Effects;
import io.github.fishingnetstudios.ghe.interaction.Flow;
import io.github.fishingnetstudios.ghe.interaction.InteractionService;
import io.github.fishingnetstudios.ghe.interaction.InvocationResult;
import io.github.fishingnetstudios.ghe.interaction.Session;
import io.github.fishingnetstudios.ghe.interaction.Transition;
import io.github.fishingnetstudios.ghe.interaction.dialog.Dialogs;
import io.github.fishingnetstudios.ghe.interaction.menu.Menu;
import io.github.fishingnetstudios.ghe.interaction.menu.MenuSession;
import io.github.fishingnetstudios.ghe.interaction.menu.Metadata;
import io.github.fishingnetstudios.ghe.interaction.menu.Region;
import io.papermc.paper.threadedregions.scheduler.AsyncScheduler;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Function;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class WarpMenus {
  private final WarpsPlugin host;
  private final Dialogs dialogs;
  private final InputSelector inputs;
  private final WarpEditor editor;
  private final Set<MenuSession<Departure>> lists = Collections.newSetFromMap(new WeakHashMap<>());
  private static final String REGION = "warps:list";

  public WarpMenus(WarpsPlugin host, InteractionService service, Snapshot config) {
    this.host = host;
    dialogs = service.dialogs();
    if (config.adventure() != null && dialogs.supported()) config.adventure().validate(dialogs);
    inputs = new InputSelector(config, service);
    AsyncScheduler async = host.getServer().getAsyncScheduler();
    editor =
        new WarpEditor(
            host,
            new Pickers(config, inputs, task -> async.runNow(host, ignored -> task.run())),
            inputs);
    // Bind both layouts before publishing even if no manager is online.
    build(config, false, List.of());
    build(config, true, List.of());
  }

  public void refresh() {
    for (MenuSession<Departure> list : List.copyOf(lists)) list.refresh(REGION);
  }

  public Flow<UUID, Departure> list() {
    return (player, id) -> {
      Snapshot config = host.snapshot();
      List<TagResolver> tags =
          List.of("title", "previous", "next", "create", "search", "clear", "close").stream()
              .<TagResolver>map(k -> Placeholder.unparsed(k, config.label(player, k)))
              .toList();
      return build(config, player.hasPermission("warps.create"), tags).session();
    };
  }

  private Menu<Departure> build(Snapshot config, boolean manage, List<TagResolver> tags) {
    Menu.Builder<Departure> builder =
        config.screens().list(manage).<Departure>builder(tags.toArray(TagResolver[]::new));
    if (config.screens().adventureRegion()) {
      String id = "warps:adventure";
      builder
          .region(
              id,
              Region.eager(
                  true,
                  viewer ->
                      config.adventure() == null || !dialogs.supported()
                          ? List.of()
                          : List.of(
                              new Region.Entry(
                                  id,
                                  p ->
                                      item(
                                          Material.COMPASS,
                                          config.adventure().label(p, "adventure")),
                                  Metadata.EMPTY))))
          .action(
              id,
              click -> {
                if (config.adventure() == null
                    || !dialogs.supported()
                    || !host.available(click.player())) return Menu.Decision.stay();
                Flow<UUID, Departure> adventure =
                    (player, ignored) -> new WarpAdventure(host, dialogs, player).start();
                return go(
                    Transition.push(
                        adventure,
                        click.player().getUniqueId(),
                        true,
                        result ->
                            result
                                    instanceof
                                    InvocationResult.Success<Departure>(Departure departure)
                                ? Transition.complete(departure)
                                : Transition.resume()));
              });
    }
    return builder
        .region(
            REGION,
            Region.eager(
                true,
                viewer ->
                    host.snapshot().warps().entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .map(entry ->
                            new Region.Entry(
                                entry.getKey(),
                                p -> {
                                  String name = entry.getKey();
                                  ItemStack stack =
                                      entry
                                          .getValue()
                                          .icon()
                                          .render(Placeholder.unparsed("warp", name));
                                  stack.editMeta(meta -> meta.displayName(Component.text(name)));
                                  return stack;
                                },
                                Metadata.EMPTY))
                        .toList()))
        .onOpen(lists::add)
        .action(
            "warps:clear",
            click -> {
              click.session().filter(REGION, e -> true);
              return Menu.Decision.stay();
            })
        .action(
            "warps:search",
            click ->
                go(
                    Transition.push(
                        inputs,
                        "",
                        true,
                        result -> {
                          if (result instanceof InvocationResult.Success<String>(String query)) {
                            String match = query.strip().toLowerCase(Locale.ROOT);
                            click.session().filter(REGION, e -> false);
                            click
                                .session()
                                .filter(
                                    REGION, e -> e.key().toLowerCase(Locale.ROOT).contains(match));
                          }
                          return Transition.resume();
                        })))
        .action(
            "warps:create",
            click -> {
              if (!manage || !click.player().hasPermission("warps.create"))
                return Menu.Decision.stay();
              return go(
                  Transition.push(
                      editor,
                      "",
                      true,
                      result -> {
                        if (result instanceof InvocationResult.Success<Change>(Change change))
                          host.save(click.player(), change);
                        return Transition.resume();
                      }));
            })
        .action(
            "warps:details",
            click ->
                go(
                    Transition.push(
                        this::details,
                        key(click),
                        true,
                        result ->
                            result instanceof InvocationResult.Success<String>(String name)
                                ? Transition.complete(new Departure.Direct(name))
                                : Transition.resume())))
        .build();
  }

  private Session<String> details(Player player, String name) {
    Snapshot config = host.snapshot();
    Settings.Warp warp = config.warps().get(name);
    if (warp == null) return Session.of(session -> session.submit(Transition.cancel()));
    Function<String, String> text = k -> config.label(player, k);
    boolean edit = player.hasPermission("warps.edit"),
        delete = player.hasPermission("warps.delete");
    String row = ".." + (edit ? "E" : ".") + ".B." + (delete ? "D" : ".") + "..";
    Map<?, ?> location = (Map<?, ?>) config.data().entries().get(name).get("destination");
    Menu.Builder<String> menu =
        Menu.<String>builder(
                Component.text(name), warp.particle() == null ? "..S.T...." : "..S.T.P..", row)
            .button(
                'T',
                item(
                    Material.ENDER_PEARL,
                    text.apply("travel"),
                    String.valueOf(location.get("world")),
                    location.get("x") + ", " + location.get("y") + ", " + location.get("z"),
                    warp.cooldownSeconds() + "s"),
                "warps:travel")
            .button(
                'S',
                item(
                    Material.NOTE_BLOCK,
                    text.apply("sound"),
                    warp.arrival().create().name().asString()),
                "warps:sound")
            .button('B', item(Material.ARROW, text.apply("back")), "ghe:close")
            .action("warps:travel", c -> done(name))
            .action(
                "warps:sound",
                c -> {
                  player.playSound(warp.arrival().create());
                  return Menu.Decision.stay();
                });
    if (warp.particle() != null)
      menu.button(
              'P',
              item(Material.BLAZE_POWDER, text.apply("particle"), warp.particle().asString()),
              "warps:particle")
          .action(
              "warps:particle",
              c -> {
                Effects.show(player, warp.particle());
                return Menu.Decision.stay();
              });
    if (edit)
      menu.button('E', item(Material.WRITABLE_BOOK, text.apply("edit")), "warps:edit")
          .action(
              "warps:edit",
              c -> {
                if (!player.hasPermission("warps.edit")
                    || !host.snapshot().warps().containsKey(name)) return go(Transition.cancel());
                return go(
                    Transition.push(
                        editor,
                        name,
                        true,
                        result -> {
                          if (result instanceof InvocationResult.Success<Change>(Change change)) {
                            host.save(player, change);
                            return Transition.cancel();
                          }
                          return Transition.resume();
                        }));
              });
    if (delete)
      menu.button('D', item(Material.LAVA_BUCKET, text.apply("delete")), "warps:delete")
          .action(
              "warps:delete",
              c ->
                  go(
                      Transition.push(
                          confirm(config),
                          text.apply("delete") + " · " + name,
                          true,
                          result -> {
                            if (result instanceof InvocationResult.Success<Boolean>) {
                              host.save(player, new Change(name, name, null));
                              return Transition.cancel();
                            }
                            return Transition.resume();
                          })));
    return menu.build().session();
  }
}

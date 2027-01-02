package example.warps.interaction.dialog;

import static example.warps.config.AdventureScreens.Page.*;
import static io.github.fishingnetstudios.ghe.interaction.Transition.*;
import static io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.*;
import static net.kyori.adventure.text.minimessage.tag.resolver.Placeholder.unparsed;

import example.warps.WarpsPlugin;
import example.warps.config.AdventureScreens;
import example.warps.config.Settings;
import example.warps.config.Snapshot;
import example.warps.interaction.Departure;
import example.warps.warp.Arrival;
import io.github.fishingnetstudios.ghe.interaction.Session;
import io.github.fishingnetstudios.ghe.interaction.Transition;
import io.github.fishingnetstudios.ghe.interaction.dialog.*;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;

/** One compass journey. Replacing screens keeps navigation at a fixed stack depth. */
public final class WarpAdventure {
  private static final int PAGE_SIZE = 8;
  private final WarpsPlugin host;
  private final Dialogs dialogs;
  private final Player player;
  private final Snapshot config;
  private final AdventureScreens screens;
  private Map<String, Object> filters = Map.of();
  private Map<String, Object> preferences = Map.of();
  private List<String> matches = List.of();
  private int page;
  private boolean surprise;
  private String name;

  public WarpAdventure(WarpsPlugin host, Dialogs dialogs, Player player) {
    this.host = host;
    this.dialogs = dialogs;
    this.player = player;
    config = host.snapshot();
    screens = Objects.requireNonNull(config.adventure());
  }

  private Component label(String key) {
    return Component.text(screens.label(player, key));
  }

  private Component menu(String key) {
    return Component.text(config.label(player, key));
  }

  private Session<Departure> form(
      DialogDefinition screen,
      Map<String, Object> initial,
      Function<DialogResponse, Transition<Departure>> next) {
    return dialogs
        .bind(screen)
        .<Departure>onSubmit((reply, decision) ->
            decision.submit(host.available(player) ? next.apply(reply) : cancel()))
        .session(initial);
  }

  public Session<Departure> start() {
    return form(
        screens.render(ADVENTURE, config, player),
        Map.of(),
        reply ->
            reply.actionId().equals("guide")
                ? complete(new Departure.Guide(screens.render(GUIDE, config, player)))
                : replace(
                    form(
                        screens.render(INSTRUCTIONS, config, player),
                        Map.of(),
                        ignored -> replace(filters()))));
  }

  static List<String> matches(
      Map<String, Map<String, Object>> entries, String query, String world) {
    String search = query.strip().toLowerCase(Locale.ROOT);
    return entries.entrySet().stream()
        .filter(entry -> entry.getKey().toLowerCase(Locale.ROOT).contains(search))
        .filter(entry ->
            world == null
                || world.equals(((Map<?, ?>) entry.getValue().get("destination")).get("world")))
        .map(Map.Entry::getKey)
        .sorted()
        .toList();
  }

  static String suggest(List<String> names, String previous) {
    if (names.size() == 1) return names.getFirst();
    int skip = previous == null ? -1 : names.indexOf(previous);
    int index = ThreadLocalRandom.current().nextInt(names.size() - (skip < 0 ? 0 : 1));
    return names.get(skip >= 0 && index >= skip ? index + 1 : index);
  }

  private Session<Departure> filters() {
    return dialogs
        .bind(screens.render(FILTERS, config, player))
        .<Departure>onSubmit((reply, decision) -> {
          if (!host.available(player)) {
            decision.submit(cancel());
            return;
          }
          filters = reply.values();
          if (reply.actionId().equals("back")) {
            decision.submit(replace(start()));
            return;
          }
          matches =
              matches(
                  config.data().entries(),
                  reply.text("query"),
                  reply.bool("local") ? player.getWorld().getKey().asString() : null);
          if (matches.isEmpty()) {
            decision.retry(label("empty"));
            return;
          }
          page = 0;
          surprise = reply.actionId().equals("surprise");
          decision.submit(replace(surprise ? select(suggest(matches, null)) : browse()));
        })
        .session(filters);
  }

  private Builder dynamic(Component title) {
    return DialogDefinition.builder(Type.MULTI_ACTION, title)
        .pause(false)
        .timeout(1200)
        .columns(2)
        .exit(Button.cancel(menu("close")));
  }

  private Session<Departure> browse() {
    int first = page * PAGE_SIZE;
    int last = Math.min(first + PAGE_SIZE, matches.size());
    Builder screen =
        dynamic(
            menu("title")
                .append(
                    Component.text(
                        " · " + (page + 1) + "/" + Math.ceilDiv(matches.size(), PAGE_SIZE))));
    for (int n = first; n < last; n++)
      screen.button(Button.submit(Component.text(matches.get(n)), Integer.toString(n)));
    if (first > 0) screen.button(Button.submit(menu("previous"), "previous"));
    if (last < matches.size()) screen.button(Button.submit(menu("next"), "next"));
    screen.button(Button.submit(menu("back"), "back"));
    return form(
        screen.build(),
        Map.of(),
        reply ->
            replace(
                switch (reply.actionId()) {
                  case "previous" -> {
                    page--;
                    yield browse();
                  }
                  case "next" -> {
                    page++;
                    yield browse();
                  }
                  case "back" -> filters();
                  default -> select(matches.get(Integer.parseInt(reply.actionId())));
                }));
  }

  private Session<Departure> select(String selected) {
    if (!selected.equals(name)) preferences = Map.of();
    name = selected;
    return destination();
  }

  private String location() {
    Map<?, ?> at = (Map<?, ?>) config.data().entries().get(name).get("destination");
    return at.get("world") + " · " + at.get("x") + ", " + at.get("y") + ", " + at.get("z");
  }

  private Session<Departure> destination() {
    Settings.Warp warp = config.warps().get(name);
    Builder screen =
        dynamic(Component.text(name))
            .body(
                new Item(
                    () -> warp.icon().render(unparsed("warp", name)),
                    new Message(Component.text(location()), 200),
                    true,
                    true,
                    48,
                    48))
            .body(
                new Message(
                    menu("cooldown").append(Component.text(" · " + warp.cooldownSeconds() + "s")),
                    240))
            .button(Button.submit(label("effects"), "effects"));
    if (matches.size() > 1) screen.button(Button.submit(label("reroll"), "reroll"));
    screen.button(Button.submit(menu("back"), "back"));
    return form(
        screen.build(),
        Map.of(),
        reply ->
            replace(
                switch (reply.actionId()) {
                  case "reroll" -> select(suggest(matches, name));
                  case "back" -> surprise ? filters() : browse();
                  default -> preferences();
                }));
  }

  private Session<Departure> preferences() {
    return form(
        screens.render(PREFERENCES, config, player, unparsed("warp", name)),
        preferences,
        reply -> {
          preferences = reply.values();
          Arrival arrival =
              new Arrival(
                  reply.bool("sound"),
                  Arrival.Style.valueOf(reply.option("style").toUpperCase(Locale.ROOT)),
                  reply.number("intensity"));
          return replace(
              switch (reply.actionId()) {
                case "preview" -> preview(arrival);
                case "back" -> destination();
                default -> boardingPass(arrival);
              });
        });
  }

  // Give the player a clear view of the world before restoring the same controls.
  private Session<Departure> preview(Arrival arrival) {
    return new Session<>() {
      private ScheduledTask task;

      protected void open() {
        if (!host.available(player)
            || !new Departure.Trip(name, config, arrival).current(host.snapshot())) {
          player.sendMessage(menu("denied"));
          submit(cancel());
          return;
        }
        arrival.play(player, config.warps().get(name));
        task =
            player
                .getScheduler()
                .runDelayed(
                    host,
                    ignored -> {
                      if (active()) service().guard(this, () -> submit(replace(preferences())));
                    },
                    null,
                    30);
        if (task == null) submit(cancel());
      }

      protected void close() {
        if (task != null) task.cancel();
      }
    };
  }

  private Session<Departure> boardingPass(Arrival arrival) {
    Settings.Warp warp = config.warps().get(name);
    String off = screens.label(player, "off");
    NamespacedKey particle = arrival.particle(warp);
    String style =
        switch (arrival.style()) {
          case DEFAULT -> particle == null ? off : particle.asString();
          case PORTAL -> screens.label(player, "portal");
          case SPARKS -> screens.label(player, "sparks");
        };
    DialogDefinition pass =
        screens.render(
            BOARDING_PASS,
            config,
            player,
            unparsed("warp", name),
            unparsed("location", location()),
            unparsed("seconds", Integer.toString(warp.cooldownSeconds())),
            unparsed(
                "selected_sound",
                arrival.sound() ? warp.arrival().create().name().asString() : off),
            unparsed("selected_style", style),
            unparsed("percent", Integer.toString(Math.round(arrival.intensity()))));
    return form(
        pass,
        Map.of(),
        reply ->
            reply.actionId().equals("depart")
                ? complete(new Departure.Trip(name, config, arrival))
                : replace(preferences()));
  }
}

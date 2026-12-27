package example.warps.interaction.picker;

import static com.google.common.base.Preconditions.*;
import static example.warps.interaction.menu.Controls.*;

import example.warps.config.Snapshot;
import example.warps.interaction.prompt.InputSelector;
import example.warps.warp.Effects;
import io.github.fishingnetstudios.ghe.config.model.ItemStackCodec;
import io.github.fishingnetstudios.ghe.interaction.Flow;
import io.github.fishingnetstudios.ghe.interaction.InvocationResult;
import io.github.fishingnetstudios.ghe.interaction.Session;
import io.github.fishingnetstudios.ghe.interaction.Transition;
import io.github.fishingnetstudios.ghe.interaction.menu.Menu;
import io.github.fishingnetstudios.ghe.interaction.menu.MenuSession;
import io.github.fishingnetstudios.ghe.interaction.menu.MenuSession.Address;
import io.github.fishingnetstudios.ghe.interaction.menu.Metadata;
import io.github.fishingnetstudios.ghe.interaction.menu.Region;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class Pickers {
  public enum Kind {
    ICON,
    SOUND,
    PARTICLE
  }

  public record Choice(String key, Map<String, Object> icon) {}

  private final Snapshot config;
  private final InputSelector inputs;
  private final Executor worker;
  private final Map<String, Material> materials = new java.util.TreeMap<>();
  private final List<String> sounds, particles;
  private static final String REGION = "warps:entries";
  private static final NamespacedKey CATEGORY = NamespacedKey.fromString("warps:category");
  private static final List<String> GROUPS =
      List.of("all", "ambient", "block", "entity", "item", "music", "other");

  public Pickers(Snapshot config, InputSelector inputs, Executor worker) {
    this.config = config;
    this.inputs = inputs;
    this.worker = worker;
    for (Material material : Material.values())
      if (!material.isLegacy() && material.isItem() && !material.isAir())
        materials.put(material.getKey().asString(), material);
    sounds =
        Effects.sounds().stream()
            .map(Effects.sounds()::getKeyOrThrow)
            .map(NamespacedKey::asString)
            .sorted()
            .toList();
    particles =
        Arrays.stream(Particle.values())
            .filter(p -> p.getDataType() == Void.class)
            .map(p -> p.getKey().asString())
            .sorted()
            .toList();
  }

  public Flow<Boolean, Choice> flow(Kind kind) {
    return (player, skip) -> new Browser(player, kind, skip).open();
  }

  static boolean matches(String key, String query, String group) {
    String prefix = key.substring(key.indexOf(':') + 1).split("\\.", 2)[0];
    String actual = GROUPS.subList(1, 6).contains(prefix) ? prefix : "other";
    return key.contains(query) && (group.equals("all") || group.equals(actual));
  }

  private final class Browser {
    private final Player player;
    private final Kind kind;
    private final boolean skip;
    private String search = "", category = "all";

    Browser(Player player, Kind kind, boolean skip) {
      this.player = player;
      this.kind = kind;
      this.skip = skip;
    }

    private String text(String key) {
      return config.label(player, key);
    }

    private Region.Entry entry(String id) {
      return new Region.Entry(
          id,
          viewer ->
              switch (kind) {
                case ICON -> item(materials.get(id), id);
                case PARTICLE -> item(Material.BLAZE_POWDER, id, text("preview"));
                case SOUND -> item(Material.NOTE_BLOCK, id, text("preview"));
              },
          Metadata.EMPTY);
    }

    private Region source() {
      if (kind == Kind.SOUND) {
        List<String> keys = sounds;
        return Region.lazy(
            true,
            100,
            request -> {
              String query = search, group = category;
              return CompletableFuture.supplyAsync(
                  () -> {
                    List<Region.Entry> entries =
                        keys.stream()
                            .filter(id -> matches(id, query, group))
                            .skip((long) request.page() * request.capacity())
                            .limit(request.capacity() + 1L)
                            .map(this::entry)
                            .toList();
                    return new Region.Page(
                        entries.subList(0, Math.min(entries.size(), request.capacity())),
                        entries.size() > request.capacity());
                  },
                  worker);
            });
      }
      return Region.eager(
          true,
          viewer ->
              (kind == Kind.ICON ? materials.keySet().stream() : particles.stream())
                  .map(this::entry)
                  .toList());
    }

    private Session<Choice> open() {
      boolean icon = kind == Kind.ICON;
      String controls = icon ? "BPS.DUC.N" : skip ? "BPS.K.C.N" : "BPS...C.N";
      Menu.Builder<Choice> menu =
          Menu.<Choice>builder(
                  Component.text(text(kind.name().toLowerCase(Locale.ROOT))),
                  "EEEEEEEEE",
                  "EEEEEEEEE",
                  "EEEEEEEEE",
                  "EEEEEEEEE",
                  kind == Kind.SOUND ? ".0123456." : ".........",
                  controls)
              .cell(
                  'E', new Menu.Cell(p -> null, "warps:select", Metadata.EMPTY, null, REGION, null))
              .region(REGION, source())
              .action("warps:select", this::select)
              .button('P', item(Material.ARROW, text("previous")), "ghe:previous-page")
              .button('N', item(Material.ARROW, text("next")), "ghe:next-page")
              .button('B', item(Material.BARRIER, text("back")), "ghe:close")
              .cell(
                  'S',
                  new Menu.Cell(
                      p -> item(Material.SPYGLASS, text("search"), search),
                      "warps:search",
                      Metadata.EMPTY,
                      null,
                      null,
                      null))
              .button('C', item(Material.MILK_BUCKET, text("clear")), "warps:clear")
              .action(
                  "warps:clear",
                  click -> {
                    filter(click.session(), "", "all");
                    return Menu.Decision.stay();
                  })
              .action(
                  "warps:search",
                  click ->
                      go(
                          Transition.push(
                              inputs,
                              search,
                              true,
                              result -> {
                                if (result
                                    instanceof InvocationResult.Success<String>(String value))
                                  filter(click.session(), value, category);
                                return Transition.resume();
                              })));
      if (skip)
        menu.button('K', item(Material.FEATHER, text("skip")), "warps:skip")
            .action("warps:skip", click -> done(new Choice("", Map.of())));
      if (icon) {
        menu.cell(
                'D',
                new Menu.Cell(
                    p -> item(Material.HOPPER, text("deposit")),
                    null,
                    Metadata.EMPTY,
                    new Menu.Rules(true, true, 99, stack -> !stack.isEmpty()),
                    null,
                    null))
            .button('U', item(Material.LIME_DYE, text("use-item")), "warps:copy")
            .action(
                "warps:copy",
                click -> {
                  ItemStack stack = click.session().foreground(new Address.Fixed(49));
                  if (stack == null) {
                    player.sendMessage(Component.text(text("deposit")));
                    return Menu.Decision.stay();
                  }
                  try {
                    return done(
                        new Choice(
                            stack.getType().getKey().asString(), ItemStackCodec.capture(stack)));
                  } catch (RuntimeException failure) {
                    player.sendMessage(Component.text(text("failed")));
                    return Menu.Decision.stay();
                  }
                });
      }
      if (kind == Kind.SOUND) {
        for (int i = 0; i < GROUPS.size(); i++) {
          String group = GROUPS.get(i);
          menu.cell(
              (char) ('0' + i),
              new Menu.Cell(
                  p ->
                      item(
                          group.equals(category) ? Material.LIME_DYE : Material.GRAY_DYE,
                          text(group)),
                  "warps:group",
                  new Metadata(Map.of(CATEGORY, group)),
                  null,
                  null,
                  null));
        }
        menu.action(
            "warps:group",
            click -> {
              filter(click.session(), search, click.metadata().get(CATEGORY, String.class));
              return Menu.Decision.stay();
            });
      }
      return menu.build().session();
    }

    private void filter(MenuSession<Choice> menu, String value, String group) {
      String query = value.strip().toLowerCase(Locale.ROOT);
      if (search.equals(query) && category.equals(group)) return;
      String previous = category;
      category = group;
      search = query;
      // Re-evaluate the dynamic icons in the search and category rows.
      menu.background(new Address.Fixed(47), null);
      if (kind == Kind.SOUND) {
        if (!previous.equals(group)) {
          menu.background(new Address.Fixed(37 + GROUPS.indexOf(previous)), null);
          menu.background(new Address.Fixed(37 + GROUPS.indexOf(group)), null);
        }
        menu.refreshFromStart(REGION);
      } else {
        menu.filter(REGION, e -> false);
        menu.filter(REGION, e -> e.key().contains(query));
      }
    }

    private Menu.Decision<Choice> select(Menu.Click<Choice> click) {
      String id = key(click);
      if (kind != Kind.ICON && click.type().isRightClick()) {
        NamespacedKey key = NamespacedKey.fromString(id);
        if (kind == Kind.SOUND) {
          Sound sound = Effects.sounds().get(key);
          if (sound != null) player.playSound(player.getLocation(), sound, 1, 1);
        } else Effects.show(player, key);
        return Menu.Decision.stay();
      }
      return done(new Choice(id, kind == Kind.ICON ? Map.of("material", id) : Map.of()));
    }
  }
}

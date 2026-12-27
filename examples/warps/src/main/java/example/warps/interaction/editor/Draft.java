package example.warps.interaction.editor;

import static com.google.common.base.Preconditions.*;
import static example.warps.interaction.menu.Controls.*;

import example.warps.config.Defaults;
import example.warps.config.Snapshot;
import example.warps.interaction.picker.Pickers.Choice;
import example.warps.interaction.picker.Pickers.Kind;
import example.warps.storage.Change;
import java.util.LinkedHashMap;
import java.util.Map;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.entity.Player;

final class Draft {
  final String original;
  final Defaults defaults;
  final Map<String, Object> fields = new LinkedHashMap<>();
  String name;
  String icon;

  Draft(Player player, Snapshot snapshot, String original) {
    this.original = original;
    defaults = snapshot.defaults();
    name = original == null ? "" : original;
    if (original == null) {
      here(player);
      fields.put("cooldown-seconds", defaults.cooldown());
      choose(Kind.SOUND, new Choice("", Map.of()));
      choose(Kind.PARTICLE, new Choice("", Map.of()));
    } else {
      fields.putAll(snapshot.data().entries().get(original));
      icon =
          snapshot
              .warps()
              .get(original)
              .icon()
              .render(Placeholder.unparsed("warp", name))
              .getType()
              .getKey()
              .asString();
    }
  }

  void here(Player player) {
    Location at = player.getLocation();
    at.checkFinite();
    fields.put(
        "destination",
        Map.of(
            "world",
            at.getWorld().getKey().asString(),
            "x",
            at.getX(),
            "y",
            at.getY(),
            "z",
            at.getZ(),
            "yaw",
            at.getYaw(),
            "pitch",
            at.getPitch()));
  }

  void choose(Kind kind, Choice value) {
    switch (kind) {
      case ICON -> {
        icon = value.key();
        fields.put("icon", value.icon());
      }
      case SOUND ->
          fields.put(
              "arrival",
              Map.of(
                  "sound",
                  value.key().isEmpty() ? defaults.sound() : value.key(),
                  "source",
                  "player"));
      case PARTICLE ->
          fields.put("particle", value.key().isEmpty() ? defaults.particle() : value.key());
    }
  }

  String destination() {
    Map<?, ?> point = (Map<?, ?>) fields.get("destination");
    return point.get("world")
        + " "
        + point.get("x")
        + ", "
        + point.get("y")
        + ", "
        + point.get("z");
  }

  Change change() {
    return new Change(original, name, fields);
  }
}

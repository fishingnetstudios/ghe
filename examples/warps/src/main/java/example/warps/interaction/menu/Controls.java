package example.warps.interaction.menu;

import static com.google.common.base.Preconditions.*;
import static example.warps.interaction.menu.Controls.*;

import example.warps.config.Snapshot;
import io.github.fishingnetstudios.ghe.interaction.Flow;
import io.github.fishingnetstudios.ghe.interaction.Transition;
import io.github.fishingnetstudios.ghe.interaction.menu.Menu;
import io.github.fishingnetstudios.ghe.interaction.menu.MenuSession;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class Controls {
  private Controls() {}

  public static ItemStack item(Material material, String label, String... hints) {
    ItemStack icon = new ItemStack(material);
    icon.editMeta(meta -> {
      meta.displayName(
          Component.text(label, NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false));
      if (hints.length > 0)
        meta.lore(
            java.util.Arrays.stream(hints)
                .map(line ->
                    Component.text(line, NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false))
                .toList());
    });
    return icon;
  }

  public static <T> Menu.Decision<T> go(Transition<T> transition) {
    return Menu.Decision.go(transition);
  }

  public static <T> Menu.Decision<T> done(T value) {
    return go(Transition.complete(value));
  }

  public static Flow<String, Boolean> confirm(Snapshot config) {
    return (player, title) ->
        Menu.<Boolean>builder(Component.text(title), "...Y.N...")
            .button('Y', item(Material.LIME_CONCRETE, config.label(player, "confirm")), "warps:yes")
            .button('N', item(Material.RED_CONCRETE, config.label(player, "back")), "ghe:close")
            .action("warps:yes", click -> done(true))
            .build()
            .session();
  }

  public static String key(Menu.Click<?> click) {
    return ((MenuSession.Address.Keyed) click.address()).key();
  }
}

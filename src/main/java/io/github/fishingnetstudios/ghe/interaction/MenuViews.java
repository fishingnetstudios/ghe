package io.github.fishingnetstudios.ghe.interaction;

import static com.google.common.base.Preconditions.checkState;

import io.github.fishingnetstudios.ghe.interaction.menu.MenuSession;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.jetbrains.annotations.Nullable;

/** Physical view lifetime for one viewer. An outgoing menu can outlive its stack entry. */
final class MenuViews {
  // Capture the inventory itself. Resuming the same holder creates a different inventory.
  private record Opening(MenuSession<?> menu, Inventory inventory, long count) {
    Opening(MenuSession<?> menu) {
      this(menu, menu.getInventory(), menu.openCount());
    }

    boolean matches(InventoryView view) {
      return view.getPlayer() == menu.player()
          && inventory.equals(view.getTopInventory())
          && view.getTopInventory().getHolder(false) == menu;
    }
  }

  private final Player player;
  private @Nullable Opening visible;
  private @Nullable Opening opening;

  MenuViews(Player player) {
    this.player = player;
  }

  boolean show(MenuSession<?> menu) {
    checkState(opening == null && menu.player() == player, "Invalid menu switch");
    Opening next = new Opening(menu);
    Opening previous = visible;
    if (previous != null && !previous.matches(player.getOpenInventory())) {
      visible = null;
      menu.service().end(player);
      return false;
    }
    opening = next;
    try {
      // Paper fires OPEN_NEW synchronously. Closing first would put the client in gameplay.
      InventoryView opened = player.openInventory(next.inventory());
      return opened != null
          && next.matches(opened)
          && menu.active(next.count())
          && next.matches(player.getOpenInventory());
    } finally {
      opening = null;
      // An open can fail after the old close event, or a listener can replace the view.
      // Keep ownership only of the exact inventory that is actually still displayed.
      InventoryView actual = player.getOpenInventory();
      if (next.matches(actual)) visible = next;
      else if (previous != null && previous.matches(actual)) visible = previous;
      else visible = null;
    }
  }

  boolean expects(InventoryView view) {
    return opening != null && opening.matches(view);
  }

  boolean hasView() {
    return visible != null || opening != null;
  }

  boolean owns(InventoryView view) {
    return visible != null && visible.matches(view);
  }

  void closed(InventoryCloseEvent event) {
    if (!owns(event.getView())) return;
    Opening old = visible;
    visible = null;
    if (opening != null && event.getReason() == InventoryCloseEvent.Reason.OPEN_NEW) return;
    if (old.menu().active(old.count())) old.menu().closed(event.getReason());
    else old.menu().service().end(player);
  }

  void close() {
    Opening old = visible;
    visible = null;
    if (old != null && old.matches(player.getOpenInventory())) player.closeInventory();
  }
}

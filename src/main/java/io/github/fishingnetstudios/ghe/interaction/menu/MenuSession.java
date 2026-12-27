package io.github.fishingnetstudios.ghe.interaction.menu;

import static com.google.common.base.Preconditions.*;

import io.github.fishingnetstudios.ghe.interaction.InteractionService;
import io.github.fishingnetstudios.ghe.interaction.InterruptionReason;
import io.github.fishingnetstudios.ghe.interaction.Session;
import io.github.fishingnetstudios.ghe.interaction.Transition;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.stream.Stream;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * Main-thread logical inventory. Item access copies stacks. Setting a foreground transfers
 * responsibility to this session. Use collect to take ownership before replacing it.
 * @since 0.1.0
 */
public final class MenuSession<O> extends Session<O> implements InventoryHolder {
  /**
   * Logical identity within one menu. Fixed slots sort first, then region IDs in string order.
   * Within a region, positions sort numerically before exact, case-sensitive entry keys.
   * This order also governs bulk recovery, including hidden deposits.
   * {@snippet :
   * Address storage = new Address.Positional("pets:storage", 12);
   * Address pet = new Address.Keyed("pets:list", "apple");
   * }
   * @since 0.1.0
   */
  public sealed interface Address extends Comparable<Address> {
    /** Physical slot outside a region, numbered from zero. @since 0.1.0 */
    record Fixed(int slot) implements Address {
      public Fixed {
        checkArgument(slot >= 0 && slot < 54, "Expected a menu slot from 0 to 53, got %s", slot);
      }

      @Override
      public String region() {
        return "";
      }
    }

    /** Absolute zero-based index before filtering or paging. @since 0.1.0 */
    record Positional(String region, int index) implements Address {
      public Positional {
        Menu.key(region);
        checkArgument(index >= 0, "Negative index %s in %s", index, region);
      }
    }

    /** Stable provider key that follows an entry across reordering. @since 0.1.0 */
    record Keyed(String region, String key) implements Address {
      public Keyed {
        Menu.key(region);
        checkArgument(!checkNotNull(key, "key").isBlank(), "Missing key for %s", region);
      }
    }

    /** Region ID, or the empty string for a fixed slot. @since 0.1.0 */
    String region();

    @Override
    default int compareTo(Address other) {
      checkNotNull(other, "other");
      int byRegion = region().compareTo(other.region());
      if (byRegion != 0) return byRegion;
      return switch (this) {
        case Fixed fixed -> Integer.compare(fixed.slot(), ((Fixed) other).slot());
        case Positional position ->
            other instanceof Positional right
                ? Integer.compare(position.index(), right.index())
                : -1;
        case Keyed entry -> other instanceof Keyed right ? entry.key().compareTo(right.key()) : 1;
      };
    }
  }

  final Menu<O> menu;
  private final Map<String, Pages> pages = new HashMap<>();
  private final Map<Address, ItemStack> contents = new HashMap<>();
  private final Map<Address, ItemStack> backgrounds = new HashMap<>();
  private Inventory inventory;
  private boolean initializing;
  private boolean rendering;
  private boolean disposed;
  private boolean attached;
  private long mapping;
  private long timeoutTicks;

  MenuSession(Menu<O> menu) {
    this.menu = menu;
    menu.regions.forEach((id, region) -> pages.put(id, new Pages(this, id, region)));
  }

  /** Sets a fresh timeout for each opening before the first use. @since 0.1.0 */
  public MenuSession<O> timeout(long ticks) {
    checkState(openCount() == 0, "Menu already initialized");
    checkArgument(ticks > 0, "Expected positive timeout in ticks");
    timeoutTicks = ticks;
    return this;
  }

  @Override
  public Inventory getInventory() {
    return checkNotNull(inventory, "Menu not opened");
  }

  @ApiStatus.Internal
  public boolean owns(InteractionService owner, InventoryView view) {
    return inventory != null
        && owner == service()
        && inventory.equals(view.getTopInventory())
        && view.getTopInventory().getHolder(false) == this
        && view.getPlayer() == player();
  }

  @Override
  protected void open() {
    checkState(!disposed && !attached, "Session already open or closed");
    if (timeoutTicks > 0) scheduleTimeout(timeoutTicks);
    inventory = plugin().getServer().createInventory(this, menu.layout.length(), menu.title);
    initializing = true;
    try {
      for (Pages region : pages.values()) {
        region.open();
        if (!active()) return;
      }
      if (openCount() == 1) menu.initialize.accept(this);
      if (!active()) return;
    } finally {
      initializing = false;
    }
    render(null, null);
    if (!active()) return;
    attached = true;
    if (!service().showMenu(this)) {
      attached = false;
      submit(Transition.interrupt(InterruptionReason.OPEN_REJECTED));
    }
  }

  Menu.Cell cell(int slot) {
    return menu.cells.get(menu.layout.charAt(checkElementIndex(slot, menu.layout.length())));
  }

  private Pages region(String id) {
    return checkNotNull(pages.get(id), "Unknown region %s", id);
  }

  private String target(Menu.Cell cell) {
    return cell.target() == null ? pages.keySet().iterator().next() : cell.target();
  }

  private Pages.Position position(int slot) {
    Menu.Cell cell = cell(slot);
    return cell == null || cell.region() == null ? null : region(cell.region()).at(slot);
  }

  /** Resolves a physical slot, returning null for an unfilled region position. @since 0.1.0 */
  public @Nullable Address address(int slot) {
    Menu.Cell cell = cell(slot);
    if (cell == null || cell.region() == null) return new Address.Fixed(slot);
    Pages.Position position = position(slot);
    return position == null ? null : position.address();
  }

  public int page(String id) {
    return region(id).index();
  }

  /**
   * Discard the visible lazy page after changing its query and request page zero.
   * Call on the viewer's owner, for example {@code session.refreshFromStart("warps:sounds")}.
   * Suspended menus defer the request until resumed. Deposits remain owned even if the new
   * result is empty or fails.
   *
   * @throws IllegalStateException for eager regions
   * @since 0.1.0
   */
  public void refreshFromStart(String id) {
    checkMutable();
    region(id).refreshFromStart();
  }

  public void refresh(String id) {
    checkMutable();
    region(id).refresh();
  }

  public void filter(String id, Predicate<Region.Entry> filter) {
    checkMutable();
    region(id).filter(filter);
  }

  /** Changes a private copy and validates it before replacing eager contents. @since 0.1.0 */
  public void edit(String id, Consumer<List<Region.Entry>> change) {
    checkMutable();
    region(id).edit(checkNotNull(change)::accept);
  }

  /** Removes a lazy keyed entry by its exact provider ID. @since 0.1.0 */
  public void removeEntry(String id, String key) {
    removeEntry(new Address.Keyed(id, key));
  }

  /** Removes a lazy positional entry by its absolute index. @since 0.1.0 */
  public void removeEntry(String id, int index) {
    removeEntry(new Address.Positional(id, index));
  }

  /**
   * On the owner, recover a permanently removed lazy entry and reload the current page.
   * A saved address can identify a hidden deposit. Use {@link #edit} for eager regions.
   * {@snippet :
   * session.removeEntry("pets:storage", 12);
   * session.removeEntry(new Address.Keyed("pets:list", "apple"));
   * }
   * @throws IllegalArgumentException for a fixed slot, unknown region or mismatched identity
   * @throws IllegalStateException for an inactive session or eager region
   * @since 0.1.0
   */
  public void removeEntry(Address address) {
    checkMutable();
    checkNotNull(address, "address");
    checkArgument(!(address instanceof Address.Fixed), "Fixed slots have no region");
    Pages target = pages.get(address.region());
    checkArgument(target != null, "Unknown region %s", address.region());
    target.remove(address);
  }

  public @Nullable ItemStack foreground(Address address) {
    return copy(contents.get(checkNotNull(address)));
  }

  /**
   * Replace a retained foreground after editing a detached copy. The old value must still
   * match and the amount and material must stay unchanged. Works during suspension.
   * @since 0.1.0
   */
  public boolean update(Address address, ItemStack expected, ItemStack replacement) {
    checkMutable();
    checkState(!disposed, "Closed menu");
    checkArgument(
        !empty(expected)
            && !empty(replacement)
            && expected.getType() == replacement.getType()
            && expected.getAmount() == replacement.getAmount()
            && replacement.getAmount() <= replacement.getMaxStackSize(),
        "Expected same material and quantity");
    if (!expected.equals(contents.get(checkNotNull(address)))) return false;
    contents.put(address, replacement.clone());
    render(address, null);
    return true;
  }

  public @Nullable ItemStack collect(Address address) {
    checkMutable();
    checkState(!disposed, "Closed menu");
    ItemStack taken = contents.remove(checkNotNull(address));
    render(address, null);
    return taken;
  }

  public void deposit(int slot, ItemStack item) {
    checkMutable();
    Address address = checkNotNull(address(slot), "No logical slot");
    checkState(
        !disposed && !frozen(slot) && cell(slot) != null && cell(slot).rules() != null,
        "Expected active editable slot");
    checkArgument(
        !empty(item)
            && item.getAmount() <= Math.min(item.getMaxStackSize(), cell(slot).rules().limit()),
        "Invalid amount");
    checkState(!contents.containsKey(address), "Collect existing item before replacing it");
    contents.put(address, item.clone());
    render(address, null);
  }

  public void background(Address address, @Nullable ItemStack icon) {
    checkMutable();
    checkState(!disposed, "Closed menu");
    if (empty(icon)) backgrounds.remove(checkNotNull(address));
    else backgrounds.put(checkNotNull(address), icon.clone());
    render(address, null);
  }

  private static boolean empty(ItemStack item) {
    return item == null || item.isEmpty();
  }

  private static ItemStack copy(ItemStack item) {
    return empty(item) ? null : item.clone();
  }

  private boolean frozen(int slot) {
    Menu.Cell cell = cell(slot);
    return cell != null
        && (cell.region() != null && region(cell.region()).frozen()
            || Menu.navigation(cell.action()) && region(target(cell)).frozen());
  }

  void controls(String id, ItemStack item) {
    for (int slot = 0; slot < inventory.getSize(); slot++) {
      Menu.Cell cell = cell(slot);
      if (cell != null && Menu.navigation(cell.action()) && id.equals(target(cell))) {
        inventory.setItem(slot, copy(item));
      }
    }
  }

  private void checkMutable() {
    checkState(!rendering, "Menu renderers must not mutate the menu");
  }

  ItemStack loading(IntFunction<ItemStack> renderer, int frame) {
    checkMutable();
    rendering = true;
    try {
      return renderer.apply(frame);
    } finally {
      rendering = false;
    }
  }

  void invalidateClicks() {
    mapping++;
  }

  void renderRegion(String id) {
    render(null, id);
  }

  private void render(@Nullable Address changed, @Nullable String region) {
    if (initializing || disposed || inventory == null || !active()) return;
    checkMutable();
    invalidateClicks();
    rendering = true;
    try {
      for (int slot = 0; slot < inventory.getSize(); slot++) {
        Menu.Cell cell = cell(slot);
        if (cell == null) continue;
        boolean control = Menu.navigation(cell.action());
        if (region != null && !region.equals(control ? target(cell) : cell.region())) continue;
        if (control && frozen(slot)) continue;
        Pages.Position position = position(slot);
        Address address =
            cell.region() == null
                ? new Address.Fixed(slot)
                : position == null ? null : position.address();
        if (changed != null && !changed.equals(address)) continue;
        ItemStack display = contents.get(address);
        if (display == null) display = backgrounds.get(address);
        if (display == null) {
          display = (position == null ? cell.icon() : position.entry().icon()).apply(player());
          if (!active()) return;
        }
        inventory.setItem(slot, copy(display));
        if (changed != null) return;
      }
    } finally {
      rendering = false;
    }
  }

  @ApiStatus.Internal
  public void click(InventoryClickEvent event) {
    int slot = event.getRawSlot();
    if (!attached || !active() || slot < 0) return;
    if (slot >= inventory.getSize()) {
      if (event.isShiftClick()) quickPlace(event);
      else if (event.getClick() != ClickType.DOUBLE_CLICK
          && event.getAction() != org.bukkit.event.inventory.InventoryAction.COLLECT_TO_CURSOR
          && event.getAction() != org.bukkit.event.inventory.InventoryAction.MOVE_TO_OTHER_INVENTORY
          && event.getAction() != org.bukkit.event.inventory.InventoryAction.UNKNOWN)
        event.setCancelled(false);
      return;
    }
    handle(event, slot, false);
  }

  private void handle(InventoryClickEvent event, int slot, boolean fromPlayer) {
    if (frozen(slot)) return;
    Address address = address(slot);
    if (address == null) return;
    Menu.Cell cell = cell(slot);
    String action = cell == null ? null : cell.action();
    String target = Menu.navigation(action) ? target(cell) : null;
    Pages.Position position = position(slot);
    Metadata metadata = cell == null ? Metadata.EMPTY : cell.metadata();
    if (position != null) metadata = position.entry().metadata();
    Menu.Click<O> click =
        new Menu.Click<>(
            this,
            player(),
            slot,
            menu.layout.charAt(slot),
            action,
            target,
            event.getClick(),
            menu.metadata,
            metadata,
            address);
    long version = mapping;
    Menu.Decision<O> decision =
        menu.slots.containsKey(slot) ? menu.slots.get(slot).apply(click) : Menu.Decision.pass();
    if (decision.kind() == Menu.Decision.Kind.PASS
        && currentClick(version, slot)
        && action != null
        && menu.actions.containsKey(action)) {
      decision = menu.actions.get(action).apply(click);
    }
    if (decision.kind() == Menu.Decision.Kind.PASS && currentClick(version, slot))
      decision = menu.handler.apply(click);
    if (!attached || !active()) return;
    switch (decision.kind()) {
      case STAY -> {
        return;
      }
      case NAVIGATE -> {
        submit(decision.transition());
        return;
      }
      case PASS -> {
        if (!currentClick(version, slot)) return;
        if (target != null) {
          region(target).turn(action.equals("ghe:next-page"));
          return;
        }
        if ("ghe:close".equals(action)) {
          submit(Transition.cancel());
          return;
        }
        if ("ghe:interrupt".equals(action)) {
          submit(Transition.interrupt(InterruptionReason.REQUESTED));
          return;
        }
      }
      case TRANSFER -> {
        if (!currentClick(version, slot)) return;
      }
    }
    if (cell != null && cell.rules() != null) {
      if (fromPlayer) insert(event, address, cell.rules());
      else transfer(event, address, cell.rules());
    }
  }

  private boolean currentClick(long version, int slot) {
    return attached && active() && version == mapping && !frozen(slot);
  }

  private boolean approve(Address address, Menu.Rules rules, boolean placing, ItemStack stack) {
    Menu.Movement move = new Menu.Movement(player(), address, placing, stack.clone());
    long version = mapping;
    boolean permitted =
        placing ? rules.place() && rules.filter().test(stack.clone()) : rules.take();
    if (!permitted || !menu.before.test(move)) {
      menu.blocked.accept(move);
      return false;
    }
    return version == mapping && attached && active();
  }

  private void commit(Address address, ItemStack item, boolean placing, ItemStack moved) {
    if (empty(item)) contents.remove(address);
    else contents.put(address, item.clone());
    render(address, null);
    menu.after.accept(new Menu.Movement(player(), address, placing, moved.clone()));
  }

  private void quickPlace(InventoryClickEvent event) {
    ItemStack source = copy(event.getCurrentItem());
    if (source == null) return;
    for (int slot = 0; slot < inventory.getSize(); slot++) {
      Menu.Cell cell = cell(slot);
      Address address = address(slot);
      if (cell == null || cell.rules() == null || frozen(slot) || address == null) continue;
      Menu.Rules rules = cell.rules();
      ItemStack current = contents.get(address);
      if (current != null && !source.isSimilar(current)) continue;
      int count = current == null ? 0 : current.getAmount();
      int amount =
          Math.min(source.getAmount(), Math.min(source.getMaxStackSize(), rules.limit()) - count);
      if (amount <= 0) continue;
      if (!rules.place()) continue;
      long version = mapping;
      boolean matches = rules.filter().test(source.asQuantity(amount));
      if (!currentClick(version, slot) || !source.equals(event.getCurrentItem())) return;
      if (!matches) continue;
      handle(event, slot, true);
      return;
    }
  }

  private void insert(InventoryClickEvent event, Address address, Menu.Rules rules) {
    ItemStack source = copy(event.getCurrentItem());
    ItemStack current = contents.get(address);
    if (source == null || current != null && !source.isSimilar(current)) return;
    int count = current == null ? 0 : current.getAmount();
    int amount =
        Math.min(source.getAmount(), Math.min(source.getMaxStackSize(), rules.limit()) - count);
    if (amount <= 0) return;
    ItemStack moved = source.asQuantity(amount);
    if (!approve(address, rules, true, moved) || !source.equals(event.getCurrentItem())) return;
    event.setCurrentItem(
        amount == source.getAmount() ? null : source.asQuantity(source.getAmount() - amount));
    commit(address, source.asQuantity(count + amount), true, moved);
  }

  private void transfer(InventoryClickEvent event, Address address, Menu.Rules rules) {
    ItemStack stored = foreground(address);
    ClickType click = event.getClick();
    if (event.isShiftClick()) {
      if (stored != null && approve(address, rules, false, stored)) {
        ItemStack left = player().getInventory().addItem(stored.clone()).get(0);
        int amount = stored.getAmount() - (left == null ? 0 : left.getAmount());
        if (amount > 0) commit(address, left, false, stored.asQuantity(amount));
      }
      return;
    }
    if (click != ClickType.LEFT && click != ClickType.RIGHT) return;
    ItemStack cursor = copy(event.getCursor());
    boolean right = click == ClickType.RIGHT;
    if (cursor == null) {
      if (stored == null) return;
      int amount = right ? (stored.getAmount() + 1) / 2 : stored.getAmount();
      ItemStack moved = stored.asQuantity(amount);
      if (!approve(address, rules, false, moved) || !empty(event.getCursor())) return;
      event.getView().setCursor(moved);
      commit(
          address,
          amount == stored.getAmount() ? null : stored.asQuantity(stored.getAmount() - amount),
          false,
          moved);
    } else if (stored == null || cursor.isSimilar(stored)) {
      int count = stored == null ? 0 : stored.getAmount();
      int amount =
          Math.min(
              right ? 1 : cursor.getAmount(),
              Math.min(cursor.getMaxStackSize(), rules.limit()) - count);
      if (amount <= 0) return;
      ItemStack moved = cursor.asQuantity(amount);
      if (!approve(address, rules, true, moved) || !cursor.equals(event.getCursor())) return;
      event
          .getView()
          .setCursor(
              amount == cursor.getAmount() ? null : cursor.asQuantity(cursor.getAmount() - amount));
      commit(address, cursor.asQuantity(count + amount), true, moved);
    } else if (cursor.getAmount() <= Math.min(cursor.getMaxStackSize(), rules.limit())
        && approve(address, rules, false, stored)
        && cursor.equals(event.getCursor())
        && approve(address, rules, true, cursor)
        && cursor.equals(event.getCursor())) {
      event.getView().setCursor(stored);
      commit(address, cursor, true, cursor);
      menu.after.accept(new Menu.Movement(player(), address, false, stored));
    }
  }

  void removeMissing(String id, Set<Address> retained) {
    List<Address> missing =
        Stream.concat(contents.keySet().stream(), backgrounds.keySet().stream())
            .filter(address -> id.equals(address.region()) && !retained.contains(address))
            .distinct()
            .sorted()
            .toList();
    missing.forEach(this::remove);
  }

  void remove(Address address) {
    backgrounds.remove(address);
    ItemStack stack = contents.remove(address);
    if (stack != null && !accepted(menu.removal, address, stack)) returnToPlayer(address, stack);
  }

  private boolean accepted(Menu.Recovery handler, Address address, ItemStack stack) {
    try {
      return handler.accept(player(), address, stack.clone());
    } catch (RuntimeException failure) {
      plugin()
          .getLogger()
          .log(
              java.util.logging.Level.SEVERE,
              "Uncertain delivery for "
                  + player().getUniqueId()
                  + " at "
                  + address
                  + " of "
                  + stack
                  + ". Skipping automatic retry.",
              failure);
      return true;
    }
  }

  private void returnToPlayer(Address address, ItemStack stack) {
    for (ItemStack rest : player().getInventory().addItem(stack.clone()).values()) {
      if (!accepted(menu.overflow, address, rest)) {
        player().getWorld().dropItem(player().getLocation(), rest);
      }
    }
  }

  /** Transfer even hidden deposits to the death event before deferred cleanup. @since 0.1.0 */
  @ApiStatus.Internal
  public void dropDeposits(List<ItemStack> drops) {
    checkNotNull(drops, "drops");
    for (Address address : contents.keySet().stream().sorted().toList()) {
      drops.add(contents.get(address).clone());
      contents.remove(address);
    }
  }

  @ApiStatus.Internal
  public void closed(InventoryCloseEvent.Reason reason) {
    if (!attached) return;
    attached = false;
    if (reason == InventoryCloseEvent.Reason.PLAYER && active()) submit(Transition.cancel());
    else service().end(player());
  }

  @Override
  protected void suspend(boolean retain) {
    pages.values().forEach(Pages::stop);
    // The player queue keeps this view inert until the next menu replaces it or the flow exits.
    attached = false;
    if (!retain) {
      for (Address address : contents.keySet().stream().sorted().toList()) {
        ItemStack stack = contents.remove(address);
        if (stack == null) continue;
        try {
          returnToPlayer(address, stack);
        } catch (RuntimeException failure) {
          plugin()
              .getLogger()
              .log(
                  java.util.logging.Level.SEVERE,
                  "Failed to return item to player at slot " + address,
                  failure);
        }
      }
    }
  }

  @Override
  protected void close() {
    if (disposed) return;
    disposed = true;
    suspend(false);
  }
}

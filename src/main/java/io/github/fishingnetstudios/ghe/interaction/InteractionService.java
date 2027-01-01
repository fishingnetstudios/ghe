package io.github.fishingnetstudios.ghe.interaction;

import static com.google.common.base.Preconditions.*;

import io.github.fishingnetstudios.ghe.interaction.dialog.DialogSession;
import io.github.fishingnetstudios.ghe.interaction.dialog.Dialogs;
import io.github.fishingnetstudios.ghe.interaction.dialog.internal.DialogBackend;
import io.github.fishingnetstudios.ghe.interaction.dialog.internal.DialogLoader;
import io.github.fishingnetstudios.ghe.interaction.internal.SharedViewers;
import io.github.fishingnetstudios.ghe.interaction.menu.MenuSession;
import io.github.fishingnetstudios.ghe.interaction.text.BookPrompt;
import io.github.fishingnetstudios.ghe.interaction.text.ChatPrompt;
import io.github.fishingnetstudios.ghe.interaction.text.CommandPrompt;
import io.github.fishingnetstudios.ghe.interaction.text.DialogPrompt;
import io.github.fishingnetstudios.ghe.interaction.text.SignPrompt;
import io.github.fishingnetstudios.ghe.interaction.text.TextPrompt;
import io.github.fishingnetstudios.ghe.interaction.text.TextPromptSelector;
import io.papermc.paper.event.player.AsyncChatEvent;
import io.papermc.paper.event.player.PlayerOpenSignEvent;
import io.papermc.paper.math.Position;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.logging.Level;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerEditBookEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;

/**
 * One service per enabled host. Call on the Paper main thread. Invalidate after a successful
 * reload and close on disable. Closing ends all stacks without invoking stale continuations.
 * {@snippet :
 * InteractionService interactions = new InteractionService(plugin);
 * interactions.open(player, menu, player.getUniqueId(), result -> handle(result));
 * }
 * @since 0.1.0
 */
public final class InteractionService implements AutoCloseable, Listener {
  final Plugin plugin;
  final PromptSupport prompts;
  private final Dialogs dialogs;

  /** Host-owned dialog operations. @since 0.1.1 */
  public Dialogs dialogs() {
    return dialogs;
  }

  int nextPosition;
  private static final int OPERATIONS_PER_TICK = 32;
  private final Map<UUID, PlayerQueue> queues = new HashMap<>();
  private final Map<UUID, Integer> used = new HashMap<>();
  private int budgetTick;
  private final int maxStackSize;
  private final Map<Player, Consumer<String>> chat = new ConcurrentHashMap<>();
  private boolean closed;
  private boolean resetting;

  /** Allow up to 16 sessions per player, including the root. @since 0.1.0 */
  public InteractionService(Plugin plugin) {
    this(plugin, 16);
  }

  /**
   * Limit each player's stack to {@code maxStackSize} sessions, including suspended parents.
   * {@snippet :
   * InteractionService interactions = new InteractionService(plugin, 8);
   * }
   * @throws IllegalArgumentException if the limit is less than one
   * @since 0.1.0
   */
  public InteractionService(Plugin plugin, int maxStackSize) {
    this(plugin, maxStackSize, () -> DialogLoader.load(plugin.getServer().getMinecraftVersion()));
  }

  InteractionService(Plugin plugin, int maxStackSize, Supplier<DialogBackend> backend) {
    this.plugin = checkNotNull(plugin, "plugin");
    checkArgument(maxStackSize > 0, "Expected positive maxStackSize, got %s", maxStackSize);
    this.maxStackSize = maxStackSize;
    checkState(
        plugin.getServer().isPrimaryThread() && plugin.isEnabled(),
        "Start on the enabled host's main thread");
    try {
      prompts = new PromptSupport(this);
      dialogs =
          new Dialogs(
              this,
              plugin,
              () -> !closed && !resetting,
              player ->
                  queues.containsKey(player.getUniqueId())
                      || SharedViewers.occupied(player.getUniqueId()),
              backend);
      try {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
      } catch (RuntimeException | Error failure) {
        dialogs.unregister();
        throw failure;
      }
    } catch (RuntimeException | Error failure) {
      HandlerList.unregisterAll(this);
      throw failure;
    }
  }

  /**
   * Start a root for an online viewer on the main thread. Reentrant requests wait in FIFO order.
   * Admission failures, including an occupied stack, reach the completion handler as interruptions.
   * In standalone mode an occupied stack in another dependent host also returns STACK_OCCUPIED.
   * Forced termination discards outstanding requests and callbacks.
   * @since 0.1.0
   */
  public <I, O> void open(
      Player player, Flow<I, O> flow, I input, Consumer<InvocationResult<O>> completion) {
    checkNotNull(player, "player");
    checkNotNull(flow, "flow");
    checkNotNull(completion, "completion");
    checkState(plugin.getServer().isPrimaryThread(), "Open on main thread");
    PlayerQueue queue =
        queues.computeIfAbsent(player.getUniqueId(), id -> new PlayerQueue(this, player));
    Consumer<InvocationResult<O>> notifyRoot =
        result -> {
          try {
            completion.accept(result);
          } catch (RuntimeException failure) {
            // A rejected request's callback must not tear down the occupying stack.
            plugin.getLogger().log(Level.SEVERE, "Root completion failed for " + queue.id, failure);
          }
        };
    queue.enqueue(
        false,
        () -> {
          if (closed || resetting || !plugin.isEnabled()) {
            notifyRoot.accept(
                new InvocationResult.Interrupted<>(InterruptionReason.SERVICE_UNAVAILABLE));
          } else if (!player.isOnline() || player != queue.player) {
            notifyRoot.accept(
                new InvocationResult.Interrupted<>(InterruptionReason.VIEWER_OFFLINE));
          } else if (!queue.stack.isEmpty() || !SharedViewers.claim(queue.id, queue)) {
            notifyRoot.accept(
                new InvocationResult.Interrupted<>(InterruptionReason.STACK_OCCUPIED));
          } else {
            Session<O> session;
            try {
              session = checkNotNull(flow.start(player, input), "session");
              checkState(session.state == Session.State.NEW, "Expected a fresh root session");
            } catch (RuntimeException failure) {
              plugin.getLogger().log(Level.WARNING, "Root flow creation failed", failure);
              if (!queue.ending)
                notifyRoot.accept(
                    new InvocationResult.Interrupted<>(InterruptionReason.OPEN_FAILED));
              return;
            }
            if (queue.ending) return;
            if (!player.isOnline()) {
              notifyRoot.accept(
                  new InvocationResult.Interrupted<>(InterruptionReason.VIEWER_OFFLINE));
              return;
            }
            start(queue, session, notifyRoot);
          }
        });
  }

  // Keep the tick's budget even if an end request removes the entire queue.
  boolean reserve(UUID id, int tick) {
    if (tick != budgetTick) {
      used.clear();
      budgetTick = tick;
    }
    int count = used.getOrDefault(id, 0);
    if (count >= OPERATIONS_PER_TICK) return false;
    used.put(id, count + 1);
    return true;
  }

  void release(PlayerQueue queue) {
    queues.remove(queue.id, queue);
    SharedViewers.release(queue.id, queue);
  }

  Session<?> current(Player player) {
    PlayerQueue queue = queues.get(player.getUniqueId());
    return queue == null || queue.ending ? null : queue.stack.peek();
  }

  private <O> void start(
      PlayerQueue queue, Session<O> session, Consumer<InvocationResult<O>> completion) {
    session.attach(this, queue.player, completion);
    queue.stack.push(session);
    activate(queue, session);
  }

  private void activate(PlayerQueue queue, Session<?> session) {
    try {
      boolean dialog = session instanceof DialogSession<?>;
      if (session instanceof TextPromptSession || dialog) queue.views.close();
      if (queue.ending) return;
      session.activate();
      // A synchronous routing step can submit the next menu immediately. A waiting
      // non-menu session must never strand a suspended inventory on screen.
      if (!dialog
          && !(session instanceof MenuSession<?>)
          && session.state != Session.State.PENDING) {
        queue.views.close();
      }
    } catch (RuntimeException failure) {
      if (!queue.ending)
        plugin.getLogger().log(Level.WARNING, "Failed to open interaction", failure);
      if (session.active()) session.submit(Transition.interrupt(InterruptionReason.OPEN_FAILED));
      else if (!queue.ending) queue.end();
    }
  }

  /** Present the current menu on its owner. Called only by MenuSession.
   * @since 0.1.0
   */
  @org.jetbrains.annotations.ApiStatus.Internal
  public boolean showMenu(MenuSession<?> menu) {
    checkState(menu.service() == this && menu.active(), "Expected the active menu");
    return queues.get(menu.player().getUniqueId()).views.show(menu);
  }

  void failed(PlayerQueue queue, RuntimeException failure) {
    plugin.getLogger().log(Level.SEVERE, "Interaction failed for " + queue.id, failure);
    if (!queue.ending) queue.end();
  }

  @org.jetbrains.annotations.ApiStatus.Internal
  public void guard(Session<?> session, Runnable action) {
    guard(session, action, false);
  }

  private void guard(Session<?> session, Runnable action, boolean inventoryClick) {
    PlayerQueue queue = queues.get(session.player().getUniqueId());
    if (queue == null || !session.active()) return;
    queue.callback(
        inventoryClick,
        () -> {
          try {
            action.run();
          } catch (RuntimeException failure) {
            if (!queue.ending) failed(queue, failure);
          }
        });
  }

  <O> void submit(Session<O> session, long count, Transition<O> decision) {
    PlayerQueue queue = queues.get(session.player().getUniqueId());
    session.stopTasks();
    chat.remove(session.player());
    enqueue(queue, session, count, decision, true);
  }

  private <O> void enqueue(
      PlayerQueue queue, Session<O> session, long count, Transition<O> decision, boolean nextTick) {
    if (queue.ending) return;
    Session.State expected = session.state;
    queue.enqueue(
        nextTick,
        () -> {
          if (current(queue.player) != session
              || session.openCount() != count
              || session.state != expected) return;
          if (!queue.player.isOnline()) {
            queue.end();
            return;
          }
          switch (decision) {
            case Resume<O> ignored -> {
              if (expected != Session.State.SUSPENDED) session.suspend(true);
              if (!queue.ending) activate(queue, session);
            }
            case Replace<O>(Session<O> next) -> {
              checkState(next.state == Session.State.NEW, "Replacement session already used");
              pop(queue, session);
              if (!queue.ending) start(queue, next, session.completion);
            }
            case Finish<O>(InvocationResult<O> result) -> {
              pop(queue, session);
              if (queue.stack.isEmpty()) queue.views.close();
              if (!queue.ending) session.completion.accept(result);
            }
            case Push<?, ?, O> push -> push(queue, session, count, push);
          }
        });
  }

  private <I, T, O> void push(
      PlayerQueue queue, Session<O> parent, long count, Push<I, T, O> push) {
    Consumer<InvocationResult<T>> completion =
        result -> {
          if (queue.ending || current(queue.player) != parent || parent.openCount() != count)
            return;
          Transition<O> next = checkNotNull(push.continuation().apply(result), "parent decision");
          enqueue(queue, parent, count, next, false);
        };
    if (queue.stack.size() >= maxStackSize) {
      queue.enqueue(
          true,
          () ->
              completion.accept(
                  new InvocationResult.Interrupted<>(InterruptionReason.STACK_LIMIT_REACHED)));
      return;
    }
    Session<T> child;
    try {
      child = checkNotNull(push.flow().start(queue.player, push.input()), "child session");
      checkState(child.state == Session.State.NEW, "Child session already used");
    } catch (RuntimeException failure) {
      plugin.getLogger().log(Level.WARNING, "Child flow creation failed", failure);
      completion.accept(
          new InvocationResult.Interrupted<>(InterruptionReason.CHILD_CREATION_FAILED));
      return;
    }
    if (queue.ending) return;
    if (parent.state != Session.State.SUSPENDED) {
      parent.state = Session.State.SUSPENDED;
      parent.suspend(push.retain());
    }
    if (!queue.ending) start(queue, child, completion);
  }

  private void pop(PlayerQueue queue, Session<?> session) {
    checkState(queue.stack.peek() == session, "Stale session");
    queue.stack.pop();
    session.state = Session.State.CLOSED;
    chat.remove(queue.player);
    session.stopTasks();
    session.close();
  }

  /** Discard pending work immediately. Cleanup waits for the active callback to return. @since 0.1.0 */
  public void end(Player player) {
    checkState(plugin.getServer().isPrimaryThread(), "End on main thread");
    PlayerQueue queue = queues.get(checkNotNull(player, "player").getUniqueId());
    if (queue != null) queue.end();
  }

  void clear(PlayerQueue queue) {
    while (!queue.stack.isEmpty()) {
      try {
        pop(queue, queue.stack.peek());
      } catch (RuntimeException failure) {
        plugin.getLogger().log(Level.SEVERE, "Interaction cleanup failed for " + queue.id, failure);
      }
    }
    queue.views.close();
  }

  public void invalidate() {
    checkState(plugin.getServer().isPrimaryThread(), "Invalidate on main thread");
    if (resetting) return;
    resetting = true;
    try {
      List.copyOf(queues.values()).forEach(PlayerQueue::end);
    } finally {
      resetting = false;
    }
  }

  /** End stacks depending on a failed Dialog implementation. @since 0.1.1 */
  @org.jetbrains.annotations.ApiStatus.Internal
  public void endDialogStacks() {
    for (PlayerQueue queue : List.copyOf(queues.values())) {
      if (!queue.ending && queue.stack.stream().anyMatch(DialogSession.class::isInstance))
        queue.end();
    }
  }

  @Override
  public void close() {
    checkState(plugin.getServer().isPrimaryThread(), "Close on main thread");
    if (closed) return;
    closed = true;
    try {
      invalidate();
    } finally {
      dialogs.unregister();
      HandlerList.unregisterAll(this);
    }
  }

  @EventHandler
  public void quit(PlayerQuitEvent event) {
    end(event.getPlayer());
  }

  /**
   * Binds the first supported text definition to a reusable flow on the host owner.
   * A null route disables commands. Skip a command if its maximum reply cannot fit
   * in the client's 256 UTF-16 units. A placed sign is needed only without virtual signs.
   * @param selector ordered choices
   * @param route host reply command, including the leading slash, or null
   * @param placedSign optional provider run when the viewer opens a baseline sign
   * @return a reusable factory that creates a fresh session per invocation
   * @throws IllegalArgumentException for an invalid route or no usable definition
   * @since 0.1.0
   */
  public Flow<String, String> bind(
      TextPromptSelector selector,
      @Nullable String route,
      @Nullable Function<Player, Sign> placedSign) {
    checkNotNull(selector, "selector");
    checkState(!closed, "Interaction service is closed");
    if (route != null)
      checkArgument(
          route.startsWith("/") && !route.substring(1).isBlank(), "Missing reply command");
    int capacity = route == null ? 0 : CommandPromptSession.capacity(route);
    for (TextPrompt prompt : selector.prompts()) {
      switch (prompt) {
        case DialogPrompt dialog -> {
          if (dialogs.supported()) return dialog.bind(dialogs);
        }
        case SignPrompt sign -> {
          if (prompts.signs != null || placedSign != null) {
            return (player, input) -> new SignPromptSession(sign, input, placedSign);
          }
        }
        case CommandPrompt command -> {
          if (route != null && command.maxLength() <= capacity) {
            return (player, input) -> new CommandPromptSession(command, input, route);
          }
        }
        case ChatPrompt chat -> {
          return (player, input) -> new ChatPromptSession(chat, input);
        }
        case BookPrompt book -> {
          return (player, input) -> new BookPromptSession(book, input);
        }
      }
    }
    String reason =
        route != null && selector.mediums().contains(Medium.COMMAND)
            ? ". Command route "
                + route
                + " allows at most "
                + capacity
                + " UTF-16 units for the reply"
            : "";
    throw new IllegalArgumentException(
        "No supported input medium in " + selector.mediums() + reason);
  }

  @EventHandler
  public void changedWorld(PlayerChangedWorldEvent event) {
    // On a dimension change, vanilla 1.21.4 and 26.3 replace BookEditScreen with a loading
    // screen. Screen.removed() does not call saveChanges(), so the client discards unsaved
    // edits without sending a book edit packet. No PlayerEditBookEvent signals that closure.
    // End the stack so BookPromptSession.close() removes the temporary book without waiting
    // for a timeout, and any suspended parent menu cannot resume in the new world.
    end(event.getPlayer());
  }

  @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
  public void drop(PlayerDropItemEvent event) {
    BookPromptSession active = bookOwner(event.getPlayer());
    if (active != null && active.issued(event.getItemDrop().getItemStack()))
      event.setCancelled(true);
  }

  private BookPromptSession bookOwner(Player player) {
    Session<?> current = current(player);
    return current instanceof BookPromptSession active ? active : null;
  }

  @EventHandler(priority = EventPriority.HIGHEST)
  public void death(PlayerDeathEvent event) {
    if (event.isCancelled()) return;
    BookPromptSession active = bookOwner(event.getPlayer());
    if (active != null) event.getDrops().removeIf(active::issued);
    // Paper clears the live inventory after this event. Transfer ownership before
    // ending the queue, since cleanup can be deferred by a running callback.
    PlayerQueue queue = queues.get(event.getPlayer().getUniqueId());
    if (queue != null && !event.getKeepInventory()) {
      for (Session<?> session : queue.stack) {
        if (session instanceof MenuSession<?> menu) menu.dropDeposits(event.getDrops());
      }
    }
    end(event.getPlayer());
  }

  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  public void signOpened(PlayerOpenSignEvent event) {
    TextPromptSession active = TextPromptSession.activeFor(this, event.getPlayer());
    if (active != null
        && (event.getSide() != Side.FRONT
            || !(active instanceof SignPromptSession sign)
            || !sign.matches(Position.block(event.getSign().getLocation())))) {
      end(event.getPlayer());
    }
  }

  @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
  public void signChanged(SignChangeEvent event) {
    if (prompts.signs != null || event.getSide() != Side.FRONT) return;
    TextPromptSession active = TextPromptSession.activeFor(this, event.getPlayer());
    if (!(active instanceof SignPromptSession sign)
        || !sign.matches(Position.block(event.getBlock().getLocation()))) return;
    event.setCancelled(true);
    sign.sign(event.lines());
  }

  @EventHandler(priority = EventPriority.HIGH)
  public void click(InventoryClickEvent event) {
    if (event.getWhoClicked() instanceof Player player) {
      BookPromptSession active = bookOwner(player);
      if (active != null
          && (active.issued(event.getCurrentItem()) || active.issued(event.getCursor()))) {
        event.setCancelled(true);
      }
    }
    PlayerQueue queue = queues.get(event.getWhoClicked().getUniqueId());
    if (queue != null && queue.views.owns(event.getView())) {
      boolean blocked = event.isCancelled();
      event.setCancelled(true);
      Session<?> session = current((Player) event.getWhoClicked());
      if (!blocked
          && session instanceof MenuSession<?> menu
          && menu.active()
          && menu.owns(this, event.getView())) {
        guard(session, () -> menu.click(event), true);
      }
    }
  }

  @EventHandler(priority = EventPriority.HIGH)
  public void drag(InventoryDragEvent event) {
    PlayerQueue queue = queues.get(event.getWhoClicked().getUniqueId());
    if (queue != null
        && queue.views.owns(event.getView())
        && event.getRawSlots().stream()
            .anyMatch(slot -> slot < event.getView().getTopInventory().getSize())) {
      event.setCancelled(true);
    }
  }

  @EventHandler
  public void onClose(InventoryCloseEvent event) {
    PlayerQueue queue = queues.get(event.getPlayer().getUniqueId());
    if (queue != null) queue.views.closed(event);
  }

  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  public void onOpen(InventoryOpenEvent event) {
    if (event.getPlayer() instanceof Player player) {
      Session<?> current = current(player);
      if (current == null) return;
      PlayerQueue queue = queues.get(player.getUniqueId());
      if (queue.player != player || queue.views.expects(event.getView())) return;
      if (current instanceof TextPromptSession
          || current instanceof DialogSession<?>
          || current instanceof MenuSession<?>
          || queue.views.hasView()) {
        end(player);
      }
    }
  }

  void registerChatReply(Player player, Consumer<String> reply) {
    chat.put(checkNotNull(player, "player"), checkNotNull(reply, "reply"));
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onChat(AsyncChatEvent event) {
    if (!event.isAsynchronous()) return;
    Consumer<String> reply = chat.remove(event.getPlayer());
    if (reply == null) return;
    event.setCancelled(true);
    String message = event.signedMessage().message();
    reply.accept(message);
  }

  /** Routes a host command's token and greedy text argument. @since 0.1.0 */
  public boolean reply(Player player, String token, String text) {
    checkState(plugin.getServer().isPrimaryThread(), "Reply on main thread");
    TextPromptSession prompt = TextPromptSession.activeFor(this, checkNotNull(player, "player"));
    return prompt instanceof CommandPromptSession command
        && command.reply(checkNotNull(token, "token"), checkNotNull(text, "text"));
  }

  @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
  public void book(PlayerEditBookEvent event) {
    TextPromptSession active = TextPromptSession.activeFor(this, event.getPlayer());
    if (active instanceof BookPromptSession book) book.book(event);
  }
}

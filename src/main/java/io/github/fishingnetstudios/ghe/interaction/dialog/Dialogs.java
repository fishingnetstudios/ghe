package io.github.fishingnetstudios.ghe.interaction.dialog;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import io.github.fishingnetstudios.ghe.interaction.InteractionService;
import io.github.fishingnetstudios.ghe.interaction.Session;
import io.github.fishingnetstudios.ghe.interaction.Transition;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Action;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Button;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Cancel;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Type;
import io.github.fishingnetstudios.ghe.interaction.dialog.internal.DialogBackend;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.logging.Level;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * Host-scoped dialog binding and explicit display. Use on the enabled host's main thread.
 * {@snippet :
 * DialogForm<DialogResponse> form = interactions.dialogs().bind(screen);
 * interactions.open(player, (viewer, input) -> form.session(), "start", this::finished);
 * }
 * @since 0.1.1
 */
public final class Dialogs {
  private final Plugin plugin;
  private final InteractionService service;
  private final BooleanSupplier enabled;
  private final Predicate<Player> occupied;
  private @Nullable DialogBackend api;
  private final Listener dialogListener = new Listener() {};
  private boolean registered;
  private final Map<Key, Route> routes = new HashMap<>();
  private final Map<DialogSession<?>, List<Key>> keys = new IdentityHashMap<>();

  private record Route(DialogSession<?> session, long count, Action action) {}

  @ApiStatus.Internal
  public Dialogs(
      InteractionService service,
      Plugin plugin,
      BooleanSupplier enabled,
      Predicate<Player> occupied,
      Supplier<DialogBackend> backend) {
    this.service = service;
    this.plugin = plugin;
    this.enabled = enabled;
    this.occupied = occupied;
    try {
      api = backend.get();
      if (api != null) {
        Class<? extends Event> type = api.event();
        if (type != null) {
          registered = true;
          plugin
              .getServer()
              .getPluginManager()
              .registerEvent(
                  type,
                  dialogListener,
                  EventPriority.NORMAL,
                  (listener, event) -> {
                    try {
                      receive(event);
                    } catch (IllegalStateException failure) {
                      if (api != null) throw failure;
                    }
                  },
                  plugin);
        }
      }
    } catch (RuntimeException | LinkageError failure) {
      disable("initialize", failure);
    }
  }

  @ApiStatus.Internal
  public void unregister() {
    if (registered) {
      registered = false;
      HandlerList.unregisterAll(dialogListener);
    }
  }

  private void disable(String operation, Throwable failure) {
    api = null;
    unregister();
    plugin
        .getLogger()
        .log(
            Level.WARNING,
            "Cannot "
                + operation
                + " "
                + DialogBackend.class.getPackageName()
                + ".PaperDialogs for "
                + plugin.getName()
                + " on Minecraft "
                + plugin.getServer().getMinecraftVersion()
                + ". Dialog disabled.",
            failure);
  }

  private <T> T invoke(String operation, Function<DialogBackend, T> action) {
    DialogBackend active = api;
    checkState(active != null, "Paper dialogs unavailable");
    try {
      return action.apply(active);
    } catch (LinkageError failure) {
      disable(operation, failure);
      service.endDialogStacks();
      throw new IllegalStateException("Dialog disabled", failure);
    }
  }

  private void validate(DialogDefinition screen) {
    invoke(
        "validate",
        backend -> {
          backend.validate(screen);
          return null;
        });
  }

  void checkOwner() {
    checkState(plugin.getServer().isPrimaryThread(), "Use dialogs on the host owner");
  }

  private void ready() {
    checkOwner();
    checkState(enabled.getAsBoolean() && plugin.isEnabled(), "Interaction service unavailable");
  }

  public boolean supported() {
    return api != null && invoke("check capabilities", DialogBackend::managed);
  }

  public boolean canShow() {
    return api != null;
  }

  /**
   * Binds a managed form on the host owner before publication. Requires dialog support and
   * a managed button or timeout. Use {@link #show(Player, DialogDefinition)} for display only.
   *
   * @since 0.1.1
   */
  public DialogForm<DialogResponse> bind(DialogDefinition screen) {
    ready();
    checkNotNull(screen, "screen");
    checkArgument(supported(), "Paper dialog forms are unavailable");
    checkArgument(
        screen.hasManagedAction() || screen.timeoutTicks() > 0,
        "A managed dialog needs a submit or cancel button or a timeout. Use show for display"
            + " only.");
    validate(screen);
    return new DialogForm<>(
        this, screen, (response, decision) -> decision.submit(Transition.complete(response)));
  }

  /** Yes and No are answers. Escape uses the separate cancel exit. @since 0.1.1 */
  public DialogForm<Boolean> confirmation(
      Component title, Component yes, Component no, Component cancel) {
    return bind(DialogDefinition.builder(Type.MULTI_ACTION, title)
            .button(Button.submit(yes, "yes"))
            .button(Button.submit(no, "no"))
            .exit(Button.cancel(cancel))
            .build())
        .map(reply -> reply.actionId().equals("yes"));
  }

  /** Display an existing Paper dialog outside a stack, without waiting for a response. @since 0.1.1 */
  public void show(Player player, Object dialog) {
    ready();
    checkNotNull(player, "player");
    checkState(!occupied.test(player), "Player already has an interaction");
    send(player, dialog);
  }

  /** Display a definition with native actions only. @since 0.1.1 */
  public void show(Player player, DialogDefinition screen) {
    ready();
    checkNotNull(player, "player");
    checkState(
        !occupied.test(player) && player.isOnline(),
        "Expected online player without an interaction");
    checkArgument(api != null, "Paper dialogs unavailable");
    checkArgument(
        !checkNotNull(screen, "screen").hasManagedAction(), "Managed buttons require a session");
    validate(screen);
    show(
        player,
        this.<Object>invoke(
            "render",
            backend ->
                backend.render(
                    screen,
                    Map.of(),
                    null,
                    a -> {
                      throw new IllegalArgumentException("Managed buttons require a session");
                    })));
  }

  void send(Player player, Object dialog) {
    ready();
    checkState(player.isOnline(), "Player is offline");
    checkArgument(api != null, "Paper dialogs unavailable");
    invoke(
        "show",
        backend -> {
          backend.show(player, checkNotNull(dialog, "dialog"));
          return null;
        });
  }

  /** Best-effort clear of the current client dialog, even if another host opened it.
   * Returns false if unsupported or offline. Does not terminate the session. @since 0.1.1 */
  public boolean dismiss(Player player) {
    ready();
    return checkNotNull(player, "player").isOnline()
        && api != null
        && invoke("dismiss", backend -> backend.dismiss(player));
  }

  /** Opening-specific host callback. Pass the actual responding player. @since 0.1.1 */
  public interface Reply<O> {
    void complete(Player responder, O result);

    void cancel(Player responder);

    void onClose(Runnable cleanup);
  }

  /** Supply a Paper dialog on each opening. The host must route the response to that opening.
   * {@snippet :
   * Session<String> step = interactions.dialogs().hosted(reply -> buildDialog(reply));
   * }
   * @since 0.1.1 */
  public <O> Session<O> hosted(Function<Reply<O>, ?> factory) {
    return hosted(factory, 0);
  }

  /** Zero disables timeouts. Positive durations are ticks per opening. @since 0.1.1 */
  public <O> Session<O> hosted(Function<Reply<O>, ?> factory, long timeoutTicks) {
    ready();
    checkArgument(canShow(), "Paper dialogs unavailable");
    checkArgument(timeoutTicks >= 0, "Expected nonnegative ticks");
    return new DialogSession<>(this, checkNotNull(factory, "factory"), timeoutTicks);
  }

  void present(
      DialogSession<?> session,
      DialogDefinition screen,
      Map<String, Object> draft,
      @Nullable Component feedback) {
    ready();
    Object dialog =
        invoke(
            "render",
            backend ->
                backend.render(
                    screen,
                    draft,
                    feedback,
                    action -> {
                      Key key = Key.key("ghe", "dialog/" + UUID.randomUUID());
                      keys.computeIfAbsent(session, ignored -> new ArrayList<>()).add(key);
                      routes.put(key, new Route(session, session.openCount(), action));
                      return key;
                    }));
    if (session.active()) send(session.player(), dialog);
  }

  void remove(DialogSession<?> session) {
    List<Key> registered = keys.remove(session);
    if (registered != null) registered.forEach(routes::remove);
  }

  private void receive(Event event) {
    if (api == null
        || !invoke("check event", backend -> backend.event().isInstance(event))
        || event.isAsynchronous()
        || !enabled.getAsBoolean()) return;
    Route route = routes.get(invoke("read key", backend -> backend.key(event)));
    if (route == null) return;
    DialogSession<?> session = route.session();
    if (!session.active(route.count())
        || invoke("read player", backend -> backend.player(event)) != session.player()
        || !session.player().isOnline()) return;
    service.guard(
        session,
        () ->
            session.receive(
                route.action(),
                route.action() instanceof Cancel
                    ? null
                    : invoke("read response", backend -> backend.view(event))));
  }

  Map<String, Object> values(@Nullable Object view, List<DialogInput> inputs) {
    return invoke("decode", backend -> backend.values(view, inputs));
  }

  void rejected(DialogSession<?> session, long count, @Nullable Throwable failure) {
    try {
      plugin
          .getServer()
          .getGlobalRegionScheduler()
          .execute(
              plugin,
              () -> {
                if (session.active(count)) {
                  plugin
                      .getLogger()
                      .log(Level.WARNING, "Dialog validation dispatch rejected", failure);
                  service.end(session.player());
                }
              });
    } catch (RuntimeException rejected) {
      plugin.getLogger().log(Level.WARNING, "Dialog cleanup dispatch rejected", rejected);
    }
  }
}

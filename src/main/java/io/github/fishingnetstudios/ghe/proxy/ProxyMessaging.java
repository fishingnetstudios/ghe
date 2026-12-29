package io.github.fishingnetstudios.ghe.proxy;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;
import static io.github.fishingnetstudios.ghe.proxy.internal.ProxyProtocol.label;
import static io.github.fishingnetstudios.ghe.proxy.internal.ProxyProtocol.message;
import static io.github.fishingnetstudios.ghe.proxy.internal.ProxyProtocol.name;

import io.github.fishingnetstudios.ghe.proxy.internal.ProxyProtocol;
import io.github.fishingnetstudios.ghe.proxy.internal.ProxyProtocol.Reply;
import io.github.fishingnetstudios.ghe.proxy.internal.ProxyProtocol.ReplyKey;
import io.papermc.paper.threadedregions.scheduler.AsyncScheduler;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.io.DataInputStream;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.messaging.Messenger;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.jetbrains.annotations.Nullable;

/**
 * Host-owned access to the built-in BungeeCord protocol on Paper.
 *
 * <p>Open one service during enable, keep it across configuration reloads, and close it during
 * disable. Velocity requires its BungeeCord channel to be enabled. Configure the proxy to prevent
 * client-originated messages on the built-in channel from reaching the backend.
 *
 * <p>Asynchronous sends complete after local dispatch, without a delivery acknowledgement.
 * Queries complete on a matching reply. The deadline includes carrier selection and the reply,
 * and expiry completes the future exceptionally with {@link TimeoutException}. An explicit
 * player binds a request to that local session. Other requests may wait for a local carrier.
 * Canceling before dispatch suppresses the send. Once committed, a send may still take effect.
 * Future continuations have no guaranteed Paper thread. Standalone hosts share reply
 * reservations. A competing host gets an exceptional future (IllegalStateException)
 * when no distinct carrier is available. Embedded copies cannot coordinate replies.
 * A sent query that expires retains its reply reservation until a matching late reply
 * arrives or the carrier disconnects. Later queries can wait or use another carrier.
 *
 * {@snippet :
 * // In onEnable, keep the service in a field and close it in onDisable.
 * proxy = ProxyMessaging.open(this, Duration.ofSeconds(5));
 * proxy.onForward("SyncData", this::handleSyncData);
 * Instant deadline = Instant.now().plusSeconds(3);
 * proxy.playerCountAsync("lobby", deadline).thenAccept(count -> getLogger().info("Lobby: " + count));
 * proxy.forwardAsync("survival", "SyncData", payload, deadline);
 * }
 *
 * @since 0.1.0
 */
public final class ProxyMessaging implements AutoCloseable {
  private static final String CHANNEL = "BungeeCord";
  private static final Set<Plugin> OPEN_HOSTS = Collections.newSetFromMap(new IdentityHashMap<>());

  private final Plugin host;
  private final Server server;
  private final Messenger messenger;
  private final AsyncScheduler timer;
  private final Duration timeout;
  private final PluginMessageListener receiver = this::receive;
  private final SessionListener sessions = new SessionListener();
  private static volatile @Nullable Replies shared;
  private final Replies lock;
  private final boolean standalone;
  private final Set<Request<?>> requests = new LinkedHashSet<>();
  // Player identity distinguishes reconnects with the same UUID.
  private final Map<Player, Map<ReplyKey, Slot>> replies;
  private final Map<String, List<ForwardSubscription>> subscriptions = new HashMap<>();

  private boolean closed;
  private boolean outgoingOwned;
  private boolean incomingRegistered;
  private @Nullable ScheduledTask carrierTask;

  private ProxyMessaging(Plugin host, Duration timeout) {
    this.host = host;
    this.server = host.getServer();
    this.messenger = server.getMessenger();
    this.timer = server.getAsyncScheduler();
    this.timeout = timeout;
    Replies provider = shared;
    standalone = provider != null;
    lock = standalone ? provider : new Replies();
    replies = lock.replies;
  }

  /**
   * Registers the built-in channel and opens the service on the host's lifecycle thread.
   *
   * @param host enabled plugin that owns the service and scheduler tasks
   * @param timeout positive default timeout for asynchronous calls
   * @return the service to close during disable
   * @throws IllegalStateException if the host is disabled or already has a service opening, open, or closing
   * @since 0.1.0
   */
  public static ProxyMessaging open(Plugin host, Duration timeout) {
    checkNotNull(host, "host");
    checkArgument(
        checkNotNull(timeout, "timeout").isPositive(), "Proxy message timeout must be positive");
    checkArgument(
        timeout.compareTo(Duration.ofNanos(Long.MAX_VALUE)) <= 0,
        "Proxy message timeout is too large");
    checkState(host.isEnabled(), "Enable the host before opening proxy messaging");
    ProxyMessaging service = new ProxyMessaging(host, timeout);
    synchronized (OPEN_HOSTS) {
      checkState(
          OPEN_HOSTS.add(host),
          "Proxy messaging is already open or changing state for this plugin");
    }
    try {
      if (!service.messenger.isOutgoingChannelRegistered(host, CHANNEL)) {
        service.messenger.registerOutgoingPluginChannel(host, CHANNEL);
        service.outgoingOwned = true;
      }
      service.messenger.registerIncomingPluginChannel(host, CHANNEL, service.receiver);
      service.incomingRegistered = true;
      service.server.getPluginManager().registerEvents(service.sessions, host);
      service.carrierTask =
          service
              .server
              .getGlobalRegionScheduler()
              .runAtFixedRate(host, task -> service.dispatchWaiting(), 1, 1);
      return service;
    } catch (RuntimeException | Error exception) {
      try {
        service.close();
      } catch (RuntimeException | Error cleanup) {
        if (cleanup != exception) {
          exception.addSuppressed(cleanup);
        }
      }
      throw exception;
    }
  }

  /**
   * Sends a server transfer through the specified local player's connection.
   * Call on the player's owning thread. Returns after the local send.
   *
   * @since 0.1.0
   */
  public void connect(Player player, String server) {
    checkNotNull(player, "player");
    byte[] payload = message("Connect", name(server, "server"));
    checkState(
        this.server.isOwnedByCurrentRegion(player),
        "Connect must run on the player's owning thread");
    checkState(isCurrent(player), "Proxy messaging player session has ended");
    synchronized (lock) {
      checkState(!closed, "Proxy messaging is closed");
    }
    player.sendPluginMessage(host, CHANNEL, payload);
  }

  /**
   * Requests a transfer for a player by proxy name.
   *
   * @since 0.1.0
   */
  public CompletableFuture<Void> connectOtherAsync(String playerName, String server) {
    return connectOtherAsync(playerName, server, defaultDeadline());
  }

  /**
   * Requests a transfer for a player by proxy name.
   *
   * @param deadline latest time for the operation to complete
   * @since 0.1.0
   */
  public CompletableFuture<Void> connectOtherAsync(
      String playerName, String server, Instant deadline) {
    return send(
        message("ConnectOther", name(playerName, "playerName"), name(server, "server")),
        playerName,
        deadline);
  }

  /**
   * Queries the proxy name for this backend.
   *
   * @since 0.1.0
   */
  public CompletableFuture<String> serverNameAsync() {
    return serverNameAsync(defaultDeadline());
  }

  /**
   * Queries the proxy name for this backend.
   *
   * @param deadline latest time for the operation to complete
   * @since 0.1.0
   */
  public CompletableFuture<String> serverNameAsync(Instant deadline) {
    return query(ProxyProtocol.GET_SERVER, null, null, null, deadline);
  }

  /**
   * Queries the proxy’s registered backend names.
   *
   * @since 0.1.0
   */
  public CompletableFuture<List<String>> serversAsync() {
    return serversAsync(defaultDeadline());
  }

  /**
   * Queries the proxy’s registered backend names.
   *
   * @param deadline latest time for the operation to complete
   * @since 0.1.0
   */
  public CompletableFuture<List<String>> serversAsync(Instant deadline) {
    return query(ProxyProtocol.GET_SERVERS, null, null, null, deadline);
  }

  /**
   * Queries the backend of a named proxy player. A proxy may return an empty name or omit the reply.
   *
   * @since 0.1.0
   */
  public CompletableFuture<String> playerServerAsync(String playerName) {
    return playerServerAsync(playerName, defaultDeadline());
  }

  /**
   * Queries the backend of a named proxy player. A proxy may return an empty name or omit the reply.
   *
   * @param deadline latest time for the operation to complete
   * @since 0.1.0
   */
  public CompletableFuture<String> playerServerAsync(String playerName, Instant deadline) {
    return query(
        ProxyProtocol.GET_PLAYER_SERVER,
        null,
        name(playerName, "playerName"),
        playerName,
        deadline);
  }

  /**
   * Queries the address of a registered backend.
   *
   * @since 0.1.0
   */
  public CompletableFuture<HostAndPort> serverAddressAsync(String server) {
    return serverAddressAsync(server, defaultDeadline());
  }

  /**
   * Queries the address of a registered backend.
   *
   * @param deadline latest time for the operation to complete
   * @since 0.1.0
   */
  public CompletableFuture<HostAndPort> serverAddressAsync(String server, Instant deadline) {
    return query(ProxyProtocol.SERVER_IP, null, name(server, "server"), null, deadline);
  }

  /**
   * Queries the player count for a backend or the entire proxy with {@code ALL}.
   *
   * @since 0.1.0
   */
  public CompletableFuture<Integer> playerCountAsync(String server) {
    return playerCountAsync(server, defaultDeadline());
  }

  /**
   * Queries the player count for a backend or the entire proxy with {@code ALL}.
   *
   * @param deadline latest time for the operation to complete
   * @since 0.1.0
   */
  public CompletableFuture<Integer> playerCountAsync(String server, Instant deadline) {
    return query(ProxyProtocol.PLAYER_COUNT, null, name(server, "server"), null, deadline);
  }

  /**
   * Queries the player names for a backend or the entire proxy with {@code ALL}.
   *
   * @since 0.1.0
   */
  public CompletableFuture<List<String>> playersAsync(String server) {
    return playersAsync(server, defaultDeadline());
  }

  /**
   * Queries the player names for a backend or the entire proxy with {@code ALL}.
   *
   * @param deadline latest time for the operation to complete
   * @since 0.1.0
   */
  public CompletableFuture<List<String>> playersAsync(String server, Instant deadline) {
    return query(ProxyProtocol.PLAYER_LIST, null, name(server, "server"), null, deadline);
  }

  /**
   * Queries the proxy UUID through the specified local player session.
   *
   * @since 0.1.0
   */
  public CompletableFuture<UUID> playerIdAsync(Player player) {
    return playerIdAsync(player, defaultDeadline());
  }

  /**
   * Queries the proxy UUID through the specified local player session.
   *
   * @param deadline latest time for the operation to complete
   * @since 0.1.0
   */
  public CompletableFuture<UUID> playerIdAsync(Player player, Instant deadline) {
    return query(ProxyProtocol.UUID_SELF, checkNotNull(player, "player"), null, null, deadline);
  }

  /**
   * Queries the UUID of a named proxy player.
   *
   * @since 0.1.0
   */
  public CompletableFuture<UUID> playerIdAsync(String playerName) {
    return playerIdAsync(playerName, defaultDeadline());
  }

  /**
   * Queries the UUID of a named proxy player.
   *
   * @param deadline latest time for the operation to complete
   * @since 0.1.0
   */
  public CompletableFuture<UUID> playerIdAsync(String playerName, Instant deadline) {
    return query(
        ProxyProtocol.UUID_OTHER, null, name(playerName, "playerName"), playerName, deadline);
  }

  /**
   * Queries the client address through the specified local player session.
   *
   * @since 0.1.0
   */
  public CompletableFuture<HostAndPort> playerAddressAsync(Player player) {
    return playerAddressAsync(player, defaultDeadline());
  }

  /**
   * Queries the client address through the specified local player session.
   *
   * @param deadline latest time for the operation to complete
   * @since 0.1.0
   */
  public CompletableFuture<HostAndPort> playerAddressAsync(Player player, Instant deadline) {
    return query(ProxyProtocol.IP, checkNotNull(player, "player"), null, null, deadline);
  }

  /**
   * Queries the client address of a named proxy player.
   *
   * @since 0.1.0
   */
  public CompletableFuture<HostAndPort> playerAddressAsync(String playerName) {
    return playerAddressAsync(playerName, defaultDeadline());
  }

  /**
   * Queries the client address of a named proxy player.
   *
   * @param deadline latest time for the operation to complete
   * @since 0.1.0
   */
  public CompletableFuture<HostAndPort> playerAddressAsync(String playerName, Instant deadline) {
    return query(
        ProxyProtocol.IP_OTHER, null, name(playerName, "playerName"), playerName, deadline);
  }

  /**
   * Sends legacy text to a player or to all players with {@code ALL}.
   *
   * @since 0.1.0
   */
  public CompletableFuture<Void> messageAsync(String playerName, String message) {
    return messageAsync(playerName, message, defaultDeadline());
  }

  /**
   * Sends legacy text to a player or to all players with {@code ALL}.
   *
   * @param deadline latest time for the operation to complete
   * @since 0.1.0
   */
  public CompletableFuture<Void> messageAsync(String playerName, String message, Instant deadline) {
    return send(message("Message", name(playerName, "playerName"), message), playerName, deadline);
  }

  /**
   * Sends an Adventure component to a player or to all players with {@code ALL}.
   *
   * @since 0.1.0
   */
  public CompletableFuture<Void> messageAsync(String playerName, Component message) {
    return messageAsync(playerName, message, defaultDeadline());
  }

  /**
   * Sends an Adventure component to a player or to all players with {@code ALL}.
   *
   * @param deadline latest time for the operation to complete
   * @since 0.1.0
   */
  public CompletableFuture<Void> messageAsync(
      String playerName, Component message, Instant deadline) {
    return send(
        message("MessageRaw", name(playerName, "playerName"), serialize(message)),
        playerName,
        deadline);
  }

  /**
   * Requests a kick with a legacy text reason.
   *
   * @since 0.1.0
   */
  public CompletableFuture<Void> kickAsync(String playerName, String reason) {
    return kickAsync(playerName, reason, defaultDeadline());
  }

  /**
   * Requests a kick with a legacy text reason.
   *
   * @param deadline latest time for the operation to complete
   * @since 0.1.0
   */
  public CompletableFuture<Void> kickAsync(String playerName, String reason, Instant deadline) {
    return send(
        message("KickPlayer", name(playerName, "playerName"), reason), playerName, deadline);
  }

  /**
   * Requests a kick with an Adventure component reason.
   *
   * @since 0.1.0
   */
  public CompletableFuture<Void> kickAsync(String playerName, Component reason) {
    return kickAsync(playerName, reason, defaultDeadline());
  }

  /**
   * Requests a kick with an Adventure component reason.
   *
   * @param deadline latest time for the operation to complete
   * @since 0.1.0
   */
  public CompletableFuture<Void> kickAsync(String playerName, Component reason, Instant deadline) {
    return send(
        message("KickPlayerRaw", name(playerName, "playerName"), serialize(reason)),
        playerName,
        deadline);
  }

  /**
   * Forwards bytes to a backend or uses the proxy’s {@code ALL} or {@code ONLINE} selector.
   *
   * @since 0.1.0
   */
  public CompletableFuture<Void> forwardAsync(String server, String subchannel, byte[] payload) {
    return forwardAsync(server, subchannel, payload, defaultDeadline());
  }

  /**
   * Forwards bytes to a backend or uses the proxy’s {@code ALL} or {@code ONLINE} selector.
   *
   * @param deadline latest time for the operation to complete
   * @since 0.1.0
   */
  public CompletableFuture<Void> forwardAsync(
      String server, String subchannel, byte[] payload, Instant deadline) {
    return send(ProxyProtocol.forward("Forward", server, subchannel, payload), null, deadline);
  }

  /**
   * Forwards bytes to the backend of a named player.
   *
   * @since 0.1.0
   */
  public CompletableFuture<Void> forwardToPlayerAsync(
      String playerName, String subchannel, byte[] payload) {
    return forwardToPlayerAsync(playerName, subchannel, payload, defaultDeadline());
  }

  /**
   * Forwards bytes to the backend of a named player.
   *
   * @param deadline latest time for the operation to complete
   * @since 0.1.0
   */
  public CompletableFuture<Void> forwardToPlayerAsync(
      String playerName, String subchannel, byte[] payload, Instant deadline) {
    return send(
        ProxyProtocol.forward("ForwardToPlayer", playerName, subchannel, payload),
        playerName,
        deadline);
  }

  private static String serialize(Component component) {
    return GsonComponentSerializer.gson().serialize(checkNotNull(component, "component"));
  }

  /**
   * Subscribes to one exact forwarding label. The handler receives a private copy on the
   * receiving player's owning thread. Close the returned handle to remove this handler.
   *
   * @since 0.1.0
   */
  public Subscription onForward(String subchannel, Consumer<byte[]> handler) {
    ForwardSubscription subscription =
        new ForwardSubscription(label(subchannel), checkNotNull(handler, "handler"));
    synchronized (lock) {
      checkState(!closed, "Proxy messaging is closed");
      subscriptions.computeIfAbsent(subchannel, key -> new ArrayList<>()).add(subscription);
    }
    return subscription;
  }

  private Instant defaultDeadline() {
    return Instant.now().plus(timeout);
  }

  private CompletableFuture<Void> send(
      byte[] bytes, @Nullable String preferredPlayer, Instant deadline) {
    return submit(new Request<>(bytes, null, null, preferredPlayer, null, deadline));
  }

  private <T> CompletableFuture<T> query(
      Reply<T> reply,
      @Nullable Player player,
      @Nullable String target,
      @Nullable String preferredPlayer,
      Instant deadline) {
    byte[] bytes = target == null ? message(reply.command()) : message(reply.command(), target);
    return submit(
        new Request<>(bytes, player, reply, preferredPlayer, reply.key(target), deadline));
  }

  private <T> CompletableFuture<T> submit(Request<T> request) {
    synchronized (lock) {
      if (closed) {
        return CompletableFuture.failedFuture(
            new IllegalStateException("Proxy messaging is closed"));
      }
      requests.add(request);
    }
    request.future.whenComplete((value, error) -> abandon(request));
    try {
      long remaining = request.remaining();
      if (remaining <= 0) {
        expire(request);
        return request.future;
      }
      ScheduledTask expiration =
          timer.runDelayed(
              host,
              task -> expire(request),
              TimeUnit.NANOSECONDS.toMillis(remaining - 1) + 1,
              TimeUnit.MILLISECONDS);
      request.future.whenComplete((value, error) -> expiration.cancel());
      synchronized (lock) {
        request.ready = true;
      }
      if (request.player != null) {
        dispatch(request, request.player);
      }
    } catch (RuntimeException exception) {
      fail(request, exception);
    }
    return request.future;
  }

  private void dispatchWaiting() {
    List<Request<?>> waiting;
    synchronized (lock) {
      waiting = requests.stream().filter(request -> request.ready && !request.assigned).toList();
    }
    if (waiting.isEmpty()) {
      return;
    }
    List<? extends Player> online = List.copyOf(server.getOnlinePlayers());
    for (Request<?> request : waiting) {
      Player carrier = request.player;
      if (carrier == null) {
        Player preferred =
            request.preferredPlayer == null ? null : server.getPlayerExact(request.preferredPlayer);
        if (preferred != null && available(request, preferred)) {
          carrier = preferred;
        } else {
          carrier =
              online.stream().filter(player -> available(request, player)).findFirst().orElse(null);
        }
      }
      if (carrier != null) {
        dispatch(request, carrier);
      } else if (standalone
          && !online.isEmpty()
          && online.stream().allMatch(player -> conflict(request, player))) {
        fail(request, conflictError(request));
      }
    }
  }

  private boolean available(Request<?> request, Player player) {
    synchronized (lock) {
      Map<ReplyKey, Slot> playerReplies = replies.get(player);
      return request.key == null
          || playerReplies == null
          || !playerReplies.containsKey(request.key);
    }
  }

  private boolean conflict(Request<?> request, Player player) {
    synchronized (lock) {
      Map<ReplyKey, Slot> slots = replies.get(player);
      Slot slot = slots == null || request.key == null ? null : slots.get(request.key);
      return slot != null && slot.owner != this;
    }
  }

  private static IllegalStateException conflictError(Request<?> request) {
    return new IllegalStateException("Proxy reply reserved by another host: " + request.key);
  }

  private void dispatch(Request<?> request, Player player) {
    boolean occupied;
    synchronized (lock) {
      if (request.assigned || !requests.contains(request)) return;
      occupied = !available(request, player);
      if (occupied) {
        if (!conflict(request, player)) return;
      } else {
        request.assigned = true;
      }
    }
    if (occupied) {
      fail(request, conflictError(request));
      return;
    }
    try {
      if (server.isOwnedByCurrentRegion(player)) {
        transmit(request, player);
        return;
      }
      if (!player
          .getScheduler()
          .execute(host, () -> transmit(request, player), () -> unassign(request), 1)) {
        unavailable(request);
      }
    } catch (RuntimeException exception) {
      fail(request, exception);
    }
  }

  private void unassign(Request<?> request) {
    synchronized (lock) {
      request.assigned = false;
    }
  }

  private void unavailable(Request<?> request) {
    if (request.player == null) {
      unassign(request);
    } else {
      fail(request, new IllegalStateException("Proxy messaging player session has ended"));
    }
  }

  private boolean isCurrent(Player player) {
    return player.isOnline() && server.getPlayer(player.getUniqueId()) == player;
  }

  private void transmit(Request<?> request, Player player) {
    try {
      if (!isCurrent(player)) {
        unavailable(request);
        return;
      }
      if (!host.isEnabled()) {
        fail(request, new IllegalStateException("Proxy messaging host is disabled"));
        return;
      }
      synchronized (lock) {
        if (!requests.contains(request) || request.future.isDone() || request.remaining() <= 0) {
          return;
        }
        if (conflict(request, player)) throw conflictError(request);
        if (!available(request, player)) {
          request.assigned = false;
          return;
        }
        // Claim the send and reserve its reply before releasing the lock.
        if (request.key != null) {
          request.carrier = player;
          replies
              .computeIfAbsent(player, ignored -> new HashMap<>())
              .put(request.key, new Slot(this, request));
        }
      }
      player.sendPluginMessage(host, CHANNEL, request.bytes);
      if (request.reply == null) {
        if (request.remaining() <= 0) {
          expire(request);
        } else if (abandon(request)) {
          request.future.complete(null);
        }
      }
    } catch (RuntimeException exception) {
      // Preserve a reservation after a send throws. The transport may have accepted the packet.
      fail(request, exception);
    }
  }

  private void expire(Request<?> request) {
    fail(request, new TimeoutException("Proxy message deadline elapsed: " + request.operation));
  }

  private void fail(Request<?> request, Throwable error) {
    if (abandon(request)) {
      request.future.completeExceptionally(error);
    }
  }

  private boolean abandon(Request<?> request) {
    synchronized (lock) {
      if (!requests.remove(request)) {
        return false;
      }
      Map<ReplyKey, Slot> playerReplies = replies.get(request.carrier);
      Slot slot = playerReplies == null ? null : playerReplies.get(request.key);
      if (slot != null && slot.request == request) {
        // Keep only the reply key so a late response cannot complete a new request.
        slot.request = null;
      }
      return true;
    }
  }

  private void receive(String channel, Player player, byte[] payload) {
    if (!CHANNEL.equals(channel)) {
      return;
    }
    try (DataInputStream input = ProxyProtocol.input(payload)) {
      String command = input.readUTF();
      Reply<?> reply = ProxyProtocol.reply(command);
      if (reply == null) {
        receiveForward(command, input);
      } else if (!standalone) {
        lock.receiveReply(player, reply.readKey(input), reply, input);
      }
    } catch (IOException | IllegalArgumentException exception) {
      host.getLogger().log(Level.FINE, "Discarded malformed BungeeCord plugin message", exception);
    }
  }

  private void receiveForward(String label, DataInputStream input) throws IOException {
    List<ForwardSubscription> listeners;
    synchronized (lock) {
      List<ForwardSubscription> registered = subscriptions.get(label);
      if (registered == null) {
        return;
      }
      listeners = List.copyOf(registered);
    }
    byte[] payload = ProxyProtocol.readForward(input);
    for (ForwardSubscription listener : listeners) {
      if (!listener.active) {
        continue;
      }
      try {
        listener.handler.accept(payload.clone());
      } catch (RuntimeException exception) {
        host.getLogger()
            .log(Level.WARNING, "Forwarded message handler failed for " + label, exception);
      }
    }
  }

  /**
   * Stops the service and fails outstanding calls. Call on the host's lifecycle thread.
   * Repeated calls are harmless.
   *
   * @since 0.1.0
   */
  @Override
  public void close() {
    List<Request<?>> outstanding;
    synchronized (lock) {
      if (closed) {
        return;
      }
      closed = true;
      outstanding = List.copyOf(requests);
      requests.clear();
      if (standalone) {
        // Detach host state but keep sent keys until a late reply or disconnect.
        for (Map<ReplyKey, Slot> slots : replies.values()) {
          for (Slot slot : slots.values()) {
            if (slot.owner == this) {
              slot.owner = null;
              slot.request = null;
            }
          }
        }
      } else {
        replies.clear();
      }
      subscriptions
          .values()
          .forEach(list -> list.forEach(subscription -> subscription.active = false));
      subscriptions.clear();
    }
    try {
      Throwable failure = null;
      ScheduledTask task = carrierTask;
      if (task != null) {
        failure = runCleanup(failure, task::cancel);
      }
      failure = runCleanup(failure, () -> HandlerList.unregisterAll(sessions));
      if (incomingRegistered) {
        failure =
            runCleanup(
                failure, () -> messenger.unregisterIncomingPluginChannel(host, CHANNEL, receiver));
      }
      if (outgoingOwned) {
        failure =
            runCleanup(failure, () -> messenger.unregisterOutgoingPluginChannel(host, CHANNEL));
      }
      if (failure instanceof RuntimeException exception) {
        throw exception;
      }
      if (failure instanceof Error error) {
        throw error;
      }
    } finally {
      synchronized (OPEN_HOSTS) {
        OPEN_HOSTS.remove(host);
      }
      outstanding.forEach(request ->
          request.future.completeExceptionally(
              new IllegalStateException("Proxy messaging is closed")));
    }
  }

  private static @Nullable Throwable runCleanup(@Nullable Throwable failure, Runnable cleanup) {
    try {
      cleanup.run();
    } catch (RuntimeException | Error exception) {
      if (failure == null) {
        return exception;
      }
      if (failure != exception) {
        failure.addSuppressed(exception);
      }
    }
    return failure;
  }

  private final class SessionListener implements Listener {
    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
      Player player = event.getPlayer();
      List<Request<?>> disconnected;
      synchronized (lock) {
        replies.remove(player);
        disconnected =
            requests.stream()
                .filter(request -> request.player == player || request.carrier == player)
                .toList();
        requests.removeAll(disconnected);
      }
      disconnected.forEach(request ->
          request.future.completeExceptionally(
              new IllegalStateException("Proxy messaging player session has ended")));
    }
  }

  private final class ForwardSubscription implements Subscription {
    private final String label;
    private final Consumer<byte[]> handler;
    private volatile boolean active = true;

    private ForwardSubscription(String label, Consumer<byte[]> handler) {
      this.label = label;
      this.handler = handler;
    }

    @Override
    public void close() {
      synchronized (lock) {
        if (!active) {
          return;
        }
        active = false;
        List<ForwardSubscription> registered = subscriptions.get(label);
        if (registered != null) {
          registered.remove(this);
          if (registered.isEmpty()) {
            subscriptions.remove(label);
          }
        }
      }
    }
  }

  // Paper fans out each message to every registered listener. Decode replies once,
  // even when a completion immediately sends another request with the same key.
  static final class Replies implements Listener, PluginMessageListener {
    private final Map<Player, Map<ReplyKey, Slot>> replies = new IdentityHashMap<>();

    void enable(Plugin provider) {
      checkState(shared == null, "Ghe reply listener is already active");
      try {
        provider.getServer().getMessenger().registerIncomingPluginChannel(provider, CHANNEL, this);
        provider.getServer().getPluginManager().registerEvents(this, provider);
        shared = this;
      } catch (RuntimeException | Error failure) {
        disable(provider);
        throw failure;
      }
    }

    void disable(Plugin provider) {
      if (shared == this) shared = null;
      synchronized (this) {
        replies.clear();
      }
      HandlerList.unregisterAll(this);
      provider.getServer().getMessenger().unregisterIncomingPluginChannel(provider, CHANNEL, this);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public synchronized void onQuit(PlayerQuitEvent event) {
      replies.remove(event.getPlayer());
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] payload) {
      if (!CHANNEL.equals(channel)) return;
      try (DataInputStream input = ProxyProtocol.input(payload)) {
        Reply<?> reply = ProxyProtocol.reply(input.readUTF());
        if (reply != null) receiveReply(player, reply.readKey(input), reply, input);
      } catch (IOException | IllegalArgumentException malformed) {
        // Malformed packets cannot settle a reservation.
      }
    }

    private void receiveReply(Player player, ReplyKey key, Reply<?> reply, DataInputStream input)
        throws IOException {
      Slot slot;
      Request<?> request;
      synchronized (this) {
        Map<ReplyKey, Slot> playerReplies = replies.get(player);
        slot = playerReplies == null ? null : playerReplies.get(key);
        if (slot == null) {
          return;
        }
        request = slot.request;
      }
      if (request == null) {
        reply.read(input);
        consumeReply(player, key, slot);
      } else {
        completeReply(player, key, slot, request, input);
      }
    }

    private <T> void completeReply(
        Player player, ReplyKey key, Slot slot, Request<T> request, DataInputStream input)
        throws IOException {
      T value = checkNotNull(request.reply, "reply").read(input);
      if (consumeReply(player, key, slot) != request) {
        return;
      }
      if (request.remaining() <= 0) {
        request.future.completeExceptionally(
            new TimeoutException("Proxy reply arrived after the deadline: " + key.command()));
      } else {
        request.future.complete(value);
      }
    }

    private @Nullable Request<?> consumeReply(Player player, ReplyKey key, Slot slot) {
      synchronized (this) {
        Map<ReplyKey, Slot> playerReplies = replies.get(player);
        if (playerReplies == null || !playerReplies.remove(key, slot)) {
          return null;
        }
        if (playerReplies.isEmpty()) {
          replies.remove(player);
        }
        Request<?> request = slot.request;
        return request != null && slot.owner != null && slot.owner.requests.remove(request)
            ? request
            : null;
      }
    }
  }

  private static final class Slot {
    private @Nullable ProxyMessaging owner;
    private @Nullable Request<?> request;

    private Slot(ProxyMessaging owner, Request<?> request) {
      this.owner = owner;
      this.request = request;
    }
  }

  private static final class Request<T> {
    private final CompletableFuture<T> future = new CompletableFuture<>();
    private final byte[] bytes;
    private final @Nullable Player player;
    private final @Nullable Reply<T> reply;
    private final @Nullable String preferredPlayer;
    private final @Nullable ReplyKey key;
    private final String operation;
    private final long expiresAt;
    private @Nullable Player carrier;
    private boolean ready;
    private boolean assigned;

    private Request(
        byte[] bytes,
        @Nullable Player player,
        @Nullable Reply<T> reply,
        @Nullable String preferredPlayer,
        @Nullable ReplyKey key,
        Instant deadline) {
      this.bytes = bytes;
      this.player = player;
      this.reply = reply;
      this.preferredPlayer = preferredPlayer;
      this.key = key;
      this.operation = reply == null ? "send" : reply.command();
      Duration remaining = Duration.between(Instant.now(), checkNotNull(deadline, "deadline"));
      checkArgument(
          remaining.compareTo(Duration.ofNanos(Long.MAX_VALUE)) <= 0,
          "Proxy message deadline is too far away");
      this.expiresAt = System.nanoTime() + (remaining.isNegative() ? 0 : remaining.toNanos());
    }

    private long remaining() {
      return expiresAt - System.nanoTime();
    }
  }
}

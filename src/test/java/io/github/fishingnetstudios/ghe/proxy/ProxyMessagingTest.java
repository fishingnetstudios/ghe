package io.github.fishingnetstudios.ghe.proxy;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.fishingnetstudios.ghe.proxy.internal.ProxyProtocol;
import io.papermc.paper.threadedregions.scheduler.AsyncScheduler;
import io.papermc.paper.threadedregions.scheduler.GlobalRegionScheduler;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.bukkit.plugin.messaging.StandardMessenger;
import org.junit.jupiter.api.Test;

final class ProxyMessagingTest {
  @Test
  void queuesKicksAndTransfersUntilACarrierJoins() throws Exception {
    try (Harness harness = new Harness()) {
      CompletableFuture<Void> kick = harness.service.kickAsync("remote", "Maintenance");
      CompletableFuture<Void> transfer = harness.service.connectOtherAsync("remote", "lobby");
      harness.tick();
      assertFalse(kick.isDone());
      assertFalse(transfer.isDone());

      Player carrier = harness.join("carrier");
      harness.tick();
      assertTrue(kick.isDone());
      assertTrue(transfer.isDone());
      assertEquals(List.of("KickPlayer", "ConnectOther"), harness.commands(carrier));
    }
  }

  @Test
  void discardsLateReplyBeforeReusingTheSameConnection() throws Exception {
    try (Harness harness = new Harness()) {
      Player carrier = harness.join("carrier");
      CompletableFuture<Integer> first =
          harness.service.playerCountAsync("lobby", Instant.now().plusMillis(500));
      harness.tick();
      assertEquals(List.of("PlayerCount"), harness.commands(carrier));
      ExecutionException expired =
          assertThrows(ExecutionException.class, () -> first.get(3, TimeUnit.SECONDS));
      assertInstanceOf(TimeoutException.class, expired.getCause());

      CompletableFuture<Integer> second = harness.service.playerCountAsync("LOBBY");
      CompletableFuture<Integer> independent = harness.service.playerCountAsync("survival");
      harness.tick();
      assertEquals(2, harness.commands(carrier).size());
      harness.countReply(carrier, "lobby", 17);
      assertFalse(second.isDone());
      harness.countReply(carrier, "survival", 72_000);
      assertEquals(72_000, independent.join());

      harness.tick();
      assertEquals(3, harness.commands(carrier).size());
      harness.countReply(carrier, "Lobby", 23);
      assertEquals(23, second.join());
    }
  }

  @Test
  void canceledSentQueryLetsAnotherCarrierServeAnIdenticalRequest() throws Exception {
    try (Harness harness = new Harness()) {
      Player firstCarrier = harness.join("first");
      CompletableFuture<Integer> canceled = harness.service.playerCountAsync("lobby");
      harness.tick();
      assertTrue(canceled.cancel(false));

      Player secondCarrier = harness.join("second");
      CompletableFuture<Integer> count = harness.service.playerCountAsync("lobby");
      harness.tick();
      assertEquals(List.of("PlayerCount"), harness.commands(firstCarrier));
      assertEquals(List.of("PlayerCount"), harness.commands(secondCarrier));
      harness.countReply(firstCarrier, "lobby", 19);
      assertFalse(count.isDone());
      harness.countReply(secondCarrier, "lobby", 22);
      assertEquals(22, count.join());
    }
  }

  @Test
  void readsProxyPlayerAddressesAndUndashedIdsThroughTheSpecifiedPlayer() throws Exception {
    try (Harness harness = new Harness()) {
      Player player = harness.join("carrier");
      CompletableFuture<HostAndPort> address = harness.service.playerAddressAsync(player);
      CompletableFuture<UUID> id = harness.service.playerIdAsync(player);
      assertEquals(List.of("IP", "UUID"), harness.commands(player));

      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      try (DataOutputStream reply = new DataOutputStream(bytes)) {
        reply.writeUTF("IP");
        reply.writeUTF("localhost");
        reply.writeInt(65535);
      }
      harness.receive(player, bytes.toByteArray());
      harness.receive(player, ProxyProtocol.message("UUID", "c0ffee00000040008000000000000000"));
      assertEquals(new HostAndPort("localhost", 65535), address.join());
      assertEquals(UUID.fromString("c0ffee00-0000-4000-8000-000000000000"), id.join());
    }
  }

  @Test
  void copiesForwardingPayloadsAndClosesOnlyItsRegistrations() throws Exception {
    try (Harness harness = new Harness()) {
      List<byte[]> handled = new ArrayList<>();
      Subscription mutating = harness.service.onForward("sync", bytes -> bytes[0] = 9);
      harness.service.onForward("sync", handled::add);
      assertThrows(
          IllegalArgumentException.class,
          () -> harness.service.onForward("PlayerCount", handled::add));

      byte[] original = {1, 2};
      CompletableFuture<Void> forward =
          harness.service.forwardToPlayerAsync("remote", "sync", original);
      original[0] = 8;
      Player carrier = harness.join("carrier");
      harness.tick();
      forward.join();
      try (DataInputStream packet = ProxyProtocol.input(harness.packets.get(carrier).getFirst())) {
        assertEquals("ForwardToPlayer", packet.readUTF());
        assertEquals("remote", packet.readUTF());
        assertEquals("sync", packet.readUTF());
        assertArrayEquals(new byte[] {1, 2}, ProxyProtocol.readForward(packet));
      }

      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      try (DataOutputStream reply = new DataOutputStream(bytes)) {
        reply.writeUTF("sync");
        reply.writeShort(2);
        reply.write(new byte[] {1, 2});
      }
      harness.receive(carrier, bytes.toByteArray());
      assertArrayEquals(new byte[] {1, 2}, handled.getFirst());
      mutating.close();
      harness.service.close();
      harness.service.close();
      assertTrue(harness.messenger.isOutgoingChannelRegistered(harness.plugin, "BungeeCord"));
      assertFalse(harness.messenger.isIncomingChannelRegistered(harness.plugin, "BungeeCord"));
    }
  }

  @Test
  void expiredAndCanceledRequestsNeverSendAndCloseFailsPendingCalls() throws Exception {
    try (Harness harness = new Harness()) {
      CompletableFuture<Void> expired =
          harness.service.kickAsync("remote", "reason", Instant.now().minusSeconds(1));
      ExecutionException timeout = assertThrows(ExecutionException.class, expired::get);
      assertInstanceOf(TimeoutException.class, timeout.getCause());

      CompletableFuture<Void> canceled = harness.service.connectOtherAsync("remote", "lobby");
      assertTrue(canceled.cancel(false));
      Player carrier = harness.join("carrier");
      harness.tick();
      assertTrue(harness.commands(carrier).isEmpty());

      CompletableFuture<List<String>> pending = harness.service.serversAsync();
      harness.tick();
      harness.service.close();
      ExecutionException closed = assertThrows(ExecutionException.class, pending::get);
      assertInstanceOf(IllegalStateException.class, closed.getCause());
    }
  }

  @Test
  void permitsOnlyOneOpenServicePerPluginAndReleasesItAfterClosing() {
    try (Harness harness = new Harness();
        Harness other = new Harness()) {
      assertThrows(
          IllegalStateException.class,
          () -> ProxyMessaging.open(harness.plugin, Duration.ofSeconds(5)));
      assertEquals(
          1,
          harness.messenger.getIncomingChannelRegistrations(harness.plugin, "BungeeCord").size());
      assertEquals(
          1, other.messenger.getIncomingChannelRegistrations(other.plugin, "BungeeCord").size());

      harness.service.close();
      try (ProxyMessaging reopened = ProxyMessaging.open(harness.plugin, Duration.ofSeconds(5))) {
        harness.service.close();
        assertEquals(
            1,
            harness.messenger.getIncomingChannelRegistrations(harness.plugin, "BungeeCord").size());
      }
      assertFalse(harness.messenger.isIncomingChannelRegistered(harness.plugin, "BungeeCord"));
    }
  }

  @Test
  void rollsBackAServiceThatFailsDuringRegistration() {
    try (Harness harness = new Harness()) {
      harness.service.close();
      harness.messenger.unregisterOutgoingPluginChannel(harness.plugin, "BungeeCord");
      harness.rejectListenerRegistration = true;

      assertThrows(
          IllegalStateException.class,
          () -> ProxyMessaging.open(harness.plugin, Duration.ofSeconds(5)));
      assertFalse(harness.messenger.isOutgoingChannelRegistered(harness.plugin, "BungeeCord"));
      assertFalse(harness.messenger.isIncomingChannelRegistered(harness.plugin, "BungeeCord"));

      harness.rejectListenerRegistration = false;
      try (ProxyMessaging reopened = ProxyMessaging.open(harness.plugin, Duration.ofSeconds(5))) {
        assertTrue(harness.messenger.isIncomingChannelRegistered(harness.plugin, "BungeeCord"));
      }
    }
  }

  @Test
  void releasesReservationWhenStartupAndRollbackBothThrow() {
    try (Harness harness = new Harness()) {
      harness.service.close();
      harness.messenger.unregisterOutgoingPluginChannel(harness.plugin, "BungeeCord");
      harness.rejectListenerRegistration = true;
      harness.failIncomingUnregistration = true;

      IllegalStateException failed =
          assertThrows(
              IllegalStateException.class,
              () -> ProxyMessaging.open(harness.plugin, Duration.ofSeconds(5)));
      assertEquals("Listener registration rejected", failed.getMessage());
      assertEquals(1, failed.getSuppressed().length);
      assertEquals("Incoming channel cleanup failed", failed.getSuppressed()[0].getMessage());
      assertFalse(harness.messenger.isOutgoingChannelRegistered(harness.plugin, "BungeeCord"));

      harness.rejectListenerRegistration = false;
      harness.failIncomingUnregistration = false;
      try (ProxyMessaging reopened = ProxyMessaging.open(harness.plugin, Duration.ofSeconds(5))) {
        assertEquals(
            1,
            harness.messenger.getIncomingChannelRegistrations(harness.plugin, "BungeeCord").size());
      }
    }
  }

  @Test
  void standaloneRejectsConflictsAndDrainsLateRepliesAfterHostClose() throws Exception {
    try (Harness harness = new Harness()) {
      harness.service.close();
      ProxyMessaging.Replies replies = new ProxyMessaging.Replies();
      replies.enable(harness.plugin);
      Plugin other =
          Harness.stub(
              Plugin.class,
              (object, method, args) ->
                  switch (method.getName()) {
                    case "isEnabled" -> true;
                    case "getServer" -> harness.plugin.getServer();
                    default -> throw new UnsupportedOperationException(method.getName());
                  });
      try (ProxyMessaging first = ProxyMessaging.open(harness.plugin, Duration.ofSeconds(5));
          ProxyMessaging second = ProxyMessaging.open(other, Duration.ofSeconds(5))) {
        Player player = harness.join("carrier");
        CompletableFuture<UUID> pending = first.playerIdAsync(player);
        CompletableFuture<UUID> busy = second.playerIdAsync(player);
        assertInstanceOf(
            IllegalStateException.class,
            assertThrows(ExecutionException.class, busy::get).getCause());
        assertFalse(pending.isDone());
        first.close();
        assertTrue(pending.isCompletedExceptionally());
        assertTrue(second.playerIdAsync(player).isCompletedExceptionally());
        assertEquals(List.of("UUID"), harness.commands(player));
        harness.receive(player, ProxyProtocol.message("UUID", UUID.randomUUID().toString()));
        UUID expected = UUID.randomUUID();
        CompletableFuture<UUID> next = second.playerIdAsync(player);
        CompletableFuture<UUID> chained = next.thenCompose(id -> second.playerIdAsync(player));
        harness.receive(player, ProxyProtocol.message("UUID", expected.toString()));
        assertEquals(expected, next.get(1, TimeUnit.SECONDS));
        assertFalse(chained.isDone());
        harness.receive(player, ProxyProtocol.message("UUID", expected.toString()));
        assertEquals(expected, chained.get(1, TimeUnit.SECONDS));
      } finally {
        replies.disable(harness.plugin);
      }
    }
  }

  private static final class Harness implements AutoCloseable {
    private final StandardMessenger messenger =
        new StandardMessenger() {
          @Override
          public void unregisterIncomingPluginChannel(
              Plugin plugin, String channel, PluginMessageListener listener) {
            super.unregisterIncomingPluginChannel(plugin, channel, listener);
            if (failIncomingUnregistration) {
              throw new IllegalStateException("Incoming channel cleanup failed");
            }
          }
        };
    private final ScheduledThreadPoolExecutor clock = new ScheduledThreadPoolExecutor(1);
    private final Map<UUID, Player> online = new LinkedHashMap<>();
    private final Map<Player, List<byte[]>> packets = new HashMap<>();
    private final Plugin plugin;
    private final ProxyMessaging service;
    private Consumer<ScheduledTask> tick;
    private boolean rejectListenerRegistration;
    private boolean failIncomingUnregistration;

    private Harness() {
      clock.setRemoveOnCancelPolicy(true);
      PluginManager plugins =
          stub(
              PluginManager.class,
              (object, method, args) ->
                  switch (method.getName()) {
                    case "registerEvents" -> {
                      if (rejectListenerRegistration) {
                        throw new IllegalStateException("Listener registration rejected");
                      }
                      yield null;
                    }
                    default -> throw new UnsupportedOperationException(method.getName());
                  });
      AsyncScheduler timer =
          stub(
              AsyncScheduler.class,
              (object, method, args) -> {
                if (!method.getName().equals("runDelayed")) {
                  throw new UnsupportedOperationException(method.getName());
                }
                Consumer<ScheduledTask> callback = taskConsumer(args[1]);
                ScheduledFuture<?> scheduled =
                    clock.schedule(() -> callback.accept(null), (Long) args[2], (TimeUnit) args[3]);
                return task(() -> scheduled.cancel(false));
              });
      GlobalRegionScheduler scheduler =
          stub(
              GlobalRegionScheduler.class,
              (object, method, args) -> {
                if (!method.getName().equals("runAtFixedRate")) {
                  throw new UnsupportedOperationException(method.getName());
                }
                tick = taskConsumer(args[1]);
                return task(() -> tick = null);
              });

      Server server =
          stub(
              Server.class,
              (object, method, args) ->
                  switch (method.getName()) {
                    case "getMessenger" -> messenger;
                    case "getAsyncScheduler" -> timer;
                    case "getGlobalRegionScheduler" -> scheduler;
                    case "getPluginManager" -> plugins;
                    case "getOnlinePlayers" -> online.values();
                    case "getPlayer" -> online.get(args[0]);
                    case "getPlayerExact" ->
                        online.values().stream()
                            .filter(player -> player.getName().equals(args[0]))
                            .findFirst()
                            .orElse(null);
                    case "isOwnedByCurrentRegion" -> true;
                    default -> throw new UnsupportedOperationException(method.getName());
                  });
      plugin =
          stub(
              Plugin.class,
              (object, method, args) ->
                  switch (method.getName()) {
                    case "isEnabled" -> true;
                    case "getServer" -> server;
                    default -> throw new UnsupportedOperationException(method.getName());
                  });
      messenger.registerOutgoingPluginChannel(plugin, "BungeeCord");
      service = ProxyMessaging.open(plugin, Duration.ofSeconds(5));
    }

    private Player join(String name) {
      UUID id = UUID.randomUUID();
      List<byte[]> sent = new ArrayList<>();
      Player player =
          stub(
              Player.class,
              (object, method, args) ->
                  switch (method.getName()) {
                    case "getUniqueId" -> id;
                    case "getName" -> name;
                    case "isOnline" -> online.get(id) == object;
                    case "sendPluginMessage" -> {
                      StandardMessenger.validatePluginMessage(
                          messenger, (Plugin) args[0], (String) args[1], (byte[]) args[2]);
                      sent.add(((byte[]) args[2]).clone());
                      yield null;
                    }
                    default -> throw new UnsupportedOperationException(method.getName());
                  });
      online.put(id, player);
      packets.put(player, sent);
      return player;
    }

    private void tick() {
      tick.accept(null);
    }

    private List<String> commands(Player player) throws IOException {
      List<String> commands = new ArrayList<>();
      for (byte[] payload : packets.get(player)) {
        try (DataInputStream input = ProxyProtocol.input(payload)) {
          commands.add(input.readUTF());
        }
      }
      return commands;
    }

    private void countReply(Player player, String backend, int count) throws IOException {
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      try (DataOutputStream reply = new DataOutputStream(bytes)) {
        reply.writeUTF("PlayerCount");
        reply.writeUTF(backend);
        reply.writeInt(count);
      }
      receive(player, bytes.toByteArray());
    }

    private void receive(Player player, byte[] bytes) {
      messenger.dispatchIncomingMessage(player, "bungeecord:main", bytes);
    }

    @Override
    public void close() {
      service.close();
      clock.shutdownNow();
    }

    private static ScheduledTask task(Runnable cancel) {
      return stub(
          ScheduledTask.class,
          (object, method, args) -> {
            if (!method.getName().equals("cancel")) {
              throw new UnsupportedOperationException(method.getName());
            }
            cancel.run();
            return ScheduledTask.CancelledState.CANCELLED_BY_CALLER;
          });
    }

    @SuppressWarnings("unchecked")
    private static Consumer<ScheduledTask> taskConsumer(Object consumer) {
      return (Consumer<ScheduledTask>) consumer;
    }

    private static <T> T stub(Class<T> type, InvocationHandler implementation) {
      return type.cast(
          Proxy.newProxyInstance(
              type.getClassLoader(),
              new Class<?>[] {type},
              (object, method, args) ->
                  switch (method.getName()) {
                    case "hashCode" -> System.identityHashCode(object);
                    case "equals" -> object == args[0];
                    case "toString" -> type.getSimpleName() + " test stub";
                    default -> implementation.invoke(object, method, args);
                  }));
    }
  }
}

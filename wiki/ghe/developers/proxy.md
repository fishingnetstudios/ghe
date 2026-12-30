# Talk to a proxy

`ProxyMessaging` lets a Paper plugin ask a proxy about other servers or send them data. It uses the BungeeCord plugin messaging channel. If you run Velocity, check that support for this channel is enabled. Configure the proxy to block messages that clients try to send directly to the backend on the same channel.

## Query a server

A plugin message travels through a connected player's session. We call that player the **carrier**. The timeout includes both the time spent finding a carrier and the time waiting for the proxy to reply.

Open the service once in `onEnable` and keep it in a field. This example gives requests a default timeout of five seconds.

```java
proxy = ProxyMessaging.open(this, Duration.ofSeconds(5));
```

For a command that reports the lobby population, you might want a faster response. This query gives the proxy three seconds before the plugin logs a failure.

```java
proxy.playerCountAsync("lobby", Instant.now().plusSeconds(3))
        .whenComplete((count, failure) -> {
            if (failure != null) {
                getLogger().warning("Lobby query failed: " + failure);
                return;
            }
            getLogger().info("Lobby players: " + count);
        });
```

Try the command with a player connected to the local server. Then repeat the query from the console with nobody connected locally. Even if the lobby is busy, the second request can time out because there is no local connection to carry it.

The completion callback can run on a different thread. If you want to show the count to a player, schedule that update on the player's owner and check that the same session is still active.

## Choose an operation

| Task | Methods |
| --- | --- |
| Discover servers | `serverNameAsync`, `serversAsync`, `serverAddressAsync` |
| Locate players | `playersAsync`, `playerServerAsync`, `playerIdAsync`, `playerAddressAsync` |
| Move or contact a player | `connect`, `connectOtherAsync`, `messageAsync`, `kickAsync` |
| Send custom bytes | `forwardAsync`, `forwardToPlayerAsync` |

When you specify a player, the request belongs to that local session. Cancelling before dispatch prevents the send. Once the host has sent the message, cancellation may come too late to prevent its effect.

A successful send tells you that the local host dispatched the message. If you need to know whether the destination processed it, have the receiving plugin send a reply.

## Forward a message

On the receiving host, register `Subscription subscription = proxy.onForward("SyncData", this::handleSyncData)`. Your handler receives a `byte[]`. Check its size and format before scheduling any changes on the thread that owns the affected data.

On the sending host, call `proxy.forwardAsync("survival", "SyncData", payload)` and handle any failure. Both hosts must agree on the `SyncData` channel and the payload format. Close the subscription when you no longer need it and close the service when the plugin is disabled.

Two requests sent through the same player can produce replies that look identical. Standalone hosts reserve the matching reply on that connection. If another host needs the same reply and no other carrier is available, its request can fail with `IllegalStateException`.

Even after a sent query times out, its reservation lasts until the late reply arrives or the carrier disconnects. This keeps the old reply from answering a newer request. Independently embedded copies cannot coordinate those reservations, so avoid overlapping requests with indistinguishable replies.

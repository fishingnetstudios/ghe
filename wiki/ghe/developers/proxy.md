# Talk to a proxy

`ProxyMessaging` uses Paper's BungeeCord plugin messaging channel. Enable BungeeCord channel support on Velocity if needed. Configure the proxy to block client-originated messages on this channel from reaching the backend.

## Query a server

Open one service in `onEnable` and retain it in a field. The timeout covers finding a connected player to carry the request and waiting for the reply.

```java
proxy = ProxyMessaging.open(this, Duration.ofSeconds(5));
```

From a command, request a count with a shorter deadline.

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

Test with a player online, then with no local carrier. The second query can time out. Future callbacks have no guaranteed Paper thread. Schedule player updates on the player's owner and check the session again.

## Choose an operation

| Task | Methods |
| --- | --- |
| Discover servers | `serverNameAsync`, `serversAsync`, `serverAddressAsync` |
| Locate players | `playersAsync`, `playerServerAsync`, `playerIdAsync`, `playerAddressAsync` |
| Move or contact a player | `connect`, `connectOtherAsync`, `messageAsync`, `kickAsync` |
| Send custom bytes | `forwardAsync`, `forwardToPlayerAsync` |

Explicit player requests belong to that local session. A completed send confirms local dispatch. Use an application-level response if you need delivery confirmation. Cancellation before dispatch suppresses the send. A committed send may still take effect.

## Forward a message

Register `Subscription subscription = proxy.onForward("SyncData", this::handleSyncData)` on the receiving host. Accept a `byte[]`, validate its format and size, and dispatch changes to their owner. Send with `proxy.forwardAsync("survival", "SyncData", payload)` and handle failures. Close the subscription when unused and the service on disable.

Standalone hosts reserve matching replies per carrier. If no distinct carrier is available, a competing host can receive `IllegalStateException`. An expired sent query keeps its reservation until the late reply arrives or the carrier disconnects. Avoid overlapping indistinguishable requests from independent embedded copies.

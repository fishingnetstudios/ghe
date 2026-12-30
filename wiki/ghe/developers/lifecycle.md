# Start and reload a host

Your plugin owns the descriptor, entry point and active configuration. Configuration, translations and templates work without registering a service.

## Start once

1. Use only bootstrap-safe APIs during bootstrap. Register commands once. The [Warps example plugin](../examples/warps.md) registers its teleport commands during enable.
2. Build a [Config factory](config/basics.md) and load the first candidate. Leave a retry command available if loading fails. Gate gameplay on a valid snapshot.
3. Create one [InteractionService](interaction.md) per host for menus and prompts. Open [ProxyMessaging](proxy.md) only for proxy features. Keep both across reloads.

## Publish a complete snapshot

For one file, use `loader.loadAsync(file, Settings.class, worker, owner)`. The host supplies both executors. For several files, follow [WarpsConfig](https://github.com/fishingnetstudios/ghe/blob/main/examples/warps/src/main/java/example/warps/config/WarpsConfig.java).

1. Assign a new request ID before starting work. On a worker, use `loader.prepare` and `Translations.prepare`. Include each result in a `Prepared.Builder` and build one candidate with settings, menus and catalogs.
2. Validate cross-file references and run required owner checks. `Prepared.loadAsync` coordinates worker preparation and owner validation. Treat rejected dispatch as a failure. Never wait on a future during a tick.
3. Return to the host owner. Check activity and request ID together with snapshot replacement. If a newer request started, discard the older completion even when the newer load failed.
4. On success, publish all values together and invalidate old interactions. On failure, retain the previous snapshot and sessions. Report the current failure once with its file, path and cause. Use `Diagnostics.format(failure, operatorLocale)` for a localized message.

A snapshot can still contain mutable objects. Copy collections defensively and resolve live players, worlds and permissions on the appropriate owner when used.

## Disable

Mark the host inactive and invalidate outstanding request IDs first. Close any services that started, even if enable failed halfway through. Release host tasks and subscriptions. Test by disabling during a reload and checking that late results never reactivate gameplay.

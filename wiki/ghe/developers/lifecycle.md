# Start and reload a host

Your plugin controls when players can start using its features. It owns the plugin descriptor, the entry point and the configuration currently in use. If you only need configuration, translations or templates, you can use those APIs without registering a service.

## Start once

1. During bootstrap, use only APIs that Paper makes available at that stage. Register your commands once. For example, [Warps](../examples/warps.md) registers its teleport commands when the plugin is enabled.
2. Build a [Config factory](config/basics.md) and load the initial settings. If validation fails, keep a reload command available so an administrator can correct the files and try again. Wait for a valid configuration before letting players use the affected features.
3. Create one [InteractionService](interaction.md) per host for menus and prompts. Open [ProxyMessaging](proxy.md) only for proxy features. Keep both across reloads.

## Publish a complete snapshot

A **snapshot** groups the settings, menus and translations that your plugin uses together. Publishing them in one step prevents players from opening a new menu with labels from the previous configuration.

For one file, call `loader.loadAsync(file, Settings.class, worker, owner)`. Your plugin provides both executors. The worker handles file reading and preparation, while the owner runs checks that need live server state. For several files, follow the approach in [WarpsConfig](https://github.com/fishingnetstudios/ghe/blob/main/examples/warps/src/main/java/example/warps/config/WarpsConfig.java).

1. Give each reload a new request ID before work starts. On the worker, prepare the settings, menus and catalogs with `loader.prepare` and `Translations.prepare`. Add each result to a `Prepared.Builder` so you can validate the proposed snapshot as a whole.
2. Check references between files. Use `Prepared.loadAsync` to coordinate the worker and the checks that must run on the owner. If a check cannot be scheduled, fail the reload. Waiting for a future on the tick thread can stall the server.
3. On the thread responsible for publishing the configuration, confirm that the plugin is still active and this request is still the newest. Make those checks and the replacement one operation. For example, if reload B started after A, discard A's result even if B failed. Otherwise A could silently restore settings the administrator already replaced.
4. If the current request succeeded, publish the whole snapshot and invalidate interactions that used the old definitions. If it failed, keep the working snapshot and its sessions. Report the failure once with the file, setting path and cause. Use `Diagnostics.format(failure, operatorLocale)` to show the message in the operator's language.

A snapshot can still contain mutable objects. Copy collections defensively and resolve live players, worlds and permissions on the appropriate owner when used.

## Disable

Mark the plugin inactive and invalidate any outstanding request IDs before you release resources. That way a late reload cannot turn gameplay back on. Close each service that started, even if startup failed partway through, then cancel the plugin's tasks and release its subscriptions. Test this by disabling the plugin while a reload is still running.

# Using Ghe in a Paper plugin

This guide follows the [current design](design.md). Ghe 0.1 is a proposal. Ghe builds with Gradle Kotlin DSL and publishes Maven-compatible artifacts. Final Ghe coordinates and a runnable example are pending.

The **host plugin** is your Paper plugin. It owns `paper-plugin.yml`, the plugin entry point and all gameplay decisions. Distribute the host's shaded JAR as the single installation artifact.

## Set up the build

Target Java 21 without preview features. Compile against `io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT` to check the minimum API. Use Paper's Adventure, MiniMessage and Guava classes. Set the host descriptor's `api-version` to `'1.21.4'` when targeting this baseline.

Config's documented GitHub Packages repository requires read credentials in the build environment. Bundling at build time keeps Maven credentials and dependency downloads off the game server. See [Config setup](https://github.com/fishingnetstudios/config#readme).

### Gradle hosts

Declare Ghe as `implementation` and Paper API as `compileOnly`. The proposed Warps build uses `com.gradleup.shadow` for packaging and `xyz.jpenilla.run-paper` for development.

```kotlin
dependencies {
    implementation("<ghe-group>:ghe:<ghe-version>")
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
}

tasks.shadowJar {
    relocate("io.github.fishingnetstudios.ghe", "example.warps.lib.ghe")
    relocate("io.github.fishingnetstudios.config", "example.warps.lib.config")
    relocate("org.jetbrains.annotations", "example.warps.lib.annotations")
}

tasks.runServer {
    minecraftVersion("1.21.4")
}
```

Replace the placeholder coordinates and package names with those of the published library and your host. Shadow bundles the runtime classpath. Run-Task picks up the shaded JAR for `runServer`. [Shadow dependencies](https://gradleup.com/shadow/configuration/dependencies/) · [Run-Task](https://github.com/jpenilla/run-task)

For a Config override, declare a compatible `config-core` version directly. Use a strict version constraint if an exact pin is required. Inspect the selected version with `dependencyInsight --dependency config-core --configuration runtimeClasspath`.

### Maven hosts

Declare Ghe at compile scope and Paper API at provided scope.

#### Override Config when needed

Ghe declares the version it tests against. The reference checkout uses Config 2.0.1. A host that only uses Config transitively can pin its chosen compatible version in the host POM. This example uses the checkout version as a starting point.

```xml
<properties>
    <config.version>2.0.1</config.version>
</properties>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>io.github.fishingnetstudios.config</groupId>
            <artifactId>config-core</artifactId>
            <version>${config.version}</version>
        </dependency>
    </dependencies>
</dependencyManagement>
```

If host code imports Config annotations or classes, also declare `config-core` under the host's direct dependencies. The managed version applies there too. Align any additional Config modules the host uses. An exclusion is unnecessary for a routine version override.

Maven selects a version before Shade runs. Both host and Ghe then use the selected Config classes, including the same annotation types during schema scanning. Relocating a private copy inside Ghe at publication time would prevent the host's override from reaching that copy. Verify binary compatibility and mapping behavior when overriding. See [Maven dependency management](https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism.html).

#### Shade the host JAR

Run Maven Shade once in the host's `package` phase. Place this plugin under the host POM’s `build/plugins`. This example assumes a proposed Ghe package of `io.github.fishingnetstudios.ghe` and an example host package of `example.warps`. Adjust the patterns to the final package names.

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-shade-plugin</artifactId>
    <version>3.6.2</version>
    <executions>
        <execution>
            <phase>package</phase>
            <goals>
                <goal>shade</goal>
            </goals>
            <configuration>
                <relocations>
                    <relocation>
                        <pattern>io.github.fishingnetstudios.ghe</pattern>
                        <shadedPattern>example.warps.lib.ghe</shadedPattern>
                    </relocation>
                    <relocation>
                        <pattern>io.github.fishingnetstudios.config</pattern>
                        <shadedPattern>example.warps.lib.config</shadedPattern>
                    </relocation>
                    <relocation>
                        <pattern>org.jetbrains.annotations</pattern>
                        <shadedPattern>example.warps.lib.annotations</shadedPattern>
                    </relocation>
                </relocations>
            </configuration>
        </execution>
    </executions>
</plugin>
```

Relocation is a host policy. The example relocates all three packages and keeps those types private to the plugin. Leave minimization disabled so reflective schema discovery continues to work. Use stable host-owned names for persisted keys, independent of relocated Java class names. See [Maven Shade relocation](https://maven.apache.org/plugins/maven-shade-plugin/examples/class-relocation.html).

Paper isolates plugins by default. A declared plugin dependency can permit classpath access through `join-classpath`. That setting controls visibility between plugins. It does not select versions or rewrite classes inside the host JAR. An embedded Ghe needs neither a plugin dependency entry nor a runtime `PluginLoader` for these libraries. See [Paper plugin classloading and loaders](https://docs.papermc.io/paper/dev/getting-started/paper-plugins/).

## Connect the host lifecycle

If you only use configuration, translations or templates, skip service registration entirely. Your plugin controls loading and publication. There is no global Ghe startup call.

1. **Bootstrap only when needed.** Use bootstrap-safe APIs for early registration. Register the `LifecycleEvents.COMMANDS` handler once, in either bootstrap or enable. Warps uses enable.
2. **Enable.** Bind any menu actions before validation. Start loading and keep a retry command available. Gameplay commands should read the active snapshot when invoked and remain unavailable until the first successful load.
3. **Activate features explicitly.** If using menus, start one menu service for your plugin after validation succeeds. It registers inventory listeners for all menus. Reuse it across reloads.
4. **Disable.** Invalidate pending work first. Close each service you started, even after partial startup. Repeated close is safe and releases only that service's listeners, tasks and sessions.

See [Paper 1.21.4 lifecycle events](https://jd.papermc.io/paper/1.21.4/io/papermc/paper/plugin/lifecycle/event/types/LifecycleEvents.html).

## Load and publish a snapshot

Choose the files, Config factory and scheduling context in your plugin. Ghe provides synchronous operations and asynchronous helpers for configuration and translations. Keep blocking file reads off the tick thread. For startup and reload, use the asynchronous path when checks need to run on different owners.

1. Assign the request a new ID. Load settings, catalogs and any menu definitions as one candidate. Keep the current snapshot available during reload.
2. Attach a completion handler immediately. Ghe checks detached data on a worker and dispatches required Paper checks to their owners before reporting success. Never block the tick thread with `join()` or `get()`.
3. Return to the host's owner. Discard the result if the host stopped or a newer request started. On success, swap the whole snapshot in one operation. Check changing conditions such as destination world availability when the player acts.
4. On failure, log the diagnostic once with its file, path and cause. Use the key and named arguments with the operator locale. Ghe supplies bundled English if your translations cannot load. Keep dependent features inactive on first failure and retain the working snapshot on reload.

For example, an unknown enchantment in the initial Warps configuration fails validation before a player opens the menu. Fix the key and retry. If reload A starts, reload B starts and fails, then A succeeds, keep the snapshot from before A. A is stale even though B failed.

## Choose configuration property names

The examples use kebab-case. Select it with `useNamingPolicy(NamingPolicy.KEBAB_CASE)` on the host's Config 2.x factory builder. Use the same factory for host and nested Ghe schemas. For example, `SpawnRuleConfig.minBlockLight` maps to `min-block-light`. Config's default policy preserves `minBlockLight`. Match bundled YAML defaults to the policy you choose.

## Localize host messages

Keep gameplay messages separate from Ghe diagnostics. Choose `Translations<T>` with a typed Config model for known fields or a dictionary for dynamic keys. Neither requires global registration. Supply a complete default catalog and optional overrides. These proposed Warps files illustrate both approaches.

| Property | Default | `vi` | `vi-VN` | Result for `vi-VN` |
| --- | --- | --- | --- | --- |
| `travel.arrived` | Arrived | Đã đến | Đã tới | Đã tới |
| `travel.no-access` | Access denied | Không có quyền | omitted | Không có quyền |
| `travel.unavailable` | World unavailable | omitted | omitted | World unavailable |

With a typed model, `travel.no-access` maps to `travel.noAccess` under the kebab-case policy. With a nested dictionary, look up `travel` and then the literal key `no-access`. Both inherit the same Vietnamese message. Removing a local override restores inheritance on the next load.

Nested sections merge before Config mapping. Lists replace inherited lists in full. A valid empty string stays empty. A malformed override fails the load. Ghe leaves the source files unchanged.

Select the recipient's locale, then render the chosen message with `TextTemplate` as plain text or an Adventure component. Pass player input as literal text. Keep diagnostic logging independent of the player's locale.

## Walk through a Warps menu

Menus ship in 0.1. Implementation is temporarily deferred for a separate design. This walkthrough illustrates the intended integration.

Put destinations in `warps.yml` and the menu in `menus/warps.yml`. Copy defaults only when the file is missing. In the proposed menu format, the middle symbol selects the compass and `spawn` names the host callback.

```yaml
title: "<gold>Warps</gold>"
layout:
  - "........."
  - "....S...."
  - "........."
components:
  S:
    item:
      material: minecraft:compass
      name: "<green>Spawn</green>"
      lore:
        - "<gray>Cooldown: <cooldown></gray>"
    action: spawn
```

- **Render for the viewer.** Provide `cooldown` as a plain-text MiniMessage placeholder with `Placeholder.unparsed`. Use `Placeholder.component` for styled values. Build fresh items for each session. Use stable host-owned persistent keys for item identity.
- **Handle the click.** Bind `spawn` to Java logic that checks permission and cooldown. Resolve the configured world when needed. Report an unavailable destination to the player. Defer changes to the open inventory until the next tick on the player's scheduler and check the session again.
- **Handle the result.** Call `teleportAsync` on the player's owner. Avoid blocking the tick thread. Before sending feedback, regain player ownership and confirm the host, player and request are still current. Handle unsuccessful and exceptional results, retirement and rejected scheduling.
- **Test a bad edit.** Change `spawn` to `spwan` and reload. Expect an error at `menus/warps.yml → components.S.action` and a working previous menu. Restore the binding, reload and reopen the menu.

## Check the packaged plugin

For Gradle, run `dependencies --configuration runtimeClasspath` and `shadowJar` through the wrapper. For Maven, run `mvn dependency:tree` and `mvn clean package`. Inspect the shaded JAR with `jar tf` and the actual artifact path. Check for one selected Config version, the relocated packages and the host descriptor. Exclude Paper, Adventure and Guava from the bundle.

Load the host alone on Paper 1.21.4 with Java 21. Exercise a host-defined annotated schema, especially after overriding Config. Verify two viewers can use different cooldowns, a failed reload preserves the old menu, and disabling the plugin discards pending work.

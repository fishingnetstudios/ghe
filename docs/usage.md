# Using Ghe in a Paper plugin

This guide follows the [current design](design.md). Ghe builds with Gradle Kotlin DSL and publishes Maven-compatible artifacts as `io.github.fishingnetstudios.ghe:ghe:0.1.2-SNAPSHOT`.

The **host plugin** is your Paper plugin. It owns `paper-plugin.yml`, the plugin entry point and all gameplay decisions. Choose either a shared installation or an embedded copy per host.

## Compare Minecraft releases

Hosts can use `io.github.fishingnetstudios.ghe.version.MinecraftVersion` without starting a Ghe service.

```java
MinecraftVersion current = MinecraftVersion.current();
boolean meetsMinimum = current.isAtLeast(new MinecraftVersion(1, 21, 7));
```

Call `current()` after Bukkit initializes the server, for example in `onEnable()`. Use `MinecraftVersion.parse("1.21.7")` for a specific release, including in tests without a running server.

Versions compare numerically, so `1.21.10` follows `1.21.7` and `26.3` equals `26.3.0`. Build suffixes and malformed versions throw `IllegalArgumentException`. For Dialog availability, check `interactions.dialogs().supported()` because the adapter must also load successfully.

## Use standalone Ghe

Install `ghe-<version>-plugin.jar` once in the server's `plugins/` directory. It declares Ghe through `plugin.yml` and supplies Ghe and Config in their original packages. The ordinary Maven library remains available for compilation and embedding.

Using the repositories below, change your Gradle dependency to `compileOnly("io.github.fishingnetstudios.ghe:ghe:0.1.2-SNAPSHOT")` or use Maven scope `provided`. Compile against the installed release. Remove Ghe and Config from your shading and relocation rules, including direct runtime dependencies. Declare a required server dependency in the host's `paper-plugin.yml`.

```yaml
dependencies:
  server:
    Ghe:
      load: BEFORE
      required: true
      join-classpath: true
```

For a host with `plugin.yml`, use `depend: [Ghe]`. Enable the host after Ghe. Keep shared API access out of Paper bootstrap. Pass your own plugin instance to services, close them on disable and keep your own Config factory, adapters, naming policy, snapshots and catalogs. A private Config copy cannot supply the same Java types to Ghe. Use embedded mode if your host needs to select its own compatible Config version.

### Multiple hosts

Suppose A embeds Ghe and B and C depend on the standalone plugin. B and C share classes and coordinate the following operations.

- When B owns a player's interaction stack, a competing root from C receives `STACK_OCCUPIED`. C can retry after B releases the stack. Calling `end` in C cannot close B's interaction.
- The first query to reserve a connection and reply key wins. An unbound query may use a different carrier. A cross-host conflict completes the competing future exceptionally with `IllegalStateException`. After a sent request times out, is cancelled or loses its host, Ghe discards a matching late reply before reusing the key. Disconnect also clears the reservation.

A remains independent. An embedded copy or unrelated plugin can still consume chat or receive indistinguishable proxy replies. Avoid overlapping these operations across independent installations.

### Build both distributions

Run `./gradlew build publishAllPublicationsToLocalTestRepository` followed by `./gradlew -p examples/warps build`. Use `pluginJar` for the provider, `shadowJar` for embedded Warps and `standaloneJar` for the dependent host. The two Warps JARs share compiled host classes. Only the embedded JAR includes relocated dependencies. See [installation](../README.md#download-warps).

The Gradle and Maven shading examples below apply to embedded hosts.

## Open a menu or a nested prompt

See the [Warps walkthrough](#walk-through-a-warps-menu) and [layouts](../examples/warps/src/main/resources/menus/warps.yml).

Create one `InteractionService` per enabled host on the main thread. Call `invalidate()` after a successful replacement, keep existing sessions on a rejected reload and call `close()` on disable. Each player has an independent stack. A flow creates a fresh session on every invocation. A child returns one typed result. The parent can resume, replace its session, push another step or finish. Ending a stack discards continuations. No session survives disconnect or restart.

```java
Menu<String> editor = Menu.<String>builder(Component.text("Warps"), "..D...D..")
        .button('D', new ItemStack(Material.NAME_TAG), "warps:name")
        .action("warps:name", click -> Menu.Decision.go(Transition.push(names, "", true,
                result -> switch (result) {
                    case InvocationResult.Success<String>(String name) -> Transition.complete(name);
                    case InvocationResult.Cancelled<String> ignored -> Transition.resume();
                    case InvocationResult.Interrupted<String>(InterruptionReason reason) -> Transition.interrupt(reason);
                }))).build();
interactions.open(player, editor.flow(), player.getUniqueId(), result -> handle(player, result));
```

For a change within one screen, update the affected background or region and return `Menu.Decision.stay()`. Warps uses `session.refreshFromStart("warps:entries")` for a new lazy query and `refresh` to retry the current page. Use a nested menu for a separate choice. Bind Back to `ghe:close` and return `Transition.resume()` from the parent continuation. This lets Ghe switch inventories directly. Escape closes the screen on the client, so the pointer may recenter when the parent returns.

For a Config 2 host, replace the builder and button with `selection.<String>builder()` from `MenuConfig`. Bind host behaviors in Java. The menu and each symbol can have independent typed metadata using the same scalar and array fields as item persistent data. Use `click.metadata().get(key, String.class)` for an optional string. Only the host decides what a setting means. Bind actions and regions before calling `build()`. Slots run first, then matching actions, then the menu handler. Only `pass()` continues dispatch. `stay()` vetoes movement and navigation. `transfer()` still enforces the slot rules. Built-ins are `ghe:close`, `ghe:interrupt`, `ghe:previous-page` and `ghe:next-page`. Recheck permissions at the point of use.

### Collect text

Bind `naming.render().bind(interactions, "/warps reply")` for a `Flow<String, String>`. The input is initial text. Register the route with a word argument for the eight-character Base64URL token and a greedy text argument. Forward them to `interactions.reply(player, token, text)`.

Binding selects the first supported entry in `mediums`. Ghe skips command input when the route, two spaces, token and full `max-length` exceed the [256-unit client limit](v0.1/interaction.md#71-suggested-command). The Warps route leaves 234 UTF-16 units for text. Binding fails if no choice fits. A failed submission never opens a fallback automatically.

```yaml
mediums: [sign, command]
sign:
  lines: ["", "", "^ Enter two lines"]
  capture-input-until-index: 1
  messages: ["Type your answer on the first two lines."]
command:
  messages:
    - "Choose a name."
    - "<green><reply>Click here</reply> to enter it."
```

Import menu types from `io.github.fishingnetstudios.ghe.interaction.menu`, `Medium` from `io.github.fishingnetstudios.ghe.interaction` and prompt types from `io.github.fishingnetstudios.ghe.interaction.text`. Each `TextPrompt` describes one way to collect text. In Java, [combine prompts in a selector](v0.1/interaction.md#4-choosing-a-medium). With YAML, `TextPromptConfig.render()` creates the `TextPromptSelector` for you. Only text input methods are valid in `mediums`.

Put MiniMessage instructions under the matching method in `sign.messages`, `book.messages`, `chat.messages` and `command.messages`. Only the active method sends its list. Sign messages appear in chat, separate from the editor's `sign.lines`. Use `[]` to suppress instructions for a method.

If you configure only `chat.messages`, chat, book and command prompts share that list. Setting any of the other three message lists, even to `[]`, switches to separate instructions. Put clickable command links in `command.messages` so they appear when the player can use them.

In command mode only the words inside `<reply>` suggest the current command if any entry uses the tag. Without it Ghe makes each line clickable, preserving explicit click events. Clicking fills the chat box with the route, a single-use token and any initial text. The player edits the text and presses Enter. Other players and previous openings cannot reuse the token. Java callers can mark a span with `Component.text("Click here").clickEvent(TextPrompt.REPLY)`. The tag has no reply action in sign, ordinary chat or book instructions.

Sign input starts at index 0. The last included index defaults to 0 and must be less than `max(1, lines.size())`. Omitted lines, `[]` and `[""]` all give a blank first line. Supply at most four lines. Each configured line from index 0 through the last captured index must be exactly `""` (`Component.empty()` in Java). Put instructions after the input lines. Spaces and formatting tags count as content. Selected lines are joined with newlines, including blank lines, before length validation. Use `captureInputUntilIndex` with Config's default naming policy.

| Entry | Behavior |
| --- | --- |
| `dialog` | One text field with submit and cancel on Paper 1.21.7+. Omit `dialog.timeout-ticks` for unlimited time. Use `mediums: [dialog, sign, command]` to choose an available alternative at binding. See [multi-field forms](v0.1/interaction.md#41-dialogs). |
| `sign` | Virtual front-side sign where supported. On 1.21.4 a host can supply a reserved nearby placed sign as the third bind argument. That sign supplies its own lines. Escape and screen replacement can submit changes too. |
| `command` | Click the suggested command and submit. Commands may be logged. |
| `chat` | Uses the command route unless `chat.ordinary` is true. Ordinary messages may be broadcast by other plugins or after timeout. Avoid sensitive input. |
| `book` | Requires a free hotbar slot. Select and open the tagged writable book manually. Editing returns plain pages joined by newlines. |

The existing Ghe dependency includes the Dialog adapter. Relocate the entire Ghe package together. If you use Shadow minimization, exclude Ghe from minimization with `minimize { exclude(dependency("io.github.fishingnetstudios.ghe:ghe:.*")) }`. The loader finds `interaction.dialog.internal.PaperDialogs` by name, so a minimizer can otherwise remove it.

Timeout is an interruption. Paper cannot detect every client screen replacement. Treat all input as untrusted and confirm consequential operations separately. [Menu confirmation example](v0.1/interaction.md#81-yes-or-no-confirmation)

### Manage contents and pages

Declare `editable: {place: true, take: true, limit: 1}` for a real foreground over a display-only item. Optional `materials` restricts placement. A background never pays out. Use `deposit` for an earned result, or show a background preview until the host consumes inputs with `collect`. A successful collect transfers ownership to the caller. Use `transactions` for veto, completion and rejection callbacks. Left, right and shift-click support foreground transfers. Drags into the menu, double-click collection and number-key swaps into top slots are blocked. A shift deposit targets one eligible slot per click.

Pass true to `Transition.push` to retain deposits or false to return them on suspension. During suspension use `update(address, expected, renamed)` to replace a retained item of the same type and quantity. Closing recovers visible and hidden deposits. Configure `recovery` to claim removed entries or inventory overflow. Return true only after accepting the whole supplied stack. Unclaimed overflow drops at the player. Exceptions are logged as uncertain delivery and require host reconciliation.

Assign the same `region` key to its content symbols and set `target` on protected navigation buttons. Register that key with `builder.region`. Repeated slots determine page capacity. `Region.eager(true, provider)` uses stable keys and supports `edit` and `filter`. False selects absolute positions. `Region.lazy(true, 200, provider)` accepts a page future and times out after 200 ticks. Return detached data and defer item creation to the entry renderer. For permanent lazy removal, pass a saved region address to `removeEntry`, or pass the region ID and an integer position or exact string key. See [logical addresses and recovery order](v0.1/interaction.md#86-logical-slots-and-independent-regions). Page requests freeze their region and animate its controls. A failed request restores the previous page or leaves an initially empty region. Use `refresh` to retry.

## Set up the build

Target Java 21 without preview features. Compile against `io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT` to check the minimum API. Use Paper's Adventure, MiniMessage and Guava classes. Set the host descriptor's `api-version` to `'1.21.4'` when targeting this baseline.

Config's documented GitHub Packages repository requires read credentials in the build environment. Bundling at build time keeps Maven credentials and dependency downloads off the game server. See [Config setup](https://github.com/fishingnetstudios/config#readme).

### Gradle hosts

Declare Ghe as `implementation` and Paper API as `compileOnly`. The Warps build uses `com.gradleup.shadow` for packaging and `xyz.jpenilla.run-paper` for development.

```kotlin
dependencies {
    implementation("io.github.fishingnetstudios.ghe:ghe:0.1.2-SNAPSHOT")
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

Choose relocation destinations under your host package. Shadow bundles the runtime classpath. Run-Task picks up the shaded JAR for `runServer`. [Shadow dependencies](https://gradleup.com/shadow/configuration/dependencies/) · [Run-Task](https://github.com/jpenilla/run-task)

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

## Build and run the Warps example

Use a JDK supported by the Gradle wrapper and the selected Paper server. JDK 25 alone can build Ghe and Warps and run both servers. Both builds compile with `--release 21` to keep the Java API and bytecode compatible with Java 21.

Each task uses the Gradle JVM's Java version when it meets the minimum. Otherwise Gradle looks for the minimum version as a separate toolchain. Set `JAVA_HOME` or the IDE's Gradle JVM to select a newer installed JDK. Check the daemon JVM with `.\gradlew.bat --version`.

Set `GITHUB_ACTOR` and `GITHUB_TOKEN` for GitHub Packages, or install Config 2.0.1 into Maven Local from its matching source. Gradle also accepts the user properties `gpr.user` and `gpr.key`.

From the Ghe root, publish the library before the first run and after changing Ghe. The independent Warps build reads this artifact from `build/repo`.

```powershell
.\gradlew.bat test publishAllPublicationsToLocalTestRepository
```

Choose one command from the table. Each task builds the shaded Warps JAR and starts Paper with its own working directory. On macOS or Linux, replace `.\gradlew.bat` with `./gradlew`.

| Paper | Server JDK | PowerShell command from the Ghe root | Server directory |
| --- | --- | --- | --- |
| 1.21.4 | 21+ | `.\gradlew.bat -p examples/warps runServer` | `examples/warps/run-1.21.4` |
| 26.3 build 277 | 25+ | `.\gradlew.bat -p examples/warps runPaper26` | `examples/warps/run-26.3` |

### Start Paper 1.21.4 from a PowerShell prompt in `examples/warps/run-26.3`

If the 26.3 server is running, enter `stop` in its console and wait for shutdown before reusing its port. From that directory, run

```powershell
..\..\..\gradlew.bat -p .. runServer
```

The wrapper is three levels up. `-p ..` selects the Warps build. The [runServer task](../examples/warps/build.gradle.kts) always uses the sibling `run-1.21.4` directory for its worlds, plugins, configuration and logs. Keep the two directories separate to avoid opening a newer world with an older server.

On first startup, review the EULA linked in the selected server's `eula.txt`. If you agree, set `eula=true` there and rerun the command. Check `logs/latest.log` in that server directory for the Java and Paper versions, then connect with a matching client to `localhost` on the port in `server.properties`.

### Check the exact compatibility targets

For release verification, install JDKs 21 and 25 and pass `-PexactJava` to each build. This selects JDK 21 for compilation, tests and Paper 1.21.4, and JDK 25 for Paper 26.3. From the Ghe root, stop each server before starting the next.

```powershell
.\gradlew.bat -PexactJava test publishAllPublicationsToLocalTestRepository
.\gradlew.bat -p examples/warps -PexactJava runServer
.\gradlew.bat -p examples/warps -PexactJava runPaper26
```

If Gradle cannot discover the installations, append `"-Porg.gradle.java.installations.paths=C:\path\to\jdk-21,C:\path\to\jdk-25"` to each command using the actual JDK directories containing `bin\javac.exe`.

### Try Warps in game

Use `/warps` to list configured destinations, `/warps spawn` to travel and `/warps reload` to reload settings and translations. Set the destination world and coordinates in the generated `plugins/Warps/warps.yml` for your test world. Icons are display-only. The console reports load errors with their YAML paths. A failed edit leaves the previous settings active.

## Connect the host lifecycle

If you only use configuration, translations or templates, skip service registration entirely. Your plugin controls loading and publication. There is no global Ghe startup call.

1. **Bootstrap only when needed.** Use bootstrap-safe APIs for early registration. Register the `LifecycleEvents.COMMANDS` handler once, in either bootstrap or enable. Warps registers a Brigadier command tree with Paper's `Commands` registrar during enable.
2. **Enable.** Bind any menu actions before validation. Start loading and keep a retry command available. Gameplay commands should read the active snapshot when invoked and remain unavailable until the first successful load.
3. **Activate features explicitly.** For menus and text prompts, start one `InteractionService` per plugin after validation succeeds. It registers the listeners for all interactions. Reuse it across reloads.
4. **Disable.** Invalidate pending work first. Close each service you started, even after partial startup. Repeated close is safe and releases only that service's listeners, tasks and sessions.

See [Paper 1.21.4 lifecycle events](https://jd.papermc.io/paper/1.21.4/io/papermc/paper/plugin/lifecycle/event/types/LifecycleEvents.html).

## Load and publish a snapshot

Warps uses a `Snapshot` record to publish its validated warp settings and translations together. Choose the files, Config factory and scheduling context in your plugin. Ghe provides synchronous operations and asynchronous helpers for configuration and translations. Keep blocking file reads off the tick thread. For startup and reload, use the asynchronous path when checks need to run on different owners.

1. Assign the request a new ID. Load settings, catalogs and any menu definitions as one candidate. Keep the current snapshot available during reload.
2. Attach a completion handler immediately. Ghe checks detached data on a worker and dispatches required Paper checks to their owners before reporting success. Never block the tick thread with `join()` or `get()`.
3. Return to the host's owner. Discard the result if the host stopped or a newer request started. On success, swap the whole snapshot in one operation. Check changing conditions such as destination world availability when the player acts.
4. On failure, log the diagnostic once with its file, path and cause. Use `Diagnostics.format(failure, operatorLocale)` for Ghe's bundled diagnostic translations. Unsupported locales use English. Keep dependent features inactive on first failure and retain the working snapshot on reload.

For example, an unknown enchantment in the initial Warps configuration fails validation before players can travel. Fix the key and retry. If reload A starts, reload B starts and fails, then A succeeds, keep the snapshot from before A. A is stale even though B failed.

## Choose configuration property names

The examples use kebab-case. Select it with `useNamingPolicy(NamingPolicy.KEBAB_CASE)` on the host's Config 2.x factory builder. Use the same factory for host and nested Ghe schemas. For example, `SpawnRuleConfig.minBlockLight` maps to `min-block-light`. Config's default policy preserves `minBlockLight`. Match bundled YAML defaults to the policy you choose.

### Use named Paper constants

`GheAdapters.register` accepts constant names like enum values. For example, `slot-group: ' MainHand '` selects `EquipmentSlotGroup.MAINHAND` and writes `mainhand`. Omitting the field or supplying YAML null selects `ANY`. Unknown names, quoted empty strings and non-string values fail during conversion at the supplied path. The available names come from the running server, so `saddle` fails on Paper 1.21.4 and works on 26.3.

The defaults cover `EquipmentSlotGroup`, `DatapackSource` and, when present, `BedRuleResult` and `FallLocationType`. To adapt another closed set of shared constants, call `GheAdapters.registerConstants(builder, TravelMode.class)` during owner-thread setup before building the factory. Registration initializes the type and indexes its public static final fields of exactly that type. Each value must be a distinct singleton. Use namespaced keys for registry entries. See the [Paper constant inventory](v0.1/paper-constants.md) for the selection criteria.

## Configure a Warps icon

Copy the value of any entry from [the portable item examples](../examples/warps/items.yml) into `warps.<name>.icon` in `warps.yml`. The example file is a catalog for copying, not a second settings file. Open the [typed item reference](v0.1/design.md#item-metadata-and-player-references) for the complete list of sections.

This pickaxe spends four durability points at creation and then takes no damage from mining. The first matching speed rule wins. The tag name excludes the leading hash.

```yaml
icon:
  material: minecraft:diamond_pickaxe
  name: '<gold><warp></gold>'
  meta:
    durability:
      damage: 4
      max-damage: 2200
    repair:
      cost: 2
    tool:
      default-mining-speed: 2
      damage-per-block: 0
      rules:
        - blocks: [minecraft:stone]
          speed: 8
          correct-for-drops: true
        - tag: minecraft:mineable/pickaxe
          speed: 4
```

A bundle can hold another complete item definition. Placeholders work inside the nested book. Use plain strings for unsigned `writable-book` pages and MiniMessage for signed `written-book` pages.

```yaml
icon:
  material: minecraft:bundle
  meta:
    bundle:
      items:
        - material: minecraft:written_book
          meta:
            written-book:
              title: Atlas
              author: Explorer
              generation: original
              pages: ['<green>Welcome to <warp></green>']
```

A skull profile uses a UUID. To supply a skin, add a Base64 `textures` property and its optional `signature` under `profile`. Ghe does not fetch the skin. A host that needs a live player must resolve the UUID when needed and handle an offline or unknown player.

```yaml
icon:
  material: minecraft:player_head
  meta:
    skull:
      profile:
        uuid: '123e4567-e89b-12d3-a456-426614174000'
        name: Explorer
      note-block-sound: minecraft:entity.fox.ambient
```

### Additional typed fields

This sword resists fire as a dropped item and grants luck in the main hand. Each attribute has a list of keyed modifiers. Use a unique modifier key for each entry on that attribute.

```yaml
icon:
  material: minecraft:iron_sword
  meta:
    enchantable: 15
    damage-resistant: minecraft:is_fire
    item-flags: [hide_attributes]
    attribute-modifiers:
      minecraft:luck:
        - key: warps:bonus
          amount: 2
          operation: add_number
          slot-group: mainhand
    persistent-data:
      warps:destination: {string: spawn}
      warps:visited: {boolean-value: false}
```

Use one value type per persistent key. The host still owns its runtime item tags. To configure Adventure mode, use `can-break: [{tag: minecraft:logs}]` or `can-place-on: [{blocks: [minecraft:stone]}]`. Each predicate selects either a block list or a tag. Write tags without a leading hash.

A filtered book needs one alternative per original page. The title and pages remain paired with their original text on the rendered stack.

```yaml
icon:
  material: minecraft:written_book
  meta:
    written-book:
      title: Atlas
      filtered-title: Routes
      author: Explorer
      pages: ['<gold>Route to <warp>']
      filtered-pages: ['Welcome']
      resolved: true
```

### Version-specific settings

See the [field-by-field audit](v0.1/item-schema-audit.md) and [26.3 examples](../examples/warps/items-26.3.yml) for damage type lists, individual modifier displays, component visibility, creative mining and skin patches.

Each item field lists its [minimum supported Paper version](v0.1/item-schema-audit.md#minimum-supported-paper-versions). For example, `equippable.equip-on-interact` requires Paper 1.21.5, while `equippable.shearable` and `equippable.shearing-sound` require Paper 26.1.1. Omit unsupported settings even when the intended value is `false`. Paper 26.3 removed `map.color`.

### Additional native components

Use `components` when you need an extra native value. For example, add the following next to `meta` to set a custom data entry.

```yaml
components:
  minecraft:custom_data: '{destination:"spawn"}'
```

Quote each native value as a YAML string containing the part after `=` in a Minecraft `/give` component assignment. For instance, use `minecraft:repair_cost: '3'` for a number or `minecraft:glider: '{}'` for a marker. To remove a sword's default tool behavior, use `minecraft:tool: '@remove'`. Use `'@reset'` to restore the material default. A fresh render also restores omitted settings. Each component has one writer, so choose either `meta.glint` or `minecraft:enchantment_glint_override`.

Use the syntax of the server running the plugin. Minecraft can change native formats and ignore unknown fields within a native value. For equipment, prefer `meta.equippable` and omit `shearable` on 1.21.4. On 26.3, `shearable: false` explicitly disables shearing. See the [item schema and component families](v0.1/design.md#item-metadata-and-player-references).

Load the original YAML on every reload. Config 2.0.1's default normalizer omits scalar zero and false values, so writing its normalized dictionary over the source can lose explicit overrides.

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

Ghe maintains its diagnostic translations in `DiagnosticMessages.java`. To contribute a locale, add a catalog in record component order and preserve each English template's named placeholders. Hosts choose the operator locale when calling `Diagnostics.format`.

## Walk through a Warps menu

Open `/warps` to search destinations. Select a warp to preview its sound and optional particles. Back preserves the page and filter. Teleport uses the same cooldown as `/warps <name>`.

1. With `warps.create`, choose Create and enter a name. Sign, writable book, ordinary chat and suggested command are bound independently. Disabled options explain what is missing.
2. Choose a material or place an item in the hopper slot and click Use item. Shift-click works too. Ghe returns the deposit when you leave. The copy is for display only.
3. Combine a sound category with search. Right-click a sound or particle to preview it privately. Left-click selects it. Skip uses defaults from `settings.yml`.
4. Review the draft. It starts at your location when creation began. Set destination here captures a fresh position. Confirm Save and wait for success. Warp Details checks `warps.edit` and `warps.delete` independently.
5. Use `/warps reload` with `warps.reload`. A failed reload keeps the active snapshot. Success closes existing sessions.

### Save and restore

The host processes saves in submission order. The last successful save replaces the entire edited warp, even when another manager changed a different field. Other entries retain their values. SnakeYAML rewrites `warps.yml`, so comments and formatting can change. Reload manual file changes before saving in game.

Call `ItemStackCodec.capture(stack)` on the server owner for detached YAML values accepted by `ItemStackConfig`. Structured icons can contain material, amount, name, lore, enchantments and portable component assignments. Nested stacks and version-dependent data need Paper migration. For those items, or when reconstruction loses data, the sole field is `serialized`, a Base64 Paper snapshot. Mixed representations and invalid data fail validation. Test upgrades on a copy before migrating a server.

### Find the code

- [WarpMenus](../examples/warps/src/main/java/example/warps/interaction/menu/WarpMenus.java) binds both list layouts. [Pickers](../examples/warps/src/main/java/example/warps/interaction/picker/Pickers.java) shows eager material and particle regions, lazy sound pages and editable slot recovery.
- [WarpEditor](../examples/warps/src/main/java/example/warps/interaction/editor/WarpEditor.java) chains typed child results. [WarpData](../examples/warps/src/main/java/example/warps/storage/WarpData.java) stages, validates and replaces saved data.
- Edit `menus/warps.yml` for list layouts and prompts, `menus/labels.yml` for labels and `messages.yml` for travel templates. Partial Vietnamese catalogs inherit defaults.

## Check the packaged plugin

For Gradle, run `dependencies --configuration runtimeClasspath` and `shadowJar` through the wrapper. For Maven, run `mvn dependency:tree` and `mvn clean package`. Inspect the shaded JAR with `jar tf` and the actual artifact path. Check for one selected Config version, the relocated packages and the host descriptor. Exclude Paper, Adventure and Guava from the bundle.

Load the host alone on Paper 1.21.4 with Java 21. Exercise a host-defined annotated schema, especially after overriding Config. Verify two viewers can use different cooldowns, a failed reload preserves the old menu, and disabling the plugin discards pending work.

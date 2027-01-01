# Ghe design

**Status** — Proposed 0.1 baseline for Java 21 without preview features and modern Paper plugins starting at 1.21.4.

Ghe lets a plugin author bind Java behavior to administrator-editable configuration. In the Warps example, an administrator can move a menu button or change a destination in YAML. The plugin author decides who can travel, when a cooldown applies and how to handle a failed teleport.

**Delivery order.** The first pass covers project scaffolding, configuration, i18n and feature lifecycle hooks. Menus ship in 0.1. Their implementation is temporarily deferred until a separate design covers the builder, inventory events and viewer sessions.

## Terminology

| Term | Meaning |
| --- | --- |
| Host plugin (host) | The Paper plugin that embeds Ghe and owns its entry point, descriptor, lifecycle and game rules. |
| Service | A host-scoped object that owns resources such as tasks, listeners or sessions. The host controls its lifetime. |
| Definition | Configured data used to create a runtime value. One item definition can produce many independent stacks. |
| Catalog | A set of localized values for one purpose, such as Ghe diagnostics or host gameplay messages. |
| Configuration snapshot | The validated settings, catalogs and optional menu definitions the host publishes together. Warps names its private record `ConfigSnapshot`. |
| Generation | An identifier for a snapshot or session lifetime. Deferred work uses it to detect stale results. |
| Session | One viewer's open menu, including its inventory, state and action bindings. |
| Owner | The execution context authorized to access particular live state, such as a player's entity scheduler. |

## Architecture

### Project structure

Build a single Java library with the Gradle Wrapper and Kotlin DSL. The independent Warps build resolves Ghe through a Maven repository so it exercises the same published metadata as a consumer.

```text
ghe/
├── settings.gradle.kts
├── build.gradle.kts                Java library and Maven publication
├── gradle/wrapper/
├── gradlew
├── gradlew.bat
├── README.md
├── DESIGN.md                       Documentation index
├── AGENTS.md
├── CONTRIBUTING.md
├── docs/
│   ├── design.md                   Current design
│   ├── usage.md                    Current host guide
│   └── v0.1/design.md              First baseline
├── src/
│   ├── main/java/<base-package>/ghe/
│   │   ├── config/                 YAML bridge, validation and reload
│   │   │   ├── adapter/            Config adapters for Paper value types
│   │   │   ├── model/              LocationConfig, ItemStackConfig, SoundConfig
│   │   │   │   └── item/           Item metadata and data component schemas
│   │   │   └── internal/           Candidate loading and validation
│   │   ├── i18n/                   Translations<T>, catalog merging and diagnostics
│   │   ├── text/                   MiniMessage templates and placeholders
│   │   ├── item/                   Item creation and typed persistent tags
│   │   └── menu/                   MenuConfig, actions and viewer sessions
│   │       └── internal/           Inventory holder and event routing
│   └── test/
│       ├── java/                   Tests mirroring the main packages
│       └── resources/              Valid and invalid YAML fixtures
└── examples/warps/
    ├── settings.gradle.kts         Independent host build
    ├── build.gradle.kts            Shadow and Paper development server tasks
    └── src/main/
        ├── java/                   Paper entry point and warp logic
        └── resources/
            ├── paper-plugin.yml
            ├── warps.yml
            └── menus/warps.yml
```

The tree describes the proposed build. Local research checkouts in `references/` stay outside it. The example owns the plugin descriptor. Host-side build configuration belongs in the usage guide.

### Gradle tooling

- **Library.** Apply `java-library` and `maven-publish`. Use a Java 21 toolchain with release 21. Publish the Java component with its plain JAR, Maven POM and Gradle module metadata. [Java Library](https://docs.gradle.org/current/userguide/java_library_plugin.html) · [Maven Publish](https://docs.gradle.org/current/userguide/publishing_maven.html)
- **Warps host.** Use the root wrapper with `-p examples/warps`. Apply `com.gradleup.shadow` to package runtime dependencies and `xyz.jpenilla.run-paper` to launch the shaded host from Gradle or the IDE. Use separate server directories and Java launchers for Paper 1.21.4 on Java 21 and Paper 26.3 on Java 25. [Paper project setup](https://docs.papermc.io/paper/dev/project-setup/) · [Run-Task](https://github.com/jpenilla/run-task)
- **API boundary.** Public Paper APIs cover the proposed features. Reserve `paperweight-userdev` for development that specifically requires server internals. [Paper userdev](https://docs.papermc.io/paper/dev/userdev/)

### Dependencies and embedding

| Dependency | Ghe Gradle build | Host plugin JAR |
| --- | --- | --- |
| Ghe | Published as an ordinary JAR | Embed with host-selected relocation |
| `io.github.fishingnetstudios.config:config-core` | `api`, Maven compile scope | Embed the resolved version |
| `org.jetbrains:annotations` | `api`, Maven compile scope | Embed with the host's private dependencies |
| `io.papermc.paper:paper-api` | `compileOnly` against `1.21.4-R0.1-SNAPSHOT` | Supplied by Paper, including Adventure and MiniMessage |
| Guava | Use the Paper-provided API | Supplied by Paper |

The library publishes ordinary Maven dependency metadata. The host chooses a compatible Config version before shading, so Ghe and host schemas share one set of annotation types. The host owns package relocation. Persisted keys belong to the host namespace and remain stable across package moves.

Keep text rendering, value conversion and item creation usable independently. The menu service composes these capabilities. Feature packages own their scheduling and cleanup. A host can use a configuration service without initializing menus.

### Hybrid compatibility strategy

Ghe publishes one Java 21 library. Core compiles against Paper 1.21.4. The internal `:dialog-paper` project compiles against Paper 1.21.7 and the compiled core classes. The published library and standalone plugin each include its output. The independently built Warps example exercises both deployment modes.

The [Dialog loader](interaction.md#41-dialogs) checks the Minecraft version before resolving the adapter relative to the relocated core package. The adapter calls Paper directly. Only explicit dismissal looks up Adventure close at runtime and can use the isolated clear packet when that method is absent.

| API difference | How Ghe handles it |
| --- | --- |
| Public API shared across supported releases | Call directly after checking for later removals or signature changes. |
| Enum constant or registry entry varies | Resolve by name or namespaced key on the running server. |
| New method, constructor or field | Resolve a public method handle for the exact signature or field access. |
| Entire class absent from 1.21.4 | Load by binary name with initialization disabled and resolve its required public members as a group. |
| Identical signature with different behavior | Document the verified boundary and compare numeric Minecraft version components across `1.21.x` and `26.x`, independently of Paper build numbers. |

The owning feature keeps its adapter internal. For reflective access, use `MethodHandles.publicLookup()` during service initialization. Cache the complete set of `MethodHandle` instances or an unavailable result for the service lifetime. Reloads and repeated renders reuse this result. Release the cache with the service. Keep optional classes out of eagerly loaded signatures, listeners and static initializers.

An expected missing class or member permits a documented equivalent fallback. If none exists, reject the requested feature before applying changes. Report unexpected access, linkage and invocation failures with the operation and server version. A failed invocation may already have changed state, so never replay it through another path.

## Behavioral contracts

### Host lifecycle

The host registers each resource-owning feature explicitly. Configuration, translation lookup and rendering require no Ghe entry point, listener or shutdown hook. Pass the host's scheduling context to asynchronous helpers. Keep Paper's lifecycle callbacks in the host and add a feature hook only when it has concrete work to perform.

For example, building a menu definition has no registration side effects. Once the first snapshot is ready, the host starts one menu service that registers inventory listeners for all its menus. Reloading definitions reuses the service. Closing it unregisters its listeners and ends its sessions without disturbing other host features.

| Host entry point | Responsibility |
| --- | --- |
| Optional `PluginBootstrap.bootstrap(context)` | Pass the context to any early registration helper. Use only bootstrap-safe APIs. Commands can be registered here if needed early. |
| `JavaPlugin.onEnable()` | Bind host actions, register the command lifecycle handler and start the initial load. Activate dependent services and listeners once the first snapshot passes validation. |
| Host reload command | Prepare and validate replacement settings and menus together. Publish them only after the whole set succeeds. |
| `JavaPlugin.onDisable()` | Close all initialized services, end viewer sessions, unregister owned listeners, cancel owned tasks and discard pending reload results. Repeated cleanup is safe. |

Paper 1.21.4 permits command registration in either bootstrap or enable. Pick one for each command. The host installs the lifecycle handler once and builds commands whenever Paper invokes it. Commands read the current settings at execution time. The example needs only the enable path. Reserve bootstrap helpers for concrete early-registration features such as tag or datapack discovery. See [Paper 1.21.4 lifecycle events](https://jd.papermc.io/paper/1.21.4/io/papermc/paper/plugin/lifecycle/event/types/LifecycleEvents.html) and [bootstrap constraints](https://jd.papermc.io/paper/1.21.4/io/papermc/paper/plugin/bootstrap/PluginBootstrap.html).

Every service tracks its own resources. Stop accepting work before cleanup, invalidate pending generations and release host references on close. Cleanup must tolerate partial startup and repeated calls. A service may share the host's scheduler identity with other features, so it cancels only tasks it owns.

### Execution and ownership

Keep short operations on their current owner. For delayed work or a change of execution context, schedule through Paper using the host plugin.

| Operation | Execution context |
| --- | --- |
| File I/O and substantial computation on detached data | Async scheduler |
| Host-wide publication independent of players and regions | Global region scheduler |
| Player state, inventory transitions and viewer updates | Entity scheduler following the viewer |
| Blocks or fixed world positions | Region scheduler owning the location |

Pass detached values across contexts. A record containing a live world or a mutable collection still carries that reference. Never wait for a future on a tick thread. A completion callback must establish ownership before touching live state. Recheck host lifetime, generation, identity, world and session as applicable. Handle rejected scheduling, retirement, cancellation and exceptions. Keep locks out of I/O, scheduler calls and callbacks. The 0.1 compatibility target is Paper. See [Paper scheduling guidance](https://docs.papermc.io/paper/dev/folia-support/).

### Validation and public APIs

Validate before mutation, scheduling and publication. Use Guava `Preconditions` for required references, argument constraints and lifecycle state. Check finite values, ranges, collection elements and relationships between fields. Include the file, property path and expected form in configuration errors.

Document public APIs with the first Ghe release in `@since`, ownership, mutation, return values, failure and cancellation behavior. Give each workflow a realistic example using Java 21 snippets for multiline code. Repository coding conventions live in [AGENTS.md](../../AGENTS.md).

## Feature scope

### Typed YAML and Paper models

Use Paper's YAML support to read files and convert nested sections, lists and scalar values into Config 2.x dictionaries and arrays. Use Config's schema mapping, validation and type adapters. Copy bundled defaults only for missing files. Use a load method that reports parse failures so malformed YAML cannot silently become an empty configuration.

#### Loading and publication

Ghe offers synchronous operations and asynchronous helpers for settings and catalogs. The host chooses the files, Config factory and scheduling context, starts each load and owns the active snapshot. Both paths apply the same validation rules. Synchronous callers must respect thread ownership and keep blocking I/O off the tick thread.

1. Read files and check detached data on a worker for asynchronous loads. Map and validate the effective models, including cross-file references and action bindings.
2. Dispatch required Paper checks to their owners. Complete the future successfully only after all checks pass. An unknown enchantment or rejected dispatch fails the load. Resolve dynamic state such as world availability at use time.
3. The host copies mutable data as needed and publishes the complete candidate atomically on its owner. Check host activity and the latest request ID together with publication. Starting a newer request or disabling the host invalidates pending results, even if the newer request fails.
4. Keep the active snapshot and sessions on failure. Only successful replacement advances the active generation, invalidates old menu sessions and schedules closure on each viewer's owner.

#### Config integration

Host schemas can declare Ghe models directly, including inside lists and maps. Use [Config 2.x](https://github.com/fishingnetstudios/config) (`config-core`) for schema discovery, normalization, denormalization and validation. Let the host apply Ghe's adapters to its own `ConfigFactory.Builder` through `adaptType`. Use that same factory for host fields and nested Ghe models so host conventions and extensions apply consistently.

- Use a Config `TypeAdapter<T>` for a value with a compact, reversible representation. `simplify` produces the stored value and `complexify` validates and reconstructs the declared type.
- Use a nested `*Config` schema for structured data or values that require a world, registry, item or viewer. Keep the definition detached until the caller resolves or renders it on the appropriate owner.
- Document defaults, units, examples and introduction versions with `@Describe`. Keep ConfigDoc generation a build-time option.

The [Paper 26.4.1 ConfigurationSerializable inventory](https://jd.papermc.io/paper/26.4.1/org/bukkit/configuration/serialization/ConfigurationSerializable.html) guides type selection. Ghe defines explicit fields for each supported type. YAML contains simple values and sections, without Bukkit `==` class tags or a catch-all `ConfigurationSerializable` adapter. A new Paper subtype requires an explicit schema decision. The compatibility floor remains Paper 1.21.4.

#### Property naming

Ghe prefers kebab-case in example files. The host selects the naming policy on its Config 2.x factory with `useNamingPolicy(NamingPolicy.KEBAB_CASE)`. Config's default policy preserves Java names. Registering Ghe adapters must preserve the host's choice.

Use ordinary camelCase Java fields throughout models and validators. For example, a validator refers to `minBlockLight` whether the factory maps it to `min-block-light`, `min_block_light` or `minBlockLight`. Avoid hard-coded YAML names and per-field naming annotations for casing alone.

Use the active factory's schema for presence checks, unknown-property checks, serialization and generated documentation. Report the supplied spelling in diagnostics, including a recognized alias. For a missing field, report the schema's primary name. Keep schema metadata scoped to the factory. Property naming leaves user-defined map keys, resource identifiers, scalar values and diagnostic keys under their own rules.

#### Defaults and whole-model validation

Build a fresh candidate for every load. Removing a property on reload restores its documented default. Never populate the candidate from the active snapshot.

1. **Check input presence.** Track supplied paths before conversion, including collection indexes and aliases. Reject missing required fields, unknown settings in closed Ghe schemas and invalid supplied values. Preserve explicit zero, false and empty collections where valid. Where the YAML reader collapses null into absence, document that behavior and apply the omission rule.
2. **Apply defaults and field checks.** Declare fixed defaults on fields initialized by a no-argument constructor or a registered Config instance assembler. Use Config's `@Optional` to preserve those defaults and non-silent `@Validate` checks for individual values. For example, omitted item amount becomes 1. A supplied zero must fail. Config's `@Fallback` collects unmatched settings.
3. **Check conversions.** Config can skip assignment when a conversion returns null for an optional or primitive field. Strict Ghe adapters must report malformed input at conversion time. Check required primitive presence before mapping. Never infer that conversion succeeded from the resulting default.
4. **Validate complete objects.** After mapping, apply dependent defaults and run a Ghe model validator for each completed object, children before parents. Pass the typed object and a path-aware validation context. Allow hosts to register validators for their own schemas. Check effective values including defaults and constraints such as ordered bounds, paired fields and nonempty firework colors. Keep this pass independent of field declaration order and free of live server calls.
5. **Validate the candidate as a unit.** Check references between files, action bindings, registry entries, material compatibility, stack limits and explicitly requested capabilities on the appropriate owner. Check dynamic state such as world availability again at use time. Publish only after all required checks pass.

#### Startup failures and localized diagnostics

Run validation as part of startup, before the first menu open, item render or command execution. Use the same pipeline on reload. Throw a structured configuration exception at the first error. A synchronous operation throws to its caller. An asynchronous load completes exceptionally with the same cause. The host must attach a failure handler when starting the load. Never block a tick thread waiting for validation.

The host reports the failure once through its own logger. An initial failure leaves dependent features unavailable. The host decides whether to disable itself or offer a retry. A failed reload preserves the working snapshot. A reload command can also send a localized summary to its caller. Adapters and validators propagate diagnostics without logging them individually.

Ghe supplies a small diagnostics catalog with English defaults. A configuration exception carries a stable message key, named arguments, file, property path, cause and a readable English fallback from `getMessage()`. Wrap Config and YAML failures at the boundary, preserving the original cause and available line or column. Include only safe diagnostic values. Java precondition failures remain developer errors.

| Diagnostic field | Example |
| --- | --- |
| Message key | `ghe.config.item.amount_range` |
| File and path | `menus/warps.yml` · `components.S.item.amount` |
| Arguments | `actual=65`, `min=1`, `max=64` |
| English output | `menus/warps.yml → components.S.item.amount: expected 1–64 items, got 65.` |

The host may use Ghe's diagnostic catalog or pass the key and arguments to its own translator. Choose the operator locale for logs and the recipient locale for feedback. Ghe maintains the diagnostic translations in Java and keeps English available before any files load. If formatting itself fails, use the exception's English message. Insert arguments as literal text.

#### Version-independent schemas

Config must be able to discover, validate, round-trip and document every Ghe schema on the minimum classpath. Represent optional features with stable scalars, keys and nested definitions. Keep version-specific classes out of schema fields, generic arguments, annotations and public conversion signatures. The feature adapter converts validated data into runtime objects.

After structural validation, check requested features against the service's cached capabilities. An omitted version-specific option with no schema default leaves the server default intact. When an explicit value cannot be honored, report the file, property path, required capability and running version. Keep the last valid snapshot active.

For example, `meta.equippable.shearable` uses a cached handle for `EquippableComponent.setCanBeSheared(boolean)`. Paper 1.21.4 lacks this operation. Omission leaves the component unchanged on both targets. Even an explicit `false` requests the capability and must fail on unsupported servers.

#### Scalar adapters in 0.1

Apply normalization by declared type. Preserve mapping keys, menu symbols, action IDs and MiniMessage source exactly. A layout symbol `S` can coexist with `s`.

- **Enum tokens** accept surrounding whitespace and case variations. Match declared enum names with locale-independent case folding (`Locale.ROOT`) and write lowercase names. Config's default enum adapter uses the JVM locale and returns null on unknown names. Use strict conversion for Ghe enum fields, including elements of collections, without changing unrelated host fields.
- **Hex colors** accept either case for hexadecimal digits and write uppercase digits. Keep the leading `#` and quote the value in YAML.
- **Resource identifiers** require lowercase ASCII in both parts. Namespace characters are `[a-z0-9_.-]` and paths additionally allow `/`. Require exactly one colon and nonempty parts. Reject whitespace and uppercase input instead of rewriting it. Apply this rule to key-valued map entries as well as scalar fields.

| Declared type | YAML example | Contract |
| --- | --- | --- |
| `org.bukkit.NamespacedKey` | `"minecraft:compass"` | Parse an explicit namespace and path. Write the complete identifier. |
| `net.kyori.adventure.key.Key` | `"warps:menu/open"` | Use the same grammar and preserve both parts when converting between Adventure and Bukkit. |
| `com.destroystokyo.paper.Namespaced` | `"minecraft:stone"` | Compatibility input for single keys only. Materialize a `NamespacedKey`. Reject tag values to preserve the distinction between an entry and a collection. |
| `org.bukkit.Color` | `"#33AAFF"` | Accept quoted `#RRGGBB` and `#AARRGGBB`. Six digits imply full opacity. Preserve alpha on output. |
| Ghe `TextTemplate` | `"<green><warp></green>"` | Preserve MiniMessage source until render time. |

Require explicit `namespace:path` for persisted identifiers. Reject missing parts, uppercase letters and invalid characters at the field path. Registry membership is checked separately for the intended registry. On Paper 1.21.4, `NamespacedKey` implements both interfaces. Prefer `Key` or `NamespacedKey` for new schemas because Paper marked `Namespaced` for removal in 1.20.6. Keep its compatibility adapter isolated and register it only where available. [Paper 1.21.4 NamespacedKey](https://jd.papermc.io/paper/1.21.4/org/bukkit/NamespacedKey.html)

#### Structured models in 0.1

| Paper or Adventure type | Ghe schema | Configurable data and resolution |
| --- | --- | --- |
| `Location` | `LocationConfig` | World key, finite `x`, `y`, `z`, optional yaw and pitch in degrees (default zero). Resolve a fresh location on demand and report an unavailable world. |
| `Vector` | `VectorConfig` | Three finite coordinates. Return a fresh vector. |
| `BlockVector` | `BlockVectorConfig` | Three integer block coordinates. Reject fractional values. |
| `BoundingBox` | `BoundingBoxConfig` | Two vectors, `min` and `max`. Require ordered bounds on every axis. |
| `ItemStack` | `ItemStackConfig` | Material key, amount (default one), name, lore, keyed enchantment levels, typed metadata and native components. Validate the effective stack limit. Build a fresh stack per render. |
| Adventure `Sound` | `SoundConfig` | Sound key, source, volume and pitch. The host chooses the audience. |
| `PotionEffect` | `PotionEffectConfig` | Effect key, duration in ticks, zero-based amplifier, ambient flag, particles and icon. Document infinite duration explicitly. |
| `FireworkEffect` | `FireworkEffectConfig` | Shape, primary and fade colors, flicker and trail. Require at least one primary color. |
| Banner `Pattern` | `PatternConfig` | Dye color and pattern key. Preserve pattern order in lists. |
| `AttributeModifier` | `AttributeModifierConfig` | Stable modifier key, finite amount, operation and equipment slot group. The enclosing schema identifies the attribute. |
| `SpawnRule` | `SpawnRuleConfig` | Minimum and maximum block light and sky light. Validate each pair in ascending order within 0–15. |

For example, a host warp definition can compose `LocationConfig destination`, `ItemStackConfig icon` and `SoundConfig arrival` in one Config schema.

```yaml
destination:
  world: "minecraft:overworld"
  x: 12.5
  y: 70
  z: -4.5
icon:
  material: "minecraft:compass"
  name: "<green><warp></green>"
arrival:
  sound: "minecraft:entity.enderman.teleport"
  source: player
  volume: 1.0
  pitch: 1.0
```

#### Item metadata and player references

In 0.1, `ItemStackConfig` builds a fresh stack from a material key, optional amount, MiniMessage name and lore, enchantments, typed `meta` and a native `components` map. Existing flat fields remain valid. Arbitrary live stack persistence is outside this workflow.

```yaml
icon:
  material: minecraft:compass
  name: '<gold><warp></gold>'
  meta:
    glint: false
    custom-model-data:
      floats: [42.0]
      strings: [spawn]
      flags: [true]
      colors: ['#77AAFF']
    equippable:
      slot: head
      swappable: false
  components:
    minecraft:rarity: 'rare'
    minecraft:custom_data: '{destination:"spawn"}'
    minecraft:item_model: '@reset'
```

The host selects the naming policy. Component keys are literal lowercase identifiers. Use one writer per component, including explicit empty lore and enchantments, and reject duplicate writers before touching a stack.

1. Parse detached schemas and validate ranges on the worker. Distinguish omitted settings from explicit zero, false and empty lists. Resolve the optional equipment shearing setter once during adapter registration.
2. On the Paper owner, resolve registries and build a disposable sample before publication. Apply display text and enchantments to the material's own [ItemMeta](https://jd.papermc.io/paper/1.21.4/org/bukkit/inventory/meta/ItemMeta.html). Common metadata includes item name, item model, tooltip style, rarity, glint, glider, unbreakable and stack limit. Apply the specialized schemas listed below only to compatible items. Reattach each edited component snapshot and commit metadata once.
3. For every component the running server exposes to [ItemFactory.createItemStack](https://jd.papermc.io/paper/1.21.4/org/bukkit/inventory/ItemFactory.html), accept its native `/give` value as a YAML string. Parse assignments together with removals so the server can validate dependencies. Copy only selected types after the metadata commit. `@remove` suppresses a component with `unsetData`. `@reset` restores the material default with `resetData`. The experimental Paper API and Minecraft codecs can change. A native value follows the installed server's syntax and defaults, including its handling of unknown nested fields. Use typed fields for portable settings.
4. Reject unsupported keys, invalid patches, incompatible durability and stack limits, and excessive amounts before publication. Render again on the owner with viewer placeholders. Never cache mutable stacks or metadata in a definition.

The [field-by-field audit](item-schema-audit.md) lists the Paper representation and supported versions for each YAML field. The following sections are typed Config classes in 0.1. Each row lists names below `meta` with the Warps kebab-case policy. The Java fields carry `@Describe` documentation. See the [complete item examples](../../examples/warps/items.yml) for working definitions.

| Section | Typed settings | Paper types |
| --- | --- | --- |
| Durability, repair and stored enchantments | `durability`, `repair`, `stored-enchantments` | `Damageable`, `Repairable`, `EnchantmentStorageMeta` |
| Armor, dyes and displays | `armor-trim`, `leather-armor`, `armor-stand` | `ArmorMeta`, `ColorableArmorMeta`, `LeatherArmorMeta`, `ArmorStandMeta` |
| Banners and shields | `banner.patterns`, `shield.base-color` | `BannerMeta`, `ShieldMeta` |
| Blocks | `block-data.properties`, `block-state` with container slots, sign text or spawner type | `BlockDataMeta`, `BlockStateMeta` |
| Books and recipes | `writable-book`, `written-book`, `knowledge-book` | `WritableBookMeta`, `BookMeta`, `KnowledgeBookMeta` |
| Stored items and projectiles | `bundle.items`, `crossbow.projectiles` | `BundleMeta`, `CrossbowMeta` |
| Navigation | `compass`, `map` | `CompassMeta`, `MapMeta` |
| Fireworks | `firework-star.effect`, `firework.effects`, `firework.power` | `FireworkEffectMeta`, `FireworkMeta` |
| Potions and food effects | `potion`, `suspicious-stew`, `ominous-bottle` | `PotionMeta`, `SuspiciousStewMeta`, `OminousBottleMeta` |
| Entity items | `axolotl-bucket`, `tropical-fish-bucket`, `spawn-egg`, `skull` | `AxolotlBucketMeta`, `TropicalFishBucketMeta`, `SpawnEggMeta`, `SkullMeta` |
| Instruments | `instrument.key` | `MusicInstrumentMeta` |
| Item components | `custom-model-data`, `equippable`, `food`, `jukebox-playable`, `use-cooldown`, `tool.rules` | `CustomModelDataComponent`, `EquippableComponent`, `FoodComponent`, `JukeboxPlayableComponent`, `UseCooldownComponent`, `ToolComponent`, `ToolComponent.ToolRule` |

The common metadata schema also supports enchantability, hidden tooltips and flags, attribute modifiers, Adventure mode block predicates, a nested use remainder, damage resistance and typed persistent data. Filtered book content and map decorations use direct typed stack components. Resolve the different damage-resistance factory signatures, modifier displays, tooltip displays, creative tool behavior and profile skin patches during adapter registration.

Use nested `durability` and `repair` for new definitions. The flat `damage`, `max-damage` and `repair-cost` fields remain valid for existing files. Reject duplicate writers. A colorable armor item implements both the armor trim and leather dye interfaces, so both sections can be applied to one snapshot. A shield accepts both base dye and banner layers.

Render every nested stack with the same viewer placeholders. Apply changes to detached block state snapshots and reattach them to the metadata. Never update a world block from an item definition. Resolve a lodestone only when its world is loaded. Check equipment interaction, shearing and shearing sound setters independently. Paper 26.3 removed the map tint component, so reject an explicit map color there even though the API retains a no-op setter.

For `Player` and `OfflinePlayer`, store a UUID using Config's UUID adapter. The host resolves the player when needed and handles absence. The detached `PlayerProfileConfig` under `skull.profile` represents both `org.bukkit.profile.PlayerProfile` and `com.destroystokyo.paper.profile.PlayerProfile`. Create a fresh profile on the owner from the UUID, optional name and optional textures property and signature. Do not request profile completion or perform network lookups while parsing.

#### Configuration acceptance checks

- Load and round-trip the same nested `SpawnRuleConfig` with two factories, one using kebab-case and one using Config's default policy. Verify identical Java values, independent output names and validation paths matching each input.
- Under a Turkish JVM locale, verify mixed-case enum tokens and hexadecimal colors round-trip. Reject uppercase resource identifiers and unknown optional enum values. Preserve case-distinct menu symbols.
- Compare an omitted amount with zero, remove an override on reload and check nested defaults. Exercise a host-defined cross-field rule inside a list and verify the reported index.
- Fail the first load before any viewer connects. Verify one localized log entry, English fallback with an unavailable catalog, preserved cause, inactive gameplay and successful retry. Repeat through asynchronous completion and a failed reload.

- Round-trip each scalar through the host's Config factory, including a key with a slash, translucent color and unrendered placeholder. Check that key adapters preserve their declared types and reject tags in single-key fields.
- Load the warp example from the shaded host. Check that an unavailable world can resolve after it loads and two renders produce independent items.
- Reject reversed bounds, invalid light ranges, missing firework colors and unsupported item sections with precise paths. Retain the previous snapshot on failed reload.
- Run the same shaded host JAR on Paper 1.21.4 with Java 21 and Paper 26.3 with Java 25. Verify schema discovery on both, then exercise each optional capability on either side of its availability boundary.
- Check omitted and explicit options, cached absence across reloads, successful invocation and an invocation failure. Verify that a failed operation runs only once.

### Reusable translations

`Translations<T>` selects a localized value for a requested locale. `T` can be a typed Config 2.x model or a dynamic dictionary. Ghe diagnostics and host messages use independent catalogs without global registration. `TextTemplate` renders the selected message as plain text or an Adventure component. Lookup stays independent of rendering and viewer-specific arguments.

Build each effective catalog from a complete default, then overlay the language and finally the specific locale. For `vi-VN`, a missing property inherits from `vi` and then the default. Missing locale files contribute no overrides. Validate the default independently so a translation cannot hide an incomplete baseline.

- Merge nested sections recursively before Config maps the result. Replace lists as units and preserve valid empty strings and empty lists. Leave source files unchanged.
- Use the host factory's naming policy for typed properties. Preserve dictionary keys literally. Validate every supplied layer against its inherited values, including malformed overrides later layers might mask. Report the offending source file and path.
- Reject invalid supplied values during loading. Fallback fills omissions. The emergency English diagnostic remains usable even when the candidate catalog fails validation.

#### Foundation acceptance checks

- Load configuration and both catalog representations without registering listeners. Check partial `vi` and `vi-VN` translations, an unknown locale, list replacement, empty strings, malformed overrides and an incomplete default.
- Hold a registry check pending and verify the future cannot succeed early. Reject an unknown enchantment with a file, path and key. Verify one report and a successful retry.
- Finish an older load after a newer request fails and again after disable. Neither completion may publish data or activate a feature.

### Text and item utilities

Keep dynamic MiniMessage templates as source until render time. Return Adventure `Component` values for messages, menu titles, item names and lore. Insert player-supplied strings with `Placeholder.unparsed` and styled values with `Placeholder.component`. Render viewer-specific item text before placing the stack in the inventory.

Provide typed persistent data helpers that pair a reusable key in the host namespace with its data type. A host can identify a menu opener after an admin renames it. Use Paper 1.21.4's direct item PDC editing API. See [Adventure placeholders](https://docs.papermc.io/adventure/minimessage/dynamic-replacements/) and [Paper persistent data](https://docs.papermc.io/paper/dev/pdc/).

### Palette-style menus

**Temporarily deferred within 0.1.** The following requirements guide the separate menu design and Warps integration. Verify one listener registration per host across multiple menus and reloads, then close the service twice, including after partial startup.

Use a chest layout with one to six rows of nine symbols. Reserve `.` for empty slots. A symbol maps to an item and an optional named action. Repeated symbols reuse a definition. Validate row widths, component references and action bindings before publishing a menu.

Give each viewer an independent session identified by a custom inventory holder. Bind action IDs to host callbacks. Refresh all slots for a named component within the target session. The first release supports display items and buttons.

Protect against shift-clicks, drags, hotbar swaps and double-click collection. Cancel prohibited changes during event handling. Dispatch actions only for allowed clicks in the menu inventory. Defer view changes such as opening or closing inventories until the viewer's next tick. Verify the original session is still current before applying a deferred action or closing an old view. See [Paper inventory click contract](https://jd.papermc.io/paper/1.21.4/org/bukkit/event/inventory/InventoryClickEvent.html).

### Later work

Defer editable input and output slots until item return on close, disconnect and disable is covered. Other candidates include additional Paper models and advanced item data. Paper's [data component API](https://docs.papermc.io/paper/dev/data-component-api/) is version-specific. The [Dialog API](https://docs.papermc.io/paper/dev/dialogs/) requires Paper 1.21.7 or newer.

## Acceptance checks for the Warps example

1. Publish Ghe to a local test repository. Inspect its POM and Gradle metadata for transitive Config and Annotations dependencies. Build Warps with `shadowJar`. Check `dependencies --configuration runtimeClasspath` and the JAR for one Config version, relocated classes, the host descriptor and no bundled Paper, Adventure or Guava classes.
2. Repeat with a different compatible Config version pinned by the host. Load an annotated host schema through Ghe from the shaded JAR.
3. Run the host JAR alone on Paper 1.21.4. Open `/warps` for two players with different cooldowns. Confirm independent rendering and protected menu contents.
4. Have the host check permission and cooldown, resolve the destination and call `teleportAsync`. Handle missing worlds, failed teleports and success without blocking the server thread.
5. Break a layout or action ID and reload. Verify the field diagnostic and working previous menu. Fix it, reload and confirm that the new layout appears and each click invokes one callback.
6. Disable the host with an open menu and a pending reload. Confirm sessions close and late results cannot reactivate the service.
7. Exercise overlapping reloads, a disconnected viewer, rejected scheduling and a reopened menu. Check that stale results cannot affect the replacement session.
8. Mutate a rendered item and nested input data. Check that another viewer's stack and the published snapshot remain independent.
9. Run two hosts embedding Ghe. Disable one and verify the other retains its listeners, tasks and sessions.

## Design history

`docs/design.md` contains the complete current design. The first entry, `docs/v0.1/design.md`, starts from an empty design and captures this full baseline. Freeze it when the design advances.

For each later release, update the current design and add `docs/v{version}/design.md` with only the changes since the preceding version. Identify that predecessor, summarize additions, changes and removals, explain the decisions and record any migration impact or changed acceptance checks. Keep historical entries in Git for review. Maintain `docs/usage.md` as the current host guide.

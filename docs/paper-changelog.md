# Minecraft Java Edition and Paper changelog

Ghe targets **Paper 1.21.4 and later**. This record starts with the 1.20.5 item and mapping transition and ends with **26.3**, the latest release announcement in the [PaperMC news index](https://papermc.io/news/).

Each dated section summarizes one official post. Dates are publication dates. Paper often groups several releases and lists changes since a previous post. A section date alone cannot establish the first build containing an API. The posts give no separate breakdown for 1.21.8. Planned work is identified at the point it was announced.

## Reading the versions

- **Minecraft through 1.21.11** used the old numbering scheme. The Garden Awakens was Java Edition 1.21.4.
- **Minecraft from 2026** uses the last two digits of the year, the drop number and an optional patch or hotfix number. Thus 26.1 is the first drop of 2026, 26.1.2 is a patch of that drop and 26.3 is the third drop. Parsers must allow a first component other than `1`. [Mojang’s numbering announcement](https://www.minecraft.net/en-us/article/minecraft-new-version-numbering-system)
- **Paper artifacts** add a separate build identity. Compare Minecraft version components numerically, then compare Paper builds within that game version. The 26.1 section covers dependency syntax. [Paper project setup](https://docs.papermc.io/paper/dev/project-setup/)
- **Java runtime** changes at 26.1. Paper 1.21.4–1.21.11 uses Java 21 as its baseline. Paper 26.1+ requires Java 25. Ghe’s Java 21 compilation target and the JVM running a newer server are separate compatibility checks. [Paper Java requirements](https://docs.papermc.io/paper/getting-started/)
- **World migration** is one-way throughout these announcements. Back up the server before upgrading and restore the backup if a rollback is required.

## 1.20.5–1.20.6 · Item storage and runtime mappings

[Paper & Velocity 1.20.6 · 2024-05-28](https://papermc.io/news/paper-velocity-1-20-6)

### Minecraft and server operations

- Paper and Velocity reached stable 1.20.6 support after item conversion fixes. Minor `ItemMeta` round-trip problems remained.
- Minecraft 1.20.6 required Java 21.
- Components replaced arbitrary item NBT in memory and commands. Chunk and entity files retained NBT.
- Paper converted command-block commands and sign components during upgrades. `Paper.DisableCommandConverter` opted out. [Manual command converter](https://docs.papermc.io/misc/tools/item-command-converter/)
- `hide-item-meta` still awaited adaptation.
- Vanilla’s `spawnChunkRadius` replaced `keep-spawn-loaded` and `keep-spawn-loaded-range`.

### Runtime and plugin API

- Paper adopted Mojang runtime names and dropped versioned CraftBukkit packages. [Mapping history](https://docs.papermc.io/paper/dev/internals/)
- Startup remapping and reflection rewriting supported older reobfuscated plugins.
- Paper recommended mapped paperweight-userdev builds and the manifest marker `paperweight-mappings-namespace: mojang` for compatible JARs.
- Brigadier integration exposed native command arguments and suggestions.
- Direct NBT mutations became fragile. Persistent data containers (PDCs) survived the transition.
- Paper recommended `ItemStack#serializeAsBytes` for efficient, upgradeable storage.
- `ItemMeta` struggled with arbitrary component combinations such as edible stone. Fixed enums could miss custom banner patterns.
- Lore gained a 256-entry ceiling.
- Profile names, including skull profiles, required printable ASCII and at most 16 characters. Validation protected saves and client updates.
- Material lists could no longer express `canPlaceOn` and `canBreak` predicates.
- Most hiding flags required corresponding item data.

## 1.21 · Profiling, startup and API changes

[Paper 1.21 · 2024-07-20](https://papermc.io/news/1-21)

### Operations and defaults

- Paper and Velocity published stable builds.
- Bundled spark became the primary profiler. Timings defaulted off pending removal.
- Vanilla dropped the suffocation check, retiring `disable-teleportation-suffocation-check`.
- `merge-radius.exp` changed from 3 to −1, leaving vanilla XP merging active.
- `merge-radius.item` fell from 2.5 to 0.5.
- `entity-activation-range.raider` rose from 48 to 64.
- Tracking changes affected client visibility independently of ticking. [Tracking settings](https://docs.papermc.io/paper/reference/spigot-configuration/)
- `entity-tracking-range.players` increased from 48 to 128.
- `entity-tracking-range.animals` increased from 48 to 96.
- `entity-tracking-range.monsters` increased from 48 to 96.
- `entity-tracking-range.misc` increased from 32 to 96.
- Compatibility rewriting slowed startup further. Reported overhead included over 2 seconds for ViaVersion, about 2.5 for WorldEdit and 1.5 for CoreProtect. Results varied by machine.
- Workarounds included Paper’s loader or `paper.disableOldApiSupport` when every plugin targeted the current API.
- Startup timing began at bootstrap. Level preparation regained a separate log entry.
- Paper automatically maintained `plugins/.paper-remapped` for rewritten plugins and a cached server JAR.

### Developer changes

- Attribute keys replaced names and UUIDs. UUID lookup/removal retained temporary compatibility.
- Stateful generation ended vanilla delegation and chunk regeneration support. Paper suggested copying chunks from matching seeds.
- `ItemStack` delegated to CraftItemStack, requiring server-backed or mocked tests.
- `hasDamageValue` distinguished component presence from nonzero `hasDamage`. `resetDamage` improved comparisons.
- Item flag limitations persisted pending component APIs.
- Cancelled gateway teleports retained cooldowns. Detect entry through `EntityPortalEnterEvent` with `END_GATEWAY`.
- `Projectile#getWeapon` became nullable.
- Contributors could request attribution corrections before history rewriting.

## 1.21.3 · Pausing, entity behavior and components

[Paper 1.21.3 · 2024-11-24](https://papermc.io/news/1-21-3)

### Server behavior

- Paper and Velocity exited experimental status.
- Timings became inert. API classes remained temporarily.
- Vanilla could suspend world and entity ticks on empty servers. Paper defaulted to disabled to protect plugin operations and saves.
- Set `pause-when-empty-seconds=-1` when migrating an enabled Spigot configuration.
- Pausing stopped the global region scheduler while Bukkit schedulers continued.
- Plugins could inspect `Server#isPaused` or veto pausing through `Server#allowPausing`.
- Pufferfish’s `entities.spawning.despawn-time` introduced per-type hard lifetimes in ticks.
- Pearls defaulted to player persistence and chunk loading. `legacy-ender-pearl-behavior` restored behavior through 1.21.1.
- Damage reduction during invulnerability returned to vanilla behavior.
- Mojang’s tripwire disarming fix retired Paper’s duplication patch and setting.

### API

- Experimental `DataComponentTypes` enabled extensive item edits, including equipment models, sounds and food properties. Cross-version compatibility was uncertain.
- `PlayerItemCooldownEvent` inherited from `PlayerItemGroupCooldownEvent` as cooldowns became group-based.
- Relative teleport flags migrated to `VELOCITY_X`, `VELOCITY_Y`, `VELOCITY_Z` and `VELOCITY_ROTATION`.
- Damage events exposed `INVULNERABILITY_REDUCTION`.
- Generated vanilla identifiers such as `SoundEventKeys` implemented `Key`.
- `RegistryEvents.PAINTING_VARIANT` enabled custom art.

## 1.21.4 · Ghe minimum and Paper hard fork

[The future of Paper · 2024-12-13](https://papermc.io/news/the-future-of-paper-hard-fork)

### Compatibility and release engineering

- After nearly 1,600 patches and 130,000 added lines, Paper ended mandatory Spigot synchronization.
- Independent development enabled earlier snapshot, prerelease and release-candidate work.
- Existing Bukkit and Spigot configuration files, plugins and inherited APIs initially remained supported, including legacy text.
- Future Spigot additions became selective. Paper recommended compiling against Paper API. Returning to Spigot could break compatibility.
- paperweight-userdev continued. Paper proposed testing reflective and mapped code with `-Dpaper.disablePluginRemapping=true` before eventual remapper removal.

### Repository and tooling

- Branches from `ver/1.8.8` through `ver/1.21.3` moved to [Paper-archive](https://github.com/PaperMC/Paper-archive). Forks and hosts needed updated references.
- Reconstructed history combined upstream commits, patches and applied changes while filtering decompiled vanilla sources.
- History cleanup reduced patch noise. Projected packed size fell from over 90 MB to under 35 MB.
- Contributors could edit API and implementation Java directly.
- Mojang files used individual patches. Large features such as Moonrise and anti-xray retained feature patches.
- Vineflower and Parchment changed decompilation and parameter mappings, requiring conflict resolution.
- Incompatible histories required recreating open pull requests after migration tooling arrived.
- Paper planned experimental compatibility builds, updated paperweight patcher/userdev and fork migration instructions.
- Longer-term plans included configuration migration and pruning broken deprecated APIs. [Transition tracker](https://github.com/PaperMC/Paper/issues/11735)

## 1.21.5–1.21.7 · Connections, serialization and release channels

[Paper 1.21.7 · 2025-06-30](https://papermc.io/news/1-21-7)

### Deployment and migration

- Downloads API v3 replaced experimental with `alpha`.
- New `beta` covered unfinished work such as missing configuration or 1.21.5 data fixers.
- `stable` replaced default and continued receiving fixes.
- Velocity used `recommended`. Paper left it unused.
- `--forceUpgrade` eagerly converted worlds and entities, bypassing later migration fixes. Paper reserved it chiefly for pre-1.13 conversions via 1.21.7.
- Bukkit reload was deprecated. `/reload` targeted `/minecraft:reload`. Plugin changes called for restarts or development hotswapping.

### Login and configuration

- Pre-join configuration exchanged registries, tags, custom data and resource packs.
- `PlayerLoginEvent` was deprecated. [Login migration](https://jd.papermc.io/paper/1.21.7/org/bukkit/event/player/PlayerLoginEvent.html)
- `PlayerConnectionValidateLoginEvent` checked profiles at login and configuration exit, before player availability.
- `PlayerServerFullCheckEvent` handled capacity exceptions. [Capacity API](https://jd.papermc.io/paper/1.21.7/io/papermc/paper/event/player/PlayerServerFullCheckEvent.html)
- `PlayerConnectionInitialConfigureEvent` covered initial configuration.
- `AsyncPlayerConnectionConfigureEvent` exposed asynchronous configuration.
- `PlayerConnectionReconfigureEvent` covered reentry. [Configuration events](https://jd.papermc.io/paper/1.21.7/io/papermc/paper/event/connection/package-summary.html)
- `PlayerGameConnection#reenterConfiguration` started reconfiguration.
- `PlayerConfigurationConnection#completeReconfiguration` completed it.
- Vanilla 1.21.6 introduced dialogs. The post anticipated a merge and Paper subsequently released its API in 1.21.7. [Dialog guide](https://docs.papermc.io/paper/dev/dialogs/)
- The configuration phase supported pre-join dialogs. `ClickEvent.openDialog` provided a click action.
- Paper preferred `DialogAction.customClick` callbacks for custom actions and also exposed `PlayerCustomClickEvent`.

### Objects and events

- SNBT stack configuration enabled vanilla data fixing.
- Standalone `ItemMeta` serialization lost support. `UnsafeValues` offered stack JSON and byte conversions.
- `Cow` and `MushroomCow` became siblings under `AbstractCow`.
- Splash and lingering potions became distinct entities requiring recreation to switch.
- Registry hooks covered cat, chicken, cow, frog, pig and wolf variants, damage types and paintings.
- `Player#openVirtualSign` paired with `UncheckedSignChangeEvent`.
- `Entity#getPickItemStack` exposed pick results.
- `HumanEntity#setCooldown(Key, int)` and its getter handled group cooldowns in ticks.
- `Server#sendRichMessage` and `sendPlainMessage` broadcast and logged text.

The post also listed these event additions.

- `PlayerMapFilledEvent`
- `PlayerPickBlockEvent`
- `PlayerPickEntityEvent`
- `VaultChangeStateEvent`
- `ClientTickEndEvent`
- `EntityEquipmentChangedEvent`
- `EntityAttemptSmashAttackEvent`
- `PlayerClientLoadedWorldEvent`
- `EntityEffectTickEvent`

## 1.21.9–1.21.10 · Snapshot builds and breaking behavior

[Paper 1.21.9 & 1.21.10 · 2025-10-25](https://papermc.io/news/1-21-9-and-10)

- Paper ran almost every snapshot in the cycle for the first time, testing same-day release readiness.
- Main-branch merges proved manageable. Feature patches waited until pre1 and builds progressed from pre2 through rc1 to release.
- Vanilla 1.21.9 replaced `allow-nether` with the portal-specific rule `allowEnteringNetherUsingPortals`.
- Paper migrated existing settings and added `enable-nether` in `paper-global.yml` for dimension-wide control.
- Teleporting vehicles retained riders. Teleporting a rider alone dismounted it.
- `TeleportFlag.EntityState` lost its effect. Explicitly close inventories or eject riders beforehand when those effects are required.
- The game mode switcher now reported `PlayerGameModeChangeEvent.Cause.GAMEMODE_SWITCHER`. The command retained `COMMAND`. Restrictions covering both inputs needed both causes.
- Vanilla moved spawn selection into configuration, invalidating assumptions about player availability and main-thread execution.
- Paper deprecated `PlayerSpawnLocationEvent` in favor of `AsyncPlayerSpawnLocationEvent`.
- The unmaintained Conversation API faced removal, with limited component support.
- Entity and block-entity `Metadatable` usage was deprecated over retention risks. Alternatives included PDC and plugin caches.

## 1.21.11 · Transition to year-based versions

[Paper 1.21.11 · 2025-12-21](https://papermc.io/news/1-21-11)

- Creeper radius −1 ceased to preserve knockback while preventing block damage (MC-304798).
- Mojang announced 26.1 and the possibility of 26.1.1 hotfixes. Parsers assuming a `1.` prefix needed revision.
- Mojang and Spigot planned unobfuscated 26.1 servers. Paper announced retirement of its internal remapper.
- Paper advised testing 1.21.11 with `-Dpaper.disablePluginRemapping=true` and removing userdev’s `reobfJar` step.
- Both reflection strings and compiled references using obfuscated or Spigot names such as `EntityHuman` needed migration.
- Game rules became registry entries. Identifiers moved from camelCase to snake_case, with some rules merged or revised.
- Legacy `GameRule` names remained temporarily. Paper recommended `GameRules`.
- `PlayerBedEnterEvent` and `PlayerBedFailEnterEvent` exposed richer `BedEnterAction` context through `enterAction`.
- `WorldBorder` and `WorldBorderBoundsChangeEvent` deprecated millisecond durations in favor of ticks.
- `LivingEntity` gained waypoint styling.
- `DecoratedPot` exposed wobble behavior.
- `JukeboxSong` exposed additional properties.
- `MapPalette.getNearestColor` handled palette matching.
- Disabling `fix-far-end-terrain-generation` restored vanilla End rings associated with MC-159283.

## 26.1 · World layout, clocks and artifact versioning

[Paper 26.1 · 2026-04-26](https://papermc.io/news/26-1)

### Storage and internals

- Vanilla changed save organization. Paper consolidated former Bukkit sibling folders under `world/dimensions/minecraft/{overworld,the_nether,the_end}/`. [Migration guide](https://docs.papermc.io/paper/migration/)
- Each dimension retained its own `paper-world.yml`, regions, entities, points of interest and data. [Directory reference](https://docs.papermc.io/paper/reference/configuration/)
- Dimension `data/minecraft/` held weather and world generation settings.
- Dimension `data/paper/` separated `level_overrides.dat`, `metadata.dat` and `persistent_data_container.dat`.
- Root `players/` grouped advancements, player data and statistics. Shared data, datapacks and `level.dat` remained at world level.
- Per-world rules and spawn settings survived. `WorldInfo#getName` became obsolete in favor of `getKey`.
- Clock registries froze at startup. Per-world clocks preserved independent time for dynamically created worlds.
- With `time.affects-all-worlds` enabled, most skips fired only `ClockTimeSkipEvent`, parent of `TimeSkipEvent`. Clock access remained pending.
- `region-file-compression` absorbed `unsupported-settings.compression-format` and accepted gzip.
- Mojang shipped readable server symbols. Paper removed legacy internal remapping.

### Build identity

- Paper replaced `-R0.1-SNAPSHOT` with `<minecraft>.build.<number>-<status>`, for example `26.1.2.build.23-alpha`.
- Gradle’s `26.1.2.build.+` tracks one Minecraft patch. A broader `26.1.+` can cross patch boundaries.
- Maven supports exact builds or ranges. An open-ended range such as `[26.3.build,)` has no upper bound. Use a fixed coordinate to reproduce an API check. [Dependency examples](https://docs.papermc.io/paper/dev/project-setup/)

### Operator controls

- `add-plugin-dir` loaded another plugin directory.
- A combat tracker leak was fixed. `misc.max-tracking-combat-entries` bounded history.
- `entities.spawning.max-arrow-despawn-invulnerability` exposed the arrow override. [World settings](https://docs.papermc.io/paper/reference/world-configuration/)
- −1 disabled the incoming packet limit. The post spells the suffix `treshold`. The reference lists `spam-limiter.incoming-packet-threshold`. [Global settings](https://docs.papermc.io/paper/reference/global-configuration/)
- `unsupported-settings.ticking.chunks` controls spawning, random ticks, thunder and ice or snow formation. [World settings](https://docs.papermc.io/paper/reference/world-configuration/)
- The announcement’s `blockEntities` appears as `unsupported-settings.ticking.block-entities` in the reference. This controls block entities including furnaces and hoppers. [World settings](https://docs.papermc.io/paper/reference/world-configuration/)

### API additions

- `World#locateNearestPoi` and `World#locateAllPoiInRange` query points of interest.
- `WorldCreator#forcedSpawnPosition` bypasses spawn search.
- `PositionedRayTraceConfigurationBuilder#blockCollisionMode` configures ray collisions.
- `EntityLungeEvent`
- `PlayerToggleEntityAgeLockEvent`
- `PlayerSwapWithEquipmentSlotEvent`
- `ItemCraftedEvent`
- `PlayerPurchaseEvent#getMerchant`
- `FurnaceExtractEvent#getItemStack`
- `VehicleDamageEvent#getDamageSource`
- `VehicleDestroyEvent#getDamageSource`
- `RecipeChoice.ItemTypeChoice`
- `Mannequin.validPoses`
- `Raid#setTotalWaves`
- `GameRule#getDefaultValue`
- `Damageable#kill`

## 26.2 · Bed data migration and Adventure 5

[Paper 26.2 · 2026-06-12](https://papermc.io/news/26-2)

- Paper reiterated the 26.1 storage and artifact transitions. Exploit fixes stop reaching older releases once the successor has been stable for a while.
- A missing `/data/minecraft/game_rules.dat` log entry could come from irrelevant single-player logic. Paper considered that specific warning harmless.
- Vanilla converted beds to ordinary blocks, removing block-entity PDC storage.
- Plugins needing old bed data could migrate it through `AsyncServerDataFixerRemoveBlockEntityEvent` during conversion.
- Paper bundled Adventure 5 and removed deprecated API. [Adventure migration guide](https://docs.papermc.io/adventure/migration/adventure-4.x/)
- `BookMeta` ceased extending Adventure’s `Book`. Its page methods replaced builder-based editing.
- Deprecated click and hover event APIs disappeared.
- Sulfur Cubes joined the cube hierarchy under `AbstractCubeMob`.
- `MagmaCube` ceased extending `Slime`.
- `SlimeSplitEvent#getEntity` now returned `AbstractCubeMob`.
- `Vex#getOwner` superseded deprecated `getSummoner`.
- Vanilla dropped the animal spawning toggle. Paper deprecated `World#setSpawnFlags` and `getAllowAnimals`.
- `EntityIgniteEvent` became the parent of `CreeperIgniteEvent` and covered Sulfur Cubes.
- `Speleothem` superseded deprecated `PointedDripstone` block data.
- `RegistryEvents.TRIM_MATERIAL` and `TRIM_PATTERN` exposed armor trim registries.
- `PlayerCommonConnection` exposed client brand information.

## 26.3 · Build infrastructure and API changes

[Paper 26.3 · 2026-09-26](https://papermc.io/news/26-3)

### Release engineering

- Namespace-sponsored runners accelerated CI and delivery of server builds, API artifacts and development bundles.
- Branch setup and release automation reduced the previous TeamCity configuration overhead.
- Distributed JAR size fell by approximately 10 MB.
- Future work included artifact signing and faster pull request workflows.
- **Planned for 26.4** — Paper aimed to consolidate most Bukkit, Spigot and Paper configuration options. [Configuration merge tracker](https://github.com/PaperMC/Paper/issues/14304)

### Plugin API

- Paper repeated the 26.1 build numbering guidance.
- Many APIs shed experimental annotations, including most item data components.
- Cushions gained `EntityBreakEvent` and `EntityBreakByEntityEvent`, paralleling hanging entities. Existing `EntityPlaceEvent` covered placement.
- `Player#postEffects` exposed post-processing settings for reading and editing.
- `Mob#setDespawnInPeacefulOverride` worked again and lost its deprecation.
- `EntityConstructEvent` covered block-pattern creation of golems and the Wither.
- `EntityCollideWithEntityEvent` allowed control over pushing.
- `SulfurCube#swallow` and `SulfurCubeSwallowItemEvent` exposed item swallowing.
- `CreakingHeart` exposed its Creaking and allowed assigning or spawning protectors.
- `PlayerCodeOfConductSendEvent` allowed individual conduct messages.
- `Entity#getRemovalReason` exposed vanilla removal via `RemovalReason`.

### Deprecations

- `PlayerAnimationEvent` → `PlayerArmSwingEvent`.
- `PotionEffectTypeCategory` → `PotionEffectType.Category`.
- Data-driven brewing displaced `PotionBrewer`. Use `BrewingRecipe`.

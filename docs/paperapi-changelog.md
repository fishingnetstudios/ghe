# Paper API declaration changes, 1.20.5 → 26.3

Bukkit API Diff compared the public Java declarations in 17 Paper API source JARs. Ghe’s minimum is **1.21.4**. For migrations and server behavior, see the [Paper release notes](paper-changelog.md).

## Direct comparisons

Counts include types and their declared members. Added enum constants are excluded from every total except the final column. New enum types, removed constants, ordinary fields and methods remain visible.

| Range | Types added | Types removed | Type headers changed | All added | All removed | All changed | Omitted enum additions |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 1.20.5 → 26.3 | 585 | 24 | 143 | 13,974 | 666 | 2,711 | 688 |
| 1.21.4 → 26.3 | 296 | 18 | 110 | 4,519 | 392 | 738 | 484 |

## How to read the outline

- Each comparison uses the preceding indexed release. The catalog had no separate 1.21.2 or 26.1 builds. Their surrounding comparisons span those gaps. A change first observed in a snapshot may have landed earlier or been backported.
- The index covers `org.bukkit`, `org.spigotmc`, `io.papermc.paper`, `com.destroystokyo.paper` and their subpackages. A Bukkit package can contain Paper extensions.
- Every affected type appears under its package. Added and removed types include their members in the counts. Existing types list affected member names, with overloads grouped and large field lists summarized. Nested types use dot notation.
- `name()` identifies a method or constructor by name regardless of parameter count. A multiplier counts affected overloads. The same name under both additions and removals indicates different parameter lists.
- A changed declaration can reflect modifiers, deprecation, inheritance, return types, generic bounds or source spelling. Parameter changes can produce a removal and an addition. These are source-level observations. Behavioral changes, most annotations, inherited members and binary compatibility require separate checks.
- The index represents enum constants as fields. The filter skips added static final fields of the declaring enum’s own type, which can also include same-type aliases. Generated registry keys on classes and interfaces count as fields.

## Release comparisons

| From | To | Packages | Types affected | Added | Removed | Changed | Omitted enum additions |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
| 1.20.5 | [1.20.6](#release-1206) | 37 | 105 | 2,871 | 25 | 33 | 15 |
| 1.20.6 | [1.21](#release-121) | 48 | 131 | 1,878 | 259 | 198 | 61 |
| 1.21 | [1.21.1](#release-1211) | 33 | 99 | 1,432 | 7 | 67 | 4 |
| 1.21.1 | [1.21.3](#release-1213) | 35 | 207 | 2,973 | 66 | 1,772 | 129 |
| 1.21.3 | [1.21.4](#release-1214) | 45 | 118 | 419 | 75 | 91 | 35 |
| 1.21.4 | [1.21.5](#release-1215) | 42 | 213 | 771 | 107 | 226 | 50 |
| 1.21.5 | [1.21.6](#release-1216) | 20 | 54 | 220 | 51 | 31 | 23 |
| 1.21.6 | [1.21.7](#release-1217) | 22 | 78 | 326 | 2 | 4 | 5 |
| 1.21.7 | [1.21.8](#release-1218) | 21 | 30 | 66 | 5 | 37 | 6 |
| 1.21.8 | [1.21.9](#release-1219) | 28 | 100 | 515 | 53 | 206 | 104 |
| 1.21.9 | [1.21.10](#release-12110) | 8 | 9 | 9 | 0 | 11 | 1 |
| 1.21.10 | [1.21.11](#release-12111) | 27 | 88 | 519 | 31 | 92 | 44 |
| 1.21.11 | [26.1.1](#release-2611) | 18 | 58 | 372 | 33 | 21 | 8 |
| 26.1.1 | [26.1.2](#release-2612) | 20 | 38 | 115 | 32 | 18 | 4 |
| 26.1.2 | [26.2](#release-262) | 41 | 121 | 619 | 75 | 85 | 75 |
| 26.2 | [26.3](#release-263) | 57 | 141 | 1,039 | 55 | 89 | 164 |

## Source artifacts

Each link identifies the exact Paper API sources used. The 26.x build number is separate from the Minecraft version. Repeated changes across adjacent releases count once per comparison. Use the direct comparisons for net differences.

- **1.20.5** · [paper-api-1.20.5-R0.1-20240429.035133-20-sources.jar](https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/1.20.5-R0.1-SNAPSHOT/paper-api-1.20.5-R0.1-20240429.035133-20-sources.jar) · 19,495 declarations
- **1.20.6** · [paper-api-1.20.6-R0.1-20241030.191541-127-sources.jar](https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/1.20.6-R0.1-SNAPSHOT/paper-api-1.20.6-R0.1-20241030.191541-127-sources.jar) · 22,356 declarations
- **1.21** · [paper-api-1.21-R0.1-20240810.100446-132-sources.jar](https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/1.21-R0.1-SNAPSHOT/paper-api-1.21-R0.1-20240810.100446-132-sources.jar) · 24,036 declarations
- **1.21.1** · [paper-api-1.21.1-R0.1-20250328.161643-128-sources.jar](https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/1.21.1-R0.1-SNAPSHOT/paper-api-1.21.1-R0.1-20250328.161643-128-sources.jar) · 25,465 declarations
- **1.21.3** · [paper-api-1.21.3-R0.1-20250328.155925-87-sources.jar](https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/1.21.3-R0.1-SNAPSHOT/paper-api-1.21.3-R0.1-20250328.155925-87-sources.jar) · 28,501 declarations
- **1.21.4** · [paper-api-1.21.4-R0.1-20250925.065901-231-sources.jar](https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/1.21.4-R0.1-SNAPSHOT/paper-api-1.21.4-R0.1-20250925.065901-231-sources.jar) · 28,880 declarations
- **1.21.5** · [paper-api-1.21.5-R0.1-20250925.065803-26-sources.jar](https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/1.21.5-R0.1-SNAPSHOT/paper-api-1.21.5-R0.1-20250925.065803-26-sources.jar) · 29,594 declarations
- **1.21.6** · [paper-api-1.21.6-R0.1-20250630.094942-50-sources.jar](https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/1.21.6-R0.1-SNAPSHOT/paper-api-1.21.6-R0.1-20250630.094942-50-sources.jar) · 29,786 declarations
- **1.21.7** · [paper-api-1.21.7-R0.1-20250716.201120-28-sources.jar](https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/1.21.7-R0.1-SNAPSHOT/paper-api-1.21.7-R0.1-20250716.201120-28-sources.jar) · 30,115 declarations
- **1.21.8** · [paper-api-1.21.8-R0.1-20250906.215025-55-sources.jar](https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/1.21.8-R0.1-SNAPSHOT/paper-api-1.21.8-R0.1-20250906.215025-55-sources.jar) · 30,182 declarations
- **1.21.9** · [paper-api-1.21.9-R0.1-20251007.115206-20-sources.jar](https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/1.21.9-R0.1-SNAPSHOT/paper-api-1.21.9-R0.1-20251007.115206-20-sources.jar) · 30,748 declarations
- **1.21.10** · [paper-api-1.21.10-R0.1-20260104.211118-51-sources.jar](https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/1.21.10-R0.1-SNAPSHOT/paper-api-1.21.10-R0.1-20260104.211118-51-sources.jar) · 30,758 declarations
- **1.21.11** · [paper-api-1.21.11-R0.1-20261212.192922-92-sources.jar](https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/1.21.11-R0.1-SNAPSHOT/paper-api-1.21.11-R0.1-20261212.192922-92-sources.jar) · 31,290 declarations
- **26.1.1** · [paper-api-26.1.1.build.29-alpha-sources.jar](https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/26.1.1.build.29-alpha/paper-api-26.1.1.build.29-alpha-sources.jar) · 31,637 declarations
- **26.1.2** · [paper-api-26.1.2.build.74-stable-sources.jar](https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/26.1.2.build.74-stable/paper-api-26.1.2.build.74-stable-sources.jar) · 31,724 declarations
- **26.2** · [paper-api-26.2.build.135-stable-sources.jar](https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/26.2.build.135-stable/paper-api-26.2.build.135-stable-sources.jar) · 32,343 declarations
- **26.3** · [paper-api-26.3.build.277-stable-sources.jar](https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/26.3.build.277-stable/paper-api-26.3.build.277-stable-sources.jar) · 33,491 declarations

## Release 1.20.6

Compared with **1.20.5**.

### `com.destroystokyo.paper.brigadier`

- Added interfaces — `BukkitBrigadierCommand`, `BukkitBrigadierCommandSource`

### `com.destroystokyo.paper.entity`

- `Pathfinder.PathResult` — added `canReachFinalPoint()`

### `com.destroystokyo.paper.event.brigadier`

- Added classes — `AsyncPlayerSendCommandsEvent`, `AsyncPlayerSendSuggestionsEvent`, `CommandRegisteredEvent`

### `com.destroystokyo.paper.event.entity`

- `EntityKnockbackByEntityEvent` — added `EntityKnockbackByEntityEvent()` · removed `EntityKnockbackByEntityEvent()`

### `com.destroystokyo.paper.event.server`

- Added record — `PaperServerListPingEvent.ListedPlayerInfo`
- `PaperServerListPingEvent` — added `getListedPlayers()` · deprecated `getPlayerSample()`, `iterator()`

### `io.papermc.paper`

- Added interface — `ServerBuildInfo`
- Added enum — `ServerBuildInfo.StringRepresentation`

### `io.papermc.paper.brigadier`

- Added class — `PaperBrigadier`

### `io.papermc.paper.command.brigadier`

- Added interfaces — `BasicCommand`, `CommandSourceStack`, `Commands`, `MessageComponentSerializer`
- Added enum — `CommandRegistrationFlag`

### `io.papermc.paper.command.brigadier.argument`

- Added classes — `ArgumentTypes`, `RegistryArgumentExtractor`
- Added interfaces — `CustomArgumentType`, `CustomArgumentType.Converted`, `SignedMessageResolver`

### `io.papermc.paper.command.brigadier.argument.predicate`

- Added interface — `ItemStackPredicate`

### `io.papermc.paper.command.brigadier.argument.range`

- Added interfaces — `DoubleRangeProvider`, `IntegerRangeProvider`, `RangeProvider`

### `io.papermc.paper.command.brigadier.argument.resolvers`

- Added interfaces — `ArgumentResolver`, `BlockPositionResolver`, `PlayerProfileListResolver`

### `io.papermc.paper.command.brigadier.argument.resolvers.selector`

- Added interfaces — `EntitySelectorArgumentResolver`, `PlayerSelectorArgumentResolver`, `SelectorArgumentResolver`

### `io.papermc.paper.event.block`

- `BlockLockCheckEvent` — added `BlockLockCheckEvent()` · removed `BlockLockCheckEvent()`

### `io.papermc.paper.event.entity`

- Added class — `EntityKnockbackEvent`
- Added enum — `EntityKnockbackEvent.Cause`
- `EntityPushedByEntityAttackEvent` — `class EntityPushedByEntityAttackEvent extends EntityEvent implements Cancellable` → `class EntityPushedByEntityAttackEvent extends EntityKnockbackEvent implements Cancellable` · added `EntityPushedByEntityAttackEvent()` · removed `EntityPushedByEntityAttackEvent()`, `getHandlerList()`, `getHandlers()` · deprecated `getAcceleration()`, `setAcceleration()`

### `io.papermc.paper.plugin.lifecycle.event.types`

- `LifecycleEvents` — added `COMMANDS`

### `io.papermc.paper.registry`

- Added interface — `RegistryAccess`
- `Reference` — `interface Reference<T extends Keyed> extends Keyed` → `@Deprecated interface Reference<T extends Keyed> extends Keyed` · deprecated `create()`, `value()`, `valueOrNull()`
- `RegistryKey` — added 21 fields including `ATTRIBUTE`, `BANNER_PATTERN`, `BLOCK`
- `TypedKey` — changed `create()`

### `io.papermc.paper.registry.keys`

- Added classes — `DamageTypeKeys`, `EnchantmentKeys`, `InstrumentKeys`, `MobEffectKeys`, `WolfVariantKeys`
- `GameEventKeys` — removed `create()`

### `org.bukkit`

- `Bukkit` — deprecated `getRegistry()`
- `Chunk` — added `getPlayersSeeingChunk()`
- `GameMode` — added `isInvulnerable()`
- `Material` — added `asBlockType()`, `asItemType()`, `getCompostChance()`, `getDefaultAttributeModifiers()`, `isCompostable()`
- `Registry` — added `BLOCK`, `ITEM` · deprecated `DAMAGE_TYPE`, `STRUCTURE`, `TRIM_MATERIAL`, `TRIM_PATTERN`, `WOLF_VARIANT`
- `Registry.SimpleRegistry` — added `getType()`
- `Server` — deprecated `getRegistry()`
- `Tag` — deprecated `ITEMS_TOOLS`
- `UnsafeValues` — added `get()` ×2 · removed `isCollidable()` · deprecated `getInternalPotionData()`
- `World` — added `getPlayersSeeingChunk()` ×2

### `org.bukkit.block`

- Added interfaces — `BlockType`, `BlockType.Typed`
- `Chest` — added `isBlocked()`
- `Crafter` — `interface Crafter extends Container,Lootable` → `interface Crafter extends Container,com.destroystokyo.paper.loottable.LootableBlockInventory`
- `EnderChest` — added `isBlocked()`

### `org.bukkit.command`

- `Command` — added `canBeOverriden()`
- `SimpleCommandMap` — added `SimpleCommandMap()` · removed `SimpleCommandMap()`

### `org.bukkit.command.defaults`

- `ReloadCommand` — added `RELOADING_DISABLED_MESSAGE`

### `org.bukkit.damage`

- `DamageType` — added `WIND_CHARGE`

### `org.bukkit.enchantments`

- `Enchantment` — added `getAnvilCost()`

### `org.bukkit.entity`

- `AbstractArrow` — added `setItemStack()` · changed `getItemStack()`
- `AreaEffectCloud` — added `getBasePotionData()`, `setBasePotionData()`
- `Arrow` — added `getBasePotionData()`, `setBasePotionData()`
- `Bogged` — `interface Bogged extends AbstractSkeleton` → `interface Bogged extends AbstractSkeleton,io.papermc.paper.entity.Shearable`
- `Damageable` — added `heal()` ×2
- `ExperienceOrb` — added `getCount()`, `setCount()`
- `Fireball` — added `getAcceleration()`, `setAcceleration()` · removed `setVelocity()` · deprecated `getDirection()`, `getPower()`, `setPower()`
- `FishHook` — added `getTimeUntilBite()`, `resetFishingState()`, `setTimeUntilBite()`
- `LivingEntity` — added `canUseEquipmentSlot()`
- `Mob` — added `setLootTable()`
- `Player` — added `getHAProxyAddress()`, `spawnParticle()` ×2

### `org.bukkit.event.block`

- `BlockExplodeEvent` — added `BlockExplodeEvent()` · removed `BlockExplodeEvent()` · changed `getExplodedBlockState()`

### `org.bukkit.event.entity`

- `EntityDamageByBlockEvent` — added `EntityDamageByBlockEvent()` ×2 · removed `EntityDamageByBlockEvent()` ×2 · changed `getDamagerBlockState()`
- `EntityDeathEvent` — added `EntityDeathEvent()` ×2, `getDamageSource()` · removed `EntityDeathEvent()` ×2
- `PlayerDeathEvent` — added `PlayerDeathEvent()` ×8 · removed `PlayerDeathEvent()` ×8

### `org.bukkit.event.inventory`

- `InventoryAction` — deprecated `HOTBAR_MOVE_AND_READD`

### `org.bukkit.event.server`

- `ServerListPingEvent` — deprecated `iterator()`

### `org.bukkit.inventory`

- Added interfaces — `ItemType`, `ItemType.Typed`
- `EquipmentSlot` — added `getOppositeHand()`
- `EquipmentSlotGroup` — added `BODY`
- `ItemFactory` — removed `updateMaterial()`
- `ItemStack` — added `lore()`, `setLore()` · removed `lore()`, `setLore()` · changed `computeTooltipLines()`, `getLore()`, `lore()`
- `RecipeChoice` — added `empty()`, `validate()`
- `RecipeChoice.ExactChoice` — added `validate()`
- `RecipeChoice.MaterialChoice` — added `validate()`

### `org.bukkit.inventory.meta`

- `ItemMeta` — added `getAsComponentString()`, `getTool()`, `hasTool()`, `setTool()`
- `LeatherArmorMeta` — added `isDyed()`
- `PotionMeta` — added `getBasePotionData()`, `setBasePotionData()`

### `org.bukkit.inventory.meta.components`

- Added interfaces — `ToolComponent`, `ToolComponent.ToolRule`

### `org.bukkit.loot`

- `Lootable` — changed `setLootTable()`

### `org.bukkit.packs`

- `DataPackManager` — added `isEnabledByFeature()` ×2

### `org.bukkit.plugin`

- `PluginDescriptionFile` — added `getPaperPluginLoader()`

### `org.bukkit.plugin.java`

- `LibraryLoader` — added `createLoader()`

### `org.bukkit.potion`

- Added class — `PotionData`
- Added enum — `PotionEffectTypeCategory`
- `PotionEffectType` — added `getCategory()`

## Release 1.21

Compared with **1.20.6**.

### `com.destroystokyo.paper`

- Removed enum — `HeightmapType`

### `com.destroystokyo.paper.entity.ai`

- `VanillaGoal` — added `TAMABLE_ANIMAL_PANIC` · removed 86 fields including `ANGER`, `ANGER_OTHER`, `ARROW_ATTACK`

### `com.destroystokyo.paper.event.entity`

- Removed class — `EntityTransformedEvent`
- Removed enum — `EntityTransformedEvent.TransformedReason`

### `com.destroystokyo.paper.event.player`

- Removed classes — `PlayerInitialSpawnEvent`, `PlayerLocaleChangeEvent`

### `com.destroystokyo.paper.inventory`

- Removed class — `ItemStackRecipeChoice`

### `io.papermc.paper.command.brigadier`

- `BasicCommand` — added `canUse()`, `permission()`

### `io.papermc.paper.command.brigadier.argument`

- `ArgumentTypes` — added `finePosition()` ×2

### `io.papermc.paper.command.brigadier.argument.resolvers`

- Added interface — `FinePositionResolver`

### `io.papermc.paper.event.block`

- `BlockLockCheckEvent` — added `BlockLockCheckEvent()` · removed `BlockLockCheckEvent()`

### `io.papermc.paper.event.player`

- `AsyncChatDecorateEvent` — removed `isPreview()`

### `io.papermc.paper.event.world`

- Removed class — `StructureLocateEvent`
- `StructuresLocateEvent` — removed `getConfiguredStructures()`, `setConfiguredStructures()`
- `StructuresLocateEvent.Result` — removed `Result()`, `configuredStructure()`

### `io.papermc.paper.persistence`

- Added interfaces — `PersistentDataContainerView`, `PersistentDataViewHolder`

### `io.papermc.paper.registry`

- Added interface — `RegistryBuilder`
- `RegistryKey` — added `JUKEBOX_SONG`

### `io.papermc.paper.registry.data`

- Added interfaces — `EnchantmentRegistryEntry`, `EnchantmentRegistryEntry.Builder`, `EnchantmentRegistryEntry.EnchantmentCost`, `GameEventRegistryEntry`, `GameEventRegistryEntry.Builder`

### `io.papermc.paper.registry.event`

- Added interfaces — `RegistryEntryAddEvent`, `RegistryEvent`, `RegistryEventProvider`, `RegistryFreezeEvent`, `WritableRegistry`
- Added class — `RegistryEvents`

### `io.papermc.paper.registry.event.type`

- Added interfaces — `RegistryEntryAddConfiguration`, `RegistryEntryAddEventType`

### `io.papermc.paper.registry.keys`

- Added class — `ItemTypeKeys`
- `DamageTypeKeys` — added `CAMPFIRE`

### `io.papermc.paper.registry.keys.tags`

- Added classes — `EnchantmentTagKeys`, `ItemTypeTagKeys`

### `io.papermc.paper.registry.set`

- Added interfaces — `RegistryKeySet`, `RegistrySet`, `RegistryValueSet`

### `io.papermc.paper.registry.tag`

- Added interfaces — `Tag`, `TagKey`

### `io.papermc.paper.tag`

- `EntityTags` — deprecated `WATER_BASED`

### `io.papermc.paper.world.structure`

- Removed class — `ConfiguredStructure`

### `org.bukkit`

- Added enums — `ExplosionResult`, `ServerLinks.Type`
- Added interfaces — `JukeboxSong`, `ServerLinks`, `ServerLinks.ServerLink`
- `Bukkit` — added `getServerLinks()` · removed `createVanillaChunkData()`
- `Effect` — removed 11 fields including `BOOK_PAGE_TURNED`, `COMPOSTER_COMPOSTS`, `ENDER_DRAGON_DESTROYS_BLOCK` · deprecated `ENDEREYE_LAUNCH`
- `FeatureFlag` — deprecated `UPDATE_121`
- `GameEvent` — added `getRange()`, `getVibrationLevel()`
- `Location` — removed `toHighestLocation()`
- `MinecraftExperimental.Requires` — removed `UPDATE_1_21`
- `Registry` — added `get()` ×2, `getOrThrow()` ×2, `getTag()`, `hasTag()`, `JUKEBOX_SONG` · removed `CONFIGURED_STRUCTURE` · deprecated `BANNER_PATTERN`, `ENCHANTMENT`
- `Registry.SimpleRegistry` — added `getTag()`, `hasTag()`
- `Server` — added `getServerLinks()` · removed `createVanillaChunkData()`
- `Sound` — removed `BLOCK_TRIAL_SPAWNER_AMBIENT_CHARGED`, `BLOCK_TRIAL_SPAWNER_CHARGE_ACTIVATE`
- `Tag` — added `AIR`, `MOB_INTERACTABLE_DOORS` · removed `ITEMS_MUSIC_DISCS`
- `UnsafeValues` — added `createEmptyStack()`, `getTag()` · deprecated `getBlockTranslationKey()`, `getCreativeCategory()`, `getDefaultAttributeModifiers()`, `getItemTranslationKey()`, `getTimingsServerName()`, `reportTimings()`
- `World` — removed `doesBedWork()`, `doesRespawnAnchorWork()`, `getHighestBlockAt()` ×2, `getHighestBlockYAt()` ×2, `hasBedrockCeiling()`, `hasSkylight()`, `isUltrawarm()`
- `WorldBorder` — removed `isInBounds()`

### `org.bukkit.attribute`

- `AttributeInstance` — added `getModifier()`, `removeModifier()` · deprecated `getModifier()`, `removeModifier()`
- `AttributeModifier` — `class AttributeModifier implements ConfigurationSerializable` → `class AttributeModifier implements ConfigurationSerializable,Keyed` · added `AttributeModifier()` ×2, `getKey()` · deprecated `AttributeModifier()` ×4, `getUniqueId()`

### `org.bukkit.block`

- `CreatureSpawner` — `interface CreatureSpawner extends TileState` → `interface CreatureSpawner extends TileState,Spawner` · removed `addPotentialSpawn()` ×2, `getDelay()`, `getMaxNearbyEntities()`, `getMaxSpawnDelay()`, `getMinSpawnDelay()`, `getPotentialSpawns()`, `getRequiredPlayerRange()`, `getSpawnCount()`, `getSpawnRange()`, `getSpawnedEntity()`, `getSpawnedType()`, `isActivated()`, `resetTimer()`, `setDelay()`, `setMaxNearbyEntities()`, `setMaxSpawnDelay()`, `setMinSpawnDelay()`, `setPotentialSpawns()`, `setRequiredPlayerRange()`, `setSpawnCount()`, `setSpawnRange()`, `setSpawnedEntity()`, `setSpawnedItem()`, `setSpawnedType()`
- `TrialSpawner` — added `getCooldownLength()`, `getNormalConfiguration()`, `getOminousConfiguration()`, `getRequiredPlayerRange()`, `getTrackedEntities()`, `getTrackedPlayers()`, `isOminous()`, `isTrackingEntity()`, `isTrackingPlayer()`, `setCooldownLength()`, `setOminous()`, `setRequiredPlayerRange()`, `startTrackingEntity()`, `startTrackingPlayer()`, `stopTrackingEntity()`, `stopTrackingPlayer()`

### `org.bukkit.block.banner`

- `PatternType` — `enum PatternType implements Keyed` → `interface PatternType extends OldEnum<PatternType>,Keyed` · added `valueOf()`, `values()` · changed 43 fields including `BASE`, `BORDER`, `BRICKS`

### `org.bukkit.command`

- `BufferedCommandSender` — `class BufferedCommandSender implements MessageCommandSender` → `@Deprecated class BufferedCommandSender implements MessageCommandSender`
- `Command` — deprecated `getTimingName()`, `timings`
- `MessageCommandSender` — `interface MessageCommandSender extends CommandSender` → `@Deprecated interface MessageCommandSender extends CommandSender`

### `org.bukkit.damage`

- `DamageType` — added `CAMPFIRE`

### `org.bukkit.enchantments`

- `Enchantment` — added `getActiveSlotGroups()`, `translationKey()` · deprecated `getDamageIncrease()`, `isTreasure()` · changed `getActiveSlots()`

### `org.bukkit.entity`

- Added interface — `Shearable`
- `AbstractArrow` — added `getWeapon()`, `setShooter()`, `setWeapon()` · deprecated `getKnockbackStrength()`, `setKnockbackStrength()`, `setShotFromCrossbow()`
- `Bogged` — `interface Bogged extends AbstractSkeleton,io.papermc.paper.entity.Shearable` → `interface Bogged extends AbstractSkeleton,Shearable,io.papermc.paper.entity.Shearable`
- `Cat.Type` — `enum Type implements Keyed` → `interface Type extends OldEnum<Type>,Keyed` · added `valueOf()`, `values()` · removed `getKey()` · changed 11 fields including `ALL_BLACK`, `BLACK`, `BRITISH_SHORTHAIR`
- `Creeper` — added `getIgniter()`, `ignite()`
- `Frog.Variant` — `enum Variant implements Keyed` → `interface Variant extends OldEnum<Variant>,Keyed` · added `valueOf()`, `values()` · removed `getKey()` · changed `COLD`, `TEMPERATE`, `WARM`
- `HumanEntity` — deprecated `setWindowProperty()`
- `Player` — added `sendLinks()`
- `Sheep` — `interface Sheep extends Animals,Colorable,io.papermc.paper.entity.Shearable` → `interface Sheep extends Animals,Colorable,Shearable,io.papermc.paper.entity.Shearable` · removed `isSheared()`, `setSheared()`
- `Villager.Profession` — `enum Profession implements Keyed,net.kyori.adventure.translation.Translatable` → `interface Profession extends OldEnum<Profession>,Keyed,net.kyori.adventure.translation.Translatable` · added `valueOf()`, `values()` · removed `getKey()` · changed `translationKey()`, 15 fields including `ARMORER`, `BUTCHER`, `CARTOGRAPHER`
- `Villager.Type` — `enum Type implements Keyed` → `interface Type extends OldEnum<Type>,Keyed` · added `valueOf()`, `values()` · removed `getKey()` · changed `DESERT`, `JUNGLE`, `PLAINS`, `SAVANNA`, `SNOW`, `SWAMP`, `TAIGA`

### `org.bukkit.entity.minecart`

- `SpawnerMinecart` — `interface SpawnerMinecart extends Minecart` → `interface SpawnerMinecart extends Minecart,Spawner`

### `org.bukkit.event.block`

- Added class — `CrafterCraftEvent`
- `BlockExplodeEvent` — added `BlockExplodeEvent()`, `getExplosionResult()` · removed `BlockExplodeEvent()` ×2

### `org.bukkit.event.enchantment`

- `PrepareItemEnchantEvent` — added `PrepareItemEnchantEvent()`, `getView()` · removed `PrepareItemEnchantEvent()`

### `org.bukkit.event.entity`

- Added class — `TrialSpawnerSpawnEvent`
- `EntityCombustByBlockEvent` — added `EntityCombustByBlockEvent()` · deprecated `EntityCombustByBlockEvent()`
- `EntityCombustByEntityEvent` — added `EntityCombustByEntityEvent()` · deprecated `EntityCombustByEntityEvent()`
- `EntityCombustEvent` — added `EntityCombustEvent()`, `setDuration()` · deprecated `EntityCombustEvent()`, `setDuration()` · changed `getDuration()`
- `EntityExplodeEvent` — added `EntityExplodeEvent()`, `getExplosionResult()` · removed `EntityExplodeEvent()`
- `EntityPortalEnterEvent` — `class EntityPortalEnterEvent extends EntityEvent` → `class EntityPortalEnterEvent extends EntityEvent implements org.bukkit.event.Cancellable` · added `EntityPortalEnterEvent()`, `getPortalType()`, `isCancelled()`, `setCancelled()` · deprecated `EntityPortalEnterEvent()`
- `EntityPortalEvent` — added `EntityPortalEvent()` ×2, `getCanCreatePortal()`, `getCreationRadius()`, `setCanCreatePortal()`, `setCreationRadius()` · removed `EntityPortalEvent()`
- `EntityPotionEffectEvent.Cause` — deprecated `PATROL_CAPTAIN`

### `org.bukkit.event.inventory`

- `PrepareAnvilEvent` — added `PrepareAnvilEvent()`, `getView()` · removed `PrepareAnvilEvent()`
- `TradeSelectEvent` — added `TradeSelectEvent()`, `getView()` · removed `TradeSelectEvent()`

### `org.bukkit.event.player`

- Added class — `PlayerLinksSendEvent`
- `PlayerItemMendEvent` — added `PlayerItemMendEvent()` · removed `PlayerItemMendEvent()` · deprecated `getDurabilityToXpOperation()`, `setDurabilityToXpOperation()`

### `org.bukkit.generator`

- `ChunkGenerator` — removed `createVanillaChunkData()`

### `org.bukkit.inventory`

- `AnvilInventory` — deprecated `getMaximumRepairCost()`, `getRenameText()`, `getRepairCost()`, `getRepairCostAmount()`, `setMaximumRepairCost()`, `setRepairCost()`, `setRepairCostAmount()`
- `InventoryView` — `[abstract] class InventoryView` → `interface InventoryView` · changed `close()`, `convertSlot()`, `countSlots()`, `getBottomInventory()`, `getCursor()`, `getInventory()`, `getOriginalTitle()`, `getPlayer()`, `getSlotType()`, `getTitle()`, `getTopInventory()`, `getType()`, `setCursor()`, `setProperty()`, `setTitle()`, `title()`
- `InventoryView.Property` — `enum Property` → `@Deprecated enum Property`
- `ItemStack` — `class ItemStack implements Cloneable,ConfigurationSerializable,Translatable,net.kyori.adventure.text.event.HoverEventSource<net.kyori.adventure.text.event.HoverEvent.ShowItem>,net.kyori.adventure.translation.Translatable` → `class ItemStack implements Cloneable,ConfigurationSerializable,Translatable,net.kyori.adventure.text.event.HoverEventSource<net.kyori.adventure.text.event.HoverEvent.ShowItem>,net.kyori.adventure.translation.Translatable,io.papermc.paper.persistence.PersistentDataViewHolder` · added `getMaxItemUseDuration()`, `getPersistentDataContainer()`, `of()` ×2 · deprecated `getMaxItemUseDuration()`
- `ItemType` — added `getItemRarity()`, `MUSIC_DISC_CREATOR`, `MUSIC_DISC_CREATOR_MUSIC_BOX`, `MUSIC_DISC_PRECIPICE` · changed `SHIELD`

### `org.bukkit.inventory.meta`

- Added interface — `ShieldMeta`
- `Damageable` — added `hasDamageValue()`, `resetDamage()`
- `ItemMeta` — added `getJukeboxPlayable()`, `hasJukeboxPlayable()`, `setJukeboxPlayable()`

### `org.bukkit.inventory.meta.components`

- Added interface — `JukeboxPlayableComponent`
- `FoodComponent` — added `getUsingConvertsTo()`, `setUsingConvertsTo()`

### `org.bukkit.inventory.view`

- Added interfaces — `AnvilView`, `BeaconView`, `BrewingStandView`, `CrafterView`, `EnchantmentView`, `FurnaceView`, `LecternView`, `LoomView`
- Added interfaces — `MerchantView`, `StonecutterView`

### `org.bukkit.loot`

- `LootContext` — deprecated `getLootingModifier()`
- `LootContext.Builder` — deprecated `lootingModifier()`

### `org.bukkit.map`

- `MapCursor.Type` — `enum Type implements Keyed` → `interface Type extends OldEnum<Type>,Keyed` · added `valueOf()`, `values()` · removed `getKey()` · changed 35 fields including `BANNER_BLACK`, `BANNER_BLUE`, `BANNER_BROWN`

### `org.bukkit.persistence`

- `PersistentDataContainer` — `interface PersistentDataContainer` → `interface PersistentDataContainer extends io.papermc.paper.persistence.PersistentDataContainerView` · removed `copyTo()`, `get()`, `getAdapterContext()`, `getKeys()`, `getOrDefault()`, `has()` ×2, `isEmpty()`, `serializeToBytes()`
- `PersistentDataHolder` — `interface PersistentDataHolder` → `interface PersistentDataHolder extends io.papermc.paper.persistence.PersistentDataViewHolder`

### `org.bukkit.plugin`

- `Plugin` — added `getDataPath()`

### `org.bukkit.plugin.messaging`

- `Messenger` — changed `MAX_MESSAGE_SIZE`

### `org.bukkit.spawner`

- Added interfaces — `BaseSpawner`, `Spawner`, `TrialSpawnerConfiguration`

### `org.bukkit.util`

- Added interface — `OldEnum`

## Release 1.21.1

Compared with **1.21**.

### `com.destroystokyo.paper`

- Added interface — `Namespaced`
- Added class — `NamespacedTag`
- `ClientOption.ChatVisibility` — changed `NAMES`
- `ParticleBuilder` — added `color()`

### `com.destroystokyo.paper.entity.ai`

- `GoalKey` — `class GoalKey<T extends Mob>` → `[final] class GoalKey<T extends Mob>`

### `com.destroystokyo.paper.event.executor.asm`

- `ASMEventExecutorGenerator` — `class ASMEventExecutorGenerator` → `[final] class ASMEventExecutorGenerator`

### `com.destroystokyo.paper.profile`

- `ProfileProperty` — `class ProfileProperty` → `[final] class ProfileProperty`

### `com.destroystokyo.paper.util`

- `SneakyThrow` — `class SneakyThrow` → `[final] class SneakyThrow`

### `io.papermc.paper.block`

- Added interface — `TileStateInventoryHolder`

### `io.papermc.paper.datapack`

- Added interface — `DatapackSource`
- `Datapack` — added `computeDisplayName()`, `getDescription()`, `getRequiredFeatures()`, `getSource()`, `getTitle()`, `isRequired()`
- `DatapackManager` — added `getPack()`, `refreshPacks()`

### `io.papermc.paper.entity`

- Added interface — `Leashable`

### `io.papermc.paper.event.block`

- `BlockLockCheckEvent` — added `BlockLockCheckEvent()` · removed `BlockLockCheckEvent()`

### `io.papermc.paper.event.player`

- Added class — `PlayerInsertLecternBookEvent`

### `io.papermc.paper.plugin.lifecycle.event.types`

- Added interface — `TagEventTypeProvider`
- `LifecycleEvents` — added `TAGS`

### `io.papermc.paper.plugin.provider.util`

- `ProviderUtil` — `class ProviderUtil` → `[final] class ProviderUtil`

### `io.papermc.paper.potion`

- `PotionMix` — `class PotionMix implements Keyed` → `[final] class PotionMix implements Keyed`

### `io.papermc.paper.registry`

- `RegistryKey` — added `MENU`

### `io.papermc.paper.registry.keys`

- Added classes — `BannerPatternKeys`, `BlockTypeKeys`, `CatVariantKeys`, `FrogVariantKeys`, `JukeboxSongKeys`, `MapDecorationTypeKeys`, `MenuTypeKeys`, `VillagerProfessionKeys`
- Added class — `VillagerTypeKeys`

### `io.papermc.paper.tag`

- Added interfaces — `PostFlattenTagRegistrar`, `PreFlattenTagRegistrar`, `TagEntry`

### `io.papermc.paper.world.flag`

- Added interfaces — `FeatureDependant`, `FeatureFlagSetHolder`

### `org.bukkit`

- `Art` — deprecated `getKey()`
- `Bukkit` — added `getWorld()`
- `EntityEffect` — deprecated `HURT_BERRY_BUSH`, `HURT_DROWN`, `HURT_EXPLOSION`, `PLAYER_BAD_OMEN_RAID`, `THORNS_HURT`, `WOLF_HEARTS`, `WOLF_SMOKE`
- `FeatureFlag` — added `ALL_FLAGS` · changed `BUNDLE`, `TRADE_REBALANCE`, `UPDATE_121`, `UPDATE_1_20`, `VANILLA`
- `Material` — deprecated `isEnabledByFeature()`
- `NamespacedKey` — `[final] class NamespacedKey implements net.kyori.adventure.key.Key` → `[final] class NamespacedKey implements net.kyori.adventure.key.Key,com.destroystokyo.paper.Namespaced`
- `OfflinePlayer` — `interface OfflinePlayer extends ServerOperator,AnimalTamer,ConfigurationSerializable` → `interface OfflinePlayer extends ServerOperator,AnimalTamer,ConfigurationSerializable,io.papermc.paper.persistence.PersistentDataViewHolder` · added `getPersistentDataContainer()`
- `RegionAccessor` — `interface RegionAccessor extends Keyed` → `interface RegionAccessor extends Keyed,io.papermc.paper.world.flag.FeatureFlagSetHolder`
- `Registry` — added `getOrThrow()`, `MENU`
- `Registry.SimpleRegistry` — added `getOrThrow()`
- `Server` — added `getWorld()` · changed `getWorld()`
- `Sound` — deprecated `getKey()`
- `UnsafeValues` — added `deserializeItemFromJson()`, `serializeItemAsJson()` · removed `getFeatureFlag()`
- `World` — added `createExplosion()`, `getVoidDamageAmount()`, `getVoidDamageMinBuildHeightOffset()`, `isVoidDamageEnabled()`, `setVoidDamageAmount()`, `setVoidDamageEnabled()`, `setVoidDamageMinBuildHeightOffset()` · changed `createExplosion()`

### `org.bukkit.block`

- `Block` — deprecated `isValidTool()`
- `BlockType` — `interface BlockType extends Keyed,Translatable,net.kyori.adventure.translation.Translatable` → `interface BlockType extends Keyed,Translatable,net.kyori.adventure.translation.Translatable,io.papermc.paper.world.flag.FeatureDependant` · added `HEAVY_CORE`, `VAULT` · deprecated `isEnabledByFeature()`, `isInteractable()` · changed 14 fields including `CREEPER_HEAD`, `CREEPER_WALL_HEAD`, `DRAGON_HEAD`
- `BrewingStand` — added `getRecipeBrewTime()`, `setRecipeBrewTime()`
- `ChiseledBookshelf` — `interface ChiseledBookshelf extends TileState,BlockInventoryHolder` → `interface ChiseledBookshelf extends io.papermc.paper.block.TileStateInventoryHolder`
- `Container` — `interface Container extends io.papermc.paper.block.LockableTileState,BlockInventoryHolder` → `interface Container extends io.papermc.paper.block.LockableTileState,io.papermc.paper.block.TileStateInventoryHolder` · removed `getInventory()`, `getSnapshotInventory()`
- `DecoratedPot` — `interface DecoratedPot extends TileState,BlockInventoryHolder,org.bukkit.loot.Lootable` → `interface DecoratedPot extends io.papermc.paper.block.TileStateInventoryHolder,org.bukkit.loot.Lootable`
- `Jukebox` — `interface Jukebox extends TileState,BlockInventoryHolder` → `interface Jukebox extends io.papermc.paper.block.TileStateInventoryHolder`
- `Lectern` — `interface Lectern extends TileState,BlockInventoryHolder` → `interface Lectern extends io.papermc.paper.block.TileStateInventoryHolder` · removed `getInventory()`, `getSnapshotInventory()`
- `Sign` — added `getAllowedEditorUniqueId()`, `setAllowedEditorUniqueId()`

### `org.bukkit.block.data.type`

- Added interfaces — `Skull`, `WallSkull`
- `DecoratedPot` — added `isCracked()`, `setCracked()`

### `org.bukkit.damage`

- `DamageType` — changed `WIND_CHARGE`

### `org.bukkit.enchantments`

- `Enchantment` — added `description()`, `getExclusiveWith()`, `getPrimaryItems()`, `getSupportedItems()`, `getWeight()`

### `org.bukkit.entity`

- `Boat` — `interface Boat extends Vehicle` → `interface Boat extends Vehicle,io.papermc.paper.entity.Leashable`
- `Entity` — added `broadcastHurtAnimation()`
- `EntityType` — `enum EntityType implements Keyed,Translatable,net.kyori.adventure.translation.Translatable` → `enum EntityType implements Keyed,Translatable,net.kyori.adventure.translation.Translatable,io.papermc.paper.world.flag.FeatureDependant` · deprecated `isEnabledByFeature()`
- `HumanEntity` — added `startRiptideAttack()`
- `LivingEntity` — added `setRiptiding()`
- `Mob` — `interface Mob extends LivingEntity,Lootable` → `interface Mob extends LivingEntity,Lootable,io.papermc.paper.entity.Leashable`
- `Player` — added `sendEntityEffect()`

### `org.bukkit.event.block`

- Added classes — `BlockDispenseLootEvent`, `VaultDisplayItemEvent`
- `BrewingStartEvent` — added `getBrewingTime()`, `getRecipeBrewTime()`, `setBrewingTime()`, `setRecipeBrewTime()` · deprecated `getTotalBrewTime()`, `setTotalBrewTime()`

### `org.bukkit.event.inventory`

- `InventoryType` — added `getMenuType()`

### `org.bukkit.event.player`

- `PlayerCommandPreprocessEvent` — deprecated `setPlayer()`

### `org.bukkit.generator`

- `WorldInfo` — `interface WorldInfo` → `interface WorldInfo extends io.papermc.paper.world.flag.FeatureFlagSetHolder`

### `org.bukkit.inventory`

- Added interfaces — `MenuType`, `MenuType.Typed`
- `InventoryView` — deprecated `getOriginalTitle()`, `setTitle()`
- `ItemFactory` — added `enchantWithLevels()`
- `ItemStack` — added `deserializeItemsFromBytes()`, `enchantWithLevels()`, `serializeItemsAsBytes()` ×2
- `ItemType` — `interface ItemType extends Keyed,Translatable,net.kyori.adventure.translation.Translatable` → `interface ItemType extends Keyed,Translatable,net.kyori.adventure.translation.Translatable,io.papermc.paper.world.flag.FeatureDependant` · deprecated `isEnabledByFeature()`

### `org.bukkit.inventory.meta`

- `CompassMeta` — added `clearLodestone()`, `isLodestoneCompass()`
- `FireworkMeta` — added `hasPower()`
- `ItemMeta` — added `getCanDestroy()`, `getCanPlaceOn()`, `getDestroyableKeys()`, `getPlaceableKeys()`, `hasDestroyableKeys()`, `hasPlaceableKeys()`, `setCanDestroy()`, `setCanPlaceOn()`, `setDestroyableKeys()`, `setPlaceableKeys()`

### `org.bukkit.inventory.view`

- `AnvilView` — added `bypassEnchantmentLevelRestriction()`, `bypassesEnchantmentLevelRestriction()`, `getTopInventory()`
- `BeaconView` — added `getTopInventory()`
- `BrewingStandView` — added `getRecipeBrewTime()`, `getTopInventory()`, `setRecipeBrewTime()`
- `CrafterView` — added `getTopInventory()`
- `EnchantmentView` — added `getTopInventory()`, `setEnchantmentSeed()`
- `FurnaceView` — added `getTopInventory()`
- `LecternView` — added `getTopInventory()`
- `LoomView` — added `getTopInventory()`
- `MerchantView` — added `getTopInventory()`
- `StonecutterView` — added `getTopInventory()`

### `org.bukkit.plugin.messaging`

- `ChannelNameTooLongException` — added `ChannelNameTooLongException()` · removed `ChannelNameTooLongException()`

### `org.bukkit.potion`

- `PotionEffectType` — `[abstract] class PotionEffectType implements Keyed,Translatable,net.kyori.adventure.translation.Translatable` → `[abstract] class PotionEffectType implements Keyed,Translatable,net.kyori.adventure.translation.Translatable,io.papermc.paper.world.flag.FeatureDependant`
- `PotionType` — `enum PotionType implements Keyed` → `enum PotionType implements Keyed,io.papermc.paper.world.flag.FeatureDependant`

### `org.bukkit.util.io`

- `BukkitObjectInputStream` — `class BukkitObjectInputStream extends ObjectInputStream` → `@Deprecated class BukkitObjectInputStream extends ObjectInputStream`
- `BukkitObjectOutputStream` — `class BukkitObjectOutputStream extends ObjectOutputStream` → `@Deprecated class BukkitObjectOutputStream extends ObjectOutputStream`

## Release 1.21.3

Compared with **1.21.1**.

### `com.destroystokyo.paper`

- Added enum — `ClientOption.ParticleVisibility`
- `ClientOption` — added `PARTICLE_VISIBILITY`
- `ClientOption.ChatVisibility` — deprecated `UNKNOWN`

### `com.destroystokyo.paper.entity.ai`

- `VanillaGoal` — added `VALIDATE_FLOWER`, `VALIDATE_HIVE`

### `com.destroystokyo.paper.event.player`

- `PlayerClientOptionsChangeEvent` — added `getParticleVisibility()`, `hasParticleVisibilityChanged()`

### `io.papermc.paper.block`

- Added interfaces — `BlockPredicate`, `BlockPredicate.Builder`

### `io.papermc.paper.datacomponent`

- Added interfaces — `BuildableDataComponent`, `DataComponentBuilder`, `DataComponentType`, `DataComponentType.NonValued`, `DataComponentType.Valued`
- Added class — `DataComponentTypes`

### `io.papermc.paper.datacomponent.item`

- Added interfaces — `BannerPatternLayers`, `BannerPatternLayers.Builder`, `BlockItemDataProperties`, `BlockItemDataProperties.Builder`, `BundleContents`, `BundleContents.Builder`, `ChargedProjectiles`, `ChargedProjectiles.Builder`
- Added interfaces — `Consumable`, `Consumable.Builder`, `CustomModelData`, `DamageResistant`, `DeathProtection`, `DeathProtection.Builder`, `DyedItemColor`, `DyedItemColor.Builder`
- Added interfaces — `Enchantable`, `Equippable`, `Equippable.Builder`, `Fireworks`, `Fireworks.Builder`, `FoodProperties`, `FoodProperties.Builder`, `ItemAdventurePredicate`
- Added interfaces — `ItemAdventurePredicate.Builder`, `ItemArmorTrim`, `ItemArmorTrim.Builder`, `ItemAttributeModifiers`, `ItemAttributeModifiers.Builder`, `ItemAttributeModifiers.Entry`, `ItemContainerContents`, `ItemContainerContents.Builder`
- Added interfaces — `ItemEnchantments`, `ItemEnchantments.Builder`, `ItemLore`, `ItemLore.Builder`, `JukeboxPlayable`, `JukeboxPlayable.Builder`, `LodestoneTracker`, `LodestoneTracker.Builder`
- Added interfaces — `MapDecorations`, `MapDecorations.Builder`, `MapDecorations.DecorationEntry`, `MapId`, `MapItemColor`, `MapItemColor.Builder`, `OminousBottleAmplifier`, `PotDecorations`
- Added interfaces — `PotDecorations.Builder`, `PotionContents`, `PotionContents.Builder`, `Repairable`, `ResolvableProfile`, `ResolvableProfile.Builder`, `SeededContainerLoot`, `SeededContainerLoot.Builder`
- Added interfaces — `ShownInTooltip`, `ShownInTooltip.Builder`, `SuspiciousStewEffects`, `SuspiciousStewEffects.Builder`, `Tool`, `Tool.Builder`, `Tool.Rule`, `Unbreakable`
- Added interfaces — `Unbreakable.Builder`, `UseCooldown`, `UseCooldown.Builder`, `UseRemainder`, `WritableBookContent`, `WritableBookContent.Builder`, `WrittenBookContent`, `WrittenBookContent.Builder`

### `io.papermc.paper.datacomponent.item.consumable`

- Added interfaces — `ConsumeEffect`, `ConsumeEffect.ApplyStatusEffects`, `ConsumeEffect.ClearAllStatusEffects`, `ConsumeEffect.PlaySound`, `ConsumeEffect.RemoveStatusEffects`, `ConsumeEffect.TeleportRandomly`
- Added enum — `ItemUseAnimation`

### `io.papermc.paper.entity`

- `TeleportFlag.Relative` — deprecated `PITCH`, `X`, `Y`, `YAW`, `Z`

### `io.papermc.paper.event.player`

- Added class — `PlayerItemGroupCooldownEvent`
- `PlayerItemCooldownEvent` — `class PlayerItemCooldownEvent extends PlayerEvent implements Cancellable` → `class PlayerItemCooldownEvent extends PlayerItemGroupCooldownEvent` · added `PlayerItemCooldownEvent()` · removed `PlayerItemCooldownEvent()`, `getCooldown()`, `getHandlerList()`, `getHandlers()`, `isCancelled()`, `setCancelled()`, `setCooldown()`

### `io.papermc.paper.item`

- Added enum — `MapPostProcessing`

### `io.papermc.paper.registry`

- `RegistryKey` — added `DATA_COMPONENT_TYPE`
- `TypedKey` — `[sealed] interface TypedKey<T> extends Keyed permits TypedKeyImpl` → `[sealed] interface TypedKey<T> extends Key permits TypedKeyImpl`

### `io.papermc.paper.registry.data`

- Added interfaces — `PaintingVariantRegistryEntry`, `PaintingVariantRegistryEntry.Builder`

### `io.papermc.paper.registry.event`

- `RegistryEvents` — added `PAINTING_VARIANT`

### `io.papermc.paper.registry.keys`

- Added classes — `AttributeKeys`, `FluidKeys`, `PaintingVariantKeys`, `SoundEventKeys`
- `BiomeKeys` — added `PALE_GARDEN`
- `BlockTypeKeys` — added 24 fields including `CREAKING_HEART`, `PALE_HANGING_MOSS`, `PALE_MOSS_BLOCK`
- `DamageTypeKeys` — added `ENDER_PEARL`, `MACE_SMASH`
- `EnchantmentKeys` — added `create()`
- `GameEventKeys` — added `create()`
- `InstrumentKeys` — added `create()`
- `ItemTypeKeys` — added 42 fields including `BLACK_BUNDLE`, `BLUE_BUNDLE`, `BORDURE_INDENTED_BANNER_PATTERN`

### `io.papermc.paper.registry.keys.tags`

- Added classes — `BannerPatternTagKeys`, `BiomeTagKeys`, `BlockTypeTagKeys`, `CatVariantTagKeys`, `DamageTypeTagKeys`, `FluidTagKeys`, `GameEventTagKeys`, `InstrumentTagKeys`
- Added classes — `PaintingVariantTagKeys`, `StructureTagKeys`
- `ItemTypeTagKeys` — added 24 fields including `BREWING_FUEL`, `BUNDLES`, `DIAMOND_TOOL_MATERIALS`

### `io.papermc.paper.text`

- Added interface — `Filtered`

### `org.bukkit`

- Added interface — `Input`
- Added class — `Particle.TargetColor`
- `Art` — `enum Art implements Keyed` → `interface Art extends OldEnum<Art>,Keyed` · added `assetId()`, `author()`, `key()`, `title()`, `valueOf()`, `values()` · deprecated `getById()`, `getByName()`, `getId()` · changed 50 fields including `ALBAN`, `AZTEC`, `AZTEC2`
- `Bukkit` — added `getPauseWhenEmptyTime()`, `isGlobalTickThread()`, `isOwnedByCurrentRegion()`, `setPauseWhenEmptyTime()`
- `FeatureFlag` — added `MINECART_IMPROVEMENTS`, `REDSTONE_EXPERIMENTS`, `WINTER_DROP` · deprecated `BUNDLE`
- `Fluid` — `enum Fluid implements Keyed` → `interface Fluid extends OldEnum<Fluid>,Keyed` · added `valueOf()`, `values()` · removed `getKey()` · changed `EMPTY`, `FLOWING_LAVA`, `FLOWING_WATER`, `LAVA`, `WATER`
- `GameRule` — added `DISABLE_PLAYER_MOVEMENT_CHECK`, `MINECART_MAX_SPEED`
- `Material` — added `getDefaultData()`, `getDefaultDataTypes()`, `hasDefaultData()`
- `MinecraftExperimental.Requires` — removed `BUNDLE`
- `MusicInstrument` — added `key()` · changed `translationKey()`
- `Registry` — added `DATA_COMPONENT_TYPE` · deprecated `ART`, `BIOME`, `INSTRUMENT`
- `Registry.SimpleRegistry` — `[static, final] class SimpleRegistry<T extends Enum<T> & Keyed> implements Registry<T>` → `class SimpleRegistry<T extends Enum<T> & Keyed> implements Registry<T>` · removed `getTag()`, `hasTag()`
- `Server` — added `allowPausing()`, `getPauseWhenEmptyTime()`, `isGlobalTickThread()`, `isOwnedByCurrentRegion()`, `isPaused()`, `setPauseWhenEmptyTime()`
- `Sound` — `enum Sound implements Keyed,net.kyori.adventure.sound.Sound.Type` → `interface Sound extends OldEnum<Sound>,Keyed,net.kyori.adventure.sound.Sound.Type` · added `valueOf()`, `values()`, 27 fields including `BLOCK_CREAKING_HEART_BREAK`, `BLOCK_CREAKING_HEART_FALL`, `BLOCK_CREAKING_HEART_HIT` · removed `ENTITY_GOAT_SCREAMING_HORN_BREAK`, `ITEM_GOAT_HORN_PLAY` · changed `key()`, 1,609 fields including `AMBIENT_BASALT_DELTAS_ADDITIONS`, `AMBIENT_BASALT_DELTAS_LOOP`, `AMBIENT_BASALT_DELTAS_MOOD`
- `Tag` — added 24 fields including `BATS_SPAWNABLE_ON`, `ITEMS_BREWING_FUEL`, `ITEMS_BUNDLES`
- `UnsafeValues` — added `getCustomBiome()` · removed `getTag()`, `getTimingsServerName()`, `reportTimings()` · deprecated `getBiomeKey()`, `getTranslationKey()`, `setBiomeKey()`
- `World` — added `getChunkAtAsync()`, `getChunksAtAsync()` · changed `getChunkAtAsync()`

### `org.bukkit.advancement`

- Added interfaces — `AdvancementRequirement`, `AdvancementRequirements`
- `Advancement` — added `getRequirements()`

### `org.bukkit.attribute`

- `Attribute` — `enum Attribute implements Keyed,Translatable,net.kyori.adventure.translation.Translatable` → `interface Attribute extends OldEnum<Attribute>,Keyed,Translatable,net.kyori.adventure.translation.Translatable` · added `valueOf()`, `values()`, 32 fields including `ARMOR`, `ARMOR_TOUGHNESS`, `ATTACK_DAMAGE` · removed `getKey()`, `getTranslationKey()`, `translationKey()`, 31 fields including `GENERIC_ARMOR`, `GENERIC_ARMOR_TOUGHNESS`, `GENERIC_ATTACK_DAMAGE`

### `org.bukkit.block`

- Added interface — `CreakingHeart`
- `Biome` — `enum Biome implements Keyed,net.kyori.adventure.translation.Translatable` → `interface Biome extends OldEnum<Biome>,Keyed,net.kyori.adventure.translation.Translatable` · added `valueOf()`, `values()`, `PALE_GARDEN` · removed `getKey()` · changed `translationKey()`, 65 fields including `BADLANDS`, `BAMBOO_JUNGLE`, `BASALT_DELTAS`
- `BlockType` — added 24 fields including `CREAKING_HEART`, `PALE_HANGING_MOSS`, `PALE_MOSS_BLOCK`
- `Lockable` — added `setLockItem()` · deprecated `getLock()`, `setLock()`

### `org.bukkit.block.banner`

- `PatternType` — added `key()`

### `org.bukkit.block.data.type`

- Added interfaces — `CreakingHeart`, `HangingMoss`, `MossyCarpet`
- Added enums — `CreakingHeart.Creaking`, `MossyCarpet.Height`
- `Vault` — added `getVaultState()`, `setVaultState()` · deprecated `getTrialSpawnerState()`, `setTrialSpawnerState()`

### `org.bukkit.damage`

- `DamageType` — added `ENDER_PEARL`, `MACE_SMASH`

### `org.bukkit.entity`

- Added interfaces — `Creaking`, `CreakingTransient`
- Added enum — `Salmon.Variant`
- `Boat` — deprecated `getBoatType()`, `setBoatType()`
- `Boat.Type` — `enum Type` → `@Deprecated enum Type`
- `Dolphin` — `interface Dolphin extends WaterMob` → `interface Dolphin extends Ageable,WaterMob`
- `EntityType` — removed `BOAT`, `CHEST_BOAT`
- `HumanEntity` — added `getCooldown()`, `hasCooldown()`, `setCooldown()`
- `Minecart` — `interface Minecart extends Vehicle` → `interface Minecart extends Vehicle,io.papermc.paper.entity.Frictional`
- `Player` — added `getCurrentInput()`, `getEnderPearls()`, `getPlayerListOrder()`, `setPlayerListOrder()`
- `Salmon` — added `getVariant()`, `setVariant()`
- `Squid` — `interface Squid extends WaterMob` → `interface Squid extends Ageable,WaterMob`
- `Zombie` — deprecated `supportsBreakingDoors()`

### `org.bukkit.entity.boat`

- Added interfaces — `AcaciaBoat`, `AcaciaChestBoat`, `BambooChestRaft`, `BambooRaft`, `BirchBoat`, `BirchChestBoat`, `CherryBoat`, `CherryChestBoat`
- Added interfaces — `DarkOakBoat`, `DarkOakChestBoat`, `JungleBoat`, `JungleChestBoat`, `MangroveBoat`, `MangroveChestBoat`, `OakBoat`, `OakChestBoat`
- Added interfaces — `PaleOakBoat`, `PaleOakChestBoat`, `SpruceBoat`, `SpruceChestBoat`

### `org.bukkit.entity.minecart`

- `ExplosiveMinecart` — `interface ExplosiveMinecart extends Minecart` → `interface ExplosiveMinecart extends Minecart,Explosive`

### `org.bukkit.event.player`

- Added class — `PlayerInputEvent`

### `org.bukkit.generator.structure`

- `Structure` — added `key()`

### `org.bukkit.inventory`

- Added class — `TransmuteRecipe`
- `ItemStack` — added `getData()`, `getDataOrDefault()`, `getDataTypes()`, `hasData()`, `isDataOverridden()`, `matchesWithoutData()` ×2, `resetData()`, `setData()` ×3, `unsetData()`
- `ItemType` — added `getDefaultData()`, `getDefaultDataTypes()`, `hasDefaultData()`, 42 fields including `BLACK_BUNDLE`, `BLUE_BUNDLE`, `BORDURE_INDENTED_BANNER_PATTERN`

### `org.bukkit.inventory.meta`

- `ItemMeta` — added `getDamageResistant()`, `getEnchantable()`, `getEquippable()`, `getItemModel()`, `getTooltipStyle()`, `getUseCooldown()`, `getUseRemainder()`, `hasDamageResistant()`, `hasEnchantable()`, `hasEquippable()`, `hasItemModel()`, `hasTooltipStyle()`, `hasUseCooldown()`, `hasUseRemainder()`, `isGlider()`, `setDamageResistant()`, `setEnchantable()`, `setEquippable()`, `setGlider()`, `setItemModel()`, `setTooltipStyle()`, `setUseCooldown()`, `setUseRemainder()` · deprecated `isFireResistant()`, `setFireResistant()`
- `PotionMeta` — added `getCustomName()`, `getCustomPotionName()`, `hasCustomName()`, `hasCustomPotionName()`, `setCustomName()`, `setCustomPotionName()`

### `org.bukkit.inventory.meta.components`

- Added interfaces — `EquippableComponent`, `UseCooldownComponent`
- Removed interface — `FoodComponent.FoodEffect`
- `FoodComponent` — removed `addEffect()`, `getEatSeconds()`, `getEffects()`, `getUsingConvertsTo()`, `setEatSeconds()`, `setEffects()`, `setUsingConvertsTo()`

### `org.bukkit.inventory.meta.trim`

- `TrimMaterial` — added `key()`
- `TrimPattern` — added `key()`

### `org.bukkit.loot`

- `LootTables` — removed `EMPTY`

### `org.bukkit.plugin`

- `SimplePluginManager` — deprecated `useTimings()`

### `org.bukkit.tag`

- Added class — `DamageTypeTags`

## Release 1.21.4

Compared with **1.21.3**. This is Ghe’s minimum supported release.

### `com.destroystokyo.paper`

- `MaterialTags` — added `COMMAND_BLOCKS`

### `com.destroystokyo.paper.entity.ai`

- `VanillaGoal` — changed `HOLD_GROUND_ATTACK`

### `com.destroystokyo.paper.event.entity`

- `SkeletonHorseTrapEvent` — removed `SkeletonHorseTrapEvent()`

### `com.destroystokyo.paper.event.executor`

- Removed classes — `MethodHandleEventExecutor`, `StaticMethodHandleEventExecutor`

### `com.destroystokyo.paper.event.executor.asm`

- Removed classes — `ASMEventExecutorGenerator`, `SafeClassDefiner`
- Removed interface — `ClassDefiner`

### `com.destroystokyo.paper.event.player`

- `PlayerArmorChangeEvent` — added `getSlot()` · deprecated `getSlotType()`
- `PlayerArmorChangeEvent.SlotType` — `enum SlotType` → `@Deprecated enum SlotType`
- `PlayerClientOptionsChangeEvent` — removed `PlayerClientOptionsChangeEvent()`

### `com.destroystokyo.paper.event.profile`

- `ProfileWhitelistVerifyEvent` — removed `ProfileWhitelistVerifyEvent()`

### `com.destroystokyo.paper.event.server`

- `PaperServerListPingEvent` — removed `PaperServerListPingEvent()`

### `io.papermc.paper`

- Added interface — `InternalAPIBridge`

### `io.papermc.paper.command.brigadier`

- `CommandRegistrationFlag` — deprecated `FLATTEN_ALIASES`
- `CommandSourceStack` — added `withExecutor()`, `withLocation()`

### `io.papermc.paper.command.brigadier.argument`

- `ArgumentTypes` — added `rotation()`
- `CustomArgumentType` — added `parse()`
- `CustomArgumentType.Converted` — added `convert()`, `parse()`

### `io.papermc.paper.command.brigadier.argument.resolvers`

- Added interface — `RotationResolver`

### `io.papermc.paper.datacomponent.item`

- Added interface — `CustomModelData.Builder`
- `CustomModelData` — added `colors()`, `customModelData()`, `flags()`, `floats()`, `strings()` · removed `customModelData()`, `id()`
- `Equippable` — added `assetId()` · removed `model()`
- `Equippable.Builder` — added `assetId()` · removed `model()`

### `io.papermc.paper.datapack`

- Added enum — `Datapack.Position`
- Added interfaces — `DatapackRegistrar`, `DatapackRegistrar.Configurer`, `DiscoveredDatapack`
- `Datapack` — `interface Datapack` → `interface Datapack extends DiscoveredDatapack` · removed `getCompatibility()`, `getDescription()`, `getName()`, `getRequiredFeatures()`, `getSource()`, `getTitle()`, `isRequired()`
- `DatapackSource` — added `PLUGIN`

### `io.papermc.paper.entity`

- Added enum — `EntitySerializationFlag`
- Added interface — `PlayerGiveResult`

### `io.papermc.paper.event.entity`

- Added classes — `EntityAttemptSmashAttackEvent`, `EntityEffectTickEvent`, `EntityEquipmentChangedEvent`
- Added interface — `EntityEquipmentChangedEvent.EquipmentChange`

### `io.papermc.paper.event.executor`

- Added class — `EventExecutorFactory`

### `io.papermc.paper.event.packet`

- Added class — `ClientTickEndEvent`

### `io.papermc.paper.event.player`

- Added class — `PlayerClientLoadedWorldEvent`

### `io.papermc.paper.math`

- Added interface — `Rotation`

### `io.papermc.paper.plugin.lifecycle.event.types`

- `LifecycleEvents` — added `DATAPACK_DISCOVERY`

### `io.papermc.paper.plugin.loader.library.impl`

- `MavenLibraryResolver` — added `MAVEN_CENTRAL_DEFAULT_MIRROR`

### `io.papermc.paper.raytracing`

- Added interface — `PositionedRayTraceConfigurationBuilder`
- Added enum — `RayTraceTarget`

### `io.papermc.paper.registry`

- Added interface — `RegistryBuilderFactory`
- `RegistryKey` — added `tagKey()` ×2, `typedKey()` ×2
- `TypedKey` — added `create()`

### `io.papermc.paper.registry.data`

- Added interfaces — `BannerPatternRegistryEntry`, `BannerPatternRegistryEntry.Builder`, `DamageTypeRegistryEntry`, `DamageTypeRegistryEntry.Builder`, `InlinedRegistryBuilderProvider`

### `io.papermc.paper.registry.event`

- `RegistryEvents` — added `BANNER_PATTERN`, `DAMAGE_TYPE`
- `WritableRegistry` — added `registerWith()` · changed `register()`

### `io.papermc.paper.registry.keys`

- `BlockTypeKeys` — added 11 fields including `CHISELED_RESIN_BRICKS`, `CLOSED_EYEBLOSSOM`, `OPEN_EYEBLOSSOM`
- `ItemTypeKeys` — added 10 fields including `CHISELED_RESIN_BRICKS`, `CLOSED_EYEBLOSSOM`, `OPEN_EYEBLOSSOM`
- `SoundEventKeys` — added 15 fields including `BLOCK_EYEBLOSSOM_CLOSE`, `BLOCK_EYEBLOSSOM_CLOSE_LONG`, `BLOCK_EYEBLOSSOM_IDLE`
- `TrimMaterialKeys` — added `RESIN`

### `io.papermc.paper.registry.keys.tags`

- Added class — `EntityTypeTagKeys`
- `BlockTypeTagKeys` — added `BEE_ATTRACTIVE` · removed `TALL_FLOWERS`
- `ItemTypeTagKeys` — added `DROWNED_PREFERRED_WEAPONS`, `PIGLIN_PREFERRED_WEAPONS`, `PILLAGER_PREFERRED_WEAPONS`, `SKELETON_PREFERRED_WEAPONS`, `WITHER_SKELETON_DISLIKED_WEAPONS` · removed `FLOWERS`, `TALL_FLOWERS`, `TRIM_TEMPLATES`

### `io.papermc.paper.registry.tag`

- `TagKey` — added `create()`

### `org.bukkit`

- Removed class — `Particle.TargetColor`
- Added classes — `Particle.Trail`, `Registry.NotARegistry`
- `Art` — added `create()`
- `Bukkit` — added `createMerchant()`, `restart()` · deprecated `createMerchant()`, `setSpawnRadius()`, `spigot()`
- `EntityEffect` — added `getApplicableClasses()` · deprecated `getApplicable()`, 12 fields including `BODY_BREAK`, `CAT_TAME_FAIL`, `CAT_TAME_SUCCESS`
- `FeatureFlag` — deprecated `WINTER_DROP`
- `Location` — added `addRotation()` ×2, `setRotation()` ×2, `subtractRotation()` ×2
- `MinecraftExperimental.Requires` — removed `WINTER_DROP`
- `Registry` — added `get()` ×2, `getOrThrow()`, `getTag()`, `getTags()`, `hasTag()`, `size()`, `MOB_EFFECT`, `SOUND_EVENT` · removed `get()` ×2, `getOrThrow()`, `getTag()`, `hasTag()` · deprecated `ADVANCEMENT`, `BOSS_BARS` · changed `getKey()`, `getOrThrow()`, `DATA_COMPONENT_TYPE`
- `Registry.SimpleRegistry` — `class SimpleRegistry<T extends Enum<T> & Keyed> implements Registry<T>` → `class SimpleRegistry<T extends Enum<T> & Keyed> extends NotARegistry<T>` · added `size()` · removed `getKey()`, `getOrThrow()`, `stream()`
- `Server` — added `createMerchant()`, `restart()`, `sendPlainMessage()`, `sendRichMessage()` ×2 · deprecated `createMerchant()`, `setSpawnRadius()`, `spigot()` · changed `shouldSendChatPreviews()`
- `Server.Spigot` — deprecated `getBukkitConfig()`, `getConfig()`, `getPaperConfig()`, `getSpigotConfig()`, `restart()`
- `Sound` — added 15 fields including `BLOCK_EYEBLOSSOM_CLOSE`, `BLOCK_EYEBLOSSOM_CLOSE_LONG`, `BLOCK_EYEBLOSSOM_IDLE`
- `Tag` — added `BEE_ATTRACTIVE`, `ITEMS_DROWNED_PREFERRED_WEAPONS`, `ITEMS_PIGLIN_PREFERRED_WEAPONS`, `ITEMS_PILLAGER_PREFERRED_WEAPONS`, `ITEMS_SKELETON_PREFERRED_WEAPONS`, `ITEMS_STONE_CRAFTING_MATERIALS`, `ITEMS_WITHER_SKELETON_DISLIKED_WEAPONS` · removed `ITEMS_TRIM_TEMPLATES`, `TALL_FLOWERS` · deprecated `ITEMS_FURNACE_MATERIALS`
- `UnsafeValues` — added `deserializeEntity()`, `get()`, `getSpawnEggLayerColor()`, `serializeEntity()` ×2 · removed `get()`, `getDamageEffect()`, `getSpawnEggLayerColor()`, `serializeEntity()` · changed `deserializeEntity()` ×2
- `World` — added `rayTrace()`, `save()` · changed `regenerateChunk()`, `save()`

### `org.bukkit.block`

- `BlockType` — added `createBlockDataStates()`, 11 fields including `CHISELED_RESIN_BRICKS`, `CLOSED_EYEBLOSSOM`, `OPEN_EYEBLOSSOM`
- `BlockType.Typed` — added `createBlockDataStates()`
- `Skull` — added `customName()` ×2
- `TrialSpawner` — added `getCooldownEnd()`, `getNextSpawnAttempt()`, `setCooldownEnd()`, `setNextSpawnAttempt()`
- `Vault` — added `addRewardedPlayer()`, `getActivationRange()`, `getConnectedPlayers()`, `getDeactivationRange()`, `getDisplayedItem()`, `getDisplayedLootTable()`, `getKeyItem()`, `getLootTable()`, `getNextStateUpdateTime()`, `getRewardedPlayers()`, `hasConnectedPlayer()`, `hasRewardedPlayer()`, `removeRewardedPlayer()`, `setActivationRange()`, `setDeactivationRange()`, `setDisplayedItem()`, `setDisplayedLootTable()`, `setKeyItem()`, `setLootTable()`, `setNextStateUpdateTime()`

### `org.bukkit.block.data.type`

- Removed enum — `CreakingHeart.Creaking`
- Added interface — `ResinClump`
- `CreakingHeart` — added `isActive()`, `isNatural()`, `setActive()`, `setNatural()` · removed `getCreaking()`, `setCreaking()`

### `org.bukkit.entity`

- Removed interface — `CreakingTransient`
- `AbstractArrow` — added `getAttachedBlocks()` · deprecated `getAttachedBlock()`
- `Bogged` — added `isSheared()`, `setSheared()`
- `Creaking` — added `activate()`, `deactivate()`, `getHome()`, `isActive()`
- `Entity` — added `lookAt()` ×2, `spawnAt()` · removed `spawnAt()`
- `EntityType` — removed `CREAKING_TRANSIENT`
- `HumanEntity` — added `dropItem()` ×8, `getPotentialRespawnLocation()` · deprecated `openAnvil()`, `openCartographyTable()`, `openEnchanting()`, `openGrindstone()`, `openLoom()`, `openMerchant()` ×2, `openSmithingTable()`, `openStonecutter()`, `openWorkbench()` · changed `getPotentialBedLocation()`
- `Panda` — removed `isSitting()`, `setSitting()`
- `Player` — added `getDeathScreenScore()`, `give()` ×3, `lookAt()`, `setDeathScreenScore()` · removed `lookAt()` ×3
- `Sheep` — added `isSheared()`, `setSheared()`
- `Sittable` — `interface Sittable` → `interface Sittable extends Entity`
- `Turtle` — changed `isDigging()`

### `org.bukkit.entity.minecart`

- `ExplosiveMinecart` — added `getExplosionSpeedFactor()`, `setExplosionSpeedFactor()`

### `org.bukkit.event.entity`

- `EntityRemoveEvent` — `@Deprecated class EntityRemoveEvent extends EntityEvent` → `class EntityRemoveEvent extends EntityEvent`

### `org.bukkit.event.player`

- `PlayerChangedMainHandEvent` — added `getNewMainHand()` · deprecated `getMainHand()`
- `PlayerRespawnEvent` — added `PlayerRespawnEvent()`, `isMissingRespawnBlock()` · removed `PlayerRespawnEvent()`

### `org.bukkit.event.server`

- `ServerListPingEvent` — deprecated `ServerListPingEvent()`

### `org.bukkit.generator`

- `ChunkGenerator.ChunkData` — added `getHeight()`

### `org.bukkit.inventory`

- `InventoryView` — added `open()`
- `ItemStack` — added `copyDataFrom()`, `editPersistentDataContainer()`, `effectiveName()`
- `ItemType` — added 10 fields including `CHISELED_RESIN_BRICKS`, `CLOSED_EYEBLOSSOM`, `OPEN_EYEBLOSSOM`
- `MenuType` — added `create()` · removed `create()` · changed `typed()` ×2, 25 fields including `ANVIL`, `BEACON`, `BLAST_FURNACE`
- `MenuType.Typed` — `interface Typed<V extends InventoryView> extends MenuType` → `interface Typed<V extends InventoryView,B extends InventoryViewBuilder<V>> extends MenuType` · added `builder()`, `create()` ×2 · removed `create()`

### `org.bukkit.inventory.meta`

- `ItemMeta` — added `customName()` ×2, `getCustomModelDataComponent()`, `hasCustomName()`, `setCustomModelDataComponent()` · changed `displayName()` ×2, `hasDisplayName()`

### `org.bukkit.inventory.meta.components`

- Added interface — `CustomModelDataComponent`

### `org.bukkit.inventory.meta.trim`

- `TrimMaterial` — added `RESIN`

### `org.bukkit.inventory.view.builder`

- Added interfaces — `InventoryViewBuilder`, `LocationInventoryViewBuilder`, `MerchantInventoryViewBuilder`

### `org.bukkit.plugin`

- `EventExecutor` — removed `eventExecutorMap`

### `org.bukkit.plugin.java`

- `JavaPlugin` — added `registerCommand()` ×4

## Release 1.21.5

Compared with **1.21.4**.

### `com.destroystokyo.paper.event.player`

- `PlayerPostRespawnEvent` — `class PlayerPostRespawnEvent extends PlayerEvent` → `class PlayerPostRespawnEvent extends AbstractRespawnEvent` · added `PlayerPostRespawnEvent()` · removed `PlayerPostRespawnEvent()`, `isBedSpawn()`

### `com.destroystokyo.paper.util`

- `VersionFetcher` — added `getVersionMessage()` · changed `getVersionMessage()`
- `VersionFetcher.DummyVersionFetcher` — added `getVersionMessage()` · removed `getVersionMessage()`

### `io.papermc.paper`

- `InternalAPIBridge` — added `constructLegacyCustomBiome()`, `createCombatEntry()` ×2

### `io.papermc.paper.configuration`

- Added interface — `ServerConfiguration`

### `io.papermc.paper.datacomponent`

- Added interfaces — `DataComponentHolder`, `DataComponentView`
- `DataComponentTypes` — added 31 fields including `AXOLOTL_VARIANT`, `BLOCKS_ATTACKS`, `BREAK_SOUND` · removed `HIDE_ADDITIONAL_TOOLTIP`, `HIDE_TOOLTIP` · changed `UNBREAKABLE`

### `io.papermc.paper.datacomponent.item`

- Added interfaces — `BlocksAttacks`, `BlocksAttacks.Builder`, `TooltipDisplay`, `TooltipDisplay.Builder`, `Weapon`, `Weapon.Builder`
- Removed interfaces — `ShownInTooltip`, `ShownInTooltip.Builder`, `Unbreakable`, `Unbreakable.Builder`
- `DyedItemColor` — `interface DyedItemColor extends ShownInTooltip<DyedItemColor>` → `interface DyedItemColor` · added `dyedItemColor()` · removed `dyedItemColor()`
- `DyedItemColor.Builder` — `interface Builder extends ShownInTooltip.Builder<Builder>,DataComponentBuilder<DyedItemColor>` → `interface Builder extends DataComponentBuilder<DyedItemColor>`
- `Equippable` — added `equipOnInteract()`
- `Equippable.Builder` — added `equipOnInteract()`
- `ItemAdventurePredicate` — `interface ItemAdventurePredicate extends ShownInTooltip<ItemAdventurePredicate>` → `interface ItemAdventurePredicate`
- `ItemAdventurePredicate.Builder` — `interface Builder extends ShownInTooltip.Builder<Builder>,DataComponentBuilder<ItemAdventurePredicate>` → `interface Builder extends DataComponentBuilder<ItemAdventurePredicate>`
- `ItemArmorTrim` — `interface ItemArmorTrim extends ShownInTooltip<ItemArmorTrim>` → `interface ItemArmorTrim` · removed `itemArmorTrim()`
- `ItemArmorTrim.Builder` — `interface Builder extends ShownInTooltip.Builder<Builder>,DataComponentBuilder<ItemArmorTrim>` → `interface Builder extends DataComponentBuilder<ItemArmorTrim>`
- `ItemAttributeModifiers` — `interface ItemAttributeModifiers extends ShownInTooltip<ItemAttributeModifiers>` → `interface ItemAttributeModifiers`
- `ItemAttributeModifiers.Builder` — `interface Builder extends ShownInTooltip.Builder<Builder>,DataComponentBuilder<ItemAttributeModifiers>` → `interface Builder extends DataComponentBuilder<ItemAttributeModifiers>`
- `ItemEnchantments` — `interface ItemEnchantments extends ShownInTooltip<ItemEnchantments>` → `interface ItemEnchantments` · added `itemEnchantments()` · removed `itemEnchantments()`
- `ItemEnchantments.Builder` — `interface Builder extends ShownInTooltip.Builder<Builder>,DataComponentBuilder<ItemEnchantments>` → `interface Builder extends DataComponentBuilder<ItemEnchantments>`
- `JukeboxPlayable` — `interface JukeboxPlayable extends ShownInTooltip<JukeboxPlayable>` → `interface JukeboxPlayable`
- `JukeboxPlayable.Builder` — `interface Builder extends ShownInTooltip.Builder<JukeboxPlayable.Builder>,DataComponentBuilder<JukeboxPlayable>` → `interface Builder extends DataComponentBuilder<JukeboxPlayable>`
- `PotionContents` — added `allEffects()`, `computeEffectiveColor()`
- `Tool` — added `canDestroyBlocksInCreative()`
- `Tool.Builder` — added `canDestroyBlocksInCreative()`

### `io.papermc.paper.datacomponent.item.blocksattacks`

- Added interfaces — `DamageReduction`, `DamageReduction.Builder`, `ItemDamageFunction`, `ItemDamageFunction.Builder`

### `io.papermc.paper.event.block`

- Added class — `VaultChangeStateEvent`

### `io.papermc.paper.event.entity`

- Added class — `FishHookStateChangeEvent`

### `io.papermc.paper.event.packet`

- Added class — `UncheckedSignChangeEvent`

### `io.papermc.paper.event.player`

- Added classes — `AbstractRespawnEvent`, `PlayerMapFilledEvent`, `PlayerPickBlockEvent`, `PlayerPickEntityEvent`
- `PlayerPickItemEvent` — `class PlayerPickItemEvent extends PlayerEvent implements Cancellable` → `[abstract] class PlayerPickItemEvent extends PlayerEvent implements Cancellable` · added `isIncludeData()` · removed `PlayerPickItemEvent()`

### `io.papermc.paper.plugin.loader.library.impl`

- `MavenLibraryResolver` — removed `MAVEN_CENTRAL_DEFAULT_MIRROR`

### `io.papermc.paper.registry`

- `RegistryKey` — added `CHICKEN_VARIANT`, `COW_VARIANT`, `PIG_VARIANT`, `WOLF_SOUND_VARIANT`

### `io.papermc.paper.registry.data`

- Added interfaces — `CatTypeRegistryEntry`, `CatTypeRegistryEntry.Builder`, `ChickenVariantRegistryEntry`, `ChickenVariantRegistryEntry.Builder`, `CowVariantRegistryEntry`, `CowVariantRegistryEntry.Builder`, `FrogVariantRegistryEntry`, `FrogVariantRegistryEntry.Builder`
- Added interfaces — `PigVariantRegistryEntry`, `PigVariantRegistryEntry.Builder`, `WolfVariantRegistryEntry`, `WolfVariantRegistryEntry.Builder`
- Added enums — `ChickenVariantRegistryEntry.Model`, `CowVariantRegistryEntry.Model`, `PigVariantRegistryEntry.Model`

### `io.papermc.paper.registry.data.client`

- Added interface — `ClientTextureAsset`

### `io.papermc.paper.registry.event`

- `RegistryEvents` — added `CAT_VARIANT`, `CHICKEN_VARIANT`, `COW_VARIANT`, `FROG_VARIANT`, `PIG_VARIANT`, `WOLF_VARIANT`

### `io.papermc.paper.registry.keys`

- Added classes — `ChickenVariantKeys`, `CowVariantKeys`, `DataComponentTypeKeys`, `PigVariantKeys`, `WolfSoundVariantKeys`
- `BlockTypeKeys` — added 9 fields including `BUSH`, `CACTUS_FLOWER`, `FIREFLY_BUSH`
- `CatVariantKeys` — added `create()`
- `FrogVariantKeys` — added `create()`
- `ItemTypeKeys` — added 11 fields including `BLUE_EGG`, `BROWN_EGG`, `BUSH`
- `SoundEventKeys` — added 52 fields including `BLOCK_CACTUS_FLOWER_BREAK`, `BLOCK_CACTUS_FLOWER_PLACE`, `BLOCK_DEADBUSH_IDLE` · removed `ENTITY_WOLF_HOWL`

### `io.papermc.paper.registry.keys.tags`

- Removed class — `CatVariantTagKeys`
- `BiomeTagKeys` — added `SPAWNS_COLD_VARIANT_FARM_ANIMALS`, `SPAWNS_WARM_VARIANT_FARM_ANIMALS`
- `BlockTypeTagKeys` — added `CAMELS_SPAWNABLE_ON`, `DRY_VEGETATION_MAY_PLACE_ON`, `EDIBLE_FOR_SHEEP`, `PLAYS_AMBIENT_DESERT_BLOCK_SOUNDS`, `REPLACEABLE_BY_MUSHROOMS`, `SWORD_INSTANTLY_MINES` · removed `DEAD_BUSH_MAY_PLACE_ON`
- `EntityTypeTagKeys` — added `CAN_EQUIP_SADDLE`, `CAN_WEAR_HORSE_ARMOR`
- `ItemTypeTagKeys` — added `BOOK_CLONING_TARGET`, `EGGS`, `FLOWERS`

### `io.papermc.paper.world.damagesource`

- Added interfaces — `CombatEntry`, `CombatTracker`, `FallLocationType`

### `org.bukkit`

- `Bukkit` — added `createCommandSender()`, `getServerConfig()` · removed `createCommandSender()` · changed `motd()`, `permissionMessage()`
- `EntityEffect` — deprecated `SHIELD_BLOCK`, `SHIELD_BREAK`
- `GameRule` — `[final] class GameRule<T> implements net.kyori.adventure.translation.Translatable` → `[final] class GameRule<T> implements net.kyori.adventure.translation.Translatable,FeatureDependant` · added `ALLOW_FIRE_TICKS_AWAY_FROM_PLAYER`, `TNT_EXPLODES`
- `JukeboxSong` — changed 19 fields including `BLOCKS`, `CAT`, `CHIRP`
- `Material` — deprecated `isEmpty()`
- `MusicInstrument` — added `description()`, `getDuration()`, `getRange()`, `getSound()`
- `OfflinePlayer` — added `getRespawnLocation()` · changed `getBedSpawnLocation()`, `getRespawnLocation()`
- `Raid` — deprecated `getId()`
- `Registry` — added `getTagValues()`, `keyStream()` · deprecated `CAT_VARIANT`, `FROG_VARIANT` · changed `MEMORY_MODULE_TYPE`
- `Registry.NotARegistry` — added `keyStream()`
- `Registry.SimpleRegistry` — added `keyStream()`
- `Server` — added `getServerConfig()` · changed `broadcast()` ×2, `broadcastMessage()`
- `Sound` — added 52 fields including `BLOCK_CACTUS_FLOWER_BREAK`, `BLOCK_CACTUS_FLOWER_PLACE`, `BLOCK_DEADBUSH_IDLE` · removed `ENTITY_WOLF_HOWL`
- `Tag` — added 83 fields including `CAMELS_SPAWNABLE_ON`, `DRIPSTONE_REPLACEABLE_BLOCKS`, `DRY_VEGETATION_MAY_PLACE_ON` · removed `CLUSTER_MAX_HARVESTABLES`, `FREEZE_IMMUNE_WEARABLES`, `IGNORED_BY_PIGLIN_BABIES` · deprecated `DEAD_BUSH_MAY_PLACE_ON`, `DRIPSTONE_REPLACEABLE`, `ITEMS_NOTE_BLOCK_TOP_INSTRUMENTS`
- `UnsafeValues` — added `deserializeStack()`, `serializeStack()` · removed `getCustomBiome()`
- `World` — added `hasBonusChest()`
- `WorldCreator` — added `bonusChest()` ×2

### `org.bukkit.block`

- Added enum — `Orientation`
- Added interfaces — `TestBlock`, `TestInstanceBlock`
- `Bell` — changed `ring()` ×3
- `Block` — added `isSuffocating()`
- `BlockState` — added `getDrops()` ×2, `isSuffocating()` · removed `getDrops()` ×2 · changed `getDrops()`
- `BlockType` — added 9 fields including `BUSH`, `CACTUS_FLOWER`, `FIREFLY_BUSH` · changed `PINK_PETALS`

### `org.bukkit.block.data`

- Added interface — `Segmentable`

### `org.bukkit.block.data.type`

- Added enums — `CreakingHeart.State`, `TestBlock.Mode`
- Added interfaces — `FlowerBed`, `LeafLitter`, `TestBlock`
- `CaveVinesPlant` — added `hasBerries()` · changed `isBerries()`
- `Crafter` — added `setOrientation()` · removed `setOrientation()` · changed `getOrientation()`
- `Crafter.Orientation` — `enum Orientation` → `@Deprecated enum Orientation`
- `CreakingHeart` — added `getCreakingHeartState()`, `setCreakingHeartState()` · changed `isActive()`, `setActive()`
- `Jigsaw` — added `setOrientation()` · removed `setOrientation()` · changed `getOrientation()`
- `Jigsaw.Orientation` — `enum Orientation` → `@Deprecated enum Orientation`
- `Jukebox` — added `setHasRecord()`
- `Lectern` — added `setHasBook()`
- `MossyCarpet` — added `setHeight()` · removed `setHeight()` · changed `getHeight()`
- `MossyCarpet.Height` — `enum Height` → `@Deprecated enum Height`
- `PinkPetals` — `interface PinkPetals extends Directional` → `@Deprecated interface PinkPetals extends FlowerBed` · removed `getFlowerAmount()`, `getMaximumFlowerAmount()`, `getMinimumFlowerAmount()`, `setFlowerAmount()`
- `SculkSensor` — added `getSculkSensorPhase()`, `setSculkSensorPhase()` · changed `getPhase()`, `setPhase()`
- `Switch` — added `getAttachedFace()`, `setAttachedFace()` · changed `getFace()`, `setFace()`
- `Vault` — changed `getTrialSpawnerState()`, `setTrialSpawnerState()`

### `org.bukkit.command.defaults`

- `VersionCommand` — `class VersionCommand extends BukkitCommand` → `@Deprecated class VersionCommand extends BukkitCommand`

### `org.bukkit.damage`

- `DamageType` — changed 49 fields including `ARROW`, `BAD_RESPAWN_POINT`, `CACTUS`

### `org.bukkit.enchantments`

- `EnchantmentTarget` — `enum EnchantmentTarget` → `@Deprecated enum EnchantmentTarget`

### `org.bukkit.entity`

- Added interfaces — `AbstractCow`, `Chicken.Variant`, `Cow.Variant`, `Pig.Variant`, `Wolf.SoundVariant`
- Added enum — `Armadillo.State`
- `Armadillo` — added `getState()`, `rollOut()`, `rollUp()`
- `Chicken` — added `getVariant()`, `setVariant()`
- `Cow` — `interface Cow extends Animals` → `interface Cow extends AbstractCow` · added `getVariant()`, `setVariant()`
- `Entity` — `interface Entity extends Metadatable,CommandSender,Nameable,PersistentDataHolder,net.kyori.adventure.text.event.HoverEventSource<net.kyori.adventure.text.event.HoverEvent.ShowEntity>,net.kyori.adventure.sound.Sound.Emitter` → `interface Entity extends Metadatable,CommandSender,Nameable,PersistentDataHolder,net.kyori.adventure.text.event.HoverEventSource<net.kyori.adventure.text.event.HoverEvent.ShowEntity>,net.kyori.adventure.sound.Sound.Emitter,DataComponentView` · added `getPickItemStack()`, `getVisualFire()`, `isTrackedBy()`, `setVisualFire()` · deprecated `isVisualFire()`, `setVisualFire()` · changed `isInBubbleColumn()`, `isInWaterOrBubbleColumn()`, `isInWaterOrRain()`, `isInWaterOrRainOrBubbleColumn()`
- `EntityType` — removed `POTION`
- `FishHook` — added `retrieve()`
- `HumanEntity` — added `getCooldown()`, `setCooldown()` · deprecated `getPotentialRespawnLocation()` · changed `closeInventory()`
- `LingeringPotion` — `@Deprecated interface LingeringPotion extends ThrownPotion` → `interface LingeringPotion extends ThrownPotion`
- `LivingEntity` — added `getCombatTracker()` · removed `isInvisible()`, `setInvisible()`
- `MushroomCow` — `interface MushroomCow extends Cow,io.papermc.paper.entity.Shearable` → `interface MushroomCow extends AbstractCow,io.papermc.paper.entity.Shearable`
- `Phantom` — added `setAnchorLocation()` · removed `setAnchorLocation()` · changed `getAnchorLocation()`, `getSpawningEntity()`
- `Pig` — added `getVariant()`, `setVariant()`
- `Player` — added `openVirtualSign()` · removed `getBedSpawnLocation()` · changed `getRespawnLocation()`, `kick()`, `sendBlockChanges()`
- `SkeletonHorse` — changed `isTrap()`, `setTrap()`
- `SplashPotion` — `@Deprecated interface SplashPotion extends ThrownPotion` → `interface SplashPotion extends ThrownPotion`
- `Villager` — added `restock()`, `updateDemand()`
- `Wolf` — added `getSoundVariant()`, `setSoundVariant()`

### `org.bukkit.entity.memory`

- `MemoryKey` — added 17 fields including `ATE_RECENTLY`, `ATTACK_COOLING_DOWN`, `CANT_REACH_WALK_TARGET_SINCE` · changed `getByKey()`, `values()`

### `org.bukkit.event.block`

- `BlockCookEvent` — added `BlockCookEvent()` · removed `BlockCookEvent()`
- `BlockDamageEvent` — added `BlockDamageEvent()` · removed `BlockDamageEvent()`
- `BlockEvent` — removed `BlockEvent()`
- `BlockPistonEvent` — removed `BlockPistonEvent()`
- `BlockShearEntityEvent` — added `BlockShearEntityEvent()`, `setDrops()` · removed `BlockShearEntityEvent()`, `setDrops()` · changed `getDrops()`

### `org.bukkit.event.entity`

- `EntityDamageEvent.DamageCause` — deprecated `DRAGON_BREATH`
- `EntityDeathEvent` — `class EntityDeathEvent extends EntityEvent implements org.bukkit.event.Cancellable` → `class EntityDeathEvent extends EntityEvent implements Cancellable`
- `EntityEvent` — removed `EntityEvent()`
- `EntityPortalEnterEvent` — `class EntityPortalEnterEvent extends EntityEvent implements org.bukkit.event.Cancellable` → `class EntityPortalEnterEvent extends EntityEvent implements Cancellable` · added `EntityPortalEnterEvent()` · removed `EntityPortalEnterEvent()`
- `EntityPortalEvent` — added `EntityPortalEvent()` · removed `EntityPortalEvent()` · changed `getPortalType()`
- `EntityUnleashEvent` — `class EntityUnleashEvent extends EntityEvent implements org.bukkit.event.Cancellable` → `class EntityUnleashEvent extends EntityEvent implements Cancellable`
- `FoodLevelChangeEvent` — deprecated `FoodLevelChangeEvent()`
- `PigZapEvent` — `class PigZapEvent extends com.destroystokyo.paper.event.entity.EntityZapEvent implements Cancellable` → `class PigZapEvent extends EntityZapEvent implements Cancellable`
- `PlayerDeathEvent` — added `PlayerDeathEvent()` ×4, `deathMessage()`, `deathScreenMessageOverride()` ×2, `getShowDeathMessages()`, `setShowDeathMessages()` · removed `PlayerDeathEvent()` ×4, `deathMessage()` · changed `deathMessage()`
- `SheepDyeWoolEvent` — `class SheepDyeWoolEvent extends io.papermc.paper.event.entity.EntityDyeEvent implements Cancellable` → `class SheepDyeWoolEvent extends EntityDyeEvent`

### `org.bukkit.event.inventory`

- `InventoryOpenEvent` — added `titleOverride()` · removed `titleOverride()` · changed `titleOverride()`

### `org.bukkit.event.player`

- `AsyncPlayerPreLoginEvent` — added `disallow()`, `kickMessage()` · removed `disallow()`, `kickMessage()` · changed `kickMessage()`
- `PlayerAdvancementDoneEvent` — deprecated `PlayerAdvancementDoneEvent()`
- `PlayerChannelEvent` — removed `PlayerChannelEvent()`
- `PlayerEvent` — removed `PlayerEvent()` ×2
- `PlayerGameModeChangeEvent` — added `cancelMessage()` · removed `cancelMessage()` · changed `cancelMessage()`
- `PlayerJoinEvent` — added `PlayerJoinEvent()`, `joinMessage()` · removed `PlayerJoinEvent()`, `joinMessage()` · changed `joinMessage()`
- `PlayerKickEvent` — added `PlayerKickEvent()` ×2, `leaveMessage()`, `reason()` · removed `PlayerKickEvent()` ×2, `leaveMessage()`, `reason()` · changed `leaveMessage()`, `reason()`
- `PlayerLocaleChangeEvent` — changed `locale()`
- `PlayerLoginEvent` — added `disallow()`, `kickMessage()` · removed `disallow()`, `kickMessage()` · changed `kickMessage()`
- `PlayerPortalEvent` — changed `getRelativeTeleportationFlags()`
- `PlayerPreLoginEvent` — added `disallow()`, `kickMessage()` · removed `disallow()`, `kickMessage()` · changed `kickMessage()`
- `PlayerQuitEvent` — added `PlayerQuitEvent()` ×2, `quitMessage()` · removed `PlayerQuitEvent()` ×2, `quitMessage()` · changed `quitMessage()`
- `PlayerRespawnEvent` — `class PlayerRespawnEvent extends PlayerEvent` → `class PlayerRespawnEvent extends AbstractRespawnEvent` · added `PlayerRespawnEvent()` · removed `PlayerRespawnEvent()` ×2, `getRespawnFlags()`, `getRespawnLocation()`, `getRespawnReason()`, `isAnchorSpawn()`, `isBedSpawn()`, `isMissingRespawnBlock()`
- `PlayerShearEntityEvent` — added `PlayerShearEntityEvent()`, `setDrops()` · removed `PlayerShearEntityEvent()`, `setDrops()` · changed `getDrops()`
- `PlayerTeleportEvent` — added `PlayerTeleportEvent()` · removed `PlayerTeleportEvent()` · changed `getRelativeTeleportationFlags()`
- `PlayerTeleportEvent.TeleportCause` — deprecated `CHORUS_FRUIT`

### `org.bukkit.event.server`

- `BroadcastMessageEvent` — added `BroadcastMessageEvent()` ×2, `message()` · removed `BroadcastMessageEvent()` ×2, `message()` · changed `message()`
- `PluginEvent` — removed `PluginEvent()`
- `ServerListPingEvent` — added `ServerListPingEvent()` ×2, `motd()` · removed `ServerListPingEvent()` ×2, `motd()` · changed `motd()`
- `ServiceEvent` — removed `ServiceEvent()`
- `TabCompleteEvent` — added `TabCompleteEvent()` · removed `TabCompleteEvent()` · changed `getLocation()`

### `org.bukkit.event.vehicle`

- `VehicleBlockCollisionEvent` — added `VehicleBlockCollisionEvent()` · removed `VehicleBlockCollisionEvent()` · changed `getVelocity()`
- `VehicleCollisionEvent` — removed `VehicleCollisionEvent()` · changed `getHandlerList()`, `getHandlers()`
- `VehicleEvent` — removed `VehicleEvent()`

### `org.bukkit.event.weather`

- `WeatherEvent` — removed `WeatherEvent()`

### `org.bukkit.event.world`

- `AsyncStructureGenerateEvent.Cause` — `[static] enum Cause` → `enum Cause`
- `WorldEvent` — removed `WorldEvent()` ×2

### `org.bukkit.inventory`

- `EquipmentSlotGroup` — added `SADDLE`
- `InventoryView` — added `getMenuType()`
- `ItemFlag` — removed `HIDE_ITEM_SPECIFICS` · deprecated `HIDE_ADDITIONAL_TOOLTIP`
- `ItemRarity` — changed `color()`
- `ItemStack` — `class ItemStack implements Cloneable,ConfigurationSerializable,Translatable,net.kyori.adventure.text.event.HoverEventSource<net.kyori.adventure.text.event.HoverEvent.ShowItem>,net.kyori.adventure.translation.Translatable,io.papermc.paper.persistence.PersistentDataViewHolder` → `class ItemStack implements Cloneable,ConfigurationSerializable,Translatable,net.kyori.adventure.text.event.HoverEventSource<net.kyori.adventure.text.event.HoverEvent.ShowItem>,net.kyori.adventure.translation.Translatable,io.papermc.paper.persistence.PersistentDataViewHolder,DataComponentHolder`
- `ItemType` — added 11 fields including `BLUE_EGG`, `BROWN_EGG`, `BUSH`
- `SmithingTrimRecipe` — added `SmithingTrimRecipe()` ×2, `getTrimPattern()` · deprecated `SmithingTrimRecipe()` ×2

### `org.bukkit.inventory.meta`

- `ItemMeta` — added `hasCustomModelDataComponent()` · deprecated `getCustomModelData()`, `hasCustomModelData()`, `setCustomModelData()`
- `PotionMeta` — added `computeEffectiveColor()`, `getAllEffects()`

### `org.bukkit.inventory.meta.components`

- `EquippableComponent` — added `isEquipOnInteract()`, `setEquipOnInteract()`
- `JukeboxPlayableComponent` — changed `isShowInTooltip()`, `setShowInTooltip()`

### `org.bukkit.inventory.meta.trim`

- `TrimMaterial` — changed 11 fields including `AMETHYST`, `COPPER`, `DIAMOND`
- `TrimPattern` — changed 18 fields including `BOLT`, `COAST`, `DUNE`

### `org.bukkit.scoreboard`

- `Scoreboard` — changed `registerNewObjective()` ×6

### `org.bukkit.tag`

- `DamageTypeTags` — added `MACE_SMASH` · removed `BYPASSES_COOLDOWN` · deprecated `IS_MACE_SMASH`

## Release 1.21.6

Compared with **1.21.5**.

### `com.destroystokyo.paper.entity.ai`

- `VanillaGoal` — added 31 fields including `BEE_VALIDATE_FLOWER`, `BEE_VALIDATE_HIVE`, `CREEPER_SWELL` · removed 29 fields including `ABSTRACT_SKELETON_MELEE`, `BEG`, `DEFEND_TRUSTED` · changed `GHAST_LOOK`, `RANDOM_FLOAT_AROUND`

### `io.papermc.paper`

- `InternalAPIBridge` — added `restricted()`

### `io.papermc.paper.command.brigadier`

- `CommandRegistrationFlag` — deprecated `SERVER_ONLY`
- `Commands` — added `restricted()`

### `io.papermc.paper.configuration`

- `ServerConfiguration` — added `isProxyEnabled()`

### `io.papermc.paper.datacomponent`

- `DataComponentHolder` — added `setData()` ×3 · removed `setData()` ×3
- `DataComponentView` — added `hasData()` · removed `hasData()`

### `io.papermc.paper.datacomponent.item`

- `Equippable` — added `canBeSheared()`, `shearSound()`
- `Equippable.Builder` — added `canBeSheared()`, `shearSound()`
- `ItemAttributeModifiers.Builder` — added `addModifier()` ×2 · changed `addModifier()` ×2
- `ItemAttributeModifiers.Entry` — added `display()`

### `io.papermc.paper.datacomponent.item.attribute`

- Added interfaces — `AttributeModifierDisplay`, `AttributeModifierDisplay.Default`, `AttributeModifierDisplay.Hidden`, `AttributeModifierDisplay.OverrideText`

### `io.papermc.paper.plugin.loader.library.impl`

- `MavenLibraryResolver` — added `MAVEN_CENTRAL_DEFAULT_MIRROR`

### `io.papermc.paper.registry.data`

- Added interfaces — `JukeboxSongRegistryEntry`, `JukeboxSongRegistryEntry.Builder`, `SoundEventRegistryEntry`, `SoundEventRegistryEntry.Builder`
- `InlinedRegistryBuilderProvider` — removed `createPaintingVariant()`

### `io.papermc.paper.registry.event`

- Added interface — `RegistryComposeEvent`
- `RegistryEventProvider` — added `compose()` · changed `freeze()`
- `RegistryEvents` — added `JUKEBOX_SONG`
- `RegistryFreezeEvent` — `interface RegistryFreezeEvent<T,B extends RegistryBuilder<T>> extends RegistryEvent<T>` → `@Deprecated interface RegistryFreezeEvent<T,B extends RegistryBuilder<T>> extends RegistryComposeEvent<T,B>` · removed `getOrCreateTag()`, `registry()`

### `io.papermc.paper.registry.holder`

- Added interfaces — `RegistryHolder`, `RegistryHolder.Inlined`, `RegistryHolder.Reference`

### `io.papermc.paper.registry.keys`

- `AttributeKeys` — added `CAMERA_DISTANCE`, `WAYPOINT_RECEIVE_RANGE`, `WAYPOINT_TRANSMIT_RANGE`
- `BlockTypeKeys` — added `DRIED_GHAST`
- `ItemTypeKeys` — added 19 fields including `BLACK_HARNESS`, `BLUE_HARNESS`, `BROWN_HARNESS`
- `JukeboxSongKeys` — added `TEARS`
- `SoundEventKeys` — added 29 fields including `BLOCK_DRIED_GHAST_AMBIENT`, `BLOCK_DRIED_GHAST_AMBIENT_WATER`, `BLOCK_DRIED_GHAST_BREAK` · removed `BLOCK_SAND_WIND`, `ENTITY_LEASH_KNOT_BREAK`, `ENTITY_LEASH_KNOT_PLACE`, `ENTITY_PUFFER_FISH_AMBIENT`

### `io.papermc.paper.registry.keys.tags`

- `BlockTypeTagKeys` — added `HAPPY_GHAST_AVOIDS`, `TRIGGERS_AMBIENT_DESERT_DRY_VEGETATION_BLOCK_SOUNDS`, `TRIGGERS_AMBIENT_DESERT_SAND_BLOCK_SOUNDS`, `TRIGGERS_AMBIENT_DRIED_GHAST_BLOCK_SOUNDS` · removed `PLAYS_AMBIENT_DESERT_BLOCK_SOUNDS`
- `EntityTypeTagKeys` — added `CAN_EQUIP_HARNESS`, `FOLLOWABLE_FRIENDLY_MOBS`
- `ItemTypeTagKeys` — added `HAPPY_GHAST_FOOD`, `HAPPY_GHAST_TEMPT_ITEMS`, `HARNESSES`

### `org.bukkit`

- `Art` — removed `create()`
- `Bukkit` — added `forcesDefaultGameMode()`
- `GameRule` — added `LOCATOR_BAR`
- `JukeboxSong` — added `TEARS`
- `Location` — added `getNearbyEntitiesByType()` · removed `getNearbyEntitiesByType()`
- `NamespacedKey` — `[final] class NamespacedKey implements net.kyori.adventure.key.Key,com.destroystokyo.paper.Namespaced` → `[final] class NamespacedKey implements Key,com.destroystokyo.paper.Namespaced`
- `Server` — added `forcesDefaultGameMode()`
- `Sound` — added 29 fields including `BLOCK_DRIED_GHAST_AMBIENT`, `BLOCK_DRIED_GHAST_AMBIENT_WATER`, `BLOCK_DRIED_GHAST_BREAK` · removed `BLOCK_SAND_WIND`, `ENTITY_LEASH_KNOT_BREAK`, `ENTITY_LEASH_KNOT_PLACE`, `ENTITY_PUFFER_FISH_AMBIENT`
- `SoundCategory` — `enum SoundCategory implements net.kyori.adventure.sound.Sound.Source.Provider` → `enum SoundCategory implements Sound.Source.Provider` · changed `soundSource()`
- `Tag` — added 9 fields including `ENTITY_TYPES_CAN_EQUIP_HARNESS`, `ENTITY_TYPES_FOLLOWABLE_FRIENDLY_MOBS`, `HAPPY_GHAST_AVOIDS` · deprecated `PLAYS_AMBIENT_DESERT_BLOCK_SOUNDS`
- `World` — added `getNearbyEntitiesByType()` · removed `getNearbyEntitiesByType()` · deprecated `generateTree()`

### `org.bukkit.attribute`

- `Attribute` — added `CAMERA_DISTANCE`, `WAYPOINT_RECEIVE_RANGE`, `WAYPOINT_TRANSMIT_RANGE`

### `org.bukkit.block`

- `BlockType` — added `DRIED_GHAST`

### `org.bukkit.block.data.type`

- Added interface — `DriedGhast`

### `org.bukkit.entity`

- Added interface — `HappyGhast`
- `Flying` — `interface Flying extends Mob` → `@Deprecated interface Flying extends Mob`

### `org.bukkit.inventory`

- `ItemType` — added `getBurnDuration()`, `getDefaultData()`, `hasDefaultData()`, 19 fields including `BLACK_HARNESS`, `BLUE_HARNESS`, `BROWN_HARNESS` · removed `getDefaultData()`, `hasDefaultData()` · changed `getDefaultDataTypes()`, 17 fields including `BLACK_BED`, `BLUE_BED`, `BROWN_BED`

### `org.bukkit.spawner`

- `Spawner` — added `setSpawnedItem()` · removed `setSpawnedItem()`

## Release 1.21.7

Compared with **1.21.6**.

### `io.papermc.paper.command.brigadier.argument`

- `ArgumentTypes` — added `hexColor()`

### `io.papermc.paper.connection`

- Added interfaces — `PlayerCommonConnection`, `PlayerConfigurationConnection`, `PlayerConnection`, `PlayerGameConnection`, `PlayerLoginConnection`, `ReadablePlayerCookieConnection`, `WritablePlayerCookieConnection`

### `io.papermc.paper.dialog`

- Added interfaces — `Dialog`, `DialogResponseView`

### `io.papermc.paper.event.connection`

- Added class — `PlayerConnectionValidateLoginEvent`

### `io.papermc.paper.event.connection.configuration`

- Added classes — `AsyncPlayerConnectionConfigureEvent`, `PlayerConnectionInitialConfigureEvent`, `PlayerConnectionReconfigureEvent`

### `io.papermc.paper.event.player`

- Added classes — `PlayerCustomClickEvent`, `PlayerServerFullCheckEvent`

### `io.papermc.paper.registry`

- `RegistryKey` — added `DIALOG`

### `io.papermc.paper.registry.data`

- Added interfaces — `InstrumentRegistryEntry`, `InstrumentRegistryEntry.Builder`
- `InlinedRegistryBuilderProvider` — added `createDialog()`, `createInstrument()`

### `io.papermc.paper.registry.data.dialog`

- Added interfaces — `ActionButton`, `ActionButton.Builder`, `DialogBase`, `DialogBase.Builder`, `DialogInstancesProvider`, `DialogRegistryEntry`, `DialogRegistryEntry.Builder`
- Added enum — `DialogBase.DialogAfterAction`

### `io.papermc.paper.registry.data.dialog.action`

- Added interfaces — `DialogAction`, `DialogAction.CommandTemplateAction`, `DialogAction.CustomClickAction`, `DialogAction.StaticAction`, `DialogActionCallback`

### `io.papermc.paper.registry.data.dialog.body`

- Added interfaces — `DialogBody`, `ItemDialogBody`, `ItemDialogBody.Builder`, `PlainMessageDialogBody`

### `io.papermc.paper.registry.data.dialog.input`

- Added interfaces — `BooleanDialogInput`, `BooleanDialogInput.Builder`, `DialogInput`, `NumberRangeDialogInput`, `NumberRangeDialogInput.Builder`, `SingleOptionDialogInput`, `SingleOptionDialogInput.Builder`, `SingleOptionDialogInput.OptionEntry`
- Added interfaces — `TextDialogInput`, `TextDialogInput.Builder`, `TextDialogInput.MultilineOptions`

### `io.papermc.paper.registry.data.dialog.type`

- Added interfaces — `ConfirmationType`, `DialogListType`, `DialogListType.Builder`, `DialogType`, `MultiActionType`, `MultiActionType.Builder`, `NoticeType`, `ServerLinksType`

### `io.papermc.paper.registry.event`

- `RegistryEvents` — added `DIALOG`, `INSTRUMENT`

### `io.papermc.paper.registry.keys`

- Added class — `DialogKeys`
- `ItemTypeKeys` — added `MUSIC_DISC_LAVA_CHICKEN`
- `JukeboxSongKeys` — added `LAVA_CHICKEN`
- `PaintingVariantKeys` — added `DENNIS`
- `SoundEventKeys` — added `MUSIC_DISC_LAVA_CHICKEN`

### `io.papermc.paper.registry.keys.tags`

- Added class — `DialogTagKeys`

### `io.papermc.paper.registry.set`

- Added interface — `RegistryValueSetBuilder`
- `RegistrySet` — added `valueSet()`

### `org.bukkit`

- `Art` — added `DENNIS`
- `JukeboxSong` — added `LAVA_CHICKEN`
- `Location` — added `getRotation()`
- `MusicInstrument` — added `create()`
- `Sound` — added `MUSIC_DISC_LAVA_CHICKEN`

### `org.bukkit.entity`

- `Player` — added `getConnection()`

### `org.bukkit.event.player`

- `AsyncPlayerPreLoginEvent` — added `AsyncPlayerPreLoginEvent()`, `getConnection()` · removed `AsyncPlayerPreLoginEvent()`
- `PlayerLinksSendEvent` — `class PlayerLinksSendEvent extends PlayerEvent` → `class PlayerLinksSendEvent extends Event` · added `PlayerLinksSendEvent()`, `getConnection()` · removed `PlayerLinksSendEvent()`
- `PlayerLoginEvent` — `class PlayerLoginEvent extends PlayerEvent` → `@Deprecated class PlayerLoginEvent extends PlayerEvent`

### `org.bukkit.inventory`

- `ItemType` — added `MUSIC_DISC_LAVA_CHICKEN`

### `org.bukkit.plugin.messaging`

- `Messenger` — added `dispatchIncomingMessage()` · deprecated `dispatchIncomingMessage()`
- `PluginMessageListener` — added `onPluginMessageReceived()`
- `StandardMessenger` — added `dispatchIncomingMessage()` · deprecated `dispatchIncomingMessage()`

## Release 1.21.8

Compared with **1.21.7**.

### `com.destroystokyo.paper`

- `MaterialTags` — deprecated 28 fields including `ARROWS`, `AXES`, `BEDS`

### `com.destroystokyo.paper.profile`

- `PlayerProfile` — added `clone()`

### `io.papermc.paper.command.brigadier.argument`

- Added interface — `AxisSet`
- `ArgumentTypes` — added `angle()`, `axes()`, `blockInWorldPredicate()`, `columnBlockPosition()`, `columnFinePosition()` ×2

### `io.papermc.paper.command.brigadier.argument.position`

- Added interfaces — `ColumnBlockPosition`, `ColumnFinePosition`

### `io.papermc.paper.command.brigadier.argument.predicate`

- Added interface — `BlockInWorldPredicate`
- Added enum — `BlockInWorldPredicate.Result`

### `io.papermc.paper.command.brigadier.argument.resolvers`

- Added interfaces — `AngleResolver`, `ColumnBlockPositionResolver`, `ColumnFinePositionResolver`

### `io.papermc.paper.connection`

- `PlayerCommonConnection` — `interface PlayerCommonConnection extends WritablePlayerCookieConnection,ReadablePlayerCookieConnection` → `interface PlayerCommonConnection extends WritablePlayerCookieConnection,ReadablePlayerCookieConnection,PluginMessageRecipient`

### `io.papermc.paper.datacomponent.item`

- `Consumable.Builder` — added `effects()`

### `io.papermc.paper.dialog`

- `Dialog` — added `getKey()`, `key()`

### `io.papermc.paper.event.entity`

- Added class — `EntityAttemptSpinAttackEvent`

### `io.papermc.paper.event.world`

- Added class — `WorldDifficultyChangeEvent`

### `io.papermc.paper.plugin.configuration`

- `PluginMeta` — `interface PluginMeta` → `interface PluginMeta extends Namespaced` · added `namespace()`

### `io.papermc.paper.tag`

- `EntityTags` — deprecated `UNDEADS`

### `io.papermc.paper.threadedregions`

- Added class — `RegionizedServerInitEvent`

### `org.bukkit`

- `World` — added `getWorldPath()` · changed `getWorldFolder()`

### `org.bukkit.attribute`

- Added enum — `Attribute.Sentiment`
- `Attribute` — added `getSentiment()`

### `org.bukkit.block`

- `Block` — added `breakNaturally()`

### `org.bukkit.entity`

- `Bee` — added `getTimeSinceSting()`, `setTimeSinceSting()`
- `Mob` — `interface Mob extends LivingEntity,Lootable,io.papermc.paper.entity.Leashable` → `interface Mob extends LivingEntity,Lootable,Leashable` · added `getDespawnInPeacefulOverride()`, `lookAt()` ×2, `setDespawnInPeacefulOverride()`, `setLootTable()`, `shouldDespawnInPeaceful()` · removed `lookAt()` ×2, `setLootTable()` · changed `getEquipment()`, `getPathfinder()`

### `org.bukkit.event.block`

- `BlockDispenseLootEvent` — added `BlockDispenseLootEvent()`, `getLootTable()` · removed `BlockDispenseLootEvent()`

### `org.bukkit.event.player`

- `PlayerRecipeDiscoverEvent` — added `PlayerRecipeDiscoverEvent()`, `shouldShowNotification()` ×2 · removed `PlayerRecipeDiscoverEvent()`
- `PlayerRiptideEvent` — `class PlayerRiptideEvent extends PlayerEvent` → `class PlayerRiptideEvent extends PlayerEvent implements Cancellable` · added `isCancelled()`, `setCancelled()`

### `org.bukkit.plugin`

- `Plugin` — `interface Plugin extends TabExecutor,io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner` → `interface Plugin extends TabExecutor,io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner,Namespaced`
- `PluginBase` — added `namespace()`

## Release 1.21.9

Compared with **1.21.8**.

### `com.destroystokyo.paper`

- Added interface — `SkinParts.Mutable`
- `MaterialTags` — added `COPPER_TOOLS`, `COPPER_TORCH` · deprecated `LANTERNS`
- `SkinParts` — added `allParts()`, `mutableCopy()`

### `com.destroystokyo.paper.event.profile`

- `LookupProfileEvent` — added `getId()`, `getName()` · deprecated `getPlayerProfile()`
- `PreLookupProfileEvent` — deprecated `addProfileProperties()`, `getProfileProperties()`, `setProfileProperties()`

### `com.destroystokyo.paper.profile`

- `PlayerProfile` — `interface PlayerProfile extends org.bukkit.profile.PlayerProfile` → `interface PlayerProfile extends org.bukkit.profile.PlayerProfile,PlayerHeadObjectContents.SkinSource` · added `applySkinToPlayerHeadContents()`

### `com.destroystokyo.paper.utils`

- Removed class — `CachedSizeConcurrentLinkedQueue`

### `io.papermc.paper`

- `InternalAPIBridge` — added `allSkinParts()`, `defaultMannequinDescription()`, `defaultMannequinProfile()`

### `io.papermc.paper.annotation`

- Added annotation — `GeneratedClass`

### `io.papermc.paper.datacomponent.item`

- Added interfaces — `ResolvableProfile.SkinPatch`, `ResolvableProfile.SkinPatchBuilder`
- `ResolvableProfile` — `interface ResolvableProfile` → `interface ResolvableProfile extends PlayerHeadObjectContents.SkinSource` · added `dynamic()`, `skinPatch()`
- `ResolvableProfile.Builder` — added `skinPatch()` ×2

### `io.papermc.paper.event.entity`

- Added class — `ItemTransportingEntityValidateTargetEvent`
- `EntityPushedByEntityAttackEvent` — `class EntityPushedByEntityAttackEvent extends EntityKnockbackEvent implements Cancellable` → `class EntityPushedByEntityAttackEvent extends EntityKnockbackEvent` · removed `isCancelled()`, `setCancelled()`

### `io.papermc.paper.event.player`

- Added class — `AsyncPlayerSpawnLocationEvent`

### `io.papermc.paper.generated`

- Removed annotation — `GeneratedFrom`

### `io.papermc.paper.registry.event`

- Removed interface — `RegistryFreezeEvent`
- `RegistryEventProvider` — removed `freeze()`

### `io.papermc.paper.registry.keys`

- `BlockTypeKeys` — added 62 fields including `ACACIA_SHELF`, `BAMBOO_SHELF`, `BIRCH_SHELF` · removed `CHAIN`
- `ItemTypeKeys` — added 73 fields including `ACACIA_SHELF`, `BAMBOO_SHELF`, `BIRCH_SHELF` · removed `CHAIN`
- `SoundEventKeys` — added 43 fields including `BLOCK_COPPER_CHEST_CLOSE`, `BLOCK_COPPER_CHEST_OPEN`, `BLOCK_COPPER_CHEST_OXIDIZED_CLOSE`

### `io.papermc.paper.registry.keys.tags`

- `BlockTypeTagKeys` — added 9 fields including `BARS`, `CHAINS`, `COPPER`
- `EntityTypeTagKeys` — added `ACCEPTS_IRON_GOLEM_GIFT`, `CANDIDATE_FOR_IRON_GOLEM_GIFT`, `CANNOT_BE_PUSHED_ONTO_BOATS`
- `ItemTypeTagKeys` — added 11 fields including `BARS`, `CHAINS`, `COPPER`

### `io.papermc.paper.world`

- Added enum — `WeatheringCopperState`

### `org.bukkit`

- Added class — `Particle.Spell`
- `Bukkit` — removed `getDataPackManager()`
- `Chunk` — changed `getChunkSnapshot()` ×2
- `GameRule` — added `ALLOW_ENTERING_NETHER_USING_PORTALS`, `COMMAND_BLOCKS_ENABLED`, `PVP`, `SPAWNER_BLOCKS_ENABLED`, `SPAWN_MONSTERS` · removed `SPAWN_CHUNK_RADIUS`
- `Material` — removed `isEnabledByFeature()`, `CHAIN`
- `OfflinePlayer` — `interface OfflinePlayer extends ServerOperator,AnimalTamer,ConfigurationSerializable,io.papermc.paper.persistence.PersistentDataViewHolder` → `interface OfflinePlayer extends ServerOperator,AnimalTamer,ConfigurationSerializable,io.papermc.paper.persistence.PersistentDataViewHolder,PlayerHeadObjectContents.SkinSource` · added `applySkinToPlayerHeadContents()`
- `RegionAccessor` — changed `getBiome()`, `getBlockData()`, `getBlockState()`, `getType()`, `setBiome()`, `setBlockData()`, `setType()` ×2, `spawn()`, `spawnEntity()`
- `Server` — added `getRespawnWorld()`, `setRespawnWorld()` · removed `getDataPackManager()` · changed `addRecipe()`, `craftItem()` ×2, `createExplorerMap()`, `getAmbientSpawnLimit()`, `getAnimalSpawnLimit()`, `getMonsterSpawnLimit()`, `getTicksPerAmbientSpawns()`, `getTicksPerAnimalSpawns()`, `getTicksPerMonsterSpawns()`, `getTicksPerWaterAmbientSpawns()`, `getTicksPerWaterSpawns()`, `getTicksPerWaterUndergroundCreatureSpawns()`, `getWaterAmbientSpawnLimit()`, `getWaterAnimalSpawnLimit()`, `getWaterUndergroundCreatureSpawnLimit()`, `removeRecipe()`, `setSpawnRadius()`
- `Sound` — added 43 fields including `BLOCK_COPPER_CHEST_CLOSE`, `BLOCK_COPPER_CHEST_OPEN`, `BLOCK_COPPER_CHEST_OXIDIZED_CLOSE`
- `Tag` — added 23 fields including `BARS`, `CHAINS`, `COPPER`
- `World` — deprecated `getPVP()`, `setPVP()` · changed `createExplosion()` ×6, `dropItem()`, `dropItemNaturally()`, `getAmbientSpawnLimit()`, `getAnimalSpawnLimit()`, `getBiome()`, `getBlockAt()`, `getChunkAt()`, `getHighestBlockAt()` ×4, `getHumidity()`, `getKeepSpawnInMemory()`, `getMonsterSpawnLimit()`, `getNearbyEntities()` ×2, `getTemperature()`, `getTicksPerAmbientSpawns()`, `getTicksPerAnimalSpawns()`, `getTicksPerMonsterSpawns()`, `getTicksPerWaterAmbientSpawns()`, `getTicksPerWaterSpawns()`, `getTicksPerWaterUndergroundCreatureSpawns()`, `getWaterAmbientSpawnLimit()`, `getWaterAnimalSpawnLimit()`, `getWaterUndergroundCreatureSpawnLimit()`, `loadChunk()`, `locateNearestBiome()`, `playEffect()` ×2, `playNote()`, `playSound()` ×4, `rayTrace()`, `rayTraceBlocks()` ×3, `rayTraceEntities()` ×4, `setAmbientSpawnLimit()`, `setAnimalSpawnLimit()`, `setKeepSpawnInMemory()`, `setMonsterSpawnLimit()`, `setSpawnLocation()`, `setTicksPerAmbientSpawns()`, `setTicksPerAnimalSpawns()`, `setTicksPerMonsterSpawns()`, `setTicksPerWaterAmbientSpawns()`, `setTicksPerWaterSpawns()`, `setTicksPerWaterUndergroundCreatureSpawns()`, `setWaterAmbientSpawnLimit()`, `setWaterAnimalSpawnLimit()`, `setWaterUndergroundCreatureSpawnLimit()`, `spawnArrow()`, `spawnParticle()` ×13, `unloadChunk()` ×2
- `WorldCreator` — removed `keepSpawnInMemory()` ×2 · deprecated `keepSpawnLoaded()` ×2

### `org.bukkit.block`

- Added interfaces — `CopperGolemStatue`, `Shelf`
- `BlockType` — added 62 fields including `ACACIA_SHELF`, `BAMBOO_SHELF`, `BIRCH_SHELF` · removed `CHAIN`
- `Skull` — added `getProfile()`, `setProfile()` · deprecated `getOwningPlayer()`, `getPlayerProfile()`, `hasOwner()`, `setOwningPlayer()`, `setPlayerProfile()`

### `org.bukkit.block.data`

- Added interface — `SideChaining`
- Added enum — `SideChaining.ChainPart`

### `org.bukkit.block.data.type`

- Added interfaces — `CopperGolemStatue`, `Shelf`
- Added enum — `CopperGolemStatue.Pose`

### `org.bukkit.conversations`

- `BooleanPrompt` — `[abstract] class BooleanPrompt extends ValidatingPrompt` → `@Deprecated [abstract] class BooleanPrompt extends ValidatingPrompt`
- `Conversable` — `interface Conversable` → `@Deprecated interface Conversable`
- `Conversation` — `class Conversation` → `@Deprecated class Conversation`
- `ConversationAbandonedEvent` — `class ConversationAbandonedEvent extends EventObject` → `@Deprecated class ConversationAbandonedEvent extends EventObject`
- `ConversationAbandonedListener` — `interface ConversationAbandonedListener extends EventListener` → `@Deprecated interface ConversationAbandonedListener extends EventListener`
- `ConversationCanceller` — `interface ConversationCanceller extends Cloneable` → `@Deprecated interface ConversationCanceller extends Cloneable`
- `ConversationContext` — `class ConversationContext` → `@Deprecated class ConversationContext`
- `ConversationFactory` — `class ConversationFactory` → `@Deprecated class ConversationFactory`
- `ConversationPrefix` — `interface ConversationPrefix` → `@Deprecated interface ConversationPrefix`
- `ExactMatchConversationCanceller` — `class ExactMatchConversationCanceller implements ConversationCanceller` → `@Deprecated class ExactMatchConversationCanceller implements ConversationCanceller`
- `FixedSetPrompt` — `[abstract] class FixedSetPrompt extends ValidatingPrompt` → `@Deprecated [abstract] class FixedSetPrompt extends ValidatingPrompt`
- `InactivityConversationCanceller` — `class InactivityConversationCanceller implements ConversationCanceller` → `@Deprecated class InactivityConversationCanceller implements ConversationCanceller`
- `ManuallyAbandonedConversationCanceller` — `class ManuallyAbandonedConversationCanceller implements ConversationCanceller` → `@Deprecated class ManuallyAbandonedConversationCanceller implements ConversationCanceller`
- `MessagePrompt` — `[abstract] class MessagePrompt implements Prompt` → `@Deprecated [abstract] class MessagePrompt implements Prompt`
- `NullConversationPrefix` — `class NullConversationPrefix implements ConversationPrefix` → `@Deprecated class NullConversationPrefix implements ConversationPrefix`
- `NumericPrompt` — `[abstract] class NumericPrompt extends ValidatingPrompt` → `@Deprecated [abstract] class NumericPrompt extends ValidatingPrompt`
- `PlayerNamePrompt` — `[abstract] class PlayerNamePrompt extends ValidatingPrompt` → `@Deprecated [abstract] class PlayerNamePrompt extends ValidatingPrompt`
- `PluginNameConversationPrefix` — `class PluginNameConversationPrefix implements ConversationPrefix` → `@Deprecated class PluginNameConversationPrefix implements ConversationPrefix`
- `Prompt` — `interface Prompt extends Cloneable` → `@Deprecated interface Prompt extends Cloneable`
- `RegexPrompt` — `[abstract] class RegexPrompt extends ValidatingPrompt` → `@Deprecated [abstract] class RegexPrompt extends ValidatingPrompt`
- `StringPrompt` — `[abstract] class StringPrompt implements Prompt` → `@Deprecated [abstract] class StringPrompt implements Prompt`
- `ValidatingPrompt` — `[abstract] class ValidatingPrompt implements Prompt` → `@Deprecated [abstract] class ValidatingPrompt implements Prompt`

### `org.bukkit.entity`

- Added interfaces — `CopperGolem`, `CopperGolem.Oxidizing`, `CopperGolem.Oxidizing.AtTime`, `Mannequin`
- Added record — `CopperGolem.Oxidizing.AtTimeImpl`
- Added classes — `CopperGolem.Oxidizing.Unset`, `CopperGolem.Oxidizing.Waxed`
- `EntityType` — removed `isEnabledByFeature()`
- `HumanEntity` — changed `discoverRecipe()`, `getEquipment()`, `openMerchant()`, `setCooldown()`, `undiscoverRecipe()`
- `LivingEntity` — changed `addPotionEffect()`, `getShieldBlockingDelay()`, `getTargetBlockExact()`, `rayTraceBlocks()`, `setShieldBlockingDelay()`
- `Player` — changed `hidePlayer()`, `kick()`, `openSign()`, `playNote()`, `playSound()` ×4, `sendBlockDamage()`, `setBedSpawnLocation()` ×2, `setResourcePack()` ×4, `setRespawnLocation()`, `setTexturePack()`, `showPlayer()`, `spawnParticle()` ×13, `stopSound()` ×3

### `org.bukkit.entity.memory`

- `MemoryKey` — added `TRANSPORT_ITEMS_COOLDOWN_TICKS`

### `org.bukkit.event.command`

- `UnknownCommandEvent` — added `UnknownCommandEvent()`, `getCommandSource()` · removed `UnknownCommandEvent()`

### `org.bukkit.inventory`

- Added interface — `ShelfInventory`
- `ItemType` — added 73 fields including `ACACIA_SHELF`, `BAMBOO_SHELF`, `BIRCH_SHELF` · removed `CHAIN`

### `org.bukkit.material`

- `PressureSensor` — `interface PressureSensor` → `@Deprecated interface PressureSensor`

### `org.bukkit.metadata`

- `FixedMetadataValue` — `class FixedMetadataValue extends LazyMetadataValue` → `@Deprecated class FixedMetadataValue extends LazyMetadataValue`
- `LazyMetadataValue` — `class LazyMetadataValue extends MetadataValueAdapter` → `@Deprecated class LazyMetadataValue extends MetadataValueAdapter`
- `MetadataConversionException` — `class MetadataConversionException extends RuntimeException` → `@Deprecated class MetadataConversionException extends RuntimeException`
- `MetadataEvaluationException` — `class MetadataEvaluationException extends RuntimeException` → `@Deprecated class MetadataEvaluationException extends RuntimeException`
- `MetadataStore` — `interface MetadataStore<T>` → `@Deprecated interface MetadataStore<T>`
- `MetadataStoreBase` — `[abstract] class MetadataStoreBase<T>` → `@Deprecated [abstract] class MetadataStoreBase<T>`
- `MetadataValue` — `interface MetadataValue` → `@Deprecated interface MetadataValue`
- `MetadataValueAdapter` — `[abstract] class MetadataValueAdapter implements MetadataValue` → `@Deprecated [abstract] class MetadataValueAdapter implements MetadataValue`
- `Metadatable` — `interface Metadatable` → `@Deprecated interface Metadatable`

### `org.bukkit.packs`

- Removed interfaces — `DataPack`, `DataPackManager`
- Removed enums — `DataPack.Compatibility`, `DataPack.Source`

### `org.bukkit.projectiles`

- `ProjectileSource` — changed `launchProjectile()` ×2

### `org.spigotmc.event.player`

- `PlayerSpawnLocationEvent` — `class PlayerSpawnLocationEvent extends PlayerEvent` → `@Deprecated class PlayerSpawnLocationEvent extends PlayerEvent`

## Release 1.21.10

Compared with **1.21.9**.

### `io.papermc.paper.connection`

- `PlayerConnection` — added `isConnected()`

### `io.papermc.paper.entity`

- `TeleportFlag.EntityState` — `enum EntityState implements TeleportFlag` → `@Deprecated enum EntityState implements TeleportFlag` · deprecated `RETAIN_OPEN_INVENTORY`, `RETAIN_PASSENGERS`, `RETAIN_VEHICLE`

### `io.papermc.paper.persistence`

- `PersistentDataContainerView` — added `getSize()`

### `org.bukkit`

- `JukeboxSong` — added `getComparatorOutput()`, `getDescription()`, `getLengthInSeconds()`, `getSound()`

### `org.bukkit.block.data`

- `BlockData` — added `isReplaceable()`

### `org.bukkit.entity`

- `Entity` — added `teleportAsync()`
- `LivingEntity` — changed `getArrowsStuck()`, `getNextArrowRemoval()`, `getNextBeeStingerRemoval()`, `setArrowsStuck()`, `setNextArrowRemoval()`, `setNextBeeStingerRemoval()`

### `org.bukkit.event.inventory`

- `InventoryCloseEvent.Reason` — deprecated `TELEPORT`

### `org.bukkit.map`

- `MapPalette` — added `getNearestColor()`

## Release 1.21.11

Compared with **1.21.10**.

### `com.destroystokyo.paper.entity`

- `Pathfinder` — added `findPath()`, `moveTo()` ×2 · changed `findPath()`

### `com.destroystokyo.paper.entity.ai`

- `VanillaGoal` — added `HORSE_MOUNT_PANIC`, `SPEAR_USE`

### `com.destroystokyo.paper.event.server`

- `AsyncTabCompleteEvent.Completion` — deprecated `examinableProperties()`

### `io.papermc.paper`

- `InternalAPIBridge` — added `legacyGameRuleBridge()`, `validMannequinPoses()`

### `io.papermc.paper.block.bed`

- Added interfaces — `BedEnterAction`, `BedEnterProblem`, `BedRuleResult`

### `io.papermc.paper.datacomponent`

- `DataComponentTypes` — added `ATTACK_RANGE`, `DAMAGE_TYPE`, `KINETIC_WEAPON`, `MINIMUM_ATTACK_CHARGE`, `PIERCING_WEAPON`, `SWING_ANIMATION`, `USE_EFFECTS`, `ZOMBIE_NAUTILUS_VARIANT`

### `io.papermc.paper.datacomponent.item`

- Added interfaces — `AttackRange`, `AttackRange.Builder`, `KineticWeapon`, `KineticWeapon.Builder`, `KineticWeapon.Condition`, `PiercingWeapon`, `PiercingWeapon.Builder`, `SwingAnimation`
- Added interfaces — `SwingAnimation.Builder`, `UseEffects`, `UseEffects.Builder`
- Added enum — `SwingAnimation.Animation`

### `io.papermc.paper.event.inventory`

- Added class — `ItemCraftedEvent`

### `io.papermc.paper.event.player`

- Added class — `PlayerSwapWithEquipmentSlotEvent`
- `PlayerBedFailEnterEvent` — added `PlayerBedFailEnterEvent()`, `enterAction()` · removed `PlayerBedFailEnterEvent()`
- `PlayerPurchaseEvent` — added `PlayerPurchaseEvent()`, `getMerchant()` · removed `PlayerPurchaseEvent()`
- `PlayerTradeEvent` — added `getMerchant()`

### `io.papermc.paper.event.world.border`

- `WorldBorderBoundsChangeEvent` — added `getDurationTicks()`, `setDurationTicks()` · deprecated `getDuration()`, `setDuration()`

### `io.papermc.paper.raytracing`

- Added enum — `BlockCollisionMode`
- `PositionedRayTraceConfigurationBuilder` — added `blockCollisionMode()`

### `io.papermc.paper.registry`

- `RegistryKey` — added `GAME_RULE`, `ZOMBIE_NAUTILUS_VARIANT`

### `io.papermc.paper.registry.data`

- Added interfaces — `ZombieNautilusVariantRegistryEntry`, `ZombieNautilusVariantRegistryEntry.Builder`
- Added enum — `ZombieNautilusVariantRegistryEntry.Model`

### `io.papermc.paper.registry.event`

- `RegistryEvents` — added `ZOMBIE_NAUTILUS_VARIANT`

### `io.papermc.paper.registry.keys`

- Added classes — `GameRuleKeys`, `ZombieNautilusVariantKeys`
- `DamageTypeKeys` — added `SPEAR`
- `DataComponentTypeKeys` — added `ATTACK_RANGE`, `DAMAGE_TYPE`, `KINETIC_WEAPON`, `MINIMUM_ATTACK_CHARGE`, `PIERCING_WEAPON`, `SWING_ANIMATION`, `USE_EFFECTS`, `ZOMBIE_NAUTILUS_VARIANT`
- `EnchantmentKeys` — added `LUNGE`
- `ItemTypeKeys` — added 17 fields including `CAMEL_HUSK_SPAWN_EGG`, `COPPER_NAUTILUS_ARMOR`, `COPPER_SPEAR`
- `MobEffectKeys` — added `BREATH_OF_THE_NAUTILUS`
- `SoundEventKeys` — added 67 fields including `ENTITY_BABY_NAUTILUS_AMBIENT`, `ENTITY_BABY_NAUTILUS_AMBIENT_LAND`, `ENTITY_BABY_NAUTILUS_DEATH`

### `io.papermc.paper.registry.keys.tags`

- `BiomeTagKeys` — added `SPAWNS_CORAL_VARIANT_ZOMBIE_NAUTILUS` · removed `HAS_CLOSER_WATER_FOG`, `INCREASED_FIRE_BURNOUT`, `PLAYS_UNDERWATER_MUSIC`, `SNOW_GOLEM_MELTS`, `WITHOUT_PATROL_SPAWNS`
- `BlockTypeTagKeys` — added `CAN_GLIDE_THROUGH`
- `EntityTypeTagKeys` — added `BURN_IN_DAYLIGHT`, `CAN_FLOAT_WHILE_RIDDEN`, `CAN_WEAR_NAUTILUS_ARMOR`, `NAUTILUS_HOSTILES`
- `ItemTypeTagKeys` — added 9 fields including `CAMEL_HUSK_FOOD`, `ENCHANTABLE_LUNGE`, `ENCHANTABLE_MELEE_WEAPON` · removed `ENCHANTABLE_SWORD`

### `org.bukkit`

- Added class — `GameRules`
- `GameRule` — `[final] class GameRule<T> implements net.kyori.adventure.translation.Translatable,FeatureDependant` → `[abstract] class GameRule<T> implements net.kyori.adventure.translation.Translatable,FeatureDependant,Keyed` · removed `equals()`, `toString()` · deprecated `values()`, 60 fields including `ALLOW_ENTERING_NETHER_USING_PORTALS`, `ALLOW_FIRE_TICKS_AWAY_FROM_PLAYER`, `ANNOUNCE_ADVANCEMENTS` · changed `getByName()`, `getName()`, `getType()`, `translationKey()`
- `Raid` — `interface Raid extends org.bukkit.persistence.PersistentDataHolder` → `interface Raid extends PersistentDataHolder` · added `setTotalWaves()` · changed `getBossBar()`
- `Registry` — added `GAME_RULE`
- `Sound` — added 67 fields including `ENTITY_BABY_NAUTILUS_AMBIENT`, `ENTITY_BABY_NAUTILUS_AMBIENT_LAND`, `ENTITY_BABY_NAUTILUS_DEATH`
- `Tag` — added 14 fields including `CAN_GLIDE_THROUGH`, `ENTITY_TYPES_BURN_IN_DAYLIGHT`, `ENTITY_TYPES_CAN_FLOAT_WHILE_RIDDEN` · removed `ITEMS_ENCHANTABLE_SWORD`
- `UnsafeValues` — added `deserializeItemHover()`
- `World` — deprecated `isNatural()`, `isUltraWarm()`
- `WorldBorder` — added `changeSize()`, `getWarningTimeTicks()`, `setWarningTimeTicks()` · changed `getWarningTime()`, `setSize()` ×2, `setWarningTime()`

### `org.bukkit.block`

- Added enum — `DecoratedPot.WobbleStyle`
- `DecoratedPot` — added `startWobble()`

### `org.bukkit.damage`

- `DamageType` — added `SPEAR`

### `org.bukkit.enchantments`

- `Enchantment` — added `LUNGE`
- `EnchantmentWrapper` — removed `displayName()`, `getActiveSlots()`, `getDamageIncrease()`, `getMaxModifiedCost()`, `getMinModifiedCost()`, `getRarity()`, `isDiscoverable()`, `isTradeable()`, `translationKey()`

### `org.bukkit.entity`

- Added interfaces — `AbstractNautilus`, `CamelHusk`, `Nautilus`, `Parched`, `ZombieNautilus`, `ZombieNautilus.Variant`
- Added enum — `CopperGolem.State`
- `CopperGolem` — added `getGolemState()`, `setGolemState()`
- `LivingEntity` — added `getWaypointColor()`, `getWaypointStyle()`, `setWaypointColor()`, `setWaypointStyle()`
- `Mannequin` — added `validPoses()`
- `Player` — added `applySkinToPlayerHeadContents()`, `getClientOption()` · removed `getClientOption()`

### `org.bukkit.entity.memory`

- `MemoryKey` — added `ATTACK_TARGET_COOLDOWN`, `CHARGE_COOLDOWN_TICKS`, `SPEAR_ENGAGE_TIME`, `SPEAR_FLEEING_TIME`

### `org.bukkit.event.inventory`

- `FurnaceExtractEvent` — added `FurnaceExtractEvent()`, `getItemStack()` · removed `FurnaceExtractEvent()`

### `org.bukkit.event.player`

- `PlayerBedEnterEvent` — added `PlayerBedEnterEvent()`, `enterAction()` · removed `PlayerBedEnterEvent()` ×2

### `org.bukkit.inventory`

- Added interfaces — `ArmoredMountInventory`, `ArmoredSaddledMountInventory`, `MountInventory`, `RecipeChoice.ItemTypeChoice`, `SaddledMountInventory`
- `AbstractHorseInventory` — `interface AbstractHorseInventory extends Inventory` → `interface AbstractHorseInventory extends SaddledMountInventory`
- `ArmoredHorseInventory` — `interface ArmoredHorseInventory extends AbstractHorseInventory` → `interface ArmoredHorseInventory extends AbstractHorseInventory,ArmoredSaddledMountInventory`
- `ItemType` — added 17 fields including `CAMEL_HUSK_SPAWN_EGG`, `COPPER_NAUTILUS_ARMOR`, `COPPER_SPEAR`
- `RecipeChoice` — added `itemType()` ×2
- `RecipeChoice.ExactChoice` — `[static] class ExactChoice implements RecipeChoice` → `[final] class ExactChoice implements RecipeChoice` · deprecated `getItemStack()`
- `RecipeChoice.MaterialChoice` — `[static] class MaterialChoice implements RecipeChoice` → `[sealed] class MaterialChoice implements RecipeChoice permits ItemTypeRecipeChoiceImpl` · deprecated `getItemStack()`

### `org.bukkit.inventory.meta`

- `BookMeta` — deprecated `toBuilder()`
- `BookMeta.BookMetaBuilder` — `interface BookMetaBuilder extends net.kyori.adventure.inventory.Book.Builder` → `@Deprecated interface BookMetaBuilder extends net.kyori.adventure.inventory.Book.Builder` · deprecated `addPage()`, `author()`, `build()`, `pages()` ×2, `title()`

### `org.bukkit.potion`

- `PotionEffectType` — added `BREATH_OF_THE_NAUTILUS`
- `PotionEffectTypeWrapper` — removed `getAttributeModifierAmount()`, `getColor()`, `getEffectAttributes()`, `getEffectCategory()`, `getKey()`, `isInstant()`, `translationKey()`

## Release 26.1.1

Compared with **1.21.11**.

### `com.destroystokyo.paper.entity.ai`

- `VanillaGoal` — added `FOLLOW_PLAYER_RIDDEN_ENTITY` · removed `FOLLOW_BOAT`

### `io.papermc.paper.datacomponent`

- `DataComponentTypes` — added `CAT_SOUND_VARIANT`, `CHICKEN_SOUND_VARIANT`, `COW_SOUND_VARIANT`, `DYE`, `PIG_SOUND_VARIANT` · changed `PROVIDES_BANNER_PATTERNS`

### `io.papermc.paper.datacomponent.item`

- `BlocksAttacks` — changed `bypassedBy()`
- `BlocksAttacks.Builder` — added `bypassedBy()` · removed `bypassedBy()`
- `DamageResistant` — added `damageResistant()` · removed `damageResistant()` · changed `types()`

### `io.papermc.paper.event.player`

- Removed class — `PlayerSwapWithEquipmentSlotEvent`
- Added class — `PlayerToggleEntityAgeLockEvent`

### `io.papermc.paper.registry`

- `RegistryKey` — added `CAT_SOUND_VARIANT`, `CHICKEN_SOUND_VARIANT`, `COW_SOUND_VARIANT`, `PIG_SOUND_VARIANT`

### `io.papermc.paper.registry.data`

- `CatTypeRegistryEntry` — added `babyClientTextureAsset()`
- `CatTypeRegistryEntry.Builder` — added `babyClientTextureAsset()`
- `ChickenVariantRegistryEntry` — added `babyClientTextureAsset()`
- `ChickenVariantRegistryEntry.Builder` — added `babyClientTextureAsset()`
- `CowVariantRegistryEntry` — added `babyClientTextureAsset()`
- `CowVariantRegistryEntry.Builder` — added `babyClientTextureAsset()`
- `PigVariantRegistryEntry` — added `babyClientTextureAsset()`
- `PigVariantRegistryEntry.Builder` — added `babyClientTextureAsset()`
- `WolfVariantRegistryEntry` — added `babyAngryClientTextureAsset()`, `babyTameClientTextureAsset()`, `babyWildClientTextureAsset()`
- `WolfVariantRegistryEntry.Builder` — added `babyAngryClientTextureAsset()`, `babyTameClientTextureAsset()`, `babyWildClientTextureAsset()`

### `io.papermc.paper.registry.keys`

- Added classes — `CatSoundVariantKeys`, `ChickenSoundVariantKeys`, `CowSoundVariantKeys`, `PigSoundVariantKeys`
- `BlockTypeKeys` — added `GOLDEN_DANDELION`, `POTTED_GOLDEN_DANDELION`
- `DataComponentTypeKeys` — added `ADDITIONAL_TRADE_COST`, `CAT_SOUND_VARIANT`, `CHICKEN_SOUND_VARIANT`, `COW_SOUND_VARIANT`, `DYE`, `PIG_SOUND_VARIANT`
- `ItemTypeKeys` — added `GOLDEN_DANDELION`
- `SoundEventKeys` — added 64 fields including `BLOCK_NOTE_BLOCK_TRUMPET`, `BLOCK_NOTE_BLOCK_TRUMPET_EXPOSED`, `BLOCK_NOTE_BLOCK_TRUMPET_OXIDIZED`

### `io.papermc.paper.registry.keys.tags`

- Added class — `PotionTypeTagKeys`
- `BlockTypeTagKeys` — added 51 fields including `BENEATH_BAMBOO_PODZOL_REPLACEABLE`, `BENEATH_TREE_PODZOL_REPLACEABLE`, `CANNOT_REPLACE_BELOW_TREE_TRUNK` · removed `BAMBOO_PLANTABLE_ON`, `BIG_DRIPLEAF_PLACEABLE`, `DRY_VEGETATION_MAY_PLACE_ON`, `MUSHROOM_GROW_BLOCK`, `SMALL_DRIPLEAF_PLACEABLE`, `SNOW_LAYER_CANNOT_SURVIVE_ON`, `SNOW_LAYER_CAN_SURVIVE_ON`
- `EnchantmentTagKeys` — removed `TRADES_DESERT_SPECIAL`, `TRADES_JUNGLE_SPECIAL`, `TRADES_PLAINS_SPECIAL`, `TRADES_SAVANNA_SPECIAL`, `TRADES_SNOW_SPECIAL`, `TRADES_SWAMP_SPECIAL`, `TRADES_TAIGA_SPECIAL`
- `EntityTypeTagKeys` — added `CANNOT_BE_AGE_LOCKED`
- `FluidTagKeys` — added `BUBBLE_COLUMN_CAN_OCCUPY`, `SUPPORTS_FROGSPAWN`, `SUPPORTS_LILY_PAD`, `SUPPORTS_SUGAR_CANE_ADJACENTLY`
- `ItemTypeTagKeys` — added 10 fields including `CAT_COLLAR_DYES`, `CAULDRON_CAN_REMOVE_DYE`, `DYES` · removed `DYEABLE`

### `org.bukkit`

- `Instrument` — deprecated `getByType()`, `getType()`
- `Server` — added `getLevelDirectory()`
- `Sound` — added 64 fields including `BLOCK_NOTE_BLOCK_TRUMPET`, `BLOCK_NOTE_BLOCK_TRUMPET_EXPOSED`, `BLOCK_NOTE_BLOCK_TRUMPET_OXIDIZED`
- `Tag` — added 66 fields including `BENEATH_BAMBOO_PODZOL_REPLACEABLE`, `BENEATH_TREE_PODZOL_REPLACEABLE`, `CANNOT_REPLACE_BELOW_TREE_TRUNK` · removed `ITEMS_DYEABLE` · deprecated `BAMBOO_PLANTABLE_ON`, `BIG_DRIPLEAF_PLACEABLE`, `DRY_VEGETATION_MAY_PLACE_ON`, `MUSHROOM_GROW_BLOCK`, `SMALL_DRIPLEAF_PLACEABLE`, `SNOW_LAYER_CANNOT_SURVIVE_ON`, `SNOW_LAYER_CAN_SURVIVE_ON`
- `World` — deprecated `setFullTime()`

### `org.bukkit.block`

- `Block` — changed `getBlockPower()`
- `BlockType` — added `GOLDEN_DANDELION`, `POTTED_GOLDEN_DANDELION`

### `org.bukkit.enchantments`

- `EnchantmentWrapper` — added `displayName()`, `getActiveSlots()`, `getDamageIncrease()`, `getMaxModifiedCost()`, `getMinModifiedCost()`, `getRarity()`, `isDiscoverable()`, `isTradeable()`, `translationKey()`

### `org.bukkit.entity`

- Added interfaces — `Cat.SoundVariant`, `Chicken.SoundVariant`, `Cow.SoundVariant`, `Pig.SoundVariant`
- `Ageable` — changed `getAgeLock()`, `setAgeLock()`
- `Breedable` — removed `getAgeLock()`, `setAgeLock()`
- `Cat` — added `getSoundVariant()`, `setSoundVariant()`
- `Chicken` — added `getSoundVariant()`, `setSoundVariant()`
- `Cow` — added `getSoundVariant()`, `setSoundVariant()`
- `Pig` — added `getSoundVariant()`, `setSoundVariant()`
- `Zombie` — changed `supportsBreakingDoors()`

### `org.bukkit.event.player`

- `PlayerInteractAtEntityEvent` — removed `getHandlerList()`, `getHandlers()`

### `org.bukkit.inventory`

- `ItemType` — added `GOLDEN_DANDELION`
- `StonecuttingRecipe` — deprecated `getGroup()`, `setGroup()`

### `org.bukkit.inventory.meta`

- `ItemMeta` — added `getDamageResistantTypes()`, `setDamageResistantTypes()` · deprecated `getDamageResistant()`, `setDamageResistant()`

### `org.bukkit.inventory.meta.components`

- `EquippableComponent` — added `canBeSheared()`, `getShearingSound()`, `setCanBeSheared()`, `setShearingSound()`

### `org.bukkit.plugin.java`

- `LibraryLoader` — removed `REMAPPER`

### `org.bukkit.potion`

- `PotionEffectTypeWrapper` — added `getAttributeModifierAmount()`, `getColor()`, `getEffectAttributes()`, `getEffectCategory()`, `getKey()`, `isInstant()`, `translationKey()`

## Release 26.1.2

Compared with **26.1.1**.

### `com.destroystokyo.paper`

- `MaterialTags` — deprecated `DYES`

### `com.destroystokyo.paper.event.player`

- `PlayerAttackEntityCooldownResetEvent` — `class PlayerAttackEntityCooldownResetEvent extends PlayerEvent implements Cancellable` → `@Deprecated class PlayerAttackEntityCooldownResetEvent extends PlayerEvent implements Cancellable`

### `io.papermc.paper`

- `InternalAPIBridge` — added `createOccupancy()`

### `io.papermc.paper.entity.poi`

- Added interfaces — `PoiSearchResult`, `PoiType`, `PoiType.Occupancy`
- Added class — `PoiTypes`

### `io.papermc.paper.event.entity`

- Added class — `EntityLungeEvent`

### `io.papermc.paper.event.player`

- Added class — `PlayerSwapWithEquipmentSlotEvent`

### `io.papermc.paper.registry`

- `RegistryKey` — added `POINT_OF_INTEREST_TYPE`

### `io.papermc.paper.registry.keys`

- Added class — `PoiTypeKeys`

### `io.papermc.paper.registry.keys.tags`

- Added class — `PoiTypeTagKeys`

### `org.bukkit`

- `ChunkSnapshot` — added `getWorldKey()`
- `GameRule` — added `getDefaultValue()`
- `Material` — deprecated `getCreativeCategory()`
- `RegionAccessor` — changed `getMoonPhase()`
- `Registry` — added `POINT_OF_INTEREST_TYPE`
- `World` — added `locateAllPoiInRange()` ×2, `locateNearestPoi()` ×2 · changed `getGameRuleDefault()`, `setFullTime()`
- `WorldCreator` — added `clearForcedSpawnPosition()`, `forcedSpawnPitch()`, `forcedSpawnPosition()` ×2, `forcedSpawnYaw()` · deprecated `WorldCreator()`, `ofNameAndKey()`

### `org.bukkit.attribute`

- `Attribute` — added `getDefaultValue()`
- `AttributeInstance` — deprecated `getDefaultValue()`

### `org.bukkit.enchantments`

- `EnchantmentWrapper` — removed `displayName()`, `getActiveSlots()`, `getDamageIncrease()`, `getMaxModifiedCost()`, `getMinModifiedCost()`, `getRarity()`, `isDiscoverable()`, `isTradeable()`, `translationKey()`

### `org.bukkit.entity`

- `Damageable` — added `heal()`, `kill()` ×2 · removed `heal()`
- `Firework` — added `setItem()` · removed `setItem()` · changed `getItem()`, `getSpawningEntity()`
- `HumanEntity` — added `fireworkBoost()`
- `Player` — deprecated `boostElytra()` · changed `performCommand()`
- `ThrownPotion` — added `setPotionMeta()` · removed `setPotionMeta()` · changed `getPotionMeta()`

### `org.bukkit.event.hanging`

- `HangingBreakByEntityEvent` — added `HangingBreakByEntityEvent()` ×2, `getDamageSource()` · removed `HangingBreakByEntityEvent()` ×2

### `org.bukkit.event.player`

- `PlayerKickEvent` — changed `getCause()`

### `org.bukkit.event.vehicle`

- `VehicleDamageEvent` — added `VehicleDamageEvent()`, `getDamageSource()` · removed `VehicleDamageEvent()`
- `VehicleDestroyEvent` — added `VehicleDestroyEvent()`, `getDamageSource()` · removed `VehicleDestroyEvent()`

### `org.bukkit.event.world`

- Added class — `ClockTimeSkipEvent`
- Added enum — `ClockTimeSkipEvent.SkipReason`
- Removed enum — `TimeSkipEvent.SkipReason`
- `TimeSkipEvent` — `class TimeSkipEvent extends WorldEvent implements Cancellable` → `class TimeSkipEvent extends ClockTimeSkipEvent` · added `getWorld()` · removed `getSkipAmount()`, `getSkipReason()`, `isCancelled()`, `setCancelled()`, `setSkipAmount()`

### `org.bukkit.generator`

- `WorldInfo` — `interface WorldInfo extends io.papermc.paper.world.flag.FeatureFlagSetHolder` → `interface WorldInfo extends FeatureFlagSetHolder,Keyed`

### `org.bukkit.plugin`

- `TimedRegisteredListener` — `class TimedRegisteredListener extends RegisteredListener` → `@Deprecated class TimedRegisteredListener extends RegisteredListener`

### `org.bukkit.potion`

- `PotionEffectTypeWrapper` — removed `getAttributeModifierAmount()`, `getColor()`, `getEffectAttributes()`, `getEffectCategory()`, `getKey()`, `isInstant()`, `translationKey()`

## Release 26.2

Compared with **26.1.2**.

### `com.destroystokyo.paper`

- `MaterialTags` — deprecated `CONCRETES`, `GLAZED_TERRACOTTA`

### `com.destroystokyo.paper.entity`

- `Pathfinder` — added `findPath()` ×2 · changed `findPath()` ×2

### `com.destroystokyo.paper.entity.ai`

- `VanillaGoal` — added `CUBE_MOB_ATTACK`, `CUBE_MOB_FLOAT`, `CUBE_MOB_KEEP_ON_JUMPING`, `CUBE_MOB_RANDOM_DIRECTION`, `SULFUR_CUBE_SEARCH_FOR_ITEMS`, `SULFUR_CUBE_TEMPT` · removed `SLIME_ATTACK`, `SLIME_FLOAT`, `SLIME_KEEP_ON_JUMPING`, `SLIME_RANDOM_DIRECTION`

### `com.destroystokyo.paper.event.entity`

- `CreeperIgniteEvent` — `class CreeperIgniteEvent extends EntityEvent implements Cancellable` → `class CreeperIgniteEvent extends EntityIgniteEvent` · added `getFuseTime()`, `setFuseTime()` · removed `getHandlerList()`, `getHandlers()`
- `SlimeChangeDirectionEvent` — added `SlimeChangeDirectionEvent()` · removed `SlimeChangeDirectionEvent()`
- `SlimePathfindEvent` — added `SlimePathfindEvent()` · removed `SlimePathfindEvent()` · changed `getEntity()`
- `SlimeSwimEvent` — added `SlimeSwimEvent()` · removed `SlimeSwimEvent()`
- `SlimeTargetLivingEntityEvent` — added `SlimeTargetLivingEntityEvent()` · removed `SlimeTargetLivingEntityEvent()`
- `SlimeWanderEvent` — added `SlimeWanderEvent()` · removed `SlimeWanderEvent()`

### `com.destroystokyo.paper.event.server`

- `AsyncTabCompleteEvent.Completion` — `interface Completion extends Examinable` → `interface Completion` · removed `examinableProperties()`

### `com.destroystokyo.paper.profile`

- `PlayerProfile` — `interface PlayerProfile extends org.bukkit.profile.PlayerProfile,PlayerHeadObjectContents.SkinSource` → `interface PlayerProfile extends org.bukkit.profile.PlayerProfile,PlayerHeadObjectContents.SkinSource,ObjectContentsLike` · added `asObjectContents()`

### `io.papermc.paper`

- `InternalAPIBridge` — added `componentFlattener()`, `createDamageSourceBuilder()`, `createEmptyStack()`, `createPluginLifecycleEventManager()`, `deserializeItem()`, `getDefaultEntityAttributes()`, `getSpawnCategory()`, `getStatisticCriteriaKey()`, `getTranslationKey()`, `getVersionFetcher()`, `hasDefaultEntityAttributes()`, `resolveWithContext()`

### `io.papermc.paper.annotation`

- Added annotation — `MinecraftVersionDependent`

### `io.papermc.paper.command.brigadier`

- `CommandSourceStack` — added `getEntityOrThrow()`, `getPlayerOrThrow()`

### `io.papermc.paper.connection`

- `PlayerCommonConnection` — added `getClientBrandName()`

### `io.papermc.paper.datacomponent`

- `DataComponentTypes` — added `SULFUR_CUBE_CONTENT`

### `io.papermc.paper.datacomponent.item`

- Added interface — `SulfurCubeContent`
- `WritableBookContent` — `interface WritableBookContent` → `interface WritableBookContent extends BookLike`
- `WrittenBookContent` — `interface WrittenBookContent` → `interface WrittenBookContent extends BookLike`

### `io.papermc.paper.entity`

- Added enum — `RemovalReason`

### `io.papermc.paper.event.connection.configuration`

- Added class — `PlayerCodeOfConductSendEvent`

### `io.papermc.paper.event.entity`

- Added classes — `EntityCollideWithEntityEvent`, `EntityConstructEvent`, `EntityIgniteEvent`, `SulfurCubeSwallowItemEvent`

### `io.papermc.paper.event.player`

- `PlayerPickBlockEvent` — added `PlayerPickBlockEvent()` · removed `PlayerPickBlockEvent()`
- `PlayerPickEntityEvent` — added `PlayerPickEntityEvent()` · removed `PlayerPickEntityEvent()`
- `PlayerPickItemEvent` — added `getItem()`

### `io.papermc.paper.event.server`

- Added class — `AsyncServerDataFixerRemoveBlockEntityEvent`

### `io.papermc.paper.math`

- Added interface — `Angle`

### `io.papermc.paper.potion`

- `PotionMix` — deprecated `createPredicateChoice()`

### `io.papermc.paper.registry`

- `RegistryKey` — added `SULFUR_CUBE_ARCHETYPE`

### `io.papermc.paper.registry.data`

- Added interfaces — `SulfurCubeArchetypeRegistryEntry`, `SulfurCubeArchetypeRegistryEntry.AttributeEntry`, `SulfurCubeArchetypeRegistryEntry.Builder`, `SulfurCubeArchetypeRegistryEntry.ContactDamage`, `SulfurCubeArchetypeRegistryEntry.ExplosionSettings`, `SulfurCubeArchetypeRegistryEntry.KnockbackModifiers`, `SulfurCubeArchetypeRegistryEntry.SoundSettings`, `TrimMaterialRegistryEntry`
- Added interfaces — `TrimMaterialRegistryEntry.Builder`, `TrimPatternRegistryEntry`, `TrimPatternRegistryEntry.Builder`
- `InlinedRegistryBuilderProvider` — added `createTrimMaterial()`, `createTrimPattern()`

### `io.papermc.paper.registry.event`

- `RegistryEvents` — added `SULFUR_CUBE_ARCHETYPE`, `TRIM_MATERIAL`, `TRIM_PATTERN`

### `io.papermc.paper.registry.keys`

- Added class — `SulfurCubeArchetypeKeys`
- `AttributeKeys` — added `AIR_DRAG_MODIFIER`, `BELOW_NAME_DISTANCE`, `BOUNCINESS`, `FRICTION_MODIFIER`, `NAME_TAG_DISTANCE`
- `BiomeKeys` — added `SULFUR_CAVES`
- `BlockTypeKeys` — added 28 fields including `CHISELED_CINNABAR`, `CHISELED_SULFUR`, `CINNABAR`
- `DamageTypeKeys` — added `SULFUR_CUBE_HOT`
- `DataComponentTypeKeys` — added `SULFUR_CUBE_CONTENT`
- `GameEventKeys` — added `BOUNCE`
- `ItemTypeKeys` — added 31 fields including `CHISELED_CINNABAR`, `CHISELED_SULFUR`, `CINNABAR`
- `JukeboxSongKeys` — added `BOUNCE`
- `SoundEventKeys` — added 66 fields including `BLOCK_CINNABAR_BREAK`, `BLOCK_CINNABAR_FALL`, `BLOCK_CINNABAR_HIT`

### `io.papermc.paper.registry.keys.tags`

- `BlockTypeTagKeys` — added 18 fields including `CAUSES_CONTINUOUS_GEYSER_ERUPTIONS`, `CAUSES_PERIODIC_GEYSER_ERUPTIONS`, `CONCRETE` · removed `CONCRETE_POWDER`
- `DamageTypeTagKeys` — added `SULFUR_CUBE_WITH_BLOCK_IMMUNE_TO`
- `EntityTypeTagKeys` — added `NOT_AFFECTED_BY_GEYSERS`
- `ItemTypeTagKeys` — added 17 fields including `CONCRETE`, `CONCRETE_POWDERS`, `GLAZED_TERRACOTTA`

### `io.papermc.paper.text`

- `PaperComponents` — removed `plainSerializer()`

### `io.papermc.paper.util`

- Added class — `BoundChecker`

### `io.papermc.paper.world.damagesource`

- `CombatTracker` — added `getLastDamageTime()`

### `org.bukkit`

- Added classes — `Particle.Geyser`, `Particle.GeyserBase`
- `Bukkit` — changed `setSpawnRadius()`
- `Effect` — deprecated 16 fields including `BOW_FIRE`, `CLICK1`, `CLICK2`
- `GameEvent` — added `BOUNCE`
- `JukeboxSong` — added `BOUNCE`
- `RegionAccessor` — added `getBlockData()`, `getBlockState()`, `setBlockData()`
- `Sound` — added 66 fields including `BLOCK_CINNABAR_BREAK`, `BLOCK_CINNABAR_FALL`, `BLOCK_CINNABAR_HIT`
- `Tag` — added 36 fields including `CAUSES_CONTINUOUS_GEYSER_ERUPTIONS`, `CAUSES_PERIODIC_GEYSER_ERUPTIONS`, `CONCRETE` · deprecated `CONCRETE_POWDER`
- `UnsafeValues` — added `loadAdvancement()`, `loadAdvancements()`, `nextEntityId()` · removed `colorDownsamplingGsonComponentSerializer()`, `componentFlattener()`, `computeTooltipLines()`, `createDamageSourceBuilder()`, `createEmptyStack()`, `createPluginLifecycleEventManager()`, `deserializeItem()`, `getBiomeKey()`, `getBlockTranslationKey()`, `getCreativeCategory()`, `getDefaultAttributeModifiers()`, `getDefaultEntityAttributes()`, `getItemTranslationKey()`, `getSpawnEggLayerColor()`, `getStatisticCriteriaKey()`, `getTranslationKey()` ×3, `getVersionFetcher()`, `gsonComponentSerializer()`, `hasDefaultEntityAttributes()`, `isValidRepairItemStack()`, `legacyComponentSerializer()`, `nextEntityId()`, `plainComponentSerializer()`, `plainTextSerializer()`, `resolveWithContext()`, `serializeItem()`, `serializeStack()`, `setBiomeKey()` · changed `loadAdvancement()`
- `World` — added `playSound()`, `setAllowMonsterSpawning()` · deprecated `getAllowAnimals()`, `setSpawnFlags()`

### `org.bukkit.attribute`

- `Attribute` — added `AIR_DRAG_MODIFIER`, `BELOW_NAME_DISTANCE`, `BOUNCINESS`, `FRICTION_MODIFIER`, `NAME_TAG_DISTANCE`

### `org.bukkit.block`

- Added interface — `PotentSulfur`
- `Bed` — `interface Bed extends TileState,Colorable` → `@Deprecated interface Bed extends TileState,Colorable`
- `Biome` — added `SULFUR_CAVES`
- `BlockType` — added 28 fields including `CHISELED_CINNABAR`, `CHISELED_SULFUR`, `CINNABAR` · changed `POINTED_DRIPSTONE`
- `CreakingHeart` — added `getCreaking()`, `setCreaking()`, `spawnCreaking()`, `spreadResin()`

### `org.bukkit.block.data.type`

- Removed enum — `PointedDripstone.Thickness`
- Added interfaces — `PotentSulfur`, `Speleothem`
- Added enums — `PotentSulfur.State`, `Speleothem.Thickness`
- `PointedDripstone` — `interface PointedDripstone extends Waterlogged` → `@Deprecated interface PointedDripstone extends Speleothem` · removed `getThickness()`, `getVerticalDirection()`, `getVerticalDirections()`, `setThickness()`, `setVerticalDirection()`

### `org.bukkit.command`

- `CommandSender` — added `sendMessage()` ×3 · removed `sendMessage()`
- `ProxiedCommandSender` — added `sendMessage()` ×3 · removed `sendMessage()`

### `org.bukkit.damage`

- `DamageSource` — added `getDamageContext()`
- `DamageSource.Builder` — added `withDamageContext()`
- `DamageType` — added `SULFUR_CUBE_HOT`

### `org.bukkit.entity`

- Added interfaces — `AbstractCubeMob`, `SulfurCube`, `SulfurCube.Archetype`
- `Entity` — `interface Entity extends Metadatable,CommandSender,Nameable,PersistentDataHolder,net.kyori.adventure.text.event.HoverEventSource<net.kyori.adventure.text.event.HoverEvent.ShowEntity>,net.kyori.adventure.sound.Sound.Emitter,DataComponentView` → `interface Entity extends Metadatable,CommandSender,Nameable,PersistentDataHolder,HoverEventSource<HoverEvent.ShowEntity>,net.kyori.adventure.sound.Sound.Emitter,net.kyori.adventure.sound.Sound.Source.Provider,DataComponentView` · added `getRemovalReason()`, `getRemoveEventCause()`, `getSoundCategory()`, `setRotation()`
- `EntityType` — added `getSpawnCategory()`
- `Firework` — changed `getLife()`, `getMaxLife()`
- `LivingEntity` — added `getHurtSound()`, `getSoundPitch()`, `getSoundVolume()` · changed `addPotionEffect()` ×2
- `MagmaCube` — `interface MagmaCube extends Slime` → `interface MagmaCube extends AbstractCubeMob,Enemy` · added `setSize()`
- `Mob` — deprecated `getDespawnInPeacefulOverride()`, `setDespawnInPeacefulOverride()`
- `Player` — `interface Player extends HumanEntity,Conversable,OfflinePlayer,PluginMessageRecipient,net.kyori.adventure.identity.Identified,net.kyori.adventure.bossbar.BossBarViewer,com.destroystokyo.paper.network.NetworkClient` → `interface Player extends HumanEntity,Conversable,OfflinePlayer,PluginMessageRecipient,net.kyori.adventure.identity.Identified,net.kyori.adventure.bossbar.BossBarViewer,com.destroystokyo.paper.network.NetworkClient,ObjectContentsLike` · added `asObjectContents()`, `playSound()`, `resetFlyingTicks()`, `setRotation()`, `unsetFixedPose()`
- `Slime` — `interface Slime extends Mob,Enemy` → `interface Slime extends AbstractCubeMob,Enemy` · removed `canWander()`, `getSize()`, `setWander()`
- `Vex` — added `getOwner()`, `setOwner()` · changed `getLifeTicks()`, `getSummoner()`, `hasLimitedLife()`, `setSummoner()`

### `org.bukkit.event.entity`

- `EntityDamageByBlockEvent` — deprecated `EntityDamageByBlockEvent()`
- `EntityDamageEvent` — deprecated `EntityDamageEvent()`
- `EntityDamageEvent.DamageCause` — deprecated `CAMPFIRE`, `HOT_FLOOR`
- `EntityPotionEffectEvent` — added `EntityPotionEffectEvent()`, `getEntity()`, `getSource()` · removed `EntityPotionEffectEvent()`
- `PigZapEvent` — `class PigZapEvent extends EntityZapEvent implements Cancellable` → `@Deprecated class PigZapEvent extends EntityZapEvent` · deprecated `getLightning()`
- `SlimeSplitEvent` — added `SlimeSplitEvent()` · removed `SlimeSplitEvent()` · changed `getEntity()`

### `org.bukkit.event.player`

- `PlayerKickEvent.Cause` — deprecated `KICK_COMMAND`

### `org.bukkit.generator`

- `LimitedRegion` — removed `getBlockData()`, `getBlockState()`, `setBlockData()`

### `org.bukkit.inventory`

- Added interface — `RecipeChoice.PredicateChoice`
- `ItemType` — added 31 fields including `CHISELED_CINNABAR`, `CHISELED_SULFUR`, `CINNABAR` · changed 16 fields including `BLACK_BED`, `BLUE_BED`, `BROWN_BED`
- `RecipeChoice` — added `exactChoice()` ×2, `predicateChoice()`
- `RecipeChoice.ExactChoice` — deprecated `ExactChoice()` ×3

### `org.bukkit.inventory.meta`

- Removed interface — `BookMeta.BookMetaBuilder`
- `BookMeta` — `interface BookMeta extends WritableBookMeta,net.kyori.adventure.inventory.Book` → `interface BookMeta extends WritableBookMeta` · added `pages()` ×3 · removed `toBuilder()`
- `TropicalFishBucketMeta` — added `hasBodyColor()`, `hasPattern()`, `hasPatternColor()` · deprecated `hasVariant()`
- `WritableBookMeta` — `interface WritableBookMeta extends ItemMeta` → `interface WritableBookMeta extends ItemMeta,BookLike`

### `org.bukkit.inventory.meta.trim`

- `TrimMaterial` — added `create()` · changed `description()`, `getKey()`, `key()`
- `TrimPattern` — added `create()` · changed `description()`, `getKey()`, `key()`

### `org.bukkit.tag`

- `DamageTypeTags` — added `SULFUR_CUBE_WITH_BLOCK_IMMUNE_TO`

## Release 26.3

Compared with **26.2**.

### `com.destroystokyo.paper`

- `MaterialTags` — deprecated `MUSHROOMS`, `ORES`
- `ParticleBuilder` — added `randomizationType()` ×2, `speed()` ×2, `speedX()`, `speedY()`, `speedZ()` · deprecated `extra()` ×2

### `com.destroystokyo.paper.entity.ai`

- `VanillaGoal` — added `CAT_LIE_ON_BLOCK`, `DOLPHIN_MOVE_TO_ITEM`, `TRY_FIND_LIQUID` · removed `CAT_LIE_ON_BED`, `TRY_FIND_WATER`

### `com.destroystokyo.paper.entity.villager`

- `Reputation` — added `getReputationsSet()`

### `com.destroystokyo.paper.event.brigadier`

- `CommandRegisteredEvent` — `@Deprecated class CommandRegisteredEvent<S extends com.destroystokyo.paper.brigadier.BukkitBrigadierCommandSource> extends ServerEvent implements Cancellable` → `@Deprecated class CommandRegisteredEvent<S extends BukkitBrigadierCommandSource> extends ServerEvent implements Cancellable` · added `CommandRegisteredEvent()` · removed `CommandRegisteredEvent()`

### `com.destroystokyo.paper.event.player`

- `PlayerConnectionCloseEvent` — added `PlayerConnectionCloseEvent()`, `getSocketAddress()` · removed `PlayerConnectionCloseEvent()`

### `com.destroystokyo.paper.network`

- `NetworkClient` — added `getSocketAddress()`

### `com.destroystokyo.paper.utils`

- `PaperPluginLogger` — `class PaperPluginLogger extends Logger` → `[final] class PaperPluginLogger extends Logger`

### `io.papermc.paper`

- `InternalAPIBridge` — added `createPersistentDataKey()`, `restricted()`, `rollEnchantmentOffers()` · removed `restricted()`

### `io.papermc.paper.block.pot`

- Added interface — `PotPatternType`
- Added class — `PotPatternTypes`

### `io.papermc.paper.command.brigadier`

- `BasicCommand` — changed `execute()`
- `CommandSourceStack` — added `sendFailure()`, `sendReply()`, `sendRichFailure()`, `sendRichReply()`, `sendRichSuccess()`, `sendSuccess()` ×2
- `Commands` — added `unrestricted()`

### `io.papermc.paper.datacomponent`

- `DataComponentTypes` — added 9 fields including `ATTACK_ANIMATION`, `CUSHION_COLOR`, `INTERACT_ANIMATION` · removed `MAP_COLOR`, `SWING_ANIMATION`

### `io.papermc.paper.datacomponent.item`

- Removed interfaces — `MapItemColor`, `MapItemColor.Builder`
- Added interfaces — `MobVisibility`, `SignText`, `SignText.Builder`, `VillagerFood`

### `io.papermc.paper.datacomponent.item.consumable`

- `ConsumeEffect` — added `teleportRandomlyEffect()`
- `ConsumeEffect.TeleportRandomly` — added `directionalParticles()`

### `io.papermc.paper.entity`

- Added interface — `PlayerPostEffects`

### `io.papermc.paper.event.block`

- `CompostItemEvent` — added `CompostItemEvent()`, `getLevelsToRaise()`, `setLevelsToRaise()` · removed `CompostItemEvent()` · deprecated `setWillRaiseLevel()`

### `io.papermc.paper.event.entity`

- Added classes — `EntityBreakByEntityEvent`, `EntityBreakEvent`, `EntityLandEvent`, `EntityPotentSulfurLaunchEvent`, `ItemTransportingEntitySortEvent`
- Added enum — `EntityBreakEvent.RemoveCause`
- `EntityCompostItemEvent` — added `EntityCompostItemEvent()` · removed `EntityCompostItemEvent()`

### `io.papermc.paper.event.inventory`

- Added classes — `PlayerBundleItemSelectEvent`, `PrepareHopperTransferEvent`
- Added enum — `PlayerBundleItemSelectEvent.Direction`

### `io.papermc.paper.event.player`

- Added classes — `PlayerAdvancementCriterionRevokeEvent`, `PlayerAdvancementRevokeEvent`
- `PlayerLecternPageChangeEvent` — added `PlayerLecternPageChangeEvent()`, `getInventory()` · removed `PlayerLecternPageChangeEvent()`

### `io.papermc.paper.persistence`

- Added interface — `PersistentDataKey`
- `PersistentDataContainerView` — added `get()`, `getOrDefault()`, `getPrimitiveStorageType()`, `has()` · changed `serializeToBytes()`

### `io.papermc.paper.potion`

- `PotionMix` — `[final] class PotionMix implements Keyed` → `@Deprecated [final] class PotionMix implements Keyed`

### `io.papermc.paper.registry`

- `RegistryKey` — added `DECORATED_POT_PATTERN`, `TIMELINE`, `WORLD_CLOCK`

### `io.papermc.paper.registry.data`

- Added interfaces — `DecoratedPotPatternRegistryEntry`, `DecoratedPotPatternRegistryEntry.Builder`, `TimelineRegistryEntry`, `TimelineRegistryEntry.Builder`, `TimelineRegistryEntry.TimeMarker`, `WorldClockRegistryEntry`, `WorldClockRegistryEntry.Builder`
- `InstrumentRegistryEntry` — added `durabilityDamage()`
- `InstrumentRegistryEntry.Builder` — added `durabilityDamage()`
- `TrimMaterialRegistryEntry` — added `paletteId()` · removed `assetPathOverrides()`, `baseAssetPath()`
- `TrimMaterialRegistryEntry.Builder` — added `paletteId()` · removed `assetPathOverrides()`, `baseAssetPath()`

### `io.papermc.paper.registry.data.dialog`

- `DialogInstancesProvider` — added `staticAction()` · removed `staticAction()`

### `io.papermc.paper.registry.data.dialog.action`

- `DialogAction` — added `staticAction()` · removed `staticAction()`
- `DialogAction.StaticAction` — changed `value()`

### `io.papermc.paper.registry.event`

- `RegistryEvents` — added `DECORATED_POT_PATTERN`, `TIMELINE`, `WORLD_CLOCK`

### `io.papermc.paper.registry.holder`

- `RegistryHolder` — `[sealed] interface RegistryHolder<API,ENTRY> permits RegistryHolder.Reference,RegistryHolder.Inlined` → `[sealed] interface RegistryHolder<T,E> permits RegistryHolder.Reference,RegistryHolder.Inlined`
- `RegistryHolder.Inlined` — `[non-sealed] interface Inlined<API,ENTRY> extends RegistryHolder<API,ENTRY>` → `[non-sealed] interface Inlined<T,E> extends RegistryHolder<T,E>` · changed `entry()`
- `RegistryHolder.Reference` — `[non-sealed] interface Reference<API,ENTRY> extends RegistryHolder<API,ENTRY>` → `[non-sealed] interface Reference<T,E> extends RegistryHolder<T,E>` · changed `key()`

### `io.papermc.paper.registry.keys`

- Added classes — `DecoratedPotPatternKeys`, `TimelineKeys`, `WorldClockKeys`
- `BiomeKeys` — added `DAPPLED_FOREST`
- `BlockTypeKeys` — added 90 fields including `BLACK_CONCRETE_SLAB`, `BLACK_CONCRETE_STAIRS`, `BLACK_WOOL_SLAB`
- `DataComponentTypeKeys` — added 13 fields including `ATTACK_ANIMATION`, `BLOCK_TRANSFORMER`, `BREWING_FUEL` · removed `MAP_COLOR`, `SWING_ANIMATION`
- `ItemTypeKeys` — added 121 fields including `ABANDONED_CAMP_MAP`, `BLACK_CONCRETE_SLAB`, `BLACK_CONCRETE_STAIRS`
- `MapDecorationTypeKeys` — added `ABANDONED_CAMP`, `ANCIENT_CITY`, `DESERT_PYRAMID`, `MINESHAFT`, `OCEAN_RUIN_WARM`
- `SoundEventKeys` — added 23 fields including `BLOCK_POPLAR_LEAVES_AMBIENT`, `BLOCK_POPLAR_LEAVES_BREAK`, `BLOCK_POPLAR_LEAVES_FALL`
- `StructureKeys` — added 18 fields including `ABANDONED_CAMP_BAMBOO_JUNGLE`, `ABANDONED_CAMP_BIRCH_FOREST`, `ABANDONED_CAMP_CHERRY_GROVE`

### `io.papermc.paper.registry.keys.tags`

- Added class — `TimelineTagKeys`
- `BiomeTagKeys` — added 18 fields including `HAS_STRUCTURE_ABANDONED_CAMP_BAMBOO_JUNGLE`, `HAS_STRUCTURE_ABANDONED_CAMP_BIRCH_FOREST`, `HAS_STRUCTURE_ABANDONED_CAMP_CHERRY_GROVE`
- `BlockTypeTagKeys` — added 38 fields including `BLOCKS_DOLPHIN_JUMP`, `BLOCKS_FLUID_FLOW`, `BLOCKS_LAVA_FIRE_SPREAD` · removed `CONVERTABLE_TO_MUD`, `NETHER_CARVER_REPLACEABLES`, `OVERWORLD_CARVER_REPLACEABLES`
- `DamageTypeTagKeys` — added `BYPASSES_COOLDOWN`, `NO_WOLF_RETALIATION`
- `EntityTypeTagKeys` — added `CANNOT_BE_DISMOUNTED_BY_ITEM_USAGE`
- `FluidTagKeys` — added `AXOLOTL_TRIES_TO_FIND`, `DOLPHIN_TRIES_TO_FIND`, `ENTITY_FLOATABLE`, `FROG_TRIES_TO_FIND_LAND_NEAR`
- `ItemTypeTagKeys` — added 13 fields including `BREWING_POTION_INPUTS`, `CLONABLE_MAPS`, `CONCRETE_SLABS` · removed `BREWING_FUEL`
- `PotionTypeTagKeys` — added `DOUSES_FIRE`, `EXTINGUISHES_ENTITIES`, `HURTS_WATER_SENSITIVE_ENTITIES`, `REHYDRATES_AXOLOTLS`
- `StructureTagKeys` — added 18 fields including `ABANDONED_CAMP`, `ON_ABANDONED_CAMP_BAMBOO_JUNGLE`, `ON_ABANDONED_CAMP_BIRCH_FOREST` · removed `ON_JUNGLE_EXPLORER_MAPS`, `ON_OCEAN_EXPLORER_MAPS`, `ON_SWAMP_EXPLORER_MAPS`, `ON_TRIAL_CHAMBERS_MAPS`, `ON_WOODLAND_EXPLORER_MAPS`

### `io.papermc.paper.world`

- Added interfaces — `Timeline`, `WorldClock`
- Added classes — `Timelines`, `WorldClocks`

### `io.papermc.paper.world.chunk`

- Added enum — `ChunkGenerationState`

### `org.bukkit`

- Added enum — `Particle.RandomizationType`
- `Bukkit` — added `addRecipes()`, `createExplorerMap()` ×2, `hasRecipe()`, `removeRecipes()` · deprecated `addRecipe()`, `getPotionBrewer()`, `removeRecipe()`
- `Color` — `[final] class Color implements ConfigurationSerializable` → `[final] class Color implements ConfigurationSerializable,ARGBLike` · added `alpha()`, `blue()`, `green()`, `red()`
- `Server` — added `addRecipes()`, `createExplorerMap()` ×4, `hasRecipe()`, `removeRecipes()` · removed `createExplorerMap()` ×2 · deprecated `getPotionBrewer()` · changed `addRecipe()` ×2, `removeRecipe()` ×2
- `Sound` — added 23 fields including `BLOCK_POPLAR_LEAVES_AMBIENT`, `BLOCK_POPLAR_LEAVES_BREAK`, `BLOCK_POPLAR_LEAVES_FALL`
- `Tag` — added 56 fields including `BLOCKS_DOLPHIN_JUMP`, `BLOCKS_FLUID_FLOW`, `BLOCKS_LAVA_FIRE_SPREAD` · removed `ITEMS_BREWING_FUEL`, `NETHER_CARVER_REPLACEABLES`, `OVERWORLD_CARVER_REPLACEABLES` · deprecated `CONVERTABLE_TO_MUD`
- `Warning` — added `propagate()`
- `World` — added `getChunkGenerationState()`, `getChunkGenerationStateAsync()`, `getClockRate()`, `getDefaultClock()`, `getFullTime()`, `isClockPaused()`, `setClockPaused()`, `setClockRate()`, `setFullTime()`, `spawnParticle()` · changed `spawnParticle()`

### `org.bukkit.advancement`

- `AdvancementDisplay` — changed `getX()`, `getY()`

### `org.bukkit.ban`

- `ProfileBanList` — added `addBan()` ×2 · removed `addBan()` ×2

### `org.bukkit.block`

- `Biome` — added `DAPPLED_FOREST`
- `BlockType` — added `getInstrument()`, 90 fields including `BLACK_CONCRETE_SLAB`, `BLACK_CONCRETE_STAIRS`, `BLACK_WOOL_SLAB`
- `DecoratedPot.Side` — `[static] enum Side` → `enum Side`
- `DecoratedPot.WobbleStyle` — `[static] enum WobbleStyle` → `enum WobbleStyle`
- `Sign` — added `getInteractableSideFor()` ×2, `isOperatorFeaturesAllowed()`, `line()`, `setAllowedEditorUniqueId()`, `setOperatorFeaturesAllowed()` · removed `getInteractableSideFor()` ×2, `line()`, `setAllowedEditorUniqueId()` · changed `getAllowedEditorUniqueId()`, `getColor()`, `getLine()`, `getLines()`, `isEditable()`, `isGlowingText()`, `line()`, `lines()`, `setColor()`, `setEditable()`, `setGlowingText()`, `setLine()`

### `org.bukkit.block.banner`

- `PatternType` — changed `key()`

### `org.bukkit.block.data`

- Added interface — `AttachableDirectional`

### `org.bukkit.block.data.type`

- Removed interface — `PinkPetals`
- Added interface — `ShelfMushroom`
- `Grindstone` — `interface Grindstone extends Directional,FaceAttachable` → `interface Grindstone extends AttachableDirectional`
- `Switch` — `interface Switch extends Directional,FaceAttachable,Powerable` → `interface Switch extends AttachableDirectional,Powerable`

### `org.bukkit.block.sign`

- `SignSide` — added `line()` · removed `line()` · changed `line()`, `lines()`

### `org.bukkit.enchantments`

- `EnchantmentOffer` — added `equals()`, `hashCode()`, `rollEnchantmentOffers()`

### `org.bukkit.entity`

- Added interface — `Cushion`
- `Entity` — added `addAdditionalAlliedRule()`, `getAdditionalAlliedRules()`, `getAirDrag()`, `getDefaultGravity()`, `getGravity()`, `getInvulnerableTime()`, `getWeapon()`, `isAlliedTo()`, `isInvulnerableTo()`, `isMarkedInvulnerable()`, `removeAdditionalAlliedRule()` ×2, `setInvulnerableTime()` · changed `isInvulnerable()`
- `FishHook` — added `getMaxFishHookDistance()`, `setMaxFishHookDistance()`
- `HumanEntity` — added `canCriticalAttack()`
- `LivingEntity` — added `swingHand()` · changed `getRemoveWhenFarAway()`, `setRemoveWhenFarAway()`
- `Mob` — added `isPersistenceRequired()`, `setPersistenceRequired()` · changed `getDespawnInPeacefulOverride()`, `setDespawnInPeacefulOverride()`
- `Player` — added `getSocketAddress()`, `postEffects()`, `spawnParticle()` · changed `sendSignChange()` ×7, `spawnParticle()`

### `org.bukkit.entity.boat`

- Added interfaces — `PoplarBoat`, `PoplarChestBoat`

### `org.bukkit.entity.memory`

- `MemoryKey` — removed `IS_TEMPTED`

### `org.bukkit.event`

- `HandlerList` — added `hasListeners()`

### `org.bukkit.event.player`

- `AsyncPlayerPreLoginEvent` — added `AsyncPlayerPreLoginEvent()`, `getRawSocketAddress()` · removed `AsyncPlayerPreLoginEvent()`
- `PlayerAnimationEvent` — `class PlayerAnimationEvent extends PlayerEvent implements Cancellable` → `@Deprecated class PlayerAnimationEvent extends PlayerEvent implements Cancellable`
- `PlayerLoginEvent` — added `PlayerLoginEvent()`, `getRealSocketAddress()`
- `PlayerTakeLecternBookEvent` — added `PlayerTakeLecternBookEvent()`, `getInventory()` · removed `PlayerTakeLecternBookEvent()`

### `org.bukkit.event.server`

- `ServerListPingEvent` — added `ServerListPingEvent()` ×2, `getSocketAddress()` · removed `ServerListPingEvent()` ×2

### `org.bukkit.event.world`

- `ClockTimeSkipEvent` — added `ClockTimeSkipEvent()`, `getClock()` · removed `ClockTimeSkipEvent()`
- `TimeSkipEvent` — added `TimeSkipEvent()` · removed `TimeSkipEvent()`, `getHandlerList()`, `getHandlers()`

### `org.bukkit.generator`

- `BiomeParameterPoint` — changed `getMaxContinentalness()`, `getMaxDepth()`, `getMaxErosion()`, `getMaxHumidity()`, `getMaxTemperature()`, `getMaxWeirdness()`, `getMinContinentalness()`, `getMinDepth()`, `getMinErosion()`, `getMinHumidity()`, `getMinTemperature()`, `getMinWeirdness()`

### `org.bukkit.generator.structure`

- `Structure` — added 18 fields including `ABANDONED_CAMP_BAMBOO_JUNGLE`, `ABANDONED_CAMP_BIRCH_FOREST`, `ABANDONED_CAMP_CHERRY_GROVE`

### `org.bukkit.inventory`

- Added class — `BrewingRecipe`
- `ItemType` — added 121 fields including `ABANDONED_CAMP_MAP`, `BLACK_CONCRETE_SLAB`, `BLACK_CONCRETE_STAIRS`

### `org.bukkit.inventory.meta`

- `MapMeta` — changed `getColor()`, `getLocationName()`, `hasColor()`, `hasLocationName()`, `setColor()`, `setLocationName()`

### `org.bukkit.inventory.view`

- `MerchantView` — added `updateRecipes()`

### `org.bukkit.map`

- `MapCursor.Type` — added `ABANDONED_CAMP`, `ANCIENT_CITY`, `DESERT_PYRAMID`, `MINESHAFT`, `OCEAN_RUIN_WARM`
- `MapRenderer` — added `allowsMapUnload()`

### `org.bukkit.persistence`

- `PersistentDataContainer` — added `remove()`, `set()`

### `org.bukkit.plugin.messaging`

- `StandardMessenger` — changed `validateAndCorrectChannel()`, `validateChannel()`

### `org.bukkit.potion`

- `PotionBrewer` — `interface PotionBrewer` → `@Deprecated interface PotionBrewer` · deprecated `resetPotionMixes()` · changed `addPotionMix()`, `removePotionMix()`
- `PotionEffectType` — deprecated `getCategory()`
- `PotionEffectType.Category` — changed `getColor()`
- `PotionEffectTypeCategory` — `enum PotionEffectTypeCategory` → `@Deprecated enum PotionEffectTypeCategory`

### `org.bukkit.projectiles`

- `ProjectileSource` — added `launchProjectile()` · removed `launchProjectile()`

### `org.bukkit.tag`

- `DamageTypeTags` — added `BYPASSES_COOLDOWN`, `NO_WOLF_RETALIATION`

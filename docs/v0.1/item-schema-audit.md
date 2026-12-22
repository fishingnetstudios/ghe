# Item schema audit for Ghe 0.1

This audit compares the item schemas with Paper 1.21.4 (server build 232, Java 21) and Paper 26.3 (build 277, Java 25). It covers the existing metadata families and their component builders. It does not claim a typed wrapper for every unrelated entry in Minecraft's data component registry.

The tables use the Warps kebab-case policy. The first two list the stack and metadata entry points. Each subsequent table covers a nested schema, including values shared with other Ghe features. The Paper column names the API member, builder, constructor argument or stored value used to represent the field. **Yes** means the version has a representation, subject to material compatibility, registry contents and legal combinations. **Omit** means an explicit request fails on that version, even for false or an empty list.

See [portable examples](../../examples/warps/items.yml) and [Paper 26.3 examples](../../examples/warps/items-26.3.yml). Copy one entry's value into a Warps icon. The [usage guide](../usage.md#configure-a-warps-icon) explains how to combine them.

## Minimum supported Paper versions

The minimum in each `@Describe` is the first verified Paper API release that supplies the members Ghe uses, with a floor of 1.21.4. A Minecraft feature can predate its Paper setter. Each field in a nested section has its own minimum. Enum constants and registry entries depend on the running server. Consult the linked type Javadoc for individual values.

| Minimum Paper | Settings | Required Paper API |
| --- | --- | --- |
| 1.21.4 | All other fields | Baseline API. Map tint is available only through 26.2. |
| 1.21.5 | `hidden-components`, `equippable.equip-on-interact`, `tool.can-destroy-blocks-in-creative` | `TooltipDisplay`, `EquippableComponent.setEquipOnInteract`, `Tool.Builder.canDestroyBlocksInCreative` |
| 1.21.6 | Attribute modifier `hidden` and `display` | `AttributeModifierDisplay` and the matching `ItemAttributeModifiers.Builder.addModifier` overload |
| 1.21.9 | `skull.profile.skin-patch` and its fields | `ResolvableProfile.SkinPatchBuilder` and `ResolvableProfile.Builder.skinPatch` |
| 26.1.1 | `equippable.shearable`, `equippable.shearing-sound`, `damage-resistant-types` | `EquippableComponent.setCanBeSheared`, `EquippableComponent.setShearingSound`, `DamageResistant.damageResistant(RegistryKeySet)` |

The [Paper API catalog](../paperapi-changelog.md) has no separate 26.1 build. The first indexed Paper release after 1.21.11 is 26.1.1. These minimums document the available evidence. Runtime validation still checks capabilities directly.

## Decisions and aliases

- Use the material's metadata and commit once before applying typed stack components. Never retain live stacks, inventory snapshots or profiles between renders. All registry, profile, item, block state and snapshot operations run on the server owner. The host supplies placeholder values and resolves live players by UUID.
- Adventure components cover legacy name, lore, title, author and page overloads. Writable pages remain plain strings. Filtered pages pair positionally with unfiltered pages. Numeric custom model data corresponds to the first float. Colorable armor implements both trim and leather dye interfaces.
- Damage resistance uses a tag on both versions. The newer registry-set signature additionally permits a list of individual damage types. The old fire-resistance switch corresponds to the tag `minecraft:is_fire`.
- Use `map.id` for a map view's identifier and `potion.base` for a registry key including long or strong variants. The legacy map location name and localized item name have no independent client property. Paper 26.3 retains an empty map-color setter and an empty jukebox tooltip setter. The former has no equivalent. For the latter, hide the jukebox component in the tooltip display.
- `spawn-egg.entity` selects the custom entity type. The legacy spawned-type setter always fails. The snapshot schema supports the listed entity flags, not arbitrary entity NBT. The block state schema edits unplaced container, sign and spawner snapshots. It does not deserialize live block entities. Registry keys, block state property names, map marker IDs and persistent keys remain literal.
- Skull owner and profile overloads share one detached profile. The optional skin patch belongs to the rendered head. It does not change the player's profile. Ghe never calls a network completion method.
- Setter overloads, getters, clones, removal helpers, serialization versions and derived state do not create additional persisted fields. A fresh render starts from material defaults. Use the native component map for explicit reset or removal. Component formats are server-specific. Avoid mixing a native component assignment with a typed writer for the same property.

## Evidence

The comparison uses the versioned public source artifacts for [1.21.4 ItemMeta](https://jd.papermc.io/paper/1.21.4/org/bukkit/inventory/meta/ItemMeta.html) and [26.3 ItemMeta](https://jd.papermc.io/paper/26.3/org/bukkit/inventory/meta/ItemMeta.html), the matching specialized interfaces, and the [1.21.4](https://jd.papermc.io/paper/1.21.4/io/papermc/paper/datacomponent/DataComponentTypes.html) and [26.3](https://jd.papermc.io/paper/26.3/io/papermc/paper/datacomponent/DataComponentTypes.html) component builders. The Paper Safety 26.4.1 inventory informed conservative ownership and copy handling. Endpoint smoke tests check representative combinations, not every possible field value.

## LocationConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `world` | `Bukkit.getWorld` | Yes | Yes |
| `x` | `Location.x` | Yes | Yes |
| `y` | `Location.y` | Yes | Yes |
| `z` | `Location.z` | Yes | Yes |
| `yaw` | `Location.yaw` | Yes | Yes |
| `pitch` | `Location.pitch` | Yes | Yes |

## ItemStackConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `material` | `ItemType.createItemStack` | Yes | Yes |
| `amount` | `ItemStack.setAmount` | Yes | Yes |
| `name` | `ItemMeta.displayName` | Yes | Yes |
| `lore` | `ItemMeta.lore` | Yes | Yes |
| `enchantments` | `ItemMeta.addEnchant` | Yes | Yes |
| `meta` | `ItemStack.setItemMeta` | Yes | Yes |
| `components` | `ItemStack.copyDataFrom` | Yes | Yes |

## ItemMetaConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `item-name` | `ItemMeta.itemName` | Yes | Yes |
| `item-model` | `ItemMeta.setItemModel` | Yes | Yes |
| `tooltip-style` | `ItemMeta.setTooltipStyle` | Yes | Yes |
| `rarity` | `ItemMeta.setRarity` | Yes | Yes |
| `glint` | `ItemMeta.setEnchantmentGlintOverride` | Yes | Yes |
| `glider` | `ItemMeta.setGlider` | Yes | Yes |
| `unbreakable` | `ItemMeta.setUnbreakable` | Yes | Yes |
| `max-stack-size` | `ItemMeta.setMaxStackSize` | Yes | Yes |
| `damage` | `Damageable.setDamage` | Yes | Yes |
| `max-damage` | `Damageable.setMaxDamage` | Yes | Yes |
| `repair-cost` | `Repairable.setRepairCost` | Yes | Yes |
| `custom-model-data` | `ItemMeta.setCustomModelDataComponent` | Yes | Yes |
| `food` | `ItemMeta.setFood` | Yes | Yes |
| `equippable` | `ItemMeta.setEquippable` | Yes | Yes |
| `stored-enchantments` | `EnchantmentStorageMeta.addStoredEnchant` | Yes | Yes |
| `armor-trim` | `ArmorMeta.setTrim` | Yes | Yes |
| `leather-armor` | `LeatherArmorMeta.setColor` | Yes | Yes |
| `armor-stand` | `ArmorStandMeta` | Yes | Yes |
| `banner` | `BannerMeta.setPatterns` | Yes | Yes |
| `shield` | `ShieldMeta.setBaseColor` | Yes | Yes |
| `block-data` | `BlockDataMeta.setBlockData` | Yes | Yes |
| `block-state` | `BlockStateMeta.setBlockState` | Yes | Yes |
| `writable-book` | `WritableBookContent` | Yes | Yes |
| `written-book` | `WrittenBookContent` | Yes | Yes |
| `knowledge-book` | `KnowledgeBookMeta.setRecipes` | Yes | Yes |
| `bundle` | `BundleMeta.setItems` | Yes | Yes |
| `crossbow` | `CrossbowMeta.setChargedProjectiles` | Yes | Yes |
| `compass` | `CompassMeta` | Yes | Yes |
| `map` | `MapMeta` | Yes | Yes |
| `firework-star` | `FireworkEffectMeta.setEffect` | Yes | Yes |
| `firework` | `FireworkMeta` | Yes | Yes |
| `potion` | `PotionMeta` | Yes | Yes |
| `suspicious-stew` | `SuspiciousStewMeta` | Yes | Yes |
| `ominous-bottle` | `OminousBottleMeta` | Yes | Yes |
| `axolotl-bucket` | `AxolotlBucketMeta` | Yes | Yes |
| `tropical-fish-bucket` | `TropicalFishBucketMeta` | Yes | Yes |
| `spawn-egg` | `SpawnEggMeta` | Yes | Yes |
| `skull` | `SkullMeta` | Yes | Yes |
| `instrument` | `MusicInstrumentMeta` | Yes | Yes |
| `jukebox-playable` | `ItemMeta.setJukeboxPlayable` | Yes | Yes |
| `use-cooldown` | `ItemMeta.setUseCooldown` | Yes | Yes |
| `tool` | `ItemMeta.setTool` | Yes | Yes |
| `durability` | `Damageable` | Yes | Yes |
| `repair` | `Repairable` | Yes | Yes |
| `enchantable` | `ItemMeta.setEnchantable` | Yes | Yes |
| `hide-tooltip` | `ItemMeta.setHideTooltip` | Yes | Yes |
| `item-flags` | `ItemMeta.addItemFlags` | Yes | Yes, ItemFlag via TooltipDisplay |
| `hidden-components` | `TooltipDisplay.hiddenComponents` | Omit | Yes |
| `use-remainder` | `ItemMeta.setUseRemainder` | Yes | Yes |
| `can-break` | `DataComponentTypes.CAN_BREAK` | Yes | Yes |
| `can-place-on` | `DataComponentTypes.CAN_PLACE_ON` | Yes | Yes |
| `damage-resistant` | `DamageResistant.damageResistant` | Yes | Yes, RegistryKeySet |
| `damage-resistant-types` | `DamageResistant.damageResistant` | Omit | Yes |
| `attribute-modifiers` | `ItemMeta.addAttributeModifier` | Yes | Yes |
| `persistent-data` | `PersistentDataContainer.set` | Yes | Yes |

## CustomModelData

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `floats` | `CustomModelDataComponent.setFloats` | Yes | Yes |
| `flags` | `CustomModelDataComponent.setFlags` | Yes | Yes |
| `strings` | `CustomModelDataComponent.setStrings` | Yes | Yes |
| `colors` | `CustomModelDataComponent.setColors` | Yes | Yes |

## Food

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `nutrition` | `FoodComponent.setNutrition` | Yes | Yes |
| `saturation` | `FoodComponent.setSaturation` | Yes | Yes |
| `always-edible` | `FoodComponent.setCanAlwaysEat` | Yes | Yes |

## Equipment

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `slot` | `EquippableComponent.setSlot` | Yes | Yes |
| `model` | `EquippableComponent.setModel` | Yes | Yes |
| `camera-overlay` | `EquippableComponent.setCameraOverlay` | Yes | Yes |
| `dispensable` | `EquippableComponent.setDispensable` | Yes | Yes |
| `swappable` | `EquippableComponent.setSwappable` | Yes | Yes |
| `damage-on-hurt` | `EquippableComponent.setDamageOnHurt` | Yes | Yes |
| `shearable` | `EquippableComponent.setCanBeSheared` | Omit | Yes |
| `equip-sound` | `EquippableComponent.setEquipSound` | Yes | Yes |
| `allowed-entities` | `EquippableComponent.setAllowedEntities` | Yes | Yes |
| `equip-on-interact` | `EquippableComponent.setEquipOnInteract` | Omit | Yes |
| `shearing-sound` | `EquippableComponent.setShearingSound` | Omit | Yes |

## StoredEnchantmentsConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `levels` | `EnchantmentStorageMeta.addStoredEnchant` | Yes | Yes |

## ArmorTrimConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `material` | `ArmorTrim.material` | Yes | Yes |
| `pattern` | `ArmorTrim.pattern` | Yes | Yes |

## LeatherArmorConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `color` | `LeatherArmorMeta.setColor` | Yes | Yes |

## ArmorStandConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `invisible` | `ArmorStandMeta.setInvisible` | Yes | Yes |
| `no-base-plate` | `ArmorStandMeta.setNoBasePlate` | Yes | Yes |
| `show-arms` | `ArmorStandMeta.setShowArms` | Yes | Yes |
| `small` | `ArmorStandMeta.setSmall` | Yes | Yes |
| `marker` | `ArmorStandMeta.setMarker` | Yes | Yes |

## BannerConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `patterns` | `BannerMeta.setPatterns` | Yes | Yes |

## BannerLayerConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `pattern` | `Pattern.pattern` | Yes | Yes |
| `color` | `Pattern.color` | Yes | Yes |

## ShieldConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `base-color` | `ShieldMeta.setBaseColor` | Yes | Yes |

## BlockDataConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `properties` | `BlockDataMeta.setBlockData` | Yes | Yes |

## BlockStateConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `contents` | `TileStateInventoryHolder.getSnapshotInventory` | Yes | Yes |
| `front` | `SignSide.line` | Yes | Yes, SIGN_TEXT_FRONT |
| `back` | `SignSide.line` | Yes | Yes, SIGN_TEXT_BACK |
| `spawned-type` | `CreatureSpawner.setSpawnedType` | Yes | Yes |
| `front-color` | `SignSide.setColor` | Yes | Yes |
| `back-color` | `SignSide.setColor` | Yes | Yes |
| `front-glowing` | `SignSide.setGlowingText` | Yes | Yes |
| `back-glowing` | `SignSide.setGlowingText` | Yes | Yes |
| `waxed` | `Sign.setWaxed` | Yes | Yes |
| `spawner` | `CreatureSpawner` | Yes | Yes |

## ContainerSlotConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `slot` | `Inventory.setItem` | Yes | Yes |
| `item` | `Inventory.setItem` | Yes | Yes |

## SpawnerConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `delay` | `Spawner.setDelay` | Yes | Yes |
| `min-spawn-delay` | `Spawner.setMinSpawnDelay` | Yes | Yes |
| `max-spawn-delay` | `Spawner.setMaxSpawnDelay` | Yes | Yes |
| `spawn-count` | `Spawner.setSpawnCount` | Yes | Yes |
| `max-nearby-entities` | `Spawner.setMaxNearbyEntities` | Yes | Yes |
| `required-player-range` | `BaseSpawner.setRequiredPlayerRange` | Yes | Yes |
| `spawn-range` | `BaseSpawner.setSpawnRange` | Yes | Yes |

## WritableBookConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `pages` | `WritableBookContent.addFilteredPage` | Yes | Yes |
| `filtered-pages` | `Filtered.filtered` | Yes | Yes |

## WrittenBookConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `title` | `WrittenBookContent.title` | Yes | Yes |
| `author` | `WrittenBookContent.author` | Yes | Yes |
| `generation` | `WrittenBookContent.generation` | Yes | Yes |
| `pages` | `WrittenBookContent.addFilteredPage` | Yes | Yes |
| `filtered-title` | `Filtered.filtered` | Yes | Yes |
| `resolved` | `WrittenBookContent.resolved` | Yes | Yes |
| `filtered-pages` | `Filtered.filtered` | Yes | Yes |

## KnowledgeBookConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `recipes` | `KnowledgeBookMeta.setRecipes` | Yes | Yes |

## BundleConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `items` | `BundleMeta.setItems` | Yes | Yes |

## CrossbowConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `projectiles` | `CrossbowMeta.setChargedProjectiles` | Yes | Yes |

## CompassConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `lodestone` | `CompassMeta.setLodestone` | Yes | Yes |
| `tracked` | `CompassMeta.setLodestoneTracked` | Yes | Yes |

## MapConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `id` | `MapMeta.setMapId` | Yes | Yes |
| `scaling` | `MapMeta.setScaling` | Yes | Yes |
| `color` | `MapMeta.setColor` | Yes | Omit |
| `decorations` | `MapDecorations.put` | Yes | Yes |

## MapDecorationConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `type` | `MapCursor.Type` | Yes | Yes |
| `x` | `DecorationEntry.x` | Yes | Yes |
| `z` | `DecorationEntry.z` | Yes | Yes |
| `rotation` | `DecorationEntry.rotation` | Yes | Yes |

## FireworkStarConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `effect` | `FireworkEffectMeta.setEffect` | Yes | Yes |

## FireworkEffectConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `shape` | `FireworkEffect.Builder.with` | Yes | Yes |
| `colors` | `FireworkEffect.Builder.withColor` | Yes | Yes |
| `fade-colors` | `FireworkEffect.Builder.withFade` | Yes | Yes |
| `flicker` | `FireworkEffect.Builder.flicker` | Yes | Yes |
| `trail` | `FireworkEffect.Builder.trail` | Yes | Yes |

## FireworkConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `power` | `FireworkMeta.setPower` | Yes | Yes |
| `effects` | `FireworkMeta.addEffects` | Yes | Yes |

## PotionConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `base` | `PotionMeta.setBasePotionType` | Yes | Yes |
| `color` | `PotionMeta.setColor` | Yes | Yes |
| `custom-name` | `PotionMeta.setCustomPotionName` | Yes | Yes |
| `effects` | `PotionMeta.addCustomEffect` | Yes | Yes |

## PotionEffectConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `effect` | `PotionEffect.type` | Yes | Yes |
| `duration` | `PotionEffect.duration` | Yes | Yes |
| `amplifier` | `PotionEffect.amplifier` | Yes | Yes |
| `ambient` | `PotionEffect.ambient` | Yes | Yes |
| `particles` | `PotionEffect.particles` | Yes | Yes |
| `icon` | `PotionEffect.icon` | Yes | Yes |

## SuspiciousStewConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `effects` | `SuspiciousStewMeta.addCustomEffect` | Yes | Yes |

## StewEffectConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `effect` | `SuspiciousEffectEntry.effect` | Yes | Yes |
| `duration` | `SuspiciousEffectEntry.duration` | Yes | Yes |

## OminousBottleConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `amplifier` | `OminousBottleMeta.setAmplifier` | Yes | Yes |

## AxolotlBucketConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `variant` | `AxolotlBucketMeta.setVariant` | Yes | Yes |

## TropicalFishBucketConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `pattern` | `TropicalFishBucketMeta.setPattern` | Yes | Yes |
| `body-color` | `TropicalFishBucketMeta.setBodyColor` | Yes | Yes |
| `pattern-color` | `TropicalFishBucketMeta.setPatternColor` | Yes | Yes |

## SpawnEggConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `entity` | `SpawnEggMeta.setCustomSpawnedType` | Yes | Yes |
| `snapshot` | `SpawnEggMeta.setSpawnedEntity` | Yes | Yes |

## EntitySnapshotConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `invulnerable` | `Invulnerable` | Yes | Yes |
| `no-gravity` | `NoGravity` | Yes | Yes |
| `silent` | `Silent` | Yes | Yes |
| `glowing` | `Glowing` | Yes | Yes |
| `no-ai` | `NoAI` | Yes | Yes |
| `persistence-required` | `PersistenceRequired` | Yes | Yes |

## SkullConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `profile` | `SkullMeta.setPlayerProfile` | Yes | Yes |
| `note-block-sound` | `SkullMeta.setNoteBlockSound` | Yes | Yes |

## PlayerProfileConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `uuid` | `PlayerProfile.id` | Yes | Yes |
| `name` | `PlayerProfile.name` | Yes | Yes |
| `textures` | `ProfileProperty.value` | Yes | Yes |
| `signature` | `ProfileProperty.signature` | Yes | Yes |
| `skin-patch` | `ResolvableProfile.skinPatch` | Omit | Yes |
| `properties` | `PlayerProfile.setProperty` | Yes | Yes |

## SkinPatchConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `body` | `SkinPatchBuilder.body` | Omit | Yes |
| `cape` | `SkinPatchBuilder.cape` | Omit | Yes |
| `elytra` | `SkinPatchBuilder.elytra` | Omit | Yes |
| `model` | `SkinPatchBuilder.model` | Omit | Yes |

## ProfilePropertyConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `name` | `ProfileProperty.name` | Yes | Yes |
| `value` | `ProfileProperty.value` | Yes | Yes |
| `signature` | `ProfileProperty.signature` | Yes | Yes |

## InstrumentConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `key` | `MusicInstrumentMeta.setInstrument` | Yes | Yes |

## JukeboxPlayableConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `song` | `JukeboxPlayableComponent.setSong` | Yes | Yes |
| `show-in-tooltip` | `JukeboxPlayableComponent.setShowInTooltip` | Yes | Yes, TooltipDisplay |

## UseCooldownConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `seconds` | `UseCooldownComponent.setCooldownSeconds` | Yes | Yes |
| `group` | `UseCooldownComponent.setCooldownGroup` | Yes | Yes |

## ToolConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `default-mining-speed` | `ToolComponent.setDefaultMiningSpeed` | Yes | Yes |
| `damage-per-block` | `ToolComponent.setDamagePerBlock` | Yes | Yes |
| `rules` | `ToolComponent.addRule` | Yes | Yes |
| `can-destroy-blocks-in-creative` | `Tool.Builder.canDestroyBlocksInCreative` | Omit | Yes |

## ToolRuleConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `blocks` | `ToolRule.blocks` | Yes | Yes |
| `tag` | `ToolRule.blocks` | Yes | Yes |
| `speed` | `ToolRule.speed` | Yes | Yes |
| `correct-for-drops` | `ToolRule.correctForDrops` | Yes | Yes |

## DurabilityConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `damage` | `Damageable.setDamage` | Yes | Yes |
| `max-damage` | `Damageable.setMaxDamage` | Yes | Yes |

## RepairConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `cost` | `Repairable.setRepairCost` | Yes | Yes |

## BlockPredicateConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `blocks` | `BlockPredicate.Builder.blocks` | Yes | Yes |
| `tag` | `BlockPredicate.Builder.blocks` | Yes | Yes |

## AttributeModifierConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `key` | `AttributeModifier.key` | Yes | Yes |
| `amount` | `AttributeModifier.amount` | Yes | Yes |
| `operation` | `AttributeModifier.operation` | Yes | Yes |
| `slot-group` | `AttributeModifier.slotGroup` | Yes | Yes, Includes saddle |
| `hidden` | `AttributeModifierDisplay.hidden` | Omit | Yes |
| `display` | `AttributeModifierDisplay.override` | Omit | Yes |

## PersistentValueConfig

| YAML field | Paper representation | 1.21.4 | 26.3 |
| --- | --- | --- | --- |
| `byte-value` | `BYTE` | Yes | Yes |
| `short-value` | `SHORT` | Yes | Yes |
| `integer` | `INTEGER` | Yes | Yes |
| `long-value` | `LONG` | Yes | Yes |
| `float-value` | `FLOAT` | Yes | Yes |
| `double-value` | `DOUBLE` | Yes | Yes |
| `boolean-value` | `BOOLEAN` | Yes | Yes |
| `string` | `STRING` | Yes | Yes |
| `bytes` | `BYTE_ARRAY` | Yes | Yes |
| `integers` | `INTEGER_ARRAY` | Yes | Yes |
| `longs` | `LONG_ARRAY` | Yes | Yes |

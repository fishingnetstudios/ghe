# Paper constants in Config

The table counts public static final fields whose erased type is exactly the declaring public class or interface. It excludes enums, inherited fields and fields declared with a subtype. For example, most item constants use `ItemType.Typed`, so only `ItemType.AIR` matches. Counts come from the Paper API class files for 1.21.4, 26.3 build 277 stable and 26.4.1 build 79 alpha. The Bukkit API Diff sources confirm the extra `EquipmentSlotGroup.SADDLE` field on both newer versions.

## Default adapters

Ghe registers `EquipmentSlotGroup` and `DatapackSource` on the baseline. It adds `BedRuleResult` and `FallLocationType` when present. These types expose standalone named values. Registration reads the fields once per builder on the owner. Conversion only looks up names and singleton identities. Identity matters because two distinct bed failures compare equal on 26.3. No Bukkit methods run during token lookup.

## Other matches

- Keep registry entries, tags and other keyed game data as explicit lowercase identifiers. A field list can omit custom entries and change across versions.
- Generic keys and codecs carry a type parameter. Selecting one by name alone cannot validate its payload type.
- `Criteria`, `DamageEffect`, `BedEnterProblem` and `PoiType.Occupancy` initialize through server services. Hosts can use [explicit registration](../usage.md#use-named-paper-constants) after initialization for sets that satisfy the singleton contract.
- `Color` already uses hexadecimal values. `EulerAngle`, `Rotations` and `MinecraftFont` expose individual examples or defaults. `Prompt.END_OF_CONVERSATION` is null.

| Declaring type | 1.21.4 | 26.3 | 26.4.1 |
| --- | ---: | ---: | ---: |
| `com.destroystokyo.paper.ClientOption` | 9 | 9 | 9 |
| `io.papermc.paper.ban.BanListType` | 2 | 2 | 2 |
| `io.papermc.paper.block.bed.BedEnterProblem` | — | 5 | 5 |
| `io.papermc.paper.block.bed.BedRuleResult` | — | 3 | 3 |
| `io.papermc.paper.datapack.DatapackSource` | 6 | 6 | 6 |
| `io.papermc.paper.dialog.Dialog` | — | 3 | 3 |
| `io.papermc.paper.entity.poi.PoiType.Occupancy` | — | 3 | 3 |
| `io.papermc.paper.math.Rotations` | 1 | 1 | 1 |
| `io.papermc.paper.registry.RegistryKey` | 30 | 46 | 46 |
| `io.papermc.paper.world.damagesource.FallLocationType` | — | 8 | 8 |
| `org.bukkit.Art` | 50 | 51 | 51 |
| `org.bukkit.Color` | 17 | 17 | 17 |
| `org.bukkit.FeatureFlag` | 8 | 8 | 8 |
| `org.bukkit.Fluid` | 5 | 5 | 3 |
| `org.bukkit.GameEvent` | 80 | 81 | 81 |
| `org.bukkit.GameRule` | 53 | 60 | 60 |
| `org.bukkit.JukeboxSong` | 19 | 22 | 23 |
| `org.bukkit.MusicInstrument` | 8 | 8 | 8 |
| `org.bukkit.Registry` | 38 | 40 | 40 |
| `org.bukkit.Sound` | 1651 | 1991 | 2049 |
| `org.bukkit.StructureType` | 18 | 18 | 18 |
| `org.bukkit.Tag` | 341 | 620 | 649 |
| `org.bukkit.attribute.Attribute` | 32 | 40 | 40 |
| `org.bukkit.block.Biome` | 66 | 68 | 69 |
| `org.bukkit.block.banner.PatternType` | 43 | 43 | 43 |
| `org.bukkit.conversations.Prompt` | 1 | 1 | 1 |
| `org.bukkit.damage.DamageEffect` | 6 | 6 | 6 |
| `org.bukkit.damage.DamageType` | 49 | 51 | 51 |
| `org.bukkit.enchantments.Enchantment` | 42 | 43 | 43 |
| `org.bukkit.entity.Cat.SoundVariant` | — | 2 | 2 |
| `org.bukkit.entity.Cat.Type` | 11 | 11 | 11 |
| `org.bukkit.entity.Chicken.SoundVariant` | — | 2 | 2 |
| `org.bukkit.entity.Chicken.Variant` | — | 3 | 3 |
| `org.bukkit.entity.Cow.SoundVariant` | — | 2 | 2 |
| `org.bukkit.entity.Cow.Variant` | — | 3 | 3 |
| `org.bukkit.entity.Frog.Variant` | 3 | 3 | 3 |
| `org.bukkit.entity.Pig.SoundVariant` | — | 3 | 3 |
| `org.bukkit.entity.Pig.Variant` | — | 3 | 3 |
| `org.bukkit.entity.SulfurCube.Archetype` | — | 12 | 13 |
| `org.bukkit.entity.Villager.Profession` | 15 | 15 | 15 |
| `org.bukkit.entity.Villager.Type` | 7 | 7 | 7 |
| `org.bukkit.entity.Wolf.SoundVariant` | — | 7 | 7 |
| `org.bukkit.entity.Wolf.Variant` | 9 | 9 | 9 |
| `org.bukkit.entity.ZombieNautilus.Variant` | — | 2 | 2 |
| `org.bukkit.entity.memory.MemoryKey` | 24 | 45 | 45 |
| `org.bukkit.generator.structure.Structure` | 34 | 52 | 52 |
| `org.bukkit.generator.structure.StructureType` | 16 | 16 | 16 |
| `org.bukkit.inventory.EquipmentSlotGroup` | 10 | 11 | 11 |
| `org.bukkit.inventory.ItemType` | 1 | 1 | 1 |
| `org.bukkit.inventory.meta.tags.ItemTagType` | 11 | 11 | 11 |
| `org.bukkit.inventory.meta.trim.TrimMaterial` | 11 | 11 | 11 |
| `org.bukkit.inventory.meta.trim.TrimPattern` | 18 | 18 | 18 |
| `org.bukkit.map.MapCursor.Type` | 35 | 40 | 40 |
| `org.bukkit.map.MinecraftFont` | 1 | 1 | 1 |
| `org.bukkit.persistence.PersistentDataType` | 13 | 13 | 13 |
| `org.bukkit.potion.PotionEffectType` | 39 | 40 | 41 |
| `org.bukkit.scoreboard.Criteria` | 43 | 43 | 43 |
| `org.bukkit.util.EulerAngle` | 1 | 1 | 1 |

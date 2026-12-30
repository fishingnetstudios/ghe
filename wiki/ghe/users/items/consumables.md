# Potions, food and creatures

Copy one block under your plugin's item key. Keep the indentation shown and match your plugin's [naming and reload instructions](../items.md). Menu icons may only show the item's appearance.

## Potion

Make a blue swiftness potion. Changing the color leaves the effect unchanged.

```yaml
material: minecraft:potion
meta:
  potion:
    base: minecraft:swiftness
    color: '#00AAFF'
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/potion-config/) · [Potion types](https://jd.papermc.io/paper/1.21.4/org/bukkit/potion/PotionType.html)

## Splash potion

Set a custom Speed II effect. The duration is in ticks and the amplifier starts at zero.

```yaml
material: minecraft:splash_potion
meta:
  potion:
    effects:
      - effect: minecraft:speed
        duration: 60
        amplifier: 1
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/potion-effect-config/) · [Effects](https://jd.papermc.io/paper/1.21.4/org/bukkit/potion/PotionEffectType.html)

## Suspicious stew

Grant speed for 80 ticks when eaten.

```yaml
material: minecraft:suspicious_stew
meta:
  suspicious-stew:
    effects:
      - effect: minecraft:speed
        duration: 80
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/stew-effect-config/) · [Effects](https://jd.papermc.io/paper/1.21.4/org/bukkit/potion/PotionEffectType.html)

## Ominous bottle

Set the ominous effect to level IV. The amplifier starts at zero.

```yaml
material: minecraft:ominous_bottle
meta:
  ominous-bottle:
    amplifier: 3
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/ominous-bottle-config/)

## Food and cooldown

Allow eating at full hunger, apply a shared cooldown and leave a bottle. Use the same group on other snacks to share the timer.

```yaml
material: minecraft:apple
meta:
  food:
    nutrition: 5
    saturation: 2.5
    always-edible: true
  use-cooldown:
    seconds: 1.5
    group: example:snacks
  use-remainder:
    material: minecraft:glass_bottle
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/item-meta-config/#food)

## Axolotl bucket

Release a blue axolotl.

```yaml
material: minecraft:axolotl_bucket
meta:
  axolotl-bucket:
    variant: blue
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/axolotl-bucket-config/) · [Variants](https://jd.papermc.io/paper/1.21.4/org/bukkit/entity/Axolotl.Variant.html)

## Tropical fish bucket

Choose the fish's pattern and two colors separately.

```yaml
material: minecraft:tropical_fish_bucket
meta:
  tropical-fish-bucket:
    pattern: kob
    body-color: orange
    pattern-color: white
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/tropical-fish-bucket-config/) · [Fish patterns](https://jd.papermc.io/paper/1.21.4/org/bukkit/entity/TropicalFish.Pattern.html) · [Dye colors](https://jd.papermc.io/paper/1.21.4/org/bukkit/DyeColor.html)

## Spawn egg

Spawn a silent, glowing fox. Keep the egg material and entity consistent.

```yaml
material: minecraft:fox_spawn_egg
meta:
  spawn-egg:
    entity: minecraft:fox
    snapshot:
      silent: true
      glowing: true
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/spawn-egg-config/) · [Entity types](https://jd.papermc.io/paper/1.21.4/org/bukkit/entity/EntityType.html)

[All item recipes](../items.md) · [Troubleshoot an edit](../troubleshooting.md)

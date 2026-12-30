# Potions, food and creatures

Choose a recipe and indent the whole example beneath your plugin's item key. Follow the plugin's [naming and reload instructions](../items.md). If the item appears only as a menu icon, you can check its appearance there. To test what it does, you'll need a copy the player can use.

## Potion

The `base` field gives this potion its swiftness effect. You can change the shade of blue in `color` without changing what happens when a player drinks it.

```yaml
material: minecraft:potion
meta:
  potion:
    base: minecraft:swiftness
    color: '#00AAFF'
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/potion-config/) · [Potion types](https://jd.papermc.io/paper/1.21.4/org/bukkit/potion/PotionType.html)

## Splash potion

This splash potion applies Speed II. The amplifier counts from zero, so `1` gives level II. The duration is measured in ticks, which means `60` lasts three seconds at 20 ticks per second.

```yaml
material: minecraft:splash_potion
meta:
  potion:
    effects:
      - effect: minecraft:speed
        duration: 60
        amplifier: 1
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/potion-effect-config/) · [Effect explorer](https://gofedako.com/mc/catalog/#k=effect)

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

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/stew-effect-config/) · [Effect explorer](https://gofedako.com/mc/catalog/#k=effect)

## Ominous bottle

An amplifier of `3` gives this bottle a level IV effect because the first level starts at `0`.

```yaml
material: minecraft:ominous_bottle
meta:
  ominous-bottle:
    amplifier: 3
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/ominous-bottle-config/)

## Food and cooldown

Players can eat this apple even at full hunger. When they finish, they get a glass bottle and must wait 1.5 seconds before using another snack in the same cooldown group. Set `group` to `example:snacks` on each item that should share the timer.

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

This fish has an orange body and a white pattern. To change the markings without changing the body color, edit `pattern` or `pattern-color`.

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

This egg spawns a fox that glows and makes no sound. If you choose a different creature, change both the egg material and the `entity` value so they describe the same creature.

```yaml
material: minecraft:fox_spawn_egg
meta:
  spawn-egg:
    entity: minecraft:fox
    snapshot:
      silent: true
      glowing: true
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/spawn-egg-config/) · [Entity explorer](https://gofedako.com/mc/catalog/#k=entity)

[All item recipes](../items.md) · [Troubleshoot an edit](../troubleshooting.md)

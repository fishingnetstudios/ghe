# Maps, containers and blocks

Choose a recipe and indent the whole example beneath your plugin's item key. Follow the plugin's [naming and reload instructions](../items.md). If the item appears only as a menu icon, you can check its appearance there. To test what it does, you'll need a copy the player can use.

## Compass

Point the compass at a fixed location. Replace the world and coordinates with your target.

```yaml
material: minecraft:compass
meta:
  compass:
    lodestone:
      world: minecraft:overworld
      x: 1
      y: 70
      z: 3
    tracked: false
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/compass-config/)

## Filled map

This example adds a red marker to an existing map. Replace `7` with the map ID from your server, then adjust the marker's `x` and `z` coordinates.

```yaml
material: minecraft:filled_map
meta:
  map:
    id: 7
    decorations:
      home:
        type: minecraft:red_marker
        x: 12
        z: 3
        rotation: 90
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/map-decoration-config/)

## Bundle

The bundle contains a compass named **Trail finder**. Indent `name` under the compass entry so it labels the compass inside the bundle.

```yaml
material: minecraft:bundle
meta:
  bundle:
    items:
      - material: minecraft:compass
        name: '<green>Trail finder</green>'
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/bundle-config/)

## Shulker box

The first slot is numbered `0`, so `slot: 3` puts the two apples in the fourth slot of the shulker box.

```yaml
material: minecraft:shulker_box
meta:
  block-state:
    contents:
      - slot: 3
        item:
          material: minecraft:apple
          amount: 2
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/container-slot-config/)

## Sign

Place a waxed sign with a glowing front. Each list entry is one line.

```yaml
material: minecraft:oak_sign
meta:
  block-state:
    front: ['<gold>Welcome</gold>', 'Market']
    back: ['Return']
    front-glowing: true
    waxed: true
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/block-state-config/)

## Spawner

The spawner produces zombies. Its minimum and maximum delays are measured in ticks. At 20 ticks per second, the values below set a delay range of four to eight seconds.

```yaml
material: minecraft:spawner
meta:
  block-state:
    spawned-type: minecraft:zombie
    spawner:
      min-spawn-delay: 80
      max-spawn-delay: 160
      spawn-count: 2
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/spawner-config/) · [Entity explorer](https://gofedako.com/mc/catalog/#k=entity)

## Block properties

These stairs face north and are dry. Block properties take text values, so keep the quotes around `'false'` to prevent YAML from reading it as a Boolean.

```yaml
material: minecraft:oak_stairs
meta:
  block-data:
    properties:
      facing: north
      waterlogged: 'false'
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/block-data-config/) · [Block explorer](https://gofedako.com/mc/catalog/#k=block)

## Adventure mode

Allow breaking logs and placing the stone on dirt in Adventure mode.

```yaml
material: minecraft:stone
meta:
  can-break:
    - tag: minecraft:logs
  can-place-on:
    - blocks: [minecraft:dirt]
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/block-predicate-config/) · [Block explorer](https://gofedako.com/mc/catalog/#k=block)

[All item recipes](../items.md) · [Troubleshoot an edit](../troubleshooting.md)

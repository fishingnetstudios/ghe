# Maps, containers and blocks

Copy one block under your plugin's item key. Keep the indentation shown and match your plugin's [naming and reload instructions](../items.md). Menu icons may only show the item's appearance.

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

Add a red marker. Replace `7` with an existing map ID on your server.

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

Put a named compass inside the bundle. Indent the name under the nested item.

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

Put two apples in the fourth slot. Slot numbering starts at zero.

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

Configure a zombie spawner. Set the minimum and maximum delays in ticks.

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

Specify north-facing stairs. Keep block property values as strings, including `'false'`.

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

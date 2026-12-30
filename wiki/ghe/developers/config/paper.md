# Use Ghe’s Paper models

A teleport destination needs a location, a menu icon and a sound to play on arrival. You can represent these directly in your Config model with `LocationConfig`, `ItemStackConfig` and `SoundConfig`. The following YAML shows how the three fields fit together in a [Warps](../../examples/warps.md) destination. Register the [Ghe adapters](basics.md) and validate all three fields before making the destination available.

```yaml
destination:
  world: minecraft:overworld
  x: 0.5
  y: 100
  z: 0.5
icon:
  material: minecraft:compass
  name: '<gold><warp></gold>'
  meta:
    glint: true
arrival:
  sound: minecraft:entity.enderman.teleport
  source: player
```

## Render at use time

On the appropriate owner, render an icon for the current destination. Pass user input as literal text through Adventure's `Placeholder.unparsed`.

```java
ItemStack display = icon.render(Placeholder.unparsed("warp", warpName));
```

A world that was available during configuration loading may be unavailable when the player clicks. Call `destination.resolve()` on the world's owning thread at travel time. It returns a fresh location or throws `IllegalStateException` if the world is unavailable. Handle that failure and recheck the player before teleporting. Once the teleport succeeds, use `arrival.create()` to create the Adventure sound.

Use typed item fields when the same file needs to work across server versions. Native `components` values depend on the running server. Choose one representation for each component and check that the server supports the requested features before replacing the active configuration.

Point server owners to the [item recipes](../../users/items.md) for examples and the [full schema](https://fishingnetstudios.github.io/ghe/schemas/item-stack-config/) for field details.

## Tag an item

Use a host-owned key for a stable identifier. On the item's owner, pair it with the expected persistent type.

```java
ItemTag<String, String> tag = new ItemTag<>(
        new NamespacedKey(plugin, "destination"), PersistentDataType.STRING);
tag.set(display, warpName);
String destinationId = tag.get(display);
```

`ItemTag` lives in `io.github.fishingnetstudios.ghe.item`. `get` returns null if the key is absent or has another type. `remove` clears the entry. Recheck authorization when using a stored ID.

## Save an edited item

Call `ItemStackCodec.capture(stack)` on the server's owning thread to get YAML values you can save separately from the live item. The codec writes structured fields when they can preserve all the data. Otherwise it writes a single `serialized` Paper snapshot. Leave that field on its own and test version migrations on a copy. [Warps](../../examples/warps.md) uses this approach to save display icons.

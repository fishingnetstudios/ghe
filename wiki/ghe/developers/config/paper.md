# Use Ghe’s Paper models

Declare an `ItemStackConfig`, `LocationConfig` or `SoundConfig` directly on a Config model. Register [Ghe adapters](basics.md) and validate the whole candidate before use. The [Warps example plugin](../../examples/warps.md) uses all three for a teleport destination.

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

Call `destination.resolve()` on the world owner when the player travels. It creates a fresh location and throws `IllegalStateException` if the world is unavailable. Handle that failure and recheck the player before teleporting. Use `arrival.create()` for the Adventure sound after success.

For configuration authors, link [item recipes](../../users/items.md) and the [full schema](https://fishingnetstudios.github.io/ghe/schemas/item-stack-config/). Prefer typed fields for portable items. Native `components` values depend on server support. Avoid assigning the same component through two representations. Validate requested capabilities before replacing a snapshot.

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

Call `ItemStackCodec.capture(stack)` on the server owner to obtain detached YAML values. The codec uses a structured item when it can preserve the data. Otherwise it emits a single `serialized` Paper snapshot. Keep that field alone and test migration on a copy. [Warps](../../examples/warps.md) uses this pattern for display icons.

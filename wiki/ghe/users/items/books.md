# Books, banners and heads

Copy one block under your plugin's item key. Keep the indentation shown and match your plugin's [naming and reload instructions](../items.md). Menu icons may only show the item's appearance.

## Writable book

Give the player an editable book. Each list entry starts a plain-text page.

```yaml
material: minecraft:writable_book
meta:
  writable-book:
    pages:
      - 'First draft'
      - 'Add your notes here.'
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/writable-book-config/)

## Written book

Create a signed book with two pages. Keep the title and author plain. Pages accept formatted text.

```yaml
material: minecraft:written_book
meta:
  written-book:
    title: Trail guide
    author: Explorer
    generation: original
    pages:
      - '<gold>Welcome!</gold>'
      - 'Follow the river east.'
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/written-book-config/) · [Book generations](https://jd.papermc.io/paper/1.21.4/org/bukkit/inventory/meta/BookMeta.Generation.html)

## Enchanted book

Store Sharpness III for use at an anvil. Regular `enchantments` apply directly to the item.

```yaml
material: minecraft:enchanted_book
meta:
  stored-enchantments:
    levels:
      minecraft:sharpness: 3
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/stored-enchantments-config/) · [Enchantments](https://jd.papermc.io/paper/1.21.4/org/bukkit/enchantments/Enchantment.html)

## Knowledge book

Choose which crafting recipes the book unlocks. Use recipe IDs registered on your server.

```yaml
material: minecraft:knowledge_book
meta:
  knowledge-book:
    recipes:
      - minecraft:stick
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/knowledge-book-config/)

## Banner

Start with a white banner and layer a yellow circle over a blue stripe. The banner material sets the background.

```yaml
material: minecraft:white_banner
meta:
  banner:
    patterns:
      - pattern: minecraft:stripe_center
        color: blue
      - pattern: minecraft:circle
        color: yellow
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/banner-layer-config/) · [Patterns](https://jd.papermc.io/paper/1.21.4/org/bukkit/block/banner/PatternType.html) · [Dye colors](https://jd.papermc.io/paper/1.21.4/org/bukkit/DyeColor.html)

## Player head

Replace the sample UUID and name with the intended profile. The sound applies when the head sits on a note block. For a specific skin, add `textures` beside `uuid` with the profile's Base64 textures value. Ghe does not fetch a skin from a name, URL or texture ID.

```yaml
material: minecraft:player_head
meta:
  skull:
    profile:
      uuid: '123e4567-e89b-12d3-a456-426614174000'
      name: Explorer
    note-block-sound: minecraft:entity.fox.ambient
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/player-profile-config/) · [Sound explorer](https://gofedako.com/mc/catalog/#k=sound)

[All item recipes](../items.md) · [Troubleshoot an edit](../troubleshooting.md)

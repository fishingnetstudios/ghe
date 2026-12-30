# Books, banners and heads

Choose a recipe and indent the whole example beneath your plugin's item key. Follow the plugin's [naming and reload instructions](../items.md). If the item appears only as a menu icon, you can check its appearance there. To test what it does, you'll need a copy the player can use.

## Writable book

Players can keep editing this book after they receive it. Each entry under `pages` starts a new page and contains plain text.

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

Use a written book when you want players to read a finished, signed copy. The title and author are plain text, while the two pages can include formatting.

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

This book stores Sharpness III so the player can transfer it to another item at an anvil. Use the regular `enchantments` field when you want the enchantment to apply directly to the item you're configuring.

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

Replace the sample UUID and name with the player's profile details. If you want a specific skin, add `textures` alongside `uuid` and paste the profile's Base64 textures value. Ghe cannot look up the skin from a name, URL or texture ID.

The sound setting takes effect when the head sits on a note block. Place it there to test the sound separately from the skin.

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

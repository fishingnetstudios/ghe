# Configure an item

Use these recipes wherever your plugin accepts **ItemStackConfig**, such as a menu icon or a reward. The plugin decides whether players see an icon or receive the item.

## Name and lore

Find the item key in your file. Here the plugin calls it `icon`. Keep your existing key and replace only the lines beneath it.

```yaml
icon:
  material: minecraft:compass
  name: '<gold>Home</gold>'
  lore:
    - '<gray>Return to spawn</gray>'
```

Hover over the compass to see **Home** in gold and a gray description. Add another `-` line for more lore. Some menus supply their own display name or placeholders.

## Find a recipe

The remaining examples start at `material`. Indent the entire block under your item key. To combine settings for the same material, merge them under **one** `meta` section.

| Category | Jump to an example |
| --- | --- |
| Armor, tools and weapons | [Leather armor](items/equipment.md#leather-armor) · [Armor trim](items/equipment.md#armor-trim) · [Armor stand](items/equipment.md#armor-stand) · [Shield](items/equipment.md#shield) · [Crossbow](items/equipment.md#crossbow) · [Durability and repair](items/equipment.md#durability-and-repair) · [Mining rules](items/equipment.md#mining-rules) · [Equipment slot](items/equipment.md#equipment-slot) · [Attribute modifiers](items/equipment.md#attribute-modifiers) |
| Books, banners and heads | [Writable book](items/books.md#writable-book) · [Written book](items/books.md#written-book) · [Enchanted book](items/books.md#enchanted-book) · [Knowledge book](items/books.md#knowledge-book) · [Banner](items/books.md#banner) · [Player head](items/books.md#player-head) |
| Potions, food and creatures | [Potion](items/consumables.md#potion) · [Splash potion](items/consumables.md#splash-potion) · [Suspicious stew](items/consumables.md#suspicious-stew) · [Ominous bottle](items/consumables.md#ominous-bottle) · [Food and cooldown](items/consumables.md#food-and-cooldown) · [Axolotl bucket](items/consumables.md#axolotl-bucket) · [Tropical fish bucket](items/consumables.md#tropical-fish-bucket) · [Spawn egg](items/consumables.md#spawn-egg) |
| Maps, containers and blocks | [Compass](items/exploration.md#compass) · [Filled map](items/exploration.md#filled-map) · [Bundle](items/exploration.md#bundle) · [Shulker box](items/exploration.md#shulker-box) · [Sign](items/exploration.md#sign) · [Spawner](items/exploration.md#spawner) · [Block properties](items/exploration.md#block-properties) · [Adventure mode](items/exploration.md#adventure-mode) |
| Fireworks, horns and discs | [Firework star](items/effects.md#firework-star) · [Firework rocket](items/effects.md#firework-rocket) · [Goat horn](items/effects.md#goat-horn) · [Music disc](items/effects.md#music-disc) |

## Look up a value

[Block explorer](https://gofedako.com/mc/catalog/#k=block) · [Item explorer](https://gofedako.com/mc/catalog/#k=item) · [Entity explorer](https://gofedako.com/mc/catalog/#k=entity) · [Effect explorer](https://gofedako.com/mc/catalog/#k=effect) · [Particle explorer](https://gofedako.com/mc/catalog/#k=particle) · [Sound explorer](https://gofedako.com/mc/catalog/#k=sound)

[Enchantments](https://jd.papermc.io/paper/1.21.4/org/bukkit/enchantments/Enchantment.html) · [Item flags](https://jd.papermc.io/paper/1.21.4/org/bukkit/inventory/ItemFlag.html)

- Use lowercase IDs such as `minecraft:diamond_pickaxe` for materials and `minecraft:efficiency` for enchantments. Paper's lists use Java names. Check the registry ID for your server version.
- For named choices such as dye colors or item flags, use values like `blue` or `hide_attributes` without a namespace.
- These examples use kebab-case. If your plugin uses Java names, write `leatherArmor` instead of `leather-armor`. Keep IDs and user-defined keys unchanged.

## Stack size and shimmer

```yaml
material: minecraft:apple
amount: 8
meta:
  glint: true
```

This gives eight apples the enchanted look. Omit `amount` for one. Choose a quantity the material can stack.

## Enchantments and flags

```yaml
material: minecraft:diamond_pickaxe
enchantments:
  minecraft:efficiency: 3
meta:
  item-flags: [hide_attributes]
  unbreakable: true
```

The pickaxe has Efficiency III, hides its attribute lines and does not wear out. For a book that stores an enchantment, use the [enchanted book recipe](items/books.md#enchanted-book).

## Custom model data

```yaml
material: minecraft:carved_pumpkin
meta:
  custom-model-data:
    strings: [pumpkin_hat]
    floats: [42.0]
```

Use the values your resource pack expects. A matching pack is needed to see a different model. See [custom model fields](https://fishingnetstudios.github.io/ghe/schemas/item-meta-config/#custom-model-data) for flags and colors.

## Check your edit

[Reload your plugin](configure.md), then reopen the menu or obtain a fresh item. If the old value remains, [check the error path](troubleshooting.md).

If an item contains only `serialized`, it is a saved snapshot. Back it up and use the plugin's editor or replace the entire value with a structured item. Mixing both formats fails.

Check the [item fields](https://fishingnetstudios.github.io/ghe/schemas/item-stack-config/) and [metadata fields](https://fishingnetstudios.github.io/ghe/schemas/item-meta-config/) for version requirements. Omit unsupported settings even when the intended value is `false`.

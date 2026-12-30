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

After reloading, hover over the compass. You should see **Home** in gold with a gray description underneath. To add another line of lore, copy the indentation and dash from the first line. If the title looks different, check whether the menu supplies its own display name or fills in a placeholder.

## Find a recipe

The recipes below start at `material` so you can use them under whatever key your plugin expects. Indent the whole example beneath that key. If you combine two recipes for the same material, put their settings together under a single `meta` key.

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

Use the format shown in the recipe and check that the value exists in your Minecraft version.

- **Namespaced keys** are lowercase IDs such as `minecraft:diamond_pickaxe` and `minecraft:efficiency`. The part before the colon identifies the source. For built-in Minecraft content, use `minecraft:`.
- **Hex colors** use `#` followed by six hexadecimal digits. Each pair controls red, green or blue, in that order. Write brown as `'#804020'` with quotes so YAML keeps the `#` as part of the color.
- **Dye colors and item flags** use plain names such as `blue` and `hide_attributes`, without the `minecraft:` prefix.
- **Block tags** identify groups of blocks. In a `tag` field, write `minecraft:logs` without a leading `#`.

## Stack size and shimmer

```yaml
material: minecraft:apple
amount: 8
meta:
  glint: true
```

The player sees a stack of eight apples with an enchanted shimmer. Leave out `amount` for a single apple. If you change the material, check that it can hold the quantity you chose in one stack.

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

If the item contains only `serialized`, the plugin saved the entire item as a snapshot. Back it up before editing. You can use the plugin's item editor or replace the whole snapshot with a structured recipe. Adding `material` or `meta` alongside `serialized` will cause validation to fail.

Check the [item fields](https://fishingnetstudios.github.io/ghe/schemas/item-stack-config/) and [metadata fields](https://fishingnetstudios.github.io/ghe/schemas/item-meta-config/) for version requirements. Omit unsupported settings even when the intended value is `false`.

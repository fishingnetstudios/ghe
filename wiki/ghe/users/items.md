# Configure an item

Use these recipes where a plugin accepts **ItemStackConfig**. Each block shows the value **inside** the item setting. In Warps, indent it below `warps → spawn → icon`. Keep the rest of the destination intact.

## Give a compass a name and tooltip

```yaml
material: minecraft:compass
name: '<gold>Home</gold>'
lore:
  - '<gray>Return to spawn</gray>'
```

When the host keeps the configured name, the compass shows **Home** in gold. Hover over it to see the gray line. Add another `-` line for more text.

**Warps** uses the destination key as the list item's name. To show a colored destination in that menu, use `'<gold>Travel to <warp></gold>'` as a lore line. Other hosts supply their own placeholders.

## Add a shimmer

Merge these lines into the compass. If `meta` already exists, add just `glint` underneath it.

```yaml
meta:
  glint: true
```

This adds the enchanted look. For a real enchantment, try a separate item instead.

```yaml
material: minecraft:diamond_pickaxe
enchantments:
  minecraft:efficiency: 3
```

The pickaxe has Efficiency III. An icon in a menu only displays the item. The host decides whether a player can receive it.

## Show a stack of apples

```yaml
material: minecraft:apple
amount: 8
```

Choose a quantity the material can stack. Omit `amount` for one.

## Dye leather armor

```yaml
material: minecraft:leather_chestplate
meta:
  leather-armor:
    color: '#804020'
```

The chestplate turns brown. Keep the quotes around the color. This example uses kebab-case. Use `leatherArmor` if the host uses Java field names.

## Check your edit

[Reload the host](configure.md) and reopen the menu. Use lowercase IDs such as `minecraft:compass`. If you see only `serialized`, the host saved a complete item snapshot. Use its item editor or replace the whole value with a structured item after backing up. Mixing both formats fails.

See the [full item schema](https://fishingnetstudios.github.io/ghe/schemas/item-stack-config/) for field types and [more item examples](https://github.com/fishingnetstudios/ghe/blob/main/examples/warps/items.yml) for books, banners, potions and containers.

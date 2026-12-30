# Armor, tools and weapons

Copy one block under your plugin's item key. Keep the indentation shown and match your plugin's [naming and reload instructions](../items.md). Menu icons may only show the item's appearance.

## Leather armor

Dye the chestplate brown. Keep the quotes around hex colors so YAML reads the color.

```yaml
material: minecraft:leather_chestplate
meta:
  leather-armor:
    color: '#804020'
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/leather-armor-config/)

## Armor trim

Give the chestplate a gold Coast trim. The inner material sets the trim color.

```yaml
material: minecraft:diamond_chestplate
meta:
  armor-trim:
    material: minecraft:gold
    pattern: minecraft:coast
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/armor-trim-config/) · [Trim patterns](https://jd.papermc.io/paper/1.21.4/org/bukkit/inventory/meta/trim/TrimPattern.html) · [Trim materials](https://jd.papermc.io/paper/1.21.4/org/bukkit/inventory/meta/trim/TrimMaterial.html)

## Armor stand

Place a small stand with visible arms and no base plate.

```yaml
material: minecraft:armor_stand
meta:
  armor-stand:
    small: true
    show-arms: true
    no-base-plate: true
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/armor-stand-config/)

## Shield

Add a black circle to a red shield. Keep `shield` and `banner` side by side under the same `meta`.

```yaml
material: minecraft:shield
meta:
  shield:
    base-color: red
  banner:
    patterns:
      - pattern: minecraft:circle
        color: black
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/shield-config/) · [Dye colors](https://jd.papermc.io/paper/1.21.4/org/bukkit/DyeColor.html)

## Crossbow

Start with an arrow loaded. Each projectile is a nested item.

```yaml
material: minecraft:crossbow
meta:
  crossbow:
    projectiles:
      - material: minecraft:arrow
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/crossbow-config/)

## Durability and repair

Start four durability points below the maximum. Repair cost is a separate anvil setting.

```yaml
material: minecraft:diamond_pickaxe
meta:
  durability:
    damage: 4
    max-damage: 2200
  repair:
    cost: 2
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/durability-config/)

## Mining rules

Mine stone faster than other pickaxe blocks. Put specific rules first and omit the leading `#` from tags.

```yaml
material: minecraft:diamond_pickaxe
meta:
  tool:
    default-mining-speed: 2
    damage-per-block: 0
    rules:
      - blocks: [minecraft:stone]
        speed: 8
        correct-for-drops: true
      - tag: minecraft:mineable/pickaxe
        speed: 4
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/tool-rule-config/) · [Block explorer](https://gofedako.com/mc/catalog/#k=block)

## Equipment slot

Let a player equip the pumpkin on their head with an armor sound.

```yaml
material: minecraft:carved_pumpkin
meta:
  equippable:
    slot: head
    allowed-entities: [minecraft:player]
    equip-sound: minecraft:item.armor.equip_iron
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/item-meta-config/#equippable) · [Sound explorer](https://gofedako.com/mc/catalog/#k=sound)

## Attribute modifiers

Add two luck points while held in the main hand. Give each modifier a distinct key.

```yaml
material: minecraft:iron_sword
meta:
  attribute-modifiers:
    minecraft:luck:
      - key: example:bonus
        amount: 2
        operation: add_number
        slot-group: mainhand
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/attribute-modifier-config/) · [Attributes](https://jd.papermc.io/paper/1.21.4/org/bukkit/attribute/Attribute.html)

[All item recipes](../items.md) · [Troubleshoot an edit](../troubleshooting.md)

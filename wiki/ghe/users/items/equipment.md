# Armor, tools and weapons

Choose a recipe and indent the whole example beneath your plugin's item key. Follow the plugin's [naming and reload instructions](../items.md). If the item appears only as a menu icon, you can check its appearance there. To test what it does, you'll need a copy the player can use.

## Leather armor

This leather chestplate is dyed brown. Keep the hex color in quotes because YAML treats an unquoted `#` after a space as the start of a comment.

```yaml
material: minecraft:leather_chestplate
meta:
  leather-armor:
    color: '#804020'
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/leather-armor-config/)

## Armor trim

The first `material` selects the diamond chestplate. The `material` inside `armor-trim` gives the Coast pattern its gold color. Change only the second value to try another trim color.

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

The `shield` section sets the red background, and `banner` adds a black circle. Both belong directly under `meta`, so align them at the same indentation level.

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

The crossbow comes loaded with an arrow. Each entry in `projectiles` describes an item, so the arrow has its own `material` inside the list.

```yaml
material: minecraft:crossbow
meta:
  crossbow:
    projectiles:
      - material: minecraft:arrow
```

[Field reference](https://fishingnetstudios.github.io/ghe/schemas/crossbow-config/)

## Durability and repair

This pickaxe starts with four points of damage out of a maximum of 2,200. The `repair.cost` value applies to anvil work and leaves the starting damage unchanged.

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

Stone matches both rules, so put the rule for stone first. It sets the speed to `8`, while the broader pickaxe rule sets it to `4` for other matching blocks. The `tag` field already identifies a block tag, so omit the leading `#`.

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

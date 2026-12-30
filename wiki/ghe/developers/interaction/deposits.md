# Manage item deposits

Suppose a player puts a sword in a menu to rename it. While they type, the sword needs to stay in the menu. If they leave, they should get it back exactly once.

## Separate the hint from the item

A slot's **background** is a display icon. Its **foreground** is the real stack that covers the icon. Only the foreground can be withdrawn or returned. This `MenuConfig` accepts one iron or diamond sword.

```yaml
title: "Rename a sword"
layout: ["....S...."]
components:
  S:
    item: {material: minecraft:gray_stained_glass_pane, name: "Place a sword"}
    editable:
      limit: 1
      materials: [minecraft:iron_sword, minecraft:diamond_sword]
```

A slot stays protected until you add `editable`. By default, an editable slot lets players put items in and take them back. For an output slot, set `place: false` so players can only take the result. To prevent withdrawal, set `take: false`.

The default limit is 99, but the item's maximum stack size still applies. Leave out `materials` to allow any material. Setting `materials: []` leaves the list of allowed materials empty, so players cannot deposit anything there.

## Rename the deposited sword

The layout above handles placement. Add a separate **Rename** button and [bind an action](menus.md) to start the edit.

1. Read a copy with `session.foreground(new MenuSession.Address.Fixed(4))`. If the result is null, ask the player to place a sword first.
2. Save the address and original copy. [Push the naming flow](navigation.md) with `retain` set to `true`. With `false`, the sword returns to the player as soon as the menu pauses.
3. On success, validate the name, recheck permissions and edit a clone. Call `session.update(address, original, replacement)`. The material and amount must stay the same. If the expected stack changed, the call returns `false`. Leave the new contents alone.
4. Resume the menu. On cancellation, resume without editing. Removing the sword reveals the hint again.

Use `background(address, icon)` for previews. `deposit(slot, item)` stores a copy in an empty editable slot, so account for the original. Calling `collect(address)` removes the stack and makes your plugin responsible for delivering or consuming it.

## Control movement

The three callbacks in `transactions(before, after, blocked)` serve different purposes. Use `before` to decide whether to allow a transfer, `after` to record how many items actually moved and `blocked` to respond when a check fails.

A transfer can still stop after you approve it if the source stack changes or the menu redraws. In that case, `after` never runs. Keep `before` free of side effects so an abandoned transfer cannot leave the player charged for an item they never received.

Left and right clicks support placement, withdrawal and swaps. Shift-click from the player inventory targets one eligible slot. Drags touching the menu, double-click collection and hotbar swaps into menu slots are blocked.

## Return items on exit

Recovery includes deposits hidden by filters or other pages. Register `recovery(removed, overflow)` on the builder if the plugin needs to handle either case.

```mermaid
flowchart TD
    close[Return deposits] --> inventory[Fill inventory]
    remove[Entry removed] --> accept{Accepted by removed?}
    accept -->|No| inventory
    accept -->|Yes| host[Plugin keeps items]
    inventory --> left{Any items left?}
    left -->|No| done[All items returned]
    left -->|Yes| overflow{Overflow accepted?}
    overflow -->|Yes| host
    overflow -->|No| drop[Drop remaining items]
```

1. Permanent removal offers the entire stack to `removed` first. Returning `false` starts normal recovery.
2. Normal recovery fills the player's inventory. If only 12 of 16 diamonds fit, `overflow` receives four.
3. Ghe drops unclaimed excess at the player. Return `true` only after accepting the whole stack passed to that callback. If a handler throws, check what was delivered before issuing a replacement. Ghe avoids an automatic retry.

On death with inventory retention, normal recovery applies. Otherwise deposits from active and suspended menus go to the death drops and bypass both callbacks. Other plugins can still change those drops.

Test cancellation with a full inventory, then disconnect while the naming prompt is open. Verify the sword is returned or accounted for once, including when its slot was hidden.

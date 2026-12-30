# Build inventory menus

A confirmation menu gives players a chance to review a choice before your plugin acts. Start with one row and two answers. Staff can change the wording and icons in YAML while your Java handlers decide what each answer means.

## Define the buttons

Use this as the value of a `MenuConfig` field named `settings`. For a Java-only version, see [Start a flow](flows.md).

```yaml
title: "Adopt a dog?"
layout: ["..Y...N.."]
components:
  Y:
    action: pets:yes
    item: {material: minecraft:lime_wool, name: "Adopt"}
  N:
    action: pets:no
    item: {material: minecraft:red_wool, name: "Go back"}
```

Use one to six rows of nine characters each. A dot leaves an empty position. Symbols are case-sensitive and local to this menu. Repeating a symbol places the same component in several slots. Different components can also share an action.

## Bind the answers

After [loading the settings](../config/basics.md), bind each custom action by its lowercase `namespace:path` key. Build before publishing so missing actions, symbols and region bindings surface during setup.

```java
Menu<Boolean> question = settings.<Boolean>builder()
    .action("pets:yes", click -> Menu.Decision.go(Transition.complete(true)))
    .action("pets:no", click -> Menu.Decision.go(Transition.complete(false)))
    .build();
Flow<UUID, Boolean> confirm = (player, id) -> question.session().timeout(1200);
```

The flow creates a fresh session with a 1,200-tick timeout. **Go back** returns a successful `false`. Escape cancels. Waiting too long interrupts with `TIMEOUT`. The [calling menu](navigation.md) decides what to do in each case.

## Handle a click

Ghe tries the physical slot handler (`slot`), then the matching `action`, then `onClick` for the whole menu. Missing handlers pass. If all pass, Ghe runs the built-in action or attempts permitted movement.

```mermaid
flowchart TD
    slot[Slot handler] -->|Pass| action[Action handler]
    action -->|Pass| menu[Menu-wide handler]
    menu -->|Pass| builtin[Built-in action or permitted movement]
    slot -->|Decide| stop[Apply the decision and stop]
    action -->|Decide| stop
    menu -->|Decide| stop
```

| Return from the handler | Effect |
| --- | --- |
| `Menu.Decision.pass()` | Continue to the next handler. |
| `Menu.Decision.stay()` | Consume the click without moving items or navigating. |
| `Menu.Decision.transfer()` | Request movement under the slot rules and skip navigation. |
| `Menu.Decision.go(transition)` | Navigate or finish without moving items. |

Check permissions in the handler that performs the operation. A slot handler can finish the click before `onClick` runs. After changing the display, return `stay()` if the work is complete. A redraw or a new page request can invalidate the click for later handlers and movement.

Built-in actions include `ghe:close` for cancellation, `ghe:interrupt` for a requested interruption and `ghe:previous-page` and `ghe:next-page` for [regions](regions.md). Use `click.action()` and `click.target()` to inspect them before they run.

## Share behavior across buttons

Read menu-wide metadata from `click.menu()` and the clicked component or visible entry from `click.metadata()`. For example, give two buttons the same action and different `pets:type` string values. Read the value with `click.metadata().get(NamespacedKey.fromString("pets:type"), String.class)`. Validate it against the pets your plugin supports. This metadata is separate from persistent data on the item.

For a menu that accepts real items, [configure editable slots and recovery](deposits.md).

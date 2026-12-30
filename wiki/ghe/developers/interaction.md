# Build a player interaction

Use one `InteractionService` per enabled plugin for every menu and text prompt. Create it on the main thread and keep it in a field. This example opens a one-row menu with a close button.

```java
interactions = new InteractionService(this);
```

In a player command, use `Menu` from `io.github.fishingnetstudios.ghe.interaction.menu`.

```java
Menu<String> menu = Menu.<String>builder(Component.text("Travel"), "....X....")
        .button('X', new ItemStack(Material.BARRIER), "ghe:close")
        .build();
interactions.open(player, menu.flow(), player.getUniqueId(),
        result -> getLogger().info("Travel menu ended: " + result));
```

A `Flow<I, O>` creates a new session for each invocation. Each player has a stack. Push a child to request a value, then handle its `InvocationResult`. On success consume the value, on cancellation resume the parent, and on interruption propagate the reason. Ending the stack discards continuations.

## Bind a configurable menu

In a `MenuConfig` field, each layout character identifies a component. A dot leaves a slot empty.

```yaml
title: '<gold>Travel</gold>'
layout: ['....X....']
components:
  X:
    action: ghe:close
    item: {material: minecraft:barrier, name: '<red>Close</red>'}
```

Start with `selection.<String>builder()` for a loaded `MenuConfig selection`. Bind host actions and regions before `build()`. Slots run first, followed by matching actions and the menu handler. Only `pass()` continues dispatch. `stay()` stops movement and navigation. `transfer()` respects slot rules. Recheck permissions before mutations.

## Manage pages and deposits

- Repeat a region symbol to set page capacity. Bind the region ID in Java. Point `ghe:previous-page` and `ghe:next-page` at it with `target`.
- Use `Region.eager` for local entries or `Region.lazy` for page futures. Return detached results and build items in the renderer. Retry with `refresh` or reset a search with `refreshFromStart`.
- For editable slots, handle recovery of removed and overflowing stacks. Return true only after accepting the whole stack. Closing recovers hidden deposits too. The [Warps example plugin](../examples/warps.md) demonstrates this in [its item pickers](https://github.com/fishingnetstudios/ghe/blob/main/examples/warps/src/main/java/example/warps/interaction/picker/Pickers.java).

## Collect text

Set `mediums` in preference order on a `TextPromptConfig`. Use sign, book, chat or command. This sign captures the first two lines.

```yaml
mediums: [sign, command]
sign:
  lines: ['', '', '^ Enter a name']
  capture-input-until-index: 1
command:
  messages: ['<reply>Enter a name</reply>']
```

Bind `prompt.render().bind(interactions, "/warps reply")` for a `Flow<String, String>`. Replace the route with your own registered command. Accept a word token and greedy text, then call `interactions.reply(player, token, text)`. The suggested command uses a single-use token. Keep the route, spaces, token and maximum input within 256 UTF-16 units.

Binding selects the first supported medium. A failed submission does not automatically switch media. Use [Warps' layouts](https://github.com/fishingnetstudios/ghe/blob/main/examples/warps/src/main/resources/menus/warps.yml) to see separate instructions per medium.

## End a session

Call `end(player)` for one stack, `invalidate()` after a successful reload and `close()` on disable. Keep sessions on failed reload. When a different standalone host owns the stack, handle `STACK_OCCUPIED` and let the player finish there first.

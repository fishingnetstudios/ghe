# Start a flow

Start with a question the player can answer in a single click. This menu asks whether to adopt a dog. It reports the answer in chat so you can test the interaction before connecting it to saved player data.

## Set up the service

After [setting up the host](../lifecycle.md), keep one `InteractionService` in a plugin field. Create it on the Paper main thread while the plugin is enabled. All your menus and prompts share it.

```java
interactions = new InteractionService(this);
```

The examples use types from `io.github.fishingnetstudios.ghe.interaction`, its `menu` and `text` packages, Adventure's `Component` and Bukkit's `Material` and `ItemStack`.

## Build a question

Create the definition once on the main thread. The green wool means **Yes** and the red wool means **No**. Each letter in the row places a button. A dot leaves a space.

```java
Menu<Boolean> question = Menu.<Boolean>builder(
        Component.text("Adopt a dog?"), "..Y...N..")
    .button('Y', new ItemStack(Material.LIME_WOOL), "pets:yes")
    .button('N', new ItemStack(Material.RED_WOOL), "pets:no")
    .action("pets:yes", click -> Menu.Decision.go(Transition.complete(true)))
    .action("pets:no", click -> Menu.Decision.go(Transition.complete(false)))
    .build();
Flow<UUID, Boolean> confirm = question.flow();
```

A `Flow<I, O>` takes an input of type `I` and can return a value of type `O`. This fixed question ignores the supplied UUID. Each invocation opens a new menu session.

## Ask from a player command

Call `open` on the main thread with the command's `Player player`. This starts a **root** flow, the first task in the player's interaction. Calling `flow.start` alone only creates a session.

```java
interactions.open(player, confirm, player.getUniqueId(), result -> {
    String reply = switch (result) {
        case InvocationResult.Success<Boolean>(Boolean yes) ->
            yes ? "You chose Yes." : "You chose No.";
        case InvocationResult.Cancelled<Boolean> ignored -> "No answer.";
        case InvocationResult.Interrupted<Boolean>(InterruptionReason reason) ->
            "Could not finish (" + reason + ").";
    };
    player.sendMessage(Component.text(reply));
});
```

Run the command three times, choosing green, red and then Escape. Expect **Yes**, **No** and **No answer** respectively. Before granting a pet, check that the result is a successful `true` and that the player still has permission and space.

If the player already has an interaction in progress, a second root request can return `STACK_OCCUPIED`. Let the player finish and try again later. If you meant to ask a question from the current menu, [push a child flow](navigation.md) so the player can return to it.

The player may also have gone offline or the service may have become unavailable before the request runs. In either case, check the interruption reason before deciding whether to offer a retry.

## Reload and disable

Bind all required actions and prompts before publishing their definitions. Close a newly created service if initial binding fails. Reuse the service for subsequent loads.

- On a successful reload, publish the new definitions and call `interactions.invalidate()` to retire old sessions.
- On a failed reload, keep the previous definitions and sessions.
- To abandon one player's whole interaction, call `interactions.end(player)`. Call `interactions.close()` when disabling the plugin.

These operations can skip completion handlers. See [cleanup and forced ends](compatibility.md) before adding resources to a session.

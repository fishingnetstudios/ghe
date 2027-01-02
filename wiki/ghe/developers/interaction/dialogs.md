# Build a dialog

Use a dialog to collect several values on one screen or to show information in Minecraft's dialog UI. The example below collects a destination name and a current-world filter. Your plugin can use the result to open a list of destinations.

## Check server support

Ghe targets Paper 1.21.4 and loads its Dialog adapter starting with Paper 1.21.7. Ask `interactions.dialogs().supported()` before binding managed forms. Choose a host-defined alternative when support is absent. For a single value, a [text prompt](prompts.md) can offer `mediums: [dialog, sign, command]` and select the first available medium at binding. A failed send does not trigger another medium.

For display-only integration, check `dialogs.canShow()`. These capabilities are available through Ghe's public API, so the host can keep compiling against Paper 1.21.4. When shading, relocate the whole Ghe package together and [exclude Ghe from Shadow minimization](https://github.com/fishingnetstudios/ghe/blob/main/docs/v0.1/interaction.md#41-dialogs) so the adapter remains in the JAR.

## Load a form from YAML

If you use a Config factory, register Ghe's adapters on its builder. Once the factory exists, call `GheAdapters.registerShapes(factory)` before loading `DialogConfig`. This registers the layout, body, input and action types while retaining the host's naming policy.

The following is a complete dialog definition for a host that uses kebab-case. Save it at the path your plugin will load as `DialogConfig`.

```yaml
type: multi_action
title: Find a destination
pause: false
timeout-ticks: 1200
body:
  - {type: plain_message, contents: 'Enter part of a destination name.'}
inputs:
  - {type: text, key: query, label: Name, max-length: 32}
  - {type: boolean, key: local, label: Current world only}
actions:
  - {label: Search, action: {type: submit, id: search}}
exit-action: {label: Cancel, action: {type: cancel}}
```

The top-level `type` chooses the layout. Each body entry, input, and action also has a type. Config validates the fields for that type. For example, `max-length` belongs to `text` and is rejected on a `boolean` input. See [Configure a dialog](../../users/dialogs.md#read-the-parts-of-a-dialog) for the layout and input overview.

## Bind the form and read the answer

After configuration validation, render and bind the definition on the server thread before publishing it. This fragment assumes your host has a `ConfigLoader`, the YAML path `file`, and an `InteractionService`. Run it after checking managed dialog support. Keep the bound form with the active configuration and create a fresh session for each opening.

```java
record Search(String query, boolean local) {}

DialogConfig config = loader.load(file, DialogConfig.class);
DialogForm<Search> search = interactions.dialogs().bind(config.render())
    .onSubmit((reply, decision) -> {
        String query = reply.text("query").strip();
        if (query.isEmpty()) {
            decision.retry(Component.text("Enter a destination name."));
            return;
        }
        decision.submit(Transition.complete(new Search(query, reply.bool("local"))));
    });
```

Return `search.session()` from a [flow](flows.md). To replace an existing step with a prefilled form, use `Transition.replace(search.session(Map.of("query", "spawn")))`. For Java-built screens, pass a definition built with `DialogDefinition.builder` to the same `bind` method. If you use MiniMessage templates, render with the host's placeholder resolvers before binding. Use unparsed placeholders for player-supplied text.

Open the example and submit an empty query. The form should reopen with feedback and preserve the checkbox. Submit a nonblank query to receive a `Search` result. Cancel or press Escape to leave the form without a result. When a form has several submit buttons, branch on `reply.actionId()`. Read choices with `option` and sliders with `number`. Recheck permissions and live state before applying a result.

## Plan how each screen ends

A managed form needs a submit or cancel action or a timeout. Native actions, a client screen replacement, and the waiting screen's Back button can leave Ghe waiting for an answer. Give those paths a timeout or arrange for the host to end the session. In a `confirmation` layout, Escape invokes the `no` action when enabled. Use a cancel action there if Escape and **No** should both cancel. If you need **No** and cancellation as separate outcomes, `dialogs.confirmation(title, yes, no, cancel)` builds a multi-action form with a separate exit.

Use `dialogs.show(player, definition)` for display-only definitions after the player is free of active interactions. For example, Warps ends its managed journey before opening a `dialog_list` with the built-in `minecraft:server_links` entry. Minecraft handles navigation between registry screens. In Warps, the guide tells players to use `/warps` to return.

Ending a session releases its responses. If the host explicitly needs to clear the currently visible dialog, see the [dismissal contract](https://github.com/fishingnetstudios/ghe/blob/main/docs/v0.1/interaction.md#41-dialogs) before calling `dismiss`. Clearing the display and ending a session are separate operations.

## Look up a field or see the complete flow

- [Complete YAML examples for each layout](../../users/dialogs/recipes.md)
- [Dialog layout and button schemas](https://github.com/fishingnetstudios/ghe/tree/main/src/main/java/io/github/fishingnetstudios/ghe/config/model/dialog)
- [Body schemas](https://github.com/fishingnetstudios/ghe/tree/main/src/main/java/io/github/fishingnetstudios/ghe/config/model/dialog/body)
- [Input schemas](https://github.com/fishingnetstudios/ghe/tree/main/src/main/java/io/github/fishingnetstudios/ghe/config/model/dialog/input)
- [Dialog actions and lifecycle reference](https://github.com/fishingnetstudios/ghe/blob/main/docs/v0.1/interaction.md#41-dialogs)
- [Warp Adventure](../../examples/warps.md#try-warp-adventure), which combines configured screens with Java-built destination pages and localized labels.

# Interactions in Ghe 0.1

A host can start any `Flow<I, O>` from Java. Use [`InteractionService.open`](#32-start-a-root-flow) to begin an interaction for a player. Use [`Transition.push`](#33-start-a-nested-flow) when an active session needs a child flow's result. Both work with any medium and with flows defined entirely in Java.

This guide covers the [architecture](#2-architecture), [interaction lifecycle](#3-interaction-lifecycle) and the available media. Jump to the [sign editor](#5-sign-editor), [book editor](#6-book-editor), [chat and command replies](#7-chat-and-command-replies) or [inventory menus](#8-inventory-menus).

## 1. Terminology

| Term | Meaning |
| --- | --- |
| Host | The Paper plugin embedding Ghe. It owns commands, permissions, configuration and gameplay effects. |
| Viewer | The player participating in an interaction. |
| Medium | A way to present a step or receive player input. |
| Flow | A reusable `Flow<I, O>` that starts with an input of type `I` and can succeed with a value of type `O`. |
| Session | One invocation of a medium. A `Session<O>` keeps its state across suspension. Its `openCount()` starts at 0, becomes 1 on first open and increases each time it resumes. |
| Transition | A decision about what the service should do next. |
| Invocation result | The outcome of a single root or child invocation, delivered to a parent continuation or the root completion handler. |
| Action | A namespaced key that connects a component to host or built-in behavior. |

## 2. Architecture

### 2.1 Flows describe the interaction

Imagine two players choosing a pet. Both follow the same rules, but each can browse a different page, select a different pet and take a different amount of time to decide. The host defines the rules once in a **flow**. Each player gets a fresh **session** when they start choosing.

A flow is a stateless definition with an input and a result type. It creates the first session for each invocation. A session represents one use of a **medium**, such as an inventory menu or a sign editor. It holds the state needed to present that step, handle input and reopen the step after a pause. A flow can finish in one session or replace that session with another medium while keeping the same caller and result type.

The host defines the steps, the types passed between them and the conditions for gameplay effects in Java. It can build flows entirely in code or bind validated settings to them. Staff can change the layouts, labels, metadata and medium preferences the host exposes. Ghe runs no scripts from configuration.

> [!TIP]
> **Keep navigation decisions close to the caller.** Ghe uses choreography for navigation. Each parent decides what to do with a child's result, while the service manages the stack. A pet shop can ask for payment after confirmation and an adoption menu can skip payment. Both can reuse the same confirmation flow. Central orchestration with a predefined navigation graph would let the host check routes up front. With choreography, test each parent's branches for success, cancellation and interruption.

### 2.2 The service keeps a session stack for each player

Each enabled host owns one `InteractionService`. The service keeps a separate stack for each player with an interaction in progress. Each entry is the current session of one flow invocation. The root session sits at the bottom. When a flow calls a child flow, the parent session stays on the stack and the child's first session goes on top. Only the top session can accept input.

Here Alex has selected a pet and is answering a confirmation prompt. Sam is still browsing. Read each stack from top to bottom.

```text
InteractionService (one host)
├── Alex's stack       Session and medium                Belongs to
│   ├── top            Confirmation · chat (active)      confirmChoice flow (child)
│   └── bottom         Selection · menu (suspended)      choosePet flow (root)
└── Sam's stack
    └── top = bottom   Selection · menu (active)         choosePet flow (root)
```

Alex and Sam share the `choosePet` definition. Their selection sessions hold separate pages, choices and items. If Alex declines, the host can reopen Alex's existing selection session on the same page. Sam's stack never changes.

When a session finishes with a result, Ghe removes it from the stack before calling the host. Which callback runs depends on what remains.

| Stack after removal | Host callback | Example |
| --- | --- | --- |
| A parent remains | The **continuation** supplied to `Transition.push` receives the child's result and returns the parent's next transition. | Alex declines confirmation. The continuation resumes selection. |
| The stack is empty | The **root completion handler** supplied to `InteractionService.open` receives the final result and returns no transition. | Sam finishes selection. The handler checks the result and grants the selected pet on success. |

By default, each player can have up to **16 sessions** in this service, counting the root and every suspended parent. Alex and Sam each have their own allowance. Pass a positive limit when constructing the service, for example `new InteractionService(plugin, 8)`. A limit of one allows only a root flow. Resuming or replacing a session uses the same stack position.

The stack belongs to this host's service. See [§9. Stack ownership and interference](#9-stack-ownership-and-interference) for what happens when another plugin takes over, a prompt expires or the player disconnects.

### 2.3 Bind and publish

1. Decide which steps the host defines directly in Java and which settings staff can configure. If using Config, compose the settings into a typed host schema.
2. Load a fresh candidate using [Ghe's Config adapters](../usage.md). Complete its validation and owner checks. Java-only hosts can construct definitions directly.
3. On the main thread, create one `InteractionService` with the enabled host plugin. Bind all required behavior before publishing. Close a newly created service if initial binding fails.
4. Reuse the service across reloads. Publish only the latest successful candidate, then call `invalidate()` to end sessions using old definitions. A rejected reload leaves the working definitions and sessions intact.
5. Call `close()` on disable. It ends the stacks and unregisters this service's listeners. Repeated calls are safe.

Keep live player, inventory and session work on the Paper main thread. For expensive work, capture detached inputs and run the computation on a worker. Capture `long count = session.openCount()` before starting work. From the worker, use `session.dispatch(count, task)` to return to the viewer. Check the scheduling result and recheck any host data the work depended on. Ghe skips the task if the session has ended, is suspended or pending, or has since resumed. Never wait on a future during a tick.

## 3. Interaction lifecycle

The service starts a flow and manages the lifetime of its sessions. A **transition** tells the current session what to do next. An **invocation result** tells the caller how the invocation ended. For example, asking for confirmation is a transition, and the player's answer is the child flow's result.

```mermaid
classDiagram
    class InteractionService {
        +open(player, flow, input, completion)
        +end(player)
    }
    class Flow {
        <<interface>>
        +start(player, input) Session
    }
    class Session {
        <<abstract>>
        +openCount() long
        +submit(decision)
        #open()
    }
    class Transition {
        <<sealed>>
    }
    class InvocationResult {
        <<interface>>
    }
    InteractionService ..> Flow : starts root
    InteractionService "1" *-- "0..*" Session : stacks by player
    Flow ..> Session : creates first session
    Session ..> Transition : submits
    InteractionService ..> Transition : executes
    InteractionService ..> Flow : starts child on push
    Session ..> InvocationResult : delivers to caller
```

### 3.1 From the first opening to the result

1. **Start.** The host supplies a player, a root flow, its input and a completion handler. The service opens the first session on an empty stack.
2. **Handle input.** The active session receives the player's choice. Once it submits a transition, it stops accepting input while the decision is pending. The service checks that the same session and opening are still current before applying it.
3. **Continue or call a child.** Resuming reopens the same session. Replacing changes the session at the same depth. Pushing suspends the parent and adds a child session one level higher.
4. **Return to the caller.** When an invocation finishes, Ghe removes and closes its last session before delivering an `InvocationResult<T>` to the caller. The result describes success, cancellation or interruption. A child's continuation receives this result and returns a `Transition<O>` for the parent. Ghe queues that decision separately. The parent stays suspended until the decision runs and can finish without reopening its medium.
5. **Finish the root.** When the root returns a result, the stack is empty and the host's completion handler receives the final `InvocationResult<O>` and returns no transition. A [forced end](#35-end-a-stack) can instead clear the entire stack at any point and discard the callbacks.

An invocation can span several sessions. Replacing a session keeps the same caller waiting and produces no result. Conversely, if Ghe rejects a push at the stack limit, the continuation receives `InvocationResult.Interrupted` before any child session exists.

### 3.2 Start a root flow

For a custom step, extend `Session<O>` and implement `open()`, or use `Session.of(session -> ...)` if the step needs no cleanup.

Call `interactions.open(player, flow, input, completion)` on the main thread from a host command, event listener or scheduled task. The host chooses the trigger. The service calls `flow.start(player, input)` to create the first session, puts it on the player's stack and opens it. Calling `flow.start` yourself only creates a session.

Suppose the host has a `Flow<UUID, String>` called `choosePet`. It accepts the player's UUID and returns the selected pet type. The caller can use the result without knowing how the player made the selection.

```java
interactions.open(player, choosePet, player.getUniqueId(), result -> {
    if (result instanceof InvocationResult.Success<String>(String pet)) {
        player.sendMessage(Component.text("You chose " + pet));
    }
});
```

> [!IMPORTANT]
> `InteractionService.open()` starts a root flow. If the player's stack is occupied when Ghe processes the request, the completion handler receives `InvocationResult.Interrupted` with `STACK_OCCUPIED`. The existing interaction continues. Use [`Transition.push()`](#33-start-a-nested-flow) to suspend the current session and start a child.

Ghe checks arguments and the calling thread immediately. It checks availability when the request runs. An offline viewer or unavailable service produces `VIEWER_OFFLINE` or `SERVICE_UNAVAILABLE` through the same completion handler.

### 3.3 Start a nested flow

> [!TIP]
> A flow groups one or more steps around a goal. Give a sequence its own flow when you can describe that goal and its result independently of the parent. For example, a naming flow can collect a name, let the player revise it and ask for confirmation. Both pet adoption and item renaming can reuse that flow. Each parent decides what to do with the confirmed name without needing to know how the player chose it.

Suppose the selection step needs the player to confirm a choice. Its active `Session<String>` has the selected `String pet` and a reusable `Flow<String, Boolean>` called `confirmChoice`. Submit a push decision when the player makes the selection.

```java
session.submit(Transition.push(confirmChoice, pet, true, result -> switch (result) {
    case InvocationResult.Success<Boolean>(Boolean accepted) ->
            accepted ? Transition.complete(pet) : Transition.resume();
    case InvocationResult.Cancelled<Boolean> ignored -> Transition.resume();
    case InvocationResult.Interrupted<Boolean>(InterruptionReason reason) -> Transition.interrupt(reason);
}));
```

`Transition.push` creates a decision. Applying a successful push suspends the parent and opens the child on the same player's stack. If the host callback already returns a transition, return the decision directly instead of submitting it twice.

> [!IMPORTANT]
> Choose `retain` based on what the parent needs when the child returns. For a menu that renames a deposited sword, pass `true` so the sword stays in the menu and the player cannot use it during the prompt. For an unrelated prompt, pass `false` to return all deposits to the player on suspension. Resuming the menu will leave those slots empty, even if the child was cancelled. If the player's inventory is full, the [overflow rules](#85-movement-and-recovery) apply.

The child delivers an `InvocationResult<Boolean>` to the continuation. The continuation returns a `Transition<String>` for the parent. Here **Yes** finishes the parent and sends the pet type to the root callback. **No** or cancellation resumes selection. An interruption propagates to the root. The host chooses each of these outcomes.

If the stack is full when Ghe applies a push, it skips child creation and leaves the parent in place. The push's `retain` flag has no effect. On the next tick, the continuation receives `InvocationResult.Interrupted` with `InterruptionReason.STACK_LIMIT_REACHED`. Deferring the callback prevents recursive calls if the host immediately retries. Resume the parent or propagate the interruption, since retrying at the same depth will hit the same limit.

### 3.4 Choose a transition

| Decision | Effect |
| --- | --- |
| `Transition.push(child, input, retain, continuation)` | Suspend the current session. Run the child and pass its typed result to the continuation. |
| `Transition.resume()` | Increment the same session's counter and call `open()` again. |
| `Transition.replace(nextSession)` | Close the current session and use its successor at the same stack depth. |
| `Transition.complete(value)` | Finish with `InvocationResult.Success<O>`. |
| `Transition.cancel()` | Finish with `InvocationResult.Cancelled<O>`. |
| `Transition.interrupt(reason)` | Finish with `InvocationResult.Interrupted<O>`, for example after a timeout. |

For immediate input, call `session.submit(decision)`. Menu handlers return their decision directly. The main thread handles submissions one at a time. The first valid submission marks the session pending immediately, so a second submission for the same opening is ignored.

**What if a price check finishes after the menu reopens?**

1. Alex opens the pet menu and requests the price of a dog. The host saves the menu's opening count, `1`, then starts the lookup.
2. While the lookup runs, Alex opens a child flow to view a cat's details, then returns to the pet menu. Ghe resumes the same session. Its opening count is now `2`.
3. The dog price arrives. The menu is active again, so checking only `session.active()` would let the old reply open a dog purchase prompt. Passing the saved count to `submit` lets Ghe reject the reply because `1` no longer matches `2`.

Each session has its own **monotonically increasing** `openCount()`. It starts at `0`, becomes `1` before the first `open()` and increases by one before every resume. A replacement session has its own counter.

In this example, the host's `lookupPrice` delivers its callback on the main thread. Capture the count **before starting the lookup** and pass it as the first argument to `submit` on the original session.

```java
long count = session.openCount();
lookupPrice("dog", price -> {
    session.submit(count, confirmPurchase("dog", price));
});
```

> [!CAUTION]
> Calling `session.submit(decision)` or reading `session.openCount()` inside the callback would use the current opening's count, `2`. That would let the stale reply through. If the callback runs on a worker, use [`session.dispatch(count, task)`](#23-bind-and-publish) with the same saved count to return to the main thread.

### 3.5 End a stack

Call `interactions.end(player)` to discard the whole stack. To start over, call `open()` after `end()`. Ghe immediately drops all pending work for that player, including queued root requests, without invoking callbacks. It lets the current callback return, ignores any decision it returns for the old stack and closes sessions from top to bottom. The new root can then start.

A normal result reaches the waiting caller. A successful Boolean `false` means the player answered **No**. Cancellation means the player supplied no decision.

**Example — Renaming a sword.** Alex deposits a sword in a menu with a 600-tick timeout. The menu opens a sign editor as a child with `retain = true`. What happens to the sword depends on how the interaction ends.

| Event | What Ghe does |
| --- | --- |
| Alex opens the sign editor. | Ghe cancels the menu timeout. The menu's `suspend(true)` stops page animations and closes the inventory view while keeping the sword in the session. |
| Alex submits a blank name and the parent chooses `Transition.resume()`. | The menu's `open()` shows the sword again and calls `scheduleTimeout(600)`. Alex gets a fresh 600 ticks, regardless of time spent in the editor. |
| Alex disconnects while the editor is open. | Ghe closes the editor first, then calls the suspended menu's `close()`. The menu returns the sword using the [item recovery rules](#85-movement-and-recovery). Neither the continuation nor the root completion handler runs. |

For a custom session, release resources needed only while the step is visible in `suspend(retain)`. Schedule the timeout inside `open()` so every opening gets one. Use `close()` to release everything the session still owns, including anything kept during suspension.

> [!IMPORTANT]
> **Cleanup must also work after a partial open.** If a menu starts a page animation but fails before the inventory appears, `close()` still needs to stop the animation. Close the inventory only if the session owns the current view. Keep cleanup in `close()` because a forced end skips result callbacks on `end(player)`, invalidation, shutdown, disconnect, death, world change or detected external takeover.

### 3.6 How the service orders requests

Each player has a queue in addition to the [session stack](#22-the-service-keeps-a-session-stack-for-each-player). The stack determines who can act. Only the active session can submit a decision. A child can edit a retained deposit through the menu API, but cannot close an ancestor.

The queue determines when requests run. Ghe processes them in submission order, except that [ending the stack](#35-end-a-stack) clears pending work immediately. A decision submitted through `Session.submit` runs no earlier than the next tick. Each decision returned by a continuation joins the queue separately.

> [!IMPORTANT]
> **Why queue work on the main thread?** A menu's initialization callback can call `end(player)` and request a new menu before the first menu finishes opening. If both calls ran immediately, the first menu could resume opening over the new one. This is called reentrancy. Ghe marks the old stack as ending immediately, waits for the callback to return, then cleans up before opening the new menu.

Each service processes up to **32 lifecycle operations per player per tick**. A root request counts even if rejected. If a child finishes on operation 32, the parent stays suspended until its queued decision can run on a later tick. Other players have independent budgets. Ending a stack does not reset the budget.

> [!WARNING]
> **Never retry an occupied root unconditionally from its completion handler.** Each rejection can enqueue another request without adding a session, so the stack depth limit cannot stop the loop. The budget lets the server move on to other work, but retries can continue every tick. Wait for the existing interaction to finish or let the player try again.

## 4. Choosing a medium

The [Warps selector](../../examples/warps/src/main/java/example/warps/interaction/prompt/InputSelector.java) binds each medium separately for naming, searching and entering cooldowns. See [the prompt configuration](../../examples/warps/src/main/resources/menus/warps.yml).

Give each input method its own list of MiniMessage instructions under `sign.messages`, `book.messages`, `chat.messages` or `command.messages`. The selected method sends its instructions in chat. `sign.lines` controls the sign itself. If you configure only `chat.messages`, chat, book and command prompts share that list. Setting any of the other three message lists, even to `[]`, gives each method its own instructions.

Here `naming` is a validated `TextPromptConfig`. Binding creates a reusable flow. The route `/warps reply` handles [command replies](#7-chat-and-command-replies). The host can start `names` as a root or push it as a child. In both cases the input string supplies the initial text.

```java
TextPromptSelector prompts = naming.render();
Flow<String, String> names = prompts.bind(interactions, "/warps reply");
```

The `interaction.text` package contains the shared `TextPrompt` interface and five reusable definitions. Each definition reports one `interaction.Medium` through `medium()`. A selector keeps those definitions in preference order. Java hosts can build the same flow without YAML.

```java
SignPrompt sign = new SignPrompt(List.of(Component.empty(), Component.text("^ Name")), 0, 32, 200);
CommandPrompt command = new CommandPrompt(List.of(Component.text("Enter a name")), 32, 200);
TextPromptSelector choices = new TextPromptSelector(List.of(sign, command));
Flow<String, String> names = choices.bind(interactions, "/warps reply");
```

The final two constructor arguments set the maximum length in UTF-16 units and the timeout in ticks. Each invocation gets its own session. To use a single prompt, pass a one-element list. For example, `new TextPromptSelector(List.of(new ChatPrompt(messages, 32, 200)))` captures ordinary chat. Use `new BookPrompt(title, messages, 256, 1200)` for a writable book.

Inventory types live in `interaction.menu`. A `Menu<O>` reports `Medium.MENU` and returns the host's result type. A text prompt returns a string. Ghe rejects `menu` anywhere in a text list, even after a usable choice. For example, `[command, menu]` fails validation at `mediums[1]`.

In YAML, `mediums` lists alternatives in preference order. Binding selects the first supported choice. If none qualifies, binding fails. A later cancellation, timeout or failed open does not automatically try another medium.

```yaml
mediums: [sign, command]
max-length: 32
timeout-ticks: 1200
```

For text prompts, the default list is `[command]` and the default maximum is 64 UTF-16 code units. The general timeout defaults to 1,200 ticks for command, chat, sign and book. Both numeric settings must be positive. Dialogs have a separate optional timeout. Blank submissions cancel. Overlong nonblank submissions interrupt. Validate the returned text against the host's own rules and recheck permissions before acting. Warps accepts a single name of at most 32 units and rejects control characters.

### 4.1 Dialogs

Ghe includes the Paper implementation in both its library and standalone plugin. The core checks the Minecraft version when the interaction service starts. On versions below 1.21.7 it skips the implementation. On supported versions it loads the adapter once per service. If the adapter fails to load or link, Ghe logs the cause and disables Dialog for that service. Other media remain available. A reload keeps the same service and listener.

For a single value use `mediums: [dialog, sign, command]`. The nested `dialog` settings accept `title`, `label`, `submit` and `cancel`. Dialogs ignore the general text timeout. Omit `dialog.timeout-ticks` to let the player take as long as needed. Set a positive tick count to limit each opening.

For multiple values, load `config.model.dialog.DialogConfig`. Register the layout, body, input and action shapes on each host factory before loading dialogs or generating ConfigDoc.

```java
ConfigFactory factory = GheAdapters.register(new ConfigFactory.Builder())
    .useNamingPolicy(NamingPolicy.KEBAB_CASE)
    .build();
GheAdapters.registerShapes(factory);
ConfigLoader loader = new ConfigLoader(factory);
```

Each input requires `type`, `key` and `label`. The type selects the remaining settings. For example, `max-length` belongs to `text` and causes a loading error on a `boolean` input. The example uses kebab-case.

```yaml
type: multi_action
title: Edit warp
inputs:
  - type: text
    key: name
    label: Name
    max-length: 32
  - type: boolean
    key: listed
    label: List publicly
    initial: false
actions:
  - label: Save
    action: {type: submit, id: save}
exit-action:
  label: Cancel
  action: {type: cancel}
```

Render templates with host placeholders and bind on the server thread before publishing the snapshot. On Paper 1.21.4 choose a host-defined alternative when `dialogs.supported()` is false. Binding a required unsupported form fails. A failed send never triggers a second attempt through another medium.

```java
record Settings(String name, boolean listed) {}

Dialogs dialogs = interactions.dialogs();
DialogDefinition screen = config.render();
DialogForm<Settings> edit = dialogs.bind(screen).onSubmit((reply, decision) -> {
    String name = reply.text("name").strip();
    if (name.isEmpty()) {
        decision.retry(Component.text("Enter a warp name"));
        return;
    }
    decision.submit(Transition.complete(new Settings(name, reply.bool("listed"))));
});
Session<Settings> step = edit.session(Map.of("name", "spawn"));
```

Java callers can build the same screen with `DialogDefinition.builder`. A binding provides fresh sessions. Pass the session to the existing root or child flow. A menu yields its inventory before the dialog opens. A managed submit returns `DialogResponse` with the action ID and immutable values. Read them with `text`, `bool`, `option` or `number`. Use `map` for a total conversion or `onSubmit` for a decision. Resolve once before returning, or call `decision.await(stage, continuation)` with detached work. Recheck live permissions on the owner. Retry preserves submitted fields and adds feedback. The old opening's buttons become invalid. Malformed replies interrupt the interaction.

| Layout | Controls and Escape behavior |
| --- | --- |
| `notice` | One optional `button`. Use a managed action to observe acknowledgment. |
| `confirmation` | Required `yes` and `no` buttons. Escape invokes `no` when enabled. |
| `multi_action` | One or more buttons in `actions`. Set `columns` for the grid and `exit-action` to handle Escape. |
| `dialog_list` | Supply registry keys in `dialogs` or one `tag`. Navigation belongs to the client. An optional exit can cancel. |
| `server_links` | Uses the server's links. An optional exit can cancel. |

For a Boolean answer with distinct cancellation use `dialogs.confirmation(title, yes, no, cancel)`. This uses a multi-action layout. Set `can-close-with-escape` to false to disable the normal Escape path. A screen can carry an external title, plain messages, items with descriptions, multiline text, toggles, single options and numeric ranges. Use `after-action` to select `close`, `none` (requires `pause: false`) or `wait_for_response`.

The layout controls which properties the loader accepts. Only `dialog_list` and `server_links` support `button-width` for generated buttons. Other buttons declare their own `width`. A `plain_message` body has `contents` and an optional `width`. An item preview has its own dimensions and an optional nested description.

```yaml
type: confirmation
title: Buy compass
body:
  - type: item
    item: {material: minecraft:compass}
    width: 32
    height: 32
    description:
      contents: Travel to your destination
      width: 200
yes:
  label: Buy
  action: {type: submit, id: buy}
no:
  label: Back
  action: {type: cancel}
```

Each button accepts a label, optional tooltip, width and optional action. Use the fields for the selected action only.

| Action type | Settings |
| --- | --- |
| `submit` | Nonblank `id` returned with the managed response |
| `cancel` | No other fields |
| `open_url` | `url` |
| `run_command`, `suggest_command` | `command` |
| `copy_to_clipboard` | `value` |
| `change_page` | Positive integer `page` |
| `show_dialog` | Registered `dialog` key |
| `command_template` | `template` with input references such as `$(name)` |
| `custom` | Namespaced `id` and optional SNBT compound string `additions` |

Managed submit and cancel buttons may coexist with native actions. Java also accepts Paper actions through `DialogDefinition.Native`. A managed binding needs at least one managed button or a timeout. Use `builder.timeout(ticks)` or top-level `timeout-ticks` to set one. A native action, an empty button or a screen replacement may still leave Ghe waiting, even if another button could complete the form. Arrange cleanup for those paths. The waiting screen's Back button sends no cancellation.

Use `dialogs.canShow()` before display-only integration. With no active interaction, `dialogs.show(player, paperDialog)` displays an existing Paper dialog unchanged. A definition containing only native actions works here too. For host-routed answers, use `dialogs.hosted(reply -> buildDialog(reply))` as a session. Create callbacks for each opening, pass the actual responder to `reply.complete(player, value)` or `reply.cancel(player)` on the owner and release host registrations with `reply.onClose(cleanup)`. The host controls Paper callback expiry and any pre-join display.

Ending a session removes its routes. It never clears another screen automatically. Only call `dialogs.dismiss(player)` deliberately. This best-effort operation can affect another plugin's screen, cannot clear the waiting screen and does not end the session. A false return indicates that clearing was unavailable. A successful send has no client acknowledgment.

Paper 26.3 build 277 exposes Adventure close. Paper 1.21.7 build 32 uses the isolated clear packet fallback. Compare `CraftPlayer.closeDialog` (26.3 lines 2332–2334) with `DialogCommand.clearDialog` (1.21.7 lines 62–64). In both vanilla client trees, see `DialogScreen.onClose` and `runAction` (148–188), `ConfirmationDialog.onCancel` (25–26) and `ButtonListDialog.onCancel` (16–17). These observations apply to the inspected versions.

The Paper API snapshot `1.21.8-R0.1-20250906.215025-55` selects Adventure 4.24.0, which already declares `Audience.closeDialog()`. Adventure 4.23.0 on the inspected 1.21.7 server only declares show. Ghe checks the runtime method because the bundled Adventure version can change between Paper builds.

## 5. Sign editor

Use a sign for short input. With this configuration the player can enter two lines. Ghe returns them joined by a newline and excludes the instruction on line 2.

```yaml
mediums: [sign, command]
sign:
  lines:
    - ""
    - ""
    - "^ Enter two lines"
  capture-input-until-index: 1
```

- Supply zero to four entries. Omitted `lines`, `[]` and `[""]` give one blank input line.
- Capture begins at index 0. The last included index defaults to 0 and must satisfy `0 <= captureInputUntilIndex < max(1, lines.size())`.
- Every configured line in that range must be exactly `""` or Java's `Component.empty()`. Spaces and MiniMessage tags count as content. Put instructions after the last input line.
- Blank lines within an answer keep their positions. Newline separators count toward the length limit.

When virtual signs are available, Ghe sends the front of a temporary sign to the viewer. A nonempty flow input prefills the first line at open time. Ghe matches the viewer, world, position and side, then restores the client block when possible.

On Paper 1.21.4, a host can reserve a placed, unwaxed sign in the same world within four blocks and pass a `Function<Player, Sign>` as the third argument to `bind`. That sign supplies its own front text. Without a provider, binding skips `sign` on servers lacking virtual signs. Warps disables Sign on 1.21.4 and offers the other methods.

> [!CAUTION]
> Pressing Escape in the sign editor can submit the current text. Ask for separate confirmation before using sign input for an irreversible operation.

## 6. Book editor

Use a writable book for longer text. Choose a length limit that accommodates the submitted pages and the newlines between them.

```yaml
mediums: [book]
max-length: 2048
book:
  title: "Pet biography"
  messages:
    - "Open the book in your hotbar, edit the text and click Done. No signing needed."
```

Ghe requires a free hotbar slot. It issues a tagged writable book named with `book.title` and puts any initial text on the first page. The player opens it manually. A full hotbar interrupts the step. Ghe checks the issued book on edit, cancels the normal edit, then checks the held item again before accepting the answer. Pages become plain text joined with newlines. Cleanup removes the matching temporary book and leaves replacement items alone. A silent exit can remain pending until timeout.

## 7. Chat and command replies

### 7.1 Suggested command

```yaml
mediums: [command]
command:
  messages:
    - "<yellow>Choose a name."
    - "<green><reply>Click here</reply> to enter it."
```

The host registers a command accepting a token followed by a greedy text argument. Bind the same route, including the leading slash, and forward the sender and arguments to `interactions.reply(player, token, text)`. It returns false for an unmatched reply.

Clicking **Click here** fills the chat box with the route, a single-use token and any initial text. The player edits the text and presses Enter. Every opening gets a fresh eight-character Base64URL token, for example `/warps reply k7Nx2pQa Buddy`. Treat the token as an opaque word. Ghe checks it against the player's current opening so an old suggestion cannot answer a later prompt. A command may appear in server logs.

The vanilla 1.21.4 and 26.3 chat boxes allow 256 UTF-16 units including the leading slash. At bind time Ghe reserves the route, two spaces and eight token characters. The reply capacity is `256 - route.length() - 2 - 8`. The initial text occupies part of the editable reply.

For `/warps reply`, a maximum length of 234 fits exactly. At 235, `mediums: [command, book]` selects the book even if the initial text is empty. With only `command`, binding fails and reports the available capacity. Shorten the route, reduce the maximum length or provide another medium.

Each entry in `command.messages` is a MiniMessage template. If any entry uses `<reply>`, only marked spans receive the suggestion. Otherwise Ghe makes each message clickable and preserves existing click events. In Java, mark a span with `Component.text("Click here").clickEvent(TextPrompt.REPLY)`.

### 7.2 Ordinary chat

```yaml
mediums: [chat]
chat:
  ordinary: true
  messages: ["Type your answer in chat."]
```

In YAML, `chat` defaults to command replies. Set `chat.ordinary` to true to opt into ordinary chat. In Java, construct a `ChatPrompt`. The service cancels the first matching asynchronous chat event and dispatches its text to the session on the main thread. Ghe checks the count captured when the prompt began before accepting the reply. The reply tag has no command action in this mode.

> [!WARNING]
> Avoid asking for sensitive information in chat. Other plugins can relay the message even when Ghe cancels the event. If the prompt expires while the player is typing, their reply can reach public chat.

## 8. Inventory menus

A `Menu<O>` describes a chest and its handlers. Use `menu.flow()` to start it as a root or push it as a child. A `MenuSession<O>` owns one viewer's items and page selections. Start with a fixed menu, which has one implicit page. Add regions only where the viewer needs to browse more content.

When a menu opens a child flow, [choose whether to retain deposits](#33-start-a-nested-flow) independently of the child's medium.

### 8.1 Yes-or-no confirmation

Use a regular `MenuConfig` for the layout and bind host actions that complete with `true` or `false`. Use the menu title for the question and item names for the answer labels.

```yaml
title: "Spawn this dog?"
layout: ["..A...B.."]
components:
  A:
    action: pets:yes
    item: {material: minecraft:lime_wool, name: "Spawn"}
  B:
    action: pets:no
    item: {material: minecraft:red_wool, name: "Go back"}
```

Given the loaded `MenuConfig settings`, bind the actions and set a session timeout if needed.

```java
Menu<Boolean> confirmation = settings.<Boolean>builder()
        .action("pets:yes", click -> Menu.Decision.go(Transition.complete(true)))
        .action("pets:no", click -> Menu.Decision.go(Transition.complete(false)))
        .build();
Flow<UUID, Boolean> confirm = (player, input) -> confirmation.session().timeout(1200);
```

Answering **No** produces a successful `false`. Closing the menu cancels the flow. A timeout interrupts it.

### 8.2 Layout and actions

```yaml
title: "<gold>Pets"
layout: ["..D.S.D.X"]
metadata:
  pets:cost: {integer: 5}
components:
  D:
    action: pets:dog
    item: {material: minecraft:bone, name: "Spawn a named dog"}
    metadata:
      pets:type: {string: dog}
  S:
    action: pets:rename
    item: {material: minecraft:gray_stained_glass_pane, name: "Place a sword"}
    editable:
      limit: 1
      materials: [minecraft:iron_sword, minecraft:diamond_sword]
  X:
    action: ghe:close
    item: {material: minecraft:barrier, name: "Close"}
```

Use one to six rows of nine symbols. A dot leaves a position empty. Symbols are case-sensitive and local to the menu. Both `D` positions share one component definition and invoke `pets:dog`. Their physical slot numbers are 2 and 6. Different symbols can also share an action while supplying different items or metadata.

A host can bind the example through `MenuConfig`. Here `names` is the bound text flow, and `this::renameSword` is the host's `Menu.Click<String>` handler returning a `Menu.Decision<String>`. See the [Warps icon picker](../../examples/warps/src/main/java/example/warps/interaction/picker/Pickers.java) for another use of editable slots.

```java
Menu<String> pets = selection.<String>builder()
        .action("pets:dog", click -> {
            String type = click.metadata().get(NamespacedKey.fromString("pets:type"), String.class);
            if (!"dog".equals(type)) return Menu.Decision.stay();
            return Menu.Decision.go(Transition.push(names, "", true, result -> switch (result) {
                case InvocationResult.Success<String>(String name) -> Transition.complete(name);
                case InvocationResult.Cancelled<String> ignored -> Transition.resume();
                case InvocationResult.Interrupted<String>(InterruptionReason reason) -> Transition.interrupt(reason);
            }));
        })
        .action("pets:rename", this::renameSword)
        .build();
```

For a Java-only menu, start with `Menu.<String>builder(title, rows)`, add protected buttons with `button` or custom cells with `cell`, then bind actions and call `build()`. Use explicit lowercase `namespace:path` keys. Building checks symbol definitions, action bindings, region registrations and navigation targets.

`click.menu()` reads menu metadata. `click.metadata()` reads the component's metadata for a fixed slot or the visible entry's metadata for a region. Each key holds one typed value. With kebab-case naming the supported fields are `byte-value`, `short-value`, `integer`, `long-value`, `float-value`, `double-value`, `boolean-value`, `string`, `bytes`, `integers` and `longs`. Arrays are copied on input and access. These values are separate from persistent data on the displayed item. Only host code gives a setting such as `pets:cost` its meaning.

### 8.3 Click handling

Ghe resolves the physical slot and logical address before dispatch. The host can listen even when a slot has no action. `click.action()` and `click.target()` expose a pending built-in and its target before Ghe acts.

1. Run the handler for the physical slot registered with `slot`.
2. If it passes, run the handler for the action key registered with `action`.
3. If it passes, run the menu-wide `onClick` handler.
4. If all handlers pass, apply the built-in or attempt the permitted item movement.

Missing handlers pass. The first explicit decision wins. Place mandatory checks in the handler performing the operation because a more specific handler can skip `onClick`.

A handler can collect a reward or change a background and still return `go(transition)`. Ghe honors that decision while the same menu is active and attached. A redraw or the start of a lazy load invalidates the original click for subsequent handlers, built-ins and transfers. Return `stay()` when the handler has already performed the operation.

| Return value | Effect |
| --- | --- |
| `Menu.Decision.pass()` | Continue dispatch. |
| `Menu.Decision.stay()` | Consume the click without navigation or transfer. |
| `Menu.Decision.transfer()` | Skip navigation and request movement under the slot rules. |
| `Menu.Decision.go(transition)` | Submit the transition without moving items. |

When one menu leads directly to another, Ghe keeps the outgoing inventory visible until the next one opens. Its controls are inert during the handoff. The incoming menu gets its own inventory, title and layout. The same rule applies when Back cancels a child and its parent resumes. Avoid calling `player.closeInventory()` before navigation. An explicit close takes the client out of inventory mode and can recenter the mouse pointer.

Escape still cancels the current menu. The client has already closed the screen by the time Ghe receives that event. A resumed parent may therefore open with a centered pointer. Text prompts and waiting steps also leave inventory mode. The mouse pointer position is separate from the item stack carried on the cursor. Editable slots keep their existing transfer and recovery rules.

`ghe:close` cancels the current step. `ghe:interrupt` returns an interruption. `ghe:previous-page` and `ghe:next-page` navigate a region. A host handler can intercept a built-in, for example by returning `stay()` while a purchase is pending.

### 8.4 Background, foreground and ownership

The **background** is the display item for an unoccupied slot. The **foreground** holds the actual stack. A deposit hides the background. Removing the final item reveals it again. If the background and deposit each show one lapis, only the foreground lapis can be taken or recovered.

Omit `editable` to protect a slot. An editable slot allows placement and withdrawal by default. Set `place` or `take` to false to restrict either direction. The default limit is 99, capped by the item's own maximum. Omit `materials` to accept all materials or use `[]` to accept none.

| Session operation | Ownership and effect |
| --- | --- |
| `background(address, icon)` | Override the display item. Passing null removes the override. |
| `foreground(address)` | Read a copy of the real stack, or null if unoccupied. |
| `deposit(slot, item)` | Put a copy in an empty editable slot. The host must account for the original item. |
| `update(address, expected, replacement)` | Replace a matching foreground while preserving material and amount. Returns false if the expected item changed. |
| `collect(address)` | Remove the foreground and transfer responsibility for it to the caller. |

**Rename a sword.** Read the foreground and remember its logical address. Push the naming flow with retention enabled. On success, edit a clone, call `update` with the original copy and check the return value. Resume the menu. On cancellation, resume without changing the sword. The player can now take it or close the menu for recovery.

**Control an output.** For a preview, display a background and consume the inputs only when the host accepts a claim. For an earned result, consume the inputs when the upgrade succeeds and deposit the output in a slot with `place: false` and `take: true`. Closing then returns the earned output. The host owns the recipe and must prevent duplicate claims.

### 8.5 Movement and recovery

Use `transactions(before, after, blocked)` to veto proposed movement, observe committed amounts and handle rejected checks. Left and right clicks support placement, withdrawal and swaps. Shift-click from the player inventory targets one eligible slot per click. Ghe blocks drags touching the top inventory, double-click collection and hotbar swaps into menu slots. A click handler can still decide how to respond to those click types.

Treat filters and `before` as checks. Ghe compares the live cursor with a copy taken before approval for placement, withdrawal and swaps. Shift-click insertion checks the source stack instead. If the stack changes, the menu redraws or a lazy load starts during approval, Ghe abandons the transfer without calling `after`. It leaves the callback's own changes intact.

Recovery includes hidden deposits. Register `recovery(removed, overflow)` to handle permanently removed logical slots and excess stacks. Return true only when the host accepts the entire stack supplied to that callback.

Closing a menu, suspending it without retention and removing several missing entries in one update all process deposits in [natural address order](#86-logical-slots-and-independent-regions). If only one slot is free and two unstackable items need it, the item from fixed slot 2 gets the space before the one from fixed slot 10. This order applies within each menu.

- Removing an occupied entry offers the stack to `removed` first. Returning false starts normal recovery.
- Normal recovery puts as much as possible in the player's inventory. If 12 of 16 diamonds fit, `overflow` receives four. Ghe drops unclaimed excess at the player.
- On death, Ghe checks the event at `HIGHEST` priority. It skips already cancelled deaths. When the player keeps their inventory, normal recovery applies. Otherwise Ghe adds all deposits, including those in suspended menus, to the death drops before ending the stack. These stacks bypass `removed` and `overflow`. Plugins that change death drops afterward also control those items.

> [!CAUTION]
> If a recovery handler throws, it may already have delivered the items. Ghe logs the uncertain delivery and skips automatic retry. Check what the player received before issuing a replacement.

### 8.6 Logical slots and independent regions

A physical slot is the numbered position the viewer clicked. A logical address identifies the contents behind it. Use `click.slot()` for layout-specific behavior and `click.address()` for item operations that must survive page changes.

Choose the `MenuSession.Address` record that describes how the slot is identified. A fixed slot belongs to the layout. A region entry can follow its position or keep its identity as it moves.

| Address | Identity |
| --- | --- |
| `new Address.Fixed(2)` | Zero-based physical slot outside a region. Its region ID is the empty string. |
| `new Address.Positional("pets:storage", 12)` | Absolute index 12 before filtering and paging. |
| `new Address.Keyed("pets:list", "01")` | Exact provider key. The entry keeps its identity when moved. Keys `"01"` and `"1"` are distinct. |

Use `slot()`, `index()` or `key()` on the corresponding record. Natural ordering puts fixed slots first in numeric order, then compares region IDs using Java string order. Within one region, positional addresses precede keyed addresses. Indices compare numerically and keys compare as case-sensitive strings. Two addresses compare as zero exactly when they are equal. Changing the visible sort order leaves this ordering unchanged.

```yaml
title: "Pet catalog"
layout: ["PCCCCCCCN"]
components:
  P:
    action: ghe:previous-page
    target: pets:catalog
    item: {material: minecraft:arrow, name: "Previous"}
  C:
    region: pets:catalog
  N:
    action: ghe:next-page
    target: pets:catalog
    item: {material: minecraft:arrow, name: "Next"}
```

The seven `C` positions give this region a page capacity of seven. Register its provider before building the menu. For example, a host method `catalogEntries(Player)` can return a `List<Region.Entry>` with a stable key, icon renderer and metadata per entry.

```java
Menu<String> catalog = catalogSettings.<String>builder()
        .region("pets:catalog", Region.eager(true, this::catalogEntries))
        .build();
```

A second region has its own slots, provider and page index. With multiple regions, every navigation control needs an explicit target. Controls must be protected and outside content regions. Content slots can be editable.

- **Keyed identity** uses `true` for the provider's first argument. A deposit follows an entry across sorting and filtering. Keys must be nonblank and unique.
- **Positional identity** uses `false`. A deposit stays at its absolute index within the region. Turning a page only changes which indices are visible.

An unused position on a partial page has no logical address and accepts no deposits. Hiding an entry keeps its contents. Permanently removing an occupied address starts recovery.

### 8.7 Loading and changing pages

| Provider | Host responsibilities |
| --- | --- |
| `Region.eager(keyed, provider)` | Return the viewer's complete collection. Use `session.edit` for incremental changes and `session.filter` to change visibility. |
| `Region.lazy(keyed, timeoutTicks, provider)` | Return a `CompletionStage<Region.Page>` for the request's viewer UUID, zero-based page and capacity. Supply entries and `hasNext`. Signal permanent removal explicitly with `session.removeEntry`. |

Call `session.refresh(id)` to fetch the current page again. When a lazy query changes, call `session.refreshFromStart(id)` to discard the old mapping and request page zero. A suspended menu waits until it resumes to issue the request. Late responses from earlier queries are ignored and a failed new query leaves the region empty. Hidden deposits remain owned. A lazy provider should return promptly, do blocking work on detached data and leave item creation to the entry renderer on the main thread.

For a keyed lazy region, the provider must keep keys unique across the dataset. Ghe rejects duplicates within one response. Earlier pages can represent an older sort order, so a key can move to another page and keep its deposit. Never reuse a key for a different entry before reporting its removal.

Ghe batches the initial render until after `onOpen`. A foreground or background change redraws the affected visible address. A region refresh redraws that region and its controls. Keep icon and loading frame renderers free of side effects. Editing the menu from a renderer throws `IllegalStateException`. Refresh a region explicitly when its icons depend on changes elsewhere.

When the provider permanently removes a lazy entry, call one of these forms on the active session. Ghe recovers any deposit at that address and reloads the current page.

```java
session.removeEntry("pets:storage", 12);  // Absolute index
session.removeEntry("pets:list", "12");   // Exact key
session.removeEntry(savedAddress);        // A region address saved from an earlier click
```

Pass an integer such as `12` for an absolute position. A string such as `"12"` identifies an exact key. If the address is fixed, the region is unknown or eager, the address kind does not match the region, or the session is inactive, Ghe rejects the removal before changing the page or its pending request. Use `edit` to change an eager region.

While loading, the previous page stays visible. Ghe freezes that region's content and controls, including editable slots. Its navigation buttons cycle through colored glass together. Other regions stay usable. Customize the animation in Java with `Region.loadingItem(frame -> ...)`.

On success, the current request installs the page and restores the controls. On failure or timeout, Ghe calls the menu's `onFailure` handler and restores the previous page. An initial failure leaves only the configured backgrounds with no deposit targets. Refresh to retry. Late results cannot overwrite a newer request or reopen a closed inventory.

Permanent removal takes effect before the reload. If that reload fails, the removed position stays empty. The other entries keep their addresses and the previous navigation options remain available. A later successful load can fill the gap.

## 9. Stack ownership and interference

Each host manages its own interaction stacks. Two plugins can both have a session for Alex, even if both embed Ghe. They share no coordinator. If another plugin opens a screen for Alex, its session does not become a child of Alex's current flow. Closing that screen cannot automatically resume the previous plugin's session.

### 9.1 What the service can detect

Ghe uses the events and identifiers available for each medium. A session at the top of the stack can still be waiting for input after its screen has disappeared.

| Medium | What Ghe checks | What can still happen |
| --- | --- | --- |
| Inventory menu | Ghe matches the inventory view to the owning service and menu session. A player closing an active menu cancels that step. | A different inventory opening over the menu forces the stack to end. |
| Sign editor | Ghe checks the active prompt, sign position and side. Opening a different placed sign during an active text prompt ends the stack. | Closing the editor can submit text, even when the player presses Escape. |
| Book editor | Ghe checks the tagged book on edit and verifies the held item again before accepting the answer. | Leaving without submitting can keep the prompt active until timeout. |
| Dialog | Ghe checks the responding player and opening-specific action key. | Native navigation and silent replacement can leave a session active until the host ends it or an optional timeout expires. |
| Command reply | Ghe matches the player and single-use token to the active prompt. | Other plugins or the server may log the command. |
| Ordinary chat | Ghe cancels the first eligible asynchronous chat event and rechecks the session when handling the reply. | Another plugin may broadcast the message. A message sent after the prompt expires can reach public chat. |

### 9.2 Results, forced ends and reconnects

`Transition.interrupt(reason)` is a decision to finish the current flow invocation. Ghe closes and removes its session, then delivers `InvocationResult.Interrupted(reason)` to the caller. Both use the same `InterruptionReason` enum.

Suppose Alex's confirmation times out. Ghe submits `Transition.interrupt(InterruptionReason.TIMEOUT)` for the confirmation session. What happens next depends on which session finished.

- **Child flow.** The continuation receives an `InvocationResult.Interrupted<Boolean>`. It can return `Transition.resume()` to reopen selection or `Transition.interrupt(reason)` to finish the parent with the same reason. Each parent chooses independently whether to propagate the interruption.
- **Root flow.** If selection also finishes with that interruption, the stack is now empty. The root completion handler receives an `InvocationResult.Interrupted<String>` whose `reason()` is `InterruptionReason.TIMEOUT`. It can notify Alex and returns no transition. A timeout in a root session goes directly to this handler.

Use `InterruptionReason.REQUESTED` for an explicit host interruption. The `ghe:interrupt` menu action uses the same reason. Ghe distinguishes failures to create a child (`CHILD_CREATION_FAILED`), exceptions during opening (`OPEN_FAILED`), rejected inventory opens (`OPEN_REJECTED`) and prompt failures (`INPUT_TOO_LONG`, `NO_FREE_HOTBAR_SLOT`, `BOOK_REPLACED`).

A **forced end** clears the player's entire stack in this service. For example, if another plugin opens an inventory while Alex is answering a text prompt, Ghe ends both the prompt and the suspended selection. Neither the continuation nor the root completion handler runs. Keep resource cleanup in `Session.close()` so it also runs on a [forced end](#35-end-a-stack).

Disconnecting also clears the stack. Ghe keeps no persisted session to restore. After a reconnect, the host decides when its player data is ready and whether to [start a new root flow](#32-start-a-root-flow).

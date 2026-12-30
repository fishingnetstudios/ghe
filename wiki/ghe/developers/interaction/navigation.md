# Combine flows

A player who opens a confirmation from a pet list should be able to go back without searching again. Give the list a **child flow** for the question. Ghe keeps the parent session and its current page while the child is active.

Each player has a separate stack of sessions. The root sits at the bottom. Only the top session accepts input. When the child finishes, Ghe closes it and passes its result to the parent's callback, called a **continuation**. The continuation decides whether to reopen the list, ask another question or finish.

## Ask before returning a choice

Suppose a `Menu<String>` returns the selected pet type. In its `pets:dog` action handler, use the `Flow<UUID, Boolean> confirm` from [Start a flow](flows.md). The handler receives `Menu.Click<String> click`.

```java
return Menu.Decision.go(Transition.push(
    confirm, click.player().getUniqueId(), true, result -> switch (result) {
        case InvocationResult.Success<Boolean>(Boolean yes) ->
            yes ? Transition.complete("dog") : Transition.resume();
        case InvocationResult.Cancelled<Boolean> ignored -> Transition.resume();
        case InvocationResult.Interrupted<Boolean>(InterruptionReason reason) ->
            Transition.interrupt(reason);
    }));
```

Here **Yes** returns `"dog"` to the caller. **No** and Escape both restore the list because this handler explicitly chooses to resume. A timeout passes its reason up to the caller. The parent can finish without reopening.

The third argument, `retain`, controls [deposited items](deposits.md). With `true`, the menu keeps them while paused. With `false`, it returns them on suspension. Cancelling the child does not put them back in the menu.

```mermaid
sequenceDiagram
    participant Host as Plugin
    participant List as Pet list
    participant Ask as Confirmation
    Host->>List: Open the list
    List->>Ask: Pause and ask
    alt Player chooses Yes
        Ask-->>List: Success with true
        List-->>Host: Complete with dog
    else Player chooses No or presses Escape
        Ask-->>List: False or cancellation
        List->>List: Resume on the same page
    else Question times out
        Ask-->>List: Interrupted with TIMEOUT
        List-->>Host: Pass on TIMEOUT
    end
```

## Choose the next step

| Transition | When to use it |
| --- | --- |
| `push(flow, input, retain, callback)` | Ask another flow for a typed answer. |
| `resume()` | Reopen this session with its existing state. |
| `replace(session)` | Move to a fresh step with the same caller and result type. |
| `complete(value)` | Return a successful answer, including a deliberate `false`. |
| `cancel()` | Return without an answer. |
| `interrupt(reason)` | Report why the step could not finish. |

A menu handler returns a decision directly. In a custom `Session<O>`, implement `open()` and call `submit(transition)` when input arrives. The first accepted submission makes the opening pending. Avoid submitting the same decision again. A submitted decision runs no earlier than the next tick.

The default limit is 16 sessions per player, counting the root and paused parents. Set a positive limit with `new InteractionService(plugin, limit)`. At the limit, a push leaves the parent in place and reports `STACK_LIMIT_REACHED` to the continuation. Resume or propagate the reason. Retrying at the same depth cannot make space.

## Handle late answers

A price lookup can finish after the player leaves the list and returns. The session is active again, but the price belongs to an older opening. Capture `long count = session.openCount()` **before** starting work. The first opening is 1 and every resume increments it.

- If the answer arrives on the main thread, use `session.submit(count, decision)`.
- From a worker, use `session.dispatch(count, task)` and handle a rejected dispatch. Pass detached data to the worker and access the player only inside the main-thread task.

Ghe skips stale work. Recheck the selected pet, price and permissions before applying a change. For custom steps, schedule timeouts in `open()`, release visible resources in `suspend(retain)` and release everything still owned in `close()`, even after a partial open.

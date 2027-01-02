# Choose a text prompt

A pet name might fit on a sign. A biography might need a book. If players should be able to type without leaving chat, offer a command suggestion or ask for a chat message.

| Method | What the player does | What to plan for |
| --- | --- | --- |
| [Dialog](dialogs.md) | Types in a dialog and submits or cancels | Requires Paper 1.21.7 or later and managed dialog support. |
| [Sign](editors.md) | Edits up to four lines | Escape can submit text. Virtual signs depend on server support. |
| [Book](editors.md) | Opens a temporary book and clicks **Done** | The player needs a free hotbar slot. |
| [Command](replies.md) | Clicks a suggestion, edits it and presses Enter | The command and reply must fit in the chat box. |
| [Chat](replies.md) | Sends a normal chat message | A late reply can reach public chat. |

## Offer a sign first

Use this YAML for a `TextPromptConfig` field named `naming` in your [host schema](../config/schemas.md). The fragment shows the value of that field. The prompt asks for a name and offers a command on servers where the sign cannot be bound.

```yaml
mediums: [sign, command]
max-length: 32
timeout-ticks: 1200
sign:
  lines: ["", "^ Pet name"]
  messages: ["Type a name on the first line."]
command:
  messages: ["<reply>Click to name your pet</reply>"]
```

After validation, bind the prompt on the main thread. This example assumes your plugin has [registered the reply command](replies.md).

```java
TextPromptSelector choices = naming.render();
Flow<String, String> names = choices.bind(interactions, "/pets reply");
```

Start `names` with `""` for a new name or the existing name as initial text where the medium supports it. You can [open it directly](flows.md) or [push it from a menu](navigation.md). A successful result contains the submitted string. Check your naming rules and the player's permissions before saving.

## Decide when to choose

**Ghe chooses the first supported method when you bind the prompt.** The resulting flow uses that same method each time a player opens it. If no method is supported, binding fails. A menu cannot collect text through this selector, so `menu` is invalid anywhere in `mediums`.

In the example above, Ghe can use the sign if the server supports virtual signs or your plugin supplies a placed sign. Otherwise it checks whether the command route leaves enough room for the longest allowed reply. If you supply a malformed route, validation fails before Ghe considers either method.

```mermaid
flowchart TD
    start["Bind sign, then command"] --> sign{Sign supported?}
    sign -->|Yes| a[Use the sign]
    sign -->|No| route{Route usable?}
    route -->|Yes| b[Use the command]
    route -->|No| fail[Binding fails]
```

Once the player opens the prompt, the choice is settled. For example, if a book prompt finds that the hotbar is full, Ghe reports the problem to your plugin. It also returns control to your plugin after a timeout or cancellation. To let players choose another method, bind each option separately and show the available ones in a menu, as [Warps does](https://github.com/fishingnetstudios/ghe/blob/main/examples/warps/src/main/java/example/warps/interaction/prompt/InputSelector.java).

## Set limits and instructions

If you omit the settings, Ghe uses `[command]`, allows 64 UTF-16 code units and waits 1,200 ticks for a reply. The length limit and timeout must both be positive. Any text you supply to prefill the prompt must fit within that limit.

A blank answer cancels the step. A nonblank answer that exceeds the limit interrupts it with `INPUT_TOO_LONG`. If the player runs out of time, the caller receives `TIMEOUT`.

The selected method sends its MiniMessage instructions in chat. Use `sign.lines` for text on the sign itself and `book.title` for the name of the temporary book.

If you set only `chat.messages`, chat, book and command prompts share those instructions. As soon as you set `sign.messages`, `book.messages` or `command.messages`, each method uses its own list or its default instructions. An empty list (`[]`) also switches to separate lists and silences that method.

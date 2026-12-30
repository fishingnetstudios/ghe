# Choose a text prompt

A pet name might fit on a sign. A biography might need a book. If players should be able to type without leaving chat, offer a command suggestion or ask for a chat message.

| Method | What the player does | What to plan for |
| --- | --- | --- |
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

**Binding picks the first supported entry once.** If none is usable, binding fails. A missing command route, a reply that cannot fit or a server without the required sign capability can rule out an entry at this stage. A menu is invalid anywhere in `mediums`.

In this example, sign support requires virtual signs or a placed sign provider. The command needs a route with room for the full reply. A malformed route fails validation before selection.

```mermaid
flowchart TD
    start["Bind sign, then command"] --> sign{Sign supported?}
    sign -->|Yes| a[Use the sign]
    sign -->|No| route{Route usable?}
    route -->|Yes| b[Use the command]
    route -->|No| fail[Binding fails]
```

A full hotbar, timeout or cancellation happens later. Ghe returns the outcome to the caller. It never tries the next method automatically. To let players choose, bind each option separately and show the available ones in a menu, as [Warps does](https://github.com/fishingnetstudios/ghe/blob/main/examples/warps/src/main/java/example/warps/interaction/prompt/InputSelector.java).

## Set limits and instructions

The defaults are `[command]`, 64 UTF-16 code units and 1,200 ticks. Both numbers must be positive. Initial text must fit. Blank input cancels the step. Overlong nonblank input interrupts it with `INPUT_TOO_LONG`. A timeout returns `TIMEOUT`.

Each method sends its own MiniMessage `messages` list in chat. Use `[]` for silence. Sign lines and the book title appear in the editor or on the item. When upgrading an older configuration, [check how shared instructions are interpreted](compatibility.md).

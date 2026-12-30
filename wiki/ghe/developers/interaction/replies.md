# Handle command and chat replies

A suggested command gives the player an editable reply tied to the current prompt. Ordinary chat is simpler to type, but a message sent too late can reach everyone. Avoid collecting secrets through either method.

## Suggest a command

Use this [text prompt](prompts.md) to make **Enter a name** clickable.

```yaml
mediums: [command]
max-length: 32
command:
  messages:
    - "<yellow>Choose a pet name.</yellow>"
    - "<green><reply>Enter a name</reply></green>"
```

1. Register `/pets reply` in your plugin. Accept a word argument for the token followed by a greedy string for the answer, so spaces survive.
2. Bind with the same route, including the leading slash. For example, use `naming.render().bind(interactions, "/pets reply")`.
3. In the command handler, pass the sending player and both arguments to `interactions.reply(player, token, text)`. A return value of `false` means the reply did not match. Ask the player to use the current suggestion.

Clicking fills the chat box with the route, a single-use token and any initial text. The player edits the answer and presses Enter. Treat the token as opaque. An older suggestion cannot answer a new opening. Commands may appear in server logs.

```mermaid
sequenceDiagram
    participant P as Player
    participant H as Plugin
    participant G as Ghe
    H->>G: Open the command prompt
    G-->>P: Show a clickable suggestion
    P->>H: Send token and text
    H->>G: Forward reply
    alt Token matches the active prompt
        G-->>H: Validate input
    else Stale token or wrong player
        G-->>H: Return false
    end
```

If any message uses `<reply>`, only marked spans suggest the command. Otherwise Ghe makes each message clickable and preserves existing click events. In Java, use `Component.text("Enter a name").clickEvent(TextPrompt.REPLY)`.

## Check the length before binding

The vanilla 1.21.4 and 26.3 chat boxes allow 256 UTF-16 code units. Subtract the route including its slash, two spaces and eight token characters. The initial value occupies part of the editable answer.

For `/pets reply`, the budget is `256 - 11 - 2 - 8 = 235`. With `mediums: [command, book]`, a maximum of 235 selects the command and 236 selects the book. With only `command`, 236 fails binding even if the initial text is empty.

## Opt into ordinary chat

```yaml
mediums: [chat]
chat:
  ordinary: true
  messages: ["Type the pet name in chat."]
```

Without `ordinary: true`, the YAML `chat` entry uses command replies. In Java, create a `ChatPrompt` for ordinary chat. The `<reply>` tag has no command action here.

Ghe cancels the first eligible chat event and checks that the prompt is still current before accepting the answer. Other plugins may still relay the message. Test what players see when the timeout passes before they press Enter.

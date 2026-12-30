# Check compatibility

A player can leave a screen without sending the answer your plugin expects. Before releasing an interaction, check what the server supports, what the client sends and how your plugin handles a missing reply.

## Compare Paper and client versions

Ghe targets Paper 1.21.4 and later. The Warps example uses Paper 1.21.4 with Java 21 and Paper 26.3 with Java 25 as reference environments. See [host setup](../setup.md) for the compile target. Test the same interaction on the versions your players use, especially when a proxy translates between client and server versions.

| Feature | What can vary | How to handle it |
| --- | --- | --- |
| Sign editor | Paper 1.21.4 needs a reserved placed sign. A server with virtual sign support can show a temporary sign instead. | Bind [sign and command alternatives](prompts.md). Check which one opens and whether the initial text comes from the placed sign. |
| Command length | The vanilla 1.21.4 and 26.3 chat boxes both allow 256 UTF-16 units. Ghe budgets for the entire suggestion. | Check [the route and maximum reply length](replies.md) whenever either changes. |
| Inventory navigation | Switching directly between menus can keep the pointer in place. Escape closes the screen first, so a resumed menu can recenter the pointer. | Return a transition for **Back**. Avoid closing the inventory manually before navigating. Pointer position is separate from items carried on the cursor. |
| Book editing | A client can discard unsaved changes during a world change without sending a book edit. | Treat the interaction as ended. Start a fresh one in the new world if appropriate. |

## Distinguish a result from a forced end

| Player action or event | What the caller can expect |
| --- | --- |
| Chooses **No** in the example menu | Success with `false`. |
| Presses Escape in an active inventory menu | Cancellation of that step. A parent can resume. |
| Presses Escape in the sign editor | Current text may be submitted. Confirm before acting. |
| Leaves a book without submitting | The prompt can stay active until timeout. |
| Runs out of time | The current caller receives an interruption with `TIMEOUT` and decides whether to continue. |
| Disconnects, changes world or dies | Ghe ends the stack. A reconnect starts with no saved session. |

When Ghe ends the entire stack, it closes the sessions without calling the waiting continuations or the root completion handler. This happens when you call `end(player)`, invalidate the service or shut it down. It can also happen when Ghe detects another plugin taking over the screen.

Put cleanup in `Session.close()` so it still runs when a result never reaches the caller or the session opens only partway. See [deposit recovery](deposits.md) for what happens to items on death or when the player's inventory is full.

## Account for other plugins

Hosts using the same **standalone** Ghe plugin share a player reservation. If another host already owns it, your root request receives `STACK_OCCUPIED`. Calling `end(player)` in your plugin cannot release another host's reservation. Let the player finish before retrying.

Hosts with **independently embedded** copies can both start interactions. An unrelated inventory opening can end the existing stack. Opening another placed sign during a text prompt can do the same. Closing another plugin's screen does not restore the old flow. Paper cannot report every screen replacement, so give prompts a timeout and a way to start over.

## Upgrade an existing interaction

- **Prompt instructions.** Older YAML with only `chat.messages` shares that list across chat, book and command. Adding `sign.messages`, `book.messages` or `command.messages` switches to separate lists, even for `[]`. Move clickable links to `command.messages` and test each method. Set `chat.ordinary: true` only for ordinary chat capture.
- **Java types.** Menu types moved from `io.github.fishingnetstudios.ghe.menu` to `io.github.fishingnetstudios.ghe.interaction.menu`. Import `Medium` from `interaction` and prompt definitions from `interaction.text`. Construct a `TextPromptSelector` from individual prompts. Existing `render().bind(...)` chains still work.
- **Region addresses.** Replace two-string addresses with [fixed, positional or keyed records](regions.md). Pass an integer to remove a position. A string such as `"12"` now identifies an exact key.

After upgrading, open a child, cancel it and check that the parent returns to the same page. Then test a failed reload and a successful one. Only the successful replacement should retire the old sessions.

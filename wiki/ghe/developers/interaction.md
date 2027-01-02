# Build a player interaction

Imagine a player browsing a list of pets. They choose a dog, type a name and see a confirmation screen. If they change their mind, they want to return to the same page. Meanwhile, another player can browse the same list without losing their place.

Ghe lets your plugin describe that interaction once and run it separately for each player. Your plugin decides what choices to offer, who may adopt a pet and when to save the change. Ghe keeps track of which step is waiting for input and returns the player's answer to the step that asked for it.

## Follow one player through the interaction

```mermaid
flowchart TD
    list[Browse pets] -->|Choose a dog| name[Enter a name]
    name --> confirm{Adopt this dog?}
    confirm -->|Yes| check[Check eligibility]
    confirm -->|No| list
    check -->|Allowed| save[Save the adoption]
    check -->|Blocked| explain[Explain why]
```

1. **Choose a pet.** The player opens an inventory menu. Its current page and selection belong to that player.
2. **Enter a name.** The menu pauses while the player answers a text prompt. The player can use a sign, a book, a suggested command or ordinary chat, depending on what your plugin offers.
3. **Confirm the choice.** Your plugin can show the proposed name before applying it. A player who chooses **No** has answered the question. A player who closes the menu has left it unanswered.

A **flow** describes a task and the result it can return. Each time someone starts the task, Ghe creates a fresh **session** for the first step. The **medium** is how the player interacts with that step, such as a menu or a sign. You can reuse the same naming flow when a player renames a pet later.

## Choose a starting point

For a first plugin, [start a flow](interaction/flows.md) and try the one-question menu. Then add the parts your players need.

| I want to… | Guide |
| --- | --- |
| Pause a menu and act on a child's result | [Combine flows](interaction/navigation.md) |
| Choose how players enter text | [Choose a text prompt](interaction/prompts.md) |
| Collect several answers or confirm a choice in a dialog | [Build a dialog](interaction/dialogs.md) |
| Collect short names or longer descriptions | [Use signs and books](interaction/editors.md) |
| Suggest a command or capture a chat message | [Handle command and chat replies](interaction/replies.md) |
| Let staff configure buttons and actions | [Build inventory menus](interaction/menus.md) |
| Browse or search a collection | [Page through a region](interaction/regions.md) |
| Accept items and return them safely | [Manage item deposits](interaction/deposits.md) |
| Check version differences and plugin interference | [Check compatibility](interaction/compatibility.md) |

For a complete example, see how [Warps](../examples/warps.md) combines a destination list, a search prompt and an editor. The examples here use Java 21 and the [kebab-case configuration policy](config/basics.md).

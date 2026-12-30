# Use signs and books

Choose a sign for a few short lines or a writable book for a longer answer. Both return plain text. Line and page breaks count toward the [prompt length limit](prompts.md).

## Capture two sign lines

This `TextPromptConfig` accepts two lines and keeps the hint out of the answer.

```yaml
mediums: [sign, command]
sign:
  lines: ["", "", "^ Enter two lines"]
  capture-input-until-index: 1
command:
  messages: ["<reply>Enter your answer</reply>"]
```

Capture starts at zero and includes the last index. With `1`, typing **Buddy** and **Collie** returns `Buddy\nCollie`. A blank first line still contributes the newline. The default index is `0`.

Supply at most four lines. Omitted lines, `[]` and `[""]` each give one blank input line. Keep every captured line exactly `""`, or `Component.empty()` in Java. Spaces and formatting tags count as content. Place hints after the captured lines. With the default Java naming policy the field is `captureInputUntilIndex`.

## Account for sign support

On a server with virtual signs, the player sees a temporary sign. A nonempty initial value fills the first line. On Paper 1.21.4, the example above falls back to the command at bind time if you provide a valid route and no placed sign.

If your plugin reserves a real sign, pass a `Function<Player, Sign>` as the third argument to `bind`. On servers without virtual signs, Ghe calls the provider when opening the editor. Return a placed, unwaxed sign in the same world within four blocks of the player. Its front supplies the text, so prepare the sign itself. An invalid sign at open time cannot trigger another choice.

**Escape can submit the current sign text.** Show a separate [confirmation menu](menus.md) before applying a costly or irreversible change.

## Collect a description in a book

```yaml
mediums: [book]
max-length: 2048
book:
  title: "Pet biography"
  messages: ["Open the book in your hotbar, write the biography and click Done."]
```

The player selects and opens the temporary writable book manually. Initial text appears on the first page. Clicking **Done** returns the pages joined with newlines. Signing is unnecessary.

- A full hotbar returns `NO_FREE_HOTBAR_SLOT`. Ask the player to free a slot before trying again.
- If the player replaces the issued book during submission, the answer can fail with `BOOK_REPLACED`. Cleanup removes the matching book and leaves the replacement alone.
- Leaving the editor without sending an edit can leave the prompt waiting until timeout. A world change [ends the whole interaction](compatibility.md).

Test with a full hotbar, then with one free slot. After a successful edit, confirm that the temporary book is gone and the player receives no duplicate item.

# Edit a plugin's configuration

Find the setting in your host plugin's guide or generated reference. For example, Warps reads destination icons from `plugins/Warps/warps.yml`. Another plugin might use `reward` or `button` in a different file.

1. Back up the file. Find the existing entry and note its indentation. Each level of spaces groups settings under the line above.
2. [Ask an assistant for a small edit](ai.md) or [choose an item recipe](items.md). Keep the surrounding key and match the file's spelling, including dashes and capital letters.
3. Save the file. Use the host's documented reload command or restart the server. Check the console and reopen the affected screen.

For Warps, run `/warps reload` with `warps.reload`, then `/warps`. If the old icon remains, [check the reported path](troubleshooting.md). Other hosts choose their own commands and permissions.

## Change text safely

For a setting that accepts MiniMessage, `'<gold>Home</gold>'` displays Home in gold. Keep host placeholders such as Warps' `<warp>` intact. Quote text containing `#` or a colon followed by a space. A line beginning with `- ` adds a list entry.

For translated messages, edit the file for the player's language. A more specific translation can take precedence over the default.

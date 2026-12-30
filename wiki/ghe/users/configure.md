# Edit a plugin's configuration

Open your plugin's folder under `plugins/`. Look up the file and setting in **that plugin's guide**. If you want to change a menu icon, for example, look for an item setting such as `icon` under the button you want to edit.

1. Back up the file. Find the existing entry and note its indentation. Each level of spaces groups settings under the line above.
2. [Ask an assistant for a small edit](ai.md) or [choose an item recipe](items.md). Keep the surrounding key and match the file's spelling, including dashes and capital letters.
3. Save the file. Use the plugin's documented reload command or restart the server. Reopen the affected screen. If nothing changed, [check the console error](troubleshooting.md).

## Change text safely

For a setting that accepts MiniMessage, `'<gold>Home</gold>'` displays Home in gold. Keep the plugin's placeholders intact. Quote text containing `#` or a colon followed by a space. A line beginning with `- ` adds a list entry.

For translated messages, edit the file for the player's language. A more specific translation can take precedence over the default.

## Choose a sound or particle

Find a sound in [Sound explorer](https://gofedako.com/mc/catalog/#k=sound). Check that your Minecraft version supports the sound ID. If the setting expects a namespaced key, use a value like `minecraft:entity.enderman.teleport`. Keep the existing volume, pitch and surrounding keys. Reload and trigger the action that plays the sound.

For a particle setting, look up the ID in the [Particle explorer](https://gofedako.com/mc/catalog/#k=particle). Check the plugin’s guide for any extra values the particle needs.

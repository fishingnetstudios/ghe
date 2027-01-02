# Edit a plugin's configuration

Open your plugin's folder under `plugins/`. Look up the file and setting in **that plugin's guide**. If you want to change a menu icon, for example, look for an item setting such as `icon` under the button you want to edit.

1. Back up the file, then find the entry you want to change. Look at the spaces before each line. Settings indented beneath a button belong to that button, so moving a line can change which button it affects.
2. [Ask an assistant for a small edit](ai.md) or [choose an item recipe](items.md) or [edit a dialog](dialogs.md). Keep the surrounding key and match the file's spelling, including dashes and capital letters.
3. Save the file. Use the plugin's documented reload command or restart the server. Reopen the affected screen. If nothing changed, [check the console error](troubleshooting.md).

## Change text safely

If a setting accepts MiniMessage, `'<gold>Home</gold>'` displays **Home** in gold. You can change the words around a placeholder such as `<warp>`, but keep its name intact so the plugin can insert the destination.

YAML gives some punctuation a special meaning. Quote text that contains `#` or a colon followed by a space. When you add another line to a list, start it with `- ` and line it up with the other entries.

To change a translation, check which language the player uses. For example, a German message can override the English default, so editing the default alone may leave the German text unchanged.

## Choose a sound or particle

Find a sound in [Sound explorer](https://gofedako.com/mc/catalog/#k=sound). Check that your Minecraft version supports the sound ID. If the setting expects a namespaced key, use a value like `minecraft:entity.enderman.teleport`. Keep the existing volume, pitch and surrounding keys. Reload and trigger the action that plays the sound.

For a particle setting, look up the ID in the [Particle explorer](https://gofedako.com/mc/catalog/#k=particle). Check the plugin’s guide for any extra values the particle needs.

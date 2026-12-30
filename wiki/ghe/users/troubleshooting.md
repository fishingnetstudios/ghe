# Troubleshoot an edit

After you reload the plugin, start with the first error it prints in the console. The file name tells you where to look, and the dots in the setting path show how the entries are nested.

For example, `buttons.home.icon.material` means you should find `buttons`, look for `home` beneath it and then open the `icon` section. Change just the `material` value and reload again so you can tell whether that fixed the error.

| Symptom | What to check |
| --- | --- |
| YAML won't load | Match nearby indentation with spaces. Check quotes, duplicate keys and list dashes. |
| Unknown setting | Check the spelling against the plugin's reference. A correctly spelled key can still be in the wrong section if its indentation changed. |
| Unknown material | Try `minecraft:compass`. Check the ID and your server version. |
| Item fails validation | Undo the last change and check that the material supports the settings under `meta`. If the item uses `serialized`, follow the [instructions for saved items](items.md#check-your-edit). |
| Placeholder appears literally | Confirm that this field accepts MiniMessage and the host supplies that placeholder. |
| Changes disappear | Check that the plugin loaded the file you edited and that a translation hasn't overridden it. Saving in game before reloading can overwrite your edits. |

Restore the backup and repeat the host's reload procedure if needed. When asking for help, share the error, versions and a redacted excerpt with its parent key. [AI editing tips](ai.md) also work for diagnosing a single field.

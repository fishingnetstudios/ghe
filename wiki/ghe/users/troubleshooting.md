# Troubleshoot an edit

Read the first error from the host after loading. For a path like `buttons.home.icon.material`, open the reported file and follow `buttons`, then `home`, then `icon`. Change only `material` first.

| Symptom | What to check |
| --- | --- |
| YAML won't load | Match nearby indentation with spaces. Check quotes, duplicate keys and list dashes. |
| Unknown setting | Compare the exact spelling with the host's reference. Check which parent owns it. |
| Unknown material | Try `minecraft:compass`. Check the ID and your server version. |
| Item fails validation | Remove the last change. Check material-specific metadata and whether `serialized` is present. |
| Placeholder appears literally | Confirm that this field accepts MiniMessage and the host supplies that placeholder. |
| Changes disappear | Check the active file, language override and reload result. An in-game save may overwrite edits that haven't been loaded. |

Restore the backup and repeat the host's reload procedure if needed. When asking for help, share the error, versions and a redacted excerpt with its parent key. [AI editing tips](ai.md) also work for diagnosing a single field.

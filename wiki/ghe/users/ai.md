# Edit YAML with AI

For one change, paste a small excerpt into ChatGPT, Claude or Gemini. For several related files, work on a local copy with a desktop agent.

## Ask for one edit

Remove tokens, passwords, private addresses and player details. Include the plugin version, Paper version, relevant parent key and the host's schema link. Try this with an [ItemStackConfig](https://fishingnetstudios.github.io/ghe/schemas/item-stack-config/) field.

{% prompt description="Add two lines of lore to a compass icon" icon="rectangle-terminal" defaultExpanded="full" %}

```markdown
I'm editing a menu icon on Paper 1.21.4. Keep the compass and
name. Add a gold lore line saying "Travel home" and a gray
line saying "Return to spawn". Preserve unrelated keys and indentation.
Return only the edited YAML fragment. Flag any unsupported setting.

icon:
  material: minecraft:compass
  name: '<green>Home</green>'
```

{% endprompt %}

Compare the answer with the [name and lore recipe](items.md). Paste only the changed lines into the original block. Don't replace the whole file with a fragment.

## Work on a local copy

1. Use your hosting panel or an SFTP client to download the host's configuration folder. Prefer SFTP to plain FTP, which sends credentials without encryption. Keep a separate untouched backup.
2. Open a working copy in Claude Code, Codex, Antigravity or a ChatGPT workspace with file access. Limit access to the files you intend to edit.
3. Ask for a change in one named file and a diff. Check every changed line, especially removed entries, placeholders and indentation.
4. Confirm nobody edited the server copy meanwhile. Upload only the reviewed files, [reload and test](configure.md). Restore the backup if needed.

## Give the assistant the right reference

Check what the host provides. A **ConfigDoc MCP** connection lets the assistant look up fields and accepted values. A local endpoint needs a client that can reach your machine. A remote endpoint uses the host's URL. **GitBook MCP** can supply guides. A host skill or plugin may add instructions or actions.

Use the host's connection instructions and review permissions. A documentation connection alone cannot edit your server. Without an integration, paste the relevant schema excerpt alongside your YAML.

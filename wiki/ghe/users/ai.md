# Edit YAML with AI

For a small change, paste a short YAML excerpt into the AI assistant you prefer. The example below works as a starting point for ChatGPT, Claude, DeepSeek, Gemini, Mistral Vibe, Qwen or a locally hosted model. If the change spans several files, use an assistant that can work with a local copy of the configuration.

## Ask for one edit

Give the assistant enough context to tell which settings your server supports. Include your plugin and Paper versions, a link to the plugin's configuration reference and the key immediately above the lines you want to change. Remove tokens, passwords, private addresses and player details before sharing anything.

For example, if your menu accepts an [ItemStackConfig](https://fishingnetstudios.github.io/ghe/schemas/item-stack-config/) icon, you can ask for a change like this.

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
2. Open the working copy in a tool with local file access, such as Antigravity, Claude Code, Codex, GitHub Copilot or Mistral Vibe. Give it access only to the files you intend to edit.
3. Ask for a change in one named file and a diff. Check every changed line, especially removed entries, placeholders and indentation.
4. Confirm nobody edited the server copy meanwhile. Upload only the reviewed files, [reload and test](configure.md). Restore the backup if needed.

## Give the assistant the right reference

If your plugin provides a **ConfigDoc MCP** connection, the assistant can look up which fields and values it accepts. A local connection works from a client that can reach your machine. For a remote connection, use the URL the plugin author provides.

**GitBook MCP** gives the assistant access to the written guides. A skill or plugin from the author may also give it instructions or tools for a particular task.

Use the host's connection instructions and review permissions. A documentation connection alone cannot edit your server. Without an integration, paste the relevant schema excerpt alongside your YAML.

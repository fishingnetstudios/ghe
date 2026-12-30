# Build a plugin with AI

## Create a skill for your plugin

Open your plugin project in your coding assistant. Add a local copy of the server files relevant to the task, such as a menu layout and its message catalog. Remove credentials and player data first. The assistant can then compare your shipped defaults with the keys and placeholders your server actually uses.

Choose a task you repeat, such as adding a configurable menu button. The skill you create will teach the assistant how your project handles that task. Start a chat in the project. The table shows how to save a skill in a few common tools. If you use another assistant, follow its instructions for project skills and use the same prompt below.

| Assistant | How to start |
| --- | --- |
| [Codex](https://learn.chatgpt.com/docs/build-skills) | Tag **Skill Creator** with `$skill-creator`, then paste the prompt. Ask it to save the skill in the repository. |
| [Claude Code](https://code.claude.com/docs/en/skills) | Paste the prompt and ask Claude to create a project skill in `.claude/skills/<name>/SKILL.md`. |
| [Antigravity](https://antigravity.google/docs/skills/) | Paste the prompt and ask the agent to create a workspace skill in `.agents/skills/<name>/SKILL.md`. |
| [GitHub Copilot](https://docs.github.com/en/copilot/how-tos/copilot-on-github/customize-copilot/customize-cloud-agent/add-skills) | Paste the prompt and ask Copilot to save the repository skill in `.github/skills/<name>/SKILL.md`. |

{% prompt description="Create a skill for adding configurable menu buttons" icon="rectangle-terminal" defaultExpanded="full" %}

```markdown
Help me build a skill for adding configurable menu buttons to this
Ghe plugin. Inspect the build, plugin descriptor, Config factory,
existing menu code, tests and the server YAML samples I provided.

Trace one button from its YAML key to its click action. Use that
example to teach the skill our naming policy, placeholders, permission
checks and test commands. Flag differences between the bundled defaults
and the server files. Ask me about anything you can't verify.

Create only the skill. Keep private values and machine-specific paths
out of it. Leave the plugin and server files unchanged.
```

{% endprompt %}

Review the skill in a fresh chat. Ask it to locate an existing button and explain how to change only its icon. Check that it finds the correct file, key and action before asking it to edit anything.

For a new plugin, [choose a packaging mode](setup.md) first. [Warps](../examples/warps.md) is Ghe's example teleport plugin for developers. Use it as a reference until you have your own working example.

## Try the skill on a task

### Check the integration

{% prompt description="Check how the plugin packages Ghe" icon="rectangle-terminal" defaultExpanded="full" %}

```markdown
Trace Ghe from dependency declaration to the packaged plugin.
Check the descriptor, dependency tree and final JAR against our mode.
Explain any mismatch before proposing the smallest fix. Include
the files a server owner needs to install. Do not change versions.
```

{% endprompt %}

An embedded build should include relocated Ghe and Config. A standalone host should declare Ghe as required and leave both libraries out of its JAR.

### Add a configurable menu icon

{% prompt description="Make the Home button icon configurable" icon="rectangle-terminal" defaultExpanded="full" %}

```markdown
Make the existing Home button's icon configurable with ItemStackConfig.
Preserve its action, permissions and appearance when the key is absent.
Use our factory and naming policy. Add a documented YAML example
and tests for omission, a custom compass and an invalid material.
Show that a rejected reload leaves the working icon in place.
```

{% endprompt %}

Compare the patch with the guides to [Paper models](config/paper.md) and [menu binding](interaction/menus.md). Try a valid icon change and check that the tooltip updates while the button still performs the same action. Then try an invalid material. After the rejected reload, reopen the menu and check that the last working icon and action are still in place.

## Share the right references

When fields change, [regenerate ConfigDoc](../configdoc/export.md). Link your host's [static reference](../configdoc/site.md) from the skill or connect its [ConfigDoc MCP server](../configdoc/mcp.md). If available, GitBook MCP supplies the guides that explain how those fields behave.

For server owners, share [Edit YAML with AI](../users/ai.md) and the [item recipes](../users/items.md).

# Build a plugin with AI

Give a coding agent your host's build constraints once, then ask for one observable change at a time. The prompts below work with Codex, Claude Code or another assistant that can inspect your project. For server owners editing an existing plugin, share [Edit YAML with AI](../users/ai.md).

For a working reference, point the agent to [Warps](../examples/warps.md), Ghe's example teleport plugin for developers. Ask it to adapt the integration to your host's own files and commands.

## Save the project context

Replace the brackets and save this block in your host's `AGENTS.md` or your assistant's project instructions. In chat, paste it with the relevant build, descriptor and Java excerpts. Remove credentials and player data first.

```text
We build [plugin] with [Gradle or Maven] for Paper [minimum version]
and Java [version]. We use Ghe [version] in [embedded or standalone]
mode. Our Config factory is [class and method]. YAML uses [policy].

Read the build, plugin descriptor, entry point and nearest tests.
Check API signatures against our resolved dependencies. Keep our
packaging mode, supported versions and existing configuration keys.
Use https://github.com/fishingnetstudios/ghe for Ghe source examples.

Run [build and test commands]. Report changed files, checks that
passed, anything untested and how to verify the result in game.
```

For a new host, choose a [packaging mode](setup.md) first. If the assistant has no terminal access, ask for a patch and exact verification commands.

## Choose a task

### Check the integration

```text
Trace Ghe from dependency declaration to the packaged plugin.
Check the descriptor, dependency tree and final JAR against our mode.
Explain any mismatch before proposing the smallest fix. Include
the files a server owner needs to install. Do not change versions.
```

An embedded build should include relocated Ghe and Config. A standalone host should declare Ghe as required and leave both libraries out of its JAR.

### Add a configurable menu icon

```text
Make the existing Home button's icon configurable with ItemStackConfig.
Preserve its action, permissions and appearance when the key is absent.
Use our factory and naming policy. Add a documented YAML example
and tests for omission, a custom compass and an invalid material.
Show that a rejected reload leaves the working icon in place.
```

Compare the patch with [Paper models](config/paper.md) and [menu binding](interaction.md). Open the menu after a valid edit and after a rejected edit. Check both the tooltip and the click action.

### Review a reload

```text
Trace two overlapping reloads. A starts, B starts, B fails, then A
succeeds. Show which snapshot stays active and where that decision
is made. Add a deterministic test for this order and another for
disable during loading. Check for duplicate listeners and reports.
```

The [previous snapshot](lifecycle.md) should remain active. Only B's failure should be reported. A late completion after disable must leave the host inactive.

## Give agents a schema they can query

When fields change, [regenerate ConfigDoc](../configdoc/export.md). Share your host's [static reference](../configdoc/site.md) or connect its [ConfigDoc MCP server](../configdoc/mcp.md). If available, GitBook MCP supplies the guides that explain how those fields behave.

Ask the agent to call `get_schema` with `{}` and confirm your host's roots. Then use `search_config` for the setting and `explain_property` with the returned schema ID and property. If the export disagrees with the current model, check its revision before changing the YAML.

For a reusable host skill, include the factory location, supported placeholders, test commands and links to your schema and [item recipes](../users/items.md). Keep credentials and deployment access out of the shared instructions.

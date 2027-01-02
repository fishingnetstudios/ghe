# Configure a dialog

Use a dialog to give players instructions, ask for information, or let them confirm a choice. Your host plugin decides where the dialog is configured, how players open it, and what it does with their answers. Check the host's guide for the file, any enclosing YAML key, and the reload procedure. Dialogs require Paper 1.21.7 or later and support from the host.

If you're editing with AI, use the [YAML editing workflow](ai.md) to back up the file and review the diff. Share only the section you want to change.

{% prompt description="Edit the visible text of a dialog" icon="rectangle-terminal" defaultExpanded="full" %}

```markdown
Change the welcome message in this redacted dialog YAML excerpt. Preserve the layout, indentation, input keys, action IDs and any placeholders. Show the smallest edit and tell me what to check when I reopen the dialog.
```

{% endprompt %}

## Change the Warp Adventure welcome message

In a [build of Warps with Warp Adventure](../examples/warps.md#try-warp-adventure), open `plugins/Warps/dialogs/labels.yml`. Replace the top-level `welcome` line with this one.

```yaml
welcome: 'Pick a destination and plan your trip.'
```

Run `/warps reload` with the `warps.reload` permission. Run `/warps` and select the compass. An English client should show the new sentence below the compass preview. For a player using another language, edit the corresponding `dialogs/labels-<locale>.yml` file. The dialog reads the `<welcome>` placeholder from the player's catalog.

## Read the parts of a dialog

The top-level `type` selects the **layout**. The layout defines where the buttons go and what pressing Escape can do.

| Layout | What the player sees |
| --- | --- |
| `notice` | A message screen with one acknowledgement button. |
| `confirmation` | A pair of buttons whose labels and actions are configured under `yes` and `no`. |
| `multi_action` | A grid of configured buttons, with an optional exit below it. |
| `dialog_list` | Buttons that open registered dialogs. |
| `server_links` | Buttons generated from the links provided by the server. |

The **body** supplies content. A `plain_message` displays text, and an `item` shows a preview with an optional description. In the Warp Adventure landing screen, the compass in the body is a preview. **Plan a Trip** is a separate button.

**Inputs** collect values. Use `text` for a text box, with optional multiline editing, `boolean` for a checkbox, `single_option` for a choice among entries, and `number_range` for a slider. Each input has a key that the host uses to read its answer. **Actions** define what a button does. A managed `submit` action sends the current values and its action ID to the host. Other actions can cancel or ask Minecraft to do something, such as open a link.

Keep input keys, option IDs and action IDs intact when editing an existing screen. A host can require those identifiers even when Ghe accepts the YAML. For a load failure, use the console's file and property path to locate the edit, then [troubleshoot the configuration](troubleshooting.md). See the [developer guide](../developers/interaction/dialogs.md) for a complete form and links to the schemas.

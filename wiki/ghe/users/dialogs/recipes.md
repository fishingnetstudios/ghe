# Dialog YAML examples

Choose a layout based on what you want players to do.

| I want players to… | Example |
| --- | --- |
| Read instructions and continue | [Notice](#notice) |
| Review a choice before acting | [Confirmation](#confirmation) |
| Fill in a form and choose what to do next | [Multiple actions](#multiple-actions) |
| Open other registered dialogs | [Dialog list](#dialog-list) |
| Open the links configured on the server | [Server links](#server-links) |

Each example is a complete dialog definition using kebab-case keys. Use the file and enclosing key specified by your plugin. Back up the existing YAML, make the smallest change you need, reload using the plugin's instructions, and reopen the screen. If the reload fails, check the file and property path in the console. See [how to edit a dialog](../dialogs.md) for a first change.

The Warps recipes use the files under `plugins/Warps/dialogs/` on a [test server running a build with Warp Adventure](../../examples/warps.md#try-warp-adventure). Use `/warps reload` after editing. Tags such as `<instructions>` and `<back>` receive text from Warps. For translations, edit the corresponding key in `dialogs/labels.yml` or the player's locale file. Shared labels such as **Back** come from `menus/labels.yml`. Keep the submitted action IDs, input keys and option IDs so Warps can still handle each button.

## Notice

Use a notice when players should read a message and acknowledge it. Warps opens `instructions.yml` when a player selects **Plan a Trip**.

```yaml
type: notice
title: '<gold><plan>'
pause: false
can-close-with-escape: false
timeout-ticks: 1200
body:
  - type: plain_message
    contents: '<instructions>'
    width: 270
button:
  label: '<green><search>'
  action: {type: submit, id: next}
```

- **Change the instructions.** Edit the `instructions` label to translate or revise the message. Adjust the body's `width` to change where the text wraps. The example uses 270 pixels.
- **Keep the continue action.** A notice has one acknowledgement button, configured under `button`. Here, the host expects `next` and opens the filters when the player clicks it. Escape is disabled so it cannot trigger that same action. The form times out after 1,200 server ticks, about a minute at 20 ticks per second.
- **Check in game.** Select **Plan a Trip**, read the notice, then click the search button. You should reach the filters. Pressing Escape on the notice should leave it open.

## Confirmation

Use a confirmation when players need to review a choice before committing. Warps opens `boarding-pass.yml` after the player reviews arrival effects.

```yaml
type: confirmation
title: '<gold><pass>'
pause: false
timeout-ticks: 1200
body:
  - type: item
    item: {material: 'minecraft:compass'}
    width: 36
    height: 36
    description:
      contents: '<gold><warp><newline><gray><location>'
  - type: plain_message
    contents: '<cooldown> · <seconds>s'
  - type: plain_message
    contents: '<sound> · <selected_sound><newline><particle> · <selected_style> (<percent>%)'
    width: 280
yes:
  label: '<green><travel>'
  action: {type: submit, id: depart}
no:
  label: '<back>'
  action: {type: submit, id: back}
```

- **Change the preview.** Edit `item.material` to replace the compass, or change its `width` and `height` to resize the preview. The item description shows the selected warp name and coordinates. The message below it shows the cooldown and effects for this trip.
- **Check both buttons.** `yes` and `no` are required slots. Their labels can say **Teleport** and **Back**. With Escape enabled, pressing it invokes the `no` action, which returns to arrival settings in this example.
- **Check in game.** Review a boarding pass, choose **Back**, and verify your arrival preferences are still selected. Reopen the pass and confirm a safe test destination. Warps only departs after checking the destination, permissions and cooldown.

## Multiple actions

Use `multi_action` when players can take different actions from the same screen. Warps uses `filters.yml` to search by name and optionally limit both actions to the player's world.

```yaml
type: multi_action
title: '<gold><title>'
pause: false
timeout-ticks: 1200
columns: 2
inputs:
  - type: text
    key: query
    label: '<search>'
    max-length: 32
  - type: boolean
    key: local
    label: '<local>'
actions:
  - label: '<aqua><browse>'
    action: {type: submit, id: browse}
  - label: '<gold><surprise>'
    action: {type: submit, id: surprise}
exit-action:
  label: '<back>'
  action: {type: submit, id: back}
```

- **Change the layout.** Set `columns: 1` to stack the main buttons. The separate `exit-action` remains below them and handles Escape when enabled.
- **Change the controls.** The `text` input limits the query to 32 characters in this example. The `boolean` input is a checkbox. Both buttons submit the same fields with different IDs, so Warps can browse or pick a surprise destination using the same filters.
- **Check in game.** Enter part of an existing warp name and try both buttons. Both should use the filter. Enter a name that matches nothing and check that Warps displays feedback while retaining what you entered.

### Show more input types

After choosing a destination, Warps opens another `multi_action` form from `preferences.yml`. This one combines a sound checkbox, a particle choice, and an intensity slider.

```yaml
type: multi_action
title: '<gold><effects> · <warp>'
pause: false
timeout-ticks: 1200
inputs:
  - type: boolean
    key: sound
    label: '<sound>'
    initial: true
  - type: single_option
    key: style
    label: '<particle>'
    options:
      - {id: default, display: '<original>', initial: true}
      - {id: portal, display: '<portal>'}
      - {id: sparks, display: '<sparks>'}
  - type: number_range
    key: intensity
    label: '<intensity> (%)'
    start: 0
    end: 100
    step: 10
    initial: 100
actions:
  - label: '<aqua><test>'
    action: {type: submit, id: preview}
  - label: '<green><pass>'
    action: {type: submit, id: review}
exit-action:
  label: '<back>'
  action: {type: submit, id: back}
```

The `single_option` input uses `display` as the text players see and `id` as the answer Warps reads. Mark at most one choice with `initial: true`. For the slider, `start` and `end` are the endpoints, `step` sets the size of each increment, and `initial` sets the first value unless the host restores a previous choice. This Warps form expects the range from 0 to 100. Try choosing **Sparks**, setting the intensity to **50%**, and turning sound off. Select **Preview here** and check that the controls return with your settings. Review the boarding pass to check that it shows the same choices.

## Dialog list

Use a dialog list as a directory of pages already registered on the server. Warps opens the Traveler's Guide from `guide.yml`.

```yaml
type: dialog_list
title: '<gold><guide>'
pause: false
columns: 1
body:
  - type: item
    item: {material: 'minecraft:compass'}
    width: 40
    height: 40
  - type: plain_message
    contents: '<instructions>'
    width: 270
  - type: plain_message
    contents: '<yellow><return_hint> <aqua>/warps'
    width: 270
dialogs:
  - 'minecraft:server_links'
exit-action:
  label: '<close>'
```

- **Add an entry.** Append a registered dialog ID beneath `minecraft:server_links`. Use the ID supplied by your plugin or data pack. A file name by itself does not register a dialog. Warps rejects the reload if it cannot resolve an ID. Leave the built-in entry in place because Warps requires it.
- **Change the directory.** Set `columns` to arrange the generated buttons. Use `button-width` if you need to change their width, which defaults to 150 pixels. Minecraft uses the titles provided by the target dialogs for the entry labels.
- **Check in game.** Open **Traveler’s Guide** from the compass and select the server links entry. Minecraft opens the target dialog, and the guide may not reappear when that screen closes. Use `/warps` to return.

## Server links

Use this layout when you want to open the server's links directly. Put the example in a **display-only dialog slot supplied by your host plugin**. In Warps, you can see the built-in version through Traveler’s Guide. Keep `guide.yml` as a `dialog_list` if you use Warps.

```yaml
type: server_links
title: '<gold>Community links</gold>'
pause: false
columns: 1
button-width: 180
body:
  - type: plain_message
    contents: 'Open a link to visit a server resource.'
    width: 220
exit-action:
  label: Close
```

- **Set the links at their source.** This YAML controls the title, explanation, grid and close button. The server supplies the actual links and labels. Add or update them through the server or plugin that manages server links. There is no URL list to fill in on this dialog.
- **Change the presentation.** Increase `button-width` to give longer link labels more room, or set `columns: 2` for a wider grid. The `exit-action` has no submit or cancel action here. It closes the display without a managed reply.
- **Check in game.** Open the screen with a test link configured and verify its label and destination in Minecraft's link confirmation. If there are no link buttons, check that your server is supplying links. The title, body text and close button still give players a way to understand and leave the screen.

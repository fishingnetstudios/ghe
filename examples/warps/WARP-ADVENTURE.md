# Warp Adventure

Run `/warps` and click the compass in the browser or manager. The compass appears on Paper 1.21.7 and later when Ghe supports managed dialogs. On older servers the slot stays empty. The ordinary warp commands, menus and input options remain available.

## Enable the compass in an existing installation

Warps preserves existing files. Compare `plugins/Warps/menus/warps.yml` with the [bundled menu](src/main/resources/menus/warps.yml). New installations already include these changes.

1. Set `adventure-region: true` at the top level.
2. In both `browser` and `manager`, reserve one free slot with the symbol `V`. The bundled bottom row is `"..V.X...."`.
3. Add `V: {region: 'warps:adventure', action: 'warps:adventure'}` under both sets of `components`.
4. Add `target: 'warps:list'` to each previous and next page control. This keeps the controls paging the destinations when there are two regions.
5. Run `/warps reload` as an administrator. Check the console for configuration errors. A rejected reload leaves the last valid settings active.

## Try a trip

**Plan a Trip** opens a notice followed by the search form. Leave the query empty to include all names. **Browse** and **Surprise Me** use the same name and world filters. The bundled file has one warp. **Reroll** appears when at least two match and always picks a different destination.

**Preview here** plays the selected sound and particles for you and restores the form after 30 ticks. It leaves your location and cooldown unchanged. The default particle option respects a warp with no particles. Zero intensity disables particles independently of sound.

Check the destination and effects on the **Boarding pass**. Back preserves your choices. Teleport uses the same permission, world and cooldown checks as ordinary travel. Editing or deleting the reviewed destination invalidates the trip.

## Customize the screens

The [dialog files](src/main/resources/dialogs) control text, item bodies and layout. Keep the action IDs, input types, keys and option IDs intact. [WarpAdventure](src/main/java/example/warps/interaction/dialog/WarpAdventure.java) builds the paginated results and destination preview from existing warps. Edits to the trip never change the saved warp.

Shared controls use `menus/labels.yml`. Warp Adventure ships translations for every Warps locale in `dialogs/labels-<locale>.yml`. Edit these files to customize dialog text. Regional overrides inherit from the language catalog, then from `dialogs/labels.yml`.

**Traveler’s Guide** ends the managed interaction. Its dialog list opens Minecraft’s built-in `minecraft:server_links` screen. The guide includes instructions even if your server offers no links. Append registered dialog IDs to `dialogs` in `guide.yml` to add pages. Use `/warps` to return from Minecraft’s registry screens.

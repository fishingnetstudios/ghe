# Warps developer example

Warps is an example Paper plugin for developers learning to integrate Ghe. It turns configured destinations into a searchable teleport menu. Compare the two builds on a test server or [read the example](https://github.com/fishingnetstudios/ghe/tree/main/examples/warps) without installing it. Other host plugins do not depend on Warps.

Both builds use the same commands and data folder. Install only one Warps build at a time.

## Try both modes

1. [Download the release](https://github.com/fishingnetstudios/ghe/releases). For embedded mode, install only `warps-<version>-all.jar`. For standalone, use `warps-<version>-standalone.jar` with `ghe-<version>-plugin.jar`.
2. Start a test server so Warps creates its files. In `plugins/Warps/warps.yml`, set `warps.spawn.destination` to a safe location in your world. Use an account with the `warps.reload` permission to run `/warps reload`.
3. Run `/warps`, select **spawn** and preview its effects. Choose **Back** to check that your search and page are preserved. If you choose **Teleport**, the same cooldown applies as when you run `/warps spawn`.
4. To switch modes, stop Paper, back up the folder, replace the Warps JAR and [check dependencies](../getting-started/install.md). Restart and repeat the same commands.

## Follow one change

In `warps.yml`, replace the `icon` block inside `warps.spawn` with this fragment, matching the existing indentation.

```yaml
icon:
  material: minecraft:compass
  lore:
    - '<gold>Travel to <warp></gold>'
    - '<gray>Return to spawn</gray>'
```

Run `/warps reload`, reopen the menu and hover over the compass. You should see `spawn` as the item name and **Travel to spawn** in gold below it. Warps applies the destination name after rendering the icon, which is why the name in the list stays the same when you edit the lore.

A successful reload closes the old menu sessions. If validation fails, the previous configuration stays active. For other changes, see the [item recipes](../users/items.md) and the [generated field reference](https://fishingnetstudios.github.io/ghe/).

## Create a destination

1. With the `warps.create` permission, open `/warps`, choose **Create** and enter a destination name.
2. Choose a material for the icon or deposit an item and click **Use item**. Warps copies the item's appearance and returns the item when you leave the picker.
3. Right-click a sound or particle to preview it. When you find one you like, left-click to select it.
4. Review the location before saving. If you want players to arrive where you're standing, choose **Set destination here**. Then confirm with **Save**.

If you also edit `warps.yml` by hand, reload those changes before saving in game. An in-game save rewrites the file and can change its formatting. For a given destination, the last successful save wins. Warps checks `warps.edit` and `warps.delete` separately, so you can let someone update a destination without letting them delete it.

## Try Warp Adventure

Use the [source build](#build-from-source) and the Paper 26.3 test task to try this workflow. Open `/warps` and choose the compass in either the browser or the manager. The compass appears starting with Paper 1.21.7 when Ghe supports managed dialogs. If you're reusing an existing Warps folder, apply the [compass changes to both menu layouts](https://github.com/fishingnetstudios/ghe/blob/main/examples/warps/WARP-ADVENTURE.md#enable-the-compass-in-an-existing-installation).

1. Choose **Plan a Trip**, read the notice, and filter by destination name or current world. **Browse** shows matching warps in pages. **Surprise Me** picks one of those same matches. Add another matching warp to try **Reroll**, which picks a different destination.
2. Check the destination's icon and coordinates. Open **Arrival effects** to choose the sound, particle style and intensity for this trip. **Preview here** plays the effects at your current location, leaves your cooldown unchanged, and reopens the controls with your choices.
3. Review the **Boarding pass** and confirm to teleport. **Back** returns to your arrival settings. Warps checks the reviewed destination and permission again before using the normal travel and cooldown checks.
4. Open the compass again and select **Traveler’s Guide**. This opens a native dialog list with Minecraft's Server Links page. Use `/warps` to return from this branch.

The [Warps dialog resources](https://github.com/fishingnetstudios/ghe/tree/main/examples/warps/src/main/resources/dialogs) define the landing screen, notice, filters, effects, boarding pass, and guide. Warps copies their `labels.yml` and localized catalogs under `plugins/Warps/dialogs/`. For example, a Vietnamese client uses `labels-vi.yml` with any `labels-vi-VN.yml` overrides. Shared menu labels still come from `menus/labels.yml`.

[WarpAdventure](https://github.com/fishingnetstudios/ghe/blob/main/examples/warps/src/main/java/example/warps/interaction/dialog/WarpAdventure.java) builds the results and destination preview from existing warps. Follow the [server-owner recipe](../users/dialogs.md) to edit a message or the [developer guide](../developers/interaction/dialogs.md) to build a form in your own plugin.

## Trace the implementation

| Player action | Host files and code |
| --- | --- |
| Open or search the list | `menus/warps.yml` and `menus/labels.yml` feed [WarpMenus](https://github.com/fishingnetstudios/ghe/blob/main/examples/warps/src/main/java/example/warps/interaction/menu/WarpMenus.java). |
| Choose an icon or effect | [Pickers](https://github.com/fishingnetstudios/ghe/blob/main/examples/warps/src/main/java/example/warps/interaction/picker/Pickers.java) handles paging and deposits. `settings.yml` supplies defaults. |
| Confirm a draft | [WarpEditor](https://github.com/fishingnetstudios/ghe/blob/main/examples/warps/src/main/java/example/warps/interaction/editor/WarpEditor.java) collects child results. [WarpData](https://github.com/fishingnetstudios/ghe/blob/main/examples/warps/src/main/java/example/warps/storage/WarpData.java) stages the save. |
| Receive a message | `messages.yml` and `messages-vi.yml` demonstrate [locale overlays](../developers/translations.md). |

## Build from source

Configure [package credentials](../developers/setup.md). From the Ghe root run these commands with the Gradle wrapper. Use `.\gradlew.bat` on Windows.

```sh
./gradlew pluginJar publishAllPublicationsToLocalTestRepository
./gradlew -p examples/warps shadowJar standaloneJar
```

Look in `build/libs` for the standalone Ghe plugin and in `examples/warps/build/libs` for the two Warps builds.

To try the embedded build on Paper 1.21.4, run `./gradlew -p examples/warps runServer`. For Paper 26.3, use JDK 25 and run `./gradlew -p examples/warps runPaper26`.

Once you've explored the example, [follow the Warps export](../configdoc/export.md) to generate a configuration reference for your own plugin.

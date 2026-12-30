# Warps developer example

Warps is an example Paper plugin for developers learning to integrate Ghe. It turns configured destinations into a searchable teleport menu. Compare the two builds on a test server or [read the example](https://github.com/fishingnetstudios/ghe/tree/main/examples/warps) without installing it. Other host plugins do not depend on Warps.

Both builds use the same commands and data folder. Install only one Warps build at a time.

## Try both modes

1. [Download the release](https://github.com/fishingnetstudios/ghe/releases). For embedded mode, install only `warps-<version>-all.jar`. For standalone, use `warps-<version>-standalone.jar` with `ghe-<version>-plugin.jar`.
2. Start a test server. Set `warps.spawn.destination` in `plugins/Warps/warps.yml` to a safe location in your world. Run `/warps reload` with `warps.reload`.
3. Run `/warps`, select spawn and preview its effects. Back preserves the search and page. Teleport uses the same cooldown as `/warps spawn`.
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

Reload and reopen the menu. Hover over the compass. The list uses `spawn` as its name and shows **Travel to spawn** in gold underneath. Warps sets the list name after rendering the configured item. A successful reload closes old sessions. If validation fails, the previous snapshot stays active. See [item recipes](../users/items.md) and the [generated field reference](https://fishingnetstudios.github.io/ghe/).

## Create a destination

With `warps.create`, choose **Create**, enter a name and select a material or deposit an item. **Use item** copies its appearance. The deposit is returned when you leave. Preview a sound or particle with right-click and select with left-click. Review the location, use **Set destination here** if necessary and confirm **Save**.

Reload manual file changes before saving in game. Saves rewrite `warps.yml` and can change formatting. The last successful save wins for the edited entry. Editing and deleting check `warps.edit` and `warps.delete` separately.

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

Find the provider under `build/libs` and the two hosts under `examples/warps/build/libs`. For embedded development, run `./gradlew -p examples/warps runServer` for Paper 1.21.4 or `./gradlew -p examples/warps runPaper26` for Paper 26.3 with JDK 25. To document your own host, [follow the Warps export](../configdoc/export.md).

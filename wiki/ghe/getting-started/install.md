# Check whether you need Ghe

If your plugin already works, [edit its settings](../users/configure.md). For a new installation, check the plugin's download page for **embedded** or **standalone**. The plugin you chose is the host.

| What the host says | What to install in `plugins/` |
| --- | --- |
| Embedded or bundled | Just the host plugin. Ghe is included. |
| Standalone or requires Ghe | The host plugin and one compatible `ghe-<version>-plugin.jar` from [Ghe releases](https://github.com/fishingnetstudios/ghe/releases). |

If the host doesn't specify a mode, check its required dependencies before downloading anything extra. On the Ghe release page, only the file ending in `-plugin.jar` supplies shared Ghe. Skip the example plugins and developer artifacts.

## Install or update

1. Check [Paper's Java requirements](https://docs.papermc.io/paper/getting-started/) and the host's minimum version. Ghe supports Paper 1.21.4 and later. Use Java 21 for Paper 1.21.4 and Java 25 for Paper 26.1 and later.
2. Stop the server and back up the host's data folder. Replace the old host JAR with the build you chose. If several plugins require standalone Ghe, check that one version works for all of them.
3. Start Paper and check the console for missing dependencies. Try the host's command or open its menu.

An embedded plugin can run on a server with shared Ghe installed for other plugins. Its own copy stays embedded.

Next, [find the host's configuration file](../users/configure.md). For server setup and plugin loading, see the [Paper documentation](https://docs.papermc.io/paper/).

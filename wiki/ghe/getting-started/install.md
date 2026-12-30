# Check whether you need Ghe

The plugin you want to use is called the **host**. Some hosts include Ghe in their download, while others share a copy installed on the server. Check the host's download page to find out which build you have. If the plugin is already running, you can go straight to [editing its settings](../users/configure.md).

| What the host says | What to install in `plugins/` |
| --- | --- |
| Embedded or bundled | Just the host plugin. Ghe is included. |
| Standalone or requires Ghe | The host plugin and one compatible `ghe-<version>-plugin.jar` from [Ghe releases](https://github.com/fishingnetstudios/ghe/releases). |

If the download page doesn't mention either mode, look for Ghe in the host's list of required dependencies. If it's listed, choose the file ending in `-plugin.jar` on the Ghe release page. The other downloads are examples and libraries for developers.

## Install or update

1. Check [Paper's Java requirements](https://docs.papermc.io/paper/getting-started/) and the host's minimum version. Ghe supports Paper 1.21.4 and later. Use Java 21 for Paper 1.21.4 and Java 25 for Paper 26.1 and later.
2. Stop the server and back up the host's data folder. Put the JARs from the table in `plugins/`, replacing any older builds. If several plugins share Ghe, choose a single version that meets all their requirements.
3. Start Paper and check the console for missing dependencies. Try the host's command or open its menu.

An embedded plugin can run on a server with shared Ghe installed for other plugins. Its own copy stays embedded.

Next, [find the host's configuration file](../users/configure.md). For server setup and plugin loading, see the [Paper documentation](https://docs.papermc.io/paper/).

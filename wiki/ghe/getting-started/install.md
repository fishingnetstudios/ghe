# Install Ghe and a host

Start with the host's download instructions. Its build determines whether you need Ghe in your server's `plugins/` folder.

## Check your server

Ghe targets Paper 1.21.4 and later. Use Java 21 for Paper 1.21.4 and Java 25 for Paper 26.1 and later. Check [Paper's Java requirements](https://docs.papermc.io/paper/getting-started/) and the host's minimum version. Individual item features may require newer Paper versions.

## Choose one build of each host

| Mode | What to put in `plugins/` | Warps example |
| --- | --- | --- |
| Embedded | The host includes its own copy of Ghe. | `warps-<version>-all.jar` |
| Standalone | Install the shared Ghe plugin once, plus each host that requires it. | `ghe-<version>-plugin.jar` and `warps-<version>-standalone.jar` |

1. Stop Paper and back up the host's data folder.
2. For Warps, download the files from the [same release](https://github.com/fishingnetstudios/ghe/releases). Replace any previous Warps JAR. Both variants use the same name and data folder.
3. Start Paper. Check the console for missing dependencies, then try [`/warps`](../examples/warps.md).

An embedded host can run alongside other hosts that use shared Ghe. Installing the shared plugin won't switch an embedded host to standalone mode. The [library package](https://github.com/orgs/fishingnetstudios/packages?repo_name=ghe) is for developers.

Edit the host's files to [customize a feature](../users/configure.md).

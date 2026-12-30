# Generate ConfigDoc from Java

Export the same schemas your plugin loads. One `configdoc.json` can power a [static reference](site.md) for people and a [read-only MCP server](mcp.md) for assistants.

**Compiled classes or JAR → ConfigDoc CLI → configdoc.json → site and MCP**

## Reproduce the Warps export

[Warps](../examples/warps.md) is Ghe's example teleport plugin for developers. Use its compiled classes to try the export without running a server.

Use Java 21 or a newer JDK that can load the compiled classes. Download the standalone [ConfigDoc CLI 2.0.1 JAR](https://github.com/fishingnetstudios/config/releases) and configure [package access](../developers/setup.md). From the [Ghe checkout](https://github.com/fishingnetstudios/ghe), run these commands. Replace the JAR path with your download. On Windows use `.\gradlew.bat`.

```sh
./gradlew publishAllPublicationsToLocalTestRepository
./gradlew -p examples/warps configDocClasspath
cd examples/warps-configdoc
java -jar /path/to/config-configdoc-cli-2.0.1.jar --config configdoc.export.json
```

Check `configdoc.json` for the four roots `Settings`, `Messages`, `Defaults` and `Screens`. Search for `cooldown-seconds` to verify the naming policy.

## Export your own plugin

Create `configdoc.export.json` in your build root. This example assumes your JAR contains the original host classes and your build writes a dependency classpath file.

```json
{
  "configVersion": "1.0",
  "classpath": {
    "inputs": ["build/libs/host.jar"],
    "dependencies": [{"classpathFile": "build/configdoc/classpath.txt"}]
  },
  "factory": {
    "class": "example.host.HostConfig",
    "method": "createFactory"
  },
  "discovery": {"roots": ["example.host.Settings"]},
  "output": {"file": "configdoc.json", "pretty": false}
}
```

1. Replace the input with your JAR or `build/classes/java/main`. Prefer classes before relocation. Include compile-only dependencies such as Paper in the classpath file. Use the platform path separator, `;` on Windows and `:` on Unix. Paths resolve relative to the request file.
2. Point the factory at a static no-argument method returning the host's `ConfigFactory`. Register the same adapters, names and shapes without starting Paper. Use trusted build artifacts because the CLI executes this method.
3. List fully qualified root classes. Describe fields with `@Describe`. Run the CLI command above from the request directory.
4. Review the export for private names, examples and validation messages. Regenerate after model changes. Build and redeploy each consumer from the same revision.

Compare the [Warps request](https://github.com/fishingnetstudios/ghe/blob/main/examples/warps-configdoc/configdoc.export.json) and [classpath task](https://github.com/fishingnetstudios/ghe/blob/main/examples/warps/build.gradle.kts).

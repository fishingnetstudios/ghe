# Generate ConfigDoc from Java

ConfigDoc reads the Java models your plugin uses and records their settings in `configdoc.json`. You can use the same file to build a [searchable reference](site.md) for server owners and a [read-only MCP server](mcp.md) for assistants.

The CLI needs two things to interpret those models correctly. It loads the classes from your build and calls your plugin's Config factory to learn how Java fields map to configuration keys.

## Reproduce the Warps export

[Warps](../examples/warps.md) is Ghe's example teleport plugin for developers. Use its compiled classes to try the export without running a server.

Use Java 21 or a newer JDK that can load the compiled classes. Download the standalone [ConfigDoc CLI 2.0.1 JAR](https://github.com/fishingnetstudios/config/releases) and [give the build access to the packages](../developers/setup.md).

Start in the root of the [Ghe checkout](https://github.com/fishingnetstudios/ghe). The first Gradle task makes Ghe available to the independent Warps build. The second compiles Warps and records the dependencies the CLI needs. On Windows, use `.\gradlew.bat` for both commands. In the final command, substitute the path to the JAR you downloaded.

```sh
./gradlew publishAllPublicationsToLocalTestRepository
./gradlew -p examples/warps configDocClasspath
cd examples/warps-configdoc
java -jar /path/to/config-configdoc-cli-2.0.1.jar --config configdoc.export.json
```

Open the generated `configdoc.json` and look for four root models called `Settings`, `Messages`, `Defaults` and `Screens`. Search for `cooldown-seconds`. Seeing the YAML spelling here confirms that the export uses the same naming policy as Warps.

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

1. Set `inputs` to your JAR or to `build/classes/java/main`. Prefer the compiled classes before relocation so the names match your source. The CLI also needs dependencies such as Paper that are present at compile time but absent from your JAR. List their paths in the classpath file, separated by `;` on Windows or `:` on Unix. Relative paths in the request start in the directory containing `configdoc.export.json`.
2. Set `factory.class` and `factory.method` to a static method that takes no arguments and returns the plugin's `ConfigFactory`. It should register the same adapters, naming policy and shapes as the plugin without starting Paper. The CLI executes this method, so use only trusted build artifacts.
3. In `discovery.roots`, list the fully qualified Java class for each configuration you want readers to find. Add `@Describe` to the fields to explain their purpose. Run the `java -jar` command above from the directory containing your request file.
4. Before publishing, review the exported names, examples and validation messages for private details. When the models change, regenerate the JSON and rebuild both the site and the MCP server from that revision so they agree.

Compare the [Warps request](https://github.com/fishingnetstudios/ghe/blob/main/examples/warps-configdoc/configdoc.export.json) and [classpath task](https://github.com/fishingnetstudios/ghe/blob/main/examples/warps/build.gradle.kts).

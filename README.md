# Ghe

![Ghe banner with a voxel duck giving a thumbs-up at the bow while a shark follows the boat](assets/ghe-banner.png)

Ghe is a library for building Paper plugins with AI coding agents.

> The name *ghe* comes from the Vietnamese word for a boat commonly used on the rivers of the Mekong Delta.

Ghe provides typed YAML configuration, translations, inventory menus and text prompts. Your plugin owns the entry point and lifecycle. [Try Warps](#download-warps) to see these features in a working plugin.

## Add Ghe to a Paper plugin

Target Java 21 and Paper 1.21.4 or later. [Use the standalone Ghe plugin](docs/usage.md#use-standalone-ghe) to share one installation across hosts. To embed a private copy, bundle Ghe and its resolved dependencies in your plugin JAR with [Gradle Shadow](docs/usage.md#gradle-hosts) or [Maven Shade](docs/usage.md#shade-the-host-jar). Leave Paper, Adventure and Guava on the server.

Choose a Ghe version from [GitHub Packages](https://github.com/fishingnetstudios/ghe/packages/) and use it in the Gradle or Maven example below. The examples use `0.1.1-SNAPSHOT`.

Use a GitHub personal access token (classic) with `read:packages` and access to Ghe. Keep credentials out of source control.

### Gradle

Add the Ghe repository and dependency to your plugin's `build.gradle.kts`. Keep your existing Paper repository and `compileOnly` dependency.

```kotlin
repositories {
    maven("https://maven.pkg.github.com/fishingnetstudios/ghe") {
        name = "GitHubPackages"
        content { includeGroup("io.github.fishingnetstudios.ghe") }
        credentials {
            username = providers.gradleProperty("gpr.user")
                .orElse(providers.environmentVariable("GITHUB_ACTOR")).orNull
            password = providers.gradleProperty("gpr.key")
                .orElse(providers.environmentVariable("GITHUB_TOKEN")).orNull
        }
    }
}

dependencies {
    implementation("io.github.fishingnetstudios.ghe:ghe:0.1.1-SNAPSHOT")
}
```

Set `GITHUB_ACTOR` and `GITHUB_TOKEN` in your environment or add these lines to `~/.gradle/gradle.properties`.

```properties
gpr.user=YOUR_GITHUB_USERNAME
gpr.key=YOUR_GITHUB_TOKEN
```

### Maven

Merge these entries into your plugin's `pom.xml`. Keep the Paper API dependency in `provided` scope.

```xml
<repositories>
    <repository>
        <id>github-ghe</id>
        <url>https://maven.pkg.github.com/fishingnetstudios/ghe</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>io.github.fishingnetstudios.ghe</groupId>
        <artifactId>ghe</artifactId>
        <version>0.1.1-SNAPSHOT</version>
    </dependency>
</dependencies>
```

Set `GITHUB_ACTOR` to your GitHub username and `GITHUB_TOKEN` to your token. Add the matching server ID to `~/.m2/settings.xml`.

```xml
<settings>
    <servers>
        <server>
            <id>github-ghe</id>
            <username>${env.GITHUB_ACTOR}</username>
            <password>${env.GITHUB_TOKEN}</password>
        </server>
    </servers>
</settings>
```

## Download Warps

Choose one Warps variant from the [same GitHub release](https://github.com/fishingnetstudios/ghe/releases). Place the listed files in `plugins/` and restart Paper.

| Mode | Files to install |
| --- | --- |
| Embedded | `warps-<version>-all.jar` |
| Standalone | `ghe-<version>-plugin.jar` and `warps-<version>-standalone.jar` |

Both variants use the plugin name Warps and the same data folder. Remove the previous Warps JAR when switching modes. Run `/warps` in game to browse destinations.

## Sponsoring

| Join Us  | Join Us  |
|---|---|
| [![Alt text](./assets/discord-banner.png)](https://discord.gg/HRAEKapRwx)  | [![Alt text](./assets/b2l-banner.png)](https://buildtolaunch.org/join/6e18cb334baa1a40?k=referral)  |

[![Alt text](./assets/freaksmc-banner.png)](https://freaksmc.com/?ref=BANHMI)
_(I earn a commission if you buy through this link)_

## Contributing

See the [contributing guide](CONTRIBUTING.md) for local builds, testing and pull requests.

## License

Ghe is licensed under the [GNU General Public License v3.0](LICENSE).

![](./assets/studio-banner.png)

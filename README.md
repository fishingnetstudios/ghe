# Ghe

![Ghe banner with a voxel duck giving a thumbs-up at the bow while a shark follows the boat](assets/ghe-banner.png)

Ghe is a Java library that speeds up Paper plugin development. It provides typed YAML configuration, translations, inventory menus, and text prompts.

The [Ghe Wiki](https://fishingnetstudios.gitbook.io/ghe) walks you through these features with examples you can follow on your own or with an AI coding agent. To see them in game, [install Warps](#download-warps) and run `/warps` to browse the configured destinations.

> The name *ghe* comes from the Vietnamese word for a boat commonly used on the rivers of the Mekong Delta.

## Add Ghe to a Paper plugin

Ghe targets Java 21 and Paper 1.21.4 or later. Before you edit your build, decide how server owners will install your plugin.

- **To distribute a single JAR**, follow the Gradle or Maven example below to add Ghe to your project. Then bundle Ghe and its dependencies with [Gradle Shadow](docs/usage.md#gradle-hosts) or [Maven Shade](docs/usage.md#shade-the-host-jar). Paper already provides Adventure and Guava, so leave those libraries and the Paper API out of your JAR.
- **To share Ghe across plugins**, follow the [standalone setup](docs/usage.md#use-standalone-ghe). Server owners install Ghe alongside your plugin. Compile against that release with Gradle’s `compileOnly` or Maven’s `provided` scope and declare Ghe as a required plugin dependency so Paper loads it first.

Both examples use `0.1.2-SNAPSHOT`. If you choose another version from [GitHub Packages](https://github.com/fishingnetstudios/ghe/packages/), replace the version in your dependency declaration. To download Ghe, use a GitHub personal access token (classic) with `read:packages` and access to Ghe. Keep the token out of source control.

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
    implementation("io.github.fishingnetstudios.ghe:ghe:0.1.2-SNAPSHOT")
}
```

Gradle checks your user properties first. Add your GitHub username and token to `~/.gradle/gradle.properties` as shown below, or set `GITHUB_ACTOR` and `GITHUB_TOKEN` in your environment if you leave those properties unset.

```properties
gpr.user=YOUR_GITHUB_USERNAME
gpr.key=YOUR_GITHUB_TOKEN
```

Run `./gradlew dependencies --configuration compileClasspath` from your plugin project. Look for `io.github.fishingnetstudios.ghe:ghe` with the version you chose. If it appears with `FAILED`, check your credentials and the published version before configuring Shadow.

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
        <version>0.1.2-SNAPSHOT</version>
    </dependency>
</dependencies>
```

Set `GITHUB_ACTOR` to your GitHub username and `GITHUB_TOKEN` to your token. Merge the server entry below into `~/.m2/settings.xml`. Maven uses the matching `github-ghe` IDs to find the credentials for this repository.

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

Run `mvn dependency:tree` from the directory containing your plugin’s `pom.xml`. Check that the tree lists `io.github.fishingnetstudios.ghe:ghe` at the version you chose before configuring Maven Shade.

## Download Warps

To try Warps on a test server, choose one row below and download all the files in that row from the [same GitHub release](https://github.com/fishingnetstudios/ghe/releases). Both variants use the plugin name Warps and the same data folder, so remove the previous Warps JAR if you switch modes.

| Mode | Files to install |
| --- | --- |
| Embedded | `warps-<version>-all.jar` |
| Standalone | `ghe-<version>-plugin.jar` and `warps-<version>-standalone.jar` |

Place the files in `plugins/` and restart Paper. Run `/warps` in game to see the destinations from `plugins/Warps/warps.yml`.

To try a reload, edit `warps.spawn.destination` in that file. Set the world and coordinates to a safe spot in your test world, save the file, and run `/warps reload`. If the reload succeeds, run `/warps spawn` to check that you arrive at the new location.

If the reload fails, Warps keeps the previous settings active. Check the console for the YAML path, correct the value, and run `/warps reload` again.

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

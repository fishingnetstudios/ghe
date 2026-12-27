# Ghe

![Ghe banner with a voxel duck giving a thumbs-up at the bow while a shark follows the boat](assets/ghe-banner.png)

Ghe is a library for building Paper plugins with AI coding agents.

> The name *ghe* comes from the Vietnamese word for a boat commonly used on the rivers of the Mekong Delta.

Ghe provides typed YAML configuration, translations, inventory menus and text prompts. Your plugin owns the entry point and lifecycle. [Try Warps](#build-and-run-warps) to see these features in a working plugin.

## Add Ghe to a Paper plugin

Target Java 21 and Paper 1.21.4 or later. Bundle Ghe and its resolved dependencies in your plugin JAR with [Gradle Shadow](docs/usage.md#gradle-hosts) or [Maven Shade](docs/usage.md#shade-the-host-jar). Leave Paper, Adventure and Guava on the server.

Use a published Ghe version from [GitHub Packages](https://github.com/fishingnetstudios/ghe/packages) in place of `0.1.0-SNAPSHOT` below, or [build from source](#build-and-run-warps). The installable Warps example plugin is a separate download under [GitHub Releases](https://github.com/fishingnetstudios/ghe/releases).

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
    implementation("io.github.fishingnetstudios.ghe:ghe:0.1.0-SNAPSHOT")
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
        <version>0.1.0-SNAPSHOT</version>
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

## Build and test Ghe

Run the Gradle Wrapper from the repository root. On Windows PowerShell, replace `./gradlew` with `.\gradlew.bat`. Use JDK 25 to build both projects and run either test server. Both builds target Java 21.

| Task | Command |
| --- | --- |
| Build Ghe and run checks | `./gradlew build` |
| Run tests and generate coverage | `./gradlew test` |
| Check formatting | `./gradlew spotlessCheck` |
| Apply formatting | `./gradlew spotlessApply` |
| Rebuild from scratch | `./gradlew clean build` |
| Install Ghe in Maven Local for another plugin | `./gradlew publishToMavenLocal` |

## Build and run Warps

[Warps](examples/warps) is an independent Gradle build. Publish Ghe to `build/repo` before the first run and after changing Ghe or cleaning the root build. This local step does not upload anything to GitHub.

```sh
./gradlew publishAllPublicationsToLocalTestRepository
./gradlew -p examples/warps build shadowJar
```

The installable plugin is `examples/warps/build/libs/warps-0.1.0-SNAPSHOT-all.jar`. To run just the example tests, use `./gradlew -p examples/warps test`.

### Publish a release

Push a tag matching `v` followed by the value in [VERSION](VERSION). For example, `v0.1.0-SNAPSHOT` publishes Ghe `0.1.0-SNAPSHOT` to GitHub Packages and attaches `warps-0.1.0-SNAPSHOT-all.jar` to a GitHub prerelease. Release candidates such as `v0.1.0-rc.1` also create prereleases. Use an unqualified tag such as `v0.1.0` for a stable release.

CI tests both builds before publishing. If only the release job fails, rerun the failed job to reuse the existing package and plugin build.

For a quick in-game test, pick one server. Each task builds and loads the shaded Warps JAR automatically.

| Paper | Command | Server directory |
| --- | --- | --- |
| 1.21.4 | `./gradlew -p examples/warps runServer` | `examples/warps/run-1.21.4/` |
| 26.3 build 277 | `./gradlew -p examples/warps runPaper26` | `examples/warps/run-26.3/` |

1. On first launch, review the Minecraft EULA linked in the server's `eula.txt`. If you agree, set `eula=true` and rerun the command.
2. Connect with the matching Minecraft client to `localhost` using the port in `server.properties`.
3. Open `/warps` to browse destinations. As an operator, create a warp, run `/warps reload` and check that the new destination persists.
4. Enter `stop` in the server console before switching versions.

See the [host guide](docs/usage.md#check-the-exact-compatibility-targets) for exact JDK 21 and 25 checks, or explore the [design and API references](DESIGN.md).

## Contributing

See the [contributing guide](CONTRIBUTING.md) for reporting issues, submitting pull requests, and writing commit messages.

## License

Ghe is licensed under the [GNU General Public License v3.0](LICENSE).

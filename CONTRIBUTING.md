# Contributing to Ghe

## Issues and pull requests

- Before starting a feature or fix, look for an existing issue or open one. Comment if you plan to work on it so others can coordinate with you.
- For a bug report, include steps to reproduce, what you expected, and what happened. Include the Paper and Java versions when relevant.
- Keep pull requests focused. Link the related issue if there is one, explain what changed and why, and describe how you verified the change.
- For code changes, run the relevant checks and add tests for new behavior or bug fixes when appropriate. Update any documentation affected by the change.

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

The installable plugin is `examples/warps/build/libs/warps-0.1.2-SNAPSHOT-all.jar`. To run just the example tests, use `./gradlew -p examples/warps test`.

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

## Continuous integration

[CI](.github/workflows/ci.yml) runs on pull requests, pushes to `main`, pushes of `v*` tags and manual dispatches. It tests Ghe on Java 21, publishes to `build/repo`, builds Warps against that publication and checks the shaded JAR. See the [Warps guide](docs/usage.md#build-and-run-the-warps-example) for local builds and manual Paper runtime checks.

Both builds read Config from GitHub Packages. Maintainers should grant this repository read access under **Manage Actions access** for the Config package and its parent POM if needed. The workflow uses the built-in `GITHUB_TOKEN`.

## Publish a release

Push a tag matching `v` followed by the value in [VERSION](VERSION). For example, `v0.1.2-SNAPSHOT` publishes Ghe `0.1.2-SNAPSHOT` to GitHub Packages and attaches `ghe-0.1.2-SNAPSHOT-plugin.jar`, `warps-0.1.2-SNAPSHOT-all.jar` and `warps-0.1.2-SNAPSHOT-standalone.jar` to a GitHub prerelease. Release candidates such as `v0.1.2-rc.1` also create prereleases. Use an unqualified tag such as `v0.1.2` for a stable release.

CI tests both builds before publishing. If only the release job fails, rerun the failed job to reuse the existing package and plugin build.

## Optional Minecraft client setup

Skip this step for normal Ghe and Warps builds. If you need local Minecraft sources for debugging, the standalone [Fabric Loom](https://docs.fabricmc.net/develop/loom/) build downloads the published Gradle plugin from Fabric Maven. You don't need to clone Loom or install a mod.

Use **JDK 25** to run Loom for either version. Ghe still targets Java 21. You can ask your coding assistant to set up the sources with a prompt like this one.

> Follow AGENTS.md to prepare local Minecraft 1.21.4 client sources and verify that ClientPacketListener.java is searchable.

To set up manually, run the command for your client version from the repository root. On Windows, use `.\gradlew.bat` in place of `./gradlew`.

```sh
./gradlew -p tools/minecraft-client clientSources
./gradlew -p tools/minecraft-client clientSources -PminecraftVersion=26.3
```

The first command prepares 1.21.4 and the second prepares 26.3. The initial download and decompilation can take several minutes. Open `tools/minecraft-client/build/sources/<version>/` in your editor when the build finishes.

Keep game files, generated sources and mappings local. Do not commit, redistribute or paste them into issues or external tools. Follow the [Minecraft EULA](https://www.minecraft.net/en-us/eula) and the mapping terms printed by Loom. To clear the extracted trees, run `./gradlew -p tools/minecraft-client clean`. Gradle's shared caches remain available.

## Commit messages

Use `type(scope): short summary`. The scope is optional. Use it when it helps identify the part of Ghe that changed. Write the summary in the imperative, start with a lowercase letter, and omit the trailing period.

| Type | Use for |
| --- | --- |
| `feat` | New functionality |
| `fix` | Bug fixes |
| `docs` | Documentation changes |
| `refactor` | Code changes that preserve behavior |
| `test` | Adding or updating tests |
| `build` | Build configuration or dependency changes |
| `ci` | Continuous integration changes |
| `chore` | Repository maintenance |

```text
chore: add license and contribution guide
docs(readme): clarify project goals
```

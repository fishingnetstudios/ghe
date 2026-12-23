# Contributing to Ghe

## Issues and pull requests

- Before starting a feature or fix, look for an existing issue or open one. Comment if you plan to work on it so others can coordinate with you.
- For a bug report, include steps to reproduce, what you expected, and what happened. Include the Paper and Java versions when relevant.
- Keep pull requests focused. Link the related issue if there is one, explain what changed and why, and describe how you verified the change.
- For code changes, run the relevant checks and add tests for new behavior or bug fixes when appropriate. Update any documentation affected by the change.

## Continuous integration

[CI](.github/workflows/ci.yml) runs on pull requests, pushes to `main` and manual dispatches. It tests Ghe on Java 21, publishes to the runner's local Maven repository, builds Warps against that publication and checks the shaded JAR. See the [Warps guide](docs/usage.md#build-and-run-the-warps-example) for local builds and manual Paper runtime checks.

Both builds read Config from GitHub Packages. Maintainers should grant this repository read access under **Manage Actions access** for the Config package and its parent POM if needed. The workflow uses the built-in `GITHUB_TOKEN`.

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

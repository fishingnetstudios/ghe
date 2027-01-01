# Ghe coding skills

For writing, updating or reviewing the GitBook wiki under `wiki/`, use [$ghe-wiki](.agents/skills/ghe-wiki/SKILL.md). Read that file directly if the skill is missing from the session catalog.

Read the relevant sections of [DESIGN.md](DESIGN.md) and inspect the nearest implementation, callers and tests. Treat the design as a proposal. Follow established Java conventions and the repository's package structure, naming, formatting, nullability and test patterns. Keep changes in the feature that owns the behavior. Treat local paths below as relative to the Ghe repository root.

## Preserve the embedding contract

- Target Java 21 without preview features and modern Paper plugins starting at 1.21.4. Prefer Paper and Adventure APIs, including component-based text, over legacy Spigot methods. Verify availability at the minimum version.
- Use the Gradle Wrapper and Kotlin DSL. Publish the ordinary Java component through `java-library` and `maven-publish`. Declare Config and JetBrains Annotations as `api` so Maven and Gradle hosts can select a compatible Config version and shade their resolved dependencies. Keep Paper API `compileOnly` and server-provided Adventure and Guava outside the bundle.
- Apply Shadow and `xyz.jpenilla.run-paper` to the independent Warps host. Launch its shaded JAR with separate server directories and Java launchers for each runtime. Keep Ghe on the public Paper API.
- The sole NMS exception is explicit `Dialogs.dismiss` on a dialog-capable server without Adventure `Audience.closeDialog()`. Isolate the clear packet in `interaction.dialog.internal.Dismissal`. Never clear automatically or retry a failed send.
- The host owns the descriptor, bootstrapper, plugin instance and lifecycle. Use only bootstrap-safe APIs during bootstrap. Add explicit registration only for features that own resources. Keep configuration, translations and templates usable without a Ghe entry point, global registry or listener.
- Build the 0.1 foundation first with scaffolding, configuration, i18n and lifecycle hooks. Menu implementation is temporarily deferred for separate design within 0.1. One menu service per host registers listeners once across menus and reloads. Close only owned resources and tolerate repeated close and partial startup.
- Use Config's existing schemas, adapters and validation. Keep persisted identifiers independent of relocated packages. Validate an entire reload before publishing it and retain the last valid snapshot on failure.

## Choose the workspace and compatibility targets

| Purpose | Paper API or server | Java |
| --- | --- | --- |
| Default IDE classpath, Gradle build and public API | `io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT` as `compileOnly` | JDK 21, `--release 21` |
| Minimum runtime check | Paper 1.21.4 | Java 21 |
| Newer API inspection and runtime check | Paper 26.3, reference artifact `26.3.build.277-stable` | Java 25 |

Keep one Paper API version per compilation classpath. Pin the newer reference build and update it deliberately as stable releases advance. Paper 26.1+ requires Java 25 to run. The compiler's `--release` setting constrains Java platform APIs and bytecode, while the Paper dependency determines which Paper symbols compile. See [Paper setup](https://docs.papermc.io/paper/dev/project-setup/) and [Java requirements](https://docs.papermc.io/paper/getting-started/).

### Hybrid compatibility strategy

Compile core against Paper 1.21.4. The internal `:dialog-paper` module compiles against Paper 1.21.7 and core class files, with Java 21 bytecode. Bundle its output in the ordinary library and standalone plugin JARs. Keep newer Paper types inside the adapter. Load it only after checking the Minecraft version, relative to the relocated backend package. Warps still builds independently.

- Prefer direct calls to public APIs shared across the supported range. Check for later removals and signature changes as well as additions. Use [the API diff](docs/paperapi-changelog.md) and [release notes](docs/paper-changelog.md) to find boundaries, then verify exact declarations.
- For an optional newer feature, isolate the capability check and implementation in the owning feature's internal package. Keep newer types out of public signatures, shared class hierarchies, static initialization and eagerly loaded listeners. A version branch alone cannot protect every class-loading path.
- Resolve varying enum constants by name and registry entries by key. For newer public methods, constructors and fields, cache `MethodHandle` instances. Load classes absent from the baseline by binary name with `Class.forName` and initialization disabled. Use `MethodHandles.publicLookup()` with the exact declaring type, member kind and signature, including return type.
- Resolve the complete capability once when the host initializes the owning service. Cache both available handles and expected absence for its lifetime. Keep lookups out of render, click and reload paths. Surface access, linkage and invocation failures with context. Never retry a failed mutation using a fallback.
- Keep Config models version-independent. Use stable scalars, keys and nested Ghe schemas. Keep optional Paper types out of fields, generics, annotations and conversion signatures. Preserve omitted properties separately from explicit values. Check requested capabilities after schema validation and before publishing a snapshot.
- Prefer capability checks for API availability. Use a version check when behavior changes behind the same signature. Compare numeric Minecraft components across both `1.21.x` and `26.x[.patch]` formats, independently of Paper build numbers. Document the boundary and source.
- Define the fallback before adding a feature. Use equivalent baseline behavior where possible. Otherwise report the unsupported feature to the host before mutation or publication and keep unrelated functionality available.

## Choose evidence for Paper decisions

- **Bukkit API Diff** (`$bukkit-api-diff`) — Check indexed versions first. Search exact owners and overloads at 1.21.4, open the reported source and compare public declarations with the target release. For `since`, report the earliest indexed match and coverage gaps. Check inherited members on their declaring type.
- **Paper Safety** (`$paper-safety`) — Apply automatically while writing or refactoring Bukkit or Paper code. Check its contracts and inventory for the exact overload, callback thread, mutation, ownership and returned aliases. Cite the evidence version. Reserve `$paper-safety-review` for a user-invoked code review and `$paper-safety-lookup` for a user-invoked type or member lookup.
- **Paper Search** (`$paper-search`) — When the contract leaves behavior unclear, trace the call from Bukkit through CraftBukkit into Paper or Minecraft internals (NMS). Use the consuming module or requested version consistently. Inspect definitions, implementations and references. Cite the build and source lines. Treat implementation details as version-specific observations. Keep Ghe on public APIs.

When a tool or version is unavailable, check versioned Javadocs, source and the local `references/docs/` checkout. State any remaining uncertainty. Newer documentation alone cannot establish 1.21.4 compatibility.

## Debug Minecraft client behavior

When a Paper event or packet does not explain what a player sees, inspect the affected vanilla client version. Reuse `tools/minecraft-client/build/sources/<version>/` if present. Otherwise run the standalone Loom build from the repository root with JDK 25. Use `.\gradlew.bat` on Windows.

```sh
./gradlew -p tools/minecraft-client clientSources -PminecraftVersion=1.21.4
rg --no-ignore -n 'handleOpenScreen|MenuScreens\.create' tools/minecraft-client/build/sources/1.21.4/net/minecraft/client
```

Replace both occurrences of `1.21.4` with `26.3` for the newer client. Loom uses official Mojang mappings for 1.21.4 and unobfuscated names for 26.3. The generated tree is ignored by Git, so scope `--no-ignore` to the version you need.

For example, trace container opening from `ClientPacketListener.handleOpenScreen` into `MenuScreens.create`. The tree includes shared and server classes. Follow packet definitions under `net/minecraft/network/protocol` and verify which side executes each call. Cite the client version, class, method and local line numbers. Treat decompiled behavior as version-specific evidence and keep Ghe on public Paper APIs.

Keep game files, mappings and generated sources local. Do not commit them or copy them into reports or external tools. Summarize findings in your own words.

## Work with Config 2.x

- Prefer kebab-case in example YAML. The host selects `NamingPolicy.KEBAB_CASE` through `ConfigFactory.Builder#useNamingPolicy`. Config's default preserves Java names. Register Ghe adapters on the host builder and preserve its policy across nested schemas.
- Keep Java fields and validator references in camelCase. Avoid hard-coded YAML paths and casing-only `@Name` annotations. Resolve external names through the active factory's schema for presence checks, unknown settings, serialization and ConfigDoc. Scope cached schemas to that factory. Document defaults, units and examples with `@Describe`.
- Keep property naming separate from scalar conversion. Preserve user-defined map keys, GUI symbols, action IDs and template source. Match Ghe enum names case-insensitively with `Locale.ROOT` and accept either case for hex digits. Require explicit lowercase `namespace:path` identifiers and reject malformed input without rewriting it.
- Build a fresh candidate on every load. Track supplied properties before conversion. Apply documented defaults for omissions and preserve explicit zero, false and empty collections when valid. Reject malformed supplied values at conversion time because Config can skip null assignments for `@Optional` or primitive fields. Use `@Fallback` only to collect unmatched settings.
- Run non-silent field checks, then validate complete models from children to parents, including defaults. Check cross-file references and requested capabilities before activating dependent features or publishing a reload. Resolve live state on its owner.
- Fail early with a stable diagnostic key, named arguments, file, property path, original cause when available and readable English fallback. Report the actual input spelling, including aliases and list indexes. Use the schema's primary name for missing fields. Propagate asynchronous failures to the host so it can localize and log each failure once.

See the [configuration design](docs/v0.1/design.md#typed-yaml-and-paper-models) and [host naming guidance](docs/usage.md#choose-configuration-property-names).

## Keep catalogs and loads host-scoped

- Use independent `Translations<T>` catalogs for Ghe diagnostics and host messages. Support typed Config models and dynamic dictionaries. Separate lookup from `TextTemplate` rendering for plain text and Adventure components. Keep English diagnostics usable before host files load.
- Validate a complete default, then overlay language and specific locale recursively before mapping. Respect the factory's naming policy for typed fields and preserve dictionary keys. Replace lists whole, preserve valid empty values and reject malformed overrides with their source paths. Never write inherited values back to source files.
- Give synchronous operations and asynchronous helpers the same validation guarantees. The host supplies scheduling context. Run asynchronous I/O and detached checks on a worker, then dispatch required Paper checks to their owners. Fail on rejected dispatch. Complete successfully only after all required checks pass. Resolve dynamic state at use time.
- Leave request ordering and publication to the host. Check host activity and request identity atomically with snapshot replacement. A newer request invalidates earlier results even if it fails. Only a successful publication replaces active settings, catalogs and menu definitions together.

See [reusable translations](docs/v0.1/design.md#reusable-translations) and [host publication](docs/usage.md#load-and-publish-a-snapshot).

## Validate inputs and document contracts

- Always validate inputs before mutation, scheduling or publication. Use Paper-bundled `com.google.common.base.Preconditions` for Java guard clauses. Use `checkNotNull` for required references, `checkArgument` for invalid values and `checkState` for invalid lifecycle state. Check ranges, finite coordinates, collection elements and cross-field constraints where applicable. Include actionable context in errors.
- For external configuration, report the file, property path and expected value. Revalidate state that can change between submission and execution.
- Write concise Javadoc for public APIs. Include `@since` with the first Ghe release containing the API, a short realistic usage example for each new workflow, and relevant ownership, mutation, return, failure and cancellation semantics. Use Java 21 `{@snippet ...}` for multiline examples.

## Use Java 21 deliberately

- Write explicit local types. Avoid `var` so readers and coding agents can see types without following call chains.
- Prefer the JDK for general utilities. Use switch expressions, pattern matching for `instanceof` and `switch`, record patterns and records where they clarify control flow or data ownership.
- Use `List.of`, `Set.of`, `Map.of` and `Stream.toList()` when unmodifiable results fit the contract. Use sequenced collections for meaningful first, last or reversed access. Choose mutable copies explicitly when callers need mutation.
- Use text blocks for multiline literals and `isBlank`, `strip`, `lines` and `repeat` for string handling. Prefer `Files.readString` for bounded text files, `java.net.http.HttpClient` for HTTP.

## Schedule by ownership

Assume mutable state and thread confinement until the API contract establishes otherwise. Check inputs, returned views and callback execution separately. Records, final fields and unmodifiable containers can still hold mutable objects. A copied location can still reference a live world.

Keep short work on its owner. Use Paper's schedulers with the host plugin for delayed or asynchronous work. See [Paper scheduling guidance](https://docs.papermc.io/paper/dev/folia-support/) or `references/docs/src/content/docs/paper/dev/api/folia-support.md`.

| Work | Scheduler |
| --- | --- |
| Player or entity state, including viewer updates | `entity.getScheduler()` follows the entity. Handle retirement and rejected scheduling. |
| Blocks or a fixed world position | `server.getRegionScheduler()` for the owning location |
| Global operations independent of any region or entity | `server.getGlobalRegionScheduler()` |
| Blocking I/O or substantial computation on detached data | `server.getAsyncScheduler()` |

- Minimize handoffs. Capture only required immutable values on the owner, such as UUIDs, coordinates and a generation number. Compute on a worker, then dispatch once to the correct owner. Never assume a future's completion thread.
- Keep critical sections small. Avoid locks across I/O, scheduler calls and callbacks. Never block a tick waiting for a future. Serialize or coalesce competing reloads and keep side effects outside retryable work.
- Before applying results, verify host state, identity, world, session and generation as applicable. Discard stale work after reload, disconnect or disable. Handle cancellation, exceptions and cleanup on every exit path. Scheduler choice alone does not establish Folia support.

## Verify the change

After editing Java sources or tests, run `spotlessApply` and ensure `spotlessCheck` passes for each affected build. Ghe and Warps use separate Gradle builds. Run the applicable commands from the repository root and replace `./gradlew` with `.\gradlew.bat` on Windows.

```sh
./gradlew spotlessApply spotlessCheck
./gradlew -p examples/warps spotlessApply spotlessCheck
```

For catalog or loading changes, test partial locales in both representations, invalid overrides, startup without listeners, delayed or failed Paper checks, overlapping reloads and disable during loading. Verify one host report per current failure. For menus, verify a single listener registration across reloads and idempotent close.

For configuration changes, round-trip a nested schema through independent default and kebab-case factories. Check output names and diagnostic paths. Exercise omitted versus malformed values, removal of an override on reload, cross-field failures and locale-independent parsing.

Run relevant checks against Java 21 and the minimum Paper API. For compatibility changes, run the same shaded host JAR on both runtime targets above. Exercise startup, the affected workflow and shutdown. Check both sides of each relevant API boundary, including fallback behavior when the feature is absent. A separate compilation against a newer API can reveal removals but cannot prove the baseline artifact links at runtime.

For lifecycle or concurrency changes, exercise failure, stale completion and mutable aliasing. For packaging changes, inspect the host dependency tree and shaded JAR, then exercise an annotated schema with the host's Config override. Report checks run and any unverified version or threading assumptions.

# Add Ghe to a Paper plugin

Start by deciding what server owners will install. An [embedded or standalone](../getting-started/install.md) build uses the same Ghe API, but the choice determines which libraries belong in your plugin's JAR.

The examples target Java 21 and Paper API `1.21.4-R0.1-SNAPSHOT`. Keep Paper on the compile classpath only. The server already supplies Paper, Adventure and Guava at runtime.

Choose a version available in [Ghe packages](https://github.com/orgs/fishingnetstudios/packages?repo_name=ghe). These examples use `0.1.1-SNAPSHOT`. If the server provides Ghe as a standalone plugin, compile against the version installed there.

[Warps](../examples/warps.md) is Ghe's example teleport plugin for developers. Its two builds demonstrate how to package the same host in either mode. Use Ghe as the dependency in your own project.

## Give the build access

Set `GITHUB_ACTOR` to your GitHub username and `GITHUB_TOKEN` to a classic token with `read:packages` and access to Ghe and Config. Use environment variables or CI secrets. The running server needs neither credential.

## Gradle Kotlin DSL

Merge this embedded example into a Java build. Keep your existing plugin descriptor.

```kotlin
plugins {
    java
    id("com.gradleup.shadow") version "9.4.1"
}

java.toolchain.languageVersion.set(JavaLanguageVersion.of(21))

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    for (repo in listOf("ghe", "config")) {
        maven("https://maven.pkg.github.com/fishingnetstudios/$repo") {
            content { includeGroup("io.github.fishingnetstudios.$repo") }
            credentials {
                username = providers.environmentVariable("GITHUB_ACTOR").orNull
                password = providers.environmentVariable("GITHUB_TOKEN").orNull
            }
        }
    }
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
    implementation("io.github.fishingnetstudios.ghe:ghe:0.1.1-SNAPSHOT")
}

tasks.shadowJar {
    relocate("io.github.fishingnetstudios.ghe", "example.host.lib.ghe")
    relocate("io.github.fishingnetstudios.config", "example.host.lib.config")
    relocate("org.jetbrains.annotations", "example.host.lib.annotations")
}
```

For an **embedded** build, replace `example.host.lib` with a prefix from your plugin's package. Run `./gradlew shadowJar` or `.\gradlew.bat shadowJar` on Windows. Install the shaded JAR that the task produces.

For a **standalone** build, change Ghe's dependency from `implementation` to `compileOnly` and remove the three relocation rules. You can drop Shadow altogether if you have no other libraries to bundle. Then [declare Ghe in the plugin descriptor](#declare-standalone-ghe) so Paper loads it first.

## Maven

Merge these entries into `pom.xml`. The default compile scope for Ghe is for embedded hosts.

```xml
<properties>
  <maven.compiler.release>21</maven.compiler.release>
</properties>
<repositories>
  <repository>
    <id>papermc</id>
    <url>https://repo.papermc.io/repository/maven-public/</url>
  </repository>
  <repository>
    <id>github-ghe</id>
    <url>https://maven.pkg.github.com/fishingnetstudios/ghe</url>
  </repository>
  <repository>
    <id>github-config</id>
    <url>https://maven.pkg.github.com/fishingnetstudios/config</url>
  </repository>
</repositories>
<dependencies>
  <dependency>
    <groupId>io.papermc.paper</groupId>
    <artifactId>paper-api</artifactId>
    <version>1.21.4-R0.1-SNAPSHOT</version>
    <scope>provided</scope>
  </dependency>
  <dependency>
    <groupId>io.github.fishingnetstudios.ghe</groupId>
    <artifactId>ghe</artifactId>
    <version>0.1.1-SNAPSHOT</version>
  </dependency>
</dependencies>
```

Maven looks up credentials by repository ID. Add two copies of the following `server` entry inside `servers` in `~/.m2/settings.xml`. Use `github-ghe` for one ID and `github-config` for the other so Maven can download both packages.

```xml
<server>
  <id>github-ghe</id>
  <username>${env.GITHUB_ACTOR}</username>
  <password>${env.GITHUB_TOKEN}</password>
</server>
```

For **embedded**, add this under `build/plugins` and run `mvn package`. Adjust the relocation prefix.

```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-shade-plugin</artifactId>
  <version>3.6.1</version>
  <executions>
    <execution>
      <phase>package</phase>
      <goals><goal>shade</goal></goals>
      <configuration>
        <relocations>
          <relocation>
            <pattern>io.github.fishingnetstudios.ghe</pattern>
            <shadedPattern>example.host.lib.ghe</shadedPattern>
          </relocation>
          <relocation>
            <pattern>io.github.fishingnetstudios.config</pattern>
            <shadedPattern>example.host.lib.config</shadedPattern>
          </relocation>
          <relocation>
            <pattern>org.jetbrains.annotations</pattern>
            <shadedPattern>example.host.lib.annotations</shadedPattern>
          </relocation>
        </relocations>
      </configuration>
    </execution>
  </executions>
</plugin>
```

For **standalone**, add `<scope>provided</scope>` to Ghe and leave Ghe and Config out of Shade.

## Declare standalone Ghe

Merge this into the host's `paper-plugin.yml` only for standalone builds. For `plugin.yml` use `depend: [Ghe]`.

```yaml
dependencies:
  server:
    Ghe:
      load: BEFORE
      required: true
      join-classpath: true
```

Wait until the plugin is enabled before calling the shared API. Use the Config classes provided by the shared installation so that your host and Ghe agree on the types passed between them.

## Verify the artifact

Run `jar tf your-plugin.jar` on the file you plan to distribute. In an embedded build, look under your relocation prefix for Ghe, Config and JetBrains annotations. In a standalone build, check that no private copy of Ghe or Config slipped into the JAR. In both modes, leave Paper, Adventure and Guava to the server.

An embedded host can select a compatible `io.github.fishingnetstudios.config:config-core` via a Gradle dependency constraint or Maven `dependencyManagement`. Check the selection with `./gradlew dependencyInsight --dependency config-core --configuration runtimeClasspath` or `mvn dependency:tree`. Load an annotated schema on the server before shipping.

Next, [connect your lifecycle](lifecycle.md) or [ask a coding agent to check the integration](ai.md).

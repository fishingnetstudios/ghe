import xyz.jpenilla.runpaper.task.RunServer

plugins {
    java
    pmd
    jacoco
    id("com.diffplug.spotless") version "8.12.0"
    id("com.gradleup.shadow") version "9.4.1"
    id("xyz.jpenilla.run-paper") version "3.1.0"
}

group = "example.warps"
version = file("../../VERSION").readText().trim()

repositories {
    mavenCentral()
    maven("../../build/repo") { content { includeGroup("io.github.fishingnetstudios.ghe") } }
    maven("https://repo.papermc.io/repository/maven-public/") {
        content {
            includeGroup("io.papermc.paper")
            includeGroup("com.mojang")
            includeGroup("net.md-5")
        }
    }
    mavenLocal { content { includeGroup("io.github.fishingnetstudios.config") } }
    maven("https://maven.pkg.github.com/fishingnetstudios/config") {
        content { includeGroup("io.github.fishingnetstudios.config") }
        credentials {
            username = providers.gradleProperty("gpr.user").orElse(providers.environmentVariable("GITHUB_ACTOR")).orNull
            password = providers.gradleProperty("gpr.key").orElse(providers.environmentVariable("GITHUB_TOKEN")).orNull
        }
    }
}

val exactJava = providers.gradleProperty("exactJava").isPresent

fun javaFor(minimum: Int): JavaLanguageVersion =
    JavaLanguageVersion.of(if (exactJava) minimum else maxOf(minimum, JavaLanguageVersion.current().asInt()))

java {
    toolchain.languageVersion = javaFor(21)
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 21
    options.encoding = "UTF-8"
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
    implementation("io.github.fishingnetstudios.ghe:ghe:$version")
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
    providers.gradleProperty("configVersion").orNull?.let { selected ->
        implementation("io.github.fishingnetstudios.config:config-core:$selected") {
            version { strictly(selected) }
        }
    }
}

tasks.shadowJar {
    relocate("io.github.fishingnetstudios.ghe", "example.warps.lib.ghe")
    relocate("io.github.fishingnetstudios.config", "example.warps.lib.config")
    relocate("org.jetbrains.annotations", "example.warps.lib.annotations")
}

pmd {
    toolVersion = "7.30.0"
    ruleSets = listOf("category/java/bestpractices.xml")
    isIgnoreFailures = true
}

spotless {
    java {
        googleJavaFormat("2.0.0").style("GOOGLE").reflowLongStrings().formatJavadoc(false)
        formatAnnotations()
    }
}

jacoco {
    toolVersion = "0.8.16"
}

tasks.test {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required.set(true)
    }
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("paper-plugin.yml") {
        expand("version" to project.version, "dependencies" to "")
    }
}

// Reuse the host classes and permissions without shading the provider into the client.
val standaloneJar = tasks.register<Jar>("standaloneJar") {
    archiveClassifier = "standalone"
    from(sourceSets.main.get().output) { exclude("paper-plugin.yml") }
    from("src/main/resources/paper-plugin.yml") {
        inputs.property("version", project.version)
        expand("version" to project.version, "dependencies" to """
            dependencies:
              server:
                Ghe:
                  load: BEFORE
                  required: true
                  join-classpath: true
        """.trimIndent())
    }
}

tasks.assemble { dependsOn(standaloneJar) }

tasks.runServer {
    minecraftVersion("1.21.4")
    javaLauncher = javaToolchains.launcherFor { languageVersion = javaFor(21) }
    runDirectory.set(layout.projectDirectory.dir("run-1.21.4"))
}

tasks.register<RunServer>("runPaper26") {
    group = "run paper"
    description = "Runs the shaded host on the pinned Paper 26.3 build."
    minecraftVersion("26.3")
    build(277)
    pluginJars.from(tasks.shadowJar.flatMap { it.archiveFile })
    javaLauncher = javaToolchains.launcherFor { languageVersion = javaFor(25) }
    runDirectory.set(layout.projectDirectory.dir("run-26.3"))
}

val configDocDependencies = sourceSets.main.get().compileClasspath
val configDocClasspathFile = layout.buildDirectory.file("configdoc/classpath.txt")
tasks.register("configDocClasspath") {
    group = "documentation"
    description = "Compiles Warps and writes the dependency classpath for ConfigDoc CLI."
    dependsOn(tasks.classes)
    inputs.files(configDocDependencies)
    outputs.file(configDocClasspathFile)
    doLast {
        val classpathFile = configDocClasspathFile.get().asFile
        classpathFile.parentFile.mkdirs()
        classpathFile.writeText(configDocDependencies.asPath)
    }
}

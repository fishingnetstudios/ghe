plugins {
    `java-library`
    `maven-publish`
    pmd
    jacoco
    id("com.diffplug.spotless") version "8.12.0"
}

group = "io.github.fishingnetstudios.ghe"
version = file("VERSION").readText().trim()

repositories {
    mavenCentral()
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

val buildJava = if (providers.gradleProperty("exactJava").isPresent) 21
    else maxOf(21, JavaLanguageVersion.current().asInt())

java {
    toolchain.languageVersion = JavaLanguageVersion.of(buildJava)
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 21
    options.encoding = "UTF-8"
}

dependencies {
    api("io.github.fishingnetstudios.config:config-core:2.0.1")
    api("org.jetbrains:annotations:26.0.2")
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
    testImplementation("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// Export only javac output. Depending on the assembled library here would create a cycle.
configurations.consumable("coreClasses") {
    outgoing.artifact(tasks.compileJava.flatMap { it.destinationDirectory }) {
        builtBy(tasks.compileJava)
    }
}

fun adapterFiles(name: String) = configurations.create(name) {
    isCanBeConsumed = false
    dependencies.add(project.dependencies.project(mapOf("path" to ":dialog-paper", "configuration" to name)))
}
val dialogOutput = adapterFiles("dialogOutput")
val dialogSources = adapterFiles("dialogSources")
tasks.jar {
    from(dialogOutput)
    duplicatesStrategy = DuplicatesStrategy.FAIL
}
tasks.named<Jar>("sourcesJar") {
    from(dialogSources)
    duplicatesStrategy = DuplicatesStrategy.FAIL
}
tasks.check { dependsOn(":dialog-paper:check") }

// Keep the server entry point and descriptor out of the published Java component.
val plugin = sourceSets.create("plugin") {
    compileClasspath += sourceSets.main.get().output + configurations.compileClasspath.get()
}

tasks.named<ProcessResources>(plugin.processResourcesTaskName) {
    inputs.property("version", project.version)
    filesMatching("plugin.yml") { expand("version" to project.version) }
}

val pluginJar = tasks.register<Jar>("pluginJar") {
    archiveClassifier = "plugin"
    from(dialogOutput) { duplicatesStrategy = DuplicatesStrategy.FAIL }
    from(plugin.output, sourceSets.main.get().output)
    from(configurations.runtimeClasspath.map { files -> files.map { zipTree(it) } }) {
        exclude("META-INF/MANIFEST.MF", "**/module-info.class", "module-info.class")
    }
}

tasks.assemble { dependsOn(pluginJar) }

pmd {
    toolVersion = "7.30.0"
    ruleSets = listOf("category/java/bestpractices.xml")
    isIgnoreFailures = true
}

spotless {
    java {
        target("src/*/java/**/*.java")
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

publishing {
    publications {
        create<MavenPublication>("ghe") {
            from(components["java"])
        }
    }
    repositories {
        maven {
            name = "localTest"
            url = layout.buildDirectory.dir("repo").get().asFile.toURI()
        }
        if (providers.gradleProperty("githubPackages").isPresent) {
            maven {
                name = "GitHubPackages"
                url = uri("https://maven.pkg.github.com/fishingnetstudios/ghe")
                credentials {
                    username = providers.environmentVariable("GITHUB_ACTOR").get()
                    password = providers.environmentVariable("GITHUB_TOKEN").get()
                }
            }
        }
    }
}

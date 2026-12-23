import net.fabricmc.loom.api.LoomGradleExtensionAPI
import net.fabricmc.loom.task.GenerateSourcesTask

plugins {
    id("net.fabricmc.fabric-loom-remap") apply false
    id("net.fabricmc.fabric-loom") apply false
}

val minecraftVersion = providers.gradleProperty("minecraftVersion").getOrElse("1.21.4")
val remap = when (minecraftVersion) {
    "1.21.4" -> true
    "26.3" -> false
    else -> error("Expected -PminecraftVersion=1.21.4 or 26.3")
}

apply(plugin = if (remap) "net.fabricmc.fabric-loom-remap" else "net.fabricmc.fabric-loom")

val loom = extensions.getByType<LoomGradleExtensionAPI>()
loom.decompilerOptions.configureEach {
    maxThreads.set(minOf(4, Runtime.getRuntime().availableProcessors()))
}

dependencies {
    add("minecraft", "com.mojang:minecraft:$minecraftVersion")
    if (remap) {
        add("mappings", loom.officialMojangMappings())
    }
}

tasks.register<Sync>("clientSources") {
    group = "documentation"
    description = "Extract Minecraft $minecraftVersion sources for local client research."
    val decompile = tasks.named<GenerateSourcesTask>("genSourcesWithVineflower")
    dependsOn(decompile)
    from(zipTree(decompile.flatMap { it.sourcesOutputJar }))
    include("**/*.java")
    into(layout.buildDirectory.dir("sources/$minecraftVersion"))
}

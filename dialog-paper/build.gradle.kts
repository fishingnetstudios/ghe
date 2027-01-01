plugins {
    java
    pmd
    id("com.diffplug.spotless")
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(
        if (providers.gradleProperty("exactJava").isPresent) 21
        else maxOf(21, JavaLanguageVersion.current().asInt())
    )
}
tasks.withType<JavaCompile>().configureEach {
    options.release = 21
    options.encoding = "UTF-8"
}

val core = configurations.create("core") {
    isCanBeConsumed = false
}
val paper = "io.papermc.paper:paper-api:1.21.7-R0.1-SNAPSHOT"
dependencies {
    core(project(path = ":", configuration = "coreClasses"))
    compileOnly(files(core))
    compileOnly(paper)
    testImplementation(files(core))
    testImplementation(paper)
    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
configurations.consumable("dialogOutput") {
    outgoing.artifact(tasks.compileJava.flatMap { it.destinationDirectory }) { builtBy(tasks.compileJava) }
    outgoing.artifact(tasks.processResources.map { it.destinationDir }) { builtBy(tasks.processResources) }
}
configurations.consumable("dialogSources") {
    outgoing.artifact(layout.projectDirectory.dir("src/main/java"))
}
tasks.test { useJUnitPlatform() }
pmd {
    isIgnoreFailures = true
    toolVersion = "7.30.0"
    ruleSets = listOf("category/java/bestpractices.xml")
}
spotless {
    java {
        googleJavaFormat("2.0.0").style("GOOGLE").reflowLongStrings().formatJavadoc(false)
        formatAnnotations()
    }
}

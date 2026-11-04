import com.gtnewhorizons.retrofuturagradle.mcp.ReobfuscatedJar

plugins {
    id("java-library")
    id("com.gtnewhorizons.retrofuturagradle") version "1.4.1"
}

group = "dev.thalliumfixes"
version = "0.2"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
    withSourcesJar()
}

minecraft {
    mcVersion.set("1.12.2")
    injectedTags.put("VERSION", project.version)
}

tasks.deobfuscateMergedJarToSrg {
    accessTransformerFiles.from("src/main/resources/META-INF/thalliumfixes_at.cfg")
}

tasks.injectTags { outputClassName.set("dev.thalliumfixes.Tags") }

repositories {
    mavenCentral()
    maven("https://maven.cleanroommc.com")
    maven("https://maven.minecraftforge.net")
    maven("https://repo.spongepowered.org/repository/maven-public")
    maven("https://maven.blamejared.com")
    maven("https://nexus.gtnewhorizons.com/repository/public/")
    maven("https://cursemaven.com") { content { includeGroup("curse.maven") } }
    maven("https://gregtech.overminddl1.com/") { content { excludeGroup("net.minecraftforge") } }
}

dependencies {
    compileOnly("com.gtnewhorizons.retrofuturabootstrap:RetroFuturaBootstrap:1.1.2") { isTransitive = false }
    compileOnly("org.spongepowered:mixin:0.8.7") { isTransitive = false }
    compileOnly("io.github.llamalad7:mixinextras-common:0.5.4") { isTransitive = false }
    compileOnly("curse.maven:astral-sorcery-241721:3044416") { isTransitive = false }
    compileOnly("com.github.bsideup.jabel:jabel-javac-plugin:1.0.1")
    annotationProcessor("com.github.bsideup.jabel:jabel-javac-plugin:1.0.1")
    annotationProcessor("org.ow2.asm:asm-debug-all:5.2")
    annotationProcessor("com.google.guava:guava:24.1.1-jre")
    annotationProcessor("com.google.code.gson:gson:2.8.6")
    annotationProcessor("org.spongepowered:mixin:0.8.7:processor") { isTransitive = false }
}

val mixinDir = layout.buildDirectory.dir("tmp/mixins").get().asFile
val mixinSrg = mixinDir.resolve("mixins.srg")
val refmap = mixinDir.resolve("thalliumfixes.refmap.json")

tasks.compileJava {
    outputs.files(mixinSrg, refmap)
    sourceCompatibility = "17"
    options.release.set(8)
    options.encoding = "UTF-8"
    doFirst { mixinDir.mkdirs() }
    options.compilerArgs.addAll(listOf(
        "-AreobfSrgFile=${tasks.named<ReobfuscatedJar>("reobfJar").get().srg.get().asFile}",
        "-AoutSrgFile=$mixinSrg",
        "-AoutRefMapFile=$refmap"
    ))
}

tasks.processResources {
    inputs.property("version", project.version)
    dependsOn(tasks.compileJava)
    from(refmap)
    filesMatching("mcmod.info") { expand("version" to project.version) }
    filesMatching("META-INF/rfb-plugin/thalliumfixes.properties") { expand("version" to project.version) }
}

tasks.named<ReobfuscatedJar>("reobfJar") { extraSrgFiles.from(mixinSrg) }

tasks.withType<Jar>().configureEach {
    from(listOf("COPYING", "NOTICE.md")) { into("META-INF") }
}

tasks.jar {
    manifest.attributes(
        "FMLAT" to "thalliumfixes_at.cfg"
    )
}

tasks.named<JavaCompile>("compileInjectedTagsJava") {
    sourceCompatibility = "8"
    targetCompatibility = "8"
    options.release.set(8)
}

val clientFeatureChecks = listOf("enabled", "features-disabled", "modules-disabled").map { mode ->
    tasks.register<JavaExec>("clientFeatureCheck-${mode}") {
        dependsOn(tasks.testClasses)
        classpath = sourceSets.test.get().runtimeClasspath
        mainClass.set("dev.thalliumfixes.client.ClientFeatureMigrationCheck")
        args(mode)
    }
}

tasks.register("clientFeatureCheck") {
    dependsOn(clientFeatureChecks)
}

tasks.register<JavaExec>("astralFluidCheck") {
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("dev.thalliumfixes.compat.astralsorcery.AstralFluidSelectionCheck")
}

tasks.register<JavaExec>("bloodMagicWorldCleanupCheck") {
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("dev.thalliumfixes.compat.bloodmagic.BloodMagicWorldCleanupCheck")
}

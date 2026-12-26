import com.gtnewhorizons.retrofuturagradle.mcp.ReobfuscatedJar

plugins {
    id("java-library")
    id("com.gtnewhorizons.retrofuturagradle") version "1.4.1"
}

group = "me.landon9999.thalliumfixes"
version = "v1.0"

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

tasks.injectTags { outputClassName.set("me.landon9999.thalliumfixes.Tags") }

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
    compileOnly("io.github.classgraph:classgraph:4.8.53")
    compileOnly("curse.maven:astral-sorcery-241721:3044416") { isTransitive = false }
    compileOnly("curse.maven:custom-loading-screen-229302:6771073") { isTransitive = false }
    compileOnly("curse.maven:thaumcraft-223628:2629023") { isTransitive = false }
    compileOnly("curse.maven:zen-utils-401178:7220658") { isTransitive = false }
    compileOnly("curse.maven:scp-lockdown-298995:6100052") { isTransitive = false }
    compileOnly("curse.maven:mouse-tweaks-60089:3359843") { isTransitive = false }
    compileOnly("curse.maven:music-triggers-518410:6497407") { isTransitive = false }
    compileOnly("curse.maven:the-impossible-library-661115:7250524") { isTransitive = false }
    compileOnly("curse.maven:railcraft-51195:3853491") { isTransitive = false }
    compileOnly("curse.maven:distant-horizons-508933:10154136") { isTransitive = false }
    compileOnly(rfg.deobf("curse.maven:jei-238222:9407746"))
    compileOnly(rfg.deobf("curse.maven:forestry-59751:7398359"))
    compileOnly(rfg.deobf("curse.maven:thermal-expansion-69163:2926431"))
    compileOnly("com.github.bsideup.jabel:jabel-javac-plugin:1.0.1")
    annotationProcessor("com.github.bsideup.jabel:jabel-javac-plugin:1.0.1")
    annotationProcessor("org.ow2.asm:asm-debug-all:5.2")
    annotationProcessor("com.google.guava:guava:24.1.1-jre")
    annotationProcessor("com.google.code.gson:gson:2.8.6")
    annotationProcessor("org.spongepowered:mixin:0.8.7:processor") { isTransitive = false }
    annotationProcessor("io.github.llamalad7:mixinextras-common:0.5.4") { isTransitive = false }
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
    manifest.attributes("FMLCorePlugin" to "me.landon9999.thalliumfixes.core.FixesLoadingPlugin")
}

tasks.named<JavaCompile>("compileInjectedTagsJava") {
    sourceCompatibility = "8"
    targetCompatibility = "8"
    options.release.set(8)
}

tasks.register<JavaExec>("benchmarkProjectExInventoryScan") {
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("me.landon9999.thalliumfixes.mixin.compat.projectex.InventoryScanBenchmark")
}

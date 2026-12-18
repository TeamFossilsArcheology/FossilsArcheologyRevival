@file:Suppress("UnstableApiUsage")

import net.darkhax.curseforgegradle.TaskPublishCurseForge
import net.fabricmc.loom.api.mappings.layered.MappingContext
import net.fabricmc.loom.api.mappings.layered.MappingLayer
import net.fabricmc.loom.api.mappings.layered.MappingsNamespace
import net.fabricmc.loom.api.mappings.layered.spec.MappingsSpec
import net.fabricmc.loom.configuration.providers.mappings.intermediary.IntermediaryMappingLayer
import net.fabricmc.mappingio.MappingVisitor
import net.fabricmc.mappingio.tree.MappingTreeView
import net.fabricmc.mappingio.tree.MemoryMappingTree

plugins {
    id("com.github.johnrengelman.shadow")
    id("com.modrinth.minotaur")
    id("net.darkhax.curseforgegradle")
}

architectury {
    platformSetupLoomIde()
    fabric()
}

loom {
    accessWidenerPath.set(project(":common").loom.accessWidenerPath)
}

val common: Configuration by configurations.creating
val shadowCommon: Configuration by configurations.creating

configurations {
    compileClasspath.get().extendsFrom(common)
    runtimeClasspath.get().extendsFrom(common)
    named("developmentFabric").get().extendsFrom(common)
}

val minecraftVersion: String by rootProject
val modVersion: String by rootProject
val releaseType: String by rootProject
val archivesBaseName: String by rootProject

dependencies {
    "mappings"(loom.layered {
        officialMojangMappings()
        parchment("org.parchmentmc.data:parchment-$minecraftVersion:${libs.versions.parchment.get()}@zip")

        addLayer(object : MappingsSpec<MappingLayer> {
            val getClasses = MappingTreeView::class.java.getDeclaredMethod("getClasses")
                    .apply { isAccessible = true }
            val getMethods = MappingTreeView.ClassMappingView::class.java.getDeclaredMethod("getMethods")
                    .apply { isAccessible = true }
            val getName = MappingTreeView.ElementMappingView::class.java.getDeclaredMethod("getName", String::class.java)
                    .apply { isAccessible = true }
            val entryClass = Class.forName("net.fabricmc.mappingio.tree.MemoryMappingTree\$Entry")
            val srcNameField = entryClass.getDeclaredField("srcName")
                    .apply { isAccessible = true }

            val METHOD_NAME_MAP = mapOf("getTextureLocation" to "_getTextureLocation")
            override fun createLayer(context: MappingContext?): MappingLayer {
                return object : MappingLayer {
                    override fun visit(mappingVisitor: MappingVisitor?) {
                        val memoryMappingTree = mappingVisitor as MemoryMappingTree
                        (getClasses(memoryMappingTree) as Collection<*>).forEach { classEntry ->
                            (getMethods(classEntry) as Collection<*>).forEach { methodEntry ->
                                METHOD_NAME_MAP[getName(methodEntry, MappingsNamespace.NAMED.toString())]?.let {
                                    srcNameField[methodEntry] = it
                                }
                            }
                        }
                    }

                    override fun getSourceNamespace() = MappingsNamespace.NAMED

                    override fun dependsOn() = listOf(IntermediaryMappingLayer::class.java)
                }
            }

            override fun hashCode() = METHOD_NAME_MAP.hashCode()
        })
    })

    //Required
    modImplementation(libs.fabric.loader)
    modApi(libs.fabric.api)
    modApi(libs.architectury.fabric)
    modApi(libs.energy)
    include(libs.energy)
    modImplementation(libs.structurized.reborn)
    include(libs.structurized.reborn)
    modImplementation(libs.geckolib.fabric)
    modImplementation(libs.terrablender.fabric)
    modImplementation(libs.bundles.cardinal.components)
    include(libs.bundles.cardinal.components)
    modImplementation(libs.midnightlib)
    include(libs.midnightlib)
    modImplementation(libs.morehitboxes.fabric)

    //Optional
    modCompileOnly(libs.jade.fabric)
    modLocalRuntime(libs.jade.fabric)
    modCompileOnly(libs.rei.fabric)
    modLocalRuntime(libs.rei.fabric) { exclude(group = "net.fabricmc", module = "fabric-loader") }
    modCompileOnly(libs.jei.fabric.api)
    //modLocalRuntime(libs.jei.fabric)
    modCompileOnly(libs.emi.fabric)
    modCompileOnly(variantOf(libs.emi.fabric) { classifier("api") })

    //Dev only
    /*
    modLocalRuntime("maven.modrinth:auth-me:3.1.0")
    modLocalRuntime("maven.modrinth:cloth-config:6.5.102")
    modLocalRuntime("curse.maven:hugestructureblocks-474114:3647042")
    modLocalRuntime("curse.maven:worldedit-225608:3697298")
    modLocalRuntime("curse.maven:cyanide-543444:3811794")
    modLocalRuntime("maven.modrinth:smoothboot-fabric:1.18.2-1.7.0")
    modLocalRuntime("curse.maven:commandstructures-565119:3733097")
    modLocalRuntime("maven.modrinth:betterf3:qUyRV6XT")
    modLocalRuntime("maven.modrinth:lazydfu:0.1.2")
    //modLocalRuntime("maven.modrinth:sodium:mc1.18.2-0.4.1")
    //modLocalRuntime("maven.modrinth:indium:1.0.7+mc1.18.2")
    //runtimeOnly("org.joml:joml:1.10.4")
    modLocalRuntime("maven.modrinth:modmenu:3.2.5")
    modLocalRuntime("curse.maven:camerautils-510234:3667404")
    //modLocalRuntime("curse.maven:replay-775651:4262559")
    //modLocalRuntime("maven.modrinth:6pku8gW1:zbBHXeFQ")//Energized Power
    modLocalRuntime("curse.maven:debugutils-783010:5337485")
    //modLocalRuntime("com.github.darkpred.extended_structure_blocks:extended-structure-blocks-fabric:${minecraftVersion}-0.4.0")
    */
    common(project(path = ":common", configuration = "namedElements")) { isTransitive = false }
    shadowCommon(project(path = ":common", configuration = "transformProductionFabric")) { isTransitive = false }
}

tasks {
    processResources {
        from(project(":common").sourceSets.main.get().resources)
    }

    shadowJar {
        configurations = listOf(shadowCommon)
        destinationDirectory.set(layout.buildDirectory.dir("devlibs"))
        archiveClassifier.set("fabric-dev-shadow")
        archiveBaseName.set(archivesBaseName)
    }

    remapJar {
        injectAccessWidener.set(true)
        inputFile.set(shadowJar.get().archiveFile)
        dependsOn(shadowJar)
        archiveAppendix.set("fabric-$minecraftVersion")
        archiveBaseName.set(archivesBaseName)
    }

    jar {
        archiveClassifier.set("dev")
    }
}

val javaComponent = components["java"] as AdhocComponentWithVariants
javaComponent.withVariantsFromConfiguration(configurations["shadowRuntimeElements"]) {
    skip()
}

modrinth {
    token = "${project.findProperty("MODRINTH_TOKEN") ?: "no value"}"
    projectId = "IJY7IqPP"
    versionNumber.set("$minecraftVersion-$modVersion-${project.name}")
    versionType.set(releaseType)
    uploadFile.set(tasks.remapJar)
    versionName = "$modVersion for Fabric $minecraftVersion"
    debugMode = true
    dependencies {
        required.project("fabric-api")
        required.project("architectury-api")
        required.project("geckolib")
        required.project("terrablender")
        required.project("more-hitboxes")
        embedded.project("cardinal-components-api")
        embedded.project("sructurized-reborn")
        embedded.project("midnightlib")
    }
    changelog.set(rootProject.file("CHANGELOG.md").readText())
}

tasks.register<TaskPublishCurseForge>("publishCurseForge") {
    group = "publishing"
    description = "Publishes jar to CurseForge"
    apiToken = project.findProperty("CURSEFORGE_TOKEN") ?: "no value"
    debugMode = true
    val mainFile = upload(223908, tasks.remapJar)
    mainFile.displayName = "$modVersion for Fabric $minecraftVersion"
    mainFile.changelog = rootProject.file("CHANGELOG.md").readText()
    mainFile.addEnvironment("Client", "Server")
    mainFile.addModLoader("Fabric")
    mainFile.changelogType = "markdown"
    mainFile.releaseType = releaseType
    mainFile.addRequirement("fabric-api", "architectury-api", "geckolib", "terrablender-fabric", "more-hitboxes")
    mainFile.addEmbedded("cardinal-components-api", "midnightlib")
}

tasks.named("publish") {
    finalizedBy("modrinth", "publishCurseForge")
}

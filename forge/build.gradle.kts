@file:Suppress("UnstableApiUsage")

import net.darkhax.curseforgegradle.TaskPublishCurseForge


plugins {
    id("com.github.johnrengelman.shadow")
    id("com.modrinth.minotaur")
    id("net.darkhax.curseforgegradle")
}

architectury {
    platformSetupLoomIde()
    forge()
}

val common: Configuration by configurations.creating
val shadowCommon: Configuration by configurations.creating

configurations {
    compileClasspath.get().extendsFrom(common)
    runtimeClasspath.get().extendsFrom(common)
    named("developmentForge").get().extendsFrom(common)
}

val modId: String by rootProject
val minecraftVersion: String by rootProject
val modVersion: String by rootProject
val forgeVersion: String by project
val architecturyVersion: String by rootProject
val archivesBaseName: String by rootProject
val parchmentDate: String by rootProject
val reiVersion: String by rootProject
val jeiVersion: String by rootProject
val moreHitboxesVersion: String by rootProject
val terraBlenderVersion: String by rootProject
val geckoLibVersion: String by project
val carryOnVersion: String by project
val alexsMobsVersion: String by project
val createVersion: String by project
val flywheelVersion: String by project
val registrateVersion: String by project

dependencies {
    "mappings"(loom.layered {
        officialMojangMappings() {
            nameSyntheticMembers = true
        }
        parchment("org.parchmentmc.data:parchment-${minecraftVersion}:$parchmentDate@zip")
    })

    //Required
    forge("net.minecraftforge:forge:${minecraftVersion}-${forgeVersion}")
    modApi("dev.architectury:architectury-forge:${architecturyVersion}")

    common(project(path = ":common", configuration = "namedElements")) { isTransitive = false }
    shadowCommon(project(path = ":common", configuration = "transformProductionForge")) { isTransitive = false }

    modImplementation("software.bernie.geckolib:geckolib-forge-1.18:${geckoLibVersion}")
    modImplementation("com.github.glitchfiend:TerraBlender-forge:${minecraftVersion}-${terraBlenderVersion}")
    modImplementation("com.github.darkpred.morehitboxes:morehitboxes-forge-${minecraftVersion}:${moreHitboxesVersion}")

    annotationProcessor("io.github.llamalad7:mixinextras-common:0.4.1")?.let { compileOnly(it) }
    include("io.github.llamalad7:mixinextras-forge:0.4.1")?.let { implementation(it) }

    //Optional
    modImplementation("maven.modrinth:jade:L2um3gq1")
    modCompileOnly("me.shedaniel:RoughlyEnoughItems-forge:${reiVersion}")
    modRuntimeOnly("me.shedaniel:RoughlyEnoughItems-forge:${reiVersion}")
    modCompileOnly("mezz.jei:jei-$minecraftVersion-forge-api:${jeiVersion}")
    //modRuntimeOnly("mezz.jei:jei-$minecraftVersion-forge:${jeiVersion}")
    modCompileOnly("maven.modrinth:carry-on:$carryOnVersion")

    modCompileOnly("maven.modrinth:alexs-mobs:$alexsMobsVersion")
    modCompileOnly("curse.maven:radium-570017:3707226")

    modImplementation("com.simibubi.create:create-${minecraftVersion}:${createVersion}:slim") { isTransitive = false }
    modImplementation("com.jozufozu.flywheel:flywheel-forge-${minecraftVersion}:${flywheelVersion}")
    modImplementation("com.tterrag.registrate:Registrate:${registrateVersion}")

    //modRuntimeOnly("curse.maven:configured-457570:4462832")
    //modRuntimeOnly("curse.maven:cyanide-541676:3811793")
}

loom {
    accessWidenerPath.set(project(":common").loom.accessWidenerPath)

    runs {
        create("data") {
            data()
            programArgs("--all", "--mod", modId)
            programArgs("--output",  project(":common").file("src/generated/resources/").absolutePath)
            programArgs("--existing", project(":common").file("src/main/resources/").absolutePath)
        }
    }

    forge {
        convertAccessWideners.set(true)
        extraAccessWideners.add(loom.accessWidenerPath.get().asFile.name)
        mixinConfig("fossil_forge.mixins.json")
        /*
        mixinConfig("fa-common.mixins.json")
        mixinConfig("fa-forge.mixins.json")

        let's use these when we actually need it
        */
    }
}

tasks {
    processResources {
        from(project(":common").sourceSets.main.get().resources)
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }

    shadowJar {
        exclude("fabric.mod.json")

        configurations = listOf(project.configurations["shadowCommon"])
        archiveClassifier.set("forge-dev-shadow")
        archiveBaseName.set(archivesBaseName)
    }

    remapJar {
        inputFile.set(shadowJar.get().archiveFile)
        dependsOn(shadowJar)
        archiveAppendix.set("forge-$minecraftVersion")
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

tasks.named("modrinth") {
    modrinth {
        token = "${project.property("MODRINTH_TOKEN") ?: "no value"}"
        projectId = "IJY7IqPP"
        versionNumber.set("$minecraftVersion-$modVersion-${project.name}")
        versionType.set("release")
        uploadFile.set(tasks.remapJar)
        versionName = "$modVersion for Forge $minecraftVersion"
        debugMode = true
        dependencies {
            required.project("architectury-api")
            required.project("geckolib")
            required.project("terrablender")
            required.project("more-hitboxes")
        }
        changelog.set(rootProject.file("CHANGELOG.md").readText())
    }
}

tasks.register<TaskPublishCurseForge>("publishCurseForge") {
    group = "publishing"
    description = "Publishes jar to CurseForge"
    apiToken = project.property("CURSEFORGE_TOKEN") ?: "no value"
    debugMode = true
    val mainFile = upload(223908, tasks.remapJar)
    mainFile.displayName = "$modVersion for Forge $minecraftVersion"
    mainFile.changelog = rootProject.file("CHANGELOG.md").readText()
    mainFile.addEnvironment("Forge")
    mainFile.changelogType = "markdown"
    mainFile.releaseType = "release"
    mainFile.addRequirement("architectury-api", "geckolib", "terrablender", "more-hitboxes")
}

tasks.named("publish") {
    finalizedBy("modrinth", "publishCurseForge")
}

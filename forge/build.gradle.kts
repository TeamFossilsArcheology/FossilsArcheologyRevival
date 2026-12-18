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
val releaseType: String by rootProject
val archivesBaseName: String by rootProject

dependencies {
    "mappings"(loom.layered {
        officialMojangMappings() {
            nameSyntheticMembers = true
        }
        parchment("org.parchmentmc.data:parchment-$minecraftVersion:${libs.versions.parchment.get()}@zip")
    })

    //Required
    forge(libs.forge)
    modApi(libs.architectury.forge)

    common(project(path = ":common", configuration = "namedElements")) { isTransitive = false }
    shadowCommon(project(path = ":common", configuration = "transformProductionForge")) { isTransitive = false }

    modImplementation(libs.geckolib.forge)
    modImplementation(libs.terrablender.forge)
    modImplementation(libs.morehitboxes.forge)

    compileOnly(libs.mixinextras.common)
    annotationProcessor(libs.mixinextras.common)
    implementation(libs.mixinextras.forge)
    include(libs.mixinextras.forge)

    //Optional
    modImplementation(libs.jade.forge)
    modCompileOnly(libs.rei.forge)
    modLocalRuntime(libs.rei.forge)
    modCompileOnly(libs.jei.forge.api)
    //modLocalRuntime(libs.jei.forge)
    modCompileOnly(libs.carryon)

    modCompileOnly(libs.radium)

    //modLocalRuntime("curse.maven:configured-457570:4462832")
    //modLocalRuntime("curse.maven:cyanide-541676:3811793")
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
        destinationDirectory.set(layout.buildDirectory.dir("devlibs"))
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
        token = "${project.findProperty("MODRINTH_TOKEN") ?: "no value"}"
        projectId = "IJY7IqPP"
        versionNumber.set("$minecraftVersion-$modVersion-${project.name}")
        versionType.set(releaseType)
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
    apiToken = project.findProperty("CURSEFORGE_TOKEN") ?: "no value"
    debugMode = true
    val mainFile = upload(223908, tasks.remapJar)
    mainFile.displayName = "$modVersion for Forge $minecraftVersion"
    mainFile.changelog = rootProject.file("CHANGELOG.md").readText()
    mainFile.addEnvironment("Client", "Server")
    mainFile.addModLoader("Forge")
    mainFile.changelogType = "markdown"
    mainFile.releaseType = releaseType
    mainFile.addRequirement("architectury-api", "geckolib", "terrablender", "more-hitboxes")
}

tasks.named("publish") {
    finalizedBy("modrinth", "publishCurseForge")
}

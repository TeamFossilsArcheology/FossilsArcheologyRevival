@file:Suppress("UnstableApiUsage")

import net.fabricmc.loom.api.LoomGradleExtensionAPI

plugins {
    alias(libs.plugins.architectury)
    alias(libs.plugins.loom) apply false
    alias(libs.plugins.shadow) apply false
    alias(libs.plugins.minotaur) apply false
    alias(libs.plugins.curseforgegradle) apply false
    java
}

val minecraftVersion: String by project
val minecraftVersionRangeLower: String by project
val minecraftVersionRangeUpper: String by project
val forgeLoaderVersionRange: String by project
val forgeVersionRange: String by project

val modName: String by project
val modId: String by project
val modTeam: String by project
val modLicense: String by project
val modDescription: String by project
val modVersion: String by project
val modAuthors: String by project

val mavenGroup: String by project
val archivesName: String by project

// Release channel for Modrinth and CurseForge, derived from the version name
val releaseType by extra(
    when {
        "alpha" in modVersion.lowercase() -> "alpha"
        "beta" in modVersion.lowercase() -> "beta"
        else -> "release"
    }
)

architectury {
    minecraft = minecraftVersion
}

subprojects {
    apply(plugin = "dev.architectury.loom")

    val loom: LoomGradleExtensionAPI by extensions

    loom.silentMojangMappingsLicense()

    dependencies {
        "minecraft"("com.mojang:minecraft:$minecraftVersion")
    }

    tasks.register<Delete>("cleanOldJars") {
        group = "build"
        description = "Deletes jars that were built for a different mod version"
        val currentJar =
            Regex(".*-${Regex.escape(modVersion)}(-(dev|sources|\\w+-dev-shadow|transformProduction\\w+))?\\.jar")
        delete(fileTree(layout.buildDirectory) {
            include("libs/*.jar", "devlibs/*.jar")
            exclude { !it.isDirectory && currentJar.matches(it.name) }
        })
    }

    // Develop builds must never be uploaded
    tasks.matching { it.name == "modrinth" || it.name == "publishCurseForge" }.configureEach {
        doFirst {
            if ("develop" in modVersion.lowercase()) {
                throw GradleException("Refusing to publish develop build '$modVersion'")
            }
        }
    }
}

// Every "*-min" version in libs.versions.toml, keyed in camelCase (geckolib-fabric-min -> geckolibFabricMin)
val minDependencyVersions: Map<String, String> =
    extensions.getByType<VersionCatalogsExtension>().named("libs").let { catalog ->
        catalog.versionAliases.filter { it.endsWith(".min") }.associate { alias ->
            val key = alias.split('.', '-', '_')
                .mapIndexed { i, part -> if (i == 0) part else part.replaceFirstChar(Char::uppercase) }.joinToString("")
            key to catalog.findVersion(alias).get().requiredVersion
        }
    }

allprojects {
    apply(plugin = "java")
    apply(plugin = "architectury-plugin")
    apply(plugin = "maven-publish")

    version = modVersion
    group = mavenGroup

    java.toolchain.languageVersion.set(JavaLanguageVersion.of(17))

    repositories {
        maven("https://maven.parchmentmc.org") {
            name = "ParchmentMC"
            content { includeGroupAndSubgroups("org.parchmentmc") }
        }
        maven("https://cursemaven.com") {
            name = "CurseMaven"
            content { includeGroup("curse.maven") }
        }
        maven("https://api.modrinth.com/maven") {
            name = "Modrinth"
            content { includeGroup("maven.modrinth") }
        }
        maven("https://maven.ladysnake.org/releases") {
            name = "Ladysnake"
            content { includeGroupAndSubgroups("dev.onyxstudios") } // Cardinal Components
        }
        maven("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/") {
            name = "GeckoLib"
            content {
                includeGroupAndSubgroups("software.bernie") // GeckoLib
                includeGroupAndSubgroups("com.eliotlash") // MCLib, used by GeckoLib
            }
        }
        maven("https://dl.cloudsmith.io/public/darkpred-mods/more-hitboxes/maven/") {
            name = "MoreHitboxes"
            content { includeGroupAndSubgroups("com.github.darkpred") }
        }
        maven("https://maven.shedaniel.me/") {
            name = "Shedaniel"
            content { includeGroupAndSubgroups("me.shedaniel") } // REI, Cloth Config
        }
        maven("https://maven.minecraftforge.net/") {
            name = "MinecraftForge"
            content { includeGroup("com.github.glitchfiend") } // TerraBlender
        }
        maven("https://modmaven.dev/") {
            name = "ModMaven"
            content { includeGroup("mezz.jei") }
        }
        maven("https://maven.terraformersmc.com/") {
            name = "TerraformersMC"
            content {
                includeGroup("dev.emi") // EMI
                includeGroupAndSubgroups("com.terraformersmc") // Mod Menu
            }
        }
        mavenLocal {
            content { includeGroupAndSubgroups("com.github.darkpred") }
        }
    }

    // Include resources generated by data generators.
    sourceSets.main.configure {
        resources.srcDir("src/generated/resources")
    }

    tasks {
        withType<JavaCompile>().configureEach {
            options.release.set(17)
            options.encoding = "UTF-8" // Use the UTF-8 charset for Java compilation
        }
        val props = mapOf(
            "minecraftVersion" to minecraftVersion,
            "minecraftVersionRangeLower" to minecraftVersionRangeLower,
            "minecraftVersionRangeUpper" to minecraftVersionRangeUpper,
            "modId" to modId,
            "modName" to modName,
            "modLicense" to modLicense,
            "modVersion" to modVersion,
            "modDescription" to modDescription,
            "modAuthors" to modAuthors,
            "fabricModAuthors" to modAuthors.split(", ").map { "\"" + it + "\"" }
        ) + minDependencyVersions

        processResources {
            inputs.properties(props)
            exclude(".cache/**")
            filesMatching(listOf("META-INF/mods.toml", "pack.mcmeta", "fabric.mod.json")) {
                expand(props)
            }
        }

        jar {
            archiveBaseName.set("${archivesName}-${project.name.lowercase()}-${minecraftVersion}")
            manifest {
                attributes(
                    mapOf(
                        "Specification-Title" to modName,
                        "Specification-Vendor" to modTeam,
                        "Specification-Version" to archiveVersion,
                        "Implementation-Title" to project.name,
                        "Implementation-Version" to archiveVersion,
                        "Implementation-Vendor" to modTeam
                    )
                )
            }
        }
    }
}

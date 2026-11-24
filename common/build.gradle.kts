@file:Suppress("UnstableApiUsage")

val minecraftVersion: String by rootProject
val enabledPlatforms: String by rootProject
val archivesBaseName: String by rootProject

architectury {
    common(enabledPlatforms.split(","))
}

repositories {
    flatDir {
        dirs("lib")
    }
}

loom {
    accessWidenerPath.set(file("src/main/resources/fossil.accesswidener"))
}

dependencies {
    "mappings"(loom.layered {
        officialMojangMappings()
        parchment("org.parchmentmc.data:parchment-$minecraftVersion:${libs.versions.parchment.get()}@zip")
    })
    // We depend on fabric loader here to use the fabric @Environment annotations and get the mixin dependencies
    // Do NOT use other classes from fabric loader
    modImplementation(libs.fabric.loader)
    // Remove the next line if you don't want to depend on the API
    modApi(libs.architectury.common)

    // Geckolib 3.0 template uses forge one so... I guess this is ok?
    modImplementation(libs.geckolib.forge)
    modCompileOnly(libs.morehitboxes.common)

    //Optional
    modCompileOnly(libs.bundles.rei.common)
    modCompileOnly(libs.jei.common.api)
}

publishing {
    publications {
        create<MavenPublication>("mavenCommon") {
            artifactId = archivesBaseName
            from(components["java"])
        }
    }

    // See https://docs.gradle.org/current/userguide/publishing_maven.html for information on how to set up publishing.
    repositories {
        // Add repositories to publish to here.
    }
}

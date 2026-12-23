plugins {
    `java-library`
    `maven-publish`
}

val modId: String = property("mod_id").toString()
val modName: String = property("mod_name").toString()
val modAuthor: String = property("mod_author").toString()
val minecraftVersion: String = property("minecraft_version").toString()
val javaVersion: String = property("java_version").toString()

base {
    archivesName.set("$modId-${project.name}")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion.toInt()))
    withSourcesJar()
    withJavadocJar()
}

repositories {
    mavenCentral()
    exclusiveContent {
        forRepository {
            maven {
                name = "Sponge"
                url = uri("https://repo.spongepowered.org/repository/maven-public")
            }
        }
        filter {
            includeGroupAndSubgroups("org.spongepowered")
        }
    }
    maven {
        name = "BlameJared"
        url = uri("https://maven.blamejared.com")
    }
}

tasks.named<Jar>("sourcesJar") {
    from(rootProject.file("LICENSE")) {
        rename { "${it}_$modName" }
    }
}

tasks.named<Jar>("jar") {
    from(rootProject.file("LICENSE")) {
        rename { "${it}_$modName" }
    }

    manifest {
        attributes(
            mapOf(
                "Specification-Title" to modName,
                "Specification-Vendor" to modAuthor,
                "Specification-Version" to archiveVersion.get(),
                "Implementation-Title" to project.name,
                "Implementation-Version" to archiveVersion.get(),
                "Implementation-Vendor" to modAuthor,
                "Built-On-Minecraft" to minecraftVersion
            )
        )
    }
}

tasks.named<ProcessResources>("processResources") {
    val expandProps = mapOf(
        "version" to project.version.toString(),
        "group" to project.group.toString(),
        "minecraft_version" to minecraftVersion,
        "minecraft_version_range" to project.property("minecraft_version_range").toString(),
        "fabric_loader_version" to project.property("fabric_loader_version").toString(),
        "fabric_loader_version_range" to project.property("fabric_loader_version_range").toString(),
        "fabric_minecraft_version_range" to project.property("fabric_minecraft_version_range").toString(),
        "mod_name" to modName,
        "mod_author" to modAuthor,
        "mod_id" to modId,
        "license" to project.property("license").toString(),
        "description" to project.property("description").toString(),
        "neoforge_version" to project.property("neoforge_version").toString(),
        "neoforge_loader_version_range" to project.property("neoforge_loader_version_range").toString(),
        "neoforge_version_range" to project.property("neoforge_version_range").toString(),
        "forge_version" to project.property("forge_version").toString(),
        "forge_loader_version_range" to project.property("forge_loader_version_range").toString(),
        "forge_version_range" to project.property("forge_version_range").toString(),
        "credits" to project.property("credits").toString(),
        "java_version" to javaVersion
    )

    val jsonExpandProps = expandProps.mapValues { (_, value) ->
        value.replace("\n", "\\\\n")
    }

    filesMatching(listOf("META-INF/mods.toml", "META-INF/neoforge.mods.toml")) {
        expand(expandProps)
    }

    filesMatching(listOf("pack.mcmeta", "fabric.mod.json", "*.mixins.json")) {
        expand(jsonExpandProps)
    }

    inputs.properties(expandProps)
}

publishing {
    publications {
        register<MavenPublication>("mavenJava") {
            artifactId = base.archivesName.get()
            from(components["java"])
        }
    }
    repositories {
        val localMavenUrl = System.getenv("local_maven_url")
        if (localMavenUrl != null) {
            maven {
                url = uri(localMavenUrl)
            }
        }
    }
}

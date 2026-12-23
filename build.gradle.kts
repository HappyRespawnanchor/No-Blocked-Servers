plugins {
    java
    idea
    eclipse
    `maven-publish`
    id("net.minecraftforge.gradle") version "[7.0.23,8.0)"
}

val modId = property("mod_id").toString()
val modName = property("mod_name").toString()
val modLicense = property("mod_license").toString()
val modVersion = property("mod_version").toString()
val modGroupId = property("mod_group_id").toString()
val modAuthor = property("mod_author").toString()
val modDescription = property("mod_description").toString()
val minecraftVersion = property("minecraft_version").toString()
val forgeVersion = property("forge_version").toString()

version = modVersion
group = modGroupId
base.archivesName.set("$modId-forge")

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
    withSourcesJar()
}

minecraft {
    mappings("official", minecraftVersion)

    runs {
        configureEach {
            workingDir.convention(layout.projectDirectory.dir("runs/client"))
            args("--mixin.config=$modId.mixins.json")
        }
        register("client") {
            systemProperty("forge.enabledGameTestNamespaces", modId)
        }
    }
}

repositories {
    minecraft.mavenizer(this)
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
    mavenCentral()
}

dependencies {
    implementation(minecraft.dependency("net.minecraftforge:forge:$minecraftVersion-$forgeVersion"))
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.named<ProcessResources>("processResources") {
    val replaceProperties = mapOf(
        "mod_id" to modId,
        "mod_name" to modName,
        "mod_license" to modLicense,
        "mod_version" to modVersion,
        "mod_author" to modAuthor,
        "mod_description" to modDescription,
        "loader_version_range" to project.property("loader_version_range").toString(),
        "forge_version_range" to project.property("forge_version_range").toString(),
        "minecraft_version_range" to project.property("minecraft_version_range").toString()
    )
    inputs.properties(replaceProperties)
    filesMatching(listOf("META-INF/mods.toml", "pack.mcmeta")) {
        expand(replaceProperties)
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
                "Specification-Version" to modVersion,
                "Implementation-Title" to modName,
                "Implementation-Version" to modVersion,
                "Implementation-Vendor" to modAuthor,
                "Built-On-Minecraft" to minecraftVersion,
                "MixinConfigs" to "$modId.mixins.json"
            )
        )
    }
}

plugins {
    id("multiloader-loader")
    id("net.minecraftforge.gradle")
}

val modId = property("mod_id").toString()
val minecraftVersion = property("minecraft_version").toString()
val forgeVersion = property("forge_version").toString()

minecraft {
    runs {
        configureEach {
            workingDir.convention(layout.projectDirectory.dir("runs/client"))
            args("--mixin.config=$modId-common.mixins.json")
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

tasks.named<Jar>("jar") {
    manifest {
        attributes["MixinConfigs"] = "$modId-common.mixins.json"
    }
}

val loaderAttribute = Attribute.of("io.github.mcgradleconventions.loader", String::class.java)
listOf("apiElements", "runtimeElements", "sourcesElements", "javadocElements").forEach { variant ->
    configurations.named(variant) {
        attributes {
            attribute(loaderAttribute, "forge")
        }
    }
}
sourceSets.configureEach {
    listOf(compileClasspathConfigurationName, runtimeClasspathConfigurationName).forEach { variant ->
        configurations.named(variant) {
            attributes {
                attribute(loaderAttribute, "forge")
            }
        }
    }
}

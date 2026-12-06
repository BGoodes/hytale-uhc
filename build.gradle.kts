val hytaleVersion = "0.8.0-pre.8"

subprojects {
    apply(plugin = "java")

    group = "fr.bgoodes.uhc"
    version = "0.6.0"

    repositories {
        mavenCentral()
        maven {
            name = "hytale"
            url = uri("https://maven.hytale.com/pre-release")
        }
    }

    dependencies {

        add("compileOnly", "com.hypixel.hytale:Server:$hytaleVersion")
        add("compileOnly", "org.jetbrains:annotations:24.1.0")

        if (name != "uhc-core") {
            add("compileOnly", project(":uhc-core"))
        }
    }

    tasks.named<ProcessResources>("processResources") {
        val props = mapOf(
            "version" to project.version.toString(),
            "hytaleVersion" to hytaleVersion,
        )

        inputs.properties(props)
        filteringCharset = "UTF-8"
        filesMatching("manifest.json") {
            expand(props)
        }
    }
}

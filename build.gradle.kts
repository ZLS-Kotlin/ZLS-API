plugins {
    java
}

version = "1.0.0"

tasks {
    processResources {
        val version = project.version
        inputs.property("version", version)
        filesMatching("fabric.mod.json") {
            expand(mapOf(
                "version" to version,
            ))
        }
    }

    jar {
        archiveFileName.set("${rootProject.name}.jar")
        destinationDirectory.set(file("jars"))
        manifest {
            attributes("Fabric-Mapping-Namespace" to "official")
        }
    }

    register("collectJars") {
        group = "build"
        description = "Copies the JAR to every mods folder"
        dependsOn(jar)

        val modsDirs = providers.gradlePropertiesPrefixedBy("modsDir.").get().values
        doLast {
            modsDirs.forEach { modsDir ->
                project.copy {
                    from(jar)
                    into(modsDir)
                }
            }
        }
    }

    build {
        finalizedBy("collectJars")
    }
}

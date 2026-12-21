pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
    }
}

plugins {
    // Preprocesador multiversión: un único `src/` y un subproyecto de Gradle por versión de Minecraft.
    // Incantamentum 1.0.0 solo publica el nodo 26.3; se conserva la herramienta para mantener el
    // mismo flujo de compilación que el proyecto del que procede.
    id("dev.kikugie.stonecutter") version "0.9.8"
    // Aplica `fabric-loom-remap` a versiones ofuscadas (<26.1) y `fabric-loom` a las no ofuscadas.
    id("dev.kikugie.loom-back-compat") version "0.4.2"
    // Permite que Gradle descargue el JDK 25 que necesita el nodo 26.3.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        // Un nodo por JAR publicado, con el nombre de la versión de Minecraft contra la que compila.
        versions("26.3")
        // Versión a la que debe apuntar `src/` antes de confirmar cambios.
        vcsVersion = "26.3"
    }
}

rootProject.name = "incantamentum"

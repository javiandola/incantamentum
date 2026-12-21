// Se ejecuta una vez por nodo de Stonecutter (versions/<versión de Minecraft>). `sc.current` es ese nodo.
plugins {
    // Aplica la variante de Loom que corresponde a la versión de Minecraft del nodo.
    id("dev.kikugie.loom-back-compat")
}

val minecraft = sc.current.version
// Lee aquí las propiedades: dentro de bloques de tareas, `property()` se resuelve contra la tarea.
val modId = property("mod.id") as String
val modName = property("mod.name") as String
val modVersion = property("mod.version") as String
val minecraftCompat = property("mod.mc_compat") as String

version = "$modVersion+$minecraft"
group = property("mod.group") as String
base.archivesName = modId

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    else -> JavaVersion.VERSION_21
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraft")
    // Nombres oficiales de Mojang en versiones ofuscadas; desde 26.1 no hace nada.
    loomx.applyMojangMappings()

    // Las configuraciones `mod*` son alias de las normales en Loom no ofuscado.
    modImplementation("net.fabricmc:fabric-loader:${property("deps.fabric_loader")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("deps.fabric_api")}")

    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

loom {
    // Una sola carpeta `run/` para todas las versiones. Solo cliente y servidor normales:
    // la ejecución de las pruebas de cliente vacía su propia carpeta.
    runConfigs.matching { it.name == "client" || it.name == "server" }.configureEach {
        runDirectory = rootProject.file("run")
    }
}

// Pruebas de extremo a extremo que arrancan el juego, abren un yunque y guardan capturas:
// `./gradlew :<versión>:runClientGameTest` (abre una ventana del juego).
if (sc.current.parsed >= "1.21.4") {
    fabricApi {
        configureTests {
            createSourceSet = true
            modId = "incantamentum-gametest"
            enableGameTests = false
            enableClientGameTests = true
            eula = true
        }
    }
}

java {
    withSourcesJar()
    sourceCompatibility = requiredJava
    targetCompatibility = requiredJava
    toolchain {
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release = requiredJava.majorVersion.toInt()
    }

    processResources {
        val props = mapOf(
            "id" to modId,
            "name" to modName,
            "version" to modVersion,
            "minecraft" to minecraftCompat,
            "java" to requiredJava.majorVersion,
        )
        inputs.properties(props)
        filesMatching("fabric.mod.json") { expand(props) }
        filesMatching("*.mixins.json") { expand("java" to "JAVA_${requiredJava.majorVersion}") }
    }

    test {
        useJUnitPlatform()
    }

    // Las pruebas de cliente de integración continua se ejecutan dentro de un Xvfb con pantalla de
    // 1920x1080 que arranca el propio flujo de trabajo: se desactiva el Xvfb interno de Loom para no
    // anidar servidores X. En un escritorio con pantalla este ajuste no cambia nada.
    withType<net.fabricmc.loom.task.RunGameTask>().configureEach {
        useXvfb.set(false)
    }

    withType<Jar>().configureEach {
        inputs.property("mod_id", modId)
        from(rootProject.file("LICENSE")) { rename { "${it}_$modId" } }
    }

    // Escribe la ruta de compilación de esta versión en build/compile-classpath.txt, para comprobaciones con `javap`.
    register("dumpClasspath") {
        group = "help"
        description = "Escribe la ruta de compilación de esta versión de Minecraft en build/compile-classpath.txt"
        val cp = sourceSets.main.get().compileClasspath
        val out = layout.buildDirectory.file("compile-classpath.txt")
        doLast { out.get().asFile.writeText(cp.files.joinToString("\n")) }
    }

    // Copia el JAR de la release de esta versión a build/libs/<versión del mod>/ en la raíz del proyecto.
    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Compila el JAR de la release y lo copia a build/libs/<versión del mod>/"
        from(loomx.modJar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.dir("libs/$modVersion"))
    }
}

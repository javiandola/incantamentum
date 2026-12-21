# Cómo contribuir a Incantamentum

Gracias por tu interés. Las contribuciones son bienvenidas, siempre que respeten el alcance del
proyecto: una calculadora visual de encantamientos para el yunque de Minecraft Java 26.3, mod de
cliente para Fabric, en español de España.

Si el cambio es grande (nuevas funcionalidades, reorganización de la interfaz), abre primero una
incidencia para comentar el enfoque. Para arreglos y mejoras pequeñas, basta con una solicitud de
cambio.

## Herramientas

- **JDK 21 o superior** para lanzar Gradle. Gradle descarga por su cuenta el JDK 25 con el que se
  compila el mod (está declarado en `gradle/gradle-daemon-jvm.properties`).
- **Gradle Wrapper** incluido en el repositorio (9.7.1). No uses otra versión de Gradle.
- **Git**. No hace falta instalar Minecraft ni Fabric: Loom descarga las dependencias.

## Compilación reproducible

```sh
./gradlew :26.3:clean :26.3:build --stacktrace
```

- El JAR de la release queda en `versions/26.3/build/libs/incantamentum-1.0.1+26.3.jar`.
- `./gradlew :26.3:buildAndCollect` lo copia además a `build/libs/1.0.1/`.
- Si algún día se añade otro nodo de Minecraft, se hace en `settings.gradle.kts` (Stonecutter) y en
  `stonecutter.properties.toml`; no se cambia la versión del nodo 26.3 a la ligera.

## Pruebas

Antes de enviar un cambio, todas estas órdenes deben pasar en limpio:

```sh
./gradlew :26.3:build                 # pruebas unitarias (JUnit)
./gradlew :26.3:runClientGameTest     # pruebas de cliente con el juego real
```

- Las pruebas unitarias están en `src/test/java`: fórmulas del yunque, optimizador (incluida la
  comparación con fuerza bruta), selector de niveles, importación de la configuración antigua y el
  caso de regresión del casco de diamante.
- Las pruebas de cliente están en `src/gametest/java`: arrancan el juego, abren un yunque real y
  comprueban el recorrido de la interfaz, el caso del casco, los colores y los textos. En Linux sin
  pantalla, Loom las ejecuta bajo `xvfb`. Dejan capturas en
  `versions/26.3/build/run/clientGameTest/screenshots/`.
- No desactives ni elimines pruebas para que un cambio pase. Si una prueba existente te estorba,
  explica por qué en la solicitud de cambio.
- **No modifiques el algoritmo de optimización** para que un caso concreto dé el resultado esperado.
  Si crees que hay un fallo de cálculo, añade una prueba que lo demuestre.

## Estilo

- **Idioma**: documentación, comentarios, mensajes de registro nuevos, textos de la interfaz,
  mensajes de commit y descripciones en **español de España** (tú, «ordenador», «vale»…). No se
  traducen los identificadores técnicos: nombres de clases y métodos de Minecraft o Fabric, claves
  JSON, ids de registro, nombres de paquetes o archivos.
- **Java**: mantén el estilo del código existente (4 espacios, llaves en la misma línea, clases y
  métodos pequeños, nombres en inglés como en la base para no romper la coherencia con Minecraft).
  Los comentarios nuevos, en castellano.
- **Interfaz**: los textos nuevos van en `src/main/resources/assets/incantamentum/lang/es_es.json` y
  también en `en_us.json`, que lleva el mismo castellano como respaldo. Conserva los marcadores
  `%s` y el resto de parámetros.
- **Recursos**: no incluyas activos de Minecraft ni iconos de otros proyectos.
- **Registro**: usa `Incantamentum.LOGGER` y mensajes en castellano.
- **Privacidad**: no subas capturas con datos personales, mundos, registros, credenciales ni rutas
  de tu equipo.

## Mensajes de commit y solicitudes de cambio

- Mensajes de commit en castellano, en presente y describiendo el porqué: «Corrige el recorte del
  texto de penalización en ventanas estrechas», «Añade prueba de nivel único».
- Una solicitud de cambio debe explicar qué problema resuelve, cómo se ha probado y, si toca
  interfaz, incluir una captura tomada con datos ficticios.
- La integración continua (`.github/workflows/build.yml`) compila, pasa las pruebas unitarias y las
  pruebas de cliente con Java 25 y Minecraft 26.3. Debe quedar en verde.

## Licencia de las contribuciones

Al enviar una contribución aceptas que se publique bajo la licencia MIT del proyecto (ver
[LICENSE](LICENSE)). No se aceptan contribuciones con licencias incompatibles con MIT.

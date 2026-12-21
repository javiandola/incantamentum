# Incantamentum

<img src="images/logo.png" alt="Logotipo de Incantamentum" width="128">

**Calculadora visual de encantamientos y optimizador del coste del yunque para Minecraft Java 26.3.**

Abre un yunque, elige los encantamientos que quieres en el panel izquierdo y el mod calcula en el
panel derecho el orden exacto con el que hay que combinar tus libros para gastar los menos niveles
posibles y no toparte con «¡Demasiado caro!». Es un mod de cliente para Fabric: no automatiza el
encantamiento, no modifica el juego, no añade paquetes de red ni envía telemetría.

Incantamentum 1.0.1 es una continuación no oficial de
[Enchant Calculator / EnchantCalc 2.0.0](https://github.com/bloker0000/enchantcalc), de Wolftifact
(MIT), con identidad propia, un selector de niveles por encantamiento y toda la interfaz y la
documentación en español de España. Los créditos completos están en [CREDITOS.md](CREDITOS.md).

![El yunque con los dos paneles y el plan del casco de diamante](images/plan.png)

## Ventajas

- **El orden más barato de verdad.** Búsqueda exacta sobre todas las formas de combinar tus libros,
  no una regla aproximada. Nunca planifica un paso de 40 niveles o más en supervivencia y, si
  ningún orden cabe, te lo dice.
- **Aprovecha los libros que ya tienes**, también los que llevan varios encantamientos o se
  combinaron antes (su penalización por usos previos cuenta).
- **Conoce el objeto**: los encantamientos que ya lleva y su penalización por usos previos forman
  parte del plan. También puede planificar un libro encantado para unir varios libros antes de
  aplicarlos.
- **Funciona con encantamientos de mods y datapacks**, con su coste y sus incompatibilidades reales,
  y reconoce los niveles máximos que definan.
- **Selector de niveles visual**: una barra numerada por encantamiento, con colores para lo que ya
  está en el objeto, lo que vas a añadir y lo bloqueado.
- **Modo creativo** sin límite de «¡Demasiado caro!», y el plan lo sabe.
- **Se adapta a cualquier pantalla**: en ventanas estrechas o con escalas grandes los paneles pasan a
  uno solo con pestañas y el yunque se aparta. Los paneles se pueden ocultar.
- **Respeta tu paquete de recursos**: los colores de los paneles salen de la textura del yunque.
- **Recuerda tus elecciones** por tipo de objeto, para que la siguiente espada tenga el mismo plan.
- **Todo en castellano**, incluida la traducción integrada de la interfaz.

![Un nivel parcial y un máximo: el mismo verde, con borde violeta solo en el máximo](images/colores.png)

## Compatibilidad

| Componente | Versión |
|---|---|
| Minecraft Java Edition | **26.3** (únicamente) |
| Fabric Loader | 0.16.0 o superior (probado con 0.19.5) |
| Fabric API | **0.161.0+26.3** |
| Java | 25 o superior |
| Entorno | Cliente (`environment: client`) |

No se anuncian otras versiones de Minecraft: 1.0.1 solo se compila y se prueba contra 26.3. Para
lanzar Gradle basta Java 21 o superior; Gradle descarga por su cuenta el JDK 25 con el que se
compila el mod.

## Instalación

1. Instala **Fabric Loader** para Minecraft 26.3.
2. Descarga **Fabric API 0.161.0+26.3** y ponlo en la carpeta `mods`.
3. Copia **`incantamentum-1.0.1+26.3.jar`** en la carpeta `mods`.
4. **Retira EnchantCalc** (`EnchantCalc-*.jar`) si lo tenías: los dos mods juntos mostrarían dos
   calculadoras en el mismo yunque. Retira también el antiguo paquete de traducción: Incantamentum
   lleva la traducción integrada.
5. Arranca el juego con el perfil de Fabric.

La configuración antigua se importa sola: si falta `config/incantamentum.json` y existe
`config/enchantcalc.json`, se copian el modo, la visibilidad de los paneles y las selecciones
recordadas al archivo nuevo. El archivo antiguo no se modifica ni se borra. Si ya existe
`config/incantamentum.json`, manda ese y el antiguo se ignora.

## Uso

1. **Pon un objeto o un libro encantado en la primera ranura del yunque.** El panel izquierdo lista
   todos los encantamientos que admite, con una barra por encantamiento: nombre, nivel actual/máximo
   y una barra segmentada numerada. Un icono de libro indica que tienes ese libro en el inventario y
   el número de su derecha enseña el nivel que tienes.
2. **Elige niveles en la barra**:
   - Clic en un segmento: elige ese nivel directamente.
   - Clic en la **×** de la fila: borra la selección de ese encantamiento (no toca los encantamientos
     reales del objeto).
   - Clic en el nombre: sube el nivel; clic derecho: lo baja.
   - Mayús + clic: nivel máximo; Mayús + clic derecho o clic central: quitar.
   - En encantamientos de nivel único (Afinidad acuática, Reparación…), clic en su barra activa o
     desactiva.
   - **Mis libros**: selecciona todo encantamiento del que tengas libro, al nivel de tu mejor libro,
     sin maldiciones.
   - **Limpiar**: deselecciona todo.
   - El **buscador** filtra por nombre o id; escribir en él no cierra el yunque.
   - En niveles excepcionalmente altos (datapacks), la barra pasa a ser continua y se mantienen los
     atajos de subir y bajar.
3. **Sigue el plan del panel derecho.** Se actualiza al momento. Cada fila es un uso del yunque: el
   objeto de la primera ranura, el libro de la segunda y el coste en niveles. Al pasar el ratón por
   un paso se ven todos sus detalles.
4. **Haz los pasos.** Los objetos del paso actual se resaltan en tu inventario y las ranuras del
   yunque llevan una marca de color: **azul para la primera ranura, naranja para la segunda**. Los
   pasos hechos llevan una marca y el siguiente se resalta solo.

Los encantamientos incompatibles con tu selección o con lo que ya tiene el objeto aparecen atenuados
y bloqueados, con el motivo en la descripción flotante.

### Leyenda de colores

| Color | Significado |
|---|---|
| **Verde** | Nivel previsto por el plan (todavía no está en el objeto) |
| **Azul** | Nivel que ya está en el objeto |
| **Gris** | Sin seleccionar |
| **Atenuado** | Bloqueado: incompatible con lo seleccionado o con lo que ya tiene el objeto, o ya está al máximo |
| **Borde violeta continuo y halo suave** | Nivel máximo alcanzado en la barra (también en encantamientos de nivel único y en objetos que ya están al máximo). El resplandor va solo por el perímetro: el verde y el azul del interior no cambian |

Un nivel que ya está en el objeto no se puede bajar desde el planificador: solo se eligen niveles
por encima de lo que ya hay.

![Casco con Protección II existente: los dos primeros tramos en azul](images/existente-azul.png)

![Encantamientos de nivel único al máximo](images/unico-maximo.png)

![Diseño compacto con pestañas en una ventana pequeña](images/compacto.png)

### Modos

El botón de modo, encima del plan, cambia qué se minimiza:

- **Menos niveles** (predeterminado): el menor número total de niveles de experiencia.
- **Menos XP**: los menores puntos de experiencia en total, suponiendo que reúnes los niveles de cada
  paso por separado. Los pasos baratos cuestan relativamente poca XP, así que puede preferir varios
  pasos pequeños a uno grande.
- **Menor penalización**: la menor penalización por usos previos en el objeto terminado, para que
  las reparaciones y los renombrados posteriores sigan siendo baratos. Entre esos órdenes, el que
  menos niveles gasta.

### Ejemplo verificado: casco de diamante

Casco de diamante nuevo y cinco libros nuevos y separados: Protección IV, Respiración III,
Irrompibilidad III, Afinidad acuática I y Reparación I, en modo **Menos niveles**:

| Paso | Primera ranura | Segunda ranura | Coste |
|---|---|---|---|
| 1 | Casco de diamante | Libro de Respiración III | 6 niveles |
| 2 | Libro de Protección IV | Libro de Afinidad acuática I | 2 niveles |
| 3 | Libro de Irrompibilidad III | Libro de Reparación I | 2 niveles |
| 4 | Casco con Respiración III | Libro combinado (Protección IV + Afinidad acuática I) | 8 niveles |
| 5 | Casco con Respiración, Protección y Afinidad acuática | Libro combinado (Irrompibilidad III + Reparación I) | 9 niveles |

**Total: 27 niveles y 351 XP** (estimación de experiencia por pasos separados), penalización final
7. Ningún paso llega a 40 niveles. Este caso está automatizado en las pruebas unitarias
(`RegresionCascoDiamanteTest`) y en las pruebas de cliente con el juego real
(`IncantamentumRegresionClientGameTest`). El orden exacto puede variar entre versiones del juego y
datos de encantamientos: lo que se comprueba es el coste total, que es el que se verificó en el
juego.

### Cómo funcionan los costes del yunque

Cada uso del yunque cuesta los encantamientos del libro de la segunda ranura más la *penalización
por usos previos* de los dos objetos. Esa penalización se dobla (más uno) cada vez que un objeto pasa
por el yunque, así que el orden en que combinas los libros importa mucho. Un yunque de supervivencia
rechaza cualquier operación de 40 niveles o más. El mod planifica teniendo en cuenta las dos cosas.

## Compilación y pruebas

Requisitos: JDK 21 o superior para lanzar Gradle (Gradle descarga el JDK 25 que necesita) y conexión
a la red para bajar Minecraft, Fabric y las dependencias.

```sh
./gradlew :26.3:build                 # compila y ejecuta las pruebas unitarias
./gradlew :26.3:buildAndCollect       # además copia el JAR a build/libs/1.0.1/
./gradlew :26.3:runClient            # cliente de desarrollo para probar a mano
./gradlew :26.3:runClientGameTest    # pruebas de cliente con el juego real y capturas
```

El proyecto usa [Stonecutter](https://stonecutter.kikugie.dev/) igual que su base: `src/` está
escrito para 26.3 y el árbol de versiones tiene un único nodo, `26.3`. Las tareas llevan por tanto
el prefijo `:26.3:`.

- Resultado de la compilación: `versions/26.3/build/libs/incantamentum-1.0.1+26.3.jar` (el JAR de la
  release) y `...-sources.jar` (fuentes).
- Informe de pruebas unitarias: `versions/26.3/build/reports/tests/test/index.html`.
- Capturas y registro de las pruebas de cliente:
  `versions/26.3/build/run/clientGameTest/screenshots/` y `.../logs/latest.log`.

La integración continua (`.github/workflows/build.yml`) compila y pasa las pruebas unitarias y las
pruebas de cliente con Java 25 y Minecraft 26.3. Solo verifica: no publica releases.

## Idioma

El castellano es el idioma de la documentación, de los comentarios y de la interfaz propia.

- `src/main/resources/assets/incantamentum/lang/es_es.json` contiene las 65 claves de la interfaz.
- `en_us.json` lleva **el mismo castellano** a propósito, como respaldo: si el juego está en un
  idioma distinto del español, la interfaz propia se sigue viendo en castellano en lugar de faltar
  traducciones. El idioma del juego en sí no se toca.
- Los nombres de los encantamientos, objetos y demás textos de Minecraft los pone el juego en el
  idioma que elijas; en Español (España) son los de la traducción oficial.
- La traducción neerlandesa (`nl_nl`) de la versión anterior se retiró por no estar mantenida.

## Cliente, servidor y Realms

Incantamentum es un mod de cliente: no añade paquetes de red propios ni contenido de servidor, y no
hace falta instalarlo en el servidor. La funcionalidad se ha probado en un mundo local con servidor
integrado y en las pruebas de cliente con el juego real.

**Prueba directa en Realms y en servidores multijugador externos de la versión 1.0.1: no realizada.**
Si encuentras algún problema en uno de ellos, abre una incidencia con el registro del juego.

## Limitaciones conocidas

- Solo Minecraft Java 26.3.
- Los nombres largos y algunos textos del pie se recortan con puntos suspensivos cuando no caben en
  un panel estrecho; el texto completo está en la descripción flotante.
- En selecciones muy grandes la búsqueda exacta se sustituye por un plan equilibrado; el panel lo
  avisa.
- El plan puede mostrar cualquiera de los órdenes que empatan en coste.

## Contribuciones

Las contribuciones son bienvenidas: lee [CONTRIBUIR.md](CONTRIBUIR.md). Para cambios grandes, abre
antes una incidencia para comentar el enfoque.

## Licencia

MIT. El texto íntegro está en [LICENSE](LICENSE). Incluye el aviso de copyright original de
EnchantCalc (MIT, copyright (c) 2025 EnchantCalc) y el aviso de las modificaciones de Incantamentum.

## Créditos

- **Enchant Calculator / EnchantCalc 2.0.0**, de Wolftifact (bloker0000): proyecto original bajo
  licencia MIT, del que proceden el motor de cálculo, los datos y la mayor parte del código.
  <https://github.com/bloker0000/enchantcalc> (revisión
  `019844ffbca6ec83dba2c291443910db3f7b832a`).
- **Enchantment Calculator**, de FanyaOff: inspiración que el proyecto original reconoce.
- **Enchant Order** (<https://github.com/iamcal/enchant-order>, MIT), de iamcal: herramienta web que
  inspiró el proyecto. Incantamentum no contiene su algoritmo ni su código.
- **Fabric**, **Fabric API** y **Fabric Loom**, de la comunidad de Fabric.

Incantamentum no es un producto oficial de Mojang Studios ni de Microsoft, ni está asociado a ellos.
Minecraft es una marca de Mojang Studios.

Detalle completo en [CREDITOS.md](CREDITOS.md).

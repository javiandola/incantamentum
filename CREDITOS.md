# Créditos y procedencia

Incantamentum 1.0.1 es una **continuación no oficial** de Enchant Calculator. Este documento deja
constancia de qué es de quién y qué se cambió.

## Proyecto original

- **Enchant Calculator / EnchantCalc**, de **Wolftifact** (bloker0000).
  - Repositorio: <https://github.com/bloker0000/enchantcalc>
  - Revisión usada como base: `019844ffbca6ec83dba2c291443910db3f7b832a` (versión 2.0.0).
  - Artefacto publicado de Minecraft 26.3: <https://modrinth.com/mod/enchant-calculator/version/mTcrP25O>
    (SHA-1 `87f6a28e53f8cfbe6431df950875324dc599d3a6`).
  - Licencia: **MIT**, copyright (c) 2025 EnchantCalc. El texto está en [LICENSE](LICENSE) y se
    conserva íntegro.
- Ese proyecto reconoce a su vez haberse inspirado en **Enchantment Calculator**, de **FanyaOff**
  (<https://modrinth.com/mod/enchantment-calculator>). Se mantiene el reconocimiento; el diseño
  original y la idea son suyos.
- **Enchant Order**, de **iamcal** (<https://github.com/iamcal/enchant-order>, licencia MIT): la
  herramienta web que motivó el proyecto original. Se cita como inspiración. **Incantamentum no
  contiene su algoritmo ni código suyo**; aquí no se le atribuye crédito de código porque no se
  reutilizó ninguno.

## Qué se ha reutilizado y qué es nuevo

Del proyecto original se conservan, bajo su licencia MIT:

- El motor de cálculo (`com.incantamentum.core`), los datos y la planificación
  (`com.incantamentum.data`, `com.incantamentum.plan`) y el mixin de acceso a la pantalla de
  contenedor. En la variante v3 de la que parte esta versión, los archivos compilados de esas partes
  eran idénticos byte a byte a los del JAR original de 2.0.0: el algoritmo de optimización no se ha
  modificado.
- La estructura de la interfaz (paneles a los lados del yunque, diseño compacto con pestañas,
  generación de colores a partir de la textura del yunque, recordar elecciones por tipo de objeto).
- Los textos de la interfaz en inglés, que aquí se traducen y adaptan.

Nuevo de Incantamentum 1.0.0:

- Identidad propia: nombre, id de mod, paquete `com.incantamentum`, icono y logotipo originales.
- Selector de niveles por encantamiento con barra segmentada numerada, con los colores y el
  resplandor descritos en el README.
- Traducción completa al español de España integrada, con el castellano como respaldo en `en_us`.
- Importación de la configuración antigua (`config/enchantcalc.json`) a la nueva
  (`config/incantamentum.json`).
- Pruebas nuevas y pruebas de cliente ampliadas; documentación y flujo de integración continua en
  castellano.
- Retirada de la integración de publicación en Modrinth.

Nuevo en Incantamentum 1.0.1:

- Logotipo oficial nuevo: yunque arcano en medallón dorado. Sustituye al libro violeta de 1.0.0 en
  los recursos del mod (`assets/incantamentum/icon.png`) y en el README (`images/logo.png`). Es la
  única novedad de esta versión; no hay cambios funcionales.

## Herramientas

- [Fabric](https://fabricmc.net/), [Fabric API](https://github.com/FabricMC/fabric) y
  [Fabric Loom](https://github.com/FabricMC/fabric-loom), de la comunidad de Fabric.
- [Stonecutter](https://stonecutter.kikugie.dev/), de KikuGie.
- Gradle y el Gradle Wrapper oficial.

## Aviso de marcas

Incantamentum no es un producto oficial de Mojang Studios ni de Microsoft, ni está asociado a
ellos. Minecraft es una marca de Mojang Studios. Los nombres, texturas e iconos de Minecraft siguen
siendo propiedad de sus autores: el mod no incluye activos del juego.

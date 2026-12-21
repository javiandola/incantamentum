# Historial de cambios

## 1.0.1 — 2026-12-21

Actualización exclusivamente estética. No hay cambios de funcionalidad, algoritmo, interfaz,
traducción, dependencias, configuración ni requisitos de compatibilidad; las mismas pruebas de la
1.0.0 se ejecutan y superan sin cambios.

### Cambiado

- **Logotipo oficial nuevo**: «Yunque arcano en medallón dorado». Sustituye al libro violeta en los
  recursos internos del mod (`src/main/resources/assets/incantamentum/icon.png`, 128×128) y en la
  documentación del repositorio (`images/logo.png`, 512×512). Se conservan las proporciones, los
  colores y la transparencia de la imagen original; solo se ha adaptado la resolución.
- Se actualizan los metadatos de versión y los nombres de artefacto de la documentación
  (`stonecutter.properties.toml`, README, CREDITOS, CONTRIBUIR y guía de usuario).

### Sin cambios

- Código funcional, mixin, recursos de idioma (`es_es.json`, `en_us.json`), configuración y flujo de
  integración continua: idénticos a 1.0.0.

## 1.0.0 — 2026-12-21

Primera versión estable de **Incantamentum**, continuación no oficial de EnchantCalc 2.0.0 (MIT) con
identidad propia, selector de niveles por encantamiento y todo en español de España. El motor de
cálculo no ha cambiado: los cambios de esta versión son de identidad, interfaz, idioma,
configuración, documentación y publicación.

### Identidad y proyecto

- El mod pasa a llamarse **Incantamentum** (`incantamentum`, 1.0.0): paquete `com.incantamentum`,
  punto de entrada `com.incantamentum.Incantamentum`, mixin `incantamentum`, recursos en
  `assets/incantamentum` y claves de idioma `incantamentum.*`.
- Icono y logotipo propios (libro abierto violeta con destello), sin reutilizar el logotipo de
  EnchantCalc.
- Compilación con Gradle Wrapper 9.7.1, Fabric Loom 1.18.2, Stonecutter 0.9.8, Java 25 y un único
  nodo de Minecraft: **26.3**, con Fabric Loader 0.19.5 y Fabric API 0.161.0+26.3.
- Se retira la integración de publicación en Modrinth (Minotaur, `publishModrinth` y su id de
  proyecto). El flujo de GitHub Actions solo verifica: compila, pasa las pruebas unitarias y las
  pruebas de cliente.
- Documentación nueva en castellano: README, este historial, CREDITOS, CONTRIBUIR y la guía de
  usuario de `docs/`.

### Selector de niveles (variante 3, incluida en 1.0.0)

- Una fila de dos alturas por encantamiento: nombre, nivel actual/máximo y una barra segmentada
  numerada.
- Clic en un segmento: elige ese nivel. La **×** borra la selección de ese encantamiento sin tocar
  los encantamientos reales del objeto. Clic en el nombre, botón derecho, clic central y Mayús
  mantienen los atajos anteriores.
- Verde en los niveles previstos; azul en los que ya están en el objeto; gris sin seleccionar;
  incompatibilidades y máximos existentes bloqueados y atenuados.
- Niveles únicos (Afinidad acuática, Reparación…): clic activa o desactiva, y al estar al máximo se
  iluminan igual que los demás.
- Al alcanzar el nivel máximo, borde violeta continuo y halo suave **solo en el perímetro**: el
  interior verde o azul conserva exactamente el mismo tono que con una selección parcial.
- En niveles excepcionalmente altos de datapacks, barra continua con ajuste fino por los atajos, y
  reconocimiento dinámico de los máximos.
- Traducción `es_ES` integrada con 65 claves: ya no hace falta el paquete de traducción aparte.

### Idioma

- `es_es.json` completo; `en_us.json` lleva el mismo castellano como respaldo deliberado para que la
  interfaz propia se vea en castellano con cualquier idioma del juego.
- Se retira la traducción neerlandesa (`nl_nl`), que no se iba a mantener.
- Comentarios, mensajes de registro, pruebas de cliente y flujo de integración continua en
  castellano.

### Configuración

- La configuración se guarda en `config/incantamentum.json`.
- Al iniciar, si falta `config/incantamentum.json` y existe `config/enchantcalc.json`, se importan el
  modo, la visibilidad y las selecciones recordadas. El archivo antiguo no se modifica ni se borra y
  nunca se sobrescribe una configuración nueva. Un JSON inválido se descarta volviendo a los valores
  predeterminados.

### Pruebas

- Pruebas unitarias nuevas: importación de la configuración antigua y regresión del casco de diamante
  (27 niveles y 351 XP en modo «Menos niveles»).
- Pruebas de cliente con el juego real: además del recorrido general del selector, se comprueban el
  caso del casco, los colores (mismo verde en máximo y parcial, borde violeta solo en el máximo, azul
  de lo existente), el nivel único, el botón «Limpiar», la falta de libros, los conflictos, los
  nombres oficiales en Español (España), el diseño compacto y los textos en castellano.

### Heredado de EnchantCalc 2.0.0

Se conserva tal cual la funcionalidad de la base:

- Búsqueda exacta del orden más económico, que nunca planifica un paso de 40 niveles o más en
  supervivencia; si ningún orden cabe, lo indica.
- Uso de los libros que ya tienes, incluidos los de varios encantamientos y los ya combinados.
- Planificación para un libro encantado, para unir varios libros antes de aplicarlos.
- Encantamientos existentes y penalización por usos previos del objeto como parte del plan.
- Modo creativo sin límite de nivel.
- Encantamientos de mods y datapacks con su coste y sus incompatibilidades reales.
- Diseño compacto con pestañas, paneles ocultables, colores tomados del paquete de recursos y
  elecciones recordadas por tipo de objeto.
- Tres modos: Menos niveles, Menos XP y Menor penalización.

---

Las versiones anteriores son del proyecto original **EnchantCalc** (MIT, copyright (c) 2025
EnchantCalc), de Wolftifact: <https://github.com/bloker0000/enchantcalc>. Se resumen aquí como
historia; su código no es nuevo de Incantamentum.

## 2.0.0 — 2026-09-23 (EnchantCalc)

Reescritura completa: nueva calculadora, nueva interfaz y soporte para todas las versiones de
Minecraft de 1.21 a 26.3 (un JAR por rango).

- El plan se actualiza en cuanto eliges un encantamiento; desaparece el botón de calcular.
- Planes con los libros que ya tienes, el botón «Mis libros», resaltado de los objetos del paso en
  el inventario y en las ranuras del yunque, seguimiento del progreso y lista completa de pasos.
- Planificación de libros encantados, respeto de los encantamientos y usos previos del objeto y
  modo creativo sin límite.
- Diseño compacto con pestañas, paneles ocultables, colores del paquete de recursos y elecciones
  recordadas en `config/enchantcalc.json`.
- Búsqueda exacta del orden más económico y costes leídos del juego (mods y datapacks).
- Correcciones: congelaciones al planificar ocho o más encantamientos, cierre del yunque al escribir
  la «e» en el buscador, teclas numéricas que movían objetos, encantamientos de mods tratados como
  de coste 1, pérdida de libros reconocidos al volver a un mundo, selecciones que pasaban de un
  objeto a otro, penalización previa ignorada, clics fuera de la lista, paneles fuera de pantalla
  con escala «Automática» y objetos soltados al pulsar un hueco del panel.

## 1.0.1 — 2025-10-31 (EnchantCalc)

- Revisión de la interfaz: disposición e interacción corregidas.
- Respuesta y fiabilidad del botón de calcular.
- Inicialización diferida del registro de encantamientos.
- Tamaño de panel dinámico según la escala de interfaz, mejor soporte de escala x5 y mejor detección
  de libros encantados en el inventario.

## 1.0.0 — 2025-10-23 (EnchantCalc)

- Primera versión: calculadora de encantamientos para combinaciones en el yunque.
- Tres modos de optimización (niveles, XP y usos previos), detección de libros en el inventario,
  paneles en la interfaz del yunque, soporte de encantamientos de otros mods y compatibilidad con
  Minecraft 1.21.8 en Fabric.

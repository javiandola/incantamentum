# Guía rápida de Incantamentum

Incantamentum añade una calculadora al yunque de Minecraft Java 26.3 (Fabric). Mientras tienes un
objeto en la primera ranura, el panel izquierdo te deja elegir encantamientos y el panel derecho
muestra el orden más barato para combinar tus libros.

## Antes de empezar

- Minecraft Java **26.3** con **Fabric Loader** y **Fabric API 0.161.0+26.3**.
- El JAR del mod en la carpeta `mods`: `incantamentum-1.0.1+26.3.jar`.
- Si tenías EnchantCalc, quita su JAR y el antiguo paquete de traducción. Tu configuración se
  importa sola la primera vez.

## Paso a paso

1. Abre un yunque y pon el objeto (o un libro encantado) en la **primera ranura**. Aparecen los dos
   paneles.
2. En el panel izquierdo, cada fila es un encantamiento:
   - El nombre y, a la derecha, tu nivel / el nivel máximo (por ejemplo `2/4`).
   - Debajo, la barra numerada: **verde** = nivel que vas a añadir, **azul** = nivel que ya tiene el
     objeto, **gris** = sin seleccionar.
   - Un icono de libro indica que tienes ese libro; el número a su lado es el nivel de tu mejor
     libro.
3. Elige niveles:
   - **Clic** en un número de la barra: elige ese nivel.
   - **Clic en la ×**: borra la selección de ese encantamiento.
   - **Clic en el nombre**: sube un nivel. **Clic derecho**: baja un nivel.
   - **Mayús + clic**: nivel máximo. **Mayús + clic derecho** o **clic central**: quitar.
   - Nivel único (Afinidad acuática, Reparación…): clic en su barra lo activa o lo desactiva.
   - **Mis libros**: marca todo encantamiento del que tengas libro, al nivel de tu mejor libro.
   - **Limpiar**: quita todo lo seleccionado.
   - **Buscar…**: filtra por nombre o id.
4. Al llegar al **nivel máximo**, la barra muestra un **borde violeta** y un halo suave por fuera.
   El relleno interior no cambia de color.
5. El panel derecho se actualiza al momento:
   - Totales: niveles, puntos de experiencia y si te llegan los niveles que tienes.
   - Lista de pasos: qué va en la primera ranura, qué libro en la segunda y cuánto cuesta cada uno.
   - Pasa el ratón por un paso para ver sus detalles; haz clic en un paso para resaltar sus objetos.
6. Ejecuta los pasos en tu yunque. Los objetos del paso actual se marcan en tu inventario y las
   ranuras del yunque llevan **azul** para la primera y **naranja** para la segunda.
7. El botón de modo (encima del plan) cambia entre **Menos niveles**, **Menos XP** y **Menor
   penalización**. El botón **×** oculta los paneles; vuelven con la pestaña que queda junto al
   yunque.

## Si algo no cabe en pantalla

En ventanas pequeñas o con escalas de interfaz grandes, los paneles pasan a uno solo con las
pestañas **Encantamientos** y **Plan**, y el yunque se aparta a la izquierda. La lista de
encantamientos y la de pasos se desplazan con la rueda del ratón o arrastrando su barra.

## Avisos que verás en el plan

- **¡Demasiado caro en supervivencia!**: ningún orden deja todos los pasos por debajo de 40 niveles.
  Quita algún encantamiento o baja su nivel.
- **Libros que faltan: N**: hay pasos que necesitan un libro que todavía no tienes; esos pasos salen
  con etiqueta naranja.
- **Selección grande**: el plan es bueno pero puede no ser el más económico (la búsqueda exacta se
  cambia por un plan equilibrado en selecciones enormes).
- **Separa la pila**: el yunque no admite objetos apilados.

## Dónde se guarda todo

- Configuración y selecciones recordadas: `config/incantamentum.json`.
- Si venías de EnchantCalc, su archivo `config/enchantcalc.json` se lee una vez y se conserva tal
  cual.

## Problemas frecuentes

- **No aparece ningún panel**: comprueba que Fabric API está en `mods` y que el objeto está en la
  primera ranura del yunque.
- **Salen dos calculadoras**: queda un JAR de EnchantCalc en `mods`. Retíralo.
- **La interfaz propia sale en castellano aunque el juego esté en otro idioma**: es lo previsto; solo
  se traduce la interfaz del mod, no la del juego.

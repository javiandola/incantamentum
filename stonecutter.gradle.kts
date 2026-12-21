plugins {
    id("dev.kikugie.stonecutter")
}

// Versión de Minecraft para la que está escrito `src/`.
// Se cambia con las tareas «Set active project to ...» de Gradle; antes de confirmar debe quedar en `vcsVersion`.
stonecutter active "26.3"

stonecutter parameters {
    // Renombrados simples. `src/` usa los nombres más nuevos y las versiones antiguas los revierten;
    // lo que cambia de forma se resuelve con bloques `//? if` en el código.
    replacements {
        string(current.parsed >= "26.1") {
            replace("GuiGraphics", "GuiGraphicsExtractor")
            replace("renderWidget", "extractWidgetRenderState")
            replace("Screens.getButtons", "Screens.getWidgets")
        }
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation", "Identifier")
        }
    }
}

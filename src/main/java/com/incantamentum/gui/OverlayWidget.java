package com.incantamentum.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/**
 * Dibuja todo el panel como un control más de la pantalla: después del fondo del yunque y antes de
 * los objetos de las ranuras y las descripciones. No recibe entrada por sí mismo; de eso se encarga
 * {@link AnvilOverlay} mediante los eventos de pantalla de Fabric, iguales para todo control y versión.
 */
final class OverlayWidget extends AbstractWidget {
    private final AnvilOverlay overlay;

    OverlayWidget(AnvilOverlay overlay) {
        super(0, 0, 0, 0, Component.empty());
        this.overlay = overlay;
        this.active = false;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        overlay.render(new Canvas(graphics, overlay.screen()), mouseX, mouseY);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}

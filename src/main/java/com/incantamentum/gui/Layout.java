package com.incantamentum.gui;

/**
 * Dónde van los paneles. Si hay sitio a ambos lados del yunque, uno a cada lado («ancho»); si no,
 * el yunque se desplaza a la izquierda y un único panel con pestañas queda a su derecha («compacto»).
 *
 * @param left         panel de encantamientos (en modo compacto, el panel compartido)
 * @param right        panel del plan (en modo compacto, el panel compartido)
 * @param collapsedTab el botón que reabre los paneles mientras están ocultos
 * @param shift        cuánto se desplaza horizontalmente la ventana del yunque
 */
public record Layout(boolean visible, boolean compact, Rect left, Rect right, Rect collapsedTab, int shift) {
    static final int GAP = 4;
    static final int MARGIN = 4;
    static final int PADDING = 5;
    static final int MIN_WIDTH = 124;
    static final int MAX_WIDTH = 176;
    static final int COMPACT_MIN_WIDTH = 100;
    static final int COMPACT_MAX_WIDTH = 196;
    static final int TAB_HEIGHT = 16;

    public static Layout compute(int screenWidth, int leftPos, int topPos, int imageWidth, int imageHeight, boolean visible) {
        if (!visible) {
            return new Layout(false, false, null, null, new Rect(leftPos + imageWidth - 3, topPos + 4, 24, 24), 0);
        }
        int side = Math.min(leftPos, screenWidth - leftPos - imageWidth) - GAP - MARGIN;
        if (side >= MIN_WIDTH) {
            int width = Math.min(side, MAX_WIDTH);
            return new Layout(true, false,
                new Rect(leftPos - GAP - width, topPos, width, imageHeight),
                new Rect(leftPos + imageWidth + GAP, topPos, width, imageHeight), null, 0);
        }
        int width = Math.clamp(screenWidth - imageWidth - GAP - 2 * MARGIN, COMPACT_MIN_WIDTH, COMPACT_MAX_WIDTH);
        int newLeft = Math.max(MARGIN, (screenWidth - imageWidth - GAP - width) / 2);
        Rect panel = new Rect(newLeft + imageWidth + GAP, topPos, width, imageHeight);
        return new Layout(true, true, panel, panel, null, newLeft - leftPos);
    }

    /** Fila de pestañas (modo compacto), con sitio para el botón de ocultar en su extremo derecho. */
    public Rect tabs() {
        Rect inner = left.inset(PADDING);
        return new Rect(inner.x(), inner.y(), inner.width(), TAB_HEIGHT);
    }

    public Rect enchantContent() {
        Rect inner = left.inset(PADDING);
        return compact ? inner.band(TAB_HEIGHT + 4, 0) : inner;
    }

    public Rect planContent() {
        Rect inner = right.inset(PADDING);
        return compact ? inner.band(TAB_HEIGHT + 4, 0) : inner;
    }

    public boolean contains(double x, double y) {
        return visible ? left.contains(x, y) || right.contains(x, y) : collapsedTab.contains(x, y);
    }
}

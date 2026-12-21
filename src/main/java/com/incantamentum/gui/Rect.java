package com.incantamentum.gui;

/** Un rectángulo de pantalla alineado con los ejes, en píxeles de interfaz. */
public record Rect(int x, int y, int width, int height) {
    public int right() {
        return x + width;
    }

    public int bottom() {
        return y + height;
    }

    public boolean contains(double px, double py) {
        return px >= x && px < right() && py >= y && py < bottom();
    }

    public Rect inset(int amount) {
        return new Rect(x + amount, y + amount, width - 2 * amount, height - 2 * amount);
    }

    /**
             * Una altura de fila entre {@code min} y {@code max} con la que un área de lista con borde de
             * 1 px contiene un número entero de filas, sin cortar ninguna y con poco espacio sobrante.
             */
    public static int rowHeight(Rect list, int min, int max) {
        int inside = list.height() - 2;
        int rows = Math.max(1, inside / min);
        return Math.clamp(inside / rows, min, max);
    }

    /** Encoge un área de lista con borde de 1 px para que su interior contenga filas completas. */
    public static Rect wholeRows(Rect list, int rowHeight) {
        int rows = Math.max(1, (list.height() - 2) / rowHeight);
        return new Rect(list.x(), list.y(), list.width(), rows * rowHeight + 2);
    }

    /** La parte de este rectángulo desde {@code top} píxeles bajo su borde superior hasta {@code bottomGap} sobre el inferior. */
    public Rect band(int top, int bottomGap) {
        return new Rect(x, y + top, width, Math.max(0, height - top - bottomGap));
    }
}

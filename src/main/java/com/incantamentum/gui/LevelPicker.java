package com.incantamentum.gui;

/** Geometría común al dibujo y a la detección de clics de la barra de niveles. */
final class LevelPicker {
    private LevelPicker() {}

    static boolean segmented(int width, int max) {
        return max > 0 && max <= 10 && width / max >= (max == 10 ? 13 : 8);
    }

    /** El inicio inclusivo de un tramo; el último límite es el borde derecho exclusivo. */
    static int boundary(int width, int max, int index) {
        return (int) ((long) width * index / max);
    }

    /** Devuelve el nivel correspondiente a una x relativa a la barra, o 0 fuera de ella. */
    static int at(double x, int width, int max) {
        if (width <= 0 || max <= 0 || !(x >= 0 && x < width)) {
            return 0;
        }
        // Se ajustan los límites de píxel exactos, aunque el ancho de los tramos varíe.
        int pixel = (int) x;
        if (segmented(width, max)) {
            return (int) (((long) (pixel + 1) * max + width - 1) / width);
        }
        // Para niveles excepcionalmente altos de datapacks se usa una barra continua. Los valores
        // exactos siguen disponibles con los controles originales de subir y bajar.
        if (width == 1) return max;
        return 1 + (int) Math.round((double) pixel * (max - 1) / (width - 1));
    }

    /** Los niveles que ya tiene el objeto no se pueden quitar desde el planificador (solo las selecciones futuras). */
    static int choose(int clicked, int selected, int existing, int max) {
        if (max == 1 && existing == 0 && clicked == 1 && selected == 1) return 0;
        return clicked > existing && clicked <= max ? clicked : selected;
    }
}

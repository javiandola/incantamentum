package com.incantamentum.gui;

/** Geometry shared by rendering and mouse hit testing for the level bar. */
final class LevelPicker {
    private LevelPicker() {}

    static boolean segmented(int width, int max) {
        return max > 0 && max <= 10 && width / max >= (max == 10 ? 13 : 8);
    }

    /** The inclusive start of a segment; the last boundary is the exclusive right edge. */
    static int boundary(int width, int max, int index) {
        return (int) ((long) width * index / max);
    }

    /** Returns the level at a bar-relative x, or 0 outside the bar. */
    static int at(double x, int width, int max) {
        if (width <= 0 || max <= 0 || !(x >= 0 && x < width)) {
            return 0;
        }
        // Match integer pixel boundaries exactly, even when segment widths differ.
        int pixel = (int) x;
        if (segmented(width, max)) {
            return (int) (((long) (pixel + 1) * max + width - 1) / width);
        }
        // For unusually high datapack levels, use an unsegmented bar. Exact values
        // remain available with the original increment/decrement controls.
        if (width == 1) return max;
        return 1 + (int) Math.round((double) pixel * (max - 1) / (width - 1));
    }

    /** Existing levels cannot be removed by a planner (only future selections can). */
    static int choose(int clicked, int selected, int existing, int max) {
        if (max == 1 && existing == 0 && clicked == 1 && selected == 1) return 0;
        return clicked > existing && clicked <= max ? clicked : selected;
    }
}

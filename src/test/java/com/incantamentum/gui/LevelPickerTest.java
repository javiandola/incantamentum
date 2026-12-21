package com.incantamentum.gui;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LevelPickerTest {
    @Test
    void everyPixelUsesTheRenderedSegment() {
        for (int max = 1; max <= 10; max++) {
            for (int width = 25; width <= 190; width++) {
                if (!LevelPicker.segmented(width, max)) continue;
                for (int n = 1; n <= max; n++) {
                    int start = LevelPicker.boundary(width, max, n - 1);
                    int end = LevelPicker.boundary(width, max, n);
                    for (int x = start; x < end; x++) {
                        assertEquals(n, LevelPicker.at(x + 0.3, width, max));
                    }
                }
            }
        }
    }

    @Test
    void continuousBarReachesBothEndsAndIsMonotonic() {
        for (int max : new int[]{11, 25, 255}) {
            for (int width : new int[]{30, 80, 155}) {
                int prev = 0;
                for (int x = 0; x < width; x++) {
                    int level = LevelPicker.at(x, width, max);
                    assertTrue(level >= prev && level <= max);
                    prev = level;
                }
                assertEquals(1, LevelPicker.at(0, width, max));
                assertEquals(max, LevelPicker.at(width - 1, width, max));
            }
        }
    }

    @Test
    void outsideClicksAndExistingLevelsAreNotSelected() {
        assertEquals(0, LevelPicker.at(-1, 100, 4));
        assertEquals(0, LevelPicker.at(100, 100, 4));
        assertEquals(0, LevelPicker.at(5, 0, 4));
        assertEquals(0, LevelPicker.at(5, 100, 0));
        assertEquals(0, LevelPicker.choose(2, 0, 2, 4));
        assertEquals(4, LevelPicker.choose(2, 4, 2, 4));
        assertEquals(3, LevelPicker.choose(3, 4, 2, 4));
        assertEquals(4, LevelPicker.choose(4, 0, 2, 4));
        assertEquals(1, LevelPicker.choose(1, 0, 0, 1));
        assertEquals(0, LevelPicker.choose(1, 1, 0, 1));
    }
}

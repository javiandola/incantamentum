package com.incantamentum.gui;

import com.mojang.blaze3d.platform.InputConstants;

/**
 * Los botones del ratón por su significado. Los números bajan según la versión: GLFW (hasta 26.2)
 * usa izquierdo = 0 y derecho = 1; SDL (26.3 en adelante) usa izquierdo = 1 y derecho = 3.
 */
enum MouseButton {
    LEFT, RIGHT, MIDDLE, OTHER;

    static MouseButton of(int button) {
        if (button == InputConstants.MOUSE_BUTTON_LEFT) {
            return LEFT;
        }
        if (button == InputConstants.MOUSE_BUTTON_RIGHT) {
            return RIGHT;
        }
        if (button == InputConstants.MOUSE_BUTTON_MIDDLE) {
            return MIDDLE;
        }
        return OTHER;
    }
}

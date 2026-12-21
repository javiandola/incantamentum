package com.incantamentum.core;

/** Qué minimiza el optimizador. Todo modo mantiene cada paso por debajo de «¡Demasiado caro!» si es posible. */
public enum Mode {
    /** Menos niveles de experiencia en total y, a igualdad, menos puntos de experiencia. */
    LEVELS,
    /**
         * Menos puntos de experiencia en total y, a igualdad, menos niveles. Supone que el jugador reúne
         * los niveles de cada paso por separado, así que varios pasos baratos pueden ganar a uno caro.
         */
    EXPERIENCE,
    /** Menor penalización por usos previos en el objeto final (reparaciones futuras más baratas) y luego menos niveles. */
    PRIOR_WORK;

    public Mode next() {
        Mode[] modes = values();
        return modes[(ordinal() + 1) % modes.length];
    }
}

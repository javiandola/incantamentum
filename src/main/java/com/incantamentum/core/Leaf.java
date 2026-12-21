package com.incantamentum.core;

/**
 * Un libro encantado que se va a aplicar.
 *
 * @param id      identificador elegido por quien llama, se devuelve sin cambios en el plan
 * @param value   niveles que cobra cuando este libro es el sacrificio (segunda ranura):
 *                la suma de {@link AnvilMath#bookMultiplier} por nivel de sus encantamientos
 * @param penalty penalización por usos previos del libro ({@code minecraft:repair_cost}), 0 si es nuevo
 */
public record Leaf(int id, int value, int penalty) {
    public Leaf {
        if (value < 0 || penalty < 0) {
            throw new IllegalArgumentException("value y penalty deben ser >= 0");
        }
    }
}

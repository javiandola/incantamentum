package com.incantamentum.core;

/**
 * Las fórmulas vanilla del yunque de {@code AnvilMenu#createResult}, idénticas en la versión de
 * Minecraft soportada. Java puro para poder probar el optimizador sin el juego.
 */
public final class AnvilMath {
    /** El yunque de supervivencia rechaza cualquier operación que cueste esto o más («¡Demasiado caro!»). */
    public static final int TOO_EXPENSIVE = 40;
    /** Lo máximo que puede costar un uso del yunque en supervivencia. */
    public static final int MAX_SURVIVAL_COST = TOO_EXPENSIVE - 1;
    /** Límite de un paso cuando el jugador tiene materiales infinitos (creativo). */
    public static final int NO_LIMIT = Integer.MAX_VALUE;

    private AnvilMath() {
    }

    /**
         * Niveles que cobra el yunque por cada nivel de encantamiento cuando el sacrificio es un libro
         * encantado: la mitad de su coste de yunque, con un mínimo de 1.
         */
    public static int bookMultiplier(int anvilCost) {
        return Math.max(1, anvilCost / 2);
    }

    /** Penalización por usos previos del resultado: el doble de la mayor de las dos entradas, más uno. */
    public static int nextPenalty(int left, int right) {
        return (int) Math.min(Math.max(left, right) * 2L + 1L, Integer.MAX_VALUE);
    }

    /** Usos del yunque que hay detrás de una penalización: 0, 1, 3, 7, 15, ... son 0, 1, 2, 3, 4, ... */
    public static int anvilUses(int penalty) {
        return 32 - Integer.numberOfLeadingZeros(Math.max(0, penalty));
    }

    /** Coste en niveles de un uso del yunque: el valor del sacrificio más las dos penalizaciones previas. */
    public static long stepCost(int rightValue, int leftPenalty, int rightPenalty) {
        return (long) rightValue + leftPenalty + rightPenalty;
    }

    /** Puntos de experiencia que hacen falta para pasar del nivel 0 a {@code level}. */
    public static long experienceForLevel(int level) {
        // Acotado para que costes absurdos de creativo no desborden.
        long l = Math.clamp(level, 0, 1_000_000);
        if (l <= 16) {
            return l * l + 6 * l;
        }
        if (l <= 31) {
            return (5 * l * l - 81 * l + 720) / 2;
        }
        return (9 * l * l - 325 * l + 4440) / 2;
    }
}

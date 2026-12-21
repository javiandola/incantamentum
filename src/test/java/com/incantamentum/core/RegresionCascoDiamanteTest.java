package com.incantamentum.core;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Caso de regresión comprobado por Javier en el juego (variante v3):
 * casco de diamante nuevo con cinco libros nuevos y separados:
 * Protección IV, Respiración III, Irrompibilidad III, Afinidad acuática I y Reparación I,
 * en modo «Menos niveles»: 27 niveles y 351 puntos de experiencia en total.
 *
 * <p>Los valores de cada libro se calculan con los datos del cliente oficial 26.3
 * ({@code data/minecraft/enchantment/*.json}): {@code anvil_cost} 1, 4, 2, 4 y 4,
 * y {@link AnvilMath#bookMultiplier} los convierte en 1, 2, 1, 2 y 2 por nivel.
 * No se impone un orden concreto: solo el coste total, que es el que se verificó.
 */
class RegresionCascoDiamanteTest {
    private static final int LIMITE_SUPERVIVENCIA = AnvilMath.MAX_SURVIVAL_COST;

    /** Libros nuevos (penalización 0), uno por encantamiento. */
    private static List<Leaf> librosNuevos() {
        return List.of(
            new Leaf(0, 1 * 4, 0), // Protección IV: anvil_cost 1
            new Leaf(1, 2 * 3, 0), // Respiración III: anvil_cost 4
            new Leaf(2, 1 * 3, 0), // Irrompibilidad III: anvil_cost 2
            new Leaf(3, 2 * 1, 0), // Afinidad acuática I: anvil_cost 4
            new Leaf(4, 2 * 1, 0)  // Reparación I: anvil_cost 4
        );
    }

    @Test
    void cascoDeDiamanteNuevoConCincoLibrosCuesta27NivelesY351Xp() {
        Plan plan = Optimizer.solve(0, librosNuevos(), Mode.LEVELS, LIMITE_SUPERVIVENCIA);

        assertTrue(plan.optimal(), "el caso cabe en la búsqueda exacta");
        assertEquals(5, plan.steps().size(), "un paso por libro");
        assertEquals(27, plan.totalLevels());
        assertEquals(351, plan.totalExperience());
    }

    @Test
    void ningunPasoLlegaAlLimiteDe40NivelesEnSupervivencia() {
        Plan plan = Optimizer.solve(0, librosNuevos(), Mode.LEVELS, LIMITE_SUPERVIVENCIA);

        assertTrue(plan.withinLimit(), "el yunque de supervivencia admite todos los pasos");
        assertTrue(plan.maxStepLevels() <= LIMITE_SUPERVIVENCIA);
        for (PlanNode step : plan.steps()) {
            assertFalse(plan.isTooExpensive(step), "paso de " + step.stepLevels() + " niveles");
            assertTrue(step.stepLevels() <= AnvilMath.MAX_SURVIVAL_COST);
        }
        // El total de XP es la suma de la experiencia de cada paso por separado.
        long xp = 0;
        for (PlanNode step : plan.steps()) {
            xp += AnvilMath.experienceForLevel(step.stepLevels());
        }
        assertEquals(plan.totalExperience(), xp);
    }

    @Test
    void laPenalizacionPreviaDelCascoSeSumaAlCoste() {
        // Un casco que ya pasó tres veces por el yunque tiene penalización 7.
        Plan plan = Optimizer.solve(7, librosNuevos(), Mode.LEVELS, LIMITE_SUPERVIVENCIA);

        assertTrue(plan.withinLimit());
        assertTrue(plan.totalLevels() > 27, "el coste previo no puede salir gratis");
        // Cada paso que toca el casco paga su penalización; el plan exacto la tiene en cuenta.
        assertTrue(plan.totalLevels() < 27 + 5 * 7 + 40);
    }

    @Test
    void unLibroYaCombinadoPagaSuPenalizacion() {
        // Respiración III en un libro que ya se combinó una vez (penalización 1) en lugar de nuevo.
        List<Leaf> libros = List.of(
            new Leaf(0, 4, 0),
            new Leaf(1, 6, 1),
            new Leaf(2, 3, 0),
            new Leaf(3, 2, 0),
            new Leaf(4, 2, 0)
        );
        Plan conPenalizacion = Optimizer.solve(0, libros, Mode.LEVELS, LIMITE_SUPERVIVENCIA);
        Plan nuevo = Optimizer.solve(0, librosNuevos(), Mode.LEVELS, LIMITE_SUPERVIVENCIA);

        assertTrue(conPenalizacion.withinLimit());
        assertTrue(conPenalizacion.totalLevels() >= nuevo.totalLevels(),
            "un libro con usos previos nunca puede abaratar el plan");
    }

    @Test
    void conUnLibroQueNoCabeElPlanificadorLoAvisa() {
        // Un caso imposible en supervivencia: un solo libro de 45 niveles.
        Plan plan = Optimizer.solve(0, List.of(new Leaf(0, 45, 0)), Mode.LEVELS, LIMITE_SUPERVIVENCIA);

        assertFalse(plan.withinLimit(), "supervivencia rechaza cualquier paso de 40 niveles o más");
    }
}

package com.incantamentum.core;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Un orden completo de usos del yunque que pone todos los libros en el objeto objetivo. */
public final class Plan {
    private final PlanNode root;
    private final List<PlanNode> steps;
    private final long totalLevels;
    private final long totalExperience;
    private final int maxStepLevels;
    private final int stepLimit;
    private final boolean optimal;

    private Plan(PlanNode root, List<PlanNode> steps, int stepLimit, boolean optimal) {
        this.root = root;
        this.steps = List.copyOf(steps);
        this.stepLimit = stepLimit;
        this.optimal = optimal;
        long levels = 0;
        long experience = 0;
        int max = 0;
        for (PlanNode step : steps) {
            levels += step.stepLevels();
            experience += AnvilMath.experienceForLevel(step.stepLevels());
            max = Math.max(max, step.stepLevels());
        }
        this.totalLevels = levels;
        this.totalExperience = experience;
        this.maxStepLevels = max;
    }

    static Plan of(PlanNode root, int stepLimit, boolean optimal) {
        return new Plan(root, executionOrder(root), stepLimit, optimal);
    }

    /**
             * El orden en que hay que hacer los pasos. El jugador empieza con el objeto en el yunque, así que
             * los libros sueltos se le aplican de inmediato; después se prepara cada libro combinado y, por
             * último, esos libros se ponen en el objeto uno tras otro. Así el objeto sale del yunque como
             * mucho una vez.
             */
    static List<PlanNode> executionOrder(PlanNode root) {
        Deque<PlanNode> chain = new ArrayDeque<>();
        for (PlanNode node = root; node.isMerge(); node = node.left()) {
            chain.push(node);
        }
        List<PlanNode> order = new ArrayList<>();
        while (!chain.isEmpty() && !chain.peek().right().isMerge()) {
            order.add(chain.pop());
        }
        for (PlanNode itemStep : chain) {
            addBookMerges(itemStep.right(), order);
        }
        order.addAll(chain);
        return order;
    }

    private static void addBookMerges(PlanNode node, List<PlanNode> order) {
        if (node.isMerge()) {
            addBookMerges(node.left(), order);
            addBookMerges(node.right(), order);
            order.add(node);
        }
    }

    public PlanNode root() {
        return root;
    }

    /** Usos del yunque en el orden en que hay que hacerlos. */
    public List<PlanNode> steps() {
        return steps;
    }

    public long totalLevels() {
        return totalLevels;
    }

    /** Puntos de experiencia si los niveles de cada paso se reúnen por separado (la cifra clásica de calculadora). */
    public long totalExperience() {
        return totalExperience;
    }

    public int maxStepLevels() {
        return maxStepLevels;
    }

    public int finalPenalty() {
        return root.penalty();
    }

    /** Si todos los pasos caben en el límite con el que se hizo este plan. */
    public boolean withinLimit() {
        return maxStepLevels <= stepLimit;
    }

    public boolean isTooExpensive(PlanNode step) {
        return step.stepLevels() > stepLimit;
    }

    /** False cuando la selección era demasiado grande para la búsqueda exacta y se usó un plan heurístico. */
    public boolean optimal() {
        return optimal;
    }
}

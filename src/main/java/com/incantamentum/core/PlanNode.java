package com.incantamentum.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Un nodo de un plan de yunque: el objeto objetivo, un libro suelto o el resultado de un uso del
 * yunque que combina {@link #left()} (primera ranura) con {@link #right()} (segunda ranura, el sacrificio).
 */
public final class PlanNode {
    private final Leaf leaf;
    private final PlanNode left;
    private final PlanNode right;
    private final boolean target;
    private final int penalty;
    private final int value;
    private final int stepLevels;

    private PlanNode(Leaf leaf, PlanNode left, PlanNode right, boolean target, int penalty, int value, int stepLevels) {
        this.leaf = leaf;
        this.left = left;
        this.right = right;
        this.target = target;
        this.penalty = penalty;
        this.value = value;
        this.stepLevels = stepLevels;
    }

    public static PlanNode target(int penalty) {
        return new PlanNode(null, null, null, true, penalty, 0, 0);
    }

    public static PlanNode leaf(Leaf leaf) {
        return new PlanNode(leaf, null, null, false, leaf.penalty(), leaf.value(), 0);
    }

    /** Un uso del yunque. El objeto nunca puede ser el sacrificio: un nodo con el objetivo debe ir en {@code left}. */
    public static PlanNode merge(PlanNode left, PlanNode right) {
        if (right.target) {
            throw new IllegalArgumentException("el objeto objetivo no puede ir en la segunda ranura");
        }
        long cost = AnvilMath.stepCost(right.value, left.penalty, right.penalty);
        int value = (int) Math.min((long) left.value + right.value, Integer.MAX_VALUE);
        return new PlanNode(null, left, right, left.target, AnvilMath.nextPenalty(left.penalty, right.penalty), value,
            (int) Math.min(cost, Integer.MAX_VALUE));
    }

    public boolean isMerge() {
        return left != null;
    }

    /** El libro suelto que representa este nodo, o {@code null} para el objetivo y para las combinaciones. */
    public Leaf leaf() {
        return leaf;
    }

    public PlanNode left() {
        return left;
    }

    public PlanNode right() {
        return right;
    }

    /** Si este nodo es el objeto objetivo o un resultado que lo contiene. */
    public boolean containsTarget() {
        return target;
    }

    /** Penalización por usos previos del objeto que produce este nodo. */
    public int penalty() {
        return penalty;
    }

    /** Niveles que cuesta este nodo cuando se usa como sacrificio (suma de los valores de sus libros). */
    public int value() {
        return value;
    }

    /** Coste en niveles del uso del yunque que produce este nodo; 0 para el objetivo y los libros. */
    public int stepLevels() {
        return stepLevels;
    }

    /** Todos los libros de este nodo, de izquierda a derecha. */
    public List<Leaf> leaves() {
        List<Leaf> out = new ArrayList<>();
        collectLeaves(out);
        return out;
    }

    private void collectLeaves(List<Leaf> out) {
        if (leaf != null) {
            out.add(leaf);
        } else if (left != null) {
            left.collectLeaves(out);
            right.collectLeaves(out);
        }
    }

    @Override
    public String toString() {
        if (leaf != null) {
            return "book#" + leaf.id();
        }
        if (left == null) {
            return "target";
        }
        return "(" + left + " + " + right + ")";
    }
}

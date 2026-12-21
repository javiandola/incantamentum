package com.incantamentum.plan;

import com.incantamentum.core.AnvilMath;
import com.incantamentum.core.Plan;
import com.incantamentum.core.PlanNode;
import com.incantamentum.data.Books;
import com.incantamentum.data.EnchantInfo;
import com.incantamentum.data.Target;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Un plan resuelto con todo lo que la interfaz necesita para mostrarlo: objetos, encantamientos y costes por paso. */
public final class PlanView {
    /**
             * Un objeto que aparece en el plan: el objetivo, un libro o el resultado de un paso.
             *
             * @param display objeto que se dibuja y sobre el que se muestran descripciones
             * @param owned   el libro del inventario que representa esta hoja, si lo hay
             * @param missing un libro que el jugador todavía no tiene
             */
    public record Node(PlanNode node, Map<EnchantInfo, Integer> enchantments, ItemStack display, boolean target,
                       Books.Owned owned, boolean missing) {
    }

    /** Un uso del yunque: {@code left} va en la primera ranura y {@code right} en la segunda. */
    public record Step(int number, PlanNode node, Node left, Node right, Node output, boolean tooExpensive) {
        public int levels() {
            return node.stepLevels();
        }

        public long experience() {
            return AnvilMath.experienceForLevel(node.stepLevels());
        }
    }

    private final Planner.Request request;
    private final Plan plan;
    private final Map<PlanNode, Node> nodes;
    private final Map<PlanNode, PlanNode> parents;
    private final List<Step> steps;
    private final int missingBooks;

    private PlanView(Planner.Request request, Plan plan, Map<PlanNode, Node> nodes, Map<PlanNode, PlanNode> parents) {
        this.request = request;
        this.plan = plan;
        this.nodes = nodes;
        this.parents = parents;
        List<Step> list = new ArrayList<>();
        for (PlanNode step : plan.steps()) {
            list.add(new Step(list.size() + 1, step, nodes.get(step.left()), nodes.get(step.right()), nodes.get(step),
                plan.isTooExpensive(step)));
        }
        this.steps = List.copyOf(list);
        this.missingBooks = (int) nodes.values().stream().filter(Node::missing).count();
    }

    static PlanView create(Planner.Request request, List<Planner.LeafBook> books, Plan plan) {
        Map<PlanNode, Node> nodes = new IdentityHashMap<>();
        Map<PlanNode, PlanNode> parents = new IdentityHashMap<>();
        describe(plan.root(), null, request.target(), books, nodes, parents);
        return new PlanView(request, plan, nodes, parents);
    }

    private static Node describe(PlanNode node, PlanNode parent, Target target, List<Planner.LeafBook> books,
                                 Map<PlanNode, Node> nodes, Map<PlanNode, PlanNode> parents) {
        if (parent != null) {
            parents.put(node, parent);
        }
        Node described;
        if (node.isMerge()) {
            Node left = describe(node.left(), node, target, books, nodes, parents);
            Node right = describe(node.right(), node, target, books, nodes, parents);
            Map<EnchantInfo, Integer> merged = new LinkedHashMap<>(left.enchantments());
            right.enchantments().forEach((info, level) -> merged.merge(info, level, Math::max));
            ItemStack display = node.containsTarget()
                ? Books.withEnchantments(target.stack(), merged, node.penalty())
                : Books.book(merged, node.penalty());
            described = new Node(node, Collections.unmodifiableMap(merged), display, node.containsTarget(), null, false);
        } else if (node.leaf() == null) {
            described = new Node(node, target.existing(), target.stack().copy(), true, null, false);
        } else {
            Planner.LeafBook book = books.get(node.leaf().id());
            described = new Node(node, book.enchantments(), Books.book(book.enchantments(), node.penalty()), false,
                book.owned(), book.owned() == null);
        }
        nodes.put(node, described);
        return described;
    }

    public Planner.Request request() {
        return request;
    }

    public Target target() {
        return request.target();
    }

    public Plan plan() {
        return plan;
    }

    public List<Step> steps() {
        return steps;
    }

    public Node node(PlanNode node) {
        return nodes.get(node);
    }

    public Collection<Node> nodes() {
        return nodes.values();
    }

    /** El paso que consume {@code node}, o {@code null} para el objeto terminado. */
    public PlanNode parent(PlanNode node) {
        return parents.get(node);
    }

    public Node result() {
        return nodes.get(plan.root());
    }

    /** Libros del plan que el jugador todavía no tiene. */
    public int missingBooks() {
        return missingBooks;
    }
}

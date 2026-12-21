package com.incantamentum.plan;

import com.incantamentum.data.Books;
import com.incantamentum.data.EnchantCatalog;
import com.incantamentum.data.EnchantInfo;
import com.incantamentum.data.Target;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Sigue qué pasos están ya hechos mirando los objetos que tiene el jugador: un paso está hecho
 * cuando existe su resultado, o cuando está hecho un paso posterior que usó ese resultado.
 */
public final class Progress {
    /** Un objeto del menú del yunque (la ranura -1 es el objeto que lleva el cursor). */
    public record Held(int slot, Item item, Map<EnchantInfo, Integer> enchantments) {
        boolean matches(PlanView.Node node, Target target) {
            Item expected = node.target() ? target.stack().getItem() : Items.ENCHANTED_BOOK;
            return item == expected && enchantments.equals(node.enchantments());
        }
    }

    private final List<Held> held;
    private final boolean[] done;
    private final int current;

    private Progress(List<Held> held, boolean[] done) {
        this.held = held;
        this.done = done;
        int first = -1;
        for (int i = 0; i < done.length; i++) {
            if (!done[i]) {
                first = i;
                break;
            }
        }
        this.current = first;
    }

    public static Progress compute(PlanView view, AbstractContainerMenu menu, EnchantCatalog catalog) {
        List<Held> held = scan(menu, catalog);
        List<PlanView.Step> steps = view.steps();
        Map<Object, Integer> index = new IdentityHashMap<>();
        for (int i = 0; i < steps.size(); i++) {
            index.put(steps.get(i).node(), i);
        }
        boolean[] done = new boolean[steps.size()];
        // El paso que usa un resultado siempre va después en el orden, así que se recorre al revés.
        for (int i = steps.size() - 1; i >= 0; i--) {
            PlanView.Step step = steps.get(i);
            Integer parent = index.get(view.parent(step.node()));
            done[i] = (parent != null && done[parent]) || isHeld(held, step.output(), view.target());
        }
        return new Progress(held, done);
    }

    private static List<Held> scan(AbstractContainerMenu menu, EnchantCatalog catalog) {
        List<Held> held = new ArrayList<>();
        for (int i = 0; i < menu.slots.size(); i++) {
            // La ranura de resultado solo muestra un uso del yunque que aún no ha ocurrido.
            if (i != AnvilMenu.RESULT_SLOT) {
                add(held, i, menu.slots.get(i).getItem(), catalog);
            }
        }
        add(held, -1, menu.getCarried(), catalog);
        return held;
    }

    private static void add(List<Held> held, int slot, ItemStack stack, EnchantCatalog catalog) {
        if (!stack.isEmpty()) {
            held.add(new Held(slot, stack.getItem(), Books.enchantments(stack, catalog)));
        }
    }

    /** Si {@code stack} es el objeto que representa {@code node} (mismo tipo y encantamientos). */
    public static boolean holds(ItemStack stack, PlanView.Node node, Target target, EnchantCatalog catalog) {
        return !stack.isEmpty() && new Held(0, stack.getItem(), Books.enchantments(stack, catalog)).matches(node, target);
    }

    private static boolean isHeld(List<Held> held, PlanView.Node node, Target target) {
        for (Held item : held) {
            if (item.matches(node, target)) {
                return true;
            }
        }
        return false;
    }

    /** Ranuras del menú que tienen el objeto de {@code node}, para resaltarlas. */
    public List<Integer> slotsHolding(PlanView.Node node, Target target) {
        List<Integer> slots = new ArrayList<>();
        for (Held item : held) {
            if (item.slot() >= 0 && item.matches(node, target)) {
                slots.add(item.slot());
            }
        }
        return slots;
    }

    public boolean inSlot(int slot, PlanView.Node node, Target target) {
        for (Held item : held) {
            if (item.slot() == slot) {
                return item.matches(node, target);
            }
        }
        return false;
    }

    public boolean done(int step) {
        return step >= 0 && step < done.length && done[step];
    }

    /** Índice del primer paso que queda por hacer, o -1 cuando están todos hechos. */
    public int current() {
        return current;
    }

    public boolean started() {
        for (boolean stepDone : done) {
            if (stepDone) {
                return true;
            }
        }
        return false;
    }

    public boolean complete() {
        return done.length > 0 && current < 0;
    }
}

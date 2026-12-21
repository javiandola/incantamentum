package com.incantamentum.data;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Libros encantados que ya tiene el jugador y utilidades para leer encantamientos de los objetos. */
public final class Books {
    private Books() {
    }

    /**
             * Un libro encantado en la segunda ranura del yunque o en el inventario del jugador.
             *
             * @param slot índice en el menú del yunque, sirve para resaltarlo
             */
    public record Owned(int slot, Map<EnchantInfo, Integer> enchantments, int repairCost) {
    }

    /** Todos los libros encantados del menú del yunque, salvo el que se encanta (primera ranura) y la vista previa (resultado). */
    public static List<Owned> scan(AbstractContainerMenu menu, EnchantCatalog catalog) {
        List<Owned> books = new ArrayList<>();
        for (int i = 0; i < menu.slots.size(); i++) {
            if (i == AnvilMenu.INPUT_SLOT || i == AnvilMenu.RESULT_SLOT) {
                continue;
            }
            Slot slot = menu.slots.get(i);
            ItemStack stack = slot.getItem();
            if (!stack.is(Items.ENCHANTED_BOOK)) {
                continue;
            }
            Map<EnchantInfo, Integer> enchantments = enchantments(stack, catalog);
            if (!enchantments.isEmpty()) {
                books.add(new Owned(i, Collections.unmodifiableMap(enchantments),
                    stack.getOrDefault(DataComponents.REPAIR_COST, 0)));
            }
        }
        return books;
    }

    /** Encantamientos de un objeto o guardados en un libro como entradas del catálogo. Los desconocidos se omiten. */
    public static Map<EnchantInfo, Integer> enchantments(ItemStack stack, EnchantCatalog catalog) {
        Map<EnchantInfo, Integer> out = new LinkedHashMap<>();
        ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(stack);
        for (var entry : enchantments.entrySet()) {
            Holder<Enchantment> holder = entry.getKey();
            EnchantInfo info = catalog.get(holder);
            if (info != null) {
                out.put(info, entry.getIntValue());
            }
        }
        return out;
    }

    /** Una copia de {@code base} con exactamente {@code enchantments} y la penalización previa indicada, para mostrar. */
    public static ItemStack withEnchantments(ItemStack base, Map<EnchantInfo, Integer> enchantments, int repairCost) {
        ItemStack stack = base.copy();
        EnchantmentHelper.updateEnchantments(stack, mutable -> {
            mutable.removeIf(holder -> true);
            enchantments.forEach((info, level) -> mutable.set(info.holder(), level));
        });
        stack.set(DataComponents.REPAIR_COST, repairCost);
        return stack;
    }

    public static ItemStack book(Map<EnchantInfo, Integer> enchantments, int repairCost) {
        return withEnchantments(new ItemStack(Items.ENCHANTED_BOOK), enchantments, repairCost);
    }
}

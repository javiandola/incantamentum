package com.incantamentum.data;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * El objeto de la primera ranura del yunque, el que encanta el plan.
 *
 * @param stack      instantánea del objeto
 * @param itemId     id de registro del tipo de objeto; por él se guardan las selecciones
 * @param book       un libro encantado admite cualquier encantamiento del yunque
 * @param existing   encantamientos que ya tiene el objeto
 * @param repairCost penalización por usos previos del objeto
 * @param applicable encantamientos que el yunque puede poner en este objeto, en el orden del catálogo
 */
public record Target(ItemStack stack, String itemId, boolean book, Map<EnchantInfo, Integer> existing,
                     int repairCost, List<EnchantInfo> applicable) {

    /** Lee el objeto o devuelve {@code null} si la ranura está vacía. */
    public static Target of(ItemStack stack, EnchantCatalog catalog) {
        if (stack.isEmpty()) {
            return null;
        }
        ItemStack copy = stack.copy();
        boolean book = copy.is(Items.ENCHANTED_BOOK);
        Map<EnchantInfo, Integer> existing = Books.enchantments(copy, catalog);
        List<EnchantInfo> applicable = new ArrayList<>();
        for (EnchantInfo info : catalog.all()) {
            if (book || info.holder().value().canEnchant(copy)) {
                applicable.add(info);
            }
        }
        String itemId = BuiltInRegistries.ITEM.getKey(copy.getItem()).toString();
        return new Target(copy, itemId, book, Collections.unmodifiableMap(new LinkedHashMap<>(existing)),
            copy.getOrDefault(DataComponents.REPAIR_COST, 0), List.copyOf(applicable));
    }

    public int existingLevel(EnchantInfo info) {
        return existing.getOrDefault(info, 0);
    }

    /** Un encantamiento que ya está en el objeto y bloquea a {@code info}, o {@code null}. */
    public EnchantInfo conflictOnItem(EnchantInfo info) {
        for (EnchantInfo other : existing.keySet()) {
            if (!other.equals(info) && !info.compatibleWith(other)) {
                return other;
            }
        }
        return null;
    }

    /** Si {@code other} es el mismo objeto en el mismo estado (tipo, encantamientos y usos previos). */
    public boolean sameAs(ItemStack other, EnchantCatalog catalog) {
        return !other.isEmpty()
            && other.getItem() == stack.getItem()
            && other.getOrDefault(DataComponents.REPAIR_COST, 0) == repairCost
            && Books.enchantments(other, catalog).equals(existing);
    }

    /** El yunque rechaza objetos apilados: el coste se fuerza a 40. */
    public boolean stacked() {
        return stack.getCount() > 1;
    }
}

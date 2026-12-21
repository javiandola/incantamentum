package com.incantamentum.data;

import com.incantamentum.core.AnvilMath;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * Un encantamiento tal como lo ve la calculadora, leído del registro del mundo, para que los
 * encantamientos de datapacks y mods funcionen con su coste real.
 *
 * @param id        id de registro, p. ej. {@code minecraft:sharpness}; se usa para las selecciones guardadas
 * @param anvilCost {@code anvil_cost} del encantamiento; un libro cobra {@link #bookMultiplier()} por nivel
 */
public record EnchantInfo(Holder<Enchantment> holder, String id, Component name, int maxLevel, int anvilCost, boolean curse) {
    public int bookMultiplier() {
        return AnvilMath.bookMultiplier(anvilCost);
    }

    /** Niveles que cobra este encantamiento en el nivel {@code level} cuando viene de un libro. */
    public int bookValue(int level) {
        return bookMultiplier() * level;
    }

    /** Nombre con el número de nivel, como en las descripciones («Filo V»; los de nivel único no llevan número). */
    public Component fullName(int level) {
        return Enchantment.getFullname(holder, level);
    }

    public boolean compatibleWith(EnchantInfo other) {
        return Enchantment.areCompatible(holder, other.holder);
    }

    /** El número de nivel suelto, p. ej. «IV», con cifras como respaldo si no hay traducción. */
    public static Component levelName(int level) {
        return Component.translatableWithFallback("enchantment.level." + level, Integer.toString(level));
    }
}

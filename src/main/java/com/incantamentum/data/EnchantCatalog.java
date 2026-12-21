package com.incantamentum.data;

import com.incantamentum.Incantamentum;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Todos los encantamientos del mundo actual. Los encantamientos son datos, así que la lista se
 * reconstruye para cada mundo o servidor (sus objetos de registro cambian en cada conexión).
 */
public final class EnchantCatalog {
    private static EnchantCatalog cached;
    private static RegistryAccess cachedFor;

    private final List<EnchantInfo> all;
    private final Map<Holder<Enchantment>, EnchantInfo> byHolder = new HashMap<>();
    private final Map<String, EnchantInfo> byId = new HashMap<>();

    private EnchantCatalog(List<EnchantInfo> all) {
        this.all = Collections.unmodifiableList(all);
        for (EnchantInfo info : all) {
            byHolder.put(info.holder(), info);
            byId.put(info.id(), info);
        }
    }

    /** El catálogo del mundo en el que está el jugador, o {@code null} fuera de un mundo. */
    public static EnchantCatalog current() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return null;
        }
        RegistryAccess access = minecraft.level.registryAccess();
        if (cached == null || cachedFor != access) {
            cached = build(access);
            cachedFor = access;
        }
        return cached;
    }

    /** Vacía la caché; se llama al salir de un mundo o al entrar en otro. */
    public static void invalidate() {
        cached = null;
        cachedFor = null;
    }

    private static EnchantCatalog build(RegistryAccess access) {
        List<EnchantInfo> list = new ArrayList<>();
        access.lookupOrThrow(Registries.ENCHANTMENT).listElements().forEach(holder -> {
            Enchantment enchantment = holder.value();
            list.add(new EnchantInfo(holder, holder.getRegisteredName(), enchantment.description(),
                enchantment.getMaxLevel(), enchantment.getAnvilCost(), holder.is(EnchantmentTags.CURSE)));
        });
        // Las maldiciones al final; el resto, por orden alfabético de su nombre en el idioma actual.
        list.sort(Comparator.comparing(EnchantInfo::curse)
            .thenComparing(info -> info.name().getString(), String.CASE_INSENSITIVE_ORDER));
        Incantamentum.LOGGER.debug("Loaded {} enchantments", list.size());
        return new EnchantCatalog(list);
    }

    public List<EnchantInfo> all() {
        return all;
    }

    /** Busca un encantamiento por su titular, con el id como respaldo para titulares de otra instantánea del registro. */
    public EnchantInfo get(Holder<Enchantment> holder) {
        EnchantInfo info = byHolder.get(holder);
        return info != null ? info : byId.get(holder.getRegisteredName());
    }

    public EnchantInfo get(String id) {
        return byId.get(id);
    }
}

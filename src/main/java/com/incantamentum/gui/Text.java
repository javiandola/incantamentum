package com.incantamentum.gui;

import com.incantamentum.Incantamentum;
import com.incantamentum.data.EnchantInfo;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/** Textos traducidos del panel (las claves están en {@code assets/incantamentum/lang}). */
final class Text {
    private Text() {
    }

    static MutableComponent tr(String key, Object... args) {
        return Component.translatable(Incantamentum.MOD_ID + "." + key, args);
    }

    static String number(long value) {
        return String.format(Locale.ROOT, "%,d", value);
    }

    /** «Filo V, Irrompibilidad III» */
    static String enchantments(Map<EnchantInfo, Integer> enchantments) {
        return enchantments.entrySet().stream()
            .map(entry -> entry.getKey().fullName(entry.getValue()).getString())
            .collect(Collectors.joining(", "));
    }

    /**
             * Los encantamientos recortados a {@code maxWidth}: «Filo V, Saqueo III» si cabe; si no, el
             * primero conservando su nivel («Barrido … III +1»).
             */
    static String enchantmentsShort(Font font, Map<EnchantInfo, Integer> enchantments, int maxWidth) {
        String full = enchantments(enchantments);
        if (enchantments.isEmpty() || font.width(full) <= maxWidth) {
            return full;
        }
        Map.Entry<EnchantInfo, Integer> first = enchantments.entrySet().iterator().next();
        EnchantInfo info = first.getKey();
        String level = info.maxLevel() > 1 ? " " + EnchantInfo.levelName(first.getValue()).getString() : "";
        String more = enchantments.size() > 1 ? " +" + (enchantments.size() - 1) : "";
        String tail = level + more;
        return Canvas.ellipsize(font, info.name().getString(), maxWidth - font.width(tail)) + tail;
    }

    /** Una línea de descripción por encantamiento, sangrada bajo el título. */
    static void addEnchantmentLines(List<Component> lines, Map<EnchantInfo, Integer> enchantments) {
        enchantments.forEach((info, level) -> lines.add(Component.literal("  ")
            .append(info.fullName(level).copy().withStyle(info.curse() ? ChatFormatting.RED : ChatFormatting.GRAY))));
    }
}

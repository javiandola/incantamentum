package com.incantamentum.gui;

import com.incantamentum.data.EnchantInfo;
import com.incantamentum.data.Target;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/** Panel izquierdo: los encantamientos que admite el objeto, con un selector de nivel por fila. */
final class EnchantPanel {
    private static final int MIN_ROW = 26;
    private static final int MAX_ROW = 30;
    private static final int HEADER = 16;
    private static final int SEARCH_TOP = 18;
    private static final int LIST_TOP = 37;
    private static final int FOOTER = 22;

    /**
             * Una fila de encantamiento.
             *
             * @param existing    nivel que ya tiene el objeto
             * @param ownedLevels niveles de este encantamiento hallados en el inventario, de mayor a menor
             * @param conflict    qué bloquea este encantamiento, si hay algo
             * @param onItem      si {@code conflict} está en el objeto (si no, es otra selección)
             */
    record Row(EnchantInfo info, int selected, int existing, List<Integer> ownedLevels, EnchantInfo conflict, boolean onItem) {
        boolean maxed() {
            return existing >= info.maxLevel();
        }

        boolean enabled() {
            return conflict == null && !maxed();
        }
    }

    private final AnvilOverlay overlay;
    private final ScrollState scroll = new ScrollState();
    private List<Row> rows = List.of();

    EnchantPanel(AnvilOverlay overlay) {
        this.overlay = overlay;
    }

    Rect content() {
        return overlay.layout().enchantContent();
    }

    Rect searchBox() {
        Rect c = content();
        return new Rect(c.x(), c.y() + SEARCH_TOP, c.width(), 16);
    }

    /** La lista de encantamientos, ajustada a filas completas para que ninguna quede cortada sin desplazar. */
    Rect list() {
        return Rect.wholeRows(listArea(), row());
    }

    private Rect listArea() {
        return content().band(LIST_TOP, FOOTER);
    }

    /** Altura de fila entre MIN_ROW y MAX_ROW que llena la lista con filas completas. */
    int row() {
        return Rect.rowHeight(listArea(), MIN_ROW, MAX_ROW);
    }

    int footerY() {
        return content().bottom() - 18;
    }

    void resetScroll() {
        scroll.reset();
    }

    void rebuild() {
        Target target = overlay.target();
        if (target == null) {
            rows = List.of();
            return;
        }
        Map<EnchantInfo, Integer> wanted = overlay.wanted();
        Map<EnchantInfo, List<Integer>> owned = overlay.ownedLevels();
        String query = overlay.searchText().trim().toLowerCase(Locale.ROOT);
        List<Row> list = new ArrayList<>();
        for (EnchantInfo info : target.applicable()) {
            if (!query.isEmpty() && !info.name().getString().toLowerCase(Locale.ROOT).contains(query)
                && !info.id().contains(query)) {
                continue;
            }
            int selected = wanted.getOrDefault(info, 0);
            EnchantInfo conflict = target.conflictOnItem(info);
            boolean onItem = conflict != null;
            if (conflict == null && selected == 0) {
                for (EnchantInfo other : wanted.keySet()) {
                    if (!info.compatibleWith(other)) {
                        conflict = other;
                        break;
                    }
                }
            }
            list.add(new Row(info, selected, target.existingLevel(info), owned.getOrDefault(info, List.of()), conflict, onItem));
        }
        rows = list;
    }

    void render(Canvas canvas, int mouseX, int mouseY) {
        Theme theme = overlay.theme();
        renderHeader(canvas, mouseX, mouseY);
        Rect list = list();
        theme.drawWell(canvas, list);
        Rect inner = list.inset(1);
        if (rows.isEmpty()) {
            canvas.textWrappedCentered(emptyMessage(), inner, theme.textMuted());
            return;
        }
        int content = rows.size() * row();
        boolean bar = content > inner.height();
        scroll.clamp(content, inner.height());
        Rect rowArea = bar ? new Rect(inner.x(), inner.y(), inner.width() - ScrollState.BAR_WIDTH, inner.height()) : inner;
        Row hovered = null;
        canvas.pushClip(inner);
        for (int i = scroll.offset() / row(); i < rows.size(); i++) {
            int y = inner.y() + i * row() - scroll.offset();
            if (y >= inner.bottom()) {
                break;
            }
            Rect r = new Rect(rowArea.x(), y, rowArea.width(), row());
            boolean over = r.contains(mouseX, mouseY) && inner.contains(mouseX, mouseY) && !scroll.dragging();
            renderRow(canvas, rows.get(i), r, over);
            if (over) {
                hovered = rows.get(i);
            }
        }
        canvas.popClip();
        if (bar) {
            scroll.draw(canvas, theme, ScrollState.track(inner), content, inner.height());
        }
        if (hovered != null) {
            canvas.tooltip(tooltip(hovered), mouseX, mouseY);
        }
    }

    private void renderHeader(Canvas canvas, int mouseX, int mouseY) {
        Theme theme = overlay.theme();
        Rect c = content();
        Rect header = new Rect(c.x(), c.y(), c.width(), HEADER);
        Target target = overlay.target();
        if (target == null) {
            canvas.text(Text.tr("title").getString(), header.x() + 1, header.y() + 4, theme.text(), false);
            return;
        }
        canvas.item(target.stack(), header.x(), header.y());
        canvas.textClipped(target.stack().getHoverName().getString(), header.x() + 19, header.y() + 4,
            header.width() - 20, theme.text(), false);
        if (header.contains(mouseX, mouseY)) {
            List<Component> lines = new ArrayList<>();
            lines.add(target.stack().getHoverName());
            if (!target.existing().isEmpty()) {
                Text.addEnchantmentLines(lines, target.existing());
            }
            lines.add(Text.tr("target.prior_work", target.repairCost()).withStyle(ChatFormatting.GRAY));
            if (target.stacked()) {
                lines.add(Text.tr("plan.stacked").withStyle(ChatFormatting.RED));
            }
            canvas.tooltip(lines, mouseX, mouseY);
        }
    }

    private static Rect levelBar(Rect r, Row row) {
        int bookSpace = row.ownedLevels().isEmpty() ? 0 : 16;
        return new Rect(r.x() + 3 + bookSpace, r.y() + 14, r.width() - 22 - bookSpace, 11);
    }

    private static Rect clearLevel(Rect r) {
        return new Rect(r.right() - 16, r.y() + 14, 13, 11);
    }

    private void renderRow(Canvas canvas, Row row, Rect r, boolean hovered) {
        Theme theme = overlay.theme();
        if (hovered && row.enabled()) {
            canvas.fill(r, theme.rowHover());
        }
        int nameX = r.x() + 3;
        if (!row.ownedLevels().isEmpty()) {
            // Se reserva todo el ancho del icono: la barra empieza después de él.
            canvas.item(overlay.bookIcon(), r.x() + 1, r.y());
            nameX = r.x() + 19;
        }
        int max = row.info().maxLevel();
        int existing = Math.min(row.existing(), max);
        int selected = Math.min(Math.max(row.selected(), existing), max);
        String level = selected + "/" + max;
        int levelWidth = canvas.font().width(level);
        int nameColor = !row.enabled() ? theme.textMuted() : row.info().curse() ? theme.curse() : theme.text();
        canvas.textClipped(row.info().name().getString(), nameX, r.y() + 2,
            Math.max(0, r.right() - nameX - 7 - levelWidth), nameColor, false);
        canvas.text(level, r.right() - 3 - levelWidth, r.y() + 2,
            row.selected() > 0 ? theme.accentText() : theme.textMuted(), false);

        Rect bar = levelBar(r, row);
        if (max > 0 && bar.width() > 0) {
            int empty = Theme.blend(theme.well(), theme.shadow(), 0.26);
            int applied = Theme.blend(theme.well(), 0xFF2868A4, 0.90);
            int planned = Theme.blend(theme.well(), 0xFF28783A, 0.90);
            if (!row.enabled()) {
                applied = Theme.blend(applied, theme.well(), 0.45);
                planned = Theme.blend(planned, theme.well(), 0.65);
            }
            // Una barra completa recibe un único halo violeta, también en encantamientos
            // de nivel único y en objetos que ya tienen su nivel máximo.
            boolean complete = selected == max;
            if (complete) {
                // El resplandor es solo del perímetro: el verde y el azul originales no se tocan.
                // Un píxel de interfaz de halo suave: cabe en cualquier fila, lejos de la ×.
                canvas.outline(new Rect(bar.x() - 1, bar.y() - 1,
                    bar.width() + 2, bar.height() + 2), 0x88A15DE9);
            }
            if (LevelPicker.segmented(bar.width(), max)) {
                for (int i = 1; i <= max; i++) {
                    int left = bar.x() + LevelPicker.boundary(bar.width(), max, i - 1);
                    int right = bar.x() + LevelPicker.boundary(bar.width(), max, i);
                    Rect segment = new Rect(left, bar.y(), right - left, bar.height());
                    canvas.fill(segment, i <= existing ? applied : i <= selected ? planned : empty);
                    canvas.outline(segment, theme.shadow());
                    String label = Integer.toString(i);
                    canvas.textCentered(label, left + segment.width() / 2, bar.y() + 1,
                        i <= selected ? 0xFFFFFFFF : theme.text(), i <= selected);
                }
            } else {
                canvas.fill(bar, empty);
                int filled = LevelPicker.boundary(bar.width(), max, selected);
                if (filled > 0) {
                    canvas.fill(bar.x(), bar.y(), bar.x() + filled, bar.bottom(), planned);
                }
                int already = LevelPicker.boundary(bar.width(), max, existing);
                if (already > 0) {
                    canvas.fill(bar.x(), bar.y(), bar.x() + already, bar.bottom(), applied);
                }
                canvas.outline(bar, theme.shadow());
            }
            if (complete) {
                // Borde brillante continuo sobre toda la barra, sin tapar el número del nivel.
                canvas.outline(bar, 0xFFC795FF);
            }
        }
        Rect clear = clearLevel(r);
        canvas.fill(clear, row.selected() > 0 ? theme.panel() : theme.well());
        canvas.outline(clear, theme.shadow());
        canvas.textCentered("×", clear.x() + clear.width() / 2, clear.y() + 1,
            row.selected() > 0 ? theme.text() : theme.textMuted(), false);
    }

    private Component emptyMessage() {
        Target target = overlay.target();
        if (target == null) {
            return Text.tr("empty.no_item");
        }
        if (target.applicable().isEmpty()) {
            return Text.tr("empty.not_enchantable");
        }
        return Text.tr("empty.no_matches");
    }

    private List<Component> tooltip(Row row) {
        EnchantInfo info = row.info();
        List<Component> lines = new ArrayList<>();
        int shown = row.selected() > 0 ? row.selected() : info.maxLevel();
        lines.add(info.fullName(shown).copy().withStyle(info.curse() ? ChatFormatting.RED : ChatFormatting.WHITE));
        if (info.maxLevel() > 1) {
            lines.add(Text.tr("enchant.max_level", EnchantInfo.levelName(info.maxLevel())).withStyle(ChatFormatting.GRAY));
        }
        lines.add(Text.tr("enchant.book_cost", info.bookMultiplier()).withStyle(ChatFormatting.GRAY));
        if (row.existing() > 0) {
            lines.add((row.maxed() ? Text.tr("enchant.maxed") : Text.tr("enchant.on_item", EnchantInfo.levelName(row.existing())))
                .withStyle(ChatFormatting.GRAY));
        }
        if (!row.ownedLevels().isEmpty()) {
            String levels = row.ownedLevels().stream()
                .map(level -> EnchantInfo.levelName(level).getString())
                .collect(Collectors.joining(", "));
            lines.add(Text.tr("enchant.owned", levels).withStyle(ChatFormatting.GREEN));
        }
        if (row.existing() > 0) {
            lines.add(Text.tr("enchant.bar_existing").withStyle(ChatFormatting.BLUE));
        }
        if (row.conflict() != null) {
            lines.add(Text.tr(row.onItem() ? "enchant.conflict_item" : "enchant.conflict", row.conflict().name())
                .withStyle(ChatFormatting.RED));
        } else if (!row.maxed()) {
            lines.add(Component.empty());
            lines.add(Text.tr("enchant.bar_controls").withStyle(ChatFormatting.GRAY));
            lines.add(Text.tr("enchant.controls").withStyle(ChatFormatting.DARK_GRAY));
            lines.add(Text.tr("enchant.controls_shift").withStyle(ChatFormatting.DARK_GRAY));
        }
        return lines;
    }

    /** Atiende un clic en la lista del panel; devuelve si estaba dentro de la lista. */
    boolean click(double x, double y, MouseButton button, boolean shift) {
        Rect list = list();
        if (!list.contains(x, y)) {
            return false;
        }
        Rect inner = list.inset(1);
        int content = rows.size() * row();
        if (content > inner.height() && button == MouseButton.LEFT
            && scroll.press(x, y, ScrollState.track(inner), content, inner.height())) {
            return true;
        }
        Row row = rowAt(x, y);
        if (row != null && row.enabled() && button != MouseButton.OTHER) {
            int index = (int) ((y - inner.y() + scroll.offset()) / row());
            int width = inner.width() - (content > inner.height() ? ScrollState.BAR_WIDTH : 0);
            Rect r = new Rect(inner.x(), inner.y() + index * row() - scroll.offset(), width, row());
            // La barra de desplazamiento nunca es un control de encantamiento.
            if (!r.contains(x, y)) return true;
            Rect bar = levelBar(r, row);
            int level;
            if (button == MouseButton.LEFT && !shift && clearLevel(r).contains(x, y)) {
                level = 0;
            } else if (button == MouseButton.LEFT && !shift && bar.contains(x, y)) {
                int clicked = LevelPicker.at(x - bar.x(), bar.width(), row.info().maxLevel());
                level = LevelPicker.choose(clicked, row.selected(), row.existing(), row.info().maxLevel());
            } else {
                level = nextLevel(row, button, shift);
            }
            if (level != row.selected()) {
                overlay.setLevel(row.info(), level);
                overlay.playClick();
            }
        }
        return true;
    }

    /** Zona de pantalla de la fila del encantamiento {@code id} tras desplazarla a la vista, o {@code null}. */
    Rect rowRect(String id) {
        Rect inner = list().inset(1);
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).info().id().equals(id)) {
                scroll.reveal(i * row(), (i + 1) * row(), rows.size() * row(), inner.height());
                int width = inner.width() - (rows.size() * row() > inner.height() ? ScrollState.BAR_WIDTH : 0);
                return new Rect(inner.x(), inner.y() + i * row() - scroll.offset(), width, row());
            }
        }
        return null;
    }

    Rect levelBarRect(String id) {
        Rect r = rowRect(id);
        if (r == null) return null;
        return rows.stream().filter(row -> row.info().id().equals(id))
            .findFirst().map(row -> levelBar(r, row)).orElse(null);
    }

    Rect clearLevelRect(String id) {
        Rect r = rowRect(id);
        return r == null ? null : clearLevel(r);
    }

    private Row rowAt(double x, double y) {
        Rect inner = list().inset(1);
        if (!inner.contains(x, y)) {
            return null;
        }
        int index = (int) ((y - inner.y() + scroll.offset()) / row());
        return index >= 0 && index < rows.size() ? rows.get(index) : null;
    }

    /** El clic izquierdo sube el nivel y da la vuelta a ninguno; el derecho lo baja; con Mayús: máximo o ninguno. */
    static int nextLevel(Row row, MouseButton button, boolean shift) {
        int min = row.existing() + 1;
        int max = row.info().maxLevel();
        int current = row.selected();
        if (button == MouseButton.MIDDLE || (button == MouseButton.RIGHT && shift)) {
            return 0;
        }
        if (button == MouseButton.RIGHT) {
            return current == 0 ? max : current <= min ? 0 : current - 1;
        }
        if (shift) {
            return current == max ? 0 : max;
        }
        return current == 0 ? min : current >= max ? 0 : current + 1;
    }

    boolean scroll(double x, double y, double notches) {
        Rect list = list();
        if (!list.contains(x, y)) {
            return false;
        }
        scroll.scroll(notches, row(), rows.size() * row(), list.inset(1).height());
        return true;
    }

    /** Desplaza la lista mientras se arrastra su barra de desplazamiento. */
    void updateDrag(double mouseY) {
        if (!scroll.dragging()) {
            return;
        }
        Rect inner = list().inset(1);
        scroll.drag(mouseY, ScrollState.track(inner), rows.size() * row(), inner.height());
    }

    void stopDrag() {
        scroll.release();
    }

    /** La barra de desplazamiento, o {@code null} mientras caben todas las filas. Gancho para pruebas. */
    Rect scrollbar() {
        Rect inner = list().inset(1);
        return rows.size() * row() > inner.height() ? ScrollState.track(inner) : null;
    }

    int scrollOffset() {
        return scroll.offset();
    }
}

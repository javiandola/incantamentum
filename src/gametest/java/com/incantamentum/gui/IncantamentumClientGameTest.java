package com.incantamentum.gui;

import com.incantamentum.data.EnchantInfo;
import com.incantamentum.plan.PlanView;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Arranca el juego, abre un yunque real con una espada y varios libros, maneja el panel con ratón y
 * teclado y guarda una captura de cada diseño ({@code build/run/clientGameTest/screenshots}).
 */
public final class IncantamentumClientGameTest implements FabricClientGameTest {
    // GLFW y SDL (26.3+) numeran los botones del ratón de forma distinta; la constante vale para cada versión.
    private static final int LEFT = InputConstants.MOUSE_BUTTON_LEFT;
    private static final int RIGHT = InputConstants.MOUSE_BUTTON_RIGHT;

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            //? if >=26.2 {
            singleplayer.getConnection().waitForChunksRender();
            //?} elif >=26.1 {
            /*singleplayer.getClientLevel().waitForChunksRender();
            *///?} else {
            /*singleplayer.getClientWorld().waitForChunksRender();
            *///?}

            // 1920x1080 con escala de interfaz automática deja sitio para un panel a cada lado del yunque.
            context.getInput().resizeWindow(1920, 1080);
            context.waitTicks(2);
            openAnvil(singleplayer);
            context.waitForScreen(AnvilScreen.class);
            context.waitFor(client -> overlay() != null && overlay().target() != null);
            check(!context.computeOnClient(client -> overlay().layout().compact()), "diseño ancho a 1920x1080");
            context.takeScreenshot("wide_start");

            // Clics reales: Mayús + clic elige el nivel máximo y un clic sube el nivel de uno en uno.
            clickRow(context, "minecraft:sharpness", true);
            clickRow(context, "minecraft:unbreaking", true);
            clickRow(context, "minecraft:knockback", false);
            check(context.computeOnClient(client -> level("minecraft:sharpness")) == 5, "Filo V seleccionado");
            check(context.computeOnClient(client -> level("minecraft:knockback")) == 1, "Empuje I seleccionado");
            // La barra nueva elige un nivel directamente y el control × lo borra.
            clickLevel(context, "minecraft:sharpness", 3, 5);
            check(context.computeOnClient(client -> level("minecraft:sharpness")) == 3, "la barra elige Filo III");
            Rect clear = context.computeOnClient(client -> overlay().enchantPanel().clearLevelRect("minecraft:sharpness"));
            click(context, clear.x() + clear.width() / 2, clear.y() + clear.height() / 2, LEFT);
            context.waitTicks(1);
            check(context.computeOnClient(client -> level("minecraft:sharpness")) == 0, "la barra borra la selección");
            clickLevel(context, "minecraft:sharpness", 5, 5);
            check(context.computeOnClient(client -> level("minecraft:sharpness")) == 5, "la barra salta a Filo V");
            clickLevel(context, "minecraft:smite", 5, 5);
            check(context.computeOnClient(client -> level("minecraft:smite")) == 0, "la barra respeta los conflictos");

            // Castigo choca con Filo, así que hacer clic en él no debe hacer nada.
            clickRow(context, "minecraft:smite", false);
            check(context.computeOnClient(client -> level("minecraft:smite")) == 0, "Castigo bloqueado por Filo");

            // Selecciona Saqueo III, Reparación y Aspecto ígneo II + Barrido III con los libros del inventario.
            context.clickScreenButton("Mis libros");
            waitForPlan(context);
            check(context.computeOnClient(client -> level("minecraft:looting")) == 3, "Saqueo III de Mis libros");
            check(context.computeOnClient(client -> overlay().view().plan().withinLimit()), "el plan cabe en supervivencia");
            context.takeScreenshot("wide_plan");

            // «Mis libros» vuelve a poner en el nivel del libro un nivel que el jugador había cambiado.
            clickRow(context, "minecraft:looting", false, RIGHT);
            check(context.computeOnClient(client -> level("minecraft:looting")) == 2, "Saqueo bajado a II");
            context.clickScreenButton("Mis libros");
            waitForPlan(context);
            check(context.computeOnClient(client -> level("minecraft:looting")) == 3, "Mis libros restaura Saqueo III");

            // Un clic en un hueco del panel con un objeto en el cursor no puede soltar el objeto. El yunque
            // suelta lo que lleva el ratón si se suelta el botón fuera de su ventana: el evento no debe llegarle.
            setCarried(singleplayer, new ItemStack(Items.DIAMOND));
            context.waitFor(client -> !client.player.containerMenu.getCarried().isEmpty());
            Rect panel = context.computeOnClient(client -> overlay().layout().left());
            click(context, panel.x() + 3, panel.y() + 3, LEFT);
            context.waitTicks(3);
            check(singleplayer.getServer().computeOnServer(server ->
                server.getPlayerList().getPlayers().get(0).containerMenu.getCarried().is(Items.DIAMOND)), "se conserva el objeto del cursor");
            setCarried(singleplayer, ItemStack.EMPTY);
            context.waitFor(client -> client.player.containerMenu.getCarried().isEmpty());

            // Pasar el ratón por un paso muestra sus detalles.
            Rect step = context.computeOnClient(client -> overlay().planPanel().stepRect(0));
            moveTo(context, step.x() + step.width() / 2, step.y() + step.height() / 2);
            context.waitTicks(2);
            context.takeScreenshot("wide_step_tooltip");

            // Escribir en el buscador: la «e» no debe cerrar el yunque ni los números deben mover objetos.
            Rect search = context.computeOnClient(client -> overlay().enchantPanel().searchBox());
            click(context, search.x() + 10, search.y() + 8, LEFT);
            context.getInput().typeChars("sweep 1");
            context.waitTicks(2);
            context.waitForScreen(AnvilScreen.class);
            String searchState = context.computeOnClient(client -> "text='" + overlay().searchText() + "' focused="
                + overlay().search().isFocused() + " screenFocus=" + overlay().screen().getFocused());
            check(context.computeOnClient(client -> overlay().searchText()).equals("sweep 1"), "texto de búsqueda escrito, obtenido " + searchState);
            context.takeScreenshot("wide_search");
            context.runOnClient(client -> overlay().search().setValue(""));

            // Completar el primer paso (hasta donde el plan puede saberlo) pasa el resaltado al siguiente.
            giveStepOutput(context, singleplayer, 0);
            context.waitFor(client -> overlay().progress() != null && overlay().progress().done(0));
            context.takeScreenshot("wide_progress");

            // Una ventana pequeña pasa al diseño con pestañas y el yunque desplazado a un lado.
            context.getInput().resizeWindow(854, 480);
            context.waitTicks(3);
            check(context.computeOnClient(client -> overlay().layout().compact()), "diseño compacto a 854x480");
            context.takeScreenshot("compact_enchantments");

            // Arrastrar la barra de desplazamiento mueve la lista y soltar el botón termina el arrastre.
            Rect bar = context.computeOnClient(client -> overlay().enchantPanel().scrollbar());
            check(bar != null, "barra de desplazamiento en la lista a 854x480");
            int barX = bar.x() + bar.width() / 2;
            moveTo(context, barX, bar.y() + 2);
            context.getInput().holdMouse(LEFT);
            context.waitTicks(1);
            moveTo(context, barX, bar.bottom() - 1);
            context.waitTicks(2);
            int scrolled = context.computeOnClient(client -> overlay().enchantPanel().scrollOffset());
            check(scrolled > 0, "arrastrar la barra desplaza la lista");
            context.takeScreenshot("compact_scrolled");
            context.getInput().releaseMouse(LEFT);
            context.waitTicks(1);
            moveTo(context, barX, bar.y() + 2);
            context.waitTicks(2);
            check(context.computeOnClient(client -> overlay().enchantPanel().scrollOffset()) == scrolled, "el arrastre termina al soltar");

            Rect tabs = context.computeOnClient(client -> overlay().layout().tabs());
            click(context, tabs.x() + tabs.width() * 3 / 4 - 9, tabs.y() + 8, LEFT);
            context.waitTicks(2);
            context.takeScreenshot("compact_plan");

            // Ocultar y volver a mostrar.
            context.clickScreenButton("×");
            context.waitFor(client -> !overlay().layout().visible());
            context.takeScreenshot("collapsed");
            Rect tab = context.computeOnClient(client -> overlay().layout().collapsedTab());
            click(context, tab.x() + tab.width() / 2, tab.y() + tab.height() / 2, LEFT);
            context.waitFor(client -> overlay().layout().visible());
        }
    }

    private static AnvilOverlay overlay() {
        return AnvilOverlay.current();
    }

    private static int level(String id) {
        for (Map.Entry<EnchantInfo, Integer> entry : overlay().wanted().entrySet()) {
            if (entry.getKey().id().equals(id)) {
                return entry.getValue();
            }
        }
        return 0;
    }

    private static void check(boolean condition, String what) {
        if (!condition) {
            throw new AssertionError("Se esperaba: " + what);
        }
    }

    /** Coloca un yunque junto al jugador, lo abre y pone una espada de diamante en la primera ranura. */
    private static void openAnvil(TestSingleplayerContext singleplayer) {
        singleplayer.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            HolderGetter<Enchantment> enchantments = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            player.getInventory().add(book(enchantments, Map.of(Enchantments.LOOTING, 3)));
            player.getInventory().add(book(enchantments, Map.of(Enchantments.MENDING, 1)));
            player.getInventory().add(book(enchantments, Map.of(Enchantments.SHARPNESS, 4)));
            Map<ResourceKey<Enchantment>, Integer> pair = new LinkedHashMap<>();
            pair.put(Enchantments.FIRE_ASPECT, 2);
            pair.put(Enchantments.SWEEPING_EDGE, 3);
            player.getInventory().add(book(enchantments, pair));
            player.experienceLevel = 30;
            BlockPos pos = player.blockPosition().east(2);
            player.level().setBlockAndUpdate(pos, Blocks.ANVIL.defaultBlockState());
            player.openMenu(new SimpleMenuProvider((id, inventory, p) ->
                new AnvilMenu(id, inventory, ContainerLevelAccess.create(player.level(), pos)), Component.translatable("container.repair")));
            player.containerMenu.getSlot(AnvilMenu.INPUT_SLOT).set(new ItemStack(Items.DIAMOND_SWORD));
            player.containerMenu.broadcastChanges();
        });
    }

    private static ItemStack book(HolderGetter<Enchantment> enchantments, Map<ResourceKey<Enchantment>, Integer> levels) {
        return enchant(new ItemStack(Items.ENCHANTED_BOOK), enchantments, levels);
    }

    private static ItemStack enchant(ItemStack stack, HolderGetter<Enchantment> enchantments, Map<ResourceKey<Enchantment>, Integer> levels) {
        EnchantmentHelper.updateEnchantments(stack, mutable ->
            levels.forEach((key, level) -> mutable.set(enchantments.getOrThrow(key), level)));
        return stack;
    }

    private record StepOutput(boolean sword, Map<String, Integer> levels) {
    }

    /** Da al jugador el objeto que produce el paso {@code index}, como si acabara de hacerlo. */
    private static void giveStepOutput(ClientGameTestContext context, TestSingleplayerContext singleplayer, int index) {
        StepOutput output = context.computeOnClient(client -> {
            PlanView.Step step = overlay().view().steps().get(index);
            Map<String, Integer> levels = new LinkedHashMap<>();
            step.output().enchantments().forEach((info, level) -> levels.put(info.id(), level));
            return new StepOutput(step.output().target(), levels);
        });
        singleplayer.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            HolderGetter<Enchantment> enchantments = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            Map<ResourceKey<Enchantment>, Integer> keys = new LinkedHashMap<>();
            output.levels().forEach((id, level) -> keys.put(ResourceKey.create(Registries.ENCHANTMENT, identifier(id)), level));
            ItemStack base = new ItemStack(output.sword() ? Items.DIAMOND_SWORD : Items.ENCHANTED_BOOK);
            player.getInventory().add(enchant(base, enchantments, keys));
            player.containerMenu.broadcastChanges();
        });
    }

    private static Identifier identifier(String id) {
        return Identifier.parse(id);
    }

    private static void waitForPlan(ClientGameTestContext context) {
        context.waitFor(client -> overlay().view() != null && !overlay().planning());
    }

    /** Pone {@code stack} en el cursor del jugador (el objeto que lleva el ratón en el menú abierto). */
    private static void setCarried(TestSingleplayerContext singleplayer, ItemStack stack) {
        singleplayer.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            player.containerMenu.setCarried(stack);
            player.containerMenu.broadcastChanges();
        });
    }

    private static void clickRow(ClientGameTestContext context, String id, boolean shift) {
        clickRow(context, id, shift, LEFT);
    }

    private static void clickRow(ClientGameTestContext context, String id, boolean shift, int button) {
        Rect row = context.computeOnClient(client -> overlay().enchantPanel().rowRect(id));
        check(row != null, "una fila para " + id);
        if (shift) {
            context.getInput().holdShift();
        }
        click(context, row.x() + row.width() / 2, row.y() + 6, button);
        if (shift) {
            context.getInput().releaseShift();
        }
        context.waitTicks(1);
    }

    private static void clickLevel(ClientGameTestContext context, String id, int wanted, int max) {
        Rect bar = context.computeOnClient(client -> overlay().enchantPanel().levelBarRect(id));
        check(bar != null, "barra de niveles para " + id);
        int x = bar.x() + (LevelPicker.boundary(bar.width(), max, wanted - 1)
            + LevelPicker.boundary(bar.width(), max, wanted)) / 2;
        click(context, x, bar.y() + bar.height() / 2, LEFT);
        context.waitTicks(1);
    }

    private static void moveTo(ClientGameTestContext context, int guiX, int guiY) {
        double scale = context.computeOnClient(client ->
            (double) client.getWindow().getScreenWidth() / client.getWindow().getGuiScaledWidth());
        context.getInput().setCursorPos(guiX * scale + scale / 2, guiY * scale + scale / 2);
    }

    private static void click(ClientGameTestContext context, int guiX, int guiY, int button) {
        moveTo(context, guiX, guiY);
        context.getInput().pressMouse(button);
        context.waitTicks(1);
    }
}

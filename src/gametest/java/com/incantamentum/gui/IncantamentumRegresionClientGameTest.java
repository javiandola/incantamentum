package com.incantamentum.gui;

import com.incantamentum.data.EnchantInfo;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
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

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Segunda prueba de cliente: el caso de regresión del casco de diamante verificado por Javier
 * (27 niveles y 351 XP en modo «Menos niveles»), con libros nuevos y separados, y las
 * comprobaciones visuales del selector: verde igual en un nivel parcial y en el máximo, borde
 * violeta sin teñir el interior, azul para lo que ya está en el objeto y alternancia en niveles
 * únicos. También comprueba los textos en castellano, el botón «Limpiar», la falta de libros,
 * los conflictos y el objeto con encantamientos existentes.
 */
public final class IncantamentumRegresionClientGameTest implements FabricClientGameTest {
    private static final int LEFT = InputConstants.MOUSE_BUTTON_LEFT;

    @Override
    public void runTest(ClientGameTestContext context) {
        // Esta prueba se juega en Español (España) para comprobar los textos oficiales del juego.
        context.runOnClient(client -> {
            client.getLanguageManager().setSelected("es_es");
            client.options.languageCode = "es_es";
        });
        context.runOnClient(client -> client.reloadResourcePacks());
        context.waitFor(client -> Component.translatable("enchantment.minecraft.protection").getString().equals("Protección"));
        comprobarNombresOficiales(context);

        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();

            context.getInput().resizeWindow(1920, 1080);
            context.waitTicks(2);

            // ---- Escenario A: casco con Protección II ya presente, sin libros en el inventario.
            openAnvil(singleplayer, Items.DIAMOND_HELMET, Map.of(Enchantments.PROTECTION, 2));
            context.waitForScreen(AnvilScreen.class);
            context.waitFor(client -> overlay() != null && overlay().target() != null
                && !overlay().target().existing().isEmpty());
            check(context.computeOnClient(client -> existingLevel("minecraft:protection")) == 2,
                "Protección II ya está en el casco");
            check(!context.computeOnClient(client -> buttonActive("Mis libros")),
                "sin libros en el inventario, «Mis libros» está desactivado");
            Muestra azul = muestra(context, "minecraft:protection", 4, 1, "regresion_existente_azul");
            comprobarAzul(azul);

            // Un clic en el tramo 1 no puede reducir lo que ya está en el objeto.
            clickLevel(context, "minecraft:protection", 1, 4);
            check(context.computeOnClient(client -> level("minecraft:protection")) == 0,
                "el nivel existente no se selecciona ni se reduce");
            // El tramo 3 sí: es una mejora por encima de lo existente.
            clickLevel(context, "minecraft:protection", 3, 4);
            check(context.computeOnClient(client -> level("minecraft:protection")) == 3,
                "la barra elige Protección III");

            // El plan avisa de que falta un libro, aunque no haya ninguno en el inventario.
            waitForPlan(context);
            check(context.computeOnClient(client -> overlay().view().missingBooks()) == 1,
                "el plan indica que falta un libro");

            // La Protección del objeto bloquea Protección contra el fuego.
            clickRow(context, "minecraft:fire_protection", true);
            check(context.computeOnClient(client -> level("minecraft:fire_protection")) == 0,
                "Protección contra el fuego está bloqueada por la Protección existente");

            // El botón «Limpiar» quita la selección, pero no el encantamiento real del objeto.
            context.clickScreenButton("Limpiar");
            context.waitTicks(2);
            check(context.computeOnClient(client -> level("minecraft:protection")) == 0,
                "«Limpiar» vacía la selección");
            check(context.computeOnClient(client -> existingLevel("minecraft:protection")) == 2,
                "«Limpiar» no toca los encantamientos reales del casco");

            // ---- Escenario B: casco de diamante nuevo y los cinco libros nuevos del caso de regresión.
            setInput(singleplayer, Items.DIAMOND_HELMET, Map.of());
            context.waitFor(client -> overlay() != null && overlay().target() != null
                && overlay().target().existing().isEmpty());
            check(!context.computeOnClient(client -> buttonActive("Mis libros")),
                "sigue sin libros: «Mis libros» desactivado");
            giveRegressionBooks(singleplayer);
            context.waitFor(client -> overlay().ownedLevels().keySet().stream()
                .anyMatch(info -> info.id().equals("minecraft:mending")));
            context.waitFor(client -> buttonActive("Mis libros"));

            context.clickScreenButton("Mis libros");
            waitForPlan(context);
            check(level(context, "minecraft:protection") == 4, "Mis libros: Protección IV");
            check(level(context, "minecraft:respiration") == 3, "Mis libros: Respiración III");
            check(level(context, "minecraft:unbreaking") == 3, "Mis libros: Irrompibilidad III");
            check(level(context, "minecraft:aqua_affinity") == 1, "Mis libros: Afinidad acuática I");
            check(level(context, "minecraft:mending") == 1, "Mis libros: Reparación I");

            check(context.computeOnClient(client -> overlay().view().plan().optimal()), "plan exacto");
            int niveles = context.computeOnClient(client -> (int) overlay().view().plan().totalLevels());
            long xp = context.computeOnClient(client -> overlay().view().plan().totalExperience());
            check(niveles == 27, "27 niveles en total; obtenido: " + niveles);
            check(xp == 351, "351 XP en total; obtenido: " + xp);
            check(context.computeOnClient(client -> overlay().view().plan().withinLimit()),
                "todos los pasos caben en supervivencia");
            check(context.computeOnClient(client -> overlay().view().plan().maxStepLevels() <= 39),
                "ningún paso llega a 40 niveles");
            apartarCursor(context);
            context.waitTicks(1);
            context.takeScreenshot("regresion_casco_plan");

            // Alternancia de un encantamiento de nivel único: un clic quita, otro clic vuelve a poner.
            clickLevel(context, "minecraft:mending", 1, 1);
            check(level(context, "minecraft:mending") == 0, "nivel único: la barra desactiva Reparación");
            clickLevel(context, "minecraft:mending", 1, 1);
            check(level(context, "minecraft:mending") == 1, "nivel único: la barra vuelve a activar Reparación");

            // Bajamos Irrompibilidad a 2/3 para comparar un máximo (Protección 4/4) con un parcial.
            clickLevel(context, "minecraft:unbreaking", 2, 3);
            check(level(context, "minecraft:unbreaking") == 2, "Irrompibilidad baja a 2/3");
            waitForPlan(context);
            check(context.computeOnClient(client -> overlay().view().plan().withinLimit()),
                "el plan modificado sigue cabiendo");
            comprobarColores(context);
            capturaCompacta(context);
        }
    }

    // ---------------------------------------------------------------- comprobaciones de texto y color

    /** Los nombres de los encantamientos son los oficiales de Minecraft en Español (España). */
    private static void comprobarNombresOficiales(ClientGameTestContext context) {
        Map<String, String> esperados = Map.of(
            "enchantment.minecraft.protection", "Protección",
            "enchantment.minecraft.respiration", "Respiración",
            "enchantment.minecraft.unbreaking", "Irrompibilidad",
            "enchantment.minecraft.aqua_affinity", "Afinidad acuática",
            "enchantment.minecraft.mending", "Reparación");
        esperados.forEach((clave, nombre) -> {
            String visto = context.computeOnClient(client -> Component.translatable(clave).getString());
            check(nombre.equals(visto), nombre + " (obtenido: " + visto + ")");
        });
    }

    /** Color interior de un tramo y de la fila justo encima de la barra, medidos en una captura. */
    private record Muestra(int interior, int borde) {
    }

    /**
     * Revela la fila {@code id}, espera un par de fotogramas, toma una captura y mide dos píxeles:
     * el interior del tramo indicado (lejos del número y de los bordes) y la fila justo encima de
     * la barra, donde se dibuja el halo de los niveles completos.
     */
    private static Muestra muestra(ClientGameTestContext context, String id, int max, int segmento, String captura) {
        PanelBox caja = context.computeOnClient(client -> barBox(id, max, segmento));
        check(caja != null, "barra visible de " + id);
        apartarCursor(context);
        context.waitTicks(2);
        Path imagen = context.takeScreenshot(captura);
        context.waitTicks(1);
        return new Muestra(
            sample(context, imagen, caja.segmentX(), caja.sampleY()),
            sample(context, imagen, caja.centerX(), caja.top() - 1));
    }

    /** Deja el puntero en la esquina para que las capturas salgan sin resaltados ni herramientas flotantes. */
    private static void apartarCursor(ClientGameTestContext context) {
        moveTo(context, 2, 2);
        context.waitTicks(1);
    }

    /** Lo que ya está en el objeto se pinta en azul: el canal azul queda por encima del verde. */
    private static void comprobarAzul(Muestra azul) {
        int r = (azul.interior() >> 16) & 0xFF;
        int g = (azul.interior() >> 8) & 0xFF;
        int b = azul.interior() & 0xFF;
        check(b > g && g > r, "relleno azul del nivel existente (r=" + r + " g=" + g + " b=" + b + ")");
    }

    /**
     * El máximo (Protección 4/4, Reparación 1/1, Afinidad acuática 1/1) conserva exactamente el
     * mismo verde que el parcial (Irrompibilidad 2/3) y añade un borde violeta por fuera, sin teñir
     * el interior.
     */
    private static void comprobarColores(ClientGameTestContext context) {
        Muestra proteccion = muestra(context, "minecraft:protection", 4, 1, "regresion_proteccion_maxima");
        Muestra irrompibilidad = muestra(context, "minecraft:unbreaking", 3, 1, "regresion_irrompibilidad_parcial");
        Muestra reparacion = muestra(context, "minecraft:mending", 1, 1, "regresion_reparacion_unico");
        Muestra afinidad = muestra(context, "minecraft:aqua_affinity", 1, 1, "regresion_afinidad_unico");

        int verdeMaximo = proteccion.interior();
        int verdeParcial = irrompibilidad.interior();
        check(verdeMaximo == verdeParcial,
            String.format("mismo verde en el máximo (%08X) y en el parcial (%08X)", verdeMaximo, verdeParcial));
        check(verdeMaximo == reparacion.interior(), "mismo verde en un nivel único completo (Reparación)");
        check(verdeMaximo == afinidad.interior(), "mismo verde en un nivel único completo (Afinidad acuática)");
        int gCanal = (verdeParcial >> 8) & 0xFF;
        int bCanal = verdeParcial & 0xFF;
        check(gCanal > bCanal, "el relleno planificado es verde (g=" + gCanal + " b=" + bCanal + ")");

        // Fila justo por encima de la barra: el máximo lleva el halo violeta; el parcial no.
        check(proteccion.borde() != irrompibilidad.borde(), "el máximo lleva borde propio encima de la barra");
        check(violeta(proteccion.borde()), "el borde del máximo es violeta (" + String.format("%08X", proteccion.borde()) + ")");
        check(violeta(reparacion.borde()), "el nivel único completo también lleva borde violeta");
        check(violeta(afinidad.borde()), "el nivel único completo también lleva borde violeta");
        check(!violeta(irrompibilidad.borde()),
            "el parcial no lleva borde violeta (" + String.format("%08X", irrompibilidad.borde()) + ")");
    }

    /** Ventana pequeña: el diseño pasa a pestañas y la captura queda en castellano. */
    private static void capturaCompacta(ClientGameTestContext context) {
        context.getInput().resizeWindow(854, 480);
        context.waitTicks(3);
        check(context.computeOnClient(client -> overlay().layout().compact()), "diseño compacto a 854x480");
        Rect tabs = context.computeOnClient(client -> overlay().layout().tabs());
        click(context, tabs.x() + tabs.width() / 4, tabs.y() + 8, LEFT);
        apartarCursor(context);
        context.waitTicks(2);
        context.takeScreenshot("regresion_compacto_encantamientos");
        click(context, tabs.x() + tabs.width() * 3 / 4 - 9, tabs.y() + 8, LEFT);
        apartarCursor(context);
        context.waitTicks(2);
        context.takeScreenshot("regresion_compacto_plan");
    }

    private static boolean violeta(int argb) {
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        return b > g + 25 && r > g + 10;
    }

    /** Caja de una barra de niveles en coordenadas GUI, con el tramo que se va a muestrear. */
    private record PanelBox(int x, int y, int width, int height, int max, int segment) {
        int top() {
            return y;
        }

        int centerX() {
            return x + width / 2;
        }

        /** 3 px a la derecha del inicio del tramo: dentro del relleno y lejos del número y su sombra. */
        int segmentX() {
            return x + LevelPicker.boundary(width, max, segment - 1) + 3;
        }

        /** Última fila interior de la barra (la penúltima queda ocupada por el número). */
        int sampleY() {
            return y + height - 2;
        }
    }

    private static PanelBox barBox(String id, int max, int segment) {
        Rect bar = overlay().enchantPanel().levelBarRect(id);
        return bar == null ? null : new PanelBox(bar.x(), bar.y(), bar.width(), bar.height(), max, segment);
    }

    private static int sample(ClientGameTestContext context, Path screenshot, int guiX, int guiY) {
        int scale = context.computeOnClient(client ->
            client.getWindow().getScreenWidth() / client.getWindow().getGuiScaledWidth());
        int px = Math.clamp(guiX * scale + scale / 2, 0, 100000);
        int py = Math.clamp(guiY * scale + scale / 2, 0, 100000);
        try (NativeImage image = NativeImage.read(Files.newInputStream(screenshot))) {
            return image.getPixel(px, py) | 0xFF000000;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // ---------------------------------------------------------------- utilidades de la prueba

    private static AnvilOverlay overlay() {
        return AnvilOverlay.current();
    }

    private static int level(ClientGameTestContext context, String id) {
        return context.computeOnClient(client -> level(id));
    }

    private static int level(String id) {
        for (Map.Entry<EnchantInfo, Integer> entry : overlay().wanted().entrySet()) {
            if (entry.getKey().id().equals(id)) {
                return entry.getValue();
            }
        }
        return 0;
    }

    private static int existingLevel(String id) {
        for (Map.Entry<EnchantInfo, Integer> entry : overlay().target().existing().entrySet()) {
            if (entry.getKey().id().equals(id)) {
                return entry.getValue();
            }
        }
        return 0;
    }

    private static boolean buttonActive(String label) {
        for (GuiEventListener child : overlay().screen().children()) {
            if (child instanceof AbstractWidget widget && widget.getMessage().getString().equals(label)) {
                return widget.active;
            }
        }
        return false;
    }

    private static void check(boolean condition, String what) {
        if (!condition) {
            throw new AssertionError("Se esperaba: " + what);
        }
    }

    private static void waitForPlan(ClientGameTestContext context) {
        context.waitFor(client -> overlay().view() != null && !overlay().planning());
    }

    /** Coloca un yunque junto al jugador, lo abre y pone el objeto (con sus encantamientos) en la primera ranura. */
    private static void openAnvil(TestSingleplayerContext singleplayer, net.minecraft.world.item.Item item,
                                  Map<ResourceKey<Enchantment>, Integer> levels) {
        singleplayer.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            BlockPos pos = player.blockPosition().east(2);
            player.level().setBlockAndUpdate(pos, Blocks.ANVIL.defaultBlockState());
            player.openMenu(new SimpleMenuProvider((id, inventory, p) ->
                new AnvilMenu(id, inventory, ContainerLevelAccess.create(player.level(), pos)), Component.translatable("container.repair")));
            putInput(server, player, item, levels);
        });
    }

    private static void setInput(TestSingleplayerContext singleplayer, net.minecraft.world.item.Item item,
                                 Map<ResourceKey<Enchantment>, Integer> levels) {
        singleplayer.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            putInput(server, player, item, levels);
        });
    }

    private static void putInput(net.minecraft.server.MinecraftServer server, ServerPlayer player,
                                 net.minecraft.world.item.Item item, Map<ResourceKey<Enchantment>, Integer> levels) {
        HolderGetter<Enchantment> enchantments = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        ItemStack stack = new ItemStack(item);
        if (!levels.isEmpty()) {
            EnchantmentHelper.updateEnchantments(stack, mutable ->
                levels.forEach((key, level) -> mutable.set(enchantments.getOrThrow(key), level)));
        }
        player.containerMenu.getSlot(AnvilMenu.INPUT_SLOT).set(stack);
        player.containerMenu.broadcastChanges();
    }

    /** Los cinco libros nuevos y separados del caso de regresión. */
    private static void giveRegressionBooks(TestSingleplayerContext singleplayer) {
        singleplayer.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            HolderGetter<Enchantment> enchantments = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            giveBook(player, enchantments, Enchantments.PROTECTION, 4);
            giveBook(player, enchantments, Enchantments.RESPIRATION, 3);
            giveBook(player, enchantments, Enchantments.UNBREAKING, 3);
            giveBook(player, enchantments, Enchantments.AQUA_AFFINITY, 1);
            giveBook(player, enchantments, Enchantments.MENDING, 1);
            player.containerMenu.broadcastChanges();
        });
    }

    private static void giveBook(ServerPlayer player, HolderGetter<Enchantment> enchantments,
                                 ResourceKey<Enchantment> enchantment, int level) {
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        EnchantmentHelper.updateEnchantments(book, mutable -> mutable.set(enchantments.getOrThrow(enchantment), level));
        player.getInventory().add(book);
    }

    private static void clickRow(ClientGameTestContext context, String id, boolean shift) {
        Rect row = context.computeOnClient(client -> overlay().enchantPanel().rowRect(id));
        check(row != null, "una fila para " + id);
        if (shift) {
            context.getInput().holdShift();
        }
        click(context, row.x() + row.width() / 2, row.y() + 6, LEFT);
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

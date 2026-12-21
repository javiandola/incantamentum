package com.incantamentum.gui;

import com.incantamentum.data.EnchantInfo;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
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
import net.minecraft.client.gui.screens.inventory.AnvilScreen;

import java.util.Map;

/**
 * Tercera prueba de cliente: el mod es de cliente, así que se conecta a un servidor dedicado
 * (Fabric, sin la lógica del mod en el lado servidor) y comprueba que el panel del yunque, la
 * selección y el plan funcionan igual. No sustituye a una prueba en Realms ni en un servidor
 * vanilla externo, que no se han hecho.
 */
public final class IncantamentumServidorDedicadoClientGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.runOnClient(client -> {
            client.getLanguageManager().setSelected("es_es");
            client.options.languageCode = "es_es";
        });
        context.runOnClient(client -> client.reloadResourcePacks());
        context.waitFor(client -> Component.translatable("enchantment.minecraft.protection").getString().equals("Protección"));
        context.getInput().resizeWindow(1920, 1080);

        try (TestDedicatedServerContext server = context.worldBuilder().createServer()) {
            try (TestDedicatedServerConnection connection = server.connect()) {
                connection.waitForChunksRender();
                context.waitTicks(2);

                server.runOnServer(s -> {
                    ServerPlayer player = s.getPlayerList().getPlayers().get(0);
                    // El mundo de prueba se comparte entre pruebas: se parte de un inventario vacío.
                    player.getInventory().clearContent();
                    HolderGetter<Enchantment> enchantments = s.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
                    ItemStack libro = new ItemStack(Items.ENCHANTED_BOOK);
                    EnchantmentHelper.updateEnchantments(libro, mutable ->
                        mutable.set(enchantments.getOrThrow(Enchantments.PROTECTION), 4));
                    player.getInventory().add(libro);
                    BlockPos pos = player.blockPosition().east(2);
                    player.level().setBlockAndUpdate(pos, Blocks.ANVIL.defaultBlockState());
                    player.openMenu(new SimpleMenuProvider((id, inventory, p) ->
                        new AnvilMenu(id, inventory, ContainerLevelAccess.create(player.level(), pos)),
                        Component.translatable("container.repair")));
                    player.containerMenu.getSlot(AnvilMenu.INPUT_SLOT).set(new ItemStack(Items.DIAMOND_HELMET));
                    player.containerMenu.broadcastChanges();
                });

                context.waitForScreen(AnvilScreen.class);
                context.waitFor(client -> overlay() != null && overlay().target() != null);
                // El archivo de configuración del entorno de pruebas se comparte entre pruebas: si
                // hay selecciones recordadas para el casco, se limpian antes de usar «Mis libros».
                context.waitFor(client -> overlay().target() != null);
                context.waitTicks(2);
                if (context.computeOnClient(client -> buttonActive("Limpiar"))) {
                    context.clickScreenButton("Limpiar");
                    context.waitTicks(2);
                }
                context.waitFor(client -> buttonActive("Mis libros"));
                context.clickScreenButton("Mis libros");
                context.waitFor(client -> overlay().view() != null && !overlay().planning());

                int nivel = context.computeOnClient(client -> {
                    for (Map.Entry<EnchantInfo, Integer> entry : overlay().wanted().entrySet()) {
                        if (entry.getKey().id().equals("minecraft:protection")) {
                            return entry.getValue();
                        }
                    }
                    return 0;
                });
                check(nivel == 4, "Protección IV seleccionada con el libro del inventario; obtenido: " + nivel);
                long niveles = context.computeOnClient(client -> overlay().view().plan().totalLevels());
                long xp = context.computeOnClient(client -> overlay().view().plan().totalExperience());
                check(context.computeOnClient(client -> overlay().view().plan().withinLimit()),
                    "el plan cabe en supervivencia");
                check(niveles == 4, "4 niveles en total; obtenido: " + niveles);
                check(xp == 40, "40 XP en total; obtenido: " + xp);
                context.waitTicks(2);
                context.takeScreenshot("servidor_dedicado_plan");
            }
        }
    }

    private static AnvilOverlay overlay() {
        return AnvilOverlay.current();
    }

    private static boolean buttonActive(String label) {
        for (var child : overlay().screen().children()) {
            if (child instanceof net.minecraft.client.gui.components.AbstractWidget widget
                && widget.getMessage().getString().equals(label)) {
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
}

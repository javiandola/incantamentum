package com.incantamentum;

import com.incantamentum.data.Config;
import com.incantamentum.data.EnchantCatalog;
import com.incantamentum.gui.AnvilOverlay;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Incantamentum implements ClientModInitializer {
    public static final String MOD_ID = "incantamentum";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register(AnvilOverlay::onScreenInit);
        // Los encantamientos son datos: cada mundo o servidor tiene su propio registro.
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> EnchantCatalog.invalidate());
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> Config.get().saveIfDirty());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            EnchantCatalog.invalidate();
            Config.get().saveIfDirty();
        });
    }
}

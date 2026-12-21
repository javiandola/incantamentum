package com.incantamentum.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Posición y tamaño de la ventana de una pantalla de contenedor. Estos campos se llaman igual en la versión soportada. */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    @Accessor("leftPos")
    int incantamentum$getLeftPos();

    @Accessor("leftPos")
    void incantamentum$setLeftPos(int leftPos);

    @Accessor("topPos")
    int incantamentum$getTopPos();

    @Accessor("imageWidth")
    int incantamentum$getImageWidth();

    @Accessor("imageHeight")
    int incantamentum$getImageHeight();
}

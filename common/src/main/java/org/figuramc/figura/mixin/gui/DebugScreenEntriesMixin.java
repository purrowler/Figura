package org.figuramc.figura.mixin.gui;

import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import org.figuramc.figura.gui.widgets.DebugEntryFigura;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugScreenEntries.class)
public class DebugScreenEntriesMixin {
    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void figura$registerDebugEntry(WritableRegistry<DebugScreenEntry> registry, CallbackInfo ci) {
        Registry.register(registry, DebugEntryFigura.KEY, new DebugEntryFigura());
    }
}

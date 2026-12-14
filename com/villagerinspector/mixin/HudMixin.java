package com.villagerinspector.mixin;

import com.villagerinspector.VillagerInspectorClient;
import com.villagerinspector.client.render.VillagerHudOverlay;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class HudMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void villagerinspector$onExtractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker, CallbackInfo ci) {
        try {
            if (VillagerInspectorClient.isHudEnabled()) {
                VillagerHudOverlay.render(extractor, deltaTracker.getGameTimeDeltaTicks());
            }
        } catch (Throwable ignored) {
        }
    }
}

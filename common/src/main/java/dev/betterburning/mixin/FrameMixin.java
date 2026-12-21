package dev.betterburning.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.renderer.GameRenderer.class)
abstract class FrameMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void betterburning$begin(CallbackInfo ci) {
        dev.betterburning.FireAtlas.begin();
    }
}

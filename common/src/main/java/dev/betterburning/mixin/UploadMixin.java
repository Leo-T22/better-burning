package dev.betterburning.mixin;

import dev.betterburning.FireAtlas;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FeatureRenderDispatcher.class)
abstract class UploadMixin {
    @Inject(method="prepareFrame",at=@At("HEAD"))
    private void betterburning$upload(CallbackInfoReturnable<?> ci) { FireAtlas.upload(); }
}

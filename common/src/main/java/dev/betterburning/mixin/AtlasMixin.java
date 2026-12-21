package dev.betterburning.mixin;

import dev.betterburning.FireAtlas;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class AtlasMixin {
    @Inject(method="renderFrame",at=@At("HEAD"))
    private void betterburning$begin(CallbackInfo ci) { FireAtlas.begin(); }
}

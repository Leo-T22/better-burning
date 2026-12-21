package dev.betterburning.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.mojang.blaze3d.platform.NativeImage;
import dev.betterburning.Coverage;
import org.spongepowered.asm.mixin.Unique;

@Mixin(net.minecraft.client.renderer.texture.SimpleTexture.class)
abstract class SimpleTextureMixin implements Coverage.Source {
    @Unique private Coverage betterburning$mask;

    @Inject(method = "doLoad", at = @At("HEAD"))
    private void betterburning$readSimpleTexture(NativeImage image, boolean blur, boolean clamp, CallbackInfo ci) {
        betterburning$mask = new Coverage(image);
    }

    public Coverage betterburning$coverage() { return betterburning$mask; }
}

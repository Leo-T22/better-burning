package dev.betterburning.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.betterburning.Mesh;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "software.bernie.geckolib.renderer.GeoRenderer", remap = false)
interface GeoPartMixin {
    @Inject(method = "renderCubesOfBone", at = @At("HEAD"), require = 0)
    private void betterburning$start(PoseStack pose, @Coerce Object bone, VertexConsumer out,
                                     int light, int overlay, int color, CallbackInfo ci) {
        Mesh.select(out, bone);
    }

    @Inject(method = "renderCubesOfBone", at = @At("RETURN"), require = 0)
    private void betterburning$end(PoseStack pose, @Coerce Object bone, VertexConsumer out,
                                   int light, int overlay, int color, CallbackInfo ci) {
        Mesh.select(out, null);
    }
}

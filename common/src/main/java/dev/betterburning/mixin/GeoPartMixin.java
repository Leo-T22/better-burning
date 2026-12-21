package dev.betterburning.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.betterburning.Mesh;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;


@Pseudo
@Mixin(targets = "software.bernie.geckolib.renderer.GeoEntityRenderer", remap = false)
abstract class GeoPartMixin {
    // Forge 1.20.1 ships Mixin 0.8.5, which cannot inject into the GeoRenderer interface.
    @WrapOperation(method = "renderRecursively", at = @At(value = "INVOKE",
            target = "Lsoftware/bernie/geckolib/renderer/GeoEntityRenderer;renderCubesOfBone"), require = 0)
    private void betterburning$cubes(@Coerce Object renderer, PoseStack pose, @Coerce Object bone,
            VertexConsumer out, int light, int overlay, float r, float g, float b, float a,
            Operation<Void> draw) {
        Mesh.select(out, bone);
        try {
            draw.call(renderer, pose, bone, out, light, overlay, r, g, b, a);
        } finally {
            Mesh.select(out, null);
        }
    }
}

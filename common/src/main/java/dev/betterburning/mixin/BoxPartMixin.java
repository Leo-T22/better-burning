package dev.betterburning.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.betterburning.Mesh;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Only the boxes belonging to this part. Child parts render in their own scope.
@Pseudo
@Mixin(targets = {
    "traben.entity_model_features.models.parts.EMFModelPart",
    "com.github.alexthe666.citadel.client.model.basic.BasicModelPart",
    "com.github.alexthe666.citadel.client.model.AdvancedModelBox",
    "com.github.alexthe666.alexsmobs.citadel.client.model.basic.BasicModelPart",
    "com.github.alexthe666.alexsmobs.citadel.client.model.AdvancedModelBox"
}, remap = false)
abstract class BoxPartMixin {
    @Inject(method = {"compile", "method_22702", "m_104290_", "doRender"}, at = @At("HEAD"), require = 0)
    private void betterburning$start(PoseStack.Pose pose, VertexConsumer out, int light, int overlay,
                                     float r, float g, float b, float a, CallbackInfo ci) {
        Mesh.select(out, this);
    }

    @Inject(method = {"compile", "method_22702", "m_104290_", "doRender"}, at = @At("RETURN"), require = 0)
    private void betterburning$end(PoseStack.Pose pose, VertexConsumer out, int light, int overlay,
                                   float r, float g, float b, float a, CallbackInfo ci) {
        Mesh.select(out, null);
    }
}

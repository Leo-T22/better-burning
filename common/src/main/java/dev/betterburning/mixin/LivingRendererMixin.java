package dev.betterburning.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.betterburning.*;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
abstract class LivingRendererMixin {
    private static final String SUBMIT = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V";

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("RETURN"))
    private void betterburning$extract(LivingEntity e, LivingEntityRenderState state, float partial, CallbackInfo ci) {
        if (this instanceof Mesh.Geo) return;
        Heat heat = (Heat)e;
        boolean active = state.displayFireAnimation || heat.betterburning$hasSoot();
        FireState fire = (FireState)state;
        fire.betterburning$set(active && !state.isInvisible ? new Flames(e, heat.betterburning$intensity(partial), partial) : null);
    }

    @Inject(method = SUBMIT, at = @At("HEAD"))
    private void betterburning$start(LivingEntityRenderState s, PoseStack pose, SubmitNodeCollector nodes,
                                     CameraRenderState camera, CallbackInfo ci) {
        if (this instanceof Mesh.Geo) return;
        Flames fire = ((FireState)s).betterburning$get();
        if (fire != null) fire.start(pose,camera.orientation,camera.pos,s,
                ((LivingEntityRenderer<?,?,?>)(Object)this).getModel().root());
    }

    @Inject(method = SUBMIT, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/EntityModel;setupAnim(Ljava/lang/Object;)V", shift = At.Shift.AFTER))
    private void betterburning$posed(LivingEntityRenderState s, PoseStack pose, SubmitNodeCollector nodes,
                                     CameraRenderState camera, CallbackInfo ci) {
        if (this instanceof Mesh.Geo) return;
        Flames fire = ((FireState)s).betterburning$get();
        if (fire != null) fire.posed = true;
    }

    @SuppressWarnings("unchecked")
    @Inject(method = SUBMIT, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V", ordinal = 0))
    private void betterburning$sample(LivingEntityRenderState s, PoseStack pose, SubmitNodeCollector nodes,
                                      CameraRenderState camera, CallbackInfo ci) {
        if (this instanceof Mesh.Geo) return;
        Flames fire = ((FireState)s).betterburning$get();
        if (fire == null) return;
        var model = (EntityModel<LivingEntityRenderState>)((LivingEntityRenderer<?,?,?>)(Object)this).getModel();
        // Vanilla skips setup during submission when there are no render layers.
        if (!fire.posed) model.setupAnim(s);
        fire.sample(model, pose, s);
    }
    @Inject(method = SUBMIT, at = @At("RETURN"))
    private void betterburning$submit(LivingEntityRenderState s, PoseStack pose, SubmitNodeCollector nodes,
                                      CameraRenderState camera, CallbackInfo ci) {
        if (this instanceof Mesh.Geo) return;
        Flames fire = ((FireState)s).betterburning$get();
        if (fire != null) fire.submit(pose,nodes,s);
    }
}

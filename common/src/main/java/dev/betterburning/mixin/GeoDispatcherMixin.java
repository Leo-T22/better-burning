package dev.betterburning.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.betterburning.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderDispatcher.class)
abstract class GeoDispatcherMixin {
    // GeckoLib can replace createRenderState entirely. Capture its actual result
    // at the dispatcher boundary before the entity is discarded for drawing.
    @WrapOperation(method = "extractEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;"))
    private EntityRenderState betterburning$extract(EntityRenderer<?, ?> renderer, Entity entity, float partial,
                                                Operation<EntityRenderState> original) {
        EntityRenderState state = original.call(renderer, entity, partial);
        if (renderer instanceof Mesh.Geo && entity instanceof LivingEntity living) {
            Heat heat = (Heat)living;
            boolean active = state.displayFireAnimation || heat.betterburning$hasSoot();
            ((FireState)state).betterburning$set(active && !state.isInvisible
                    ? new Flames(living, heat.betterburning$intensity(partial), partial) : null);
        }
        return state;
    }

    @WrapOperation(method = "submit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"))
    private void betterburning$custom(EntityRenderer<?, ?> renderer, EntityRenderState state, PoseStack pose,
                                  SubmitNodeCollector nodes, CameraRenderState camera, Operation<Void> original) {
        Flames fire = renderer instanceof Mesh.Geo ? ((FireState)state).betterburning$get() : null;
        if (fire == null) {
            original.call(renderer,state,pose,nodes,camera);
            return;
        }
        fire.start(pose,camera.orientation,camera.pos,state,null);
        Flames previous = Flames.geo;
        Flames.geo = fire;
        try {
            original.call(renderer,state,pose,nodes,camera);
        } finally {
            Flames.geo = previous;
        }
        fire.sampleGeo(pose,nodes,state);
    }
}

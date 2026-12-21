package dev.betterburning.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.betterburning.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

@Mixin(EntityRenderDispatcher.class)
abstract class DispatcherMixin {
    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;render(Lnet/minecraft/world/entity/Entity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"))
    private void betterburning$render(EntityRenderer<?> renderer, Entity entity, float yaw, float partial,
            PoseStack stack, MultiBufferSource buffers, int light, Operation<Void> render,
            @Share("covered") LocalBooleanRef covered) {
        if (entity instanceof LivingEntity living && !living.isInvisible()) {
            Heat heat = (Heat)living;
            if (living.displayFireAnimation() || heat.betterburning$hasSoot()) {
                var fire = new Flames(living,heat.betterburning$intensity(partial),partial,stack);
                var capture = new Capture(buffers,fire);
                render.call(renderer,entity,yaw,partial,stack,capture,light);
                covered.set(capture.finish(stack));
                return;
            }
        }
        render.call(renderer,entity,yaw,partial,stack,buffers,light);
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;displayFireAnimation()Z"))
    private boolean betterburning$fallback(Entity entity, Operation<Boolean> vanilla,
            @Share("covered") LocalBooleanRef covered) {
        return !covered.get() && vanilla.call(entity);
    }
}

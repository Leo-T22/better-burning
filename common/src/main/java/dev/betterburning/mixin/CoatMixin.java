package dev.betterburning.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.betterburning.FireState;
import dev.betterburning.Flames;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SubmitNodeCollection.class)
abstract class CoatMixin {
    @Inject(method="submitModel", at=@At("HEAD"))
    private void betterburning$surface(Model<?> model, Object state, PoseStack pose, RenderType type,
            int light, int overlay, int tint, TextureAtlasSprite sprite, int outline,
            ModelFeatureRenderer.CrumblingOverlay cracks, CallbackInfo ci) {
        if (!(state instanceof LivingEntityRenderState living)) return;
        Flames fire=((FireState)living).betterburning$get();
        if (fire==null || type.isOutline() || sprite!=null || (tint >>> 24)==0) return;
        var pipe=type.pipeline();
        if (pipe==RenderPipelines.EYES || pipe==RenderPipelines.ENERGY_SWIRL
                || pipe==RenderPipelines.GLINT || pipe==RenderPipelines.ENTITY_TRANSLUCENT_EMISSIVE
                || pipe==RenderPipelines.ARMOR_DECAL_CUTOUT_NO_CULL) return;
        fire.layer(model,pose,type);
    }

    @Inject(method="submitCustomGeometry", at=@At("HEAD"))
    private void betterburning$geo(PoseStack stack, RenderType type,
            net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer draw, CallbackInfo ci) {
        if (Flames.geo != null) Flames.geo.capture(stack,type,draw);
    }
}

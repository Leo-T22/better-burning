package dev.betterburning.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.betterburning.Heat;
import dev.betterburning.FireColor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
abstract class OverlayMixin {
    @ModifyExpressionValue(method="submit", at=@At(value="FIELD", target="Lnet/minecraft/client/renderer/state/level/PlayerRenderState;isOnFire:Z"))
    private boolean betterburning$cooling(boolean burning) {
        return burning || Minecraft.getInstance().player instanceof Heat heat && heat.betterburning$intensity(1) > 0;
    }

    @Inject(method="submitFire", at=@At("HEAD"), cancellable=true)
    private static void betterburning$overlay(PoseStack stack, SubmitNodeCollector nodes, TextureAtlasSprite unused, CallbackInfo ci) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        float time = (player.tickCount / 2)*.76f;
        float heat = ((Heat)player).betterburning$intensity(1);
        nodes.submitCustomGeometry(stack,RenderTypes.fireScreenEffect(FireColor.white()),(pose,out) -> {
            Matrix4f m = pose.pose();
            for (int side=-1; side<=1; side+=2) {
                for (int i=0;i<22;i++) {
                    float x = side*(.19f+.026f*i);
                    float a = i*.76f+side*3;
                    int height = 4+i/3 + (int)(2*Math.sin(a+Math.sin(time))+1.8*Math.sin(a*2.2-time*1.3)+Math.sin(time+a*.7));
                    height = Math.round(height*heat);
                    for (int j=0;j<height;j++) {
                        float y = -.43f+j*.023f;
                        float f = 1-(float)j/height;
                        int color = FireColor.at(f) & 0xffffff | (int)(214*heat) << 24;
                        out.addVertex(m,x,y,-.5f).setUv(.5f,.5f).setColor(color);
                        out.addVertex(m,x+.026f,y,-.5f).setUv(.5f,.5f).setColor(color);
                        out.addVertex(m,x+.026f,y+.023f,-.5f).setUv(.5f,.5f).setColor(color);
                        out.addVertex(m,x,y+.023f,-.5f).setUv(.5f,.5f).setColor(color);
                    }
                }
            }
        });
        ci.cancel();
    }
}

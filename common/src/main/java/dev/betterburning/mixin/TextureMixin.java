package dev.betterburning.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import dev.betterburning.Coverage;
import net.minecraft.client.renderer.texture.ReloadableTexture;
import net.minecraft.client.renderer.texture.TextureContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ReloadableTexture.class)
abstract class TextureMixin implements Coverage.Source {
    @Unique private Coverage betterburning$mask;

    public Coverage betterburning$coverage() { return betterburning$mask; }

    // Keep only alpha coverage, rebuilt alongside the texture on resource reload.
    @Inject(method="apply", at=@At("HEAD"))
    private void betterburning$read(TextureContents contents, CallbackInfo ci) {
        String path=((ReloadableTexture)(Object)this).resourceId().getPath();
        var image=contents.image();
        betterburning$mask=null;
        if ((path.contains("entity/") || path.contains("armor/") || path.startsWith("skins/"))
                && image.format()==NativeImage.Format.RGBA && (long)image.getWidth()*image.getHeight()<=4194304) {
            betterburning$mask=new Coverage(image);
        }
    }
}

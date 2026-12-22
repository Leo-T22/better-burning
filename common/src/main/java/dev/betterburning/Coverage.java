package dev.betterburning;

import com.mojang.blaze3d.platform.NativeImage;
import dev.betterburning.mixin.BindingAccess;
import dev.betterburning.mixin.LayerSetupAccess;
import dev.betterburning.mixin.LayerTypeAccess;
import java.util.BitSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderSetup;

public final class Coverage {
    public interface Source { Coverage betterburning$coverage(); }
    private final int width, height;
    private final BitSet holes;

    public Coverage(NativeImage image) {
        width=image.getWidth();
        height=image.getHeight();
        holes=new BitSet();
        for (int y=0;y<height;y++) for (int x=0;x<width;x++) {
            if ((image.getPixel(x,y) >>> 24) < 32) holes.set(y*width+x);
        }
    }

    float pixels(float du, float dv) {
        float x = du*width, y = dv*height;
        return (float)Math.sqrt(x*x+y*y);
    }

    public boolean contains(float u, float v) {
        int x=Math.clamp((int)(u*width),0,width-1);
        int y=Math.clamp((int)(v*height),0,height-1);
        return !holes.get(y*width+x);
    }

    public static Coverage forType(RenderType type) {
        RenderSetup setup=((LayerTypeAccess)(Object)type).betterburning$setup();
        Object binding=((LayerSetupAccess)(Object)setup).betterburning$textures().get("Sampler0");
        if (!(binding instanceof BindingAccess texture)) return null;
        var id=texture.betterburning$location();
        if (id == null || id.getPath().startsWith("textures/atlas/")) return null;
        var handle=Minecraft.getInstance().getTextureManager().getTexture(id);
        return handle instanceof Source source ? source.betterburning$coverage() : null;
    }
}

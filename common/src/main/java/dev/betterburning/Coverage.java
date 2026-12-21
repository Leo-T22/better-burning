package dev.betterburning;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.BitSet;
import net.minecraft.client.Minecraft;
public final class Coverage {
    public interface Source { Coverage betterburning$coverage(); }
    private final int width, height;
    private final BitSet holes;

    public Coverage(NativeImage image) {
        width=image.getWidth();
        height=image.getHeight();
        holes=new BitSet();
        for (int y=0;y<height;y++) for (int x=0;x<width;x++) {
            if ((image.getPixelRGBA(x,y) >>> 24) < 32) holes.set(y*width+x);
        }
    }

    float pixels(float du, float dv) {
        float x = du*width, y = dv*height;
        return (float)Math.sqrt(x*x+y*y);
    }

    public boolean contains(float u, float v) {
        int x=net.minecraft.util.Mth.clamp((int)(u*width),0,width-1);
        int y=net.minecraft.util.Mth.clamp((int)(v*height),0,height-1);
        return !holes.get(y*width+x);
    }

    public static Coverage forTexture(net.minecraft.resources.ResourceLocation id) {
        var handle = Minecraft.getInstance().getTextureManager().getTexture(id);
        return handle instanceof Source source ? source.betterburning$coverage() : null;
    }
}

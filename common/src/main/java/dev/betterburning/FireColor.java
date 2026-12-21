package dev.betterburning;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

public final class FireColor {
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath("betterburning", "textures/pixel.png");
    private static TextureManager registered;
    private FireColor() {}

    public static Identifier white() {
        TextureManager manager = Minecraft.getInstance().getTextureManager();
        if (manager != registered) {
            var pixel = new NativeImage(1,1,false);
            pixel.setPixel(0,0,-1);
            manager.register(WHITE,new DynamicTexture(() -> "Better Burning solid color",pixel));
            registered = manager;
        }
        return WHITE;
    }

    public static int at(float f) {
        return f < .12f ? 0xffb52b0c : f < .28f ? 0xffe94707 : f < .46f ? 0xfffa6608
             : f < .64f ? 0xffff8d0e : f < .81f ? 0xffffb221 : f < .95f ? 0xffffd453 : 0xffffe78b;
    }
}

package dev.betterburning;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/** Frame-local, nearest-filtered tiles. Multiple entity submissions share one upload. */
public final class FireAtlas {
    static final int SIDE = 256;
    private static final ArrayList<FireAtlas> pages = new ArrayList<>();
    private static int current, visible;
    static int frame, crowd;
    final Identifier id;
    private final DynamicTexture texture;
    private final NativeImage pixels;
    private int x, y, row;
    private boolean dirty;

    private FireAtlas(int index) {
        id = Identifier.fromNamespaceAndPath("betterburning","surface/"+index);
        pixels = new NativeImage(SIDE,SIDE,true);
        pixels.setPixel(0,0,-1);
        texture = new DynamicTexture(() -> "Better Burning surfaces",pixels);
        Minecraft.getInstance().getTextureManager().register(id,texture);
    }

    public static void begin() {
        frame++;
        crowd = visible;
        visible = current = 0;
        for (FireAtlas page:pages) {
            page.x = page.row = 0;
            page.y = 1; // first pixel is solid white for airborne quads
            page.dirty = false;
        }
    }

    static int entity() {
        visible++;
        if (pages.isEmpty()) {
            pages.add(new FireAtlas(0));
            pages.getFirst().y = 1;
        }
        return current;
    }

    static FireAtlas page(int index) { return pages.get(index); }
    static int current() { return current; }

    static int reserve(int width,int height) {
        FireAtlas page = pages.get(current);
        if (page.x+width > SIDE) {
            page.y += page.row;
            page.x = page.row = 0;
        }
        if (page.y+height > SIDE) {
            if (++current == pages.size()) {
                pages.add(new FireAtlas(current));
                pages.get(current).y = 1;
            }
            page = pages.get(current);
        }
        int start = page.y*SIDE+page.x;
        page.x += width;
        page.row = Math.max(page.row,height);
        page.dirty = true;
        return start;
    }

    void write(int base,int cols,int rows,int[] fire,int[] charred) {
        int x0=base&255, y0=base>>>8;
        for (int j=0,k=0;j<rows;j++) for (int i=0;i<cols;i++,k++) {
            if (fire!=null) pixels.setPixel(x0+i,y0+j,fire[k]);
            if (charred!=null) pixels.setPixel(x0+i+(fire==null?0:cols),y0+j,charred[k]);
        }
    }

    public static void upload() {
        for (FireAtlas page:pages) if (page.dirty) {
            page.texture.upload();
            page.dirty = false;
        }
    }
}

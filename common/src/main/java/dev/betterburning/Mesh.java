package dev.betterburning;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.betterburning.mixin.PairAccess;
import org.joml.Vector3f;

/** Receive posed quads from renderers that don't expose their boxes through ModelPart. */
public final class Mesh implements VertexConsumer {
    record UV(float u, float v) {}

    private final Flames fire;
    private final Object layer;
    private Object key;
    private int layerFace;
    private final Coverage mask;
    private final Vector3f[] corners = {new Vector3f(),new Vector3f(),new Vector3f(),new Vector3f()};
    private final Vector3f normal = new Vector3f();
    private final UV[] uv = new UV[4];
    private int count, face, alpha = 255;

    Mesh(Flames fire, Object key, Coverage mask) {
        this.fire = fire;
        this.layer = this.key = key;
        this.mask = mask;
    }

    // The buffer belongs to this draw, so nested entity renders never share a current bone.
    public static void select(VertexConsumer out, Object part) {
        if (out instanceof PairAccess pair
                && pair.betterburning$second() instanceof Mesh mesh) {
            mesh.finish(); // The final quad is normally flushed by the next vertex.
            if (part != null) {
                mesh.layerFace = mesh.face;
                mesh.key = mesh.fire.partKey(mesh.layer, part);
                mesh.face = 0;
            } else {
                mesh.key = mesh.layer;
                mesh.face = mesh.layerFace;
            }
        }
    }

    void finish() {
        if (count == 4) {
            if (alpha > 0 && (mask == null || (uv[0] != null && uv[1] != null && uv[3] != null))) {
                fire.face(key,face,corners,normal,mask,uv);
            }
            face++;
            count = 0;
            alpha = 255;
            normal.zero();
        }
    }

    public VertexConsumer vertex(double x,double y,double z) {
        finish();
        uv[count] = null;
        corners[count++].set((float)x,(float)y,(float)z);
        return this;
    }
    public VertexConsumer uv(float u,float v) {
        if (mask != null) uv[count-1] = new UV(u,v);
        return this;
    }
    public VertexConsumer normal(float x,float y,float z) { normal.set(x,y,z); return this; }
    public VertexConsumer color(int r,int g,int b,int a) { alpha = a; return this; }
    public VertexConsumer color(int color) { alpha = color >>> 24; return this; }
    public VertexConsumer overlayCoords(int u,int v) { return this; }
    public void endVertex() { finish(); }
    public void defaultColor(int r,int g,int b,int a) { alpha = a; }
    public void unsetDefaultColor() { alpha = 255; }
    public VertexConsumer uv2(int u,int v) { return this; }
}

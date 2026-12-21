package dev.betterburning;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Vector3f;

/** Receive posed quads from renderers that don't expose their boxes through ModelPart. */
public final class Mesh implements VertexConsumer {
    public interface Custom {}
    public interface Geo {}

    private final Flames fire;
    private final Object key;
    private final Coverage mask;
    private final Vector3f[] corners = {new Vector3f(),new Vector3f(),new Vector3f(),new Vector3f()};
    private final Vector3f normal = new Vector3f();
    private final ModelPart.Vertex[] uv = new ModelPart.Vertex[4];
    private int count, face, alpha = 255;

    Mesh(Flames fire, Object key, Coverage mask) {
        this.fire = fire;
        this.key = key;
        this.mask = mask;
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

    public VertexConsumer addVertex(float x,float y,float z) {
        finish();
        uv[count] = null;
        corners[count++].set(x,y,z);
        return this;
    }
    public VertexConsumer setUv(float u,float v) {
        if (mask != null) uv[count-1] = new ModelPart.Vertex(0,0,0,u,v);
        return this;
    }
    public VertexConsumer setNormal(float x,float y,float z) { normal.set(x,y,z); return this; }
    public VertexConsumer setColor(int r,int g,int b,int a) { alpha = a; return this; }
    public VertexConsumer setColor(int color) { alpha = color >>> 24; return this; }
    public VertexConsumer setUv1(int u,int v) { return this; }
    public VertexConsumer setUv2(int u,int v) { return this; }
    public VertexConsumer setUv3(float u,float v) { return this; }
    public VertexConsumer setLineWidth(float width) { return this; }
}

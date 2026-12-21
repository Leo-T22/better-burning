package dev.betterburning;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.BitSet;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Per-frame geometry, collected while the animated skeleton is available. */
public final class Flames {
    private final Matrix4f inverse = new Matrix4f();
    private final float yaw;
    private float yawX, yawZ, phase;
    private final Vector3f up = new Vector3f();
    private boolean sampled;
    private final Frame state;
    private record Frame(double x, double y, double z, float ageInTicks, double distanceToCameraSq) {}
    private final float windX, windZ, lift, turn, heat, scale;
    private final int seed, tick, ambientLight;
    private BitSet ambientFaces;
    private final Plume smoke;
    private float time, flameTime;
    private int size, budget, detail;
    private Plume.Buffers buffer;
    private final Vector3f spanU = new Vector3f(), spanV = new Vector3f();
    public Flames(LivingEntity e, float heat, float partial, PoseStack pose) {
        // EntityRenderer overrides block light to 15 while burning. Sample the
        // actual light probe so char doesn't glow or pop when fire is cleared.
        var probe = BlockPos.containing(e.getLightProbePosition(partial));
        ambientLight = LightTexture.pack(e.level().getBrightness(LightLayer.BLOCK,probe),
                                            e.level().getBrightness(LightLayer.SKY,probe));
        this.heat = heat;
        yaw = net.minecraft.util.Mth.rotLerp(partial,e.yBodyRotO,e.yBodyRot);
        smoke = ((Heat)e).betterburning$plume();
        tick = e.tickCount;
        seed = e.getId()*31;
        windX = (float)net.minecraft.util.Mth.clamp((e.xo-e.getX())*1.8,-.85,.85);
        windZ = (float)net.minecraft.util.Mth.clamp((e.zo-e.getZ())*1.8,-.85,.85);
        lift = (float)net.minecraft.util.Mth.clamp((e.yo-e.getY())*.8,-.16,.8);
        turn = (float)Math.sin(Math.toRadians(e.yBodyRot-e.yBodyRotO));
        scale = net.minecraft.util.Mth.clamp(e.getBbHeight()*.75f,.45f,1.5f);
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        var pos = e.getPosition(partial);
        state = new Frame(pos.x,pos.y,pos.z,tick+partial,camera.getPosition().distanceToSqr(pos));
        var delta = camera.getPosition().subtract(pos);
        eye.set((float)delta.x,(float)delta.y,(float)delta.z);
        camera.rotation().transformPositiveX(right);
        camera.rotation().transformPositiveY(up);
        inverse.set(pose.last().pose()).invert();
        prepare(state);
    }

    private final Vector3f right = new Vector3f();
    private final Vector3f eye = new Vector3f();
    private final Vector3f normal = new Vector3f();

    private void prepare(Frame state) {
        smoke.begin(tick,state.x,state.y,state.z,state.ageInTicks);
        yawX = (float)Math.cos(Math.toRadians(yaw));
        yawZ = (float)Math.sin(Math.toRadians(yaw));
        phase = (seed&255)*.713f;
        time = state.ageInTicks;
        // Hold each flame pattern for two ticks. Poses and detached embers still interpolate.
        int offset = seed & 1;
        flameTime = (tick - ((tick + offset) & 1)) * .88f;
        size = 0;
        FireAtlas.entity();
        buffer = smoke.acquire();
        ambientFaces = buffer.ambient;
        detail = state.distanceToCameraSq > 900 ? 4 : state.distanceToCameraSq > 225 ? 8 : 16;
        budget = detail*200;
        // Leave ordinary encounters and nearby models at full resolution.
        if (FireAtlas.crowd >= 40 && state.distanceToCameraSq > 81) {
            if (detail==16) detail=14;
            else if (detail==8 && FireAtlas.crowd>=96) detail=7;
        }
        embers(state);
    }

    // Count texels before padding, pose scaling or rotation. Only distant
    // entities and oversized textures need a coarser sampling grid.
    static final int MAX_EDGE = 32;
    private static final int REVERSED = 1 << 28;

    private int cells(float texels, float fallback) {
        float count = texels > 0 ? texels : fallback;
        return net.minecraft.util.Mth.clamp(Math.round(count * (detail >= 14 ? 1f : detail / 16f)),1,MAX_EDGE);
    }

    // Adjacent box faces must extend to each other's offset plane, even on thin
    // limbs. A small extra overlap covers rounding at shared rasterized edges.
    private static final float SURFACE_OFFSET = .003f;
    private static final float EDGE_MARGIN = SURFACE_OFFSET + .0001f;

    Object partKey(Object layer, Object part) {
        return smoke.partKey(layer, part);
    }

    void face(Object key, int face, Vector3f[] points, Vector3f n, Coverage mask, Mesh.UV[] uv) {
        if (size >= budget) return;
        Vector3f a = inverse.transformPosition(points[0]);
        Vector3f u = inverse.transformPosition(points[1]).sub(a);
        Vector3f v = inverse.transformPosition(points[3]).sub(a);
        float w = u.length(), h = v.length();
        if (!(w > .03f && h > .03f && w+h > .25f && w+h < 16)) return;
        if (n.lengthSquared() < .0001f) u.cross(v,n);
        else inverse.transformDirection(n);
        if (!n.normalize().isFinite() || n.y < -.68f) return;
        a.fma(SURFACE_OFFSET,n);
        Vector3f center = points[2].set(a).fma(.5f,u).fma(.5f,v);
        float padU = EDGE_MARGIN / w, padV = EDGE_MARGIN / h;
        a.fma(-padU,u).fma(-padV,v);
        u.mul(1 + 2*padU);
        v.mul(1 + 2*padV);
        boolean swapped = Math.abs(u.y)>Math.abs(v.y);
        if (swapped) { var tmp=u; u=v; v=tmp; }
        boolean flipped = v.y < 0;
        if (flipped) { a.add(v); v.negate(); }
        int width = cells(mask == null ? 0 : mask.pixels(uv[1].u()-uv[0].u(),uv[1].v()-uv[0].v()),w*16);
        int height = cells(mask == null ? 0 : mask.pixels(uv[3].u()-uv[0].u(),uv[3].v()-uv[0].v()),h*16);
        int cols = swapped ? height : width;
        int rows = swapped ? width : height;
        sampled = true;
        paint(a,u.div(cols),v.div(rows),n,center,cols,rows,net.minecraft.util.Mth.clamp((w+h)*.26f,.16f,.39f)*scale,
                false,detail > 4 ? smoke.surface(key,face) : null,swapped,flipped,mask,uv);
    }

    private static float sin(float x) { return (float)Math.sin(x); }

    private static float hash(int h) {
        h ^= h >>> 16;
        h *= 0x7feb352d;
        h ^= h >>> 15;
        h *= 0x846ca68b;
        return (h ^ (h >>> 16)) * 0x1.0p-31f;
    }

    private static float mix(float a,float b,float f) { return a+(b-a)*f; }
    private static float smooth(float t) { return t*t*(3-2*t); }

    private float noise(float x,float y,float z) {
        int i=(int)Math.floor(x), j=(int)Math.floor(y), k=(int)Math.floor(z);
        float u=smooth(x-i), v=smooth(y-j), w=smooth(z-k);
        int dx=73856093, dy=19349663, dz=83492791;
        int a=seed+i*dx+j*dy+k*dz, b=a+dz;
        return mix(mix(mix(hash(a),hash(a+dx),u),mix(hash(a+dy),hash(a+dy+dx),u),v),
                   mix(mix(hash(b),hash(b+dx),u),mix(hash(b+dy),hash(b+dy+dx),u),v),w);
    }

    // Body-relative coordinates keep the fire continuous across joints. Scroll the
    // noise upward at different speeds so the edges split off the slower core.
    private float noiseField(Vector3f p) {
        float x = (p.x*yawX+p.z*yawZ)/scale;
        float z = (p.z*yawX-p.x*yawZ)/scale;
        float y = p.y/scale;
        float flow = y-flameTime*.043f;
        float drift = .095f*noise(x*3,flow*3,z*3);
        float core = noise((x+drift)*4,flow*3.25f,(z-drift)*4);
        float edge = noise(x*8.7f,(y-flameTime*.061f)*5.1f,z*8.7f);
        float grain = noise(x*16,(y-flameTime*.077f)*10,z*16);
        return .024f + .44f*core + .27f*edge + .15f*grain
                + .105f*Math.max(0,1-y*2.8f);
    }

    // Sample once when the surface burns. Keeping the result with the cell
    // anchors broad patches to the skin even as limbs swing and the model turns.
    private byte scorch(Vector3f p, int cell) {
        float x = (p.x*yawX+p.z*yawZ)/scale;
        float z = (p.z*yawX-p.x*yawZ)/scale;
        float y = p.y/scale;
        float patch = noise(x*3.6f+13,y*3.6f,z*3.6f-7);
        float edge = noise(x*9,y*9+19,z*9);
        float opacity = .45f + .61f*patch + .23f*edge + .065f*hash(cell*137+seed);
        return (byte)Math.round(255*net.minecraft.util.Mth.clamp(opacity,.05f,.72f));
    }

    private int glow(float f) {
        int alpha = (int)(255*Math.min(1,heat*1.35f));
        return (FireColor.at(Math.min(1,.30f+1.55f*f)) & 0xffffff) | alpha << 24;
    }

    private void paint(Vector3f a, Vector3f u, Vector3f v, Vector3f normal, Vector3f center,
                       int cols,int rows,float length,boolean head,
                       Plume.Surface surface,boolean swapped,boolean flipped,Coverage mask,Mesh.UV[] uv) {
        Vector3f p = new Vector3f();
        Vector3f step = new Vector3f();
        float pixel = v.length();
        int air = normal.y > .65f ? 0 : net.minecraft.util.Mth.clamp(Math.round(length*(1+lift)/pixel),2,7);
        float wx = windX-turn*center.z, wz = windZ+turn*center.x;
        boolean refresh = true;
        int[] history=null;
        if (surface!=null) {
            surface.resize(swapped ? rows:cols, swapped ? cols:rows);
            history=surface.history;
            int orientation=(swapped?2:0)+(flipped?1:0);
            // The pattern advances in two-tick steps, but the grid follows the
            // current pose on every frame. Refresh early for a moving limb,
            // a changed texture or wind, or the continuous ignition/cooldown.
            float ex=a.x+cols*u.x+rows*v.x, ey=a.y+cols*u.y+rows*v.y, ez=a.z+cols*u.z+rows*v.z;
            refresh=surface.phase<0 || surface.orientation!=orientation || surface.mask!=mask
                    || surface.intensity!=heat
                    || (heat==0 ? surface.stamp!=tick : surface.phase!=flameTime
                        || surface.steps!=air || Math.abs(yaw-surface.yaw)>3
                        || Math.abs(wx-surface.wx)+Math.abs(wz-surface.wz)>.05f
                        || a.distanceSquared(surface.x,surface.y,surface.z)>.0009f
                        || Vector3f.distanceSquared(ex,ey,ez,surface.endX,surface.endY,surface.endZ)>.0009f);
            if (refresh) {
                surface.phase=flameTime; surface.orientation=orientation; surface.stamp=tick;
                surface.yaw=yaw; surface.x=a.x; surface.y=a.y; surface.z=a.z;
                surface.endX=ex; surface.endY=ey; surface.endZ=ez;
                surface.mask=mask; surface.intensity=heat;
                surface.steps=air; surface.wx=wx; surface.wz=wz;
            }
        }
        float fadeOut=.78f*(1-heat)*(1-heat);
        int[] hot=surface==null?buffer.hot:surface.hot;
        int[] cold=surface==null?buffer.cold:surface.cold;
        boolean fire=!refresh && surface.fire, sootVisible=!refresh && surface.charred;
        if (refresh) {
            Arrays.fill(hot,0,cols*rows,0);
            Arrays.fill(cold,0,cols*rows,0);
            if (surface!=null && air>0) Arrays.fill(surface.airColors,0);
        }
        if (refresh || (air>0 && fire)) for (int i=0;i<cols;i++) {
            float f = 0;
            if (refresh) for (int j=0;j<rows;j++) {
                int index=j*cols+i;
                p.set(a).fma(i+.5f,u).fma(j+.5f,v);
                f = heat>0 ? noiseField(p)-fadeOut : -1;
                // Leave room around the eyes while keeping the crown alight.
                if (head) f += net.minecraft.util.Mth.clamp((p.y-center.y)*1.55f,-.32f,.23f)-.245f;
                // Undo traversal changes so the soot stays put when a limb swings past vertical.
                int row = flipped ? rows-1-j : j;
                int cell = swapped ? i*rows+row : row*cols+i;
                if (mask != null) {
                    float x=(i+.5f)/cols, y=(row+.5f)/rows;
                    float sx=swapped ? y : x, sy=swapped ? x : y;
                    float texU=uv[0].u()+sx*(uv[1].u()-uv[0].u())+sy*(uv[3].u()-uv[0].u());
                    float texV=uv[0].v()+sx*(uv[1].v()-uv[0].v())+sy*(uv[3].v()-uv[0].v());
                    if (!mask.contains(texU,texV)) { f=0; continue; }
                }
                if (f > 0) {
                    if (history != null && f > .075f) {
                        if (history[cell] == 0 || tick+1-history[cell] >= Heat.CHAR)
                            surface.soot[cell] = scorch(p,cell);
                        history[cell] = tick+1;
                    }
                    hot[index] = glow(f);
                    fire=true;
                } else {
                    if (history == null || history[cell] == 0) continue;
                    float age = time-(history[cell]-1);
                    if (age >= Heat.CHAR || age < 0) continue;
                    float soot = (surface.soot[cell] & 255) / 255f;
                    if (head) soot *= .67f;
                    float fade = Math.max(0,(age-Heat.CHAR_HOLD)/(Heat.CHAR-Heat.CHAR_HOLD));
                    float strength = 1-smooth(fade);
                    int alpha = (int)(255*soot*strength);
                    if (alpha < 28) continue;
                    if (heat <= 0) smoke.smolder(p,normal,strength);
                    cold[index] = (alpha << 24) | 0x170f0d;
                    sootVisible=true;
                }
            }
            if (air == 0 || (refresh ? f<=0 : surface.airColors[i*7]==0)) continue;
            p.set(a).fma(i,u).fma(rows,v);
            // Extend the last row as a single sheet. Shared edges keep the pixels
            // connected even while momentum bends the upper rows away from the body.
            int emitted = 0;
            for (int j=0;j<air;j++) {
                float t = (j+.5f)/air;
                step.set(pixel*(normal.x*.14f+t*wx),pixel,pixel*(normal.z*.14f+t*wz));
                int color;
                if (refresh) {
                    p.fma(.5f,u).fma(.5f,step);
                    float edge = .30f*f + .70f*(noiseField(p)-fadeOut) - .51f*t
                            + .114f*sin(phase+45*p.x+41*p.z-flameTime*.47f+j);
                    p.fma(-.5f,u).fma(-.5f,step);
                    if (edge<0) break;
                    color=glow(edge);
                    if (surface!=null) surface.airColors[i*7+j]=color;
                } else {
                    color=surface.airColors[i*7+j];
                    if (color==0) break;
                }
                quad(p,u,step,color);
                p.add(step);
                emitted++;
            }
            if (emitted>0) smoke.tip(p.x+.5f*u.x,p.y,p.z+.5f*u.z);
        }
        if (refresh && surface!=null) {
            surface.fire=fire;
            surface.charred=sootVisible;
        }
        if (!fire && !sootVisible) return;
        int base=FireAtlas.reserve(fire && sootVisible ? cols*2 : cols,rows);
        FireAtlas.page(FireAtlas.current()).write(base,cols,rows,fire?hot:null,sootVisible?cold:null);
        spanU.set(u).mul(cols);
        spanV.set(v).mul(rows);
        // Atlas offset (16 bits), width and height (6 bits each), winding (1 bit).
        int tile=base | (cols<<16) | (rows<<22);
        if (fire) quad(a,spanU,spanV,-1,tile);
        if (sootVisible && size<budget) {
            ambientFaces.set(size);
            quad(a,spanU,spanV,-1,tile+(fire?cols:0));
        }
    }

    private void embers(Frame state) {
        Vector3f p = new Vector3f(), w = new Vector3f(), h = new Vector3f();
        for (var spark : smoke.sparks) {
            if (spark == null) continue;
            float age = time-spark.birth(), t = age/spark.life();
            if (t<0 || t>=1) continue;
            float side = scale*(t<.35f ? .047f : t<.75f ? .032f : .018f);
            float sway = .043f*sin(age*.46f);
            p.set((float)(spark.x()-state.x)+spark.vx()*age+sway,
                    (float)(spark.y()-state.y)+spark.vy()*age,
                    (float)(spark.z()-state.z)+spark.vz()*age-sway*.63f);
            w.set(right).mul(side);
            h.set(up).mul(side);
            p.fma(-.5f,w).fma(-.5f,h);
            quad(p,w,h,FireColor.at(.93f-.78f*t));
        }
    }

    private void quad(Vector3f p,Vector3f u,Vector3f v,int color) {
        if (size >= budget) return;
        quad(p,u,v,color,0);
    }

    private void quad(Vector3f p,Vector3f u,Vector3f v,int color,int tile) {
        if (size >= budget) return;
        if (size == buffer.tint.length) buffer.grow();
        float[] data=buffer.points;
        // The vanilla emissive pipeline still applies different front/back diffuse
        // lighting. Keep the bright side facing the viewer on all six box faces.
        u.cross(v,normal);
        if (normal.dot(eye) < normal.dot(p)) {
            tile |= REVERSED;
            Vector3f swap = u; u = v; v = swap;
        }
        int i = size*12;
        buffer.tiles[size]=tile;
        buffer.pages[size]=FireAtlas.current();
        buffer.tint[size++] = color;
        data[i++]=p.x; data[i++]=p.y; data[i++]=p.z;
        data[i++]=p.x+u.x; data[i++]=p.y+u.y; data[i++]=p.z+u.z;
        data[i++]=p.x+u.x+v.x; data[i++]=p.y+u.y+v.y; data[i++]=p.z+u.z+v.z;
        data[i++]=p.x+v.x; data[i++]=p.y+v.y; data[i]=p.z+v.z;
    }

    public boolean submit(PoseStack stack, MultiBufferSource nodes) {
        if (!sampled) return false;
        FireAtlas.upload();
        for (int begin=0;begin<size;) {
            int page=buffer.pages[begin],end=begin+1;
            while (end<size && buffer.pages[end]==page) end++;
            int first=ambientFaces.nextSetBit(begin);
            if (first>=0 && first<end) draw(stack,nodes,false,page,begin,end);
            if (ambientFaces.nextClearBit(begin)<end) draw(stack,nodes,true,page,begin,end);
            begin=end;
        }
        return true;
    }

    private void draw(PoseStack stack, MultiBufferSource nodes, boolean emissive,int page,int begin,int end) {
        BitSet mask = ambientFaces;
        int light = emissive ? 0xf000f0 : ambientLight;
        var id=FireAtlas.page(page).id;
        var type = emissive ? RenderType.entityTranslucentEmissive(id,false)
                            : RenderType.entityTranslucent(id,false);
        float[] points = buffer.points;
        int[] tint = buffer.tint, tiles=buffer.tiles;
        var out = nodes.getBuffer(type);
        var pose = stack.last();
        for(int i=begin;i<end;i++) {
            if (mask.get(i)==emissive) continue;
            int k=i*12, tile=tiles[i];
            int width=(tile>>>16)&63, height=(tile>>>22)&63;
            float u0=((tile&255)+(width==0?.5f:.001f))/FireAtlas.SIDE;
            float v0=(((tile>>>8)&255)+(height==0?.5f:.001f))/FireAtlas.SIDE;
            float u1=u0+Math.max(0,width-.002f)/FireAtlas.SIDE;
            float v1=v0+Math.max(0,height-.002f)/FireAtlas.SIDE;
            for(int j=0;j<4;j++,k+=3) {
                int corner=(tile&REVERSED)==0?j:(4-j)&3;
                out.vertex(pose.pose(),points[k],points[k+1],points[k+2]).color(tint[i])
                   .uv(corner==1||corner==2?u1:u0,corner>=2?v1:v0)
                   .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(),0,1,0).endVertex();
            }
        }
    }
}

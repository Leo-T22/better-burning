package dev.betterburning;

import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;

// Offsets are relative to the feet, sampled from live flames on the client thread.
public final class Plume {
    // Geometry may be submitted twice (e.g. a second camera). Never overwrite
    // a buffer still referenced by another draw in this frame.
    private final Buffers buffers = new Buffers();
    private int lastFrame = -1;
    Buffers acquire() {
        if (lastFrame == FireAtlas.frame) return new Buffers();
        lastFrame = FireAtlas.frame;
        buffers.ambient.clear();
        return buffers;
    }

    static final class Buffers {
        final java.util.BitSet ambient = new java.util.BitSet();
        float[] points = new float[128*12];
        int[] tint = new int[128], tiles = new int[128], pages = new int[128];
        final int[] hot = new int[Flames.MAX_EDGE * Flames.MAX_EDGE], cold = new int[Flames.MAX_EDGE * Flames.MAX_EDGE];
        void grow() {
            points = java.util.Arrays.copyOf(points,points.length*2);
            tint = java.util.Arrays.copyOf(tint,tint.length*2);
            tiles = java.util.Arrays.copyOf(tiles,tiles.length*2);
            pages = java.util.Arrays.copyOf(pages,pages.length*2);
        }
    }

    static final class Surface {
        int[] history;
        byte[] soot;
        int[] hot, cold, airColors;
        int width, height, orientation, steps, stamp;
        float phase = -1, yaw, x,y,z, endX,endY,endZ, wx,wz, intensity;
        boolean fire, charred;
        Coverage mask;
        void resize(int w,int h) {
            if (w==width && h==height) return;
            int[] next = new int[w*h];
            byte[] nextSoot = new byte[w*h];
            if (history!=null) {
                for (int j=0;j<h;j++) for(int i=0;i<w;i++) {
                    int src = ((2*j+1)*height/(2*h))*width + (2*i+1)*width/(2*w);
                    next[j*w+i] = history[src];
                    nextSoot[j*w+i] = soot[src];
                }
            }
            history=next;
            soot=nextSoot;
            width=w; height=h;
            hot=new int[w*h];
            cold=new int[w*h];
            airColors=new int[Math.max(w,h)*7];
            phase=-1;
        }
    }

    private final WeakHashMap<Object,java.util.ArrayList<Surface>> meshes = new WeakHashMap<>();
    // Preserve soot independently for each texture layer and animated part.
    // Hidden siblings can disappear without shifting the remaining face indices.
    private final WeakHashMap<Object,WeakHashMap<Object,Object>> parts = new WeakHashMap<>();
    Object partKey(Object layer, Object part) {
        return parts.computeIfAbsent(layer, k -> new WeakHashMap<>())
                .computeIfAbsent(part, k -> new Object());
    }

    Surface surface(Object model, int face) {
        if (face >= 2048) return null;
        var faces = meshes.computeIfAbsent(model,k -> new java.util.ArrayList<>());
        while (faces.size() <= face) faces.add(null);
        Surface surface = faces.get(face);
        if (surface==null) faces.set(face,surface=new Surface());
        return surface;
    }

    private final Vector3f[] tips = new Vector3f[12];
    private int count, tick, seen, next;
    // Detached sparks live in world coordinates. Turning or walking cannot pull them back.
    record Ember(double x, double y, double z, float vx, float vy, float vz, float birth, int life) {}
    final Ember[] sparks = new Ember[8];
    // Sample the still-visible char rather than emitting from a fixed bounding box.
    private static final int SMOKE_INTERVAL = 10;
    private int lastSmoke = -100, sources;
    private float sootX, sootY, sootZ, sootStrength;
    private double x, y, z;
    private float sampleTime;

    public void begin(int tick, double x, double y, double z, float age) {
        this.x=x; this.y=y; this.z=z; sampleTime=age;
        seen=0;
        // Repeated renders reuse cached surfaces until the next game tick.
        if (this.tick != tick) sources=0;
        this.tick = tick;
        count = 0;
    }

    public void smolder(Vector3f point, Vector3f normal, float strength) {
        if (normal.y < -.1f || strength < .10f || tick-lastSmoke < SMOKE_INTERVAL) return;
        // Prefer upper, outward-facing patches, so smoke clears the silhouette.
        int weight = (normal.y>.5f ? 6 : 1) * (point.y>.8f ? 3 : 1);
        sources+=weight;
        int h = (sources*0x9e3779b9) ^ (tick*0x85ebca6b);
        h ^= h >>> 16;
        if (Math.floorMod(h,sources)>=weight) return;
        sootX=point.x+normal.x*.045f;
        sootY=point.y+normal.y*.045f;
        sootZ=point.z+normal.z*.045f;
        sootStrength=strength;
    }

    public void tip(float x, float y, float z) {
        // Sample the entire mesh, including parts visited last.
        seen++;
        int index = count < tips.length ? count++ : Math.floorMod(seen*0x9e3779b9 ^ tick,seen);
        if (index >= tips.length) return;
        if (tips[index] == null) tips[index] = new Vector3f();
        tips[index].set(x,y,z);
    }

    public void emit(ClientLevel level, LivingEntity e, int remaining, boolean out) {
        var mc = Minecraft.getInstance();
        if (e == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson()) return;
        // Spawn from the latest posed surface once per interval, independent of FPS.
        if (remaining <= 0 && !out) {
            int interval = SMOKE_INTERVAL + (int)((1-sootStrength)*20);
            if (sources == 0 || e.tickCount-tick > 2 || e.tickCount-lastSmoke < interval) return;
            level.addParticle(ParticleTypes.LARGE_SMOKE,x+sootX,y+sootY,z+sootZ,0,.025,0);
            lastSmoke=e.tickCount;
            return;
        }
        double dx = net.minecraft.util.Mth.clamp(e.getX()-e.xo, -.6, .6);
        double dz = net.minecraft.util.Mth.clamp(e.getZ()-e.zo, -.6, .6);
        double speed = Math.hypot(dx, dz);
        boolean wet = e.isInWaterOrRain() || e.isInPowderSnow;
        boolean cooling = remaining < Heat.FADE;
        int period = cooling || speed > .17 ? 3 : 6;
        int burst = out ? (wet ? 11 : 6) : e.hurtTime == 9 && !cooling ? 2 : 0;
        var rng = level.getRandom();
        if (count > 0 && e.tickCount-tick <= 2 && !cooling && (e.tickCount+e.getId())%3==0) {
            var p = tips[rng.nextInt(count)];
            sparks[next++ & 7] = new Ember(x+p.x,y+p.y,z+p.z,
                    (rng.nextFloat()-.5f)*.038f+(float)dx*.15f,.031f+rng.nextFloat()*.026f,
                    (rng.nextFloat()-.5f)*.038f+(float)dz*.15f,sampleTime,10+rng.nextInt(7));
        }
        if (burst == 0 && (e.tickCount+e.getId()) % period != 0) return;
        for (int i=0;i<Math.max(1,burst);i++) {
            Vector3f tip = count > 0 && e.tickCount-tick <= 3 ? tips[rng.nextInt(count)] : null;
            double side = rng.nextDouble()-.5;
            double x = e.getX() + (tip == null ? side*e.getBbWidth() : tip.x);
            double y = e.getY() + (tip == null ? .76*e.getBbHeight() : tip.y);
            double z = e.getZ() + (tip == null ? (rng.nextDouble()-.5)*e.getBbWidth() : tip.z);
            double spread = out ? .11 : .035;
            level.addParticle(wet && cooling ? ParticleTypes.CLOUD : ParticleTypes.SMOKE,
                    x,y,z, side*spread-dx*.23, .027+rng.nextDouble()*.035+(out?.055:0),
                    (rng.nextDouble()-.5)*spread-dz*.23);
        }
    }
}

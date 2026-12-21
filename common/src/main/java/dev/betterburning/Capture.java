package dev.betterburning;

import com.mojang.blaze3d.vertex.*;
import dev.betterburning.mixin.*;
import java.util.IdentityHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

// Mirror the actual animated vertices, including armor and third-party render layers.
public final class Capture implements MultiBufferSource {
    private final MultiBufferSource source;
    private final Flames flames;
    private final IdentityHashMap<RenderType, Mesh> meshes = new IdentityHashMap<>();

    public Capture(MultiBufferSource source, Flames flames) {
        this.source = source;
        this.flames = flames;
    }

    public VertexConsumer getBuffer(RenderType type) {
        var original = source.getBuffer(type);
        if (type.format() != DefaultVertexFormat.NEW_ENTITY || type.mode() != VertexFormat.Mode.QUADS
                || type.isOutline() || !(type instanceof TypeAccess access)) return original;
        var state = (StateAccess)(Object)access.betterburning$state();
        if (!(state.betterburning$textureState() instanceof TextureAccess texture)) return original;
        var id = texture.betterburning$texture().orElse(null);
        if (id == null || id.getPath().startsWith("textures/atlas/") || id.getNamespace().equals("betterburning")) return original;
        var mesh = meshes.computeIfAbsent(type, key -> new Mesh(flames,key,Coverage.forTexture(id)));
        return VertexMultiConsumer.create(original,mesh);
    }

    public boolean finish(PoseStack stack) {
        meshes.values().forEach(Mesh::finish);
        return flames.submit(stack,source);
    }
}

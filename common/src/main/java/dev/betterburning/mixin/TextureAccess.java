package dev.betterburning.mixin;

import net.minecraft.client.renderer.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderStateShard.TextureStateShard.class)
public interface TextureAccess {
    @Accessor("texture") java.util.Optional<net.minecraft.resources.ResourceLocation> betterburning$texture();
}

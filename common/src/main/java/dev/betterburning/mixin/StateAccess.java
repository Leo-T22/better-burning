package dev.betterburning.mixin;

import net.minecraft.client.renderer.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderType.CompositeState.class)
public interface StateAccess {
    @Accessor("textureState") RenderStateShard.EmptyTextureStateShard betterburning$textureState();
}

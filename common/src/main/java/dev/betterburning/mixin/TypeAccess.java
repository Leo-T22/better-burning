package dev.betterburning.mixin;

import net.minecraft.client.renderer.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.client.renderer.RenderType$CompositeRenderType")
public interface TypeAccess {
    @Accessor("state") RenderType.CompositeState betterburning$state();
}

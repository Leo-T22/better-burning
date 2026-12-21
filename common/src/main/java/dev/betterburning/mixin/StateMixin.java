package dev.betterburning.mixin;

import dev.betterburning.FireState;
import dev.betterburning.Flames;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
abstract class StateMixin implements FireState {
    @Unique private Flames betterburning$flames;
    public Flames betterburning$get() { return betterburning$flames; }
    public void betterburning$set(Flames flames) { betterburning$flames = flames; }
}

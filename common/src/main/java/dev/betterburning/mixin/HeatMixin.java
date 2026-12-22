package dev.betterburning.mixin;

import dev.betterburning.Heat;
import dev.betterburning.Plume;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
abstract class HeatMixin implements Heat {
    @Unique private int betterburning$remaining;
    @Unique private float betterburning$start, betterburning$end;
    @Unique private Plume betterburning$smoke;

    public float betterburning$intensity(float partial) {
        return betterburning$start + (betterburning$end-betterburning$start)*partial;
    }
    public boolean betterburning$hasSoot() { return betterburning$remaining > 0; }
    public Plume betterburning$plume() {
        if (betterburning$smoke == null) betterburning$smoke = new Plume();
        return betterburning$smoke;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void betterburning$tick(CallbackInfo ci) {
        LivingEntity e = (LivingEntity)(Object)this;
        if (!(e.level() instanceof ClientLevel level)) return;
        boolean burning = e.displayFireAnimation();
        int lifetime = Heat.FADE + Heat.CHAR;
        if (!burning && betterburning$remaining == 0) return;
        boolean out = !burning && betterburning$remaining == lifetime;
        betterburning$remaining = burning ? lifetime : betterburning$remaining-1;
        betterburning$start = betterburning$end;
        betterburning$end = burning ? Math.min(1,betterburning$start+1f/Heat.IGNITE)
                : Math.max(0,betterburning$start-1f/Heat.FADE);
        if (betterburning$remaining == 0) betterburning$smoke = null;
        else if (!e.isInvisible() && (out || betterburning$end > 0 || betterburning$smoke != null))
            betterburning$plume().emit(level,e,betterburning$remaining-Heat.CHAR,out);
    }
}

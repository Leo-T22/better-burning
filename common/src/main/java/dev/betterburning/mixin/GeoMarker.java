package dev.betterburning.mixin;

import dev.betterburning.Mesh;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = {"com.geckolib.renderer.GeoEntityRenderer",
        "com.github.alexthe666.alexsmobs.client.render.compat.LivingEntityRenderer"}, remap = false)
abstract class GeoMarker implements Mesh.Geo {}

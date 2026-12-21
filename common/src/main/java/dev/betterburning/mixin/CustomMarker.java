package dev.betterburning.mixin;

import dev.betterburning.Mesh;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = {"traben.entity_model_features.models.parts.EMFModelPartRoot"}, remap = false)
abstract class CustomMarker implements Mesh.Custom {}

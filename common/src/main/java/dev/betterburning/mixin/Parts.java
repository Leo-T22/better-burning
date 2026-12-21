package dev.betterburning.mixin;

import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ModelPart.class)
public interface Parts {
    @Accessor("children") Map<String,ModelPart> betterburning$children();
    @Accessor("cubes") List<ModelPart.Cube> betterburning$cubes();
}

package io.github.friedkeenan.creeping_chill.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import io.github.friedkeenan.creeping_chill.SoulConversion;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

@Mixin(StructureTemplate.class)
public class DoSoulConversionInStructureTemplate {
    @ModifyExpressionValue(
        at = @At(
            value   = "INVOKE",
            target  = "Lnet/minecraft/world/level/block/state/BlockState;rotate(Lnet/minecraft/world/level/block/Rotation;)Lnet/minecraft/world/level/block/state/BlockState;",
            ordinal = 0
        ),

        method = "placeInWorld"
    )
    private BlockState doSoulConversionInStructureTemplate(
        BlockState original,

        ServerLevelAccessor level,

        @Local StructureTemplate.StructureBlockInfo info
    ) {
        if (SoulConversion.HasConversion(original)) {
            level.getChunk(info.pos()).markPosForPostprocessing(info.pos());
        }

        return original;
    }
}

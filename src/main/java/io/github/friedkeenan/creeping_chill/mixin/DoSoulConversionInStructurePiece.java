package io.github.friedkeenan.creeping_chill.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import io.github.friedkeenan.creeping_chill.SoulConversion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.StructurePiece;

@Mixin(StructurePiece.class)
public class DoSoulConversionInStructurePiece {
    @ModifyExpressionValue(
        at = @At(
            value  = "INVOKE",
            target = "Ljava/util/Set;contains(Ljava/lang/Object;)Z"
        ),

        method = "placeBlock"
    )
    private boolean doSoulConversionInStructurePlace(boolean original, @Local(argsOnly = true) BlockState block) {
        return original || SoulConversion.HasConversion(block);
    }
}

package io.github.friedkeenan.creeping_chill.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import io.github.friedkeenan.creeping_chill.SoulConversion;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

@Mixin(LevelChunk.class)
public class DoSoulConversionInWorldGen {
    @ModifyExpressionValue(
        at = @At(
            value  = "INVOKE",
            target = "Lnet/minecraft/world/level/chunk/LevelChunk;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"
        ),

        method = "postProcessGeneration"
    )
    private BlockState doSoulConversionInWorldGen(BlockState original, ServerLevel level, @Local BlockPos pos) {
        final var conversion = SoulConversion.GetConversion(original);
        if (conversion.isEmpty()) {
            return original;
        }

        if (!SoulConversion.ShouldConvertAt(pos, level)) {
            return original;
        }

        final var converted = conversion.get().output();

        /* Just 'setBlockAndUpdate' as otherwise the light levels can become out of sync. */
        level.setBlockAndUpdate(pos, converted);

        return converted;
    }
}

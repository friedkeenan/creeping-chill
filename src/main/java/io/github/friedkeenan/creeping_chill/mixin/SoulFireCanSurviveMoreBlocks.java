package io.github.friedkeenan.creeping_chill.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoulFireBlock;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(SoulFireBlock.class)
public class SoulFireCanSurviveMoreBlocks {
    @ModifyReturnValue(at = @At("RETURN"), method = "canSurvive")
    private boolean soulFireCanSurviveMoreBlocks(boolean original, BlockState block, LevelReader level, BlockPos pos) {
        /*
            NOTE: This could probably be more correct, but whatever.

            Messing with the 'canSurvive' method will not change the
            functionality of the static 'canSurviveOnBlock' method,
            which is what's used for choosing between soul and normal
            fire when first placed.

            NOTE: Also soul fire blocks never extinguish on their own,
            so even on weird blocks like ice, soul fire will not extinguish.
        */

        final var below = pos.below();

        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }
}

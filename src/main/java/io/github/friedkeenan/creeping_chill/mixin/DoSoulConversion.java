package io.github.friedkeenan.creeping_chill.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import io.github.friedkeenan.creeping_chill.SoulConversion;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(BlockBehaviour.class)
public class DoSoulConversion {
    @ModifyReturnValue(at = @At("RETURN"), method = "isRandomlyTicking")
    private boolean shouldRandomTickForSoulConvert(boolean original, BlockState block) {
        return original || SoulConversion.HasConversion(block);
    }

    @Inject(at = @At("HEAD"), method = "randomTick")
    private void soulConvertRandomTick(
        BlockState block, ServerLevel level, BlockPos pos, RandomSource random,

        CallbackInfo info
    ) {
        final var conversion = SoulConversion.GetConversion(block);
        if (conversion.isEmpty()) {
            return;
        }

        conversion.get().attempt(block, level, pos, random);
    }
}

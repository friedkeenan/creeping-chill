package io.github.friedkeenan.creeping_chill.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.serialization.MapCodec;

import io.github.friedkeenan.creeping_chill.RandomTickCacheRefresher;
import io.github.friedkeenan.creeping_chill.SoulConversion;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class ShouldDoSoulConversionInWorldGen extends StateHolder<Block, BlockState> implements RandomTickCacheRefresher {
    private ShouldDoSoulConversionInWorldGen(
        Block object,
        Reference2ObjectArrayMap<Property<?>, Comparable<?>> reference2ObjectArrayMap,
        MapCodec<BlockState> mapCodec
    ) {
        super(object, reference2ObjectArrayMap, mapCodec);
    }

    @Shadow
    private boolean isRandomlyTicking;

    @Shadow
    protected abstract BlockState asState();

    @ModifyReturnValue(at = @At("RETURN"), method = "hasPostProcess")
    private boolean shouldPostProcessForSoulConversion(boolean original) {
        return original || SoulConversion.HasConversion(this.asState());
    }

    @Override
    public void refreshRandomTickCache() {
        this.isRandomlyTicking = ((BlockBehaviorAccessor) this.owner).callIsRandomlyTicking(this.asState());
    }
}

package io.github.friedkeenan.creeping_chill.data;

import org.jetbrains.annotations.Nullable;

import com.mojang.datafixers.util.Either;

import io.github.friedkeenan.creeping_chill.CreepingChill;
import io.github.friedkeenan.creeping_chill.SoulConversion;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider.Entries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class SoulConversionBuilder {
    private BlockState input;

    @Nullable
    private BlockState output = null;

    @Nullable
    private String path = null;

    private SoulConversionBuilder(BlockState input) {
        this.input = input;
    }

    public static SoulConversionBuilder input(BlockState input) {
        return new SoulConversionBuilder(input);
    }

    public static SoulConversionBuilder input(Block input) {
        if (!input.getStateDefinition().getProperties().isEmpty()) {
            throw new IllegalStateException("Input block has more than one possible state");
        }

        return input(input.defaultBlockState());
    }

    public SoulConversionBuilder output(BlockState output) {
        this.output = output;

        return this;
    }

    public SoulConversionBuilder output(Block output) {
        if (!output.getStateDefinition().getProperties().isEmpty()) {
            throw new IllegalStateException("Input block has more than one possible state");
        }

        return this.output(output.defaultBlockState());
    }

    public SoulConversionBuilder path(String path) {
        this.path = path;

        return this;
    }

    private ResourceLocation location() {
        if (this.path != null) {
            return CreepingChill.resource(path);
        }

        final var input_location = BuiltInRegistries.BLOCK.getKey(this.input.getBlock());
        if (input_location.getNamespace() != "minecraft") {
            throw new IllegalStateException("Cannot create key for non-vanilla soul conversion input");
        }

        return CreepingChill.resource(input_location.getPath());
    }

    public void build(Entries entries) {
        if (this.output == null) {
            throw new IllegalStateException("Missing output for soul conversion");
        }

        final var key = ResourceKey.create(SoulConversion.REGISTRY, this.location());

        entries.add(key, Either.left(new SoulConversion(this.input, this.output)));
    }
}

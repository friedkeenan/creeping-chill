package io.github.friedkeenan.creeping_chill;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.event.registry.DynamicRegistrySetupCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public record SoulConversion(BlockState input, BlockState output) {
    private static class InvalidButNonRequired {
        public static final InvalidButNonRequired INSTANCE = new InvalidButNonRequired();

        private InvalidButNonRequired() {}

        @Override
        public boolean equals(Object other) {
            /* Always false so that we can have multiple invalid but non-required entries. */
            return false;
        }
    }

    private static final MapCodec<SoulConversion> BASIC_CODEC = RecordCodecBuilder.mapCodec(i ->
        i.group(
            BlockState.CODEC.fieldOf("input").forGetter(SoulConversion::input),
            BlockState.CODEC.fieldOf("output").forGetter(SoulConversion::output)
        ).apply(i, SoulConversion::new)
    );

    private static final MapCodec<Either<SoulConversion, InvalidButNonRequired>> MAP_CODEC = new MapCodec<>() {
        private static final MapCodec<Boolean> REQUIRED = Codec.BOOL.optionalFieldOf("required", true);

        @Override
        public <T> DataResult<Either<SoulConversion, InvalidButNonRequired>> decode(DynamicOps<T> ops, MapLike<T> input) {
            return REQUIRED.decode(ops, input).flatMap(required -> {
                final var conversion = BASIC_CODEC.decode(ops, input);
                if (conversion.isError() && !required) {
                    return DataResult.success(Either.right(InvalidButNonRequired.INSTANCE));
                }

                return conversion.map(Either::left);
            });
        }

        @Override
        public <T> RecordBuilder<T> encode(Either<SoulConversion, InvalidButNonRequired> input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            final var conversion = input.left();
            if (conversion.isPresent()) {
                return BASIC_CODEC.encode(conversion.get(), ops, prefix);
            }

            return REQUIRED.encode(false, ops, prefix);
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.concat(REQUIRED.keys(ops), BASIC_CODEC.keys(ops));
        }
    };

    public static final Codec<Either<SoulConversion, InvalidButNonRequired>> CODEC = MAP_CODEC.codec();

    public static final ResourceKey<Registry<Either<SoulConversion, InvalidButNonRequired>>> REGISTRY = ResourceKey.createRegistryKey(
        CreepingChill.resource("soul_conversion")
    );

    public static final TagKey<Biome> ALWAYS_CREEPING_BIOMES = TagKey.create(
        Registries.BIOME,
        CreepingChill.resource("is_always_creeping")
    );

    public static final SoundEvent SOUND = CreepingChill.registerSound("block.creeping_chill.convert_to_soul");

    private static final Map<BlockState, SoulConversion> BLOCK_TO_CONVERSION = new HashMap<>();

    public static boolean HasConversion(BlockState block) {
        return BLOCK_TO_CONVERSION.containsKey(block);
    }

    public static Optional<SoulConversion> GetConversion(BlockState block) {
        return Optional.ofNullable(BLOCK_TO_CONVERSION.get(block));
    }

    private static boolean ShouldAlwaysConvertAt(BlockPos pos, ServerLevel level) {
        final var biome = level.getBiome(pos);

        return biome.is(ALWAYS_CREEPING_BIOMES);
    }

    public static boolean ShouldConvertAt(BlockPos pos, ServerLevel level) {
        if (ShouldAlwaysConvertAt(pos, level)) {
            return true;
        }

        final var biome = level.getBiome(pos).value();

        if (!biome.hasPrecipitation()) {
            return false;
        }

        if (!biome.coldEnoughToSnow(pos, level.getSeaLevel())) {
            return false;
        }

        /* NOTE: Snow melts at light levels greater than 11. */
        if (level.getBrightness(LightLayer.SKY, pos) <= 11) {
            return false;
        }

        return true;
    }

    public static void bootstrap() {
        DynamicRegistries.register(REGISTRY, CODEC);

        DynamicRegistrySetupCallback.EVENT.register(registries -> {
            registries.registerEntryAdded(REGISTRY, (raw_id, id, entry) -> {
                final var conversion = entry.left();

                /* If the conversion is empty, then it was invalid but not required. */
                if (conversion.isEmpty()) {
                    return;
                }

                BLOCK_TO_CONVERSION.put(conversion.get().input(), conversion.get());

                conversion.get().refreshRandomTickCache();
            });
        });
    }

    private void refreshRandomTickCache() {
        ((RandomTickCacheRefresher) this.input()).refreshRandomTickCache();
    }

    private static void AddConvertParticles(BlockPos pos, ServerLevel level) {
        final var center = pos.getCenter();

        level.sendParticles(
            ParticleTypes.SOUL_FIRE_FLAME,

            center.x(),
            center.y(),
            center.z(),

            5,

            0.35,
            0.35,
            0.35,

            0.0
        );
    }

    public boolean attempt(BlockState block, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!block.equals(this.input())) {
            return false;
        }

        if (!ShouldAlwaysConvertAt(pos, level)) {
            /*
                This is the same condition as 'isBrightOutside'
                but without excluding fixed-time dimensions.
            */
            if (level.getSkyDarken() < 4) {
                return false;
            }

            if (!ShouldConvertAt(pos, level)) {
                return false;
            }
        }

        /* NOTE: No further randomness to change the block. */
        level.setBlockAndUpdate(pos, this.output());

        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(block));
        level.playSound(null, pos, SOUND, SoundSource.BLOCKS);
        AddConvertParticles(pos, level);

        return true;
    }

}

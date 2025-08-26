package io.github.friedkeenan.creeping_chill.data;

import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;

public class CreepingChillDataGenerator implements DataGeneratorEntrypoint {
    private static class SoulConversionProvider extends FabricDynamicRegistryProvider {
        public SoulConversionProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, registriesFuture);
        }

        @Override
        public String getName() {
            return "Soul Conversions";
        }

        @Override
        protected void configure(HolderLookup.Provider registries, Entries entries) {
            addConversions(Blocks.TORCH,      Blocks.SOUL_TORCH,      entries);
            addConversions(Blocks.WALL_TORCH, Blocks.SOUL_WALL_TORCH, entries);
            addConversions(Blocks.LANTERN,    Blocks.SOUL_LANTERN,    entries);
            addConversions(Blocks.CAMPFIRE,   Blocks.SOUL_CAMPFIRE,   entries);

            addConversions(Blocks.FIRE, Blocks.SOUL_FIRE, entries, FireBlock.AGE);
        }

        private static String conversionPath(BlockState input, Collection<Property<?>> properties) {
            var path = BuiltInRegistries.BLOCK.getKey(input.getBlock()).getPath();
            for (final var property : properties) {
                if (property.equals(CampfireBlock.LIT)) {
                    continue;
                }

                final var value = input.getValue(property);
                switch (value) {
                    case Boolean bool_value -> {
                        if (bool_value) {
                            path += "_" + property.getName();
                        }
                    }

                    case Integer int_value -> {
                        path += "_" + value;
                    }

                    case Direction direction -> {
                        path += "_" + direction.getName();
                    }

                    default -> {
                        throw new IllegalStateException("Unable to handle property for soul conversion");
                    }
                }
            }

            return path;
        }

        /* NOTE: Needed to appease the type checker, to separate the head property type from the rest. */
        private static <T extends Comparable<T>> Stream<BlockState> getPossibleStates(
            BlockState initial, Property<T> property
        ) {
            return property.getPossibleValues().stream()
                .map(value -> initial.setValue(property, value));
        }

        private static Stream<BlockState> collectPossibleStates(BlockState initial, Iterator<Property<?>> properties) {
            if (!properties.hasNext()) {
                return Stream.of();
            }

            var stream = Stream.of(initial);

            while (properties.hasNext()) {
                final var head = properties.next();

                stream = stream.flatMap(state -> getPossibleStates(state, head));
            }

            return stream;
        }

        private static void addConversions(Block input, Block output, Entries entries, Property<?>... properties) {
            Collection<BlockState> possible_states = null;
            if (properties.length <= 0) {
                possible_states = input.getStateDefinition().getPossibleStates();
            } else {
                possible_states = collectPossibleStates(input.defaultBlockState(), Arrays.stream(properties).iterator())
                    .toList();
            }

            for (final var input_state : possible_states) {
                if (input_state.hasProperty(BlockStateProperties.LIT) && !input_state.getValue(BlockStateProperties.LIT)) {
                    continue;
                }

                final var output_state = output.withPropertiesOf(input_state);

                final var path = conversionPath(input_state, input_state.getProperties());

                SoulConversionBuilder.input(input_state)
                    .output(output_state)
                    .path(path)
                    .build(entries);
            }
        }
    }

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        final var pack = generator.createPack();

        pack.addProvider(SoulConversionProvider::new);
    }
}

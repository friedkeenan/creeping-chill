package io.github.friedkeenan.creeping_chill;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CreepingChill implements ModInitializer {
    private static final String MOD_ID = "creeping-chill";
    public  static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static ResourceLocation resource(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static SoundEvent registerSound(String path) {
        final var location = resource(path);

        return Registry.register(BuiltInRegistries.SOUND_EVENT, location, SoundEvent.createVariableRangeEvent(location));
    }

    @Override
    public void onInitialize() {
        SoulConversion.bootstrap();
    }
}

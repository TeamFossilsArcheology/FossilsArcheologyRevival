package com.github.teamfossilsarcheology.fossil.fabric.world.biome;

import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import com.github.teamfossilsarcheology.fossil.world.feature.placement.ModPlacedFeatures;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;

/**
 * Fish spawns are added for both platforms in {@link ModPlacedFeatures#register()}
 */
public class FabricBiomeModifiers {

    public static void init() {
        if (FossilConfig.isEnabled(FossilConfig.GENERATE_MOAI)) {
            BiomeModifications.addFeature(context ->
                            context.getBiomeKey().equals(Biomes.BEACH) && context.getBiome().getBaseTemperature() > 0.2,
                    GenerationStep.Decoration.SURFACE_STRUCTURES,
                    ModPlacedFeatures.MOAI_STATUE_KEY);
        }
    }
}

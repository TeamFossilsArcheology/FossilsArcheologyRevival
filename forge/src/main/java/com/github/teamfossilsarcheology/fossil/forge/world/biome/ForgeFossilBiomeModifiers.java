package com.github.teamfossilsarcheology.fossil.forge.world.biome;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.world.feature.placement.ModPlacedFeatures;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.registries.ForgeRegistries;

import static net.minecraftforge.common.world.ForgeBiomeModifiers.AddFeaturesBiomeModifier;

public class ForgeFossilBiomeModifiers {
    public static final ResourceKey<BiomeModifier> ADD_MOAI_STATUE = createKey("add_moai_statue");

    public static void bootstrap(BootstapContext<BiomeModifier> context) {
        feature(ADD_MOAI_STATUE, ModPlacedFeatures.MOAI_STATUE_KEY, Biomes.BEACH, GenerationStep.Decoration.SURFACE_STRUCTURES, context);
    }

    private static void feature(ResourceKey<BiomeModifier> key, ResourceKey<PlacedFeature> feature, ResourceKey<Biome> biome, GenerationStep.Decoration generationStep, BootstapContext<BiomeModifier> context) {
        context.register(key, new AddFeaturesBiomeModifier(HolderSet.direct(context.lookup(Registries.BIOME).getOrThrow(biome)),
                HolderSet.direct(context.lookup(Registries.PLACED_FEATURE).getOrThrow(feature)), generationStep));
    }

    private static ResourceKey<BiomeModifier> createKey(String name) {
        return ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, FossilMod.location(name));
    }
}

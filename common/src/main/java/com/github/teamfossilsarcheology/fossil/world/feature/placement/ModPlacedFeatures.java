package com.github.teamfossilsarcheology.fossil.world.feature.placement;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import com.github.teamfossilsarcheology.fossil.entity.ModEntities;
import com.github.teamfossilsarcheology.fossil.world.feature.ModOreFeatures;
import dev.architectury.hooks.level.biome.BiomeProperties;
import dev.architectury.registry.level.biome.BiomeModifications;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.*;

import java.util.List;
import java.util.function.Supplier;

public class ModPlacedFeatures {
    public static final ResourceKey<PlacedFeature> MOAI_STATUE_KEY = createKey("moai_statue");

    private static ResourceKey<PlacedFeature> createKey(String name) {
        return ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, FossilMod.location(name));
    }

    private static final DeferredRegister<PlacedFeature> PLACED_FEATURES = DeferredRegister.create(FossilMod.MOD_ID, Registry.PLACED_FEATURE_REGISTRY);

    public static final RegistrySupplier<PlacedFeature> FOSSIL_BLOCK_UPPER = register("fossil_block_no_sandstone_placed_upper", ModOreFeatures.FOSSIL_BLOCK_NO_SANDSTONE,
            () -> commonOrePlacement(FossilConfig.FOSSIL_ORE_RARITY, // VeinsPerChunk
                    HeightRangePlacement.triangle(VerticalAnchor.absolute(76), VerticalAnchor.top())));
    public static final RegistrySupplier<PlacedFeature> FOSSIL_BLOCK_MIDDLE = register("fossil_block_placed_middle", ModOreFeatures.FOSSIL_BLOCK,
            () -> commonOrePlacement(FossilConfig.FOSSIL_ORE_RARITY, // VeinsPerChunk
                    HeightRangePlacement.triangle(VerticalAnchor.absolute(0), VerticalAnchor.absolute(75))));
    public static final RegistrySupplier<PlacedFeature> FOSSIL_BLOCK_DEEP = register("fossil_block_placed_deep", ModOreFeatures.FOSSIL_BLOCK,
            () -> commonOrePlacement(FossilConfig.FOSSIL_ORE_RARITY, // VeinsPerChunk
                    HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(0), VerticalAnchor.absolute(0))));
    public static final RegistrySupplier<PlacedFeature> VOLCANIC_ROCK = register("volcanic_rock_placed", ModOreFeatures.VOLCANIC_ROCK,
            () -> commonOrePlacement(2, HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(0))));
    public static final RegistrySupplier<PlacedFeature> PERMAFROST_BLOCK = register("permafrost_block_placed", ModOreFeatures.PERMAFROST_BLOCK,
            () -> commonOrePlacement(FossilConfig.PERMAFROST_RARITY, // VeinsPerChunk
                    HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(100), VerticalAnchor.aboveBottom(256))));
    public static final RegistrySupplier<PlacedFeature> ORE_AMBER = register("amber_ore_placed", ModOreFeatures.ORE_AMBER,
            () -> commonOrePlacement(2, HeightRangePlacement.triangle(VerticalAnchor.absolute(-10), VerticalAnchor.absolute(80))));
    public static final RegistrySupplier<PlacedFeature> ORE_AMBER_BURIED = register("ore_amber_buried", ModOreFeatures.ORE_AMBER_BURIED,
            () -> commonOrePlacement(5, HeightRangePlacement.triangle(VerticalAnchor.absolute(-10), VerticalAnchor.absolute(80))));

    private static RegistrySupplier<PlacedFeature> register(String name, RegistrySupplier<ConfiguredFeature<?, ?>> feature, Supplier<List<PlacementModifier>> modifiers) {
        return PLACED_FEATURES.register(name, () -> new PlacedFeature(
                BuiltinRegistries.CONFIGURED_FEATURE.getHolderOrThrow(ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, feature.getId())), modifiers.get()));
    }

    private static Holder<PlacedFeature> holder(RegistrySupplier<PlacedFeature> feature) {
        return BuiltinRegistries.PLACED_FEATURE.getHolderOrThrow(ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, feature.getId()));
    }

    public static void register() {
        PLACED_FEATURES.register();
        BiomeModifications.addProperties((context, mutable) -> {
            if (FossilConfig.isEnabled(FossilConfig.GENERATE_FOSSILS)) {
                mutable.getGenerationProperties().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, holder(FOSSIL_BLOCK_UPPER));
                mutable.getGenerationProperties().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, holder(FOSSIL_BLOCK_MIDDLE));
                mutable.getGenerationProperties().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, holder(FOSSIL_BLOCK_DEEP));
            }
            if (FossilConfig.isEnabled(FossilConfig.GENERATE_VOLCANIC_ROCK)) {
                mutable.getGenerationProperties().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, holder(VOLCANIC_ROCK));
            }
            if (FossilConfig.isEnabled(FossilConfig.GENERATE_PERMAFROST) && mutable.getClimateProperties().getTemperature() < 0.15) {
                mutable.getGenerationProperties().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, holder(PERMAFROST_BLOCK));
            }
            mutable.getGenerationProperties().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, holder(ORE_AMBER));
            mutable.getGenerationProperties().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, holder(ORE_AMBER_BURIED));
            if (context.getKey().filter(Biomes.SWAMP.location()::equals).isPresent()) {
                addConfigSpawn(mutable, FossilConfig.SPAWN_ALLIGATOR_GAR, FossilConfig.ALLIGATOR_GAR_SPAWN_WEIGHT, ModEntities.ALLIGATOR_GAR.get());
            } else if (context.hasTag(BiomeTags.IS_OCEAN)) {
                addConfigSpawn(mutable, FossilConfig.SPAWN_COELACANTH, FossilConfig.COELACANTH_SPAWN_WEIGHT, ModEntities.COELACANTH.get());
                addConfigSpawn(mutable, FossilConfig.SPAWN_NAUTILUS, FossilConfig.NAUTILUS_SPAWN_WEIGHT, ModEntities.NAUTILUS.get());
            } else if (context.hasTag(BiomeTags.IS_RIVER)) {
                addConfigSpawn(mutable, FossilConfig.SPAWN_BELUGA_STURGEON, FossilConfig.BELUGA_STURGEON_SPAWN_WEIGHT, ModEntities.BELUGA_STURGEON.get());
                addConfigSpawn(mutable, FossilConfig.SPAWN_LONGNOSE_GAR, FossilConfig.LONGNOSE_GAR_SPAWN_WEIGHT, ModEntities.LONGNOSE_GAR.get());
                addConfigSpawn(mutable, FossilConfig.SPAWN_SHOVELNOSE_STURGEON, FossilConfig.SHOVELNOSE_STURGEON_SPAWN_WEIGHT, ModEntities.SHOVELNOSE_STURGEON.get());
                addConfigSpawn(mutable, FossilConfig.SPAWN_WHITE_STURGEON, FossilConfig.WHITE_STURGEON_SPAWN_WEIGHT, ModEntities.WHITE_STURGEON.get());
            }
        });
    }

    private static void addConfigSpawn(BiomeProperties.Mutable mutable, String config, String configWeight, EntityType<?> entityType) {
        if (FossilConfig.isEnabled(config)) {
            mutable.getSpawnProperties().addSpawn(entityType.getCategory(), new MobSpawnSettings.SpawnerData(entityType, FossilConfig.getInt(configWeight), 1, 4));
        }
    }

    private static List<PlacementModifier> orePlacement(PlacementModifier placementModifier, PlacementModifier placementModifier2) {
        return List.of(placementModifier, InSquarePlacement.spread(), placementModifier2, BiomeFilter.biome());
    }

    private static List<PlacementModifier> commonOrePlacement(String configEntry, PlacementModifier placementModifier) {
        return orePlacement(new LazyCountPlacement(configEntry), placementModifier);
    }

    private static List<PlacementModifier> commonOrePlacement(int count, PlacementModifier placementModifier) {
        return orePlacement(CountPlacement.of(count), placementModifier);
    }

    private static List<PlacementModifier> rareOrePlacement(int rarity, PlacementModifier placementModifier) {
        return orePlacement(RarityFilter.onAverageOnceEvery(rarity), placementModifier);
    }
}

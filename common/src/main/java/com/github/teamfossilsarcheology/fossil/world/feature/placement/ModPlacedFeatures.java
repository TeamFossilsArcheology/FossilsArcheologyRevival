package com.github.teamfossilsarcheology.fossil.world.feature.placement;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import com.github.teamfossilsarcheology.fossil.entity.ModEntities;
import com.github.teamfossilsarcheology.fossil.world.feature.ModOreFeatures;
import com.github.teamfossilsarcheology.fossil.world.feature.configuration.ModConfiguredFeatures;
import dev.architectury.hooks.level.biome.BiomeProperties;
import dev.architectury.registry.level.biome.BiomeModifications;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.data.worldgen.StructureSets;
import net.minecraft.data.worldgen.features.CaveFeatures;
import net.minecraft.data.worldgen.features.MiscOverworldFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.ClampedNormalInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.placement.*;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;

import java.util.List;

public class ModPlacedFeatures {
    public static final Holder<PlacedFeature> LAKE_LAVA_VOLCANO = PlacementUtils.register("volcano_lake_lava", MiscOverworldFeatures.LAKE_LAVA,
            RarityFilter.onAverageOnceEvery(6), CountPlacement.of(6), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
            BiomeFilter.biome());
    public static final Holder<PlacedFeature> FOSSIL_VOLCANO = PlacementUtils.register("volcano_fossil", CaveFeatures.FOSSIL_COAL,
            RarityFilter.onAverageOnceEvery(10), InSquarePlacement.spread(), HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG),
            RandomOffsetPlacement.vertical(ClampedNormalInt.of(-9, 4, -16, -5)), BiomeFilter.biome());
    private static Holder<PlacedFeature> ashDiskVolcano;
    private static Holder<PlacedFeature> magmaDiskVolcano;
    private static Holder<PlacedFeature> coneVolcano;
    private static Holder<PlacedFeature> ventVolcano;

    static {
        StructureSets.register(ResourceKey.create(Registry.STRUCTURE_SET_REGISTRY, FossilMod.location("hell_boat")),
                ModConfiguredFeatures.HELL_BOAT, new LazyRandomSpreadPlacement(FossilConfig.HELL_SHIP_SPACING, FossilConfig.HELL_SHIP_SEPARATION,
                        RandomSpreadType.LINEAR, 92182587));
    }

    public static void register() {
        //Features that depend on ModConfiguredFeatures can't be called before the block registries have been initialized
        ashDiskVolcano = PlacementUtils.register("volcano_ash_disk", ModConfiguredFeatures.ASH_DISK,
                RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome());
        magmaDiskVolcano = PlacementUtils.register("volcano_magma_disk", ModConfiguredFeatures.MAGMA_DISK,
                RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome());
        coneVolcano = PlacementUtils.register("volcano_cone", ModConfiguredFeatures.VOLCANO_CONE,
                RarityFilter.onAverageOnceEvery(30), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome());
        ventVolcano = PlacementUtils.register("volcano_vent", ModConfiguredFeatures.VOLCANO_VENT,
                CountPlacement.of(1), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome());
        var moaiStatuePlaced = PlacementUtils.register("moai_statue", ModConfiguredFeatures.MOAI_STATUE, BiomeFilter.biome(),
                new LazyRarityFilter(FossilConfig.MOAI_RARITY), InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP_WORLD_SURFACE);

        var upperFossilBlockPlaced = PlacementUtils.register("fossil_block_no_sandstone_placed_upper", ModOreFeatures.FOSSIL_BLOCK_NO_SANDSTONE,
                commonOrePlacement(FossilConfig.FOSSIL_ORE_RARITY, // VeinsPerChunk
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(76), VerticalAnchor.top())));
        var middleFossilBlockPlaced = PlacementUtils.register("fossil_block_placed_middle", ModOreFeatures.FOSSIL_BLOCK,
                commonOrePlacement(FossilConfig.FOSSIL_ORE_RARITY, // VeinsPerChunk
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(0), VerticalAnchor.absolute(75))));
        var deepFossilBlockPlaced = PlacementUtils.register("fossil_block_placed_deep", ModOreFeatures.FOSSIL_BLOCK,
                commonOrePlacement(FossilConfig.FOSSIL_ORE_RARITY, // VeinsPerChunk
                        HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(0), VerticalAnchor.absolute(0))));

        var volcanicRockPlaced = PlacementUtils.register("volcanic_rock_placed", ModOreFeatures.VOLCANIC_ROCK,
                commonOrePlacement(2, HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(0))));

        var permafrostBlockPlaced = PlacementUtils.register("permafrost_block_placed", ModOreFeatures.PERMAFROST_BLOCK,
                commonOrePlacement(FossilConfig.PERMAFROST_RARITY, // VeinsPerChunk
                        HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(100), VerticalAnchor.aboveBottom(256))));
        var oreAmber = PlacementUtils.register("amber_ore_placed", ModOreFeatures.ORE_AMBER,
                commonOrePlacement(2, HeightRangePlacement.triangle(VerticalAnchor.absolute(-10), VerticalAnchor.absolute(80))));
        var oreAmberBuried = PlacementUtils.register("ore_amber_buried", ModOreFeatures.ORE_AMBER_BURIED,
                commonOrePlacement(5, HeightRangePlacement.triangle(VerticalAnchor.absolute(-10), VerticalAnchor.absolute(80))));
        BiomeModifications.addProperties((context, mutable) -> {
            if (FossilConfig.isEnabled(FossilConfig.GENERATE_FOSSILS)) {
                mutable.getGenerationProperties().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, upperFossilBlockPlaced);
                mutable.getGenerationProperties().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, middleFossilBlockPlaced);
                mutable.getGenerationProperties().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, deepFossilBlockPlaced);
            }
            if (FossilConfig.isEnabled(FossilConfig.GENERATE_VOLCANIC_ROCK)) {
                mutable.getGenerationProperties().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, volcanicRockPlaced);
            }
            if (FossilConfig.isEnabled(FossilConfig.GENERATE_PERMAFROST) && mutable.getClimateProperties().getTemperature() < 0.15) {
                mutable.getGenerationProperties().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, permafrostBlockPlaced);
            }
            mutable.getGenerationProperties().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, oreAmber);
            mutable.getGenerationProperties().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, oreAmberBuried);
            if (mutable.getCategory() == Biome.BiomeCategory.BEACH) {
                if (FossilConfig.isEnabled(FossilConfig.GENERATE_MOAI) && mutable.getClimateProperties().getTemperature() > 0.2) {
                    mutable.getGenerationProperties().addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, moaiStatuePlaced);
                }
            } else if (mutable.getCategory() == Biome.BiomeCategory.SWAMP) {
                addConfigSpawn(mutable, FossilConfig.SPAWN_ALLIGATOR_GAR, FossilConfig.ALLIGATOR_GAR_SPAWN_WEIGHT, ModEntities.ALLIGATOR_GAR.get());
            } else if (mutable.getCategory() == Biome.BiomeCategory.OCEAN) {
                addConfigSpawn(mutable, FossilConfig.SPAWN_COELACANTH, FossilConfig.COELACANTH_SPAWN_WEIGHT, ModEntities.COELACANTH.get());
                addConfigSpawn(mutable, FossilConfig.SPAWN_NAUTILUS, FossilConfig.NAUTILUS_SPAWN_WEIGHT, ModEntities.NAUTILUS.get());
            } else if (mutable.getCategory() == Biome.BiomeCategory.RIVER) {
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

    public static Holder<PlacedFeature> ashDiskVolcano() {
        return ashDiskVolcano;
    }

    public static Holder<PlacedFeature> magmaDiskVolcano() {
        return magmaDiskVolcano;
    }

    public static Holder<PlacedFeature> coneVolcano() {
        return coneVolcano;
    }

    public static Holder<PlacedFeature> ventVolcano() {
        return ventVolcano;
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

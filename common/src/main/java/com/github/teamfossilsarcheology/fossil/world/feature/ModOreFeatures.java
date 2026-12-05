package com.github.teamfossilsarcheology.fossil.world.feature;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.block.ModBlocks;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.Registry;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.List;
import java.util.function.Supplier;

import static net.minecraft.data.worldgen.features.OreFeatures.DEEPSLATE_ORE_REPLACEABLES;
import static net.minecraft.data.worldgen.features.OreFeatures.STONE_ORE_REPLACEABLES;

public class ModOreFeatures {
    private static final DeferredRegister<ConfiguredFeature<?, ?>> ORE_FEATURES = DeferredRegister.create(FossilMod.MOD_ID, Registry.CONFIGURED_FEATURE_REGISTRY);

    public static final RegistrySupplier<ConfiguredFeature<?, ?>> FOSSIL_BLOCK_NO_SANDSTONE = register("ore_fossil_block_without_sandstone",
            () -> new OreConfiguration(List.of(
                    target(Blocks.CALCITE, ModBlocks.CALCITE_FOSSIL),
                    target(Blocks.DRIPSTONE_BLOCK, ModBlocks.DRIPSTONE_FOSSIL),
                    target(Blocks.DEEPSLATE, ModBlocks.DEEPSLATE_FOSSIL),
                    OreConfiguration.target(STONE_ORE_REPLACEABLES, ModBlocks.STONE_FOSSIL.get().defaultBlockState()),
                    target(Blocks.TUFF, ModBlocks.TUFF_FOSSIL)), 6));
    public static final RegistrySupplier<ConfiguredFeature<?, ?>> FOSSIL_BLOCK = register("ore_fossil_block",
            () -> new OreConfiguration(List.of(
                    target(Blocks.CALCITE, ModBlocks.CALCITE_FOSSIL),
                    target(Blocks.DRIPSTONE_BLOCK, ModBlocks.DRIPSTONE_FOSSIL),
                    target(Blocks.DEEPSLATE, ModBlocks.DEEPSLATE_FOSSIL),
                    target(Blocks.RED_SANDSTONE, ModBlocks.RED_SANDSTONE_FOSSIL),
                    target(Blocks.SANDSTONE, ModBlocks.SANDSTONE_FOSSIL),
                    OreConfiguration.target(STONE_ORE_REPLACEABLES, ModBlocks.STONE_FOSSIL.get().defaultBlockState()),
                    target(Blocks.TUFF, ModBlocks.TUFF_FOSSIL)), 6));
    public static final RegistrySupplier<ConfiguredFeature<?, ?>> VOLCANIC_ROCK = register("ore_volcanic_rock",
            () -> new OreConfiguration(List.of(
                    OreConfiguration.target(DEEPSLATE_ORE_REPLACEABLES, ModBlocks.VOLCANIC_ROCK.get().defaultBlockState())), 24));
    public static final RegistrySupplier<ConfiguredFeature<?, ?>> PERMAFROST_BLOCK = register("ore_permafrost_block",
            () -> new OreConfiguration(List.of(
                    OreConfiguration.target(new TagMatchTest(BlockTags.DIRT), ModBlocks.PERMAFROST_BLOCK.get().defaultBlockState()),
                    OreConfiguration.target(new BlockMatchTest(Blocks.GRASS_BLOCK), ModBlocks.PERMAFROST_BLOCK.get().defaultBlockState())), 5));
    public static final RegistrySupplier<ConfiguredFeature<?, ?>> ORE_AMBER = register("ore_amber",
            () -> new OreConfiguration(amberTargets(), 3));
    public static final RegistrySupplier<ConfiguredFeature<?, ?>> ORE_AMBER_BURIED = register("ore_amber_buried",
            () -> new OreConfiguration(amberTargets(), 3, 1));

    private static RegistrySupplier<ConfiguredFeature<?, ?>> register(String name, Supplier<OreConfiguration> config) {
        return ORE_FEATURES.register(name, () -> new ConfiguredFeature<>(Feature.ORE, config.get()));
    }

    private static List<OreConfiguration.TargetBlockState> amberTargets() {
        return List.of(OreConfiguration.target(STONE_ORE_REPLACEABLES, ModBlocks.AMBER_ORE.get().defaultBlockState()));
    }

    private static OreConfiguration.TargetBlockState target(Block target, RegistrySupplier<? extends Block> block) {
        return OreConfiguration.target(new BlockMatchTest(target), block.get().defaultBlockState());
    }

    public static void register() {
        ORE_FEATURES.register();
    }
}

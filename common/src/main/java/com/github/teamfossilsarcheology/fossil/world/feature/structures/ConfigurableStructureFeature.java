package com.github.teamfossilsarcheology.fossil.world.feature.structures;

import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.JigsawFeature;
import net.minecraft.world.level.levelgen.feature.configurations.JigsawConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGeneratorSupplier;
import net.minecraft.world.level.levelgen.structure.pools.EmptyPoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Custom {@link JigsawFeature} that checks if the structure is enabled in the config and prevents it from generating on top of water.
 */
public class ConfigurableStructureFeature extends JigsawFeature {
    private static final int START_Y = 0;
    /** Distance in blocks between the columns that get checked for water */
    private static final int WATER_SAMPLE_STEP = 8;

    public ConfigurableStructureFeature() {
        super(JigsawConfiguration.CODEC, START_Y, true, true, ConfigurableStructureFeature::canGenerate);
    }

    private static boolean canGenerate(PieceGeneratorSupplier.Context<JigsawConfiguration> context) {
        Optional<ResourceKey<StructureTemplatePool>> key = context.config().startPool().unwrapKey();
        if (key.isEmpty() || !FossilConfig.isStructurePoolEnabled(key.get().location())) {
            return false;
        }
        return !isStartPieceOverWater(context);
    }

    /**
     * Recreates the footprint of the start piece the same way {@link net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement#addPieces JigsawPlacement#addPieces}
     * will and checks a grid of columns inside it for water.
     */
    private static boolean isStartPieceOverWater(PieceGeneratorSupplier.Context<JigsawConfiguration> context) {
        WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(0L));
        worldgenRandom.setLargeFeatureSeed(context.seed(), context.chunkPos().x, context.chunkPos().z);
        Rotation rotation = Rotation.getRandom(worldgenRandom);
        StructurePoolElement element = context.config().startPool().value().getRandomTemplate(worldgenRandom);
        if (element == EmptyPoolElement.INSTANCE) {
            return false;
        }
        BlockPos pos = new BlockPos(context.chunkPos().getMinBlockX(), START_Y, context.chunkPos().getMinBlockZ());
        BoundingBox box = element.getBoundingBox(context.structureManager(), pos, rotation);
        ChunkGenerator generator = context.chunkGenerator();
        LevelHeightAccessor heightAccessor = context.heightAccessor();

        int centerX = (box.minX() + box.maxX()) / 2;
        int centerZ = (box.minZ() + box.maxZ()) / 2;
        int centerY = generator.getFirstFreeHeight(centerX, centerZ, Heightmap.Types.WORLD_SURFACE_WG, heightAccessor);
        if (!context.validBiome().test(generator.getNoiseBiome(QuartPos.fromBlock(centerX), QuartPos.fromBlock(centerY), QuartPos.fromBlock(centerZ)))) {
            return false;
        }

        for (int x = box.minX(); ; x = Math.min(x + WATER_SAMPLE_STEP, box.maxX())) {
            for (int z = box.minZ(); ; z = Math.min(z + WATER_SAMPLE_STEP, box.maxZ())) {
                if (isWater(generator, heightAccessor, x, z)) {
                    return true;
                }
                if (z == box.maxZ()) {
                    break;
                }
            }
            if (x == box.maxX()) {
                break;
            }
        }
        return false;
    }

    private static boolean isWater(ChunkGenerator generator, LevelHeightAccessor heightAccessor, int x, int z) {
        int surface = generator.getFirstFreeHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, heightAccessor);
        int floor = generator.getFirstFreeHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, heightAccessor);
        return surface > floor;
    }

    @Override
    public GenerationStep.@NotNull Decoration step() {
        return GenerationStep.Decoration.SURFACE_STRUCTURES;
    }
}

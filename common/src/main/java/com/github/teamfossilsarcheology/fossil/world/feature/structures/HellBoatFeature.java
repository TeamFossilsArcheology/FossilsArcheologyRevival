package com.github.teamfossilsarcheology.fossil.world.feature.structures;

import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.RangeConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGenerator;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGeneratorSupplier;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class HellBoatFeature extends StructureFeature<RangeConfiguration> {
    private static final int BOAT_Y = 30;
    private static final int SAMPLE_STEP = 7;
    private static final int HULL_TOP = 7;
    private static final BlockPos[] MAST_TOPS = {new BlockPos(2, 18, 5), new BlockPos(14, 23, 5)};

    public HellBoatFeature() {
        super(RangeConfiguration.CODEC, HellBoatFeature::createGenerator);
    }

    private static boolean checkLocation(PieceGeneratorSupplier.Context<RangeConfiguration> context) {
        return FossilConfig.isEnabled(FossilConfig.GENERATE_HELL_SHIPS) && context.validBiome().test(context.chunkGenerator().getNoiseBiome(QuartPos.fromBlock(context.chunkPos().getMiddleBlockX()), QuartPos.fromBlock(64), QuartPos.fromBlock(context.chunkPos().getMiddleBlockZ())));
    }

    private static Optional<PieceGenerator<RangeConfiguration>> createGenerator(PieceGeneratorSupplier.Context<RangeConfiguration> context) {
        if (!checkLocation(context)) {
            return Optional.empty();
        }
        WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(0L));
        worldgenRandom.setLargeFeatureSeed(context.seed(), context.chunkPos().x, context.chunkPos().z);
        int x = context.chunkPos().getMinBlockX() + worldgenRandom.nextInt(16);
        int z = context.chunkPos().getMinBlockZ() + worldgenRandom.nextInt(16);
        Rotation rotation = Rotation.getRandom(worldgenRandom);
        BlockPos blockPos = new BlockPos(x, BOAT_Y, z);
        StructureTemplate template = context.structureManager().getOrCreate(HellBoatPiece.STRUCTURE);
        StructurePlaceSettings placeSettings = HellBoatPiece.makeSettings(rotation);
        BoundingBox box = template.getBoundingBox(placeSettings, blockPos);
        for (BlockPos mastTop : MAST_TOPS) {
            BlockPos top = StructureTemplate.calculateRelativePosition(placeSettings, mastTop).offset(blockPos);
            if (!isOpenLava(context, top.getX(), top.getZ(), top.getY())) {
                return Optional.empty();
            }
        }
        for (int checkX = box.minX(); ; checkX = Math.min(checkX + SAMPLE_STEP, box.maxX())) {
            for (int checkZ = box.minZ(); ; checkZ = Math.min(checkZ + SAMPLE_STEP, box.maxZ())) {
                if (!isOpenLava(context, checkX, checkZ, BOAT_Y + HULL_TOP)) {
                    return Optional.empty();
                }
                if (checkZ == box.maxZ()) {
                    break;
                }
            }
            if (checkX == box.maxX()) {
                break;
            }
        }

        return Optional.of((builder, generatorContext) -> builder.addPiece(new HellBoatPiece(generatorContext.structureManager(), blockPos, rotation)));
    }

    private static boolean isOpenLava(PieceGeneratorSupplier.Context<RangeConfiguration> context, int x, int z, int maxY) {
        NoiseColumn noiseColumn = context.chunkGenerator().getBaseColumn(x, z, context.heightAccessor());
        if (noiseColumn.getBlock(BOAT_Y + 1).getBlock() != Blocks.LAVA) {
            return false;
        }
        for (int y = BOAT_Y + 2; y <= maxY; y++) {
            if (!noiseColumn.getBlock(y).isAir()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public GenerationStep.@NotNull Decoration step() {
        return GenerationStep.Decoration.SURFACE_STRUCTURES;
    }
}

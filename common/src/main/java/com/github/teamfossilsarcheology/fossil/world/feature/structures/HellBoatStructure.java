package com.github.teamfossilsarcheology.fossil.world.feature.structures;

import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class HellBoatStructure extends Structure {
    public static final Codec<HellBoatStructure> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(settingsCodec(instance), HeightProvider.CODEC.fieldOf("height").forGetter(hellBoatStructure -> hellBoatStructure.height))
                    .apply(instance, HellBoatStructure::new)
    );
    private static final int BOAT_Y = 30;
    private static final int SAMPLE_STEP = 7;
    private static final int HULL_TOP = 7;
    private static final BlockPos[] MAST_TOPS = {new BlockPos(2, 18, 5), new BlockPos(14, 23, 5)};
    public final HeightProvider height;

    public HellBoatStructure(Structure.StructureSettings settings, HeightProvider height) {
        super(settings);
        this.height = height;
    }

    @Override
    public @NotNull Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        if (!FossilConfig.isEnabled(FossilConfig.GENERATE_HELL_SHIPS)) {
            return Optional.empty();
        }
        WorldgenRandom worldgenRandom = context.random();
        int x = context.chunkPos().getMinBlockX() + worldgenRandom.nextInt(16);
        int z = context.chunkPos().getMinBlockZ() + worldgenRandom.nextInt(16);
        Rotation rotation = Rotation.getRandom(worldgenRandom);
        BlockPos blockPos = new BlockPos(x, BOAT_Y, z);
        StructureTemplate template = context.structureTemplateManager().getOrCreate(HellBoatPiece.STRUCTURE);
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

        return Optional.of(new Structure.GenerationStub(blockPos, builder -> builder.addPiece(new HellBoatPiece(context.structureTemplateManager(), blockPos, rotation))));
    }

    private static boolean isOpenLava(GenerationContext context, int x, int z, int maxY) {
        NoiseColumn noiseColumn = context.chunkGenerator().getBaseColumn(x, z, context.heightAccessor(), context.randomState());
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
    public @NotNull StructureType<?> type() {
        return ModStructureType.HELL_BOAT;
    }
}

package com.github.teamfossilsarcheology.fossil.forge.data.providers;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.block.ModBlocks;
import com.github.teamfossilsarcheology.fossil.block.PrehistoricPlantInfo;
import com.github.teamfossilsarcheology.fossil.block.custom_blocks.*;
import com.github.teamfossilsarcheology.fossil.block.custom_blocks.TallFlowerBlock;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.client.model.generators.ModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static com.github.teamfossilsarcheology.fossil.block.ModBlocks.*;

public class ModBlockStateProvider extends BlockStateProvider {

    public static final String BLOCK_FOLDER2 = "block/";
    private final ModBlockModelProvider blockModels;
    private final ModItemProvider itemModels;

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, FossilMod.MOD_ID, exFileHelper);
        blockModels = new ModBlockModelProvider(output, exFileHelper);
        itemModels = new ModItemProvider(output, exFileHelper);
    }

    @Override
    public ModBlockModelProvider models() {
        return blockModels;
    }

    @Override
    public ModItemProvider itemModels() {
        return itemModels;
    }

    @Override
    protected void registerStatesAndModels() {
        //Plants
        for (PrehistoricPlantInfo info : PrehistoricPlantInfo.values()) {
            if (info == PrehistoricPlantInfo.DIPTERIS || info == PrehistoricPlantInfo.ZAMITES) {
                customModelDoublePlant(info.getPlantBlock());
                continue;
            }
            BushBlock flower = info.getPlantBlock();
            if (flower instanceof ShortBerryBushBlock shortBerry) {
                shortBerryBlock(info, shortBerry);
            } else if (flower instanceof TallBerryBushBlock tallBerry) {
                tallBerryBlock(info, tallBerry);
            } else if (flower instanceof ShortFlowerBlock shortFlower) {
                shortFlowerBlock(shortFlower);
            } else if (flower instanceof TallFlowerBlock tallFlower) {
                tallFlowerBlock(tallFlower);
            } else if (flower instanceof FourTallFlowerBlock tallFlower) {
                fourTallFlowerBlock(tallFlower);
            }
            if (info == PrehistoricPlantInfo.WELWITSCHIA) {
                itemModels().customItem(flower.asItem(), "plant");
            }
        }
        var blockState = getVariantBuilder(FERNS.get());
        ResourceLocation[] textures = IntStream.rangeClosed(0, FernsBlock.UPPER_MAX_AGE).mapToObj(age -> FossilMod.location("block/plants/plant_ferns_stage" + age)).toArray(ResourceLocation[]::new);
        models().registerExistingTexture(textures);
        ResourceLocation fernsCrop = FossilMod.location("block/plant_ferns_template");
        models().registerExistingModel(fernsCrop);
        for (int i = 0; i <= FernsBlock.UPPER_MAX_AGE; i++) {
            blockState.partialState().with(FernsBlock.AGE, i).setModels(new ConfiguredModel(models().singleTexture("block/plants/plant_ferns_stage" + i, fernsCrop, "crop", textures[i])));
        }
        //Vases
        ResourceLocation amphoraTemplateBase = FossilMod.location("block/template_vase_amphora_base");
        ResourceLocation amphoraTemplateTop = FossilMod.location("block/template_vase_amphora_top");
        ResourceLocation kylixTemplate = FossilMod.location("block/template_vase_kylix");
        ResourceLocation voluteTemplate = FossilMod.location("block/template_vase_volute");
        models().registerExistingModel(amphoraTemplateBase, amphoraTemplateTop, kylixTemplate, voluteTemplate);
        for (RegistrySupplier<VaseBlock> vaseReg : ModBlocks.VASES) {
            VaseBlock block = vaseReg.get();
            if (block instanceof AmphoraVaseBlock) {
                amphora(block, amphoraTemplateBase, amphoraTemplateTop);
            } else if (block instanceof KylixVaseBlock) {
                vaseBlock(block, kylixTemplate);
            } else if (block instanceof VoluteVaseBlock) {
                vaseBlock(block, voluteTemplate);
            }
        }
        //Figurines
        for (RegistrySupplier<FigurineBlock> figurine : FIGURINES) {
            figurineBlock(figurine.get());
        }
        //Buildings Blocks
        ModBlocks.BLOCKS.forEach(supplier -> supplier.ifPresent(this::registerExistingTextures));
        ResourceLocation ancientStone = blockTexture(ANCIENT_STONE_BRICKS.get());
        simpleBlock(ANCIENT_STONE.get());
        simpleBlock(ANCIENT_STONE_BRICKS.get());
        slabBlock(ANCIENT_STONE_SLAB.get(), ancientStone);
        stairsBlock(ANCIENT_STONE_STAIRS.get(), ancientStone);
        wallBlock(ANCIENT_STONE_WALL.get(), ancientStone);

        var ancientWood = ANCIENT_WOOD_PLANKS.get();
        customBlock(ANCIENT_WOOD_PLANKS.get(), "wood");
        woodSlabBlock(ANCIENT_WOOD_SLAB.get(), ancientWood);
        woodStairsBlock(ANCIENT_WOOD_STAIRS.get(), ancientWood);
        logBlock(ANCIENT_WOOD_LOG.get());

        ResourceLocation volcanicBrick = blockTexture(VOLCANIC_BRICKS.get());
        simpleBlock(VOLCANIC_ASH.get());
        simpleBlock(VOLCANIC_ROCK.get());
        simpleBlock(VOLCANIC_BRICKS.get());
        slabBlock(VOLCANIC_BRICK_SLAB.get(), volcanicBrick);
        stairsBlock(VOLCANIC_BRICK_STAIRS.get(), volcanicBrick);
        wallBlock(VOLCANIC_BRICK_WALL.get(), volcanicBrick);

        ResourceLocation volcanicTile = blockTexture(VOLCANIC_TILES.get());
        simpleBlock(VOLCANIC_TILES.get());
        slabBlock(VOLCANIC_TILE_SLAB.get(), volcanicTile);
        stairsBlock(VOLCANIC_TILE_STAIRS.get(), volcanicTile);
        wallBlock(VOLCANIC_TILE_WALL.get(), volcanicTile);

        var calamites = CALAMITES_PLANKS.get();
        customBlock(CALAMITES_PLANKS.get(), "wood");
        woodStairsBlock(CALAMITES_STAIRS.get(), calamites);
        woodSlabBlock(CALAMITES_SLAB.get(), calamites);
        fenceBlock(CALAMITES_FENCE.get(), calamites);
        fenceGateBlock(CALAMITES_FENCE_GATE.get(), calamites);
        doorBlock(CALAMITES_DOOR.get());
        trapdoorBlock(CALAMITES_TRAPDOOR.get(), true);
        buttonBlock(CALAMITES_BUTTON.get(), calamites);
        pressurePlateBlock(CALAMITES_PRESSURE_PLATE.get(), calamites);
        logBlock(CALAMITES_LOG.get());
        woodBlock(CALAMITES_WOOD.get(), CALAMITES_LOG.get());
        logBlock(STRIPPED_CALAMITES_LOG.get());
        woodBlock(STRIPPED_CALAMITES_WOOD.get(), STRIPPED_CALAMITES_LOG.get());
        leavesBlock(CALAMITES_LEAVES.get());
        crossBlock(CALAMITES_SAPLING.get());

        var cordaites = CORDAITES_PLANKS.get();
        customBlock(CORDAITES_PLANKS.get(), "wood");
        woodStairsBlock(CORDAITES_STAIRS.get(), cordaites);
        woodSlabBlock(CORDAITES_SLAB.get(), cordaites);
        fenceBlock(CORDAITES_FENCE.get(), cordaites);
        fenceGateBlock(CORDAITES_FENCE_GATE.get(), cordaites);
        doorBlock(CORDAITES_DOOR.get());
        trapdoorBlock(CORDAITES_TRAPDOOR.get(), true);
        buttonBlock(CORDAITES_BUTTON.get(), cordaites);
        pressurePlateBlock(CORDAITES_PRESSURE_PLATE.get(), cordaites);
        logBlock(CORDAITES_LOG.get());
        woodBlock(CORDAITES_WOOD.get(), CORDAITES_LOG.get());
        logBlock(STRIPPED_CORDAITES_LOG.get());
        woodBlock(STRIPPED_CORDAITES_WOOD.get(), STRIPPED_CORDAITES_LOG.get());
        leavesBlock(CORDAITES_LEAVES.get());
        crossBlock(CORDAITES_SAPLING.get());

        var mutantTree = MUTANT_TREE_PLANKS.get();
        customBlock(MUTANT_TREE_PLANKS.get(), "wood");
        woodStairsBlock(MUTANT_TREE_STAIRS.get(), mutantTree);
        woodSlabBlock(MUTANT_TREE_SLAB.get(), mutantTree);
        fenceBlock(MUTANT_TREE_FENCE.get(), mutantTree);
        fenceGateBlock(MUTANT_TREE_FENCE_GATE.get(), mutantTree);
        doorBlock(MUTANT_TREE_DOOR.get());
        trapdoorBlock(MUTANT_TREE_TRAPDOOR.get(), true);
        buttonBlock(MUTANT_TREE_BUTTON.get(), mutantTree);
        pressurePlateBlock(MUTANT_TREE_PRESSURE_PLATE.get(), mutantTree);
        logBlock(MUTANT_TREE_LOG.get());
        woodBlock(MUTANT_TREE_WOOD.get(), MUTANT_TREE_LOG.get());
        logBlock(STRIPPED_MUTANT_TREE_LOG.get());
        woodBlock(STRIPPED_MUTANT_TREE_WOOD.get(), STRIPPED_MUTANT_TREE_LOG.get());
        leavesBlock(MUTANT_TREE_LEAVES.get());
        crossBlock(MUTANT_TREE_SAPLING.get());
        horizontalBlock(MUTANT_TREE_TUMOR.get(), existingModel(MUTANT_TREE_TUMOR.get()));
        vineBlock((VineBlock) MUTANT_TREE_VINE.get());

        var palm = PALM_PLANKS.get();
        customBlock(PALM_PLANKS.get(), "wood");
        woodStairsBlock(PALM_STAIRS.get(), palm);
        woodSlabBlock(PALM_SLAB.get(), palm);
        fenceBlock(PALM_FENCE.get(), palm);
        fenceGateBlock(PALM_FENCE_GATE.get(), palm);
        doorBlock(PALM_DOOR.get());
        trapdoorBlock(PALM_TRAPDOOR.get(), true);
        buttonBlock(PALM_BUTTON.get(), palm);
        pressurePlateBlock(PALM_PRESSURE_PLATE.get(), palm);
        logBlock(PALM_LOG.get());
        woodBlock(PALM_WOOD.get(), PALM_LOG.get());
        logBlock(STRIPPED_PALM_LOG.get());
        woodBlock(STRIPPED_PALM_WOOD.get(), STRIPPED_PALM_LOG.get());
        leavesBlock(PALM_LEAVES.get());
        crossBlock(PALM_SAPLING.get());

        var sigillaria = SIGILLARIA_PLANKS.get();
        customBlock(SIGILLARIA_PLANKS.get(), "wood");
        woodStairsBlock(SIGILLARIA_STAIRS.get(), sigillaria);
        woodSlabBlock(SIGILLARIA_SLAB.get(), sigillaria);
        fenceBlock(SIGILLARIA_FENCE.get(), sigillaria);
        fenceGateBlock(SIGILLARIA_FENCE_GATE.get(), sigillaria);
        doorBlock(SIGILLARIA_DOOR.get());
        trapdoorBlock(SIGILLARIA_TRAPDOOR.get(), true);
        buttonBlock(SIGILLARIA_BUTTON.get(), sigillaria);
        pressurePlateBlock(SIGILLARIA_PRESSURE_PLATE.get(), sigillaria);
        logBlock(SIGILLARIA_LOG.get());
        woodBlock(SIGILLARIA_WOOD.get(), SIGILLARIA_LOG.get());
        logBlock(STRIPPED_SIGILLARIA_LOG.get());
        woodBlock(STRIPPED_SIGILLARIA_WOOD.get(), STRIPPED_SIGILLARIA_LOG.get());
        leavesBlock(SIGILLARIA_LEAVES.get());
        crossBlock(SIGILLARIA_SAPLING.get());

        var tempskya = TEMPSKYA_PLANKS.get();
        customBlock(TEMPSKYA_PLANKS.get(), "wood");
        woodStairsBlock(TEMPSKYA_STAIRS.get(), tempskya);
        woodSlabBlock(TEMPSKYA_SLAB.get(), tempskya);
        fenceBlock(TEMPSKYA_FENCE.get(), tempskya);
        fenceGateBlock(TEMPSKYA_FENCE_GATE.get(), tempskya);
        doorBlock(TEMPSKYA_DOOR.get());
        trapdoorBlock(TEMPSKYA_TRAPDOOR.get(), true);
        buttonBlock(TEMPSKYA_BUTTON.get(), tempskya);
        pressurePlateBlock(TEMPSKYA_PRESSURE_PLATE.get(), tempskya);
        logBlock(TEMPSKYA_LOG.get());
        woodBlock(TEMPSKYA_WOOD.get(), TEMPSKYA_LOG.get());
        logBlock(STRIPPED_TEMPSKYA_LOG.get());
        woodBlock(STRIPPED_TEMPSKYA_WOOD.get(), STRIPPED_TEMPSKYA_LOG.get());
        crossBlock(TEMPSKYA_SAPLING.get());
        horizontalBlock(TEMPSKYA_LEAF.get(), existingModel(TEMPSKYA_LEAF.get()));
        itemModels().customItem(key(TEMPSKYA_LEAF.get()), "plant");
        getVariantBuilder(TEMPSKYA_TOP.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(existingModel(state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER ? "tempskya_top_empty" : "tempskya_top")).build());
        itemModels().customItem(key(TEMPSKYA_TOP.get()), "plant");

        //Machine blocks
        machineHorizontalBlock(ANALYZER.get());
        machineHorizontalBlock(BUBBLE_BLOWER.get());
        simpleBlock(CULTURE_VAT.get(), existingModel(CULTURE_VAT.get()));
        itemModels().blockItem(key(CULTURE_VAT.get()));
        machineHorizontalBlock(SIFTER.get());
        machineHorizontalBlock(WORKTABLE.get());
        ModelFile[] feeder = {machineModel("feeder", ""), machineModel("feeder", "_plant"), machineModel("feeder", "_meat"), machineModel("feeder", "_both")};
        itemModels().blockItem(key(FEEDER.get()));
        getVariantBuilder(FEEDER.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(feeder[(state.getValue(FeederBlock.CARN) ? 2 : 0) + (state.getValue(FeederBlock.HERB) ? 1 : 0)])
                .rotationY((int) ((state.getValue(FeederBlock.FACING).toYRot() + 180) % 360))
                .build());
        itemModels().blockItem(key(DRUM.get()), "0");

        simpleBlock(AMBER_BLOCK.get());
        simpleBlock(AMBER_ORE.get());
        amberChunkBlock(AMBER_CHUNK.get());
        amberChunkBlock(AMBER_CHUNK_DOMINICAN.get());
        amberChunkBlock(AMBER_CHUNK_MOSQUITO.get());
        simpleBlock(DENSE_SAND.get());
        simpleBlock(ICED_DIRT.get());
        simpleBlock(PERMAFROST_BLOCK.get());
        simpleBlock(TARRED_DIRT.get());
        paleoBlock(CALCITE_FOSSIL.get());
        paleoBlock(DEEPSLATE_FOSSIL.get());
        paleoBlock(DRIPSTONE_FOSSIL.get());
        paleoBlock(RED_SANDSTONE_FOSSIL.get());
        paleoBlock(SANDSTONE_FOSSIL.get());
        paleoBlock(STONE_FOSSIL.get());
        paleoBlock(TUFF_FOSSIL.get());

        simpleBlock(HOME_PORTAL.get());
        horizontalBlockWithBack(SKULL_BLOCK.get(), "side", "front_off", "side", "back");
        horizontalBlockWithBack(SKULL_LANTERN.get(), "skull", "side", "front_on", "side", "back");
        horizontalBlock(SHELL.get(), existingModel(SHELL.get()));
        itemModels().basicItem(key(SHELL.get()));
        slimeTrailBlock(SLIME_TRAIL.get());
        itemModels().blockItem(key(ANCIENT_GLASS.get()), "all");
        itemModels().blockItem(key(REINFORCED_GLASS.get()), "all");
        itemModels().simpleItem(key(SMALL_CHAIN_FENCE.get()), "block", "");
        itemModels().simpleItem(key(LARGE_CHAIN_FENCE.get()), "block", "");

        ModelFile head = existingModel("comfy_bed_head");
        ModelFile foot = existingModel("comfy_bed_foot");
        getVariantBuilder(COMFY_BED.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(BedBlock.PART) == BedPart.HEAD ? head : foot)
                .rotationY((int) state.getValue(BedBlock.FACING).toYRot())
                .build(), BedBlock.OCCUPIED);

        simpleBlock(ANU_PORTAL.get(), models().cubeAll("anu_portal", mcLoc("block/nether_portal")));
        particleOnly(ANU_BARRIER_FACE.get(), Blocks.NETHER_PORTAL);
        particleOnly(ANU_BARRIER_ORIGIN.get(), Blocks.NETHER_PORTAL);
        particleOnly(ANCIENT_CHEST.get(), new ResourceLocation("block/ancient_debris_side"));
        particleOnly(ANU_STATUE.get(), Blocks.NETHER_BRICKS);
        particleOnly(ANUBITE_STATUE.get(), Blocks.NETHER_BRICKS);
        particleOnly(SARCOPHAGUS.get(), VOLCANIC_BRICKS.get());
        particleOnly(TAR.get(), FossilMod.location("block/tar_still"));

        simpleBlock(OBSIDIAN_SPIKES.get(), models().crop(key(OBSIDIAN_SPIKES.get()).getPath(), blockTexture(OBSIDIAN_SPIKES.get())));
        itemModels().simpleItem(key(OBSIDIAN_SPIKES.get()), "block", "");
        simpleBlock(FAKE_OBSIDIAN.get(), existingModel(Blocks.OBSIDIAN));

        emptyModel(INVISIBLE_LEAVES.get());
        emptyModel(ASH_VENT.get());
    }

    public void horizontalBlockWithBack(Block block, String top, String front, String side, String back) {
        horizontalBlockWithBack(block, key(block).getPath(), top, front, side, back);
    }

    public void horizontalBlockWithBack(Block block, String prefix, String top, String front, String side, String back) {
        itemModels().blockItem(key(block));
        prefix = ModelProvider.BLOCK_FOLDER + "/" + prefix;
        horizontalBlock(block,
                models().orientableWithBack(key(block).getPath(),
                        FossilMod.location(prefix + "_" + top),
                        FossilMod.location(prefix + "_" + front),
                        FossilMod.location(prefix + "_" + side),
                        FossilMod.location(prefix + "_" + back)));
    }

    public void particleOnly(Block block, Block particle) {
        particleOnly(block, blockTexture(particle));
    }

    public void particleOnly(Block block, ResourceLocation particleTexture) {
        models().registerExistingTexture(particleTexture);
        getVariantBuilder(block).partialState().setModels(new ConfiguredModel(models().particleOnly(key(block).getPath(), particleTexture.toString())));
    }

    public void emptyModel(Block block) {
        getVariantBuilder(block).partialState().setModels(new ConfiguredModel(models().getBuilder(key(block).getPath())));
    }

    public void registerExistingTextures(Block... blocks) {
        for (Block block : blocks) {
            models().registerExistingTexture(blockTexture(block));
        }
    }

    public void woodBlock(RotatedPillarBlock block, RotatedPillarBlock log) {
        itemModels().blockItem(key(block), "wood", "");
        ResourceLocation texture = blockModels.key(log, "wood");
        ModelFile wood = models().cubeColumn(key(block).getPath(), texture, texture);
        axisBlock(block, wood, wood);
    }

    @Override
    public void logBlock(RotatedPillarBlock block) {
        itemModels().blockItem(key(block), "wood", "");
        ResourceLocation texture = blockModels.key(block, "wood");
        ResourceLocation textureTop = expand(texture, "_top");
        models().registerExistingTexture(textureTop);
        axisBlock(block, texture, textureTop);
    }

    public void paleoBlock(Block block) {
        customBlock(block, "paleontology");
    }

    public void customBlock(Block block, String subFolder) {
        itemModels().blockItem(key(block), subFolder, "");
        simpleBlock(block, models().cubeAll(key(block).getPath(), blockModels.key(block, subFolder)));
    }

    @Override
    public void simpleBlock(Block block) {
        itemModels().blockItem(key(block));
        super.simpleBlock(block);
    }

    public void woodStairsBlock(StairBlock block, Block textureBlock) {
        itemModels().blockItem(key(block), "wood", "");
        super.stairsBlock(block, blockModels.key(textureBlock, "wood"));
    }

    @Override
    public void stairsBlock(StairBlock block, ResourceLocation texture) {
        itemModels().blockItem(key(block));
        super.stairsBlock(block, texture);
    }

    public void woodSlabBlock(SlabBlock block, Block textureBlock) {
        ResourceLocation texture = blockModels.key(textureBlock, "wood");
        itemModels().blockItem(key(block), "wood", "");
        getVariantBuilder(block)
                .partialState().with(SlabBlock.TYPE, SlabType.BOTTOM).addModels(new ConfiguredModel(models().slab(key(block).getPath(), texture, texture, texture)))
                .partialState().with(SlabBlock.TYPE, SlabType.TOP).addModels(new ConfiguredModel(models().slabTop(key(block).getPath() + "_top", texture, texture, texture)))
                .partialState().with(SlabBlock.TYPE, SlabType.DOUBLE).addModels(new ConfiguredModel(models().getExistingFile(key(textureBlock))));
    }

    public void slabBlock(SlabBlock block, ResourceLocation texture) {
        itemModels().blockItem(key(block));
        getVariantBuilder(block)
                .partialState().with(SlabBlock.TYPE, SlabType.BOTTOM).addModels(new ConfiguredModel(models().slab(key(block).getPath(), texture, texture, texture)))
                .partialState().with(SlabBlock.TYPE, SlabType.TOP).addModels(new ConfiguredModel(models().slabTop(key(block).getPath() + "_top", texture, texture, texture)))
                .partialState().with(SlabBlock.TYPE, SlabType.DOUBLE).addModels(new ConfiguredModel(models().getExistingFile(texture)));
    }

    @Override
    public void wallBlock(WallBlock block, ResourceLocation texture) {
        itemModels().blockItem(key(block), "inventory");
        models().singleTexture(BLOCK_FOLDER2 + key(block).getPath() + "_inventory", mcLoc("wall_inventory"), "wall", texture);
        super.wallBlock(block, texture);
    }

    public void fenceBlock(FenceBlock block, Block textureBlock) {
        ResourceLocation texture = blockModels.key(textureBlock, "wood");
        itemModels().blockItem(key(block), "wood", "inventory");
        models().singleTexture(BLOCK_FOLDER2 + key(block).getPath() + "_inventory", mcLoc("fence_inventory"), texture);
        //getVariantBuilder(block).partialState().setModels(ConfiguredModel.builder().modelFile(file).buildLast());
        super.fenceBlock(block, texture);
    }

    public void fenceGateBlock(FenceGateBlock block, Block textureBlock) {
        itemModels().blockItem(key(block), "wood", "");
        super.fenceGateBlock(block, blockModels.key(textureBlock, "wood"));
    }

    private ResourceLocation expand(ResourceLocation location, String suffix) {
        return new ResourceLocation(location.getNamespace(), location.getPath() + suffix);
    }

    public void doorBlock(DoorBlock block) {
        itemModels().simpleItem(key(block), "item", "wood");
        ResourceLocation bottom = blockModels.key(key(block), "wood", "", "bottom");
        ResourceLocation top = blockModels.key(key(block), "wood", "", "top");
        models().registerExistingTexture(bottom, top);
        super.doorBlock(block, bottom, top);
    }

    public void trapdoorBlock(TrapDoorBlock block, boolean orientable) {
        itemModels().blockItem(key(block), "wood", "bottom");
        ResourceLocation texture = blockModels.key(block, "wood");
        models().registerExistingTexture(texture);
        super.trapdoorBlock(block, texture, orientable);
    }

    public void buttonBlock(ButtonBlock block, Block textureBlock) {
        itemModels().blockItem(key(block), "wood", "inventory");
        ResourceLocation texture = blockModels.key(textureBlock, "wood");
        models().singleTexture(BLOCK_FOLDER2 + key(block).getPath() + "_inventory", mcLoc("button_inventory"), texture);
        //getVariantBuilder(block).partialState().setModels(ConfiguredModel.builder().modelFile(file).buildLast());
        super.buttonBlock(block, texture);
    }

    public void pressurePlateBlock(PressurePlateBlock block, Block textureBlock) {
        itemModels().blockItem(key(block), "wood", "");
        super.pressurePlateBlock(block, blockModels.key(textureBlock, "wood"));
    }

    public void crossBlock(Block block) {
        itemModels().simpleItem(key(block), "block", "wood");
        ResourceLocation texture = blockModels.key(block, "wood");
        models().registerExistingTexture(texture);
        ModelFile file = models().singleTexture(BLOCK_FOLDER2 + key(block).getPath(), mcLoc("cross"), "cross", texture);
        getVariantBuilder(block).partialState().setModels(ConfiguredModel.builder().modelFile(file).buildLast());
    }

    public void leavesBlock(LeavesBlock block) {
        itemModels().blockItem(key(block), "wood", "");
        ResourceLocation texture = blockModels.key(block, "wood");
        models().registerExistingTexture(texture);
        ModelFile file = models().singleTexture(BLOCK_FOLDER2 + key(block).getPath(), mcLoc("leaves"), "all", texture);
        getVariantBuilder(block).partialState().setModels(ConfiguredModel.builder().modelFile(file).buildLast());
    }

    public void amphora(VaseBlock block, ResourceLocation templateBase, ResourceLocation templateTop) {
        itemModels().vaseItem(key(block));
        ResourceLocation base = FossilMod.location("block/vases/vase_amphora_base");
        if (block == AMPHORA_VASE_DAMAGED.get()) {
            base = FossilMod.location("block/vases/vase_amphora_base_damaged");
        }
        ResourceLocation color = FossilMod.location("block/vases/" + key(block).getPath());
        models().registerExistingTexture(base, color);
        ModelFile fileBase = models().withExistingParent("block/vases/" + key(block).getPath() + "_base", templateBase)
                .texture("color", color)
                .texture("base", base);
        ModelFile fileTop = models().withExistingParent("block/vases/" + key(block).getPath() + "_top", templateTop)
                .texture("color", color)
                .texture("base", base);
        getVariantBuilder(block).forAllStates(state ->
                ConfiguredModel.builder().modelFile(state.getValue(AmphoraVaseBlock.HALF) == DoubleBlockHalf.UPPER ? fileTop : fileBase)
                        .rotationY(((int) state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot() + 180) % 360)
                        .build());
    }

    public void vaseBlock(VaseBlock block, ResourceLocation template) {
        itemModels().vaseItem(key(block));
        ResourceLocation texture = FossilMod.location("block/vases/" + key(block).getPath());
        models().registerExistingTexture(texture);
        ModelFile file = models().singleTexture("block/vases/" + key(block).getPath(), template, texture);
        horizontalBlock(block, file);
    }

    public void figurineBlock(FigurineBlock block) {
        itemModels().figurineItem(key(block));
        horizontalBlock(block, models().getExistingFile(key(block)));
    }

    public void amberChunkBlock(Block block) {
        ResourceLocation template = FossilMod.location("block/amber_chunk_template");
        models().registerExistingModel(template);
        itemModels().customItem(key(block), "paleontology");
        ResourceLocation texture = blockModels.key(block, "paleontology");
        models().registerExistingTexture(texture);
        ModelFile file = models().singleTexture(BLOCK_FOLDER2 + key(block).getPath(), template, "all", texture);
        horizontalBlock(block, file, 90);
    }

    private void shortBerryBlock(PrehistoricPlantInfo info, ShortBerryBushBlock block) {
        itemModels().plantBlockItem(block, "stage" + info.maxAge());
        String name = key(block).getPath();
        var blockState = getVariantBuilder(block);
        ResourceLocation[] textures = IntStream.rangeClosed(0, info.maxAge()).mapToObj(age -> FossilMod.location("block/plants/plant_" + name + "_stage" + age)).toArray(ResourceLocation[]::new);
        models().registerExistingTexture(textures);
        for (int i = 0; i <= info.maxAge(); i++) {
            blockState.partialState().with(block.ageProperty(), i).setModels(new ConfiguredModel(models().cross("block/plants/" + name + "_stage" + i, textures[i])));
        }
    }

    private void tallBerryBlock(PrehistoricPlantInfo info, TallBerryBushBlock block) {
        itemModels().plantBlockItem(block, "2_stage" + info.maxAge());
        String name = key(block).getPath();
        var blockState = getVariantBuilder(block);
        ResourceLocation[] lower = IntStream.rangeClosed(0, info.maxAge()).mapToObj(age -> FossilMod.location("block/plants/plant_" + name + "_1_stage" + age)).toArray(ResourceLocation[]::new);
        ResourceLocation[] upper = IntStream.rangeClosed(0, info.maxAge()).mapToObj(age -> FossilMod.location("block/plants/plant_" + name + "_2_stage" + age)).toArray(ResourceLocation[]::new);
        models().registerExistingTexture(lower);
        models().registerExistingTexture(upper);
        for (int i = 0; i <= info.maxAge(); i++) {
            blockState.partialState().with(block.ageProperty(), i).with(TallBerryBushBlock.HALF, DoubleBlockHalf.LOWER).setModels(new ConfiguredModel(models().cross("block/plants/" + name + "_1_stage" + i, lower[i])))
                    .partialState().with(block.ageProperty(), i).with(TallBerryBushBlock.HALF, DoubleBlockHalf.UPPER).setModels(new ConfiguredModel(models().cross("block/plants/" + name + "_2_stage" + i, upper[i])));
        }
    }


    public void shortFlowerBlock(ShortFlowerBlock block) {
        itemModels().plantBlockItem(block, "");
        ResourceLocation flower = FossilMod.location("block/plants/plant_" + key(block).getPath());
        models().registerExistingTexture(flower);
        getVariantBuilder(block).partialState().setModels(
                new ConfiguredModel(models().cross("block/plants/" + key(block).getPath(), flower)));
    }

    public void tallFlowerBlock(TallFlowerBlock block) {
        itemModels().plantBlockItem(block, "2");
        ResourceLocation lower = FossilMod.location("block/plants/plant_" + key(block).getPath() + "_1");
        ResourceLocation upper = FossilMod.location("block/plants/plant_" + key(block).getPath() + "_2");
        models().registerExistingTexture(lower, upper);
        getVariantBuilder(block)
                .partialState().with(TallFlowerBlock.HALF, DoubleBlockHalf.LOWER).setModels(
                        new ConfiguredModel(models().cross("block/plants/" + key(block).getPath() + "_1", lower)))
                .partialState().with(TallFlowerBlock.HALF, DoubleBlockHalf.UPPER).setModels(
                        new ConfiguredModel(models().cross("block/plants/" + key(block).getPath() + "_2", upper)));
    }

    public void fourTallFlowerBlock(FourTallFlowerBlock block) {
        itemModels().plantBlockItem(block, "1");
        ResourceLocation first = FossilMod.location("block/plants/plant_" + key(block).getPath() + "_1");
        ResourceLocation second = FossilMod.location("block/plants/plant_" + key(block).getPath() + "_2");
        ResourceLocation third = FossilMod.location("block/plants/plant_" + key(block).getPath() + "_3");
        ResourceLocation fourth = FossilMod.location("block/plants/plant_" + key(block).getPath() + "_4");
        models().registerExistingTexture(first, second, third, fourth);
        getVariantBuilder(block)
                .partialState().with(FourTallFlowerBlock.LAYER, 0).setModels(
                        new ConfiguredModel(models().cross("block/plants/" + key(block).getPath() + "_1", first)))
                .partialState().with(FourTallFlowerBlock.LAYER, 1).setModels(
                        new ConfiguredModel(models().cross("block/plants/" + key(block).getPath() + "_2", second)))
                .partialState().with(FourTallFlowerBlock.LAYER, 2).setModels(
                        new ConfiguredModel(models().cross("block/plants/" + key(block).getPath() + "_3", third)))
                .partialState().with(FourTallFlowerBlock.LAYER, 3).setModels(
                        new ConfiguredModel(models().cross("block/plants/" + key(block).getPath() + "_4", fourth)));
    }

    private void machineHorizontalBlock(Block block) {
        ModelFile off = machineModel(key(block).getPath(), "");
        ModelFile on = machineModel(key(block).getPath(), "_active");
        itemModels().blockItem(key(block));
        getVariantBuilder(block).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(Boolean.TRUE.equals(state.getValue(CustomEntityBlock.ACTIVE)) ? on : off)
                .rotationY(((int) state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot() + 180) % 360)
                .build());
    }

    private ModelFile existingModel(Block block) {
        return models().getExistingFile(blockTexture(block));
    }

    private ModelFile existingModel(String name) {
        return models().getExistingFile(FossilMod.location(BLOCK_FOLDER2 + name));
    }

    private void customModelDoublePlant(Block block) {
        String name = key(block).getPath();
        ModelFile lower = existingModel(block);
        ModelFile upper = existingModel(name + "_empty");
        itemModels().customItem(key(block), "plant");
        getVariantBuilder(block).forAllStates(state -> ConfiguredModel.builder().modelFile(state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER ? upper : lower).build());
    }

    private void vineBlock(VineBlock block) {
        ModelFile vine = existingModel(key(block).getPath());
        itemModels().simpleItem(key(block), "block", "wood");
        var builder = getMultipartBuilder(block);
        record Face(BooleanProperty property, int x, int y, boolean uvLock) {

        }
        List<Face> faces = new ArrayList<>();
        faces.add(new Face(VineBlock.UP, 270, 0, true));
        faces.add(new Face(VineBlock.NORTH, 0, 0, false));
        faces.add(new Face(VineBlock.EAST, 0, 90, true));
        faces.add(new Face(VineBlock.SOUTH, 0, 180, true));
        faces.add(new Face(VineBlock.WEST, 0, 270, true));
        for (Face face : faces) {
            builder.part().modelFile(vine).rotationX(face.x).rotationY(face.y).uvLock(face.uvLock).addModel()
                    .condition(face.property, true).end()
                    .part().modelFile(vine).rotationX(face.x).rotationY(face.y).uvLock(face.uvLock).addModel()
                    .condition(VineBlock.UP, false).condition(VineBlock.NORTH, false).condition(VineBlock.EAST, false)
                    .condition(VineBlock.SOUTH, false).condition(VineBlock.WEST, false).end();
        }
    }

    private ResourceLocation machineTexture(String name, String face, String variant) {
        for (String candidate : new String[]{name + "_" + face + variant, name + "_" + face}) {
            ResourceLocation texture = FossilMod.location("block/machine/" + candidate);
            if (models().existingFileHelper.exists(texture, itemModels.getTextureType())) {
                return texture;
            }
        }
        return FossilMod.location("block/machine/" + name + "_side");
    }

    private ModelFile machineModel(String name, String variant) {
        ResourceLocation front = machineTexture(name, "front", variant);
        ResourceLocation bottom = machineTexture(name, "bottom", variant);
        ResourceLocation top = machineTexture(name, "top", variant);
        ResourceLocation back = machineTexture(name, "back", variant);
        ResourceLocation left = machineTexture(name, "left", variant);
        ResourceLocation right = machineTexture(name, "right", variant);
        ResourceLocation particle = front.equals(FossilMod.location("block/machine/" + name + "_side")) ? top : front;
        return models().cube(name + variant, bottom, top, front, back, left, right).texture("particle", particle);
    }

    private void slimeTrailBlock(Block block) {
        ModelFile flat = existingModel("slime_trail");
        ModelFile corner = existingModel("slime_trail_corner");
        ModelFile raisedNE = existingModel("slime_trail_raised_ne");
        ModelFile raisedSW = existingModel("slime_trail_raised_sw");
        itemModels().simpleItem(key(block), "block", "");
        getVariantBuilder(block).forAllStatesExcept(state -> {
            var builder = ConfiguredModel.builder();
            switch (state.getValue(RailBlock.SHAPE)) {
                case NORTH_SOUTH -> builder.modelFile(flat);
                case EAST_WEST -> builder.modelFile(flat).rotationY(90);
                case ASCENDING_NORTH -> builder.modelFile(raisedNE);
                case ASCENDING_EAST -> builder.modelFile(raisedNE).rotationY(90);
                case ASCENDING_SOUTH -> builder.modelFile(raisedSW);
                case ASCENDING_WEST -> builder.modelFile(raisedSW).rotationY(90);
                case SOUTH_EAST -> builder.modelFile(corner);
                case SOUTH_WEST -> builder.modelFile(corner).rotationY(90);
                case NORTH_WEST -> builder.modelFile(corner).rotationY(180);
                case NORTH_EAST -> builder.modelFile(corner).rotationY(270);
            }
            return builder.build();
        }, BaseRailBlock.WATERLOGGED);
    }

    private ResourceLocation key(Block block) {
        return ForgeRegistries.BLOCKS.getKey(block);
    }
}

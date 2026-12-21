package com.github.teamfossilsarcheology.fossil.forge.data.providers;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.block.PrehistoricPlantInfo;
import com.github.teamfossilsarcheology.fossil.block.custom_blocks.VaseBlock;
import com.github.teamfossilsarcheology.fossil.entity.monster.Failuresaurus;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.EntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricMobType;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.VanillaEntityInfo;
import com.github.teamfossilsarcheology.fossil.item.*;
import com.github.teamfossilsarcheology.fossil.tags.ModBlockTags;
import com.github.teamfossilsarcheology.fossil.tags.ModItemTags;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.BlockFamily;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import static com.github.teamfossilsarcheology.fossil.block.ModBlocks.*;
import static com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo.*;
import static com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricMobType.*;
import static com.github.teamfossilsarcheology.fossil.item.ModItems.*;

public class ModItemTagsProvider extends ItemTagsProvider {


    public ModItemTagsProvider(PackOutput arg, CompletableFuture<HolderLookup.Provider> lookup, CompletableFuture<TagLookup<Block>> tagLookup, @Nullable ExistingFileHelper existingFileHelper) {
        super(arg, lookup, tagLookup, FossilMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        copy(ModBlockTags.ANCIENT_WOOD_LOGS, ModItemTags.ANCIENT_WOOD_LOGS);
        copy(ModBlockTags.CALAMITES_LOGS, ModItemTags.CALAMITES_LOGS);
        copy(ModBlockTags.CORDAITES_LOGS, ModItemTags.CORDAITES_LOGS);
        copy(ModBlockTags.MUTANT_TREE_LOGS, ModItemTags.MUTANT_TREE_LOGS);
        copy(ModBlockTags.PALM_LOGS, ModItemTags.PALM_LOGS);
        copy(ModBlockTags.SIGILLARIA_LOGS, ModItemTags.SIGILLARIA_LOGS);
        copy(ModBlockTags.TEMPSKYA_LOGS, ModItemTags.TEMPSKYA_LOGS);
        copy(ModBlockTags.FIGURINES, ModItemTags.FIGURINES);
        copy(ModBlockTags.UNBREAKABLE, ModItemTags.FILTER_UNBREAKABLE);
        //Vanilla item tags
        copy(BlockTags.LOGS_THAT_BURN, ItemTags.LOGS_THAT_BURN);
        copy(BlockTags.PLANKS, ItemTags.PLANKS);
        copy(BlockTags.WOODEN_BUTTONS, ItemTags.WOODEN_BUTTONS);
        copy(BlockTags.WOODEN_DOORS, ItemTags.WOODEN_DOORS);
        copy(BlockTags.WOODEN_STAIRS, ItemTags.WOODEN_STAIRS);
        copy(BlockTags.WOODEN_SLABS, ItemTags.WOODEN_SLABS);
        copy(BlockTags.WOODEN_FENCES, ItemTags.WOODEN_FENCES);
        copy(BlockTags.WOODEN_PRESSURE_PLATES, ItemTags.WOODEN_PRESSURE_PLATES);
        copy(BlockTags.WOODEN_TRAPDOORS, ItemTags.WOODEN_TRAPDOORS);
        copy(BlockTags.SAPLINGS, ItemTags.SAPLINGS);
        copy(BlockTags.STAIRS, ItemTags.STAIRS);
        copy(BlockTags.SLABS, ItemTags.SLABS);
        copy(BlockTags.WALLS, ItemTags.WALLS);
        copy(BlockTags.RAILS, ItemTags.RAILS);
        copy(BlockTags.LEAVES, ItemTags.LEAVES);
        copy(BlockTags.BEDS, ItemTags.BEDS);
        copy(BlockTags.DIRT, ItemTags.DIRT);
        addTag(ItemTags.BOOKSHELF_BOOKS, DINOPEDIA);
        addTag(ItemTags.SWORDS, ANCIENT_SWORD, SCARAB_SWORD);
        addTag(ItemTags.AXES, SCARAB_AXE);
        addTag(ItemTags.HOES, SCARAB_HOE);
        addTag(ItemTags.PICKAXES, SCARAB_PICKAXE);
        addTag(ItemTags.SHOVELS, SCARAB_SHOVEL);

        //https://minecraft.wiki/w/Item_tag_(Java_Edition)
        //Creative Tab Filters
        addTag(ModItemTags.FOSSILS, BIO_FOSSIL, TAR_FOSSIL, SHALE_FOSSIL, PlANT_FOSSIL);
        addTag(ModItemTags.FILTER_BONES, ModItemTags.SKULL_BONES, ModItemTags.UNIQUE_BONES);
        addTag(ModItemTags.FILTER_DNA, ModItemTags.DNA);
        addTag(ModItemTags.FILTER_EGGS, ModItemTags.ALL_EGGS, ModItemTags.EMBRYOS);
        var filterEggs = addTag(ModItemTags.FILTER_EGGS, ANU_BOSS_SPAWN_EGG, FAILURESAURUS_SPAWN_EGG, SENTRY_PIGLIN_SPAWN_EGG, TAR_SLIME_SPAWN_EGG, ARTIFICIAL_HONEYCOMB);
        addTag(ModItemTags.FILTER_MEAT, ModItemTags.UNCOOKED_MEAT, ModItemTags.COOKED_MEAT, ModItemTags.UNCOOKED_FISH, ModItemTags.COOKED_FISH);
        addTag(ModItemTags.FILTER_MEAT, FAILURESAURUS_FLESH, COOKED_CHICKEN_SOUP, RAW_CHICKEN_SOUP, COOKED_EGG);
        var filterPlants = addTag(ModItemTags.FILTER_PLANTS, ModItemTags.FOSSIL_SEEDS, ModItemTags.RESTORED_SEEDS);
        addTag(ModItemTags.FILTER_PLANTS, CALAMITES_FOSSIL_SAPLING, CORDAITES_FOSSIL_SAPLING, PALM_FOSSIL_SAPLING, SIGILLARIA_FOSSIL_SAPLING, TEMPSKYA_FOSSIL_SAPLING);
        addTag(ModItemTags.FILTER_OTHER, ELASMOTHERIUM_FUR, MAMMOTH_FUR, THERIZINOSAURUS_DOWN, MAGIC_CONCH);
        addTag(ModItemTags.FILTER_MACHINES, BIO_FOSSIL, PlANT_FOSSIL, SHALE_FOSSIL, TAR_FOSSIL, BIO_GOO, POTTERY_SHARD, TAR_DROP, RELIC_SCRAP, ANALYZER, CULTURE_VAT, FEEDER, SIFTER, WORKTABLE, DRUM);
        addTag(ModItemTags.FILTER_BUILDING_BLOCKS, SHELL, AMBER_ORE, AMBER_BLOCK, AMBER_CHUNK, AMBER_CHUNK_DOMINICAN, AMBER_CHUNK_MOSQUITO,
                PERMAFROST_BLOCK, SKULL_BLOCK, SKULL_LANTERN, SLIME_TRAIL, ANCIENT_STONE, ANCIENT_STONE_BRICKS,
                ANCIENT_STONE_SLAB, ANCIENT_STONE_STAIRS, ANCIENT_STONE_WALL, CALCITE_FOSSIL, DEEPSLATE_FOSSIL, DRIPSTONE_FOSSIL, RED_SANDSTONE_FOSSIL,
                SANDSTONE_FOSSIL, STONE_FOSSIL, TUFF_FOSSIL, TARRED_DIRT, ICED_DIRT, VOLCANIC_ASH, VOLCANIC_ROCK, VOLCANIC_BRICKS,
                VOLCANIC_BRICK_SLAB, VOLCANIC_BRICK_STAIRS, VOLCANIC_BRICK_WALL, VOLCANIC_TILES, VOLCANIC_TILE_SLAB,
                VOLCANIC_TILE_STAIRS, VOLCANIC_TILE_WALL);
        addTag(ModItemTags.FILTER_TOOLS, BROKEN_SWORD, BROKEN_HELMET, ANCIENT_SWORD, ANCIENT_HELMET, FROZEN_MEAT, TOOTH_DAGGER,
                WOODEN_JAVELIN, STONE_JAVELIN, GOLD_JAVELIN, IRON_JAVELIN, DIAMOND_JAVELIN, ANCIENT_JAVELIN, SCARAB_SWORD, SCARAB_BOW,
                SCARAB_PICKAXE, SCARAB_AXE, SCARAB_SHOVEL, SCARAB_HOE, SCARAB_HELMET, SCARAB_CHESTPLATE, SCARAB_LEGGINGS, SCARAB_BOOTS,
                BONE_HELMET, BONE_CHESTPLATE, BONE_LEGGINGS, BONE_BOOTS);
        addTag(ModItemTags.FILTER_PARK, BUBBLE_BLOWER, FEEDER, SKULL_STICK, STUNTED_ESSENCE, CHICKEN_ESSENCE,
                WHIP, DINOPEDIA);
        var filterPark = tag(ModItemTags.FILTER_PARK);
        for (DyeColor color : DyeColor.values()) {//Keeps same order
            filterPark.add(TOY_BALLS.get(color).get());
        }
        for (RegistrySupplier<ToyScratchingPostItem> toy : TOY_SCRATCHING_POSTS.values()) {
            filterPark.add(toy.get());
        }
        for (RegistrySupplier<ToyTetheredLogItem> toy : TOY_TETHERED_LOGS.values()) {
            filterPark.add(toy.get());
        }
        var filterVases = tag(ModItemTags.FILTER_VASES);
        for (RegistrySupplier<VaseBlock> vase : VASES) {
            filterVases.add(vase.get().asItem());
        }
        addTag(ModItemTags.FILTER_TREES, ModItemTags.ANCIENT_WOOD_LOGS, ModItemTags.CALAMITES_LOGS, ModItemTags.CORDAITES_LOGS,
                ModItemTags.MUTANT_TREE_LOGS, ModItemTags.PALM_LOGS, ModItemTags.SIGILLARIA_LOGS, ModItemTags.TEMPSKYA_LOGS);

        addTag(ModItemTags.FILTER_TREES,
                ANCIENT_WOOD_PLANKS,
                CALAMITES_PLANKS, CALAMITES_LEAVES, CALAMITES_SAPLING,
                CORDAITES_PLANKS, CORDAITES_LEAVES, CORDAITES_SAPLING,
                MUTANT_TREE_PLANKS, MUTANT_TREE_LEAVES, MUTANT_TREE_SAPLING, MUTANT_TREE_VINE,
                PALM_PLANKS, PALM_LEAVES, PALM_SAPLING,
                SIGILLARIA_PLANKS, SIGILLARIA_LEAVES, SIGILLARIA_SAPLING,
                TEMPSKYA_PLANKS, TEMPSKYA_TOP, TEMPSKYA_LEAF, TEMPSKYA_SAPLING);
        for (BlockFamily.Variant variant : BlockFamily.Variant.values()) {
            addTag(ModItemTags.FILTER_TREES,
                    ModRecipeProvider.ANCIENT_WOOD_PLANKS.get(variant),
                    ModRecipeProvider.CALAMITES_PLANKS.get(variant),
                    ModRecipeProvider.CORDAITES_PLANKS.get(variant),
                    ModRecipeProvider.MUTANT_TREE_PLANKS.get(variant),
                    ModRecipeProvider.PALM_PLANKS.get(variant),
                    ModRecipeProvider.SIGILLARIA_PLANKS.get(variant),
                    ModRecipeProvider.TEMPSKYA_PLANKS.get(variant));
        }
        addTag(ModItemTags.FILTER_BUCKETS, ModItemTags.C_WATER_BUCKETS);
        var fossilSeeds = addTag(ModItemTags.FOSSIL_SEEDS, FERN_SEED_FOSSIL);
        var restoredSeeds = addTag(ModItemTags.RESTORED_SEEDS, FERN_SEED);
        for (PrehistoricPlantInfo info : PrehistoricPlantInfo.values()) {
            filterPlants.add(info.getPlantBlock().asItem());
        }
        for (PrehistoricPlantInfo info : PrehistoricPlantInfo.plantsWithSeeds()) {
            fossilSeeds.add(info.getFossilizedPlantSeedItem());
            restoredSeeds.add(info.getPlantSeedItem());
            if (info.berryItem() != null && info.berryItem().isPresent()) {
                filterPlants.add(info.berryItem().get());
            }
        }
        addTag(ModItemTags.FOSSIL_SAPLINGS, CALAMITES_FOSSIL_SAPLING, CORDAITES_FOSSIL_SAPLING, PALM_FOSSIL_SAPLING, SIGILLARIA_FOSSIL_SAPLING, TEMPSKYA_FOSSIL_SAPLING);
        addTag(ModItemTags.DNA_INSECTS, ARTHROPLEURA.dnaItem, MEGANEURA.dnaItem, NAUTILUS.dnaItem);
        addTag(ModItemTags.DNA_LIMBLESS, ALLIGATOR_GAR.dnaItem, LONGNOSE_GAR.dnaItem, COELACANTH.dnaItem, BELUGA_STURGEON.dnaItem, SHOVELNOSE_STURGEON.dnaItem, WHITE_STURGEON.dnaItem);
        addTag(ModItemTags.DNA_PLANTS, ModItemTags.FOSSIL_SEEDS, ModItemTags.FOSSIL_SAPLINGS);
        var allDNA = tag(ModItemTags.DNA);
        var bonesDNA = tag(ModItemTags.BONES_DNA);
        var meatDNA = tag(ModItemTags.MEAT_DNA);
        var dinoDNA = tag(ModItemTags.DINO_DNA);
        var fishDNA = tag(ModItemTags.FISH_DNA);
        var embryoDNA = tag(ModItemTags.EMBRYO_DNA);
        var embryos = tag(ModItemTags.EMBRYOS);
        var birdEgg = tag(ModItemTags.BIRD_EGGS);
        var dinoEgg = tag(ModItemTags.DINO_EGGS);
        var fishEgg = tag(ModItemTags.FISH_EGGS);
        var allSkull = tag(ModItemTags.SKULL_BONES);
        var allUnique = tag(ModItemTags.UNIQUE_BONES);
        var uncookedMeat = tag(ModItemTags.UNCOOKED_MEAT);
        var cookedMeat = tag(ModItemTags.COOKED_MEAT);
        var uncookedFish = tag(ModItemTags.UNCOOKED_FISH);
        var cookedFish = tag(ModItemTags.COOKED_FISH);
        var waterBuckets = tag(ModItemTags.C_WATER_BUCKETS);
        for (PrehistoricEntityInfo info : PrehistoricEntityInfo.values()) {
            boolean hasDNA = info.dnaItem != null;
            if (hasDNA) {
                allDNA.add(info.dnaItem);
            }
            if (info.embryoItem != null) {
                embryos.add(info.embryoItem);
                if (hasDNA) embryoDNA.add(info.dnaItem);
            }
            if (info.eggItem instanceof DinoEggItem) {
                dinoEgg.add(info.eggItem);
                if (hasDNA) dinoDNA.add(info.dnaItem);
            }
            if (info.birdEggItem instanceof BirdEggItem) {
                birdEgg.add(info.birdEggItem);
            }
            if (info.cultivatedBirdEggItem instanceof BirdEggItem) {
                birdEgg.add(info.cultivatedBirdEggItem);
            }
            if (info.eggItem instanceof FishEggItem) {
                fishEgg.add(info.eggItem);
                if (hasDNA) fishDNA.add(info.dnaItem);
            }
            if (info.skullBoneItem != null) {
                allSkull.add(info.skullBoneItem);
                if (hasDNA) bonesDNA.add(info.dnaItem);
            }
            if (info.uniqueBoneItem != null) {
                allUnique.add(info.uniqueBoneItem);
                if (hasDNA && info.skullBoneItem == null) bonesDNA.add(info.dnaItem);
            }
            if (info.foodItem != null) {
                if (info.mobType == PrehistoricMobType.FISH) {
                    uncookedFish.add(info.foodItem);
                } else {
                    uncookedMeat.add(info.foodItem);
                }
                if (hasDNA) meatDNA.add(info.dnaItem);
            }
            if (info.cookedFoodItem != null) {
                if (info.mobType == PrehistoricMobType.FISH) {
                    cookedFish.add(info.cookedFoodItem);
                } else {
                    cookedMeat.add(info.cookedFoodItem);
                }
            }
            if (info.spawnEggItem != null) {
                filterEggs.add(info.spawnEggItem);
            }
            if (info.bucketItem != null) {
                waterBuckets.add(info.bucketItem);
            }
        }
        addFailuresaurusVariants();
        for (VanillaEntityInfo info : VanillaEntityInfo.values()) {
            boolean hasDNA = info.dnaItem != null;
            if (hasDNA) {
                allDNA.add(info.dnaItem);
            }
            if (info.embryoItem != null) {
                embryos.add(info.embryoItem);
                if (hasDNA) embryoDNA.add(info.dnaItem);
            }
            if (info.eggItem instanceof FishEggItem) {
                fishEgg.add(info.eggItem);
                if (hasDNA) fishDNA.add(info.dnaItem);
            }
            if (info.cultivatedBirdEggItem instanceof BirdEggItem) {
                birdEgg.add(info.cultivatedBirdEggItem);
            }
        }
        addTag(ModItemTags.COOKABLE_EGGS, ModItemTags.DINO_EGGS, ModItemTags.BIRD_EGGS).add(Items.EGG);
        addTag(ModItemTags.ALL_EGGS, ModItemTags.DINO_EGGS, ModItemTags.FISH_EGGS, ModItemTags.BIRD_EGGS);
        addTag(ItemTags.CREEPER_DROP_MUSIC_DISCS, MUSIC_DISC_ANU, MUSIC_DISC_BONES, MUSIC_DISC_DISCOVERY, MUSIC_DISC_SCARAB);
        addTag(ModItemTags.SIFTER_INPUTS, ItemTags.SAND, ItemTags.DIRT).add(DENSE_SAND.get().asItem(),
                VOLCANIC_ASH.get().asItem(), Blocks.SOUL_SAND.asItem());
        addTag(ModItemTags.EXTRA_ENCHANT_LEVELS, SCARAB_SWORD, SCARAB_PICKAXE, SCARAB_AXE, SCARAB_SHOVEL, SCARAB_HOE, SCARAB_BOW, SCARAB_HELMET, SCARAB_CHESTPLATE, SCARAB_LEGGINGS, SCARAB_BOOTS);
        addTag(ModItemTags.STICKY_BINDERS, Items.SLIME_BALL, TAR_DROP.get())
                .addOptionalTag(new ResourceLocation("forge", "slimeballs"))
                .addOptionalTag(new ResourceLocation("c", "slime_balls"));
        addTag(ModItemTags.BIO_GOO_ORGANICS, Items.ROTTEN_FLESH, Items.BROWN_MUSHROOM, Items.RED_MUSHROOM);

        copy(ModBlockTags.C_GLASS_BLOCKS, ModItemTags.C_GLASS_BLOCKS);
        addTag(ModItemTags.C_FOODS, ModItemTags.UNCOOKED_MEAT, ModItemTags.COOKED_MEAT, ModItemTags.UNCOOKED_FISH, ModItemTags.COOKED_FISH);
        addTag(ModItemTags.C_FOODS, COOKED_CHICKEN_SOUP, RAW_CHICKEN_SOUP, COOKED_EGG);
        addTag(ModItemTags.C_SWORDS, ANCIENT_SWORD, SCARAB_SWORD);
        addTag(ModItemTags.C_PICKAXES, SCARAB_PICKAXE);
        addTag(ModItemTags.C_AXES, SCARAB_AXE);
        addTag(ModItemTags.C_SHOVELS, SCARAB_SHOVEL);
        addTag(ModItemTags.C_HOES, SCARAB_HOE);
    }

    private void addFailuresaurusVariants() {
        var dodo = tag(Failuresaurus.getVariantTag(FossilMod.location("dodo")));
        var fish = tag(Failuresaurus.getVariantTag(FossilMod.location("fish")));
        var flying = tag(Failuresaurus.getVariantTag(FossilMod.location("flying")));
        var sauropod = tag(Failuresaurus.getVariantTag(FossilMod.location("sauropod")));
        var theropod = tag(Failuresaurus.getVariantTag(FossilMod.location("theropod")));
        //Who knows if these are correct. I certainly don't
        List<PrehistoricEntityInfo> theropods = List.of(ACROCANTHOSAURUS, ALLOSAURUS, CERATOSAURUS, CITIPATI, COMPSOGNATHUS, DEINONYCHUS, DILOPHOSAURUS, FALCARIUS,
                GALLIMIMUS, ORNITHOLESTES, SPINOSAURUS, THERIZINOSAURUS, TYRANNOSAURUS, UTAHRAPTOR, VELOCIRAPTOR);
        List<PrehistoricEntityInfo> sauropods = List.of(BRACHIOSAURUS, DIPLODOCUS);
        List<PrehistoricEntityInfo> synapsida = List.of(DIMETRODON, EDAPHOSAURUS, ELASMOTHERIUM, MAMMOTH, MEGALOCEROS, PLATYBELODON, QUAGGA, SMILODON);
        List<PrehistoricEntityInfo> ornithischia = List.of(ANKYLOSAURUS, DRYOSAURUS, GASTONIA, PACHYCEPHALOSAURUS, PACHYRHINOSAURUS, PARASAUROLOPHUS, PROTOCERATOPS, PSITTACOSAURUS,
                SAUROPELTA, STEGOSAURUS, TENONTOSAURUS, TRICERATOPS);
        List<PrehistoricEntityInfo> birds = Arrays.stream(PrehistoricEntityInfo.values()).filter(i -> i.mobType == BIRD && i != DODO).toList();
        //Anything that doesn't fit goes into sauropod or theropod
        theropods.forEach(i -> theropod.add(i.dnaItem));
        synapsida.forEach(i -> theropod.add(i.dnaItem));
        theropod.add(MEGALANIA.dnaItem);

        infos(ARTHROPOD).forEach(i -> sauropod.add(i.dnaItem()));
        sauropods.forEach(i -> sauropod.add(i.dnaItem));
        ornithischia.forEach(i -> sauropod.add(i.dnaItem));

        birds.forEach(i -> flying.add(i.dnaItem));
        flying.add(DIMORPHODON.dnaItem, PTERANODON.dnaItem, QUETZALCOATLUS.dnaItem);

        infos(FISH).forEach(i -> fish.add(i.dnaItem()));
        infos(DINOSAUR_FISH).forEach(i -> fish.add(i.dnaItem()));
        infos(DINOSAUR_AQUATIC).forEach(i -> fish.add(i.dnaItem()));

        dodo.add(DODO.dnaItem);

        List<PrehistoricEntityInfo> pseudosuchia = List.of(DESMATOSUCHUS, POSTOSUCHUS, SARCOSUCHUS);
        //pseudosuchia.forEach(i -> flying.add(i.dnaItem));
        sauropod.add(DESMATOSUCHUS.dnaItem);
        theropod.add(POSTOSUCHUS.dnaItem);
        fish.add(SARCOSUCHUS.dnaItem);
        for (VanillaEntityInfo info : VanillaEntityInfo.values()) {
            if (info.dnaItem == null) {
                continue;
            }
            if (info.mobType == FISH) {
                fish.add(info.dnaItem);
            } else if (info.mobType == MAMMAL || info.mobType == OTHER) {
                sauropod.add(info.dnaItem);
                theropod.add(info.dnaItem);
            } else if (info.mobType == VANILLA_BIRD) {
                flying.add(info.dnaItem);
            }
        }
    }

    private List<? extends EntityInfo> infos(PrehistoricMobType mobType) {
        return Arrays.stream(PrehistoricEntityInfo.values()).filter(i -> i.mobType == mobType).toList();
    }

    @SafeVarargs
    protected final IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> addTag(TagKey<Item> key, TagKey<Item>... toAdd) {
        return tag(key).addTags(toAdd);
    }

    @SafeVarargs
    protected final IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> addTag(TagKey<Item> key, RegistrySupplier<? extends ItemLike>... toAdd) {
        return tag(key).add(Arrays.stream(toAdd).filter(RegistrySupplier::isPresent).map(Supplier::get).map(ItemLike::asItem).toArray(Item[]::new));
    }

    protected IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> addTag(TagKey<Item> key, ItemLike... toAdd) {
        return tag(key).add(Arrays.stream(toAdd).filter(Objects::nonNull).map(ItemLike::asItem).toArray(Item[]::new));
    }
}

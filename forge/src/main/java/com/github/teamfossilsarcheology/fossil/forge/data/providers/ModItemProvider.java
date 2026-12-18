package com.github.teamfossilsarcheology.fossil.forge.data.providers;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.block.ModBlocks;
import com.github.teamfossilsarcheology.fossil.block.PrehistoricPlantInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.VanillaEntityInfo;
import com.github.teamfossilsarcheology.fossil.item.JavelinItem;
import com.github.teamfossilsarcheology.fossil.item.ToyBallItem;
import com.github.teamfossilsarcheology.fossil.item.ToyScratchingPostItem;
import com.github.teamfossilsarcheology.fossil.item.ToyTetheredLogItem;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.data.DataGenerator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.client.model.generators.ModelBuilder;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.Objects;

import static com.github.teamfossilsarcheology.fossil.block.PrehistoricPlantInfo.MUTANT_PLANT;
import static com.github.teamfossilsarcheology.fossil.item.ModItems.*;

public class ModItemProvider extends ItemModelProvider {
    public static final int ADVANCEMENT_ICON_MODEL_DATA = 1;

    public ModItemProvider(DataGenerator generator, ExistingFileHelper existingFileHelper) {
        super(generator, FossilMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        // Toy Items
        basicItem(FossilMod.location("toy_ball"));
        basicItem(FossilMod.location("toy_scratching_post"));
        basicItem(FossilMod.location("toy_tethered_log"));
        for (RegistrySupplier<ToyBallItem> toy : TOY_BALLS.values()) {
            customItem(toy.get().getRegistryName(), "toy");
        }
        for (RegistrySupplier<ToyScratchingPostItem> toy : TOY_SCRATCHING_POSTS.values()) {
            customItem(toy.get().getRegistryName(), "toy");
        }
        for (RegistrySupplier<ToyTetheredLogItem> toy : TOY_TETHERED_LOGS.values()) {
            customItem(toy.get().getRegistryName(), "toy");
        }

        // Dino Items
        for (PrehistoricEntityInfo info : PrehistoricEntityInfo.values()) {
            if (info.dnaItem != null) {
                customItem(info.dnaItem.getRegistryName(), "dna");
            }
            if (info.foodItem != null) {
                meatItem(info.foodItem.getRegistryName(), info, "meat");
            }
            if (info.cookedFoodItem != null) {
                meatItem(info.cookedFoodItem.getRegistryName(), info, "cooked");
            }
            if (info.eggItem != null) {
                eggItem(info.eggItem.getRegistryName());
            }
            if (info.birdEggItem != null) {
                eggItem(info.birdEggItem.getRegistryName());
            }
            if (info.cultivatedBirdEggItem != null) {
                eggItem(info.cultivatedBirdEggItem.getRegistryName());
            }
            if (info.embryoItem != null) {
                embyroItem(info.embryoItem.getRegistryName());
            }
            if (info.spawnEggItem != null) {
                spawnEggItem(info.spawnEggItem);
            }
            if (info.skullBoneItem != null) {
                boneItem(info.skullBoneItem.getRegistryName(), info, "skull");
            }
            if (info.uniqueBoneItem != null) {
                boneItem(info.uniqueBoneItem.getRegistryName(), info, "unique");
            }
            if (info.bucketItem != null) {
                customItem(info.bucketItem.getRegistryName(), "bucket");
            }
            if (info.posterItem != null) {
                customItem(info.posterItem.getRegistryName(), "poster");
            }
        }
        // golden egg advancement icon
        ResourceLocation goldenEgg = FossilMod.location("golden_egg");
        eggItem(goldenEgg);
        advancementOverride(PrehistoricEntityInfo.TYRANNOSAURUS.eggItem, goldenEgg);

        for (VanillaEntityInfo info : VanillaEntityInfo.values()) {
            if (info.dnaItem != null) {
                dnaItem(Objects.requireNonNull(info.dnaItem.getRegistryName()));
            }
            if (info.eggItem != null) {
                eggItem(info.eggItem.getRegistryName());
            }
            if (info.cultivatedBirdEggItem != null) {
                eggItem(info.cultivatedBirdEggItem.getRegistryName());
            }
            if (info.embryoItem != null) {
                embyroItem(info.embryoItem.getRegistryName());
            }
        }

        spawnEggItem(ANU_BOSS_SPAWN_EGG.get());
        spawnEggItem(FAILURESAURUS_SPAWN_EGG.get());
        spawnEggItem(SENTRY_PIGLIN_SPAWN_EGG.get());
        spawnEggItem(TAR_SLIME_SPAWN_EGG.get());

        paleoItem(ELASMOTHERIUM_FUR.get());
        paleoItem(MAMMOTH_FUR.get());
        paleoItem(THERIZINOSAURUS_DOWN.get());
        equipmentItem(MAGIC_CONCH.get());
        eggItem(ARTIFICIAL_HONEYCOMB.get().getRegistryName());
        //Plants
        for (PrehistoricPlantInfo info : PrehistoricPlantInfo.values()) {
            if (info.berryItem() != null) {
                foodItem(info.berryItem().get());
            }
        }
        for (PrehistoricPlantInfo info : PrehistoricPlantInfo.plantsWithSeeds()) {
            if (info != MUTANT_PLANT) {
                plantSeedItem(info.getPlantSeedItem().getRegistryName());
                plantSeedItem(info.getFossilizedPlantSeedItem().getRegistryName());
            }
        }
        plantSeedItem(FERN_SEED.get().getRegistryName());
        plantSeedItem(FERN_SEED_FOSSIL.get().getRegistryName());
        basicItem(CALAMITES_FOSSIL_SAPLING.get());
        basicItem(CORDAITES_FOSSIL_SAPLING.get());
        basicItem(PALM_FOSSIL_SAPLING.get());
        basicItem(SIGILLARIA_FOSSIL_SAPLING.get());
        basicItem(TEMPSKYA_FOSSIL_SAPLING.get());

        //Other
        customItem(MUSIC_DISC_ANU.get(), "music");
        customItem(MUSIC_DISC_BONES.get(), "music");
        customItem(MUSIC_DISC_DISCOVERY.get(), "music");
        customItem(MUSIC_DISC_SCARAB.get(), "music");
        archeoItem(ANCIENT_CLOCK.get());
        equipmentItem(ANCIENT_HELMET.get());
        archeoItem(ANCIENT_KEY.get());
        handheld(ANCIENT_SWORD.get());
        paleoItem(BIO_GOO.get());
        equipmentItem(SCARAB_BOOTS.get());
        equipmentItem(SCARAB_CHESTPLATE.get());
        equipmentItem(SCARAB_HELMET.get());
        equipmentItem(SCARAB_LEGGINGS.get());
        equipmentItem(BONE_BOOTS.get());
        equipmentItem(BONE_CHESTPLATE.get());
        equipmentItem(BONE_HELMET.get());
        equipmentItem(BONE_LEGGINGS.get());
        archeoItem(BROKEN_HELMET.get());
        archeoItem(BROKEN_SWORD.get());
        foodItem(COOKED_CHICKEN_SOUP.get());
        foodItem(RAW_CHICKEN_SOUP.get());
        foodItem(COOKED_EGG.get());
        paleoItem(DINOPEDIA.get());
        paleoItem(CHICKEN_ESSENCE.get());
        paleoItem(STUNTED_ESSENCE.get());
        paleoItem(FAILURESAURUS_FLESH.get());
        paleoItem(BIO_FOSSIL.get());
        paleoItem(PlANT_FOSSIL.get());
        paleoItem(SHALE_FOSSIL.get());
        paleoItem(TAR_FOSSIL.get());
        handheld(FROZEN_MEAT.get());
        archeoItem(POTTERY_SHARD.get());
        archeoItem(RELIC_SCRAP.get());
        handheld(SCARAB_AXE.get());
        handheld(SCARAB_HOE.get());
        handheld(SCARAB_PICKAXE.get());
        handheld(SCARAB_SHOVEL.get());
        handheld(SCARAB_SWORD.get());
        paleoItem(SCARAB_GEM.get());
        paleoItem(AQUATIC_SCARAB_GEM.get());
        // apex tame advancement icon
        ResourceLocation scarabGemCrown = FossilMod.location("scarab_gem_crown");
        paleoItem(scarabGemCrown);
        advancementOverride(SCARAB_GEM.get(), scarabGemCrown);
        equipmentItem(SKULL_STICK.get());
        archeoItem(STONE_TABLET.get());
        customItem(BLANK_POSTER.get(), "poster");
        customItem(FAILURESAURUS_POSTER.get(), "poster");
        paleoItem(TAR_BUCKET.get());
        paleoItem(TAR_DROP.get());
        handheld(WHIP.get());

        var tooth = handheld(TOOTH_DAGGER.get()).transforms();
        transform(tooth, ItemTransforms.TransformType.THIRD_PERSON_RIGHT_HAND, 0, 90, 40, 0, 4, 1.75f, 0.85f);
        transform(tooth, ItemTransforms.TransformType.THIRD_PERSON_LEFT_HAND, 0, -90, -40, 0, 4, 1.75f, 0.85f);
        transform(tooth, ItemTransforms.TransformType.FIRST_PERSON_RIGHT_HAND, 0, -90, 25, 1.13f, 3.2f, 1.13f, 0.68f);
        transform(tooth, ItemTransforms.TransformType.FIRST_PERSON_LEFT_HAND, 0, 90, -25, 1.13f, 3.2f, 1.13f, 0.68f);

        var javelin = getBuilder("javelin").parent(new ModelFile.UncheckedModelFile("item/generated")).transforms();
        transform(javelin, ItemTransforms.TransformType.THIRD_PERSON_RIGHT_HAND, 44, -90, 0, 0, 4, 2, 0.85f);
        transform(javelin, ItemTransforms.TransformType.THIRD_PERSON_LEFT_HAND, 44, 90, 0, 0, 4, 2, 0.85f);
        transform(javelin, ItemTransforms.TransformType.FIRST_PERSON_RIGHT_HAND, 0, -90, 25, 1.13f, 3.2f, 1.13f, 0.68f);
        transform(javelin, ItemTransforms.TransformType.FIRST_PERSON_LEFT_HAND, 0, 90, -25, 1.13f, 3.2f, 1.13f, 0.68f);
        javelinItem(WOODEN_JAVELIN.get());
        javelinItem(STONE_JAVELIN.get());
        javelinItem(GOLD_JAVELIN.get());
        javelinItem(IRON_JAVELIN.get());
        javelinItem(DIAMOND_JAVELIN.get());
        javelinItem(ANCIENT_JAVELIN.get());

        builtinItem(ModBlocks.ANCIENT_CHEST.get().asItem(),
                new float[]{30, 45, 0}, new float[]{0, 0, 0}, 0.625f,
                new float[]{0, 180, 0}, new float[]{0, 0, 0}, 0.5f,
                new float[]{0, 2.5f, 0}, 0.375f,
                new float[]{0, 0, 0}, 0.4f);
        builtinItem(ModBlocks.ANU_STATUE.get().asItem(),
                new float[]{30, -135, 0}, new float[]{0, -3, 0}, 0.425f,
                new float[]{0, 0, 0}, new float[]{0, -1.5f, 0}, 0.35f,
                new float[]{0, 0, 0}, 0.5f,
                new float[]{0, -1, -5}, 0.6f);
        builtinItem(ModBlocks.ANUBITE_STATUE.get().asItem(),
                new float[]{30, -135, 0}, new float[]{0, -3, 0}, 0.325f,
                new float[]{0, 0, 0}, new float[]{0, -1.5f, 0}, 0.35f,
                new float[]{0, 2.5f, 0}, 0.375f,
                new float[]{0, 0, 0}, 0.4f);
        builtinItem(ModBlocks.SARCOPHAGUS.get().asItem(),
                new float[]{30, -135, 0}, new float[]{0, -3, 0}, 0.425f,
                new float[]{0, 0, 0}, new float[]{0, -1.5f, 0}, 0.35f,
                new float[]{0, 0, 0}, 0.5f,
                new float[]{0, -1, -5}, 0.6f);
    }

    private static void transform(ModelBuilder<ItemModelBuilder>.TransformsBuilder transforms, ItemTransforms.TransformType type, float rotX, float rotY, float rotZ, float transX, float transY, float transZ, float scale) {
        transforms.transform(type).rotation(rotX, rotY, rotZ).translation(transX, transY, transZ).scale(scale).end();
    }

    private void builtinItem(Item item, float[] guiRot, float[] guiTrans, float guiScale, float[] fixedRot, float[] fixedTrans, float fixedScale,
                             float[] thirdPersonTrans, float thirdPersonScale, float[] firstPersonTrans, float firstPersonScale) {
        var transforms = getBuilder(item.getRegistryName().toString()).parent(new ModelFile.UncheckedModelFile("builtin/entity")).transforms();
        transform(transforms, ItemTransforms.TransformType.GUI, guiRot[0], guiRot[1], guiRot[2], guiTrans[0], guiTrans[1], guiTrans[2], guiScale);
        transform(transforms, ItemTransforms.TransformType.GROUND, 0, 0, 0, 0, 3, 0, 0.25f);
        transform(transforms, ItemTransforms.TransformType.HEAD, 0, 180, 0, 0, 0, 0, 1);
        transform(transforms, ItemTransforms.TransformType.FIXED, fixedRot[0], fixedRot[1], fixedRot[2], fixedTrans[0], fixedTrans[1], fixedTrans[2], fixedScale);
        transform(transforms, ItemTransforms.TransformType.THIRD_PERSON_RIGHT_HAND, 75, 315, 0, thirdPersonTrans[0], thirdPersonTrans[1], thirdPersonTrans[2], thirdPersonScale);
        transform(transforms, ItemTransforms.TransformType.FIRST_PERSON_RIGHT_HAND, 0, 315, 0, firstPersonTrans[0], firstPersonTrans[1], firstPersonTrans[2], firstPersonScale);
    }

    @Override
    public ItemModelBuilder basicItem(ResourceLocation item) {
        return builder(key(item, "item"), item);
    }

    public void plantSeedItem(ResourceLocation item) {
        customItem(item, "seeds");
    }

    public void plantBlockItem(Block block, String suffix) {
        ResourceLocation key = block.getRegistryName();
        builder(key(key, "block", "plants", "plant_" + key.getPath(), suffix), key);
    }

    public void customItem(Item item, String subFolder) {
        customItem(item.getRegistryName(), subFolder);
    }

    public void customItem(ResourceLocation item, String subFolder) {
        Objects.requireNonNull(item);
        builder(key(item, "item", subFolder), item);
    }

    public void customItem(ResourceLocation item, String subFolder, String name) {
        Objects.requireNonNull(item);
        builder(key(item, "item", subFolder, name), item);
    }

    public void equipmentItem(Item item) {
        customItem(item, "equipment");
    }

    public void dnaItem(ResourceLocation item) {
        customItem(item, "dna");
    }

    public void boneItem(ResourceLocation item, PrehistoricEntityInfo info, String bone) {
        Objects.requireNonNull(item);
        builder(key(item, "item", "bone/" + info.resourceName, bone), item);
    }

    public void meatItem(ResourceLocation item, PrehistoricEntityInfo info, String meat) {
        Objects.requireNonNull(item);
        builder(key(item, "item", "meat", info.resourceName, meat), item);
    }

    public void foodItem(Item item) {
        customItem(item, "food");
    }

    public void eggItem(ResourceLocation item) {
        customItem(item, "eggs");
    }

    public void spawnEggItem(Item item) {
        getBuilder(item.getRegistryName().getPath()).parent(new ModelFile.UncheckedModelFile("item/template_spawn_egg"));
    }

    public void embyroItem(ResourceLocation item) {
        customItem(item, "embryo");
    }

    public void figurineItem(ResourceLocation item) {
        customItem(item, "figurine");
    }

    public void vaseItem(ResourceLocation item) {
        customItem(item, "vases");
    }

    public void archeoItem(Item item) {
        customItem(item, "archeology");
    }

    public void paleoItem(ResourceLocation item) {
        customItem(item, "paleontology");
    }

    public void paleoItem(Item item) {
        customItem(item, "paleontology");
    }

    public void javelinItem(JavelinItem item) {
        ResourceLocation texture = key(item.getRegistryName(), "item", "equipment");
        builderExisting(texture, item.getRegistryName(), FossilMod.location("item/javelin"));
    }

    public void simpleItem(ResourceLocation location, String folder, String subFolder) {
        ResourceLocation resourceLocation = key(location, folder, subFolder);
        builder(resourceLocation, location);
    }

    public void advancementOverride(Item item, ResourceLocation override) {
        getBuilder(item.getRegistryName().toString()).override().predicate(new ResourceLocation("custom_model_data"), ADVANCEMENT_ICON_MODEL_DATA)
                .model(getBuilder(override.toString())).end();
    }

    public ResourceLocation key(ResourceLocation location, String folder) {
        return key(location, folder, "");
    }

    public ResourceLocation key(ResourceLocation location, String folder, String subFolder) {
        return key(location, folder, subFolder, "");
    }

    public ResourceLocation key(ResourceLocation location, String folder, String subFolder, String item) {
        return key(location, folder, subFolder, item, "");
    }

    public ResourceLocation key(ResourceLocation location, String folder, String subFolder, String item, String suffix) {
        StringBuilder builder = new StringBuilder(folder);
        builder.append("/");
        if (!subFolder.isBlank()) {
            builder.append(subFolder);
            builder.append("/");
        }
        if (item.isBlank()) {
            builder.append(location.getPath());
        } else {
            builder.append(item);
        }
        if (!suffix.isBlank()) {
            builder.append("_");
            builder.append(suffix);
        }
        return new ResourceLocation(location.getNamespace(), builder.toString());
    }

    public void blockItem(ResourceLocation blockLocation) {
        blockItem(blockLocation, "");
    }

    public void blockItem(ResourceLocation blockLocation, String suffix) {
        blockItem(blockLocation, "", suffix);
    }

    public void blockItem(ResourceLocation blockLocation, String subFolder, String suffix) {
        ResourceLocation resourceLocation = key(blockLocation, "item", subFolder, "", suffix);
        existingFileHelper.trackGenerated(resourceLocation, TEXTURE);
        String parent = blockLocation.getNamespace() + ":block/" + blockLocation.getPath();
        if (!suffix.isBlank()) {
            parent += "_" + suffix;
        }
        getBuilder(blockLocation.toString()).parent(new ModelFile.UncheckedModelFile(parent));
    }

    public ItemModelBuilder handheld(Item item) {
        ResourceLocation location = item.getRegistryName();
        return builderUnchecked(key(location, "item", "equipment"), location, "item/handheld");
    }

    private ItemModelBuilder builderExisting(ResourceLocation texture, ResourceLocation item, ResourceLocation parent) {
        existingFileHelper.trackGenerated(texture, TEXTURE);
        return getBuilder(item.toString())
                .parent(new ModelFile.ExistingModelFile(parent, existingFileHelper))
                .texture("layer0", texture);
    }

    private ItemModelBuilder builderUnchecked(ResourceLocation texture, ResourceLocation item, String parent) {
        existingFileHelper.trackGenerated(texture, TEXTURE);//hack because I cant find if and how architectury does --existing
        return getBuilder(item.toString())
                .parent(new ModelFile.UncheckedModelFile(parent))
                .texture("layer0", texture);
    }

    private ItemModelBuilder builder(ResourceLocation texture, ResourceLocation item) {
        return builderUnchecked(texture, item, "item/generated");
    }

    public ExistingFileHelper.IResourceType getTextureType() {
        return TEXTURE;
    }
}

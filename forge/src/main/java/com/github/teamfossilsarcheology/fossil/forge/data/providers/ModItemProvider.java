package com.github.teamfossilsarcheology.fossil.forge.data.providers;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.block.PrehistoricPlantInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.VanillaEntityInfo;
import com.github.teamfossilsarcheology.fossil.item.*;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.data.DataGenerator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.Objects;

import static com.github.teamfossilsarcheology.fossil.block.PrehistoricPlantInfo.MUTANT_PLANT;

public class ModItemProvider extends ItemModelProvider {
    public ModItemProvider(DataGenerator generator, ExistingFileHelper existingFileHelper) {
        super(generator, FossilMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        // Toy Items
        basicItem(FossilMod.location("toy_ball"));
        basicItem(FossilMod.location("toy_scratching_post"));
        basicItem(FossilMod.location("toy_tethered_log"));
        for (RegistrySupplier<ToyBallItem> toy : ModItems.TOY_BALLS.values()) {
            customItem(toy.get().getRegistryName(), "toy");
        }
        for (RegistrySupplier<ToyScratchingPostItem> toy : ModItems.TOY_SCRATCHING_POSTS.values()) {
            customItem(toy.get().getRegistryName(), "toy");
        }
        for (RegistrySupplier<ToyTetheredLogItem> toy : ModItems.TOY_TETHERED_LOGS.values()) {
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

        spawnEggItem(ModItems.ANU_BOSS_SPAWN_EGG.get());
        spawnEggItem(ModItems.FAILURESAURUS_SPAWN_EGG.get());
        spawnEggItem(ModItems.SENTRY_PIGLIN_SPAWN_EGG.get());
        spawnEggItem(ModItems.TAR_SLIME_SPAWN_EGG.get());

        paleoItem(ModItems.ELASMOTHERIUM_FUR.get());
        paleoItem(ModItems.MAMMOTH_FUR.get());
        paleoItem(ModItems.THERIZINOSAURUS_DOWN.get());
        equipmentItem(ModItems.MAGIC_CONCH.get());
        eggItem(ModItems.ARTIFICIAL_HONEYCOMB.get().getRegistryName());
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
        basicItem(ModItems.CALAMITES_FOSSIL_SAPLING.get());
        basicItem(ModItems.CORDAITES_FOSSIL_SAPLING.get());
        basicItem(ModItems.PALM_FOSSIL_SAPLING.get());
        basicItem(ModItems.SIGILLARIA_FOSSIL_SAPLING.get());
        basicItem(ModItems.TEMPSKYA_FOSSIL_SAPLING.get());

        //Other
        customItem(ModItems.MUSIC_DISC_ANU.get(), "music");
        customItem(ModItems.MUSIC_DISC_BONES.get(), "music");
        customItem(ModItems.MUSIC_DISC_DISCOVERY.get(), "music");
        customItem(ModItems.MUSIC_DISC_SCARAB.get(), "music");
        archeoItem(ModItems.ANCIENT_CLOCK.get());
        equipmentItem(ModItems.ANCIENT_HELMET.get());
        archeoItem(ModItems.ANCIENT_KEY.get());
        handheld(ModItems.ANCIENT_SWORD.get());
        paleoItem(ModItems.BIO_GOO.get());
        equipmentItem(ModItems.SCARAB_BOOTS.get());
        equipmentItem(ModItems.SCARAB_CHESTPLATE.get());
        equipmentItem(ModItems.SCARAB_HELMET.get());
        equipmentItem(ModItems.SCARAB_LEGGINGS.get());
        equipmentItem(ModItems.BONE_BOOTS.get());
        equipmentItem(ModItems.BONE_CHESTPLATE.get());
        equipmentItem(ModItems.BONE_HELMET.get());
        equipmentItem(ModItems.BONE_LEGGINGS.get());
        archeoItem(ModItems.BROKEN_HELMET.get());
        archeoItem(ModItems.BROKEN_SWORD.get());
        foodItem(ModItems.COOKED_CHICKEN_SOUP.get());
        foodItem(ModItems.RAW_CHICKEN_SOUP.get());
        foodItem(ModItems.COOKED_EGG.get());
        paleoItem(ModItems.DINOPEDIA.get());
        paleoItem(ModItems.CHICKEN_ESSENCE.get());
        paleoItem(ModItems.STUNTED_ESSENCE.get());
        paleoItem(ModItems.FAILURESAURUS_FLESH.get());
        paleoItem(ModItems.BIO_FOSSIL.get());
        paleoItem(ModItems.PlANT_FOSSIL.get());
        paleoItem(ModItems.SHALE_FOSSIL.get());
        paleoItem(ModItems.TAR_FOSSIL.get());
        handheld(ModItems.FROZEN_MEAT.get());
        archeoItem(ModItems.POTTERY_SHARD.get());
        archeoItem(ModItems.RELIC_SCRAP.get());
        handheld(ModItems.SCARAB_AXE.get());
        handheld(ModItems.SCARAB_HOE.get());
        handheld(ModItems.SCARAB_PICKAXE.get());
        handheld(ModItems.SCARAB_SHOVEL.get());
        handheld(ModItems.SCARAB_SWORD.get());
        paleoItem(ModItems.SCARAB_GEM.get());
        paleoItem(ModItems.AQUATIC_SCARAB_GEM.get());
        equipmentItem(ModItems.SKULL_STICK.get());
        archeoItem(ModItems.STONE_TABLET.get());
        customItem(ModItems.BLANK_POSTER.get(), "poster");
        customItem(ModItems.FAILURESAURUS_POSTER.get(), "poster");
        paleoItem(ModItems.TAR_BUCKET.get());
        paleoItem(ModItems.TAR_DROP.get());
        handheld(ModItems.WHIP.get());

        javelinItem(ModItems.WOODEN_JAVELIN.get());
        javelinItem(ModItems.STONE_JAVELIN.get());
        javelinItem(ModItems.GOLD_JAVELIN.get());
        javelinItem(ModItems.IRON_JAVELIN.get());
        javelinItem(ModItems.DIAMOND_JAVELIN.get());
        javelinItem(ModItems.ANCIENT_JAVELIN.get());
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
}

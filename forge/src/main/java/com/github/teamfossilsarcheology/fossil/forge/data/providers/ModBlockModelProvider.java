package com.github.teamfossilsarcheology.fossil.forge.data.providers;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import net.minecraft.data.DataGenerator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.BlockModelBuilder;
import net.minecraftforge.client.model.generators.BlockModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;

public class ModBlockModelProvider extends BlockModelProvider {
    public ModBlockModelProvider(DataGenerator generator, ExistingFileHelper existingFileHelper) {
        super(generator, FossilMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {

    }

    public void registerExistingTexture(ResourceLocation... resourceLocation) {
        for (ResourceLocation location : resourceLocation) {
            existingFileHelper.trackGenerated(location, TEXTURE);
        }
    }

    public void registerExistingModel(ResourceLocation... resourceLocation) {
        for (ResourceLocation location : resourceLocation) {
            existingFileHelper.trackGenerated(location, MODEL);
        }
    }

    public BlockModelBuilder orientableWithBack(String name, ResourceLocation top, ResourceLocation front, ResourceLocation side, ResourceLocation back) {
        return orientableWithBack(name, top, front, side, back, back);
    }

    public BlockModelBuilder orientableWithBack(String name, ResourceLocation top, ResourceLocation front, ResourceLocation side, ResourceLocation back, ResourceLocation bottom) {
        return withExistingParent(name, FossilMod.location(BLOCK_FOLDER + "/orientable_with_back"))
                .texture("top", top)
                .texture("front", front)
                .texture("side", side)
                .texture("back", back)
                .texture("bottom", bottom);
    }

    public BlockModelBuilder particleOnly(String name, String texture) {
        return getBuilder(name).texture("particle", texture);
    }

    public ResourceLocation key(Block block) {
        return key(ForgeRegistries.BLOCKS.getKey(block));
    }

    public ResourceLocation key(ResourceLocation location) {
        return key(location, "");
    }

    public ResourceLocation key(Block block, String subFolder) {
        return key(ForgeRegistries.BLOCKS.getKey(block), subFolder);
    }

    public ResourceLocation key(ResourceLocation location, String subFolder) {
        return key(location, subFolder, "");
    }

    public ResourceLocation key(ResourceLocation location, String subFolder, String item) {
        return key(location, subFolder, item, "");
    }

    public ResourceLocation key(ResourceLocation location, String subFolder, String item, String suffix) {
        StringBuilder builder = new StringBuilder("block/");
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
}

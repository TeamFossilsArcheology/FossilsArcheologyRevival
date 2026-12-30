package com.github.teamfossilsarcheology.fossil.forge.data;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.entity.data.EntityDataLoader;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.forge.data.providers.*;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.tags.BlockTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.forge.event.lifecycle.GatherDataEvent;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = FossilMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DataGenerators {

    @SubscribeEvent
    public static void register(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        loadEntityData(event.getExistingFileHelper());
        generator.addProvider(new ModBlockStateProvider(generator, event.getExistingFileHelper()));
        generator.addProvider(new ModItemProvider(generator, event.getExistingFileHelper()));
        BlockTagsProvider blockTagsProvider = new ModBlockTagsProvider(generator, event.getExistingFileHelper());
        generator.addProvider(blockTagsProvider);
        generator.addProvider(new ModItemTagsProvider(generator, blockTagsProvider, event.getExistingFileHelper()));
        generator.addProvider(new ModEntityTypeTagsProvider(generator, event.getExistingFileHelper()));
        generator.addProvider(new ModBiomeTagsProvider(generator, event.getExistingFileHelper()));
        generator.addProvider(new ModLootProvider(generator));
        generator.addProvider(new ModRecipeProvider(generator));
        generator.addProvider(new ModAdvancements(generator, event.getExistingFileHelper()));
        generator.addProvider(new ModFoodValueProvider(generator));
        generator.addProvider(new ModSoundProvider(generator, event.getExistingFileHelper()));
    }

    private static void loadEntityData(ExistingFileHelper helper) {
        //Reads entity_info files so data doesn't return null
        Map<ResourceLocation, JsonElement> jsons = new HashMap<>();
        for (PrehistoricEntityInfo info : PrehistoricEntityInfo.values()) {
            ResourceLocation file = new ResourceLocation(FossilMod.MOD_ID, "entity_info/" + info.resourceName + ".json");
            if (!helper.exists(file, PackType.SERVER_DATA)) {
                continue;
            }
            try (Resource resource = helper.getResource(file, PackType.SERVER_DATA);
                 Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)) {
                jsons.put(new ResourceLocation(FossilMod.MOD_ID, info.resourceName), JsonParser.parseReader(reader));
            } catch (IOException e) {
                throw new UncheckedIOException("Could not read " + file, e);
            }
        }
        EntityDataLoader.INSTANCE.load(jsons);
    }
}

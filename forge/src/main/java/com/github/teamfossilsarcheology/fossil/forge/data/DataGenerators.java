package com.github.teamfossilsarcheology.fossil.forge.data;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.entity.data.EntityDataLoader;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.forge.data.advancements.FossilAdvancements;
import com.github.teamfossilsarcheology.fossil.forge.data.providers.*;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.ForgeAdvancementProvider;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Mod.EventBusSubscriber(modid = FossilMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DataGenerators {

    @SubscribeEvent
    public static void register(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();
        ExistingFileHelper efh = event.getExistingFileHelper();
        loadEntityData(efh);
        generator.addProvider(event.includeClient(), (DataProvider.Factory<DataProvider>) output -> new ModBlockStateProvider(output, efh));
        generator.addProvider(event.includeClient(), (DataProvider.Factory<DataProvider>) output -> new ModItemProvider(output, efh));
        var blockTags = new ModBlockTagsProvider(generator.getPackOutput(), lookup, efh);
        generator.addProvider(event.includeServer(), blockTags);
        generator.addProvider(event.includeServer(), (DataProvider.Factory<DataProvider>) output -> new ModItemTagsProvider(output, lookup, blockTags.contentsGetter(), efh));
        generator.addProvider(event.includeServer(), (DataProvider.Factory<DataProvider>) output -> new ModEntityTypeTagsProvider(output, lookup, efh));
        generator.addProvider(event.includeServer(), (DataProvider.Factory<DataProvider>) ModRecipeProvider::new);
        generator.addProvider(event.includeServer(), (DataProvider.Factory<DataProvider>) output -> new ForgeAdvancementProvider(
                output, lookup, efh, List.of((registries, writer, existingFileHelper) -> new FossilAdvancements().accept(writer))));
        generator.addProvider(event.includeServer(), (DataProvider.Factory<DataProvider>) ModLootProvider::new);
        generator.addProvider(event.includeServer(), (DataProvider.Factory<DataProvider>) output -> new ModWorldGenProvider(output, lookup));
        generator.addProvider(event.includeServer(), (DataProvider.Factory<DataProvider>) ModFoodValueProvider::new);
        generator.addProvider(event.includeClient(), (DataProvider.Factory<DataProvider>) output -> new ModSoundProvider(output, efh));
    }

    private static void loadEntityData(ExistingFileHelper helper) {
        //Reads entity_info files so data doesn't return null
        Map<ResourceLocation, JsonElement> jsons = new HashMap<>();
        for (PrehistoricEntityInfo info : PrehistoricEntityInfo.values()) {
            ResourceLocation file = new ResourceLocation(FossilMod.MOD_ID, "entity_info/" + info.resourceName + ".json");
            if (!helper.exists(file, PackType.SERVER_DATA)) {
                continue;
            }
            try (Reader reader = helper.getResource(file, PackType.SERVER_DATA).openAsReader()) {
                jsons.put(new ResourceLocation(FossilMod.MOD_ID, info.resourceName), JsonParser.parseReader(reader));
            } catch (IOException e) {
                throw new UncheckedIOException("Could not read " + file, e);
            }
        }
        EntityDataLoader.INSTANCE.load(jsons);
    }
}

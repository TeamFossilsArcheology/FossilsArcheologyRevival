package com.github.teamfossilsarcheology.fossil.entity.data;


import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.food.Diet;
import com.google.common.collect.ImmutableMap;
import com.google.gson.*;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.lang.reflect.Type;
import java.util.Map;

/**
 * Loads static dino information from data/entity_info files
 */
public class EntityDataLoader extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(Attribute.class, new Attribute.Deserializer())
            .registerTypeAdapter(AI.class, new AI.Deserializer())
            .registerTypeAdapter(Diet.class, new Diet.Deserializer())
            .registerTypeAdapter(Riding.class, new Riding.Deserializer())
            .registerTypeAdapter(Data.class, new Data.Deserializer())
            .disableHtmlEscaping().create();
    public static final EntityDataLoader INSTANCE = new EntityDataLoader(GSON);
    private ImmutableMap<String, Data> entities = ImmutableMap.of();

    public EntityDataLoader(Gson gson) {
        super(gson, "entity_info");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> jsons, ResourceManager resourceManager, ProfilerFiller profiler) {
        ImmutableMap.Builder<String, Data> builder = ImmutableMap.builder();
        for (Map.Entry<ResourceLocation, JsonElement> fileEntry : jsons.entrySet()) {
            if (!(fileEntry.getValue() instanceof JsonObject root) || !fileEntry.getKey().getNamespace().equals(FossilMod.MOD_ID)) {
                continue;
            }
            Data data;
            try {
                data = GSON.fromJson(root, Data.class);
            } catch (RuntimeException e) {
                FossilMod.LOGGER.error("Could not load entity data {}", fileEntry.getKey(), e);
                continue;
            }
            if (data.orderItem() == Items.AIR) {
                FossilMod.LOGGER.error("Couldn't parse order item or item does not exist from {}", fileEntry.getKey());
            }
            builder.put(fileEntry.getKey().getPath(), data);
        }
        entities = builder.build();
        FossilMod.LOGGER.info("Loaded data for {} entities", entities.size());
    }

    public Data getData(String entityName) {
        return entities.get(entityName);
    }

    public ImmutableMap<String, Data> getEntities() {
        return entities;
    }

    public void replaceData(Map<String, Data> dataMap) {
        entities = ImmutableMap.copyOf(dataMap);
        FossilMod.LOGGER.info("Replacing client data for {} entities", entities.size());
    }

    public record Data(Attribute attributes, AI ai, Diet diet, Riding riding, float eggScale, float minScale, float maxScale,
                       int teenAgeDays, int adultAgeDays,
                       int maxHunger, int maxPopulation, boolean breaksBlocks, Item orderItem) {

        public static Data readBuf(FriendlyByteBuf buf) {
            return new Data(Attribute.readBuf(buf), AI.readBuf(buf), Diet.readBuf(buf), Riding.readBuf(buf), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readBoolean(), Item.byId(buf.readInt()));
        }

        public static void writeBuf(FriendlyByteBuf buf, Data data) {
            Attribute.writeBuf(buf, data.attributes);
            AI.writeBuf(buf, data.ai);
            Diet.writeBuf(buf, data.diet);
            Riding.writeBuf(buf, data.riding);
            buf.writeFloat(data.eggScale).writeFloat(data.minScale).writeFloat(data.maxScale).writeInt(data.teenAgeDays).writeInt(data.adultAgeDays)
                    .writeInt(data.maxHunger).writeInt(data.maxPopulation).writeBoolean(data.breaksBlocks).writeInt(Item.getId(data.orderItem));
        }

        public static class Deserializer implements JsonDeserializer<Data> {
            @Override
            public Data deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
                JsonObject root = json.getAsJsonObject();
                Attribute attribute = context.deserialize(root.get("attributes"), Attribute.class);
                AI ai = context.deserialize(root.get("ai"), AI.class);
                Diet diet = context.deserialize(root, Diet.class);
                Riding riding = context.deserialize(GsonHelper.getAsJsonObject(root, "riding", new JsonObject()), Riding.class);
                float eggScale = GsonHelper.getAsFloat(root, "eggScale", 1);
                float minScale = GsonHelper.getAsFloat(root, "scaleBase");
                float maxScale = GsonHelper.getAsFloat(root, "scaleMax");
                int teenAgeDays = GsonHelper.getAsInt(root, "teenAgeDays");
                int adultAgeDays = GsonHelper.getAsInt(root, "adultAgeDays");
                int maxHunger = GsonHelper.getAsInt(root, "maxHunger");
                int maxPopulation = GsonHelper.getAsInt(root, "maxPopulation", 15);
                boolean breaksBlocks = GsonHelper.getAsBoolean(root, "breaksBlocks", false);
                Item orderItem = getOrderItem(root);
                return new Data(attribute, ai, diet, riding, eggScale, minScale, maxScale, teenAgeDays, adultAgeDays,
                        maxHunger, maxPopulation, breaksBlocks, orderItem);
            }

            private Item getOrderItem(JsonObject json) {
                String key = GsonHelper.getAsString(json, "orderItem", "none");
                if (key.equals("none")) {
                    FossilMod.LOGGER.error("Missing entry for order item");
                    return Items.AIR;
                }
                return Registry.ITEM.getOptional(new ResourceLocation(key)).orElseGet(() -> {
                    FossilMod.LOGGER.error("Order item does not exist: {}", key);
                    return Items.AIR;
                });
            }
        }

        public int adultAgeInTicks() {
            return adultAgeDays * 24000;
        }
    }
}

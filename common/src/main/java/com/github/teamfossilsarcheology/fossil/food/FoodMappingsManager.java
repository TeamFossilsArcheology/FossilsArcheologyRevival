package com.github.teamfossilsarcheology.fossil.food;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.client.ResourceLoader;
import com.github.teamfossilsarcheology.fossil.network.S2CSyncFoodMappingsMessage;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.gson.*;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FoodMappingsManager extends ResourceLoader<FoodMappingsManager.MapPair> {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    public static final FoodMappingsManager INSTANCE = new FoodMappingsManager();
    public static final String BLOCKS = "blocks";
    public static final String ITEMS = "items";
    public static final String ENTITIES = "entities";
    public static final String BLOCK = "block";
    public static final String ITEM = "item";
    public static final String ENTITY = "entity";
    public static final String TAG = "tag";
    public static final String VALUE = "value";
    private Map<FoodType, Object2IntMap<TagKey<Block>>> blockTags = ImmutableMap.of();
    private Map<FoodType, Object2IntMap<TagKey<Item>>> itemTags = ImmutableMap.of();
    private Map<FoodType, Set<TagKey<EntityType<?>>>> entityTags = ImmutableMap.of();

    //Maps with tag entries
    private Map<FoodType, Object2IntMap<Block>> blockValues = ImmutableMap.of();
    private Map<FoodType, Object2IntMap<Item>> itemValues = ImmutableMap.of();
    private Map<FoodType, Object2IntMap<EntityType<?>>> entityValues = ImmutableMap.of();
    private Map<Diet, TreeSet<ItemLike>> items;
    private Set<EntityType<?>> entities = ImmutableSet.of();

    //Maps without tag entries
    private Map<FoodType, Object2IntMap<Block>> rawBlockValues = ImmutableMap.of();
    private Map<FoodType, Object2IntMap<Item>> rawItemValues = ImmutableMap.of();
    private Map<FoodType, Object2IntMap<EntityType<?>>> rawEntityValues = ImmutableMap.of();
    private Set<EntityType<?>> rawEntities = ImmutableSet.of();

    private final List<Consumer<FoodMappingsManager>> listeners = new ArrayList<>();
    /** Tags are loaded lazily */
    private boolean tagsLoaded;

    public FoodMappingsManager() {
        super(PackType.SERVER_DATA, "food", "json");
    }

    @Override
    protected @NotNull MapPair prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        ImmutableMap.Builder<FoodType, Object2IntMap<TagKey<Block>>> blockTagsBuilder = new ImmutableMap.Builder<>();
        ImmutableMap.Builder<FoodType, Object2IntMap<TagKey<Item>>> itemTagsBuilder = new ImmutableMap.Builder<>();
        ImmutableMap.Builder<FoodType, Set<TagKey<EntityType<?>>>> entityTagsBuilder = new ImmutableMap.Builder<>();
        ImmutableMap.Builder<FoodType, Object2IntMap<Block>> blockBuilder = new ImmutableMap.Builder<>();
        ImmutableMap.Builder<FoodType, Object2IntMap<Item>> itemBuilder = new ImmutableMap.Builder<>();
        ImmutableMap.Builder<FoodType, Object2IntMap<EntityType<?>>> entityBuilder = new ImmutableMap.Builder<>();
        ImmutableSet.Builder<EntityType<?>> setBuilder = new ImmutableSet.Builder<>();
        for (FoodType type : FoodType.values()) {
            Object2IntMap<TagKey<Block>> innerBlockTags = new Object2IntOpenHashMap<>();
            Object2IntMap<TagKey<Item>> innerItemTags = new Object2IntOpenHashMap<>();
            Set<TagKey<EntityType<?>>> innerEntityTags = new ObjectOpenHashSet<>();
            Object2IntMap<Block> innerBlockBuilder = new Object2IntOpenHashMap<>();
            Object2IntMap<Item> innerItemBuilder = new Object2IntOpenHashMap<>();
            Object2IntMap<EntityType<?>> innerEntityBuilder = new Object2IntOpenHashMap<>();

            for (ResourceLocation resourceLocation : listResources(resourceManager, type.name().toLowerCase() + ".json")) {
                Optional<Resource> opt = resourceManager.getResource(resourceLocation);
                if (opt.isEmpty()) {
                    continue;
                }
                try (InputStream inputStream = opt.get().open(); BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                    JsonElement jsonElement = GsonHelper.fromJson(GSON, reader, JsonElement.class);
                    if (jsonElement != null) {
                        JsonObject root = jsonElement.getAsJsonObject();
                        loadBlocks(root, innerBlockBuilder, innerBlockTags, type);
                        loadItems(root, innerItemBuilder, innerItemTags, type);
                        loadEntities(root, innerEntityBuilder, innerEntityTags, setBuilder);
                    }

                } catch (IOException e) {
                    FossilMod.LOGGER.error("Failed to load food values in {}: {}", resourceLocation, e);
                    throw new RuntimeException(e);
                }
            }
            blockTagsBuilder.put(type, innerBlockTags);
            itemTagsBuilder.put(type, innerItemTags);
            entityTagsBuilder.put(type, innerEntityTags);
            blockBuilder.put(type, innerBlockBuilder);
            itemBuilder.put(type, innerItemBuilder);
            entityBuilder.put(type, innerEntityBuilder);
        }
        return new MapPair(blockBuilder.build(), itemBuilder.build(), entityBuilder.build(), setBuilder.build(), blockTagsBuilder.build(), itemTagsBuilder.build(), entityTagsBuilder.build());
    }

    private void loadBlocks(JsonObject root, Object2IntMap<Block> innerBuilder, Object2IntMap<TagKey<Block>> tags, FoodType type) {
        if (root.has(BLOCKS)) {
            JsonArray entries = root.get(BLOCKS).getAsJsonArray();
            for (JsonElement entry : entries) {
                JsonObject object = entry.getAsJsonObject();
                if (object.has(BLOCK)) {
                    Registry.BLOCK.getOptional(new ResourceLocation(object.get(BLOCK).getAsString())).ifPresent(block -> {
                        if (object.has(VALUE)) {
                            innerBuilder.put(block, object.get(VALUE).getAsInt());
                        } else {
                            innerBuilder.put(block, type.fallback());
                        }
                    });
                } else if (object.has(TAG)) {
                    if (object.has(VALUE)) {
                        tags.put(TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation(object.get(TAG).getAsString())), object.get(VALUE).getAsInt());
                    } else {
                        tags.put(TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation(object.get(TAG).getAsString())), -1);
                    }
                }
            }
        }
    }

    private void loadItems(JsonObject root, Object2IntMap<Item> innerBuilder, Object2IntMap<TagKey<Item>> tags, FoodType type) {
        if (root.has(ITEMS)) {
            JsonArray entries = root.get(ITEMS).getAsJsonArray();
            for (JsonElement entry : entries) {
                JsonObject object = entry.getAsJsonObject();
                if (object.has(ITEM)) {
                    Registry.ITEM.getOptional(new ResourceLocation(object.get(ITEM).getAsString())).ifPresent(item -> {
                        if (object.has(VALUE)) {
                            innerBuilder.put(item, object.get(VALUE).getAsInt());
                        } else if (item.getFoodProperties() != null) {
                            innerBuilder.put(item, item.getFoodProperties().getNutrition() * type.multiplier());
                        } else {
                            innerBuilder.put(item, type.fallback());
                        }
                    });
                } else if (object.has(TAG)) {
                    if (object.has(VALUE)) {
                        tags.put(TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation(object.get(TAG).getAsString())), object.get(VALUE).getAsInt());
                    } else {
                        tags.put(TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation(object.get(TAG).getAsString())), -1);
                    }
                }
            }
        }
    }

    private void loadEntities(JsonObject root, Object2IntMap<EntityType<?>> innerBuilder, Set<TagKey<EntityType<?>>> tags, ImmutableSet.Builder<EntityType<?>> setBuilder) {
        if (root.has(ENTITIES)) {
            JsonArray entries = root.get(ENTITIES).getAsJsonArray();
            for (JsonElement entry : entries) {
                JsonObject object = entry.getAsJsonObject();
                if (object.has(ENTITY)) {
                    Registry.ENTITY_TYPE.getOptional(new ResourceLocation(object.get(ENTITY).getAsString())).ifPresent(entityType -> {
                        setBuilder.add(entityType);
                        if (object.has(VALUE)) {
                            innerBuilder.put(entityType, object.get(VALUE).getAsInt());
                        } else {
                            //0 means that the value will be calculated at run time
                            innerBuilder.put(entityType, 0);
                        }
                    });
                } else if (object.has(TAG)) {
                    tags.add(TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation(object.get(TAG).getAsString())));
                }
            }
        }
    }

    @Override
    protected void apply(MapPair mapPair, ResourceManager resourceManager, ProfilerFiller profiler) {
        blockValues = mapPair.blocks;
        itemValues = mapPair.items;
        entityValues = mapPair.entities;
        entities = new ObjectOpenHashSet<>(mapPair.allEntities);
        rawBlockValues = blockValues;
        rawItemValues = itemValues;
        rawEntityValues = entityValues;
        rawEntities = entities;
        blockTags = mapPair.blockTags;
        itemTags = mapPair.itemTags;
        entityTags = mapPair.entityTags;
        tagsLoaded = false;
        FossilMod.LOGGER.info("Loaded food values: (blocks: {}) (items: {}) (entities: {}, {}) (Tags: {}, {}, {})",
                blockValues.values().stream().mapToInt(Map::size).sum(),
                itemValues.values().stream().mapToInt(Map::size).sum(),
                entityValues.values().stream().mapToInt(Map::size).sum(),
                entities.size(),
                blockTags.values().stream().mapToInt(Map::size).sum(),
                itemTags.values().stream().mapToInt(Map::size).sum(),
                entityTags.values().stream().mapToInt(Collection::size).sum());
        listeners.forEach(listener -> listener.accept(this));
        generateCache();
    }

    public void listen(Consumer<FoodMappingsManager> listener) {
        listeners.add(listener);
    }

    public void replaceValues(Map<FoodType, Object2IntMap<Block>> blockValues, Map<FoodType, Object2IntMap<Item>> itemValues,
                              Map<FoodType, Object2IntMap<EntityType<?>>> entityValues, Set<EntityType<?>> entities) {
        FossilMod.LOGGER.info("Replacing client food values: (blocks: {}) (items: {}) (entities: {}, {})",
                blockValues.values().stream().mapToInt(Map::size).sum(),
                itemValues.values().stream().mapToInt(Map::size).sum(),
                entityValues.values().stream().mapToInt(Map::size).sum(),
                entities.size());
        this.blockValues = blockValues;
        this.itemValues = itemValues;
        this.entityValues = entityValues;
        this.entities = entities;
        tagsLoaded = true;
        generateCache();
    }

    private void generateCache() {
        Comparator<ItemLike> byId = Comparator.comparingInt(item -> {
            if (item instanceof Block block) {
                return Registry.BLOCK.getId(block);
            } else {
                return Item.getId(item.asItem());
            }
        });
        Supplier<TreeSet<ItemLike>> set = () -> new TreeSet<>(byId);
        items = Arrays.stream(Diet.values()).collect(Collectors.toMap(Function.identity(), diet -> diet.flags().stream()
                .flatMap(type ->
                        Stream.concat(
                                itemValues.get(type).keySet().stream(),
                                blockValues.get(type).keySet().stream().filter(block -> block.asItem() != Items.AIR)//Blocks without BlockItem
                        )
                )
                .collect(Collectors.toCollection(set))));
    }

    public Object2IntMap<Block> getBlockValues(FoodType type) {
        ensureTagsLoaded();
        return blockValues.get(type);
    }

    public Object2IntMap<Item> getItemValues(FoodType type) {
        ensureTagsLoaded();
        return itemValues.get(type);
    }

    public Object2IntMap<EntityType<?>> getEntityValues(FoodType type) {
        ensureTagsLoaded();
        return entityValues.get(type);
    }

    public boolean hasEntityEntry(EntityType<?> entityType) {
        ensureTagsLoaded();
        return entities.contains(entityType);
    }

    public void addBlock(FoodType type, Block block, int value) {
        blockValues.get(type).put(block, value);
    }

    public void addItem(FoodType type, ItemLike itemLike, int value) {
        itemValues.get(type).put(itemLike.asItem(), value);
    }

    /**
     * @deprecated use {@link #addItem(FoodType, ItemLike, int)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public void addItem(FoodType type, Item item, int value) {
        itemValues.get(type).put(item, value);
    }

    public void addEntity(FoodType type, EntityType<?> entityType, int value) {
        entityValues.get(type).put(entityType, value);
        entities.add(entityType);
    }

    public void addItem(FoodType type, ItemLike itemLike) {
        Item item = itemLike.asItem();
        addItem(type, itemLike, item.getFoodProperties() != null ? item.getFoodProperties().getNutrition() * type.multiplier() : type.fallback());
    }

    /**
     * Use {@link #addBlock(FoodType, Block, int)} if the item of the given block does not have food properties
     */
    public void addBlock(FoodType type, Block block) {
        Item item = block.asItem();
        addBlock(type, block, item.getFoodProperties() != null ? item.getFoodProperties().getNutrition() * type.multiplier() : type.fallback());
    }

    public Map<Diet, TreeSet<ItemLike>> getItemCache() {
        ensureTagsLoaded();
        if (items == null) {
            generateCache();
        }
        return items;
    }

    /**
     * @deprecated use {@link #addEntity(FoodType, EntityType, int)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public void addMeat(EntityType<?> entity, int food) {
        addEntity(FoodType.MEAT, entity, food);
    }

    /**
     * @deprecated use {@link #addItem(FoodType, ItemLike)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public void addMeat(ItemLike itemLike) {
        addItem(FoodType.MEAT, itemLike);
    }

    /**
     * @deprecated use {@link #addItem(FoodType, ItemLike, int)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public void addMeat(ItemLike itemLike, int food) {
        addItem(FoodType.MEAT, itemLike, food);
    }


    /**
     * @deprecated use {@link #addEntity(FoodType, EntityType, int)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public void addFish(EntityType<?> entity, int food) {
        addEntity(FoodType.FISH, entity, food);
    }

    /**
     * @deprecated use {@link #addItem(FoodType, ItemLike)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public void addFish(Item item) {
        int food = item.getFoodProperties() != null ? item.getFoodProperties().getNutrition() * FoodType.FISH.multiplier() : FoodType.FISH.fallback();
        addItem(FoodType.FISH, (ItemLike) item, food);
    }

    /**
     * @deprecated use {@link #addItem(FoodType, ItemLike, int)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public void addFish(Item item, int food) {
        addItem(FoodType.FISH, (ItemLike) item, food);
    }

    /**
     * @deprecated use {@link #addItem(FoodType, ItemLike)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public void addEgg(Item item) {
        int food = item.getFoodProperties() != null ? item.getFoodProperties().getNutrition() * FoodType.EGG.multiplier() : FoodType.EGG.fallback();
        addItem(FoodType.EGG, (ItemLike) item, food);
    }

    /**
     * @deprecated use {@link #addItem(FoodType, ItemLike, int)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public void addEgg(Item item, int food) {
        addItem(FoodType.EGG, (ItemLike) item, food);
    }

    /**
     * @deprecated use {@link #addBlock(FoodType, Block, int)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public void addPlant(Block block, int food) {
        addBlock(FoodType.PLANT, block, food);
    }

    /**
     * @deprecated use {@link #addItem(FoodType, ItemLike)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public void addPlant(Item item) {
        int food = item.getFoodProperties() != null ? item.getFoodProperties().getNutrition() * FoodType.PLANT.multiplier() : FoodType.PLANT.fallback();
        addItem(FoodType.PLANT, (ItemLike) item, food);
    }

    /**
     * @deprecated use {@link #addItem(FoodType, ItemLike, int)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public void addPlant(Item item, int food) {
        addItem(FoodType.PLANT, (ItemLike) item, food);
    }

    private void ensureTagsLoaded() {
        if (!tagsLoaded && !rawBlockValues.isEmpty()) {
            loadTags();
        }
    }

    /**
     * Load items from tags. Tags have lower priority than direct references
     */
    private void loadTags() {
        tagsLoaded = true;
        ImmutableMap.Builder<FoodType, Object2IntMap<Block>> blockBuilder = new ImmutableMap.Builder<>();
        ImmutableMap.Builder<FoodType, Object2IntMap<Item>> itemBuilder = new ImmutableMap.Builder<>();
        ImmutableMap.Builder<FoodType, Object2IntMap<EntityType<?>>> entityBuilder = new ImmutableMap.Builder<>();
        ImmutableSet.Builder<EntityType<?>> setBuilder = new ImmutableSet.Builder<>();
        setBuilder.addAll(rawEntities);
        for (FoodType type : FoodType.values()) {
            Object2IntMap<Block> innerBlockBuilder = new Object2IntOpenHashMap<>();
            Object2IntMap<Item> innerItemBuilder = new Object2IntOpenHashMap<>();
            Object2IntMap<EntityType<?>> innerEntityBuilder = new Object2IntOpenHashMap<>();
            innerBlockBuilder.putAll(rawBlockValues.get(type));
            innerItemBuilder.putAll(rawItemValues.get(type));
            innerEntityBuilder.putAll(rawEntityValues.get(type));
            for (Object2IntMap.Entry<TagKey<Block>> entry : blockTags.get(type).object2IntEntrySet()) {
                for (Holder<Block> itemHolder : Registry.BLOCK.getTagOrEmpty(entry.getKey())) {
                    Block block = itemHolder.value();
                    if (entry.getIntValue() != -1) {
                        innerBlockBuilder.putIfAbsent(block, entry.getIntValue());
                    } else {
                        innerBlockBuilder.putIfAbsent(block, type.fallback());
                    }
                }
            }
            for (Object2IntMap.Entry<TagKey<Item>> entry : itemTags.get(type).object2IntEntrySet()) {
                for (Holder<Item> itemHolder : Registry.ITEM.getTagOrEmpty(entry.getKey())) {
                    Item item = itemHolder.value();
                    int value;
                    if (entry.getIntValue() != -1) {
                        value = entry.getIntValue();
                    } else if (item.getFoodProperties() != null) {
                        value = item.getFoodProperties().getNutrition() * type.multiplier();
                    } else {
                        value = type.fallback();
                    }
                    innerItemBuilder.putIfAbsent(item, value);
                }
            }
            for (TagKey<EntityType<?>> tagKey : entityTags.get(type)) {
                for (Holder<EntityType<?>> entityHolder : Registry.ENTITY_TYPE.getTagOrEmpty(tagKey)) {
                    EntityType<?> entityType = entityHolder.value();
                    setBuilder.add(entityType);
                    //0 means that the value will be calculated at run time
                    innerEntityBuilder.putIfAbsent(entityType, 0);
                }
            }
            blockBuilder.put(type, innerBlockBuilder);
            itemBuilder.put(type, innerItemBuilder);
            entityBuilder.put(type, innerEntityBuilder);
        }
        blockValues = blockBuilder.build();
        itemValues = itemBuilder.build();
        entityValues = entityBuilder.build();
        entities = new ObjectOpenHashSet<>(setBuilder.build());
        generateCache();
    }

    public S2CSyncFoodMappingsMessage message() {
        ensureTagsLoaded();
        return new S2CSyncFoodMappingsMessage(blockValues, itemValues, entityValues, entities);
    }

    protected record MapPair(Map<FoodType, Object2IntMap<Block>> blocks, Map<FoodType, Object2IntMap<Item>> items,
                             Map<FoodType, Object2IntMap<EntityType<?>>> entities,
                             Set<EntityType<?>> allEntities, Map<FoodType, Object2IntMap<TagKey<Block>>> blockTags,
                             Map<FoodType, Object2IntMap<TagKey<Item>>> itemTags,
                             Map<FoodType, Set<TagKey<EntityType<?>>>> entityTags) {

    }
}

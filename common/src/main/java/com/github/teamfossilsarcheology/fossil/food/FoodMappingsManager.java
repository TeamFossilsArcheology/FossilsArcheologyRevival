package com.github.teamfossilsarcheology.fossil.food;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.network.S2CSyncFoodMappingsMessage;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Loads the food values of items, blocks and entities from data packs
 * <p>
 * The files live in {@code data/<namespace>/fossil/food/<path>.json}. Every file is a layer which are applied in this order:
 * <ol>
 *     <li>Entries added in code</li>
 *     <li>Food files, from the lowest to the highest priority pack. Files of the same pack are applied in order of their id</li>
 * </ol>
 * The same file id can exist in several packs. All versions are applied, unless one has {@code "replace": true}, which discards the lower priority versions of that id.
 * Inside a file, clear is applied first, then remove, then the entries of each food type. A later entry overwrites the value of an earlier one, except that a tag entry
 * never overwrites a direct entry. {@code clear} and {@code remove} only affect entries that came before
 * <p>
 * The default multiplier and fallback of a food type can be changed in {@code data/<namespace>/fossil/food_types/<type>.json}
 * <p>
 * Files in the old format ({@code data/fossil/food/<type>.json}) are still loaded as a layer
 */
public class FoodMappingsManager extends SimplePreparableReloadListener<FoodMappingsManager.Prepared> {
    public static final FoodMappingsManager INSTANCE = new FoodMappingsManager();
    public static final String DIRECTORY = FossilMod.MOD_ID + "/food";
    public static final String TYPES_DIRECTORY = FossilMod.MOD_ID + "/food_types";
    public static final String LEGACY_DIRECTORY = "food";
    public static final String BLOCKS = "blocks";
    public static final String ITEMS = "items";
    public static final String ENTITIES = "entities";
    public static final String BLOCK = "block";
    public static final String ITEM = "item";
    public static final String ENTITY = "entity";
    public static final String TAG = "tag";
    public static final String VALUE = "value";
    public static final String REPLACE = "replace";
    public static final String CLEAR = "clear";
    public static final String REMOVE = "remove";
    public static final String MULTIPLIER = "multiplier";
    public static final String FALLBACK = "fallback";
    private static final String JSON = ".json";

    private List<Layer> layers = List.of();
    private Map<FoodType, TypeDefaults> defaults = TypeDefaults.builtIn();
    private final List<Operation> codeOps = new ArrayList<>();
    private final List<Consumer<FoodMappingsManager>> listeners = new ArrayList<>();

    private Map<FoodType, Object2IntMap<Block>> blockValues = emptyValues();
    private Map<FoodType, Object2IntMap<Item>> itemValues = emptyValues();
    private Map<FoodType, Object2IntMap<EntityType<?>>> entityValues = emptyValues();
    private Set<EntityType<?>> entities = new ObjectOpenHashSet<>();
    private Map<Diet, TreeSet<ItemLike>> items;
    /** The layers are resolved lazily because tags are bound after the reload */
    private boolean resolved;
    /** True if the values were received from the server. Then there are no layers to resolve */
    private boolean synced;

    public FoodMappingsManager() {
    }

    @Override
    protected @NotNull Prepared prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        List<PackResources> packs = resourceManager.listPacks().toList();
        List<Version> versions = collect(resourceManager, packs, DIRECTORY, id -> true);
        int legacyFiles = 0;
        //Old format: only the highest priority version of each file is used
        //TODO: Remove old format in a few versions
        Map<ResourceLocation, Version> legacy = new LinkedHashMap<>();
        for (Version version : collect(resourceManager, packs, LEGACY_DIRECTORY, id -> id.getNamespace().equals(FossilMod.MOD_ID) && legacyType(id) != null)) {
            legacy.put(version.id, version);
        }
        List<Layer> newLayers = new ArrayList<>();
        Map<ResourceLocation, Integer> lastReplace = new HashMap<>();
        for (int i = 0; i < versions.size(); i++) {
            if (GsonHelper.getAsBoolean(versions.get(i).json, REPLACE, false)) {
                lastReplace.put(versions.get(i).id, i);
            }
        }
        List<Version> ordered = new ArrayList<>();
        for (int i = 0; i < versions.size(); i++) {
            if (i >= lastReplace.getOrDefault(versions.get(i).id, -1)) {
                ordered.add(versions.get(i));
            }
        }
        ordered.addAll(legacy.values());
        ordered.sort(Version.ORDER);
        for (Version version : ordered) {
            FoodType legacyType = version.id.getPath().startsWith(LEGACY_DIRECTORY + "/") ? legacyType(version.id) : null;
            List<Operation> ops = new ArrayList<>();
            if (legacyType != null) {
                legacyFiles++;
                FossilMod.LOGGER.debug("Loading food file {} from {} in the old format", version.id, version.source);
                parseEntries(version, legacyType, version.json, ops, false);
            } else {
                parseFile(version, ops);
            }
            newLayers.add(new Layer(version.id, version.source, List.copyOf(ops)));
        }

        Map<FoodType, TypeDefaults> newDefaults = TypeDefaults.builtIn();
        for (Version version : collect(resourceManager, packs, TYPES_DIRECTORY, id -> true)) {
            String name = fileName(version.id);
            FoodType type = parseType(name.substring(0, name.length() - JSON.length()));
            if (type == null) {
                FossilMod.LOGGER.warn("Unknown food type in {} from {}", version.id, version.source);
                continue;
            }
            newDefaults.compute(type, (k, old) -> new TypeDefaults(
                    GsonHelper.getAsInt(version.json, MULTIPLIER, old.multiplier()),
                    GsonHelper.getAsInt(version.json, FALLBACK, old.fallback())));
        }
        return new Prepared(List.copyOf(newLayers), newDefaults, legacyFiles);
    }

    /**
     * Returns every version of every json file in the directory, ordered from the lowest to the highest priority pack and by id within a pack
     */
    private static List<Version> collect(ResourceManager resourceManager, List<PackResources> packs, String directory, Predicate<ResourceLocation> filter) {
        Map<String, Integer> ranks = new HashMap<>();
        for (int i = 0; i < packs.size(); i++) {
            ranks.putIfAbsent(packs.get(i).getName(), i);
        }
        List<Version> versions = new ArrayList<>();
        for (ResourceLocation id : new TreeSet<>(resourceManager.listResources(directory, s -> s.endsWith(JSON)))) {
            if (!filter.test(id)) {
                continue;
            }
            List<Resource> resources;
            try {
                resources = resourceManager.getResources(id);
            } catch (IOException e) {
                FossilMod.LOGGER.error("Couldn't list the versions of food file {}", id, e);
                continue;
            }
            Set<String> sources = resources.stream().map(Resource::getSourceName).collect(Collectors.toSet());
            int rank = -1;
            int order = 0;
            for (Resource resource : resources) {
                Integer known = ranks.get(resource.getSourceName());
                //mods grouped into one pack (Fabric) are not listed by name. They get the rank of their group
                rank = Math.max(rank, known != null ? known : groupRank(packs, id, sources));
                try (resource; BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                    versions.add(new Version(id, resource.getSourceName(), rank, order++, GsonHelper.parse(reader)));
                } catch (IOException | RuntimeException e) {
                    FossilMod.LOGGER.error("Couldn't read food file {} from {}", id, resource.getSourceName(), e);
                }
            }
        }
        versions.sort(Version.ORDER);
        return versions;
    }

    private static int groupRank(List<PackResources> packs, ResourceLocation id, Set<String> sources) {
        for (int i = 0; i < packs.size(); i++) {
            PackResources pack = packs.get(i);
            if (!sources.contains(pack.getName()) && pack.hasResource(PackType.SERVER_DATA, id)) {
                return i;
            }
        }
        return -1;
    }

    private static String fileName(ResourceLocation id) {
        return id.getPath().substring(id.getPath().lastIndexOf('/') + 1);
    }

    private static @Nullable FoodType legacyType(ResourceLocation id) {
        String name = fileName(id);
        for (FoodType type : FoodType.values()) {
            if (name.endsWith(type.name().toLowerCase(Locale.ROOT) + JSON)) {
                return type;
            }
        }
        return null;
    }

    private static @Nullable FoodType parseType(String name) {
        for (FoodType type : FoodType.values()) {
            if (type.name().equalsIgnoreCase(name)) {
                return type;
            }
        }
        return null;
    }

    private static void parseFile(Version version, List<Operation> ops) {
        JsonObject root = version.json;
        if (root.has(CLEAR)) {
            JsonElement clear = root.get(CLEAR);
            JsonArray types = clear.isJsonArray() ? clear.getAsJsonArray() : new JsonArray();
            if (!clear.isJsonArray()) {
                types.add(clear);
            }
            for (JsonElement element : types) {
                FoodType type = parseType(element.getAsString());
                if (type == null) {
                    FossilMod.LOGGER.warn("Unknown food type '{}' in '{}' of {} from {}", element.getAsString(), CLEAR, version.id, version.source);
                } else {
                    ops.add(new Clear(type));
                }
            }
        }
        if (root.has(REMOVE)) {
            for (Map.Entry<String, JsonElement> entry : GsonHelper.getAsJsonObject(root, REMOVE).entrySet()) {
                FoodType type = parseType(entry.getKey());
                if (type == null) {
                    FossilMod.LOGGER.warn("Unknown food type '{}' in '{}' of {} from {}", entry.getKey(), REMOVE, version.id, version.source);
                } else {
                    parseEntries(version, type, GsonHelper.convertToJsonObject(entry.getValue(), entry.getKey()), ops, true);
                }
            }
        }
        for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
            String key = entry.getKey();
            if (key.equals(REPLACE) || key.equals(CLEAR) || key.equals(REMOVE)) {
                continue;
            }
            FoodType type = parseType(key);
            if (type == null) {
                FossilMod.LOGGER.warn("Unknown key '{}' in food file {} from {}", key, version.id, version.source);
            } else {
                parseEntries(version, type, GsonHelper.convertToJsonObject(entry.getValue(), key), ops, false);
            }
        }
    }

    private static void parseEntries(Version version, FoodType type, JsonObject object, List<Operation> ops, boolean remove) {
        for (Kind kind : Kind.values()) {
            if (!object.has(kind.listKey)) {
                continue;
            }
            for (JsonElement element : GsonHelper.getAsJsonArray(object, kind.listKey)) {
                try {
                    Target target;
                    int value = -1;
                    if (element instanceof JsonPrimitive primitive && primitive.isString()) {
                        //Short form: "examplemod:steak" or "#examplemod:raw_meats"
                        String string = primitive.getAsString();
                        boolean tag = string.startsWith("#");
                        target = new Target(new ResourceLocation(tag ? string.substring(1) : string), tag);
                    } else {
                        JsonObject entry = GsonHelper.convertToJsonObject(element, kind.listKey);
                        if (entry.has(kind.entryKey)) {
                            target = new Target(new ResourceLocation(GsonHelper.getAsString(entry, kind.entryKey)), false);
                        } else if (entry.has(TAG)) {
                            target = new Target(new ResourceLocation(GsonHelper.getAsString(entry, TAG)), true);
                        } else {
                            FossilMod.LOGGER.warn("Entry {} in food file {} from {} has neither '{}' nor '{}'", element, version.id, version.source, kind.entryKey, TAG);
                            continue;
                        }
                        value = GsonHelper.getAsInt(entry, VALUE, -1);
                    }
                    ops.add(remove ? new Remove(type, kind, target) : new Add(type, kind, target, value));
                } catch (RuntimeException e) {
                    FossilMod.LOGGER.warn("Skipping invalid entry {} in food file {} from {}: {}", element, version.id, version.source, e.getMessage());
                }
            }
        }
    }

    @Override
    protected void apply(Prepared prepared, ResourceManager resourceManager, ProfilerFiller profiler) {
        layers = prepared.layers;
        defaults = prepared.defaults;
        synced = false;
        codeOps.clear();
        listeners.forEach(listener -> listener.accept(this));
        resolved = false;
        items = null;
        FossilMod.LOGGER.info("Loaded {} food files ({} in the old format) and {} entries from code",
                layers.size(), prepared.legacyFiles, codeOps.size());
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
        synced = true;
        resolved = true;
        generateCache();
    }

    private void ensureResolved() {
        if (!resolved && !synced) {
            resolve();
        }
    }

    private void resolve() {
        resolved = true;
        Map<FoodType, Map<Block, Val>> blocks = emptyTable();
        Map<FoodType, Map<Item, Val>> itemTable = emptyTable();
        Map<FoodType, Map<EntityType<?>, Val>> entityTable = emptyTable();
        Stream.concat(codeOps.stream(), layers.stream().flatMap(layer -> layer.ops.stream())).forEach(op -> {
            if (op instanceof Clear clear) {
                blocks.get(clear.type).clear();
                itemTable.get(clear.type).clear();
                entityTable.get(clear.type).clear();
            } else {
                switch (op.kind()) {
                    case BLOCK -> applyOp(op, Registry.BLOCK, blocks, this::defaultBlockValue);
                    case ITEM -> applyOp(op, Registry.ITEM, itemTable, this::defaultItemValue);
                    case ENTITY -> applyOp(op, Registry.ENTITY_TYPE, entityTable, (entityType, type) -> 0);
                }
            }
        });
        blockValues = toValues(blocks);
        itemValues = toValues(itemTable);
        entityValues = toValues(entityTable);
        entities = new ObjectOpenHashSet<>();
        entityTable.values().forEach(map -> entities.addAll(map.keySet()));
        FossilMod.LOGGER.debug("Resolved food values: (blocks: {}) (items: {}) (entities: {})",
                blockValues.values().stream().mapToInt(Map::size).sum(),
                itemValues.values().stream().mapToInt(Map::size).sum(),
                entityValues.values().stream().mapToInt(Map::size).sum());
        generateCache();
    }

    private static <T> void applyOp(Operation op, Registry<T> registry, Map<FoodType, Map<T, Val>> table, ToIntBiFunction<T, FoodType> defaultValue) {
        if (op instanceof Remove remove) {
            Map<T, Val> map = table.get(remove.type);
            for (T object : resolveTarget(registry, remove.target)) {
                map.remove(object);
            }
        } else if (op instanceof Add add) {
            Map<T, Val> map = table.get(add.type);
            for (T object : resolveTarget(registry, add.target)) {
                int value = add.value >= 0 ? add.value : defaultValue.applyAsInt(object, add.type);
                if (add.target.tag) {
                    //A tag never overwrites a direct entry
                    Val old = map.get(object);
                    if (old == null || old.fromTag) {
                        map.put(object, new Val(value, true));
                    }
                } else {
                    map.put(object, new Val(value, false));
                }
            }
        }
    }

    private static <T> List<T> resolveTarget(Registry<T> registry, Target target) {
        if (target.tag) {
            List<T> list = new ArrayList<>();
            for (Holder<T> holder : registry.getTagOrEmpty(TagKey.create(registry.key(), target.id))) {
                list.add(holder.value());
            }
            return list;
        }
        return registry.getOptional(target.id).map(List::of).orElse(List.of());
    }

    private int defaultItemValue(Item item, FoodType type) {
        FoodProperties properties = item.getFoodProperties();
        return properties != null ? properties.getNutrition() * getMultiplier(type) : getFallback(type);
    }

    private int defaultBlockValue(Block block, FoodType type) {
        return defaultItemValue(block.asItem(), type);
    }

    private static <T> Map<FoodType, Map<T, Val>> emptyTable() {
        Map<FoodType, Map<T, Val>> map = new EnumMap<>(FoodType.class);
        for (FoodType type : FoodType.values()) {
            map.put(type, new Object2ObjectLinkedOpenHashMap<>());
        }
        return map;
    }

    private static <T> Map<FoodType, Object2IntMap<T>> emptyValues() {
        Map<FoodType, Object2IntMap<T>> map = new EnumMap<>(FoodType.class);
        for (FoodType type : FoodType.values()) {
            map.put(type, new Object2IntOpenHashMap<>());
        }
        return map;
    }

    private static <T> Map<FoodType, Object2IntMap<T>> toValues(Map<FoodType, Map<T, Val>> table) {
        Map<FoodType, Object2IntMap<T>> map = emptyValues();
        table.forEach((type, values) -> values.forEach((object, val) -> map.get(type).put(object, val.value)));
        return map;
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
        ensureResolved();
        return blockValues.get(type);
    }

    public Object2IntMap<Item> getItemValues(FoodType type) {
        ensureResolved();
        return itemValues.get(type);
    }

    public Object2IntMap<EntityType<?>> getEntityValues(FoodType type) {
        ensureResolved();
        return entityValues.get(type);
    }

    public boolean hasEntityEntry(EntityType<?> entityType) {
        ensureResolved();
        return entities.contains(entityType);
    }

    public int getMultiplier(FoodType type) {
        return defaults.get(type).multiplier();
    }

    public int getFallback(FoodType type) {
        return defaults.get(type).fallback();
    }

    private void addCode(Add add) {
        codeOps.add(add);
        if (synced) {
            //No layers on the client so add it to the values received from the server
            switch (add.kind) {
                case BLOCK -> Registry.BLOCK.getOptional(add.target.id).ifPresent(block ->
                        blockValues.get(add.type).put(block, add.value >= 0 ? add.value : defaultBlockValue(block, add.type)));
                case ITEM -> Registry.ITEM.getOptional(add.target.id).ifPresent(item ->
                        itemValues.get(add.type).put(item, add.value >= 0 ? add.value : defaultItemValue(item, add.type)));
                case ENTITY -> Registry.ENTITY_TYPE.getOptional(add.target.id).ifPresent(entityType -> {
                    entityValues.get(add.type).put(entityType, Math.max(add.value, 0));
                    entities.add(entityType);
                });
            }
            generateCache();
        } else {
            resolved = false;
        }
    }

    public void addBlock(FoodType type, Block block, int value) {
        addCode(new Add(type, Kind.BLOCK, new Target(Registry.BLOCK.getKey(block), false), value));
    }

    public void addItem(FoodType type, ItemLike itemLike, int value) {
        addCode(new Add(type, Kind.ITEM, new Target(Registry.ITEM.getKey(itemLike.asItem()), false), value));
    }

    /**
     * @deprecated use {@link #addItem(FoodType, ItemLike, int)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public void addItem(FoodType type, Item item, int value) {
        addItem(type, (ItemLike) item, value);
    }

    /**
     * @param value the food value or 0 to calculate it from the size of the entity
     */
    public void addEntity(FoodType type, EntityType<?> entityType, int value) {
        addCode(new Add(type, Kind.ENTITY, new Target(Registry.ENTITY_TYPE.getKey(entityType), false), value));
    }

    /**
     * Adds the item with its nutrition multiplied by the {@link #getMultiplier(FoodType) multiplier} or the {@link #getFallback(FoodType) fallback} if the item has no food properties
     */
    public void addItem(FoodType type, ItemLike itemLike) {
        addItem(type, itemLike, -1);
    }

    /**
     * Adds the block with the nutrition of its item multiplied by the {@link #getMultiplier(FoodType) multiplier} or the {@link #getFallback(FoodType) fallback} if the item has no food properties
     */
    public void addBlock(FoodType type, Block block) {
        addBlock(type, block, -1);
    }

    public Map<Diet, TreeSet<ItemLike>> getItemCache() {
        ensureResolved();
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
        addItem(FoodType.FISH, (ItemLike) item);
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
        addItem(FoodType.EGG, (ItemLike) item);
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
        addItem(FoodType.PLANT, (ItemLike) item);
    }

    /**
     * @deprecated use {@link #addItem(FoodType, ItemLike, int)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public void addPlant(Item item, int food) {
        addItem(FoodType.PLANT, (ItemLike) item, food);
    }

    public S2CSyncFoodMappingsMessage message() {
        ensureResolved();
        return new S2CSyncFoodMappingsMessage(blockValues, itemValues, entityValues, entities);
    }

    private enum Kind {
        BLOCK(BLOCKS, FoodMappingsManager.BLOCK), ITEM(ITEMS, FoodMappingsManager.ITEM), ENTITY(ENTITIES, FoodMappingsManager.ENTITY);
        private final String listKey;
        private final String entryKey;

        Kind(String listKey, String entryKey) {
            this.listKey = listKey;
            this.entryKey = entryKey;
        }
    }

    /**
     * A single id or a tag
     */
    private record Target(ResourceLocation id, boolean tag) {
    }

    private interface Operation {
        @Nullable Kind kind();
    }

    /**
     * @param value the value or -1 to use the default of the food type
     */
    private record Add(FoodType type, Kind kind, Target target, int value) implements Operation {
    }

    private record Remove(FoodType type, Kind kind, Target target) implements Operation {
    }

    private record Clear(FoodType type) implements Operation {
        @Override
        public @Nullable Kind kind() {
            return null;
        }
    }

    private record Val(int value, boolean fromTag) {
    }

    private record Version(ResourceLocation id, String source, int rank, int order, JsonObject json) {
        private static final Comparator<Version> ORDER = Comparator.comparingInt(Version::rank).thenComparing(Version::id).thenComparingInt(Version::order);
    }

    private record Layer(ResourceLocation id, String source, List<Operation> ops) {
    }

    private record TypeDefaults(int multiplier, int fallback) {
        private static Map<FoodType, TypeDefaults> builtIn() {
            Map<FoodType, TypeDefaults> map = new EnumMap<>(FoodType.class);
            for (FoodType type : FoodType.values()) {
                map.put(type, new TypeDefaults(type.multiplier(), type.fallback()));
            }
            return map;
        }
    }

    protected record Prepared(List<Layer> layers, Map<FoodType, TypeDefaults> defaults, int legacyFiles) {
    }
}

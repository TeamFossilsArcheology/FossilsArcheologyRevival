package com.github.teamfossilsarcheology.fossil.food;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.google.gson.*;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Registry;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.Logger;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Consumer;

/**
 * Writes food files in the format of {@link FoodMappingsManager}: one file per {@link #file(String, Consumer) call to file},
 * at {@code data/<namespace>/fossil/food/<name>.json}. Each file can hold entries for every {@link FoodType}.
 * {@code file("vanilla", VanillaFoodProvider::bootstrap);}
 */
public abstract class FoodValueProvider implements DataProvider {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    protected final DataGenerator generator;
    protected final boolean keepOldFiles;
    private final Path basePath;
    private final Map<String, FoodFile> files = new LinkedHashMap<>();
    private FoodFile current;

    protected FoodValueProvider(DataGenerator generator, boolean keepOldFiles) {
        this(generator, FossilMod.MOD_ID, keepOldFiles);
    }

    protected FoodValueProvider(DataGenerator generator, String namespace, boolean keepOldFiles) {
        this.generator = generator;
        this.keepOldFiles = keepOldFiles;
        this.basePath = generator.getOutputFolder().resolve("data/" + namespace + "/" + FoodMappingsManager.DIRECTORY);
    }

    private Path getPath(String name) {
        return basePath.resolve(name + ".json");
    }

    @Override
    public void run(HashCache cache) throws IOException {
        files.clear();
        buildFoodValues();
        if (keepOldFiles) {
            cache.oldCache.entrySet().stream().filter(entry -> entry.getKey().startsWith(basePath)).forEach(entry -> cache.putNew(entry.getKey(), entry.getValue()));
        }
        for (FoodFile file : files.values()) {
            Path path = getPath(file.name);
            if (file.isEmpty()) {
                LOGGER.warn("Food file {} is empty and was not written", file.name);
                continue;
            }
            try {
                String jsonString = GSON.toJson(sortKeys(file.serializeToJson()));
                String hash = SHA1.hashUnencodedChars(jsonString).toString();
                if (!Objects.equals(cache.getHash(path), hash) || !Files.exists(path)) {
                    Files.createDirectories(path.getParent());
                    try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path)) {
                        bufferedWriter.write(jsonString);
                    }
                }
                cache.putNew(path, hash);
            } catch (IOException e) {
                LOGGER.error("Couldn't save food values to {}", path, e);
            }
        }
    }

    private static JsonElement sortKeys(JsonElement element) {
        if (element.isJsonObject()) {
            JsonObject sorted = new JsonObject();
            element.getAsJsonObject().entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry -> sorted.add(entry.getKey(), sortKeys(entry.getValue())));
            return sorted;
        }
        if (element.isJsonArray()) {
            JsonArray sorted = new JsonArray();
            element.getAsJsonArray().forEach(child -> sorted.add(sortKeys(child)));
            return sorted;
        }
        return element;
    }

    protected abstract void buildFoodValues();

    /**
     * Collects the entries added by {@code bootstrap} into the file {@code data/<namespace>/fossil/food/<name>.json}.
     * Calling it again with the same name adds to the same file
     *
     * @param name the file name without extension. Use the mod id for compat files, so that packs can disable the values for one mod by replacing that file
     */
    public void file(String name, Consumer<FoodValueProvider> bootstrap) {
        FoodFile previous = current;
        current = files.computeIfAbsent(name, FoodFile::new);
        try {
            bootstrap.accept(this);
        } finally {
            current = previous;
        }
    }

    private FoodFile current() {
        if (current == null) {
            throw new IllegalStateException("Food values have to be added inside file(name, bootstrap)");
        }
        return current;
    }

    /**
     * @return the entries of the given food type in the current file
     */
    public FoodAppender type(FoodType type) {
        return current().types.computeIfAbsent(type, t -> new FoodAppender(t, false));
    }

    /**
     * @return the entries of the given food type that the current file removes from files applied before it
     */
    public FoodAppender remove(FoodType type) {
        return current().removals.computeIfAbsent(type, t -> new FoodAppender(t, true));
    }

    /**
     * Removes all entries of the given food types that were added before the current file
     */
    public void clear(FoodType... types) {
        current().clear.addAll(Arrays.asList(types));
    }

    /**
     * Ignores the versions of the current file in lower priority packs
     */
    public void replace() {
        current().replace = true;
    }

    private static class FoodFile {
        private final String name;
        private final Map<FoodType, FoodAppender> types = new EnumMap<>(FoodType.class);
        private final Map<FoodType, FoodAppender> removals = new EnumMap<>(FoodType.class);
        private final Set<FoodType> clear = EnumSet.noneOf(FoodType.class);
        private boolean replace;

        private FoodFile(String name) {
            this.name = name;
        }

        private boolean isEmpty() {
            return !replace && clear.isEmpty() && types.values().stream().allMatch(FoodAppender::isEmpty)
                    && removals.values().stream().allMatch(FoodAppender::isEmpty);
        }

        private JsonObject serializeToJson() {
            JsonObject root = new JsonObject();
            if (replace) {
                root.addProperty(FoodMappingsManager.REPLACE, true);
            }
            if (!clear.isEmpty()) {
                JsonArray array = new JsonArray();
                clear.forEach(type -> array.add(key(type)));
                root.add(FoodMappingsManager.CLEAR, array);
            }
            JsonObject remove = new JsonObject();
            removals.forEach((type, appender) -> {
                if (!appender.isEmpty()) {
                    remove.add(key(type), appender.serializeToJson());
                }
            });
            if (remove.size() > 0) {
                root.add(FoodMappingsManager.REMOVE, remove);
            }
            types.forEach((type, appender) -> {
                if (!appender.isEmpty()) {
                    root.add(key(type), appender.serializeToJson());
                }
            });
            return root;
        }

        private static String key(FoodType type) {
            return type.name().toLowerCase(Locale.ROOT);
        }
    }

    public static class FoodAppender {
        private final FoodType type;
        private final boolean removal;
        private final List<Entry> blocks = new ObjectArrayList<>();
        private final List<Entry> items = new ObjectArrayList<>();
        private final List<Entry> entities = new ObjectArrayList<>();

        public FoodAppender(FoodType type) {
            this(type, false);
        }

        public FoodAppender(FoodType type, boolean removal) {
            this.type = type;
            this.removal = removal;
        }

        public boolean isEmpty() {
            return blocks.isEmpty() && items.isEmpty() && entities.isEmpty();
        }

        /**
         * Adds the blocks in the tag. At runtime the food property of their item or the fallback value will be used
         */
        public void blockTag(TagKey<Block> tag) {
            blocks.add(new Entry(tag.location(), -1, FoodMappingsManager.TAG));
        }

        /**
         * Adds the blocks in the tag with the given value multiplied by the {@link FoodType#multiplier()}
         */
        public void blockTag(TagKey<Block> tag, int value) {
            blocks.add(new Entry(tag.location(), value * type.multiplier(), FoodMappingsManager.TAG));
        }

        public void itemTag(TagKey<Item> tag) {
            itemTag(tag, -1);
        }

        public void itemTag(TagKey<Item> tag, int value) {
            items.add(new Entry(tag.location(), value, FoodMappingsManager.TAG));
        }

        /**
         * Adds the given item to the list without a fixed value. At runtime either the food property of the item or the fallback value will be used
         */
        public void item(Item item) {
            item(item, -1);
        }

        public void item(ResourceLocation key) {
            item(key, -1);
        }

        /**
         * Adds the given item to the list with the given nutrition multiplied by the {@link FoodType#multiplier()}
         */
        public void item(Item item, int nutrition) {
            item(item, nutrition, type.multiplier());
        }

        /**
         * Adds the given item to the list with the given nutrition multiplied by the {@link FoodType#multiplier()}
         */
        public void item(ResourceLocation key, int nutrition) {
            item(key, nutrition, type.multiplier());
        }

        /**
         * Adds the given item to the list with the given nutrition multiplied by the multiplier
         */
        public void item(ResourceLocation key, int nutrition, int multiplier) {
            items.add(new Entry(key, nutrition < 0 ? -1 : nutrition * multiplier, FoodMappingsManager.ITEM));
        }

        /**
         * Adds the given item to the list with the given nutrition multiplied by the multiplier
         */
        public void item(Item item, int nutrition, int multiplier) {
            if (item != Items.AIR) {
                item(Registry.ITEM.getKey(item.asItem()), nutrition, multiplier);
            }
        }

        /**
         * Adds the given block to the list without a fixed value. At runtime either the food property of its item or the fallback value will be used
         */
        public void block(Block block) {
            block(block, -1);
        }

        /**
         * Adds the given block to the list with the given value multiplied by the {@link FoodType#multiplier()}
         */
        public void block(Block block, int nutrition) {
            if (block != Blocks.AIR) {
                block(Registry.BLOCK.getKey(block), nutrition);
            }
        }

        /**
         * Adds the given block to the list with the given value multiplied by the {@link FoodType#multiplier()}
         */
        public void block(ResourceLocation key, int nutrition) {
            blocks.add(new Entry(key, nutrition < 0 ? -1 : nutrition * type.multiplier(), FoodMappingsManager.BLOCK));
        }

        /**
         * Adds the entities in the tag. At runtime the value will be calculated based on mob size
         */
        public void entityTag(TagKey<EntityType<?>> tag) {
            entityTag(tag, -1);
        }

        /**
         * Adds the entities in the tag with the given value
         */
        public void entityTag(TagKey<EntityType<?>> tag, int value) {
            entities.add(new Entry(tag.location(), value, FoodMappingsManager.TAG));
        }

        /**
         * Adds the given entity to the list without a fixed value. At runtime this value will be calculated based on mob size
         */
        public void entity(EntityType<?> entityType) {
            entity(entityType, -1);
        }

        /**
         * Adds the given entity to the list with the given value
         */
        public void entity(EntityType<?> entityType, int value) {
            entity(Registry.ENTITY_TYPE.getKey(entityType), value);
        }

        /**
         * Adds the given entity to the list with the given value
         */
        public void entity(ResourceLocation location, int value) {
            entities.add(new Entry(location, value, FoodMappingsManager.ENTITY));
        }

        public JsonObject serializeToJson() {
            JsonObject root = new JsonObject();
            add(root, FoodMappingsManager.BLOCKS, blocks);
            add(root, FoodMappingsManager.ITEMS, items);
            add(root, FoodMappingsManager.ENTITIES, entities);
            return root;
        }

        private void add(JsonObject root, String key, List<Entry> entries) {
            if (entries.isEmpty()) {
                return;
            }
            JsonArray array = new JsonArray();
            entries.stream().sorted(FoodAppender::compare).forEach(entry -> array.add(entry.serialize(removal)));
            root.add(key, array);
        }

        private static int compare(Entry one, Entry other) {
            int i = one.id.getNamespace().compareTo(other.id.getNamespace());
            if (i == 0) {
                i = one.id.getPath().compareTo(other.id.getPath());
            }
            return i;
        }

        private record Entry(ResourceLocation id, int value, String key) {
            public JsonObject serialize(boolean removal) {
                JsonObject object = new JsonObject();
                object.addProperty(key, id.toString());
                if (value >= 0 && !removal) {
                    object.addProperty(FoodMappingsManager.VALUE, value);
                }
                return object;
            }
        }
    }
}

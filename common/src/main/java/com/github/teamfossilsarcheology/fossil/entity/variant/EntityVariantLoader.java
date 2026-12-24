package com.github.teamfossilsarcheology.fossil.entity.variant;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.google.common.collect.ImmutableMap;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Loads dino variants from {@code data/<namespace>/fossil/variants/<entity>/<variant>.json} files. Variants outside the fossil
 * namespace have their namespace added to their id
 * <p>
 * Files in the old folder ({@code data/fossil/variants/<entity>/<variant>.json}) are still loaded
 */
public class EntityVariantLoader extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().registerTypeAdapter(Variant.class, new Variant.Deserializer()).create();
    public static final String DIRECTORY = FossilMod.MOD_ID + "/variants";
    public static final String LEGACY_DIRECTORY = "variants";
    private static final LegacyLoader LEGACY_LOADER = new LegacyLoader();
    public static final EntityVariantLoader INSTANCE = new EntityVariantLoader(GSON);
    private Map<String, Map<String, Variant>> variants = ImmutableMap.of();
    private Map<String, Map<Class<? extends VariantCondition>, List<VariantCondition.WithVariant<VariantCondition>>>> variantsByCondition = ImmutableMap.of();

    public EntityVariantLoader(Gson gson) {
        super(gson, DIRECTORY);
    }

    @Override
    protected @NotNull Map<ResourceLocation, JsonElement> prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<ResourceLocation, JsonElement> jsons = super.prepare(resourceManager, profiler);
        Map<ResourceLocation, JsonElement> legacy = LEGACY_LOADER.prepare(resourceManager, profiler);
        legacy.keySet().removeIf(location -> !location.getNamespace().equals(FossilMod.MOD_ID));
        if (!legacy.isEmpty()) {
            FossilMod.LOGGER.info("Found {} variants in the old folder data/fossil/{}. They should be moved to data/<namespace>/{}", legacy.size(), LEGACY_DIRECTORY, DIRECTORY);
            //Only data packs still use the old folder, so they need to be able to override our own variants
            jsons.putAll(legacy);
        }
        return jsons;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> jsons, ResourceManager resourceManager, ProfilerFiller profiler) {
        Set<String> entityNames = Arrays.stream(PrehistoricEntityInfo.values()).map(info -> info.resourceName).collect(Collectors.toSet());
        ImmutableMap.Builder<String, Map<String, Variant>> builder = ImmutableMap.builder();
        Map<String, ImmutableMap.Builder<String, Variant>> innerBuilder = new HashMap<>();
        for (Map.Entry<ResourceLocation, JsonElement> fileEntry : jsons.entrySet()) {
            if (!(fileEntry.getValue() instanceof JsonObject root)) {
                continue;
            }
            ResourceLocation location = fileEntry.getKey();
            boolean isFossil = location.getNamespace().equals(FossilMod.MOD_ID);
            String[] path = location.getPath().split("/", 2);
            if (path.length < 2) {
                FossilMod.LOGGER.warn("Variant {} needs to be nested in a folder with the name of the entity", location);
                continue;
            }
            String entityName = path[0];
            if (!entityNames.contains(entityName)) {
                FossilMod.LOGGER.warn("Variant {} is in a folder for the unknown entity {}", location, entityName);
                continue;
            }
            String variantId = isFossil ? path[1] : location.getNamespace() + ":" + path[1];
            //No custom value
            root.addProperty("variantId", variantId);

            try {
                Variant variant = GSON.fromJson(root, Variant.class);
                innerBuilder.putIfAbsent(entityName, ImmutableMap.builder());
                innerBuilder.get(entityName).put(variantId, variant);
            } catch (RuntimeException e) {
                FossilMod.LOGGER.error("Could not load variant {}", fileEntry.getKey(), e);
            }
        }
        for (Map.Entry<String, ImmutableMap.Builder<String, Variant>> entry : innerBuilder.entrySet()) {
            builder.put(entry.getKey(), entry.getValue().build());
        }
        variants = builder.build();
        //Groups variants by their conditions
        variantsByCondition = variants.entrySet().stream().collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, entry -> entry.getValue().values().stream()
                .flatMap(variant -> Arrays.stream(variant.conditions()).map(condition -> VariantCondition.WithVariant.of(condition, variant)).collect(
                        Collectors.toMap(pair -> pair.condition().getClass(), List::of,
                                (list, list2) -> Stream.concat(list.stream(), list2.stream()).toList())).entrySet().stream())
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue, (list, list2) -> Stream.concat(list.stream(), list2.stream()).toList()))));
        FossilMod.LOGGER.info("Loaded {} variants", variants.values().stream().map(Map::size).reduce(Integer::sum).orElse(0));
    }

    /**
     * Returns all variants for the given entity type grouped by their id
     *
     * @param entityName the registry name of the entity
     * @return an unmodifiable map
     */
    @NotNull
    public Map<String, Variant> getVariants(String entityName) {
        return variants.getOrDefault(entityName, Map.of());
    }

    /**
     * Finds the variant for an id that was saved with an entity. Before version 10 variants could only be in the fossil
     * namespace so an id without a namespace may belong to a variant that has since been moved to another namespace
     *
     * @param entityName the registry name of the entity
     * @param savedId    the saved variant id
     * @return the variant or empty if there is no match or more than one namespace has a matching variant
     */
    public Optional<Variant> findSavedVariant(String entityName, String savedId) {
        Map<String, Variant> entityVariants = getVariants(entityName);
        Variant exact = entityVariants.get(savedId);
        if (exact != null || savedId.isEmpty() || savedId.indexOf(':') != -1) {
            return Optional.ofNullable(exact);
        }
        List<Variant> moved = entityVariants.values().stream().filter(variant -> variant.variantId().endsWith(":" + savedId)).toList();
        return moved.size() == 1 ? Optional.of(moved.get(0)) : Optional.empty();
    }

    /**
     * Returns all variants for the given entity type grouped by their activation condition. Will include duplicates for
     * variants with multiple conditions
     *
     * @param clazz      the {@link VariantCondition} subclass
     * @param entityName the registry name of the entity
     * @return an unmodifiable map
     */
    public <T extends VariantCondition> List<VariantCondition.WithVariant<T>> getVariantsByCondition(Class<T> clazz, String entityName) {
        var temp = variantsByCondition.getOrDefault(entityName, Map.of()).getOrDefault(clazz, List.of());
        //We know that this is safe because of how the map was built
        return temp.stream().map(pair -> VariantCondition.WithVariant.of((T) pair.condition(), pair.variant())).toList();
    }

    public Map<String, Map<String, Variant>> getVariants() {
        return variants;
    }

    public void replaceVariants(Map<String, Map<String, Variant>> variantsMap) {
        variants = ImmutableMap.copyOf(variantsMap);
        FossilMod.LOGGER.info("Replacing {} client variants", variants.size());
    }

    private static class LegacyLoader extends SimpleJsonResourceReloadListener {
        private LegacyLoader() {
            super(GSON, LEGACY_DIRECTORY);
        }

        @Override
        protected @NotNull Map<ResourceLocation, JsonElement> prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
            return super.prepare(resourceManager, profiler);
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> jsons, ResourceManager resourceManager, ProfilerFiller profiler) {
        }
    }
}

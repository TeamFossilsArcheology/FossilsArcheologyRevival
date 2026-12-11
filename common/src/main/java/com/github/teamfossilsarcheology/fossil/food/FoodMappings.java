package com.github.teamfossilsarcheology.fossil.food;


import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Set;

public abstract class FoodMappings {

    public static int getFoodAmount(Item item, FoodType diet) {
        Block block = Block.byItem(item);
        Object2IntMap<Block> blocks = FoodMappingsManager.INSTANCE.getBlockValues(diet);
        if (block != Blocks.AIR && blocks.containsKey(block)) {
            return blocks.getInt(block);
        }
        return FoodMappingsManager.INSTANCE.getItemValues(diet).getOrDefault(item.asItem(), 0);
    }

    public static int getFoodAmount(Block block, Diet diet) {
        Set<FoodType> valid = diet.flags();
        for (FoodType type : valid) {
            Object2IntMap<Block> blocks = FoodMappingsManager.INSTANCE.getBlockValues(type);
            if (blocks.containsKey(block)) {
                return blocks.getInt(block);
            }
        }
        return 0;
    }

    public static int getFoodAmount(Item itemLike, Diet diet) {
        Set<FoodType> valid = diet.flags();
        for (FoodType type : valid) {
            Object2IntMap<Item> items = FoodMappingsManager.INSTANCE.getItemValues(type);
            if (items.containsKey(itemLike.asItem())) {
                return items.getInt(itemLike.asItem());
            }
        }
        return 0;
    }

    public static int getMobFoodPoints(LivingEntity entity, Diet diet) {
        if (entity == null) {
            return 0;
        }
        EntityType<?> entityType = entity.getType();
        if (!FossilConfig.isEnabled(FossilConfig.DINOS_EAT_MODDED_MOBS)) {
            String namespace = BuiltInRegistries.ENTITY_TYPE.getKey(entityType).getNamespace();
            if (!namespace.equals(FossilMod.MOD_ID) && !namespace.equals("minecraft")) {
                return 0;
            }
        }
        Set<FoodType> valid = diet.flags();
        if (FoodMappingsManager.INSTANCE.hasEntityEntry(entityType)) {
            for (FoodType type1 : valid) {
                Object2IntMap<EntityType<?>> entityValues = FoodMappingsManager.INSTANCE.getEntityValues(type1);
                if (entityValues.containsKey(entityType)) {
                    int mappingPoints = entityValues.getInt(entityType);
                    if (mappingPoints > 0) {
                        //Scale points based on difference between current dimensions and base dimensions
                        float scale = entity.getBbWidth() / entityType.getDimensions().width * entity.getBbHeight() / entityType.getDimensions().height;
                        return Math.round(mappingPoints * scale);
                    } else {
                        return Math.round(entity.getBbWidth() * entity.getBbHeight() * 10);
                    }
                }
            }
        } else {
            if (valid.contains(FoodType.MEAT) && entity instanceof Animal && !isAquaticMob(entity)) {
                return Math.round(entity.getBbWidth() * entity.getBbHeight() * 10);
            }
            if (valid.contains(FoodType.FISH) && isAquaticMob(entity)) {
                return Math.round(entity.getBbWidth() * entity.getBbHeight() * 10);
            }
            return 0;
        }
        return 0;
    }

    private static boolean isAquaticMob(LivingEntity entity) {
        return entity.canBreatheUnderwater() || entity instanceof WaterAnimal || entity instanceof Mob mob && mob.getNavigation() instanceof WaterBoundPathNavigation;
    }

    /**
     * @deprecated use {@link FoodMappingsManager#addEntity(FoodType, EntityType, int)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public static void addMeat(EntityType<?> entity, int food) {
        FoodMappingsManager.INSTANCE.addEntity(FoodType.MEAT, entity, food);
    }

    /**
     * @deprecated use {@link FoodMappingsManager#addItem(FoodType, ItemLike, int)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public static void addMeat(ItemLike itemLike) {
        Item item = itemLike.asItem();
        addMeat(itemLike, item.getFoodProperties() != null ? item.getFoodProperties().getNutrition() * FoodType.MEAT.multiplier() : FoodType.MEAT.fallback());
    }

    /**
     * @deprecated use {@link FoodMappingsManager#addItem(FoodType, ItemLike, int)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public static void addMeat(ItemLike itemLike, int food) {
        FoodMappingsManager.INSTANCE.addItem(FoodType.MEAT, itemLike, food);
    }

    /**
     * @deprecated use {@link FoodMappingsManager#addEntity(FoodType, EntityType, int)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public static void addFish(EntityType<?> entity, int food) {
        FoodMappingsManager.INSTANCE.addEntity(FoodType.FISH, entity, food);
    }

    /**
     * @deprecated use {@link FoodMappingsManager#addItem(FoodType, ItemLike)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public static void addFish(Item item) {
        int food = item.getFoodProperties() != null ? item.getFoodProperties().getNutrition() * FoodType.FISH.multiplier() : FoodType.FISH.fallback();
        addFish(item, food);
    }

    /**
     * @deprecated use {@link FoodMappingsManager#addItem(FoodType, ItemLike, int)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public static void addFish(Item item, int food) {
        FoodMappingsManager.INSTANCE.addItem(FoodType.FISH, (ItemLike) item, food);
    }

    /**
     * @deprecated use {@link FoodMappingsManager#addItem(FoodType, ItemLike)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public static void addEgg(Item item) {
        int food = item.getFoodProperties() != null ? item.getFoodProperties().getNutrition() * FoodType.EGG.multiplier() : FoodType.EGG.fallback();
        addEgg(item, food);
    }

    /**
     * @deprecated use {@link FoodMappingsManager#addItem(FoodType, ItemLike, int)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public static void addEgg(Item item, int food) {
        FoodMappingsManager.INSTANCE.addItem(FoodType.EGG, (ItemLike) item, food);
    }

    /**
     * @deprecated use {@link FoodMappingsManager#addBlock(FoodType, Block, int)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public static void addPlant(Block block, int food) {
        FoodMappingsManager.INSTANCE.addBlock(FoodType.PLANT, block, food);
    }

    /**
     * @deprecated use {@link FoodMappingsManager#addItem(FoodType, ItemLike)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public static void addPlant(Item item) {
        int food = item.getFoodProperties() != null ? item.getFoodProperties().getNutrition() * FoodType.PLANT.multiplier() : FoodType.PLANT.fallback();
        addPlant(item, food);
    }

    /**
     * @deprecated use {@link FoodMappingsManager#addItem(FoodType, ItemLike, int)}
     */
    @Deprecated(forRemoval = true, since = "10.0.0.0")
    public static void addPlant(Item item, int food) {
        FoodMappingsManager.INSTANCE.addItem(FoodType.PLANT, (ItemLike) item, food);
    }
}

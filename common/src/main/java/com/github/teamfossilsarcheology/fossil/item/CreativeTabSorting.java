package com.github.teamfossilsarcheology.fossil.item;

import com.github.teamfossilsarcheology.fossil.block.PrehistoricPlantInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.VanillaEntityInfo;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.*;

public final class CreativeTabSorting {
    private static Map<Item, Integer> mobItemOrder;

    public static void sort(CreativeModeTab tab, Collection<ItemStack> stacks) {
        if (ModTabs.FA_MOB_ITEM_TAB.isPresent() && tab == ModTabs.FA_MOB_ITEM_TAB.get()) {
            if (mobItemOrder == null) {
                mobItemOrder = buildMobItemOrder();
            }
            sort(stacks, mobItemOrder);
        }
    }

    private static void sort(Collection<ItemStack> stacks, Map<Item, Integer> order) {
        List<ItemStack> sorted = new ArrayList<>(stacks);
        sorted.sort(Comparator.comparingInt(stack -> order.getOrDefault(stack.getItem(), Integer.MAX_VALUE)));
        stacks.clear();
        stacks.addAll(sorted);
    }

    private static Map<Item, Integer> buildMobItemOrder() {
        Map<Item, Integer> order = new IdentityHashMap<>();
        for (PrehistoricEntityInfo info : PrehistoricEntityInfo.values()) {
            add(order, info.dnaItem, info.eggItem, info.embryoItem, info.birdEggItem, info.cultivatedBirdEggItem);
            add(order, info.skullBoneItem, info.uniqueBoneItem);
            add(order, info.foodItem, info.cookedFoodItem);
            if (info == PrehistoricEntityInfo.ELASMOTHERIUM) {
                add(order, ModItems.ELASMOTHERIUM_FUR.get());
            } else if (info == PrehistoricEntityInfo.MAMMOTH) {
                add(order, ModItems.MAMMOTH_FUR.get());
            }
            add(order, info.bucketItem, info.spawnEggItem);
        }
        for (VanillaEntityInfo info : VanillaEntityInfo.values()) {
            add(order, info.dnaItem, info.eggItem, info.embryoItem, info.cultivatedBirdEggItem);
            if (info == VanillaEntityInfo.BEE) {
                add(order, ModItems.ARTIFICIAL_HONEYCOMB.get());
            }
        }
        add(order, ModItems.FAILURESAURUS_FLESH.get(), ModItems.FAILURESAURUS_SPAWN_EGG.get());
        add(order, ModItems.TAR_SLIME_SPAWN_EGG.get(), ModItems.SENTRY_PIGLIN_SPAWN_EGG.get(), ModItems.ANU_BOSS_SPAWN_EGG.get());
        add(order, ModItems.RAW_CHICKEN_SOUP.get(), ModItems.COOKED_CHICKEN_SOUP.get(), ModItems.COOKED_EGG.get());
        add(order, ModItems.MAGIC_CONCH.get());

        add(order, ModItems.FERN_SEED_FOSSIL.get(), ModItems.FERN_SEED.get());
        add(order, ModItems.CALAMITES_FOSSIL_SAPLING.get(), ModItems.CORDAITES_FOSSIL_SAPLING.get(), ModItems.PALM_FOSSIL_SAPLING.get());
        add(order, ModItems.SIGILLARIA_FOSSIL_SAPLING.get(), ModItems.TEMPSKYA_FOSSIL_SAPLING.get());
        for (PrehistoricPlantInfo info : PrehistoricPlantInfo.plantsWithSeeds()) {
            add(order, info.getFossilizedPlantSeedItem(), info.getPlantSeedItem());
            if (info.berryItem() != null) {
                add(order, info.berryItem().get());
            }
        }
        return order;
    }
    
    private static void add(Map<Item, Integer> map, Item... items) {
        for (Item item : items) {
            if (item != null) {
                map.putIfAbsent(item, map.size());
            }
        }
    }
}

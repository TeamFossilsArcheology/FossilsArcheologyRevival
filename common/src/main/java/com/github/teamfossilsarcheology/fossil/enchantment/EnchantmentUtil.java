package com.github.teamfossilsarcheology.fossil.enchantment;

import com.github.teamfossilsarcheology.fossil.tags.ModBlockTags;
import com.github.teamfossilsarcheology.fossil.tags.ModItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class EnchantmentUtil {
    //not a tag because adding the wrong ones can cause item duplication
    private static final Set<Block> SILK_TOUCH_DROPS_SELF = Set.of(Blocks.BUDDING_AMETHYST, Blocks.CHORUS_PLANT, Blocks.DIRT_PATH, Blocks.FARMLAND);

    private static boolean supportsExtraLevel(Enchantment enchantment) {
        return enchantment.getMaxLevel() > 1 || enchantment == Enchantments.INFINITY_ARROWS || enchantment == Enchantments.MENDING || enchantment == Enchantments.SILK_TOUCH
                || enchantment == Enchantments.FLAMING_ARROWS || enchantment == Enchantments.AQUA_AFFINITY;
    }

    public static boolean hasImprovedMending(ItemStack stack) {
        return EnchantmentHelper.getItemEnchantmentLevel(Enchantments.MENDING, stack) > 1;
    }

    public static boolean hasImprovedFlame(ItemStack stack) {
        return EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FLAMING_ARROWS, stack) > 1;
    }

    public static boolean hasImprovedAquaAffinity(LivingEntity entity) {
        return EnchantmentHelper.getEnchantmentLevel(Enchantments.AQUA_AFFINITY, entity) > 1;
    }

    public static boolean hasImprovedSilkTouch(ItemStack stack) {
        return EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, stack) > 1;
    }

    public static boolean dropsSelfWithImprovedSilkTouch(BlockState state) {
        return SILK_TOUCH_DROPS_SELF.contains(state.getBlock());
    }

    public static boolean isShearedWithImprovedSilkTouch(BlockState state) {
        return state.is(ModBlockTags.SILK_TOUCH_SHEARS);
    }

    public static int increaseMaxLevelForCommand(int maxLevel, Collection<? extends Entity> targets, Enchantment enchantment) {
        if (!supportsExtraLevel(enchantment)) {
            return maxLevel;
        }
        boolean foundItem = false;
        for (Entity entity : targets) {
            if (entity instanceof LivingEntity livingEntity) {
                ItemStack stack = livingEntity.getMainHandItem();
                if (stack.isEmpty()) {
                    continue;
                }
                if (!stack.is(ModItemTags.EXTRA_ENCHANT_LEVELS)) {
                    return maxLevel;
                }
                foundItem = true;
            }
        }
        return foundItem ? maxLevel + 1 : maxLevel;
    }

    public static void increaseMaxLevelForAnvil(Container inputSlots, Map<Enchantment, Integer> map, ItemStack stack) {
        if (stack.is(ModItemTags.EXTRA_ENCHANT_LEVELS)) {
            ItemStack left = inputSlots.getItem(0);
            ItemStack right = inputSlots.getItem(1);
            Map<Enchantment, Integer> leftEnchantments = EnchantmentHelper.getEnchantments(left);
            Map<Enchantment, Integer> rightEnchanments = EnchantmentHelper.getEnchantments(right);
            for (Map.Entry<Enchantment, Integer> entry : map.entrySet()) {
                Enchantment enchantment = entry.getKey();
                int leftLevel = leftEnchantments.getOrDefault(enchantment, 0);
                int rightLevel = rightEnchanments.getOrDefault(enchantment, 0);
                int max = enchantment.getMaxLevel();
                int level = Math.max(leftLevel, rightLevel);
                if (supportsExtraLevel(enchantment) && leftLevel == max && rightLevel == max) {
                    level = max + 1;
                }
                if (level > entry.getValue()) {
                    entry.setValue(level);
                }
            }
        }
    }

    public static void increaseMaxLevelForTable(int level, ItemStack stack, List<EnchantmentInstance> list, Enchantment enchantment) {
        if (enchantment.getMaxLevel() > 1 && stack.is(ModItemTags.EXTRA_ENCHANT_LEVELS)) {
            int i = enchantment.getMaxLevel() + 1;

            if (level >= enchantment.getMinCost(i) && level <= enchantment.getMaxCost(i)) {
                list.add(new EnchantmentInstance(enchantment, i));
            }
        }
    }
}

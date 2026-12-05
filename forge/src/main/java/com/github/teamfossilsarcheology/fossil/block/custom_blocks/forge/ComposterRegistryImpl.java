package com.github.teamfossilsarcheology.fossil.block.custom_blocks.forge;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.ComposterBlock;

/**
 * @see com.github.teamfossilsarcheology.fossil.block.custom_blocks.ComposterRegistry
 */
public class ComposterRegistryImpl {
    public static void add(ItemLike itemLike, float chance) {
        ComposterBlock.COMPOSTABLES.put(itemLike.asItem(), chance);
    }
}

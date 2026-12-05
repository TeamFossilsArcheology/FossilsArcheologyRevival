package com.github.teamfossilsarcheology.fossil.block.custom_blocks.fabric;

import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.minecraft.world.level.ItemLike;

/**
 * @see com.github.teamfossilsarcheology.fossil.block.custom_blocks.ComposterRegistry
 */
public class ComposterRegistryImpl {
    public static void add(ItemLike itemLike, float chance) {
        CompostingChanceRegistry.INSTANCE.add(itemLike, chance);
    }
}

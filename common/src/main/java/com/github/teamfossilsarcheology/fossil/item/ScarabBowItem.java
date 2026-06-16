package com.github.teamfossilsarcheology.fossil.item;

import net.minecraft.world.item.BowItem;

public class ScarabBowItem extends BowItem {

    public ScarabBowItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getEnchantmentValue() {
        return 8;
    }
}

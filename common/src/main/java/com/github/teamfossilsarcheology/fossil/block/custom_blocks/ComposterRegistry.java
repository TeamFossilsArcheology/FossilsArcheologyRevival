package com.github.teamfossilsarcheology.fossil.block.custom_blocks;

import com.github.teamfossilsarcheology.fossil.block.ModBlocks;
import com.github.teamfossilsarcheology.fossil.block.PrehistoricPlantInfo;
import com.github.teamfossilsarcheology.fossil.item.ModItems;
import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.world.level.ItemLike;
import org.apache.commons.lang3.NotImplementedException;

public class ComposterRegistry {

    public static void register() {
        float small = 0.3f;
        float medium = 0.5f;
        float big = 0.65F;
        add(ModBlocks.CALAMITES_LEAVES.get(), small);
        add(ModBlocks.CORDAITES_LEAVES.get(), small);
        add(ModBlocks.MUTANT_TREE_LEAVES.get(), small);
        add(ModBlocks.PALM_LEAVES.get(), small);
        add(ModBlocks.SIGILLARIA_LEAVES.get(), small);
        add(ModBlocks.TEMPSKYA_LEAF.get(), 0.5f);
        add(ModBlocks.CALAMITES_SAPLING.get(), small);
        add(ModBlocks.CORDAITES_SAPLING.get(), small);
        add(ModBlocks.MUTANT_TREE_SAPLING.get(), small);
        add(ModBlocks.PALM_SAPLING.get(), small);
        add(ModBlocks.SIGILLARIA_SAPLING.get(), small);
        add(ModBlocks.TEMPSKYA_SAPLING.get(), small);
        for (PrehistoricPlantInfo value : PrehistoricPlantInfo.values()) {
            if (value.getPlantSeedItem() != null) {
                add(value.getPlantSeedItem(), small);
            }
            if (value.berryItem() != null && value.berryItem().isPresent()) {
                add(value.berryItem().get(), small);
            }
            switch (value.size) {
                case SINGLE, SINGLE_GROWABLE, SINGLE_BERRY -> add(value.getPlantBlock().asItem(), medium);
                case DOUBLE, DOUBLE_GROWABLE, DOUBLE_BERRY, FOUR -> add(value.getPlantBlock().asItem(), big);
            }
            if (value.getPlantBlock() != null) {
                add(value.getPlantBlock().asItem(), medium);
            }
        }
        add(ModItems.FERN_SEED.get(), small);
        add(ModBlocks.FERNS.get(), small);
    }

    @ExpectPlatform
    public static void add(ItemLike itemLike, float chance) {
        throw new NotImplementedException();
    }
}

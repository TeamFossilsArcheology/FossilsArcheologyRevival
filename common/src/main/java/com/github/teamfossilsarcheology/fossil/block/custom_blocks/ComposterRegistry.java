package com.github.teamfossilsarcheology.fossil.block.custom_blocks;

import com.github.teamfossilsarcheology.fossil.block.ModBlocks;
import com.github.teamfossilsarcheology.fossil.block.PrehistoricPlantInfo;
import com.github.teamfossilsarcheology.fossil.item.ModItems;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.world.level.ItemLike;
import org.apache.commons.lang3.NotImplementedException;

public class ComposterRegistry {

    public static void register() {
        float small = 0.3f;
        float medium = 0.5f;
        float big = 0.65F;
        addDelayed(ModBlocks.CALAMITES_LEAVES, small);
        addDelayed(ModBlocks.CORDAITES_LEAVES, small);
        addDelayed(ModBlocks.MUTANT_TREE_LEAVES, small);
        addDelayed(ModBlocks.PALM_LEAVES, small);
        addDelayed(ModBlocks.SIGILLARIA_LEAVES, small);
        addDelayed(ModBlocks.TEMPSKYA_LEAF, 0.5f);
        addDelayed(ModBlocks.CALAMITES_SAPLING, small);
        addDelayed(ModBlocks.CORDAITES_SAPLING, small);
        addDelayed(ModBlocks.MUTANT_TREE_SAPLING, small);
        addDelayed(ModBlocks.PALM_SAPLING, small);
        addDelayed(ModBlocks.SIGILLARIA_SAPLING, small);
        addDelayed(ModBlocks.TEMPSKYA_SAPLING, small);
        for (PrehistoricPlantInfo value : PrehistoricPlantInfo.values()) {
            if (value.getPlantSeedItemSupplier() != null) {
                addDelayed(value.getPlantSeedItemSupplier(), small);
            }
            if (value.berryItem() != null) {
                addDelayed(value.berryItem(), small);
            }
            switch (value.size) {
                case SINGLE, SINGLE_GROWABLE, SINGLE_BERRY -> addDelayed(value.getPlantBlockSupplier(), medium);
                case DOUBLE, DOUBLE_GROWABLE, DOUBLE_BERRY, FOUR -> addDelayed(value.getPlantBlockSupplier(), big);
            }
            if (value.getPlantBlockSupplier() != null) {
                addDelayed(value.getPlantBlockSupplier(), medium);
            }
        }
        addDelayed(ModItems.FERN_SEED, small);
        addDelayed(ModBlocks.FERNS, small);
    }

    private static void addDelayed(RegistrySupplier<? extends ItemLike> supplier, float value) {
        supplier.listen(item -> add(item, value));
    }

    @ExpectPlatform
    public static void add(ItemLike itemLike, float chance) {
        throw new NotImplementedException();
    }
}

package com.github.teamfossilsarcheology.fossil.forge.data.advancements;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import net.minecraft.advancements.Advancement;
import net.minecraft.world.level.block.Blocks;

import java.util.function.Consumer;

import static com.github.teamfossilsarcheology.fossil.item.ModItems.BIO_FOSSIL;

public class FossilAdvancements implements Consumer<Consumer<Advancement>> {
    @Override
    public void accept(Consumer<Advancement> consumer) {
        FossilTab fossilTab = new FossilTab(consumer);
        fossilTab.generate(fossilTab.root(BIO_FOSSIL.get(), FossilMod.location("textures/block/ancient_stone_bricks.png"), Blocks.CRAFTING_TABLE));

        //LifeTab lifeTab = new LifeTab(consumer);
        //var dna = Arrays.stream(PrehistoricEntityInfo.values()).map(PrehistoricEntityInfo::dnaItem).toArray(Item[]::new);
        //lifeTab.generate(lifeTab.root(PrehistoricEntityInfo.TRICERATOPS.dnaItem, FossilMod.location("textures/block/ancient_stone_bricks.png"), dna));
    }
}

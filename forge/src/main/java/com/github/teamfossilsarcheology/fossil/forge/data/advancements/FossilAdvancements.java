package com.github.teamfossilsarcheology.fossil.forge.data.advancements;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.FrameType;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.level.block.Blocks;

import java.util.function.Consumer;

import static com.github.teamfossilsarcheology.fossil.item.ModItems.BIO_FOSSIL;

public class FossilAdvancements implements Consumer<Consumer<Advancement>> {
    @Override
    public void accept(Consumer<Advancement> consumer) {
        Advancement root = Advancement.Builder.advancement().display(BIO_FOSSIL.get(),
                        new TranslatableComponent("advancements.fossil.root.title"),
                        new TranslatableComponent("advancements.fossil.root.description"),
                        FossilMod.location("textures/block/ancient_stone_bricks.png"), FrameType.TASK, true, false, false)
                .addCriterion("requirement", InventoryChangeTrigger.TriggerInstance.hasItems(Blocks.CRAFTING_TABLE))
                .save(consumer, FossilMod.MOD_ID + ":fossil/root");
        new FossilTab(consumer).generate(root);
    }
}

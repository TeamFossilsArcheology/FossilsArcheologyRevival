package com.github.teamfossilsarcheology.fossil.forge.data.advancements;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.google.common.collect.ImmutableSet;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.advancements.*;
import net.minecraft.advancements.critereon.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ItemLike;

import java.util.Arrays;
import java.util.function.Consumer;
import java.util.function.Supplier;

public abstract class AdvancementTab {
    protected final Consumer<Advancement> consumer;
    protected final String folderKey;

    protected AdvancementTab(Consumer<Advancement> consumer, String folderName) {
        this.consumer = consumer;
        this.folderKey = FossilMod.MOD_ID + ":" + folderName + "/";
    }

    public abstract void generate(Advancement root);

    protected Advancement save(Advancement.Builder builder, String key) {
        return builder.save(consumer, folderKey + key);
    }

    protected Advancement other(Advancement parent, RegistrySupplier<? extends ItemLike> item, String key, CriterionTriggerInstance trigger) {
        return other(parent, item.get(), key, trigger);
    }

    protected Advancement other(Advancement parent, ItemLike item, String key, CriterionTriggerInstance trigger) {
        return save(builder(item, parent, key).addCriterion("requirement", trigger), key);
    }

    protected Advancement.Builder builder(ItemLike item, Advancement parent, String key) {
        return Advancement.Builder.advancement().display(item, title(key), description(key), null, FrameType.TASK, true, true, false).parent(parent);
    }

    protected Advancement itemWithEnchantment(Advancement parent, Item item, String key, Enchantment enchantment, int level) {
        ItemStack itemStack = new ItemStack(item.asItem());
        itemStack.enchant(enchantment, level);

        EnchantmentPredicate[] enchantments = new EnchantmentPredicate[]{new EnchantmentPredicate(enchantment, MinMaxBounds.Ints.exactly(level))};
        ItemPredicate hasItem = new ItemPredicate(null, ImmutableSet.of(item), MinMaxBounds.Ints.ANY, MinMaxBounds.Ints.ANY, enchantments, EnchantmentPredicate.NONE, null, NbtPredicate.ANY);

        Advancement.Builder builder = Advancement.Builder.advancement().display(new DisplayInfo(itemStack, title(key), description(key), null, FrameType.CHALLENGE, true, true, false))
                .parent(parent)
                .addCriterion(item.asItem().getRegistryName().getPath(), InventoryChangeTrigger.TriggerInstance.hasItems(hasItem));
        return save(builder, key);
    }

    protected Advancement simple(Advancement parent, String key, ItemLike... items) {
        Advancement.Builder builder = builder(items[0], parent, key).requirements(RequirementsStrategy.OR);
        for (ItemLike item : items) {
            builder.addCriterion(item.asItem().getRegistryName().getPath(), InventoryChangeTrigger.TriggerInstance.hasItems(item));
        }
        return save(builder, key);
    }

    @SafeVarargs
    protected final Advancement simple(Advancement parent, String key, RegistrySupplier<? extends ItemLike>... items) {
        return simple(parent, key, Arrays.stream(items).map(Supplier::get).toArray(ItemLike[]::new));
    }

    @SafeVarargs
    protected final Advancement simple(Advancement parent, RegistrySupplier<? extends ItemLike>... items) {
        return simple(parent, items[0].get().asItem().getRegistryName().getPath(), Arrays.stream(items).map(Supplier::get).toArray(ItemLike[]::new));
    }

    protected Advancement tag(ItemLike item, TagKey<Item> tag, Advancement parent, String key) {
        return other(parent, item, key, InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(tag).build()));
    }

    protected Advancement tag(ItemLike item, TagKey<Item> tag, Advancement parent) {
        String key = tag.location().getPath();
        return tag(item, tag, parent, key);
    }

    protected Component title(String key) {
        return new TranslatableComponent(String.format("advancements.%s.%s.title", FossilMod.MOD_ID, key));
    }

    protected Component description(String key) {
        return new TranslatableComponent(String.format("advancements.%s.%s.description", FossilMod.MOD_ID, key));
    }
}

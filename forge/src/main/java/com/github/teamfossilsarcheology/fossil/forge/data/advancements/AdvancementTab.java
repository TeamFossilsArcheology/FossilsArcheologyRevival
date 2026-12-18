package com.github.teamfossilsarcheology.fossil.forge.data.advancements;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.google.common.collect.ImmutableSet;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.advancements.*;
import net.minecraft.advancements.critereon.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;
import java.util.function.Function;

public abstract class AdvancementTab {
    protected static final String REQUIREMENT = "requirement";
    protected final Consumer<Advancement> consumer;
    protected final String folderKey;
    protected final String folderName;

    protected AdvancementTab(Consumer<Advancement> consumer, String folderName) {
        this.consumer = consumer;
        this.folderName = folderName;
        this.folderKey = FossilMod.MOD_ID + ":" + folderName + "/";
    }

    public abstract void generate(Advancement root);

    public Advancement root(Item icon, ResourceLocation background, ItemLike... trigger) {
        return Advancement.Builder.advancement().display(icon, title("root"), description("root"), background, FrameType.TASK, true, false, false)
                .addCriterion(REQUIREMENT, InventoryChangeTrigger.TriggerInstance.hasItems(trigger))
                .save(consumer, folderKey + "root");
    }

    protected Node builder(Advancement parent, String key) {
        return new Node(key, parent);
    }

    @SafeVarargs
    protected final Advancement anyItem(Advancement parent, RegistrySupplier<? extends ItemLike>... items) {
        return anyItem(parent, itemName(items[0].get()), items);
    }

    @SafeVarargs
    protected final Advancement anyItem(Advancement parent, String key, RegistrySupplier<? extends ItemLike>... items) {
        return builder(parent, key).any().hasItems(items).save();
    }

    @SafeVarargs
    protected final Advancement allItems(Advancement parent, String key, RegistrySupplier<? extends ItemLike>... items) {
        return builder(parent, key).hasItems(items).save();
    }

    protected Advancement tag(Advancement parent, TagKey<Item> tag, ItemLike icon) {
        return tag(parent, tag.location().getPath(), tag, icon);
    }

    protected Advancement tag(Advancement parent, String key, TagKey<Item> tag, ItemLike icon) {
        return trigger(parent, key, icon, InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(tag).build()));
    }

    protected Advancement trigger(Advancement parent, String key, ItemLike icon, CriterionTriggerInstance trigger) {
        return builder(parent, key).icon(icon).criterion(REQUIREMENT, trigger).save();
    }

    protected Advancement trigger(Advancement parent, String key, ItemLike icon, FrameType frame, CriterionTriggerInstance trigger) {
        Node node = builder(parent, key).icon(icon);
        if (frame == FrameType.GOAL) {
            node.goal();
        } else if (frame == FrameType.CHALLENGE) {
            node.challenge();
        }
        return node.criterion(REQUIREMENT, trigger).save();
    }

    protected Advancement trigger(Advancement parent, String key, RegistrySupplier<? extends ItemLike> icon, CriterionTriggerInstance trigger) {
        return trigger(parent, key, icon.get(), trigger);
    }

    protected Advancement trigger(Advancement parent, String key, RegistrySupplier<? extends ItemLike> icon, FrameType frame, CriterionTriggerInstance trigger) {
        return trigger(parent, key, icon.get(), frame, trigger);
    }

    protected Advancement kill(Advancement parent, String key, RegistrySupplier<? extends ItemLike> icon, EntityType<?> type) {
        return trigger(parent, key, icon, KilledTrigger.TriggerInstance.playerKilledEntity(entity(type)));
    }

    protected Advancement itemWithEnchantment(Advancement parent, String key, ItemLike item, Enchantment enchantment, int level) {
        ItemStack icon = new ItemStack(item);
        icon.enchant(enchantment, level);
        EnchantmentPredicate[] enchantments = {new EnchantmentPredicate(enchantment, MinMaxBounds.Ints.exactly(level))};
        ItemPredicate predicate = new ItemPredicate(null, ImmutableSet.of(item.asItem()), MinMaxBounds.Ints.ANY, MinMaxBounds.Ints.ANY,
                enchantments, EnchantmentPredicate.NONE, null, NbtPredicate.ANY);
        return builder(parent, key).icon(icon).goal()
                .criterion(itemName(item), InventoryChangeTrigger.TriggerInstance.hasItems(predicate)).save();
    }

    protected static EntityPredicate.Builder entity(EntityType<?> type) {
        return EntityPredicate.Builder.entity().of(type);
    }

    protected static String itemName(ItemLike item) {
        return item.asItem().getRegistryName().getPath();
    }

    protected static String blockName(Block block) {
        return block.getRegistryName().getPath();
    }

    protected Component title(String key) {
        return new TranslatableComponent(String.format("advancements.%s.%s.%s.title", FossilMod.MOD_ID, folderName, key));
    }

    protected Component description(String key) {
        return new TranslatableComponent(String.format("advancements.%s.%s.%s.description", FossilMod.MOD_ID, folderName, key));
    }

    protected static NbtPredicate professionPredicate(RegistrySupplier<VillagerProfession> profession) {
        CompoundTag villagerData = new CompoundTag();
        villagerData.putString("profession", profession.getId().toString());
        CompoundTag tag = new CompoundTag();
        tag.put("VillagerData", villagerData);
        return new NbtPredicate(tag);
    }

    protected final class Node {
        private final Advancement.Builder builder = Advancement.Builder.advancement();
        private final String key;
        private ItemStack icon = ItemStack.EMPTY;
        private FrameType frame = FrameType.TASK;
        private boolean hidden;

        private Node(String key, Advancement parent) {
            this.key = key;
            builder.parent(parent);
        }

        public Node icon(ItemLike item) {
            return icon(new ItemStack(item));
        }

        public Node icon(RegistrySupplier<? extends ItemLike> item) {
            return icon(item.get());
        }

        public Node icon(ItemStack stack) {
            icon = stack;
            return this;
        }

        public Node challenge() {
            frame = FrameType.CHALLENGE;
            return this;
        }

        public Node goal() {
            frame = FrameType.GOAL;
            return this;
        }

        public Node hidden() {
            hidden = true;
            return this;
        }

        public Node experience(int amount) {
            builder.rewards(AdvancementRewards.Builder.experience(amount));
            return this;
        }

        public Node any() {
            builder.requirements(RequirementsStrategy.OR);
            return this;
        }

        public Node criterion(String name, CriterionTriggerInstance trigger) {
            builder.addCriterion(name, trigger);
            return this;
        }

        public <T> Node criteria(Iterable<T> values, Function<T, String> name, Function<T, CriterionTriggerInstance> trigger) {
            for (T value : values) {
                criterion(name.apply(value), trigger.apply(value));
            }
            return this;
        }

        public Node hasItems(ItemLike... items) {
            for (ItemLike item : items) {
                if (icon.isEmpty()) {
                    icon(item);
                }
                criterion(itemName(item), InventoryChangeTrigger.TriggerInstance.hasItems(item));
            }
            return this;
        }

        @SafeVarargs
        public final Node hasItems(RegistrySupplier<? extends ItemLike>... items) {
            for (RegistrySupplier<? extends ItemLike> item : items) {
                hasItems(item.get());
            }
            return this;
        }

        public Node placed(Iterable<RegistrySupplier<? extends Block>> blocks) {
            for (RegistrySupplier<? extends Block> block : blocks) {
                criterion(blockName(block.get()), PlacedBlockTrigger.TriggerInstance.placedBlock(block.get()));
            }
            return this;
        }

        public Advancement save() {
            if (icon.isEmpty()) {
                throw new IllegalStateException("no icon");
            }
            builder.display(new DisplayInfo(icon, title(key), description(key), null, frame, true, true, hidden));
            return builder.save(consumer, folderKey + key);
        }
    }
}

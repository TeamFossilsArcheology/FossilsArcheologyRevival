package com.github.teamfossilsarcheology.fossil.forge.data.loot;

import com.github.teamfossilsarcheology.fossil.entity.ModEntities;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricMobType;
import com.github.teamfossilsarcheology.fossil.item.ModItems;
import com.github.teamfossilsarcheology.fossil.loot.CustomizeToDinoFunction;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.LootingEnchantFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SmeltItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class ModEntityLootTables extends EntityLootSubProvider {
    public ModEntityLootTables() {
        super(FeatureFlags.REGISTRY.allFlags());
    }

    @Override
    public void generate() {
        for (PrehistoricEntityInfo info : PrehistoricEntityInfo.values()) {
            if (info.hasBones() && info.skullBoneItem != null) {
                add(info.entityType(), defaultLoot(info));
            } else if (info.uniqueBoneItem != null) {
                var meat = LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(info.foodItem)
                        .apply(CustomizeToDinoFunction.apply(LootContext.EntityTarget.THIS))
                        .apply(LootingEnchantFunction.lootingMultiplier(UniformGenerator.between(0, 1))));
                var bone = LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(Items.BONE)
                        .apply(CustomizeToDinoFunction.apply(LootContext.EntityTarget.THIS))
                        .apply(LootingEnchantFunction.lootingMultiplier(UniformGenerator.between(0, 1))));
                var unique = LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(info.uniqueBoneItem));
                add(info.entityType(), LootTable.lootTable().withPool(meat).withPool(unique).withPool(bone));
            } else if (info.mobType == PrehistoricMobType.FISH) {
                var meat = LootItem.lootTableItem(info.foodItem)
                        .apply(CustomizeToDinoFunction.apply(LootContext.EntityTarget.THIS))
                        .apply(SmeltItemFunction.smelted().when(LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, ENTITY_ON_FIRE)));
                add(info.entityType(), LootTable.lootTable().withPool(
                        LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(meat)));
            } else if (info.foodItem != null) {
                var meat = LootItem.lootTableItem(info.foodItem)
                        .apply(CustomizeToDinoFunction.apply(LootContext.EntityTarget.THIS))
                        .apply(LootingEnchantFunction.lootingMultiplier(UniformGenerator.between(0, 1)));
                add(info.entityType(), LootTable.lootTable().withPool(
                        LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(meat)));
            }
        }
        var wool = uniformLoot(Items.BROWN_WOOL, 6, 8);
        add(ModEntities.MAMMOTH.get(), defaultLoot(PrehistoricEntityInfo.MAMMOTH).withPool(wool));
        var shell = LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(PrehistoricEntityInfo.NAUTILUS.foodItem).setWeight(95))
                .add(LootItem.lootTableItem(ModItems.MAGIC_CONCH.get()).setWeight(5));
        add(ModEntities.NAUTILUS.get(), LootTable.lootTable().withPool(shell));
        add(ModEntities.FAILURESAURUS.get(), LootTable.lootTable().withPool(
                LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(ModItems.FAILURESAURUS_FLESH.get()))));

        add(ModEntities.TAR_SLIME.get(), LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(ModItems.TAR_DROP.get()))
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(0, 2)))
                .apply(LootingEnchantFunction.lootingMultiplier(UniformGenerator.between(0, 1)))));

        add(ModEntities.ANUBITE.get(), LootTable.lootTable());
        add(ModEntities.ANU_BOSS.get(), LootTable.lootTable());
        add(ModEntities.ANU_DEAD.get(), LootTable.lootTable());
        add(ModEntities.SENTRY_PIGLIN.get(), LootTable.lootTable());
        add(ModEntities.FRIENDLY_PIGLIN.get(), LootTable.lootTable());
        add(ModEntities.DINOSAUR_EGG.get(), LootTable.lootTable());
    }

    private LootTable.Builder defaultLoot(PrehistoricEntityInfo info) {
        var meat = LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(info.foodItem)
                .apply(CustomizeToDinoFunction.apply(LootContext.EntityTarget.THIS))
                .apply(LootingEnchantFunction.lootingMultiplier(UniformGenerator.between(0, 1))));
        var bone = LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(Items.BONE)
                .apply(CustomizeToDinoFunction.apply(LootContext.EntityTarget.THIS))
                .apply(LootingEnchantFunction.lootingMultiplier(UniformGenerator.between(0, 1))));
        var skull = LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(info.skullBoneItem));
        var unique = LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(info.uniqueBoneItem));
        return LootTable.lootTable().withPool(meat).withPool(skull).withPool(unique).withPool(bone);
    }

    private LootPool.Builder uniformLoot(Item item, int min, int max) {
        return LootPool.lootPool().setRolls(ConstantValue.exactly(1)).
                add(LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max))));
    }

    @Override
    protected @NotNull Stream<EntityType<?>> getKnownEntityTypes() {
        return StreamSupport.stream(ModEntities.ENTITIES.spliterator(), false).map(Supplier::get);
    }
}

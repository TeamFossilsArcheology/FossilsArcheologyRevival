package com.github.teamfossilsarcheology.fossil.forge.data.loot;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.tags.ModItemTags;
import com.google.common.collect.Maps;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.*;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static com.github.teamfossilsarcheology.fossil.block.ModBlocks.SKULL_BLOCK;
import static com.github.teamfossilsarcheology.fossil.item.ModItems.*;

public class ModGenericLootTables implements Consumer<BiConsumer<ResourceLocation, LootTable.Builder>> {
    private final Map<ResourceLocation, LootTable.Builder> map = Maps.newHashMap();
    private int scarab;
    private int broken;
    private int skullBlock;
    private int mobFossil;
    private Item mobFossilItem;
    private int plantFossil;
    private int relic;
    private int bone;

    protected void addTables() {
        //All adds up to ~1095
        var defaultList = scarab(1).broken(5).skullBlock(34).mobFossil(BIO_FOSSIL, 275).plant(110).relic(200).bone(440)
                .group(15, 15);
        var archList1 = scarab(6).broken(9).skullBlock(64).mobFossil(BIO_FOSSIL, 225).plant(92).relic(475).bone(200)
                .group(12, 12);//1095
        var archList2 = scarab(11).broken(11).skullBlock(110).mobFossil(BIO_FOSSIL, 138).plant(50).relic(715).bone(36).
                group(12, 12);//1095
        var archList3 = scarab(16).broken(16).skullBlock(144).mobFossil(BIO_FOSSIL, 50).plant(25).relic(820).bone(0).
                group(12, 12);//1095
        var archList4 = scarab(24).broken(32).skullBlock(180).mobFossil(BIO_FOSSIL, 50).plant(25).relic(744).bone(0).
                group(12, 12);//1111

        var paleList1 = scarab(1).broken(5).skullBlock(55).mobFossil(BIO_FOSSIL, 375).plant(145).relic(20).bone(440)
                .group(15, 15);//1071
        var paleList2 = scarab(1).broken(5).skullBlock(30).mobFossil(BIO_FOSSIL, 470).plant(175).relic(0).bone(326)
                .group(30, 30);//1067
        var paleList3 = scarab(1).broken(5).skullBlock(36).mobFossil(BIO_FOSSIL, 510).plant(205).relic(0).bone(210)
                .group(40, 40);//1047
        var paleList4 = scarab(1).broken(5).skullBlock(36).mobFossil(BIO_FOSSIL, 510).plant(205).relic(0).bone(130)
                .group(80, 80);//1052

        map.put(FossilMod.location("regular_fossil"), basic(defaultList));
        map.put(FossilMod.location("regular_fossil_arch_1"), basic(archList1));
        map.put(FossilMod.location("regular_fossil_arch_2"), basic(archList2));
        map.put(FossilMod.location("regular_fossil_arch_3"), basic(archList3));
        map.put(FossilMod.location("regular_fossil_arch_4"), basic(archList4));
        map.put(FossilMod.location("regular_fossil_paleo_1"), basic(paleList1));
        map.put(FossilMod.location("regular_fossil_paleo_2"), basic(paleList2));
        map.put(FossilMod.location("regular_fossil_paleo_3"), basic(paleList3));
        map.put(FossilMod.location("regular_fossil_paleo_4"), basic(paleList4));

        defaultList = scarab(1).broken(5).skullBlock(34).mobFossil(SHALE_FOSSIL, 300).plant(85).relic(200).bone(440)
                .group();
        archList1 = scarab(6).broken(9).skullBlock(64).mobFossil(SHALE_FOSSIL, 255).plant(55).relic(475).bone(200)
                .group();
        archList2 = scarab(11).broken(11).skullBlock(80).mobFossil(SHALE_FOSSIL, 192).plant(20).relic(715).bone(36).
                group();
        archList3 = scarab(16).broken(13).skullBlock(110).mobFossil(SHALE_FOSSIL, 120).plant(0).relic(820).bone(0).
                group();
        archList4 = scarab(24).broken(26).skullBlock(138).mobFossil(SHALE_FOSSIL, 120).plant(0).relic(758).bone(0).
                group();

        paleList1 = scarab(1).broken(5).skullBlock(55).mobFossil(SHALE_FOSSIL, 405).plant(115).relic(20).bone(440)
                .group();
        paleList2 = scarab(1).broken(5).skullBlock(30).mobFossil(SHALE_FOSSIL, 480).plant(175).relic(0).bone(326)
                .group();
        paleList3 = scarab(1).broken(5).skullBlock(36).mobFossil(SHALE_FOSSIL, 540).plant(200).relic(0).bone(210)
                .group();
        paleList4 = scarab(1).broken(5).skullBlock(36).mobFossil(SHALE_FOSSIL, 595).plant(230).relic(0).bone(125)
                .group();
        map.put(FossilMod.location("deep_fossil"), basic(defaultList));
        map.put(FossilMod.location("deep_fossil_arch_1"), basic(archList1));
        map.put(FossilMod.location("deep_fossil_arch_2"), basic(archList2));
        map.put(FossilMod.location("deep_fossil_arch_3"), basic(archList3));
        map.put(FossilMod.location("deep_fossil_arch_4"), basic(archList4));
        map.put(FossilMod.location("deep_fossil_paleo_1"), basic(paleList1));
        map.put(FossilMod.location("deep_fossil_paleo_2"), basic(paleList2));
        map.put(FossilMod.location("deep_fossil_paleo_3"), basic(paleList3));
        map.put(FossilMod.location("deep_fossil_paleo_4"), basic(paleList4));
    }

    @Override
    public void accept(BiConsumer<ResourceLocation, LootTable.Builder> biConsumer) {
        addTables();
        for (Map.Entry<ResourceLocation, LootTable.Builder> entry : map.entrySet()) {
            biConsumer.accept(entry.getKey(), entry.getValue());
        }
    }

    private LootTable.Builder basic(LootPoolEntryContainer.Builder<?> builder) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(builder));

    }

    private ModGenericLootTables scarab(int weight) {
        scarab = weight;
        return this;
    }

    private ModGenericLootTables broken(int weight) {
        broken = weight;
        return this;
    }

    private ModGenericLootTables skullBlock(int weight) {
        skullBlock = weight;
        return this;
    }

    private ModGenericLootTables relic(int weight) {
        relic = weight;
        return this;
    }

    private ModGenericLootTables mobFossil(RegistrySupplier<Item> fossil, int weight) {
        mobFossilItem = fossil.get();
        mobFossil = weight;
        return this;
    }

    private ModGenericLootTables plant(int weight) {
        plantFossil = weight;
        return this;
    }

    private ModGenericLootTables bone(int weight) {
        bone = weight;
        return this;
    }

    private EntryGroup.Builder group(int... weights) {
        EntryGroup.Builder builder = EntryGroup.list(lootItem(SCARAB_GEM.get(), scarab), lootItem(BROKEN_SWORD.get(), broken),
                lootItem(BROKEN_HELMET.get(), broken), lootItem(SKULL_BLOCK.get(), skullBlock),
                lootItem(mobFossilItem, mobFossil), lootItem(RELIC_SCRAP.get(), relic),
                lootItem(Items.BONE, bone), lootItem(PlANT_FOSSIL.get(), plantFossil));
        if (weights.length == 2) {
            builder.append(DynamicLoot.dynamicEntry(ModItemTags.SKULL_BONES.location()).setWeight(weights[0]));
            builder.append(DynamicLoot.dynamicEntry(ModItemTags.UNIQUE_BONES.location()).setWeight(weights[1]));
        }
        return builder;
    }

    private LootPoolSingletonContainer.Builder<?> lootItem(ItemLike item, int weight) {
        return LootItem.lootTableItem(item).setWeight(weight);
    }
}

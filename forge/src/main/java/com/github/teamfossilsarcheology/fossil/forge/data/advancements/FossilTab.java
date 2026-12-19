package com.github.teamfossilsarcheology.fossil.forge.data.advancements;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.advancements.*;
import com.github.teamfossilsarcheology.fossil.block.PrehistoricPlantInfo;
import com.github.teamfossilsarcheology.fossil.entity.ModEntities;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.VanillaEntityInfo;
import com.github.teamfossilsarcheology.fossil.forge.data.providers.ModItemProvider;
import com.github.teamfossilsarcheology.fossil.tags.ModItemTags;
import com.github.teamfossilsarcheology.fossil.villager.ModVillagers;
import com.github.teamfossilsarcheology.fossil.world.dimension.ModDimensions;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.FrameType;
import net.minecraft.advancements.critereon.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static com.github.teamfossilsarcheology.fossil.block.ModBlocks.*;
import static com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo.*;
import static com.github.teamfossilsarcheology.fossil.item.ModItems.*;

public class FossilTab extends AdvancementTab {
    public FossilTab(Consumer<Advancement> consumer) {
        super(consumer, "fossil");
    }

    @Override
    public void generate(Advancement root) {
        fossilPath(root);
        tarPath(root);
        workbenchPath(root);
        //TODO: Set items on the new ones
        Advancement sifter = anyItem(root, SIFTER);

        //Trade with any F&A villager
        Advancement trader = builder(root, "trade").icon(Items.EMERALD).any().criteria(List.of(ModVillagers.ARCHEOLOGIST, ModVillagers.PALEONTOLOGIST),
                        profession -> profession.getId().getPath(),
                        profession -> new TradeTrigger.TriggerInstance(EntityPredicate.Composite.ANY,
                                EntityPredicate.Composite.wrap(EntityPredicate.Builder.entity().nbt(professionPredicate(profession)).build()), ItemPredicate.ANY))
                .save();
    }

    private void fossilPath(Advancement parent) {
        Advancement breakFossil = anyItem(parent, "break_fossil", RELIC_SCRAP, BIO_FOSSIL, PlANT_FOSSIL, SHALE_FOSSIL, SKULL_BLOCK);
        analyzerPath(breakFossil);
        anuPath(breakFossil);
        scarabPath(breakFossil);
    }

    private void analyzerPath(Advancement parent) {
        Advancement analyzer = anyItem(parent, ANALYZER);
        plantPath(analyzer);
        dnaPath(analyzer);
        Advancement frozenMeat = anyItem(analyzer, FROZEN_MEAT);
        Advancement stoneTablet = anyItem(analyzer, STONE_TABLET);
    }

    private void dnaPath(Advancement parent) {
        Advancement dna = tag(parent, ModItemTags.DNA, TRICERATOPS.dnaItem);
        Advancement cultureVat = anyItem(dna, CULTURE_VAT);

        Advancement failuresaurus = builder(cultureVat, "failuresaurus").icon(FAILURESAURUS_FLESH).hidden()
                .criterion(REQUIREMENT, PlayerHurtEntityTrigger.TriggerInstance.playerHurtEntity(entity(ModEntities.FAILURESAURUS.get()).build()))
                .save();

        Advancement embryo = tag(cultureVat, ModItemTags.EMBRYOS, MAMMOTH.embryoItem);
        Advancement dinoEgg = tag(cultureVat, "dino_eggs", ModItemTags.ALL_EGGS, TRICERATOPS.eggItem);
        //TODO: Remove these 3
        Advancement dinopedia = anyItem(dinoEgg, DINOPEDIA);

        List<PrehistoricEntityInfo> hatchable = Arrays.stream(PrehistoricEntityInfo.values()).filter(info -> info.eggItem != null || info.cultivatedBirdEggItem != null).toList();
        Advancement allEggs = builder(dinoEgg, "all_eggs").icon(customModelData(PrehistoricEntityInfo.TYRANNOSAURUS.eggItem)).challenge().experience(1000)
                .criteria(hatchable, info -> ForgeRegistries.ENTITY_TYPES.getKey(info.entityType()).toString(), info -> IncubateEggTrigger.TriggerInstance.incubateEgg(info.entityType()))
                .save();

        List<Item> embryos = Stream.concat(Arrays.stream(PrehistoricEntityInfo.values()).map(info -> info.embryoItem),
                Arrays.stream(VanillaEntityInfo.values()).map(info -> info.embryoItem)).filter(Objects::nonNull).toList();
        //TODO: Custom golden embryo texture
        Advancement allEmbryos = builder(embryo, "all_embryos").icon(SMILODON.embryoItem).challenge().experience(500)
                .criteria(embryos, item -> ForgeRegistries.ITEMS.getKey(item).toString(), ImplantEmbryoTrigger.TriggerInstance::implantEmbryo)
                .save();
    }

    private static ItemStack customModelData(Item base) {
        ItemStack icon = new ItemStack(base);
        icon.getOrCreateTag().putInt("CustomModelData", ModItemProvider.ADVANCEMENT_ICON_MODEL_DATA);
        return icon;
    }

    private void plantPath(Advancement parent) {
        Advancement fossilSeed = tag(parent, ModItemTags.FOSSIL_SEEDS, FERN_SEED_FOSSIL.get());
        Advancement restoredSeed = tag(fossilSeed, ModItemTags.RESTORED_SEEDS, FERN_SEED.get());

        List<ItemLike> plants = Stream.<ItemLike>concat(
                Stream.concat(Stream.of(FERN_SEED.get()), PrehistoricPlantInfo.plantsWithSeeds().stream().map(PrehistoricPlantInfo::getPlantSeedItem)),
                Stream.of(CALAMITES_SAPLING, CORDAITES_SAPLING, PALM_SAPLING, SIGILLARIA_SAPLING, TEMPSKYA_SAPLING).map(RegistrySupplier::get)).toList();
        Advancement placePlant = builder(restoredSeed, "place_plant").icon(PALM_SAPLING).any().placed(plants).save();
        //TODO: Maybe also a golden texture?
        Advancement allPlants = builder(restoredSeed, "place_plant_all").challenge().experience(500).icon(PrehistoricPlantInfo.FLORISSANTIA.getPlantBlock()).placed(plants).save();
        Advancement allLogs = allItems(placePlant, "logs_all", CALAMITES_LOG, CORDAITES_LOG, PALM_LOG, SIGILLARIA_LOG, TEMPSKYA_LOG);
    }

    private void anuPath(Advancement parent) {
        Advancement figurine = tag(parent, ModItemTags.FIGURINES, STEVE_FIGURINE_DESTROYED.get());
        Advancement anuLair = trigger(figurine, "anu_lair", ANU_STATUE, ChangeDimensionTrigger.TriggerInstance.changedDimensionTo(ModDimensions.ANU_LAIR));
        Advancement anubite = kill(anuLair, "anubite", ANUBITE_STATUE, ModEntities.ANUBITE.get());
        Advancement sarcophagus = trigger(anuLair, "sarcophagus", SARCOPHAGUS, OpenSarcophagusTrigger.TriggerInstance.useScarab());
        Advancement killAnu = trigger(sarcophagus, "kill_anu", ANCIENT_KEY, FrameType.GOAL, KilledTrigger.TriggerInstance.playerKilledEntity(entity(ModEntities.ANU_BOSS.get())));
        Advancement ancientChest = trigger(killAnu, "ancient_clock", ANCIENT_CHEST,
                ItemInteractWithBlockTrigger.TriggerInstance.itemUsedOnBlock(
                        LocationPredicate.Builder.location().setBlock(BlockPredicate.Builder.block().of(ANCIENT_CHEST.get()).build()),
                        ItemPredicate.Builder.item().of(ANCIENT_KEY.get())));
    }

    private void scarabPath(Advancement parent) {
        Advancement scarabGem = anyItem(parent, SCARAB_GEM);
        Advancement scarabTame = trigger(scarabGem, "scarab_tame", AQUATIC_SCARAB_GEM, FrameType.GOAL, ScarabTameTrigger.TriggerInstance.useScarab());

        List<PrehistoricEntityInfo> apexes = Arrays.stream(PrehistoricEntityInfo.values())
                .filter(info -> info.data() != null && info.data().ai().taming().isApex()).toList();
        //TODO: Custom scarab texture
        Advancement allApex = builder(scarabTame, "scarab_tame_all").icon(customModelData(SCARAB_GEM.get())).challenge().experience(500)
                .criteria(apexes, info -> info.resourceName, info -> TameAnimalTrigger.TriggerInstance.tamedAnimal(entity(info.entityType()).build()))
                .save();

        Advancement scarabBow = anyItem(scarabGem, SCARAB_BOW);
        Advancement scarabBowMax = itemWithEnchantment(scarabBow, "scarab_bow_max", SCARAB_BOW.get(), Enchantments.POWER_ARROWS, Enchantments.POWER_ARROWS.getMaxLevel() + 1);
        //TODO: Custom texture. Maybe a rex skull?
        Advancement scarabBowApex = trigger(scarabBow, "scarab_bow_apex", SCARAB_BOW, FrameType.GOAL, ScarabBowTrigger.TriggerInstance.scarabBowDefeated());
    }

    private void tarPath(Advancement parent) {
        Advancement tarDrop = builder(parent, itemName(TAR_DROP.get())).icon(TAR_BUCKET).hasItems(TAR_DROP).save();
        Advancement tarFossil = anyItem(tarDrop, TAR_FOSSIL);
        Advancement killTarSlime = kill(tarDrop, "tar_slime", TAR_DROP, ModEntities.TAR_SLIME.get());
    }

    private void workbenchPath(Advancement parent) {
        Advancement brokenSword = anyItem(parent, BROKEN_SWORD, BROKEN_HELMET);
        Advancement worktable = anyItem(brokenSword, WORKTABLE);
        Advancement restoreVase = anyItem(worktable, "restore_vase", AMPHORA_VASE_RESTORED, KYLIX_VASE_RESTORED, VOLUTE_VASE_RESTORED);
        Advancement allRestore = builder(restoreVase, "restore_all").challenge().hasItems(ANU_FIGURINE_PRISTINE, AMPHORA_VASE_RESTORED, KYLIX_VASE_RESTORED,
                        VOLUTE_VASE_RESTORED, ENDERMAN_FIGURINE_PRISTINE, PIGLIN_FIGURINE_PRISTINE, SKELETON_FIGURINE_PRISTINE, STEVE_FIGURINE_PRISTINE, ZOMBIE_FIGURINE_PRISTINE)
                .save();

        Advancement ancientSword = anyItem(worktable, ANCIENT_SWORD, ANCIENT_HELMET);
        Advancement friendlyPiglin = trigger(ancientSword, "tamed_piglin", ANCIENT_HELMET, FriendlyPiglinTrigger.TriggerInstance.tamed());
        Advancement friendlyPiglinBuffed = trigger(friendlyPiglin, "buffed_piglin", SCARAB_HELMET, FrameType.GOAL, FriendlyPiglinTrigger.TriggerInstance.buffed());
    }

    @Override
    protected Component title(String key) {
        //Don't want to break every single translation on crowdin rn
        return Component.translatable(String.format("advancements.%s.%s.title", FossilMod.MOD_ID, key));
    }

    @Override
    protected Component description(String key) {
        return Component.translatable(String.format("advancements.%s.%s.description", FossilMod.MOD_ID, key));
    }
}

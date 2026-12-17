package com.github.teamfossilsarcheology.fossil.forge.data.advancements;

import com.github.teamfossilsarcheology.fossil.advancements.*;
import com.github.teamfossilsarcheology.fossil.entity.ModEntities;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.VanillaEntityInfo;
import com.github.teamfossilsarcheology.fossil.tags.ModItemTags;
import com.github.teamfossilsarcheology.fossil.world.dimension.ModDimensions;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.FrameType;
import net.minecraft.advancements.critereon.ChangeDimensionTrigger;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.KilledTrigger;
import net.minecraft.advancements.critereon.PlayerHurtEntityTrigger;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.function.Consumer;

import static com.github.teamfossilsarcheology.fossil.block.ModBlocks.*;
import static com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo.*;
import static com.github.teamfossilsarcheology.fossil.item.ModItems.*;

public class FossilTab extends AdvancementTab {
    public FossilTab(Consumer<Advancement> consumer) {
        super(consumer, "fossil");
    }

    @Override
    public void generate(Advancement root) {
        Advancement breakFossil = simple(root, "break_fossil", RELIC_SCRAP, BIO_FOSSIL, PlANT_FOSSIL, SHALE_FOSSIL, SKULL_BLOCK);
        analyzerPath(breakFossil);
        anuPath(breakFossil);
        scarabPath(breakFossil);
        tarPath(breakFossil);
        workbenchPath(root);
        Advancement frozenMeat = simple(breakFossil, FROZEN_MEAT);
    }

    private void analyzerPath(Advancement parent) {
        Advancement analyzer = simple(parent, ANALYZER);
        plantPath(analyzer);
        dnaPath(analyzer);
        Advancement stoneTablet = simple(analyzer, STONE_TABLET);
    }

    private void dnaPath(Advancement parent) {
        Advancement dna = tag(TRICERATOPS.dnaItem, ModItemTags.DNA, parent);
        Advancement cultureVat = simple(dna, CULTURE_VAT);

        Advancement failuresaurus = other(cultureVat, FAILURESAURUS_FLESH, "failuresaurus",
                PlayerHurtEntityTrigger.TriggerInstance.playerHurtEntity(EntityPredicate.Builder.entity().of(ModEntities.FAILURESAURUS.get()).build()));

        Advancement embryo = tag(MAMMOTH.embryoItem, ModItemTags.EMBRYOS, cultureVat);
        Advancement dinoEgg = tag(TRICERATOPS.eggItem, ModItemTags.ALL_EGGS, cultureVat, "dino_eggs");
        Advancement dinopedia = simple(dinoEgg, DINOPEDIA);

        Advancement.Builder builder = Advancement.Builder.advancement().display(TYRANNOSAURUS.eggItem, title("all_eggs"),
                        description("all_eggs"), null, FrameType.CHALLENGE, true, true, false)
                .parent(dinoEgg).rewards(AdvancementRewards.Builder.experience(1000));
        for (PrehistoricEntityInfo info : PrehistoricEntityInfo.values()) {
            if (info.eggItem != null || info.cultivatedBirdEggItem != null) {
                builder.addCriterion(info.entityType().getRegistryName().toString(), IncubateEggTrigger.TriggerInstance.incubateEgg(info.entityType()));
            }
        }
        save(builder, "all_eggs");

        builder = Advancement.Builder.advancement().display(MAMMOTH.embryoItem, title("all_embryos"), description("all_embryos"),
                        null, FrameType.CHALLENGE, true, true, false)
                .parent(embryo).rewards(AdvancementRewards.Builder.experience(500));
        for (PrehistoricEntityInfo info : values()) {
            if (info.embryoItem != null) {
                builder.addCriterion(info.embryoItem.getRegistryName().toString(), ImplantEmbryoTrigger.TriggerInstance.implantEmbryo(info.embryoItem));
            }
        }
        for (VanillaEntityInfo info : VanillaEntityInfo.values()) {
            if (info.embryoItem != null) {
                builder.addCriterion(info.embryoItem.getRegistryName().toString(), ImplantEmbryoTrigger.TriggerInstance.implantEmbryo(info.embryoItem));
            }
        }
        save(builder, "all_embryos");
    }

    private void plantPath(Advancement parent) {
        Advancement fossilSeed = tag(FERN_SEED_FOSSIL.get(), ModItemTags.FOSSIL_SEEDS, parent);
        Advancement restoredSeed = tag(FERN_SEED.get(), ModItemTags.RESTORED_SEEDS, fossilSeed);
    }

    private void anuPath(Advancement parent) {
        Advancement figurine = tag(STEVE_FIGURINE_DESTROYED.get(), ModItemTags.FIGURINES, parent);
        Advancement anuLair = other(figurine, ANU_STATUE, "anu_lair", ChangeDimensionTrigger.TriggerInstance.changedDimensionTo(ModDimensions.ANU_LAIR));
        Advancement anubite = other(anuLair, ANUBITE_STATUE, "anubite",
                KilledTrigger.TriggerInstance.playerKilledEntity(EntityPredicate.Builder.entity().of(ModEntities.ANUBITE.get())));
        Advancement sarcophagus = other(anuLair, SARCOPHAGUS, "sarcophagus", OpenSarcophagusTrigger.TriggerInstance.useScarab());
        Advancement killAnu = other(sarcophagus, ANCIENT_KEY, "kill_anu",
                KilledTrigger.TriggerInstance.playerKilledEntity(EntityPredicate.Builder.entity().of(ModEntities.ANU_BOSS.get())));
        Advancement ancientClock = simple(killAnu, ANCIENT_CLOCK);
    }

    private void scarabPath(Advancement parent) {
        Advancement scarabGem = simple(parent, SCARAB_GEM);
        Advancement scarabTame = other(scarabGem, AQUATIC_SCARAB_GEM, "scarab_tame", ScarabTameTrigger.TriggerInstance.useScarab());


        Advancement scarabBow = simple(scarabGem, SCARAB_BOW);
        itemWithEnchantment(scarabBow, SCARAB_BOW.get(), "scarab_bow_max", Enchantments.POWER_ARROWS, Enchantments.POWER_ARROWS.getMaxLevel() + 1);
        other(scarabBow, SCARAB_BOW.get(), "scarab_bow_apex", ScarabBowTrigger.TriggerInstance.scarabBowDefeated());
    }

    private void tarPath(Advancement parent) {
        Advancement tarDrop = simple(parent, TAR_DROP);
        Advancement tarFossil = simple(tarDrop, TAR_FOSSIL);
    }

    private void workbenchPath(Advancement parent) {
        Advancement brokenSword = simple(parent, BROKEN_SWORD, BROKEN_HELMET);
        Advancement worktable = simple(brokenSword, WORKTABLE);
        Advancement ancientSword = simple(worktable, ANCIENT_SWORD, ANCIENT_HELMET);
        Advancement friendlyPiglin = other(ancientSword, ANCIENT_HELMET, "tamed_piglin", FriendlyPiglinTrigger.TriggerInstance.tamed());
        Advancement friendlyPiglinBuffed = other(friendlyPiglin, SCARAB_HELMET, "buffed_piglin", FriendlyPiglinTrigger.TriggerInstance.buffed());
    }
}

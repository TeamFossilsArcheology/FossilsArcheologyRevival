package com.github.teamfossilsarcheology.fossil.forge.data.advancements;

import com.github.teamfossilsarcheology.fossil.advancements.ImplantEmbryoTrigger;
import com.github.teamfossilsarcheology.fossil.advancements.IncubateEggTrigger;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfoAI;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.VanillaEntityInfo;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.critereon.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo.*;
import static com.github.teamfossilsarcheology.fossil.item.ModItems.*;

public class LifeTab extends AdvancementTab {
    public LifeTab(Consumer<Advancement> consumer) {
        super(consumer, "life");
    }

    @Override
    public void generate(Advancement root) {
        Advancement dinopedia = anyItem(root, DINOPEDIA);
        Advancement bucketFish = builder(root, "bucket_fish").icon(Items.EMERALD).any().criteria(
                        Arrays.stream(PrehistoricEntityInfo.values()).filter(PrehistoricEntityInfo::isBucketable).toList(),
                        i -> i.resourceName,
                        i -> FilledBucketTrigger.TriggerInstance.filledBucket(ItemPredicate.Builder.item().of(i.bucketItem).build()))
                .save();
        hatchPath(root);
        embryoPath(root);
        meatPath(root);
    }

    private void hatchPath(Advancement parent) {
        Advancement hatchEgg = trigger(parent, "hatch_egg", ALLOSAURUS.eggItem, IncubateEggTrigger.TriggerInstance.incubateAnyEgg());
        raisePath(hatchEgg);
        tamePath(hatchEgg);

        //TODO: Golden egg texture (also change the DinosaursEgg#GOLDEN_EGG_ADV)
        //TODO: Write a DataFixer for the criteria
        List<PrehistoricEntityInfo> hatchable = Arrays.stream(PrehistoricEntityInfo.values()).filter(info -> info.eggItem != null || info.cultivatedBirdEggItem != null).toList();
        Advancement allEggs = builder(hatchEgg, "all_eggs").icon(TYRANNOSAURUS.eggItem).challenge().experience(1000)
                .criteria(hatchable, info -> info.resourceName, info -> IncubateEggTrigger.TriggerInstance.incubateEgg(info.entityType()))
                .save();
    }

    private void raisePath(Advancement parent) {
        Advancement adult = null;
        Advancement offspring = trigger(adult, "offspring", Items.EMERALD, BredAnimalsTrigger.TriggerInstance.bredAnimals(
                //TODO: Add tag for Prehistoric? Could be reused elsewhere
                EntityPredicate.Builder.entity().build(),
                EntityPredicate.ANY,
                EntityPredicate.ANY
        ));
        //TODO: Nbt predicate or custom trigger. Probably custom trigger for betrayed flag?
        Advancement hurt = builder(adult, "hurt").icon(Items.EMERALD).hidden().criterion(REQUIREMENT, EntityHurtPlayerTrigger.TriggerInstance.entityHurtPlayer()).save();
        ridePath(adult);
    }

    private void ridePath(Advancement parent) {
        //TODO: rideable tag? for flying and aquatic too?
        Advancement ride = null;
        Advancement rideFlying = builder(ride, "ride_flying").goal().save();
        Advancement rideAquatic = builder(ride, "ride_aquatic").criterion(REQUIREMENT, StartRidingTrigger.TriggerInstance.playerStartsRiding(
                EntityPredicate.Builder.entity().vehicle(EntityPredicate.Builder.entity().build())
        )).save();
    }

    private void tamePath(Advancement parent) {
        Advancement tame = builder(parent, "tame").icon(Items.EMERALD).any().criteria(
                        Arrays.stream(values()).filter(i -> i.data() != null).toList(),
                        i -> i.resourceName,
                        i -> TameAnimalTrigger.TriggerInstance.tamedAnimal(EntityPredicate.Builder.entity().of(i.entityType()).build()))
                .save();

        Advancement tameFeed = builder(parent, "tame_feed").icon(Items.EMERALD).any().criteria(
                        //TODO: Write proper trigger for the tame advancements
                        Arrays.stream(values()).filter(i -> i.data() != null && i.data().ai().taming() == PrehistoricEntityInfoAI.Taming.FEEDING).toList(),
                        i -> i.resourceName,
                        i -> TameAnimalTrigger.TriggerInstance.tamedAnimal(EntityPredicate.Builder.entity().of(i.entityType()).build()))
                .save();

        feederPath(tame);
        essencePath(tame);

        //TODO: trigger in setattackriding
        Advancement leaping;
    }

    private void feederPath(Advancement parent) {
        //TODO:
        Advancement feedByHand;
        Advancement feeder;
        Advancement upgradedFeeder;
    }

    private void essencePath(Advancement parent) {
        Advancement chickenEssence = builder(parent, itemName(CHICKEN_ESSENCE.get())).icon(COOKED_CHICKEN_SOUP).hasItems(CHICKEN_ESSENCE).save();
        //TODO: use_essence trigger
        Advancement useChickenEssence = trigger(chickenEssence, "use_essence_chicken", CHICKEN_ESSENCE, null);
        Advancement useStuntedEssence = trigger(useChickenEssence, "use_essence_stunted", STUNTED_ESSENCE, null);
    }

    private void embryoPath(Advancement parent) {
        Advancement embryo = trigger(parent, "embryo", MAMMOTH.embryoItem, ImplantEmbryoTrigger.TriggerInstance.implantAnyEmbryo());

        List<Item> embryos = Stream.concat(Arrays.stream(PrehistoricEntityInfo.values()).map(info -> info.embryoItem),
                Arrays.stream(VanillaEntityInfo.values()).map(info -> info.embryoItem)).filter(Objects::nonNull).toList();
        Advancement allEmbryos = builder(embryo, "all_embryos").icon(MAMMOTH.embryoItem).challenge().experience(500)
                .criteria(embryos, item -> ForgeRegistries.ITEMS.getKey(item).toString(), ImplantEmbryoTrigger.TriggerInstance::implantEmbryo)
                .save();
    }

    private void meatPath(Advancement parent) {
        Advancement grab;
        Advancement hunt = null;
        Advancement allMeat = builder(hunt, "paleo_diet").challenge().experience(300).criteria(
                        Arrays.stream(values()).filter(i -> i.cookedFoodItem != null).toList(),
                        i -> i.resourceName,
                        i -> ConsumeItemTrigger.TriggerInstance.usedItem(i.cookedFoodItem))
                .save();

    }
}

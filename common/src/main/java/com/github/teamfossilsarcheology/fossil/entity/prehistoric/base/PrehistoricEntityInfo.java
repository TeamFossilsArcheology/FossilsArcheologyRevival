package com.github.teamfossilsarcheology.fossil.entity.prehistoric.base;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.entity.ModEntities;
import com.github.teamfossilsarcheology.fossil.entity.Poster;
import com.github.teamfossilsarcheology.fossil.entity.data.EntityDataLoader;
import com.github.teamfossilsarcheology.fossil.item.*;
import com.github.teamfossilsarcheology.fossil.tags.ModEntityTypeTags;
import com.github.teamfossilsarcheology.fossil.util.TimePeriod;
import dev.architectury.core.item.ArchitecturyMobBucketItem;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import static com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.InfoFlag.BUCKETABLE;
import static com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.InfoFlag.bucketable;
import static com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricMobType.*;
import static com.github.teamfossilsarcheology.fossil.util.TimePeriod.*;

/**
 * Stores entity info that is needed to dynamically create mob items
 */
public enum PrehistoricEntityInfo implements EntityInfo {
    //TODO: Replace mobtype with smth better
    ACROCANTHOSAURUS(ModEntities.ACROCANTHOSAURUS, DINOSAUR, MESOZOIC, 0x9D1515, 0x5F1A1A),
    ALLIGATOR_GAR(ModEntities.ALLIGATOR_GAR, FISH, CURRENT, 0xE29D8D, 0x160A00, bucketable()),
    ALLOSAURUS(ModEntities.ALLOSAURUS, DINOSAUR, MESOZOIC, 0xE1CEB3, 0x96503A),
    ANKYLOSAURUS(ModEntities.ANKYLOSAURUS, DINOSAUR, MESOZOIC, 0xAB9A86, 0x3F3321),
    AQUILOLAMNA(ModEntities.AQUILOLAMNA, DINOSAUR_AQUATIC, MESOZOIC, 0xFFD748, 0xA28314, bucketable()),
    ARTHROPLEURA(ModEntities.ARTHROPLEURA, ARTHROPOD, PALEOZOIC, 0xFFFCD7, 0xCEC884),
    BELUGA_STURGEON(ModEntities.BELUGA_STURGEON, FISH, CURRENT, 0x9BCDBF, 0xE6E3E3, bucketable()),
    BRACHIOSAURUS(ModEntities.BRACHIOSAURUS, DINOSAUR, MESOZOIC, 0x967C5E, 0x523A23),
    CERATOSAURUS(ModEntities.CERATOSAURUS, DINOSAUR, MESOZOIC, 0xD7D2D7, 0x5B545B),
    CITIPATI(ModEntities.CITIPATI, DINOSAUR, MESOZOIC, 0x0EACA2, 0x021C1A),
    COELACANTH(ModEntities.COELACANTH, FISH, CURRENT, 0xB9C8CD, 0x8CA7AE, bucketable()),
    COMPSOGNATHUS(ModEntities.COMPSOGNATHUS, DINOSAUR, MESOZOIC, 0xE6D1B0, 0x3A312C),
    CONFUCIUSORNIS(ModEntities.CONFUCIUSORNIS, BIRD, MESOZOIC, 0xEBECD2, 0x92855C),
    CRASSIGYRINUS(ModEntities.CRASSIGYRINUS, DINOSAUR_FISH, PALEOZOIC, 0xCA773A, 0x0F2C25, bucketable()),
    DEINONYCHUS(ModEntities.DEINONYCHUS, DINOSAUR, MESOZOIC, 0x337868, 0x0D2822),
    DESMATOSUCHUS(ModEntities.DESMATOSUCHUS, DINOSAUR, MESOZOIC, 0xADC276, 0x2C3625),
    DICRANURUS(ModEntities.DICRANURUS, ARTHROPOD, PALEOZOIC, 0xC7C038, 0x1D1D1D, bucketable()),
    DILOPHOSAURUS(ModEntities.DILOPHOSAURUS, DINOSAUR, MESOZOIC, 0xB7B89B, 0x444C2E),
    DIMETRODON(ModEntities.DIMETRODON, DINOSAUR, PALEOZOIC, 0xC0B934, 0x726F2C),
    DIMORPHODON(ModEntities.DIMORPHODON, DINOSAUR, MESOZOIC, 0xDBB2E8, 0x876493),
    DIPLOCAULUS(ModEntities.DIPLOCAULUS, DINOSAUR_FISH, PALEOZOIC, 0x84B1BE, 0x63899C, bucketable()),
    DIPLODOCUS(ModEntities.DIPLODOCUS, DINOSAUR, MESOZOIC, 0xA18B74, 0xDAD8C7),
    DODO(ModEntities.DODO, BIRD, CENOZOIC, 0xAE9759, 0xC5C09A),
    DRYOSAURUS(ModEntities.DRYOSAURUS, DINOSAUR, MESOZOIC, 0xA9B6E5, 0x2E233F),
    EDAPHOSAURUS(ModEntities.EDAPHOSAURUS, DINOSAUR, PALEOZOIC, 0x8C9973, 0x2F3124),
    ELASMOTHERIUM(ModEntities.ELASMOTHERIUM, MAMMAL, CENOZOIC, 0x6B321B, 0x666666),
    FALCARIUS(ModEntities.FALCARIUS, DINOSAUR, MESOZOIC, 0x8C418D, 0x440D44),
    GALLIMIMUS(ModEntities.GALLIMIMUS, DINOSAUR, MESOZOIC, 0x67645B, 0xF3F3E1),
    GASTONIA(ModEntities.GASTONIA, DINOSAUR, MESOZOIC, 0xB2600A, 0x784A19),
    GASTORNIS(ModEntities.GASTORNIS, BIRD, CENOZOIC, 0x73A59E, 0x4D7C72),
    HENODUS(ModEntities.HENODUS, DINOSAUR_AQUATIC, MESOZOIC, 0x703140, 0xCB4B5E, bucketable()),
    HYBODUS(ModEntities.HYBODUS, DINOSAUR_AQUATIC, MESOZOIC, 0x3D8E54, 0x093014, bucketable()),
    ICHTHYOSAURUS(ModEntities.ICHTHYOSAURUS, DINOSAUR_AQUATIC, MESOZOIC, 0xA05D40, 0xFFC07F, bucketable()),
    KELENKEN(ModEntities.KELENKEN, BIRD, CENOZOIC, 0xB75946, 0x61423C),
    LIOPLEURODON(ModEntities.LIOPLEURODON, DINOSAUR_AQUATIC, MESOZOIC, 0x343862, 0x7D95C5),
    LONCHODOMAS(ModEntities.LONCHODOMAS, ARTHROPOD, PALEOZOIC, 0xBD5F20, 0xE2935F, bucketable()),
    LONGNOSE_GAR(ModEntities.LONGNOSE_GAR, FISH, CURRENT, 0xE8B3A7, 0xD1816F, bucketable()),
    MAMMOTH(ModEntities.MAMMOTH, MAMMAL, CENOZOIC, 0x3D2E19, 0x24170B),
    MEGALANIA(ModEntities.MEGALANIA, DINOSAUR, CENOZOIC, 0x343729, 0xC2C1B4),
    MEGALOCEROS(ModEntities.MEGALOCEROS, MAMMAL, CENOZOIC, 0x5C2E1A, 0x8E5A3B),
    MEGALODON(ModEntities.MEGALODON, DINOSAUR_AQUATIC, CENOZOIC, 0x697B7E, 0xD0D5D5),
    MEGALOGRAPTUS(ModEntities.MEGALOGRAPTUS, ARTHROPOD, PALEOZOIC, 0xCDC56B, 0xB98F57, bucketable()),
    MEGANEURA(ModEntities.MEGANEURA, ARTHROPOD, PALEOZOIC, 0xD2D47F, 0xA1A943),
    MOSASAURUS(ModEntities.MOSASAURUS, DINOSAUR_AQUATIC, MESOZOIC, 0xC95336, 0x5E1D15),
    NAUTILUS(ModEntities.NAUTILUS, FISH, CURRENT, 0xFFA05C, 0xB96B33, bucketable()),
    ORNITHOLESTES(ModEntities.ORNITHOLESTES, DINOSAUR, MESOZOIC, 0x797E63, 0xA2A78E),
    PACHYCEPHALOSAURUS(ModEntities.PACHYCEPHALOSAURUS, DINOSAUR, MESOZOIC, 0xEACCA5, 0x845733),
    PACHYRHINOSAURUS(ModEntities.PACHYRHINOSAURUS, DINOSAUR, MESOZOIC, 0xDFD0BC, 0x4B3917),
    PARASAUROLOPHUS(ModEntities.PARASAUROLOPHUS, DINOSAUR, MESOZOIC, 0xC6AA88, 0x4A2E16),
    PHORUSRHACOS(ModEntities.PHORUSRHACOS, BIRD, CENOZOIC, 0xA78656, 0x8D7147),
    PLATYBELODON(ModEntities.PLATYBELODON, MAMMAL, CENOZOIC, 0x8B6551, 0x62473A),
    PLESIOSAURUS(ModEntities.PLESIOSAURUS, DINOSAUR_AQUATIC, MESOZOIC, 0xC15D43, 0xE98B72, bucketable()),
    POSTOSUCHUS(ModEntities.POSTOSUCHUS, DINOSAUR, MESOZOIC, 0x4B4929, 0xD4D29F),
    PROTOCERATOPS(ModEntities.PROTOCERATOPS, DINOSAUR, MESOZOIC, 0x793A16, 0x8B573A),
    PSITTACOSAURUS(ModEntities.PSITTACOSAURUS, DINOSAUR, MESOZOIC, 0xC47590, 0xEAAEC2),
    PTERANODON(ModEntities.PTERANODON, DINOSAUR, MESOZOIC, 0xA2B7AB, 0x4D5451),
    QUAGGA(ModEntities.QUAGGA, MAMMAL, CENOZOIC, 0x763C24, 0xD3B9AB),
    QUETZALCOATLUS(ModEntities.QUETZALCOATLUS, DINOSAUR, MESOZOIC, 0x592959, 0x845C84),
    SARCOSUCHUS(ModEntities.SARCOSUCHUS, DINOSAUR, MESOZOIC, 0xEFEEEC, 0x5D5D5D),
    SAUROPELTA(ModEntities.SAUROPELTA, DINOSAUR, MESOZOIC, 0xB79265, 0x9C8A73),
    SCOTOHARPES(ModEntities.SCOTOHARPES, ARTHROPOD, PALEOZOIC, 0xA53E42, 0x160A00, bucketable()),
    SHOVELNOSE_STURGEON(ModEntities.SHOVELNOSE_STURGEON, FISH, CURRENT, 0x72AF9D, 0xB4E2D5, bucketable()),
    SMILODON(ModEntities.SMILODON, MAMMAL, CENOZOIC, 0xB88C64, 0xECDFCE),
    SPINOSAURUS(ModEntities.SPINOSAURUS, DINOSAUR, MESOZOIC, 0xD2C4A4, 0x675C44),
    STEGOSAURUS(ModEntities.STEGOSAURUS, DINOSAUR, MESOZOIC, 0x9C8138, 0x651817),
    WHITE_STURGEON(ModEntities.WHITE_STURGEON, FISH, CURRENT, 0xB4E2D5, 0x72AF9D, bucketable()),
    TENONTOSAURUS(ModEntities.TENONTOSAURUS, DINOSAUR, MESOZOIC, 0x5C351F, 0x362217),
    THERIZINOSAURUS(ModEntities.THERIZINOSAURUS, DINOSAUR, MESOZOIC, 0x322212, 0xCA9C72),
    TIKTAALIK(ModEntities.TIKTAALIK, DINOSAUR_FISH, PALEOZOIC, 0xA4FF53, 0x67C135, bucketable()),
    TITANIS(ModEntities.TITANIS, BIRD, CENOZOIC, 0x6A5D4A, 0x2F2A21),
    TRICERATOPS(ModEntities.TRICERATOPS, DINOSAUR, MESOZOIC, 0x64352D, 0x251A17),
    TYRANNOSAURUS(ModEntities.TYRANNOSAURUS, DINOSAUR, MESOZOIC, 0x9D8A74, 0x4C3116),
    UTAHRAPTOR(ModEntities.UTAHRAPTOR, DINOSAUR, MESOZOIC, 0x155415, 0x358A35),
    VELOCIRAPTOR(ModEntities.VELOCIRAPTOR, DINOSAUR, MESOZOIC, 0x4A0D04, 0xC9C9C9),
    WALLISEROPS(ModEntities.WALLISEROPS, ARTHROPOD, PALEOZOIC, 0xBE7C57, 0x8B4B27, bucketable());
    private static List<PrehistoricEntityInfo> boneCache;
    public final PrehistoricMobType mobType;
    public final TimePeriod timePeriod;
    public final String resourceName;
    public final Supplier<Component> displayName;
    public final @NotNull RegistrySupplier<? extends EntityType<? extends Mob>> entitySupplier;
    public final int backgroundEggColor;
    public final int highlightEggColor;
    private final boolean bucketable;
    public Item dnaItem;
    public Item eggItem;
    public Item embryoItem;
    public Item birdEggItem;
    public Item cultivatedBirdEggItem;
    public Item skullBoneItem;
    public Item uniqueBoneItem;
    public Item foodItem;
    public Item cookedFoodItem;
    public Item spawnEggItem;
    public Item bucketItem;
    public Item posterItem;

    PrehistoricEntityInfo(@NotNull RegistrySupplier<? extends EntityType<? extends Mob>> entity, PrehistoricMobType mobType, TimePeriod timePeriod, int backgroundEggColor, int highlightEggColor) {
        this(entity, mobType, timePeriod, backgroundEggColor, highlightEggColor, EnumSet.noneOf(InfoFlag.class));
    }

    PrehistoricEntityInfo(@NotNull RegistrySupplier<? extends EntityType<? extends Mob>> entity, PrehistoricMobType mobType, TimePeriod timePeriod, int backgroundEggColor, int highlightEggColor, EnumSet<InfoFlag> flags) {
        this.entitySupplier = entity;
        this.mobType = mobType;
        this.timePeriod = timePeriod;
        this.resourceName = this.name().toLowerCase(Locale.ROOT);
        this.displayName = () -> Component.translatable("entity.fossil." + resourceName);
        this.backgroundEggColor = backgroundEggColor;
        this.highlightEggColor = highlightEggColor;
        this.bucketable = flags.contains(BUCKETABLE);
    }

    public static void register() {
        for (PrehistoricEntityInfo info : PrehistoricEntityInfo.values()) {
            ModItems.ITEMS.register(info.resourceName + "_dna", () -> new DNAItem(info)).listen(item -> info.dnaItem = item);
            if (info.hasBones()) {
                if (info != MEGALODON && info != HYBODUS) {
                    DinoBoneItem.registerItem("bone_skull", info, item -> info.skullBoneItem = item);
                }
                DinoBoneItem.registerItem("bone_unique", info, item -> info.uniqueBoneItem = item);
            }
            if (info.mobType == FISH || info.mobType == DINOSAUR_FISH) {
                registerItem("egg_item", info, properties -> new FishEggItem(info), item -> info.eggItem = item);
            } else if (info.mobType == DINOSAUR || info.mobType == DINOSAUR_AQUATIC || info.mobType == ARTHROPOD) {
                registerItem("egg_item", info, p -> new DinoEggItem(info), item -> info.eggItem = item);
            } else if (info.mobType == MAMMAL) {
                registerItem("syringe", info, properties -> new MammalEmbryoItem(info), item -> info.embryoItem = item);
            } else if (info.mobType == BIRD) {
                registerItem("egg", info, properties -> new BirdEggItem(info, false), item -> info.birdEggItem = item);
                registerItem("egg_item", info, properties -> new BirdEggItem(info, true), item -> info.cultivatedBirdEggItem = item);
            }
            if (info == NAUTILUS) {
                registerItem("meat", info, properties -> new NautilusMeatItem(info), item -> info.foodItem = item);
                registerItem("cooked", info, properties -> new NautilusMeatItem(info, 2), item -> info.cookedFoodItem = item);
            } else {
                registerItem("meat", info, properties -> new MeatItem(info, false), item -> info.foodItem = item);
                registerItem("cooked", info, properties -> new MeatItem(info, true), item -> info.cookedFoodItem = item);
            }
            registerItem("spawn_egg", info, properties -> new CustomSpawnEggItem(info), item -> info.spawnEggItem = item);

            if (info.bucketable) {
                registerItem("bucket_item", info, properties -> new ArchitecturyMobBucketItem(info.entitySupplier, () -> Fluids.WATER, () -> SoundEvents.BUCKET_EMPTY_FISH, new Item.Properties().stacksTo(1).arch$tab(ModTabs.FA_MOB_ITEM_TAB)),
                        item -> info.bucketItem = item);
            }
            if (Poster.Variant.byName().containsKey(info.name())) {
                registerItem("poster", info, properties -> new PosterItem(Poster.Variant.byName().get(info.name())), item -> info.posterItem = item);
            }
        }
    }

    private static void registerItem(String name, PrehistoricEntityInfo info, Function<Item.Properties, Item> item, Consumer<Item> listener) {
        ModItems.ITEMS.register(name + "_" + info.resourceName, () -> item.apply(new Item.Properties().arch$tab(ModTabs.FA_MOB_ITEM_TAB))).listen(listener);
    }

    public static List<PrehistoricEntityInfo> getTimePeriodList(TimePeriod... periods) {
        return Arrays.stream(values()).filter(info -> Arrays.stream(periods).anyMatch(timePeriod -> info.timePeriod == timePeriod)).toList();
    }

    public static List<PrehistoricEntityInfo> entitiesWithBones() {
        if (boneCache == null) {
            boneCache = Arrays.stream(values()).filter(PrehistoricEntityInfo::hasBones).toList();
        }
        return boneCache;
    }

    public static List<PrehistoricEntityInfo> entitiesWithSkeleton(TimePeriod... periods) {
        return Arrays.stream(values()).filter(info -> {
            if (info.mobType == FISH || info == QUAGGA) {
                return false;
            }
            return Arrays.stream(periods).anyMatch(timePeriod -> timePeriod == info.timePeriod);
        }).toList();
    }

    public static boolean isMammal(Mob mob) {
        if (mob.getType().is(ModEntityTypeTags.MAMMAL)) {
            return true;
        }
        String className = "";
        try {
            className = mob.getClass().getSimpleName();
        } catch (Exception e) {
            FossilMod.LOGGER.warn(e);
        }
        return !className.isEmpty() && (mob instanceof AbstractHorse || className.contains("Cow") || className.contains("Sheep") || className.contains("Pig")
                || className.contains("Rabbit") || className.contains("Goat") || className.contains("Ferret") || className.contains("Hedgehog")
                || className.contains("Sow") || className.contains("Hog"));
    }

    @Override
    public EntityType<? extends Entity> entityType() {
        return entitySupplier.get();
    }

    @Override
    public PrehistoricMobType mobType() {
        return mobType;
    }

    public boolean isBucketable() {
        return bucketable;
    }

    @Override
    public @Nullable Item getDNAResult() {
        if (eggItem != null) {
            return eggItem;
        } else if (embryoItem != null) {
            return embryoItem;
        } else if (cultivatedBirdEggItem != null) {
            return cultivatedBirdEggItem;
        }
        return null;
    }

    @Override
    public Supplier<Component> displayName() {
        return displayName;
    }

    @Override
    public Item dnaItem() {
        return dnaItem;
    }

    public EntityDataLoader.Data data() {
        return EntityDataLoader.INSTANCE.getData(resourceName);
    }

    public boolean hasBones() {
        return timePeriod != CURRENT && mobType != FISH && mobType != ARTHROPOD && this != AQUILOLAMNA;
    }

    public boolean isViviparousAquatic() {
        return mobType == DINOSAUR_AQUATIC || mobType == ARTHROPOD;
    }
}

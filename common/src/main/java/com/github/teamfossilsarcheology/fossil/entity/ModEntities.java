package com.github.teamfossilsarcheology.fossil.entity;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.entity.monster.*;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.*;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.DinosaurEgg;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFish;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.fish.*;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.flying.Confuciusornis;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.flying.Dimorphodon;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.flying.Pteranodon;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.flying.Quetzalcoatlus;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.swimming.*;
import dev.architectury.registry.level.entity.EntityAttributeRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(FossilMod.MOD_ID, Registries.ENTITY_TYPE);
    private static final Map<RegistrySupplier<?>, Supplier<AttributeSupplier.Builder>> ATTRIBUTES = new HashMap<>();

    public static final RegistrySupplier<EntityType<ToyBall>> TOY_BALL = registerMisc("toy_ball", ToyBall::new, 0.5f, 0.5f, 5, 3);
    public static final RegistrySupplier<EntityType<ToyTetheredLog>> TOY_TETHERED_LOG = registerMisc("toy_tethered_log", ToyTetheredLog::new, 0.6f, 1.9375f, 5, 20);
    public static final RegistrySupplier<EntityType<ToyScratchingPost>> TOY_SCRATCHING_POST = registerMisc("toy_scratching_post", ToyScratchingPost::new, 0.6f, 2, 5, 20);
    public static final RegistrySupplier<EntityType<Acrocanthosaurus>> ACROCANTHOSAURUS = registerDino("acrocanthosaurus", Acrocanthosaurus::new, 1.1f, 1.7f);
    public static final RegistrySupplier<EntityType<AlligatorGar>> ALLIGATOR_GAR = registerFish("alligator_gar", AlligatorGar::new, 2, 0.5f);
    public static final RegistrySupplier<EntityType<Allosaurus>> ALLOSAURUS = registerDino("allosaurus", Allosaurus::new, 1.1f, 1.3f);
    public static final RegistrySupplier<EntityType<Ankylosaurus>> ANKYLOSAURUS = registerDino("ankylosaurus", Ankylosaurus::new, 1.6f, 1.4f);
    public static final RegistrySupplier<EntityType<Aquilolamna>> AQUILOLAMNA = registerAquatic("aquilolamna", Aquilolamna::new, 1.3f, 1);
    public static final RegistrySupplier<EntityType<Arthropleura>> ARTHROPLEURA = registerDino("arthropleura", Arthropleura::new, 1, 0.3f);
    public static final RegistrySupplier<EntityType<BelugaSturgeon>> BELUGA_STURGEON = registerFish("beluga_sturgeon", BelugaSturgeon::new, 1.9f, 0.5f);
    public static final RegistrySupplier<EntityType<Brachiosaurus>> BRACHIOSAURUS = registerDino("brachiosaurus", Brachiosaurus::new, 0.95f, 1.3f);
    public static final RegistrySupplier<EntityType<Ceratosaurus>> CERATOSAURUS = registerDino("ceratosaurus", Ceratosaurus::new, 0.65f, 1.2f);
    public static final RegistrySupplier<EntityType<Citipati>> CITIPATI = registerDino("citipati", Citipati::new, 1.15f, 1.5f);
    public static final RegistrySupplier<EntityType<Coelacanth>> COELACANTH = registerFish("coelacanth", Coelacanth::new, 2, 0.5f);
    public static final RegistrySupplier<EntityType<Compsognathus>> COMPSOGNATHUS = registerDino("compsognathus", Compsognathus::new, 1.1f, 0.8f);
    public static final RegistrySupplier<EntityType<Confuciusornis>> CONFUCIUSORNIS = registerDino("confuciusornis", Confuciusornis::new, 2, 1f, MobCategory.CREATURE, PrehistoricFlying::createAttributes);
    public static final RegistrySupplier<EntityType<Crassigyrinus>> CRASSIGYRINUS = registerAquatic("crassigyrinus", Crassigyrinus::new, 1.5f, 0.6f);
    public static final RegistrySupplier<EntityType<Deinonychus>> DEINONYCHUS = registerDino("deinonychus", Deinonychus::new, 1.2f, 1.3f);
    public static final RegistrySupplier<EntityType<Desmatosuchus>> DESMATOSUCHUS = registerDino("desmatosuchus", Desmatosuchus::new, 1f, 1.1f);
    public static final RegistrySupplier<EntityType<Dilophosaurus>> DILOPHOSAURUS = registerDino("dilophosaurus", Dilophosaurus::new, 1.25f, 1.5f);
    public static final RegistrySupplier<EntityType<Dimetrodon>> DIMETRODON = registerDino("dimetrodon", Dimetrodon::new, 1.3f, 1.3f);
    public static final RegistrySupplier<EntityType<Dimorphodon>> DIMORPHODON = registerDino("dimorphodon", Dimorphodon::new, 1.2f, 0.8f, MobCategory.CREATURE, PrehistoricFlying::createAttributes);
    public static final RegistrySupplier<EntityType<Diplocaulus>> DIPLOCAULUS = registerAquatic("diplocaulus", Diplocaulus::new, 1.5f, 0.9f);
    public static final RegistrySupplier<EntityType<Diplodocus>> DIPLODOCUS = registerDino("diplodocus", Diplodocus::new, 1.85f, 1.85f);
    public static final RegistrySupplier<EntityType<Dodo>> DODO = registerDino("dodo", Dodo::new, 1, 1);
    public static final RegistrySupplier<EntityType<Dryosaurus>> DRYOSAURUS = registerDino("dryosaurus", Dryosaurus::new, 1.3f, 1.2f);
    public static final RegistrySupplier<EntityType<Edaphosaurus>> EDAPHOSAURUS = registerDino("edaphosaurus", Edaphosaurus::new, 1.4f, 1.1f);
    public static final RegistrySupplier<EntityType<Elasmotherium>> ELASMOTHERIUM = registerDino("elasmotherium", Elasmotherium::new, 1.5f, 2);
    public static final RegistrySupplier<EntityType<Falcarius>> FALCARIUS = registerDino("falcarius", Falcarius::new, 0.9f, 1.25f);
    public static final RegistrySupplier<EntityType<Gallimimus>> GALLIMIMUS = registerDino("gallimimus", Gallimimus::new, 1.2f, 1.5f);
    public static final RegistrySupplier<EntityType<Gastonia>> GASTONIA = registerDino("gastonia", Gastonia::new, 1.35f, 1.25f);
    public static final RegistrySupplier<EntityType<Gastornis>> GASTORNIS = registerDino("gastornis", Gastornis::new, 1.4f, 2);
    public static final RegistrySupplier<EntityType<Henodus>> HENODUS = registerAquatic("henodus", Henodus::new, 1.1f, 0.8f);
    public static final RegistrySupplier<EntityType<Hybodus>> HYBODUS = registerAquatic("hybodus", Hybodus::new, 1.3f, 0.6f);
    public static final RegistrySupplier<EntityType<Ichthyosaurus>> ICHTHYOSAURUS = registerAquatic("ichthyosaurus", Ichthyosaurus::new, 1.2f, 1);
    public static final RegistrySupplier<EntityType<Kelenken>> KELENKEN = registerDino("kelenken", Kelenken::new, 1.4f, 2f);
    public static final RegistrySupplier<EntityType<Liopleurodon>> LIOPLEURODON = registerAquatic("liopleurodon", Liopleurodon::new, 2.25f, 0.7f);
    public static final RegistrySupplier<EntityType<LongnoseGar>> LONGNOSE_GAR = registerFish("longnose_gar", LongnoseGar::new, 1.7f, 0.5f);
    public static final RegistrySupplier<EntityType<Mammoth>> MAMMOTH = registerDino("mammoth", Mammoth::new, 1.2f, 2f);
    public static final RegistrySupplier<EntityType<Megalania>> MEGALANIA = registerDino("megalania", Megalania::new, 1.6f, 0.8f);
    public static final RegistrySupplier<EntityType<Megaloceros>> MEGALOCEROS = registerDino("megaloceros", Megaloceros::new, 1f, 1.7f);
    public static final RegistrySupplier<EntityType<Megalodon>> MEGALODON = registerAquatic("megalodon", Megalodon::new, 2f, 1.1f);
    public static final RegistrySupplier<EntityType<Megalograptus>> MEGALOGRAPTUS = registerDino("megalograptus", Megalograptus::new, 1.8f, 0.75f);
    public static final RegistrySupplier<EntityType<Meganeura>> MEGANEURA = registerDino("meganeura", Meganeura::new, 2.5f, 1.25f);
    public static final RegistrySupplier<EntityType<Mosasaurus>> MOSASAURUS = registerDino("mosasaurus", Mosasaurus::new, 1.3f, 0.9f, MobCategory.WATER_CREATURE, Mosasaurus::createAttributes);
    public static final RegistrySupplier<EntityType<Nautilus>> NAUTILUS = registerFish("nautilus", Nautilus::new, 0.8f, 1);
    public static final RegistrySupplier<EntityType<Ornitholestes>> ORNITHOLESTES = registerDino("ornitholestes", Ornitholestes::new, 2.25f, 1.75f);
    public static final RegistrySupplier<EntityType<Pachycephalosaurus>> PACHYCEPHALOSAURUS = registerDino("pachycephalosaurus", Pachycephalosaurus::new, 1, 1.5f);
    public static final RegistrySupplier<EntityType<Pachyrhinosaurus>> PACHYRHINOSAURUS = registerDino("pachyrhinosaurus", Pachyrhinosaurus::new, 1.4f, 1.5f);
    public static final RegistrySupplier<EntityType<Parasaurolophus>> PARASAUROLOPHUS = registerDino("parasaurolophus", Parasaurolophus::new, 1.3f, 1.7f);
    public static final RegistrySupplier<EntityType<Phorusrhacos>> PHORUSRHACOS = registerDino("phorusrhacos", Phorusrhacos::new, 1.2f, 2f);
    public static final RegistrySupplier<EntityType<Platybelodon>> PLATYBELODON = registerDino("platybelodon", Platybelodon::new, 1.5f, 1.9f);
    public static final RegistrySupplier<EntityType<Plesiosaurus>> PLESIOSAURUS = registerAquatic("plesiosaurus", Plesiosaurus::new, 1.2f, 0.6f);
    public static final RegistrySupplier<EntityType<Postosuchus>> POSTOSUCHUS = registerDino("postosuchus", Postosuchus::new, 0.7f, 1f);
    public static final RegistrySupplier<EntityType<Protoceratops>> PROTOCERATOPS = registerDino("protoceratops", Protoceratops::new, 1.5f, 1.25f);
    public static final RegistrySupplier<EntityType<Psittacosaurus>> PSITTACOSAURUS = registerDino("psittacosaurus", Psittacosaurus::new, 1.5f, 1.25f);
    public static final RegistrySupplier<EntityType<Pteranodon>> PTERANODON = registerDino("pteranodon", Pteranodon::new, 0.7f, 1f, MobCategory.CREATURE, PrehistoricFlying::createAttributes);
    public static final RegistrySupplier<EntityType<Quagga>> QUAGGA = registerDino("quagga", Quagga::new, 1.3964844f, 1.6f);
    public static final RegistrySupplier<EntityType<Quetzalcoatlus>> QUETZALCOATLUS = registerDino("quetzalcoatlus", Quetzalcoatlus::new, 1f, 2f, MobCategory.CREATURE, PrehistoricFlying::createAttributes);
    public static final RegistrySupplier<EntityType<Sarcosuchus>> SARCOSUCHUS = registerDino("sarcosuchus", Sarcosuchus::new, 2, 1);
    public static final RegistrySupplier<EntityType<Sauropelta>> SAUROPELTA = registerDino("sauropelta", Sauropelta::new, 1.3f, 1.5f);
    public static final RegistrySupplier<EntityType<ShovelnoseSturgeon>> SHOVELNOSE_STURGEON = registerFish("shovelnose_sturgeon", ShovelnoseSturgeon::new, 1.4f, 0.5f);
    public static final RegistrySupplier<EntityType<Smilodon>> SMILODON = registerDino("smilodon", Smilodon::new, 1.2f, 1.4f);
    public static final RegistrySupplier<EntityType<Spinosaurus>> SPINOSAURUS = registerDino("spinosaurus", Spinosaurus::new, 1.3f, 1.5f);
    public static final RegistrySupplier<EntityType<Stegosaurus>> STEGOSAURUS = registerDino("stegosaurus", Stegosaurus::new, 1.4f, 1.8f);
    public static final RegistrySupplier<EntityType<Tenontosaurus>> TENONTOSAURUS = registerDino("tenontosaurus", Tenontosaurus::new, 0.9f, 1.25f);
    public static final RegistrySupplier<EntityType<Therizinosaurus>> THERIZINOSAURUS = registerDino("therizinosaurus", Therizinosaurus::new, 1.1f, 1.5f);
    public static final RegistrySupplier<EntityType<Tiktaalik>> TIKTAALIK = registerAquatic("tiktaalik", Tiktaalik::new, 1.7f, 0.4f);
    public static final RegistrySupplier<EntityType<Titanis>> TITANIS = registerDino("titanis", Titanis::new, 1.3f, 2f);
    public static final RegistrySupplier<EntityType<Triceratops>> TRICERATOPS = registerDino("triceratops", Triceratops::new, 1.3f, 1.8f);
    public static final RegistrySupplier<EntityType<Tyrannosaurus>> TYRANNOSAURUS = registerDino("tyrannosaurus", Tyrannosaurus::new, 1.1f, 1.75f);
    public static final RegistrySupplier<EntityType<Utahraptor>> UTAHRAPTOR = registerDino("utahraptor", Utahraptor::new, 0.95f, 1.4f);
    public static final RegistrySupplier<EntityType<Velociraptor>> VELOCIRAPTOR = registerDino("velociraptor", Velociraptor::new, 1.6f, 1.5f);
    public static final RegistrySupplier<EntityType<WhiteSturgeon>> WHITE_STURGEON = registerFish("white_sturgeon", WhiteSturgeon::new, 2.1f, 0.5f);
    public static final RegistrySupplier<EntityType<Dicranurus>> DICRANURUS = registerDino("dicranurus", Dicranurus::new, 0.8f, 0.3f);
    public static final RegistrySupplier<EntityType<Lonchodomas>> LONCHODOMAS = registerDino("lonchodomas", Lonchodomas::new, 0.8f, 0.3f);
    public static final RegistrySupplier<EntityType<Scotoharpes>> SCOTOHARPES = registerDino("scotoharpes", Scotoharpes::new, 0.8f, 0.3f);
    public static final RegistrySupplier<EntityType<Walliserops>> WALLISEROPS = registerDino("walliserops", Walliserops::new, 0.8f, 0.3f);

    public static final RegistrySupplier<EntityType<DinosaurEgg>> DINOSAUR_EGG = register("dinosaur_egg",
            () -> EntityType.Builder.of(DinosaurEgg::new, MobCategory.CREATURE).sized(0.5F, 0.6F));
    public static final RegistrySupplier<EntityType<ThrownBirdEgg>> THROWN_BIRD_EGG = registerMisc("thrown_bird_egg", ThrownBirdEgg::new, 0.25f, 0.25f, 4, 10);

    public static final RegistrySupplier<EntityType<Failuresaurus>> FAILURESAURUS = register("failuresaurus",
            () -> EntityType.Builder.of(Failuresaurus::new, MobCategory.MONSTER).sized(0.9f, 1));
    public static final RegistrySupplier<EntityType<TarSlime>> TAR_SLIME = register("tar_slime",
            () -> EntityType.Builder.of(TarSlime::new, MobCategory.MONSTER).sized(2.04f, 2.04f));
    public static final RegistrySupplier<EntityType<Anubite>> ANUBITE = register("anubite",
            () -> EntityType.Builder.of(Anubite::new, MobCategory.MONSTER).sized(1, 2.3f).fireImmune());
    public static final RegistrySupplier<EntityType<AnuBoss>> ANU_BOSS = register("anu_boss",
            () -> EntityType.Builder.of(AnuBoss::new, MobCategory.MONSTER).sized(1, 1.8f).fireImmune().clientTrackingRange(64));
    public static final RegistrySupplier<EntityType<AnuDead>> ANU_DEAD = register("anu_dead",
            () -> EntityType.Builder.of(AnuDead::new, MobCategory.MONSTER).sized(1.8f, 0.8f).fireImmune());
    public static final RegistrySupplier<EntityType<AnuTotem>> ANU_TOTEM = registerMisc("anu_totem", AnuTotem::new, 0.9f, 1.8f, 5, 20);
    public static final RegistrySupplier<EntityType<SentryPiglin>> SENTRY_PIGLIN = register("sentry_piglin",
            () -> EntityType.Builder.of(SentryPiglin::new, MobCategory.MONSTER).sized(0.8f, 2).fireImmune());

    public static final RegistrySupplier<EntityType<Poster>> POSTER = registerMisc("poster", Poster::new, 0.5f, 0.5f, 10, Integer.MAX_VALUE);

    public static final RegistrySupplier<EntityType<StoneTablet>> STONE_TABLET = registerMisc("stone_tablet", StoneTablet::new, 0.5f, 0.5f, 10, Integer.MAX_VALUE);

    public static final RegistrySupplier<EntityType<LaserPointEntity>> LASER_POINT = registerMisc("laser_point", LaserPointEntity::new, 0.2f, 0.2f, 10, 3);

    public static final RegistrySupplier<EntityType<Javelin>> JAVELIN = registerMisc("javelin", Javelin::new, 0.5f, 0.5f, 4, 20);
    public static final RegistrySupplier<EntityType<AncientLightningBolt>> ANCIENT_LIGHTNING_BOLT = register("ancient_lightning_bolt",
            () -> EntityType.Builder.of(AncientLightningBolt::new, MobCategory.MISC).noSave().sized(0, 0).clientTrackingRange(16).updateInterval(Integer.MAX_VALUE));

    public static final RegistrySupplier<EntityType<FriendlyPiglin>> FRIENDLY_PIGLIN = register("friendly_piglin",
            () -> EntityType.Builder.of(FriendlyPiglin::new, MobCategory.MONSTER).sized(0.6f, 1.95f).fireImmune().clientTrackingRange(8));
    public static final RegistrySupplier<EntityType<PrehistoricSkeleton>> SKELETON = registerMisc("skeleton", PrehistoricSkeleton::new, 1, 1, 10, 3);

    private static <T extends Entity> RegistrySupplier<EntityType<T>> register(String key, Supplier<EntityType.Builder<T>> builder) {
        return ENTITIES.register(key, () -> builder.get().build(key));
    }

    private static <T extends Entity> RegistrySupplier<EntityType<T>> registerMisc(String name, EntityType.EntityFactory<T> factory, float width, float height, int trackRange, int updateInterval) {
        return register(name, () -> EntityType.Builder.of(factory, MobCategory.MISC).sized(width, height).clientTrackingRange(trackRange).updateInterval(updateInterval));
    }

    private static <T extends Entity> RegistrySupplier<EntityType<T>> registerDino(String name, EntityType.EntityFactory<T> factory, float width, float height, MobCategory category, Supplier<AttributeSupplier.Builder> attributes) {
        var entity = register(name, () -> EntityType.Builder.of(factory, category).sized(width, height).clientTrackingRange(8));
        ATTRIBUTES.put(entity, attributes);
        return entity;
    }

    private static <T extends Entity> RegistrySupplier<EntityType<T>> registerDino(String name, EntityType.EntityFactory<T> factory, float width, float height) {
        return registerDino(name, factory, width, height, MobCategory.CREATURE, Prehistoric::createAttributes);
    }

    private static <T extends Entity> RegistrySupplier<EntityType<T>> registerAquatic(String name, EntityType.EntityFactory<T> factory, float width, float height) {
        return registerDino(name, factory, width, height, MobCategory.WATER_CREATURE, Prehistoric::createAttributes);
    }

    private static <T extends Entity> RegistrySupplier<EntityType<T>> registerFish(String name, EntityType.EntityFactory<T> factory, float width, float height) {
        return registerDino(name, factory, width, height, MobCategory.WATER_CREATURE, PrehistoricFish::createAttributes);
    }

    public static void register() {
        ENTITIES.register();
        //Custom attributes for some mobs
        for (Map.Entry<RegistrySupplier<?>, Supplier<AttributeSupplier.Builder>> entry : ATTRIBUTES.entrySet()) {
            EntityAttributeRegistry.register((Supplier<? extends EntityType<? extends LivingEntity>>) entry.getKey(), entry.getValue());
        }
        EntityAttributeRegistry.register(QUAGGA, AbstractChestedHorse::createBaseChestedHorseAttributes);

        EntityAttributeRegistry.register(LASER_POINT, LaserPointEntity::createAttributes);
        EntityAttributeRegistry.register(ANUBITE, Anubite::createAttributes);
        EntityAttributeRegistry.register(ANU_BOSS, AnuBoss::createAttributes);
        EntityAttributeRegistry.register(ANU_DEAD, AnuDead::createAttributes);
        EntityAttributeRegistry.register(ANU_TOTEM, AnuTotem::createAttributes);
        EntityAttributeRegistry.register(SENTRY_PIGLIN, SentryPiglin::createAttributes);
        EntityAttributeRegistry.register(TAR_SLIME, TarSlime::createAttributes);
        EntityAttributeRegistry.register(FRIENDLY_PIGLIN, FriendlyPiglin::createAttributes);
        EntityAttributeRegistry.register(FAILURESAURUS, Failuresaurus::createAttributes);
        EntityAttributeRegistry.register(DINOSAUR_EGG, DinosaurEgg::createAttributes);
    }
}

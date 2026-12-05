package com.github.teamfossilsarcheology.fossil.datafixers;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

import java.util.Map;
import java.util.function.Supplier;

public class V0 extends NamespacedSchema {
    public V0(int versionKey, Schema parent) {
        super(versionKey, parent);
    }

    protected static TypeTemplate equipment(Schema schema) {
        return DSL.optionalFields("ArmorItems", DSL.list(References.ITEM_STACK.in(schema)), "HandItems", DSL.list(References.ITEM_STACK.in(schema)));
    }

    private static void registerMob(Schema schema, Map<String, Supplier<TypeTemplate>> map, String name) {
        schema.register(map, "fossil:" + name, () -> equipment(schema));
    }

    private static void registerContainer(Schema schema, Map<String, Supplier<TypeTemplate>> map, String name) {
        schema.register(map, "fossil:" + name, () -> DSL.optionalFields("Items", DSL.list(References.ITEM_STACK.in(schema))));
    }

    private static void registerContainerWithFuel(Schema schema, Map<String, Supplier<TypeTemplate>> map, String name) {
        schema.register(map, "fossil:" + name, () -> DSL.optionalFields(
                "Items", DSL.list(References.ITEM_STACK.in(schema)),
                "FuelItem", DSL.list(References.ITEM_STACK.in(schema))));
    }

    @Override
    public void registerTypes(Schema schema, Map<String, Supplier<TypeTemplate>> entityTypes, Map<String, Supplier<TypeTemplate>> blockEntityTypes) {
        super.registerTypes(schema, entityTypes, blockEntityTypes);
        schema.registerType(false, References.ADVANCEMENTS, DSL::remainder);
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerBlockEntities(schema);
        registerContainer(schema, map, "analyzer");
        registerContainer(schema, map, "feeder");
        registerContainer(schema, map, "sifter");
        registerContainerWithFuel(schema, map, "worktable");
        registerContainerWithFuel(schema, map, "culture_vat");
        return map;
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        registerMob(schema, map, "acrocanthosaurus");
        registerMob(schema, map, "alligator_gar");
        registerMob(schema, map, "allosaurus");
        registerMob(schema, map, "ankylosaurus");
        registerMob(schema, map, "aquilolamna");
        registerMob(schema, map, "arthropleura");
        registerMob(schema, map, "beluga_sturgeon");
        registerMob(schema, map, "brachiosaurus");
        registerMob(schema, map, "ceratosaurus");
        registerMob(schema, map, "citipati");
        registerMob(schema, map, "coelacanth");
        registerMob(schema, map, "compsognathus");
        registerMob(schema, map, "confuciusornis");
        registerMob(schema, map, "crassigyrinus");
        registerMob(schema, map, "deinonychus");
        registerMob(schema, map, "desmatosuchus");
        registerMob(schema, map, "dilophosaurus");
        registerMob(schema, map, "dimetrodon");
        registerMob(schema, map, "dimorphodon");
        registerMob(schema, map, "diplocaulus");
        registerMob(schema, map, "diplodocus");
        registerMob(schema, map, "dodo");
        registerMob(schema, map, "dryosaurus");
        registerMob(schema, map, "edaphosaurus");
        registerMob(schema, map, "elasmotherium");
        registerMob(schema, map, "falcarius");
        registerMob(schema, map, "gallimimus");
        registerMob(schema, map, "gastonia");
        registerMob(schema, map, "gastornis");
        registerMob(schema, map, "henodus");
        registerMob(schema, map, "hybodus");
        registerMob(schema, map, "ichthyosaurus");
        registerMob(schema, map, "kelenken");
        registerMob(schema, map, "liopleurodon");
        registerMob(schema, map, "longnose_gar");
        registerMob(schema, map, "mammoth");
        registerMob(schema, map, "megalania");
        registerMob(schema, map, "megaloceros");
        registerMob(schema, map, "megalodon");
        registerMob(schema, map, "megalograptus");
        registerMob(schema, map, "meganeura");
        registerMob(schema, map, "mosasaurus");
        registerMob(schema, map, "nautilus");
        registerMob(schema, map, "ornitholestes");
        registerMob(schema, map, "pachycephalosaurus");
        registerMob(schema, map, "pachyrhinosaurus");
        registerMob(schema, map, "parasaurolophus");
        registerMob(schema, map, "phorusrhacos");
        registerMob(schema, map, "platybelodon");
        registerMob(schema, map, "plesiosaurus");
        registerMob(schema, map, "postosuchus");
        registerMob(schema, map, "protoceratops");
        registerMob(schema, map, "psittacosaurus");
        registerMob(schema, map, "pteranodon");
        registerMob(schema, map, "quagga");
        registerMob(schema, map, "quetzalcoatlus");
        registerMob(schema, map, "sarcosuchus");
        registerMob(schema, map, "sauropelta");
        registerMob(schema, map, "shovelnose_sturgeon");
        registerMob(schema, map, "smilodon");
        registerMob(schema, map, "spinosaurus");
        registerMob(schema, map, "stegosaurus");
        registerMob(schema, map, "sturgeon");
        registerMob(schema, map, "tenontosaurus");
        registerMob(schema, map, "therizinosaurus");
        registerMob(schema, map, "tiktaalik");
        registerMob(schema, map, "titanis");
        registerMob(schema, map, "triceratops");
        registerMob(schema, map, "tyrannosaurus");
        registerMob(schema, map, "utahraptor");
        registerMob(schema, map, "velociraptor");
        registerMob(schema, map, "white_sturgeon");
        registerMob(schema, map, "dicranurus");
        registerMob(schema, map, "lonchodomas");
        registerMob(schema, map, "scotoharpes");
        registerMob(schema, map, "walliserops");

        schema.registerSimple(map, "fossil:toy_ball");
        schema.registerSimple(map, "fossil:toy_tethered_log");
        schema.registerSimple(map, "fossil:toy_scratching_post");

        schema.registerSimple(map, "fossil:dinosaur_egg");

        registerMob(schema, map, "failuresaurus");
        registerMob(schema, map, "tar_slime");
        registerMob(schema, map, "anubite");
        registerMob(schema, map, "anu_boss");
        schema.registerSimple(map, "fossil:anu_dead");
        schema.registerSimple(map, "fossil:anu_totem");
        registerMob(schema, map, "sentry_piglin");

        schema.registerSimple(map, "fossil:stone_tablet");
        schema.registerSimple(map, "fossil:laser_point");
        schema.registerSimple(map, "fossil:javelin");
        registerMob(schema, map, "friendly_piglin");
        schema.registerSimple(map, "fossil:skeleton");
        return map;
    }
}

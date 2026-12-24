package com.github.teamfossilsarcheology.fossil.datafixers;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.mojang.datafixers.*;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.fixes.References;

import java.util.List;
import java.util.stream.Stream;

/**
 * Updates the variants of prehistoric mobs that were saved before version 10:
 * <p>
 * Previously the active variant was saved in a top level "VariantId" tag. If no entry in "Variants" has that id it is
 * moved into a new entry with the "permanent" condition
 * <p>
 * All date variants without the "Permanent" tag are old variants and those were always permanent so that is set
 */
public class PrehistoricVariantFix extends DataFix {
    private static final String NAMESPACE = FossilMod.MOD_ID + ":";

    public PrehistoricVariantFix(Schema outputSchema, boolean changesType) {
        super(outputSchema, changesType);
    }

    @Override
    protected TypeRewriteRule makeRule() {
        OpticFinder<? extends Pair<?, ?>> choiceFinder = DSL.typeFinder(getInputSchema().findChoiceType(References.ENTITY));
        return fixTypeEverywhereTyped("PrehistoricVariantFix", getInputSchema().getType(References.ENTITY),
                typed -> isFossilEntity(typed, choiceFinder) ? typed.update(DSL.remainderFinder(), PrehistoricVariantFix::fixVariants) : typed);
    }

    private static boolean isFossilEntity(Typed<?> typed, OpticFinder<? extends Pair<?, ?>> choiceFinder) {
        return typed.getOptional(choiceFinder).filter(pair -> pair.getFirst() instanceof String id && id.startsWith(NAMESPACE)).isPresent();
    }

    private static Dynamic<?> fixVariants(Dynamic<?> dynamic) {
        String variantId = dynamic.get("VariantId").asString("");
        List<? extends Dynamic<?>> oldVariants = dynamic.get("Variants").asStream().toList();
        if (oldVariants.isEmpty() && variantId.isBlank()) {
            return dynamic.remove("VariantId");
        }
        Stream<Dynamic<?>> variants = oldVariants.stream().map(PrehistoricVariantFix::fixDate);
        if (!variantId.isBlank() && oldVariants.stream().noneMatch(variant -> variantId.equals(variant.get("VariantId").asString("")))) {
            Dynamic<?> permanent = dynamic.emptyMap().set("VariantConditionId", dynamic.createString("permanent"))
                    .set("VariantId", dynamic.createString(variantId));
            variants = Stream.concat(variants, Stream.of(permanent));
        }
        return dynamic.remove("VariantId").set("Variants", dynamic.createList(variants));
    }

    private static Dynamic<?> fixDate(Dynamic<?> variant) {
        if (!"date".equals(variant.get("VariantConditionId").asString("")) || variant.get("Permanent").result().isPresent()) {
            return variant;
        }
        return variant.set("Permanent", variant.createBoolean(true));
    }
}

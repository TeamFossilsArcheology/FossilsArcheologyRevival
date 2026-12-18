package com.github.teamfossilsarcheology.fossil.datafixers;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.fixes.NamedEntityFix;
import net.minecraft.util.datafix.fixes.References;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

/**
 * Failuresaurus variants used to be an enum ("DODO", "FISH", ...) and are now data driven resource locations ("fossil:dodo", "fossil:fish", ...)
 */
public class FailuresaurusVariantFix extends NamedEntityFix {

    public FailuresaurusVariantFix(Schema outputSchema, boolean changesType) {
        super(outputSchema, changesType, "FailuresaurusVariantFix", References.ENTITY, "fossil:failuresaurus");
    }

    @Override
    protected @NotNull Typed<?> fix(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), FailuresaurusVariantFix::fixVariant);
    }

    private static Dynamic<?> fixVariant(Dynamic<?> dynamic) {
        String variant = dynamic.get("Variant").asString("");
        if (variant.isEmpty() || variant.indexOf(':') != -1) {
            return dynamic;
        }
        return dynamic.set("Variant", dynamic.createString("fossil:" + variant.toLowerCase(Locale.ROOT)));
    }
}

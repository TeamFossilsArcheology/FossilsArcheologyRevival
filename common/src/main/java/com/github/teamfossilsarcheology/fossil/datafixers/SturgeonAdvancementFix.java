package com.github.teamfossilsarcheology.fossil.datafixers;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.fixes.References;

public class SturgeonAdvancementFix extends DataFix {
    public SturgeonAdvancementFix(Schema outputSchema, boolean changesType) {
        super(outputSchema, changesType);
    }

    @Override
    protected TypeRewriteRule makeRule() {
        Type<?> type = getInputSchema().getType(References.ADVANCEMENTS);
        return fixTypeEverywhereTyped(
                "SturgeonAdvancementFix",
                type,
                typed -> typed.updateTyped(DSL.remainderFinder(), json -> {
                    Dynamic<?> allAdvancements = json.get(DSL.remainderFinder());
                    if (allAdvancements.get("fossil:fossil/all_eggs").result().isPresent()) {
                        Dynamic<?> adv = allAdvancements.get("fossil:fossil/all_eggs").result().get();
                        Dynamic<?> criteria = adv.get("criteria").orElseEmptyMap();
                        if (criteria.get("fossil:sturgeon").result().isPresent()) {
                            criteria = criteria.set("fossil:white_sturgeon", criteria.get("fossil:sturgeon").result().get());
                            criteria = criteria.remove("fossil:sturgeon");
                            adv = adv.set("criteria", criteria);
                            allAdvancements = allAdvancements.set("fossil:fossil/all_eggs", adv);
                            json = json.set(DSL.remainderFinder(), allAdvancements);
                        }
                    }
                    return json;
                })
        );
    }
}

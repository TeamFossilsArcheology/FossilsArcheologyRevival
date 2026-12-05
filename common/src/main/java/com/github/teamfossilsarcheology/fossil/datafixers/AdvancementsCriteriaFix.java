package com.github.teamfossilsarcheology.fossil.datafixers;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.google.gson.JsonPrimitive;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.fixes.References;

import java.util.Map;

public class AdvancementsCriteriaFix extends DataFix {
    public AdvancementsCriteriaFix(Schema outputSchema, boolean changesType) {
        super(outputSchema, changesType);
    }

    @Override
    protected TypeRewriteRule makeRule() {
        Type<?> type = getInputSchema().getType(References.ADVANCEMENTS);
        //Type<Pair<String, String>> type2 = DSL.named(References.ENTITY_NAME.typeName(), NamespacedSchema.namespacedString());
        //"fossil:all_eggs"
        //Type<?> t1 = type.findFieldType("fossil:fossil/all_eggs");
        //OpticFinder<?> t = type.findField("fossil:fossil/all_eggs");
        //Type<?> t2 = t1.findFieldType("criteria");
        //OpticFinder<?> op = DSL.fieldFinder("fossil:fossil/all_eggs", t1);
        //OpticFinder<?> op2 = DSL.fieldFinder("criteria", t2);
        //OpticFinder<?> op3 = t1.findField("criteria");
        return fixTypeEverywhereTyped(
                "AdvancementsCriteriaFix",
                type,
                typed -> typed.updateTyped(DSL.remainderFinder(), json -> {
                    Dynamic<?> allAdvancements = json.get(DSL.remainderFinder());
                    allAdvancements = updateKey(allAdvancements, "fossil:fossil/all_embryos");
                    allAdvancements = updateKey(allAdvancements, "fossil:fossil/all_eggs");
                    return json.set(DSL.remainderFinder(), allAdvancements);
                })
        );
    }

    private Dynamic<?> updateKey(Dynamic<?> allAdvancements, String name) {
        if (allAdvancements.get(name).result().isPresent()) {
            boolean dirty = false;
            Dynamic<?> adv = allAdvancements.get(name).result().get();
            Dynamic<?> criteria = adv.get("criteria").orElseEmptyMap();
            for (Map.Entry<? extends Dynamic<?>, ? extends Dynamic<?>> entry : criteria.getMapValues().result().get().entrySet()) {
                if (entry.getKey().getValue() instanceof JsonPrimitive jsonPrimitive) {
                    String key = jsonPrimitive.getAsString();
                    if (!key.contains(":")) {
                        criteria = criteria.set(FossilMod.MOD_ID + ":" + key, entry.getValue());
                        criteria = criteria.remove(key);
                        dirty = true;
                    }
                }
            }
            if (dirty) {
                return allAdvancements.set(name, adv.set("criteria", criteria));
            }
        }
        return allAdvancements;
    }
}

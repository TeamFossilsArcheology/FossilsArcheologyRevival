package com.github.teamfossilsarcheology.fossil.datafixers;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

import java.util.Arrays;
import java.util.Optional;

public class ItemBoneFix extends DataFix {
    private static final String[] OLD_BONES = new String[]{"fossil:bone_arm", "fossil:bone_foot", "fossil:bone_leg", "fossil:bone_ribcage", "fossil:bone_tail", "fossil:bone_vertebrae"};

    public ItemBoneFix(Schema outputSchema, boolean changesType) {
        super(outputSchema, changesType);
    }

    @Override
    public TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        Type<Pair<String, String>> type2 = DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString());
        OpticFinder<Pair<String, String>> opticFinder = DSL.fieldFinder("id", type2);
        return this.fixTypeEverywhereTyped(
                "ItemBoneFix",
                type,
                typed -> {
                    Optional<Pair<String, String>> optional = typed.getOptional(opticFinder);
                    if (optional.isPresent()) {
                        String string = optional.get().getSecond();
                        if (string != null && Arrays.stream(OLD_BONES).anyMatch(string::contains)) {
                            return typed.update(opticFinder, type2, pair -> Pair.of(References.ITEM_NAME.typeName(), "minecraft:bone"));
                        }
                    }
                    return typed;
                }
        );
    }
}

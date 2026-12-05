package com.github.teamfossilsarcheology.fossil.datafixers;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TaggedChoice;
import com.mojang.datafixers.util.Pair;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

import java.util.Map;

public class SturgeonRenameFix extends DataFix {
    public static final Map<String, String> RENAMED_ITEMS = ImmutableMap.<String, String>builder()
            .put("fossil:sturgeon_dna", "fossil:white_sturgeon_dna")
            .put("fossil:meat_sturgeon", "fossil:meat_white_sturgeon")
            .put("fossil:cooked_sturgeon", "fossil:cooked_white_sturgeon")
            .put("fossil:spawn_egg_sturgeon", "fossil:spawn_egg_white_sturgeon")
            .put("fossil:egg_item_sturgeon", "fossil:egg_item_white_sturgeon")
            .put("fossil:bucket_item_sturgeon", "fossil:bucket_item_white_sturgeon")
            .build();
    public static final Map<String, String> RENAMED_RECIPES = ImmutableMap.<String, String>builder()
            .put("fossil:culture_vat/sturgeon_dna", "fossil:culture_vat/white_sturgeon_dna")
            .put("fossil:cooked_sturgeon", "fossil:cooked_white_sturgeon")
            .put("fossil:cooked_sturgeon_from_campfire_cooking", "fossil:cooked_white_sturgeon_from_campfire_cooking")
            .put("fossil:cooked_sturgeon_from_smoking", "fossil:cooked_white_sturgeon_from_smoking")
            .build();
    public static final Map<String, String> RENAMED_ADVANCEMENTS = ImmutableMap.<String, String>builder()
            .put("fossil:recipes/fossil.fa_mob_item_tab/cooked_sturgeon", "fossil:recipes/fossil.fa_mob_item_tab/cooked_white_sturgeon")
            .put("fossil:recipes/fossil.fa_mob_item_tab/cooked_sturgeon_from_campfire_cooking", "fossil:recipes/fossil.fa_mob_item_tab/cooked_white_sturgeon_from_campfire_cooking")
            .put("fossil:recipes/fossil.fa_mob_item_tab/cooked_sturgeon_from_smoking", "fossil:recipes/fossil.fa_mob_item_tab/cooked_white_sturgeon_from_smoking")
            .build();

    public SturgeonRenameFix(Schema outputSchema, boolean changesType) {
        super(outputSchema, changesType);
    }

    @Override
    public TypeRewriteRule makeRule() {
        TaggedChoice.TaggedChoiceType<String> inputType = (TaggedChoice.TaggedChoiceType<String>) getInputSchema().findChoiceType(References.ENTITY);
        TaggedChoice.TaggedChoiceType<String> outputType = (TaggedChoice.TaggedChoiceType<String>) getOutputSchema().findChoiceType(References.ENTITY);
        Type<Pair<String, String>> entityName = DSL.named(References.ENTITY_NAME.typeName(), NamespacedSchema.namespacedString());

        return TypeRewriteRule.seq(
                fixTypeEverywhere(
                        "SturgeonRenameFix", inputType, outputType, dynamicOps -> pair -> {
                            if (pair.getFirst().equals("fossil:sturgeon")) {
                                return pair.mapFirst(s -> "fossil:white_sturgeon");
                            }
                            return pair;
                        }
                ),
                fixTypeEverywhere(
                        "SturgeonRenameFix for entity name", entityName, dynamicOps -> pair -> {
                            if (pair.getSecond().equals("fossil:sturgeon")) {
                                return pair.mapSecond(s -> "fossil:white_sturgeon");
                            }
                            return pair;
                        }
                )
        );
    }
}

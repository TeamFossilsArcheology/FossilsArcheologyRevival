package com.github.teamfossilsarcheology.fossil.datafixers;

import com.github.teamfossilsarcheology.fossil.block.custom_blocks.InvisibleLeavesBlock;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.fixes.References;

/**
 * Replaces the removed fossil:invisible_leaves (used to connect diagonal leaves) with air, or water if it was waterlogged.
 * Not really needed because the {@link InvisibleLeavesBlock} will delete themselves but I wanted to write more DataFixers
 */
public class InvisibleLeavesFix extends DataFix {
    private static final String INVISIBLE_LEAVES = "fossil:invisible_leaves";

    public InvisibleLeavesFix(Schema outputSchema, boolean changesType) {
        super(outputSchema, changesType);
    }

    @Override
    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("InvisibleLeavesFix", getInputSchema().getType(References.BLOCK_STATE),
                typed -> typed.update(DSL.remainderFinder(), InvisibleLeavesFix::fixBlockState));
    }

    private static Dynamic<?> fixBlockState(Dynamic<?> dynamic) {
        if (!INVISIBLE_LEAVES.equals(dynamic.get("Name").asString(""))) {
            return dynamic;
        }
        boolean waterlogged = "true".equals(dynamic.get("Properties").get("waterlogged").asString("false"));
        if (waterlogged) {
            return dynamic.emptyMap()
                    .set("Name", dynamic.createString("minecraft:water"))
                    .set("Properties", dynamic.emptyMap().set("level", dynamic.createString("0")));
        }
        return dynamic.emptyMap().set("Name", dynamic.createString("minecraft:air"));
    }
}

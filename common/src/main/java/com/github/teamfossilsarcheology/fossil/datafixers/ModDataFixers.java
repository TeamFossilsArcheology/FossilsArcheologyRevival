package com.github.teamfossilsarcheology.fossil.datafixers;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.DataFixerBuilder;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.*;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiFunction;
import java.util.function.UnaryOperator;

public class ModDataFixers {
    private static final BiFunction<Integer, Schema, Schema> SAME = Schema::new;
    private static final BiFunction<Integer, Schema, Schema> SAME_NAMESPACED = NamespacedSchema::new;
    private static final String DATA_KEY = FossilMod.MOD_ID + "_data_version";
    private static DataFixer dataFixer;

    public static void register() {
        try {
            Schema baseScheme = DataFixers.getDataFixer().getSchema(DataFixUtils.makeKey(SharedConstants.getCurrentVersion().getDataVersion().getVersion()));
            DataFixerBuilder builder = new DataFixerBuilder(FossilMod.DATA_FIXER_VERSION);
            addFixers(builder, baseScheme);

            ExecutorService executor = Executors.newSingleThreadExecutor(new ThreadFactoryBuilder().setNameFormat("Fossil Datafixer").setDaemon(true).setPriority(1).build());
            dataFixer = builder.buildOptimized(Set.of(References.LEVEL, References.PLAYER, References.CHUNK, References.HOTBAR,
                    References.OPTIONS, References.STRUCTURE, References.STATS, References.SAVED_DATA, References.ADVANCEMENTS,
                    References.POI_CHUNK, References.WORLD_GEN_SETTINGS, References.ENTITY_CHUNK), executor);
        } catch (Exception e) {
            FossilMod.LOGGER.error("Failed to build DataFixer", e);
        }
    }

    public static <T extends JsonElement> Dynamic<T> injectDataFixers(DataFixTypes type, Dynamic<T> dynamic) {
        if (dataFixer != null) {
            int modDataVersion = dynamic.get(DATA_KEY).asInt(0);
            dynamic = type.update(dataFixer, dynamic, modDataVersion, FossilMod.DATA_FIXER_VERSION);
        }
        return dynamic.remove(DATA_KEY);
    }

    public static CompoundTag injectDataFixers(DataFixTypes type, CompoundTag compoundTag) {
        if (dataFixer != null) {
            int modDataVersion = compoundTag.getInt(DATA_KEY);
            return (CompoundTag) type.update(dataFixer, new Dynamic<>(NbtOps.INSTANCE, compoundTag), modDataVersion, FossilMod.DATA_FIXER_VERSION).getValue();
        }
        return compoundTag;
    }

    public static void writeModDataVersion(JsonObject jsonObject) {
        jsonObject.addProperty(DATA_KEY, FossilMod.DATA_FIXER_VERSION);
    }

    public static void writeModDataVersion(CompoundTag compoundTag) {
        compoundTag.putInt(DATA_KEY, FossilMod.DATA_FIXER_VERSION);
    }

    private static void addFixers(DataFixerBuilder builder, Schema baseScheme) {
        Schema schemaV0 = builder.addSchema(0, (integer, schema) -> new V0(0, baseScheme));
        builder.addFixer(new AddNewChoices(schemaV0, "Add Containers", References.BLOCK_ENTITY));
        Schema schemaV1 = builder.addSchema(1, SAME);
        builder.addFixer(new AddNewChoices(schemaV1, "Add Mobs", References.ENTITY));
        // Add namespace to some advancement criteria
        builder.addFixer(new AdvancementsCriteriaFix(schemaV1, false));

        Schema schemaV2 = builder.addSchema(2, SAME_NAMESPACED);
        // Maps old bones to minecraft:bone
        builder.addFixer(new ItemBoneFix(schemaV2, true));
        // Maps old sturgeon to white_sturgeon
        builder.addFixer(ItemRenameFix.create(schemaV2, "sturgeon item renamer", createRenamer(SturgeonRenameFix.RENAMED_ITEMS)));
        builder.addFixer(new NamespacedTypeRenameFix(schemaV2, "sturgeon recipe renamer", References.RECIPE, createRenamer(SturgeonRenameFix.RENAMED_RECIPES)));
        builder.addFixer(new AdvancementsRenameFix(schemaV2, false, "sturgeon recipe advancement renamer", createRenamer(SturgeonRenameFix.RENAMED_ADVANCEMENTS)));
        builder.addFixer(new SturgeonRenameFix(schemaV2, true));
        builder.addFixer(new SturgeonAdvancementFix(schemaV2, false));

        Schema schemaV3 = builder.addSchema(3, SAME_NAMESPACED);
        // Removes invisible leaves. Diagonal leaves are now connected without them
        builder.addFixer(new InvisibleLeavesFix(schemaV3, false));

        Schema schemaV4 = builder.addSchema(4, SAME_NAMESPACED);
        // Failuresaurus variants are now data driven resource locations
        builder.addFixer(new FailuresaurusVariantFix(schemaV4, false));

        Schema schemaV5 = builder.addSchema(5, SAME_NAMESPACED);
        // The active variant is now only saved in the variant list and date variants can be temporary
        builder.addFixer(new PrehistoricVariantFix(schemaV5, false));
    }

    private static UnaryOperator<String> createRenamer(Map<String, String> renameMap) {
        return string -> (String)renameMap.getOrDefault(string, string);
    }
}

package com.github.teamfossilsarcheology.fossil.datafixers;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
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
import net.minecraft.util.datafix.fixes.AddNewChoices;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.datafix.schemas.V102;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ModDataFixers {
    private static DataFixer dataFixer;

    public static void register() {
        try {
            Schema baseScheme = DataFixers.getDataFixer().getSchema(DataFixUtils.makeKey(SharedConstants.getCurrentVersion().getDataVersion().getVersion()));
            DataFixerBuilder builder = new DataFixerBuilder(FossilMod.DATA_FIXER_VERSION);
            addFixers(builder, baseScheme);

            ExecutorService executor = Executors.newSingleThreadExecutor(new ThreadFactoryBuilder().setNameFormat("Fossil Datafixer").setDaemon(true).setPriority(1).build());
            dataFixer = builder.build(executor);
        } catch (Exception e) {
            FossilMod.LOGGER.warn("DataFix failed");
        }
    }

    public static CompoundTag injectDataFixers(DataFixTypes type, CompoundTag compoundTag) {
        if (dataFixer != null) {
            int modDataVersion = compoundTag.getInt(FossilMod.MOD_ID + "_DataVersion");
            return (CompoundTag) dataFixer.update(type.getType(), new Dynamic<>(NbtOps.INSTANCE, compoundTag), modDataVersion, FossilMod.DATA_FIXER_VERSION).getValue();
        }
        return compoundTag;
    }

    public static void writeModDataVersion(CompoundTag compoundTag) {
        compoundTag.putInt(FossilMod.MOD_ID + "_DataVersion", FossilMod.DATA_FIXER_VERSION);
    }

    private static void addFixers(DataFixerBuilder builder, Schema baseScheme) {
        Schema schemaV0 = builder.addSchema(0, (integer, schema) -> new V0(0, baseScheme));
        builder.addFixer(new AddNewChoices(schemaV0, "Add Analyzer", References.BLOCK_ENTITY));

        // Maps old bones to minecraft:bone
        Schema schemaV1 = builder.addSchema(1, V102::new);
        builder.addFixer(new ItemBoneFix(schemaV1, true));
    }
}

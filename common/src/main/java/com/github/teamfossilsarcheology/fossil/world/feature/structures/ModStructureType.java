package com.github.teamfossilsarcheology.fossil.world.feature.structures;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import dev.architectury.registry.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;

public class ModStructureType {
    private static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(FossilMod.MOD_ID, Registries.STRUCTURE_TYPE);

    public static final StructureType<AnuCastleStructure> ANU_CASTLE = () -> AnuCastleStructure.CODEC;
    public static final StructureType<HellBoatStructure> HELL_BOAT = () -> HellBoatStructure.CODEC;
    public static final StructureType<TreasureRoomStructure> TREASURE_ROOM = () -> TreasureRoomStructure.CODEC;

    static {
        STRUCTURE_TYPES.register("anu_castle", () -> ANU_CASTLE);
        STRUCTURE_TYPES.register("hell_boat", () -> HELL_BOAT);
        STRUCTURE_TYPES.register("treasure_room", () -> TREASURE_ROOM);
    }

    public static void register() {
        STRUCTURE_TYPES.register();
    }
}

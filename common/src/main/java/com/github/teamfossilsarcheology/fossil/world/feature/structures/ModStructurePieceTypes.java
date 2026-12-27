package com.github.teamfossilsarcheology.fossil.world.feature.structures;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

public class ModStructurePieceTypes {
    private static final DeferredRegister<StructurePieceType> PIECE_TYPES = DeferredRegister.create(FossilMod.MOD_ID, Registries.STRUCTURE_PIECE);

    public static final RegistrySupplier<StructurePieceType> HELL_BOAT = PIECE_TYPES.register("hell_boat", () -> (StructurePieceType.StructureTemplateType) HellBoatPiece::new);
    public static final RegistrySupplier<StructurePieceType> TREASURE_ROOM = PIECE_TYPES.register("treasure_room", () -> (StructurePieceType.StructureTemplateType) TreasureRoomStructure.TreasureRoomPiece::new);

    public static void register() {
        PIECE_TYPES.register();
    }
}

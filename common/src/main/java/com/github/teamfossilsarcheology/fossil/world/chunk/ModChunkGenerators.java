package com.github.teamfossilsarcheology.fossil.world.chunk;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.mojang.serialization.Codec;
import dev.architectury.registry.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.chunk.ChunkGenerator;

public class ModChunkGenerators {
    private static final DeferredRegister<Codec<? extends ChunkGenerator>> CHUNK_GENERATORS = DeferredRegister.create(FossilMod.MOD_ID, Registries.CHUNK_GENERATOR);

    static {
        CHUNK_GENERATORS.register("treasure_room", () -> TreasureChunkGenerator.CODEC);
        CHUNK_GENERATORS.register("anu_lair", () -> AnuLairChunkGenerator.CODEC);
    }

    public static void register() {
        CHUNK_GENERATORS.register();
    }
}

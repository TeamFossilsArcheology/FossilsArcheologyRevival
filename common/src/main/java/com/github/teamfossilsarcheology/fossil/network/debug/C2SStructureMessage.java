package com.github.teamfossilsarcheology.fossil.network.debug;

import com.github.teamfossilsarcheology.fossil.client.gui.debug.instruction.Instruction;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricSwimming;
import com.github.teamfossilsarcheology.fossil.network.MessageHandler;
import com.mojang.datafixers.util.Pair;
import dev.architectury.networking.NetworkChannel;
import dev.architectury.networking.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class C2SStructureMessage {
    private final boolean onlyStructure;

    private C2SStructureMessage(FriendlyByteBuf buf) {
        this(buf.readBoolean());
    }

    public C2SStructureMessage(boolean onlyStructure) {
        this.onlyStructure = onlyStructure;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeBoolean(onlyStructure);
    }

    private void apply(Supplier<NetworkManager.PacketContext> contextSupplier) {
        contextSupplier.get().queue(() -> {
            if (!MessageHandler.canUseDebug(contextSupplier.get().getPlayer())) {
                return;
            }
            if (contextSupplier.get().getPlayer().level() instanceof ServerLevel serverLevel) {
                spawnTestStructure3(serverLevel, contextSupplier.get().getPlayer());
            }
        });
    }

    private static void spawnTestStructure2(ServerLevel level, Player player) {
        List<Pair<Prehistoric, Float>> toAdd = new ArrayList<>();
        for (PrehistoricEntityInfo info : PrehistoricEntityInfo.values()) {
            float pos = 0;
            if (info == PrehistoricEntityInfo.ACROCANTHOSAURUS) {
                pos = 7.8f;
            } else if (info == PrehistoricEntityInfo.DESMATOSUCHUS) {
                pos = 3;
            } else if (info == PrehistoricEntityInfo.FALCARIUS) {
                pos = 2.3f;
            } else if (info == PrehistoricEntityInfo.GASTONIA) {
                pos = 3;
            } else if (info == PrehistoricEntityInfo.HYBODUS) {
                pos = 1.1f;
            } else if (info == PrehistoricEntityInfo.MOSASAURUS) {
                pos = 8.9f;
            } else if (info == PrehistoricEntityInfo.SAUROPELTA) {
                pos = 3.9f;
            } else if (info == PrehistoricEntityInfo.TENONTOSAURUS) {
                pos = 4.05f;
            } else if (info == PrehistoricEntityInfo.TRICERATOPS) {
                pos = 4;
            } else if (info == PrehistoricEntityInfo.TYRANNOSAURUS) {
                pos = 7.8f;
            } else if (info == PrehistoricEntityInfo.UTAHRAPTOR) {
                pos = 4.3f;
            } else if (info == PrehistoricEntityInfo.VELOCIRAPTOR) {
                pos = 4.3f;
            }  else if (info == PrehistoricEntityInfo.DEINONYCHUS) {
                pos = 4.3f;
            }  else {
                continue;
            }
            Entity entity = info.entityType().create(level);
            if (entity instanceof Prehistoric prehistoric) {
                toAdd.add(Pair.of(prehistoric, pos));
            }
        }
        BlockState ironBlock = Blocks.IRON_BLOCK.defaultBlockState();
        BlockState jun = Blocks.REDSTONE_BLOCK.defaultBlockState();
        for (BlockPos blockPos : BlockPos.betweenClosed(0, 119, 0, toAdd.size() * 5 + 20, 119, 50)) {
            if ((blockPos.getX() + blockPos.getZ()) % 2 == 0) {
                level.setBlock(blockPos, ironBlock, 2);
            } else {
                level.setBlock(blockPos, jun, 2);
            }
        }
        //Collections.shuffle(toAdd);
        for (int i = 0; i < toAdd.size(); i++) {
            Pair<Prehistoric, Float> pair = toAdd.get(i);
            Prehistoric prehistoric = pair.getFirst();
            double xOffset = i * 5d + 3;
            List<Instruction> instructions = List.of(
                    new Instruction.TeleportTo(BlockPos.containing(xOffset, 120, 0), 0),
                    new Instruction.WalkTo(BlockPos.containing(xOffset, 120, 45)));
            prehistoric.finalizeSpawn(level, level.getCurrentDifficultyAt(prehistoric.blockPosition()), MobSpawnType.SPAWN_EGG, null, null);
            prehistoric.moveTo(xOffset, 120, pair.getSecond(), 0, 0);
            if (prehistoric instanceof PrehistoricSwimming swimming && !swimming.isAmphibious()) {
                swimming.setNoAi(true);
            } else {
                //prehistoric.getInstructionSystem().start(instructions, true, true);
                prehistoric.setNoAi(true);
            }
            if (prehistoric instanceof PrehistoricFlying flying) {
                flying.setNoAi(true);
            }
            prehistoric.tame(player);
            //prehistoric.sitSystem.setSitting(true);
            //prehistoric.setCurrentOrder(OrderType.STAY);
            prehistoric.getInstructionSystem().syncWithClients();
            level.addFreshEntity(prehistoric);

            //Egg
            /*DinosaurEgg egg = ModEntities.DINOSAUR_EGG.get().create(level);
            egg.moveTo(xOffset, 120, pair.getSecond() + 1, 0, 0);
            egg.setPrehistoricEntityInfo(prehistoric.info());
            level.addFreshEntity(egg);
            //Child
            Prehistoric child = (Prehistoric) prehistoric.info().entityType().create(level);
            child.finalizeSpawn(level, level.getCurrentDifficultyAt(child.blockPosition()), MobSpawnType.SPAWN_EGG, new Prehistoric.PrehistoricGroupData(0), null);
            child.moveTo(xOffset, 120, pair.getSecond() + 2, 0, 0);
            child.setNoAi(true);
            level.addFreshEntity(child);*/
            /*
            PrehistoricLeaping velociraptor = ModEntities.DEINONYCHUS.get().create(level);
            velociraptor.moveTo(xOffset, 120, 0, 0, 0);
            velociraptor.finalizeSpawn(level, level.getCurrentDifficultyAt(velociraptor.blockPosition()), MobSpawnType.SPAWN_EGG, null, null);
            velociraptor.startAttackRiding(prehistoric);
            velociraptor.startRiding(prehistoric, true);
            level.addFreshEntity(velociraptor);
            */
        }
    }

    public static void register(NetworkChannel channel) {
        channel.register(C2SStructureMessage.class, C2SStructureMessage::write, C2SStructureMessage::new, C2SStructureMessage::apply);
    }

    private static void spawnTestStructure(ServerLevel level, Player player) {
        int length = 0;
        List<Prehistoric> toAdd = new ArrayList<>();
        for (PrehistoricEntityInfo info : PrehistoricEntityInfo.values()) {
            Entity entity = info.entityType().create(level);
            if (entity instanceof Prehistoric prehistoric) {
                toAdd.add(prehistoric);
                length++;
            }
        }
        BlockState ironBlock = Blocks.JUNGLE_PLANKS.defaultBlockState();
        for (BlockPos blockPos : BlockPos.betweenClosed(0, 119, 0, length * 5 + 20, 119, 50)) {
            level.setBlock(blockPos, ironBlock, 2);
        }
        BlockState glass = Blocks.GLASS.defaultBlockState();
        for (BlockPos blockPos : BlockPos.betweenClosed(0, 120, 0, (int) (toAdd.size() * 5d + 3), 122, 0)) {
            level.setBlock(blockPos, glass, 2);
        }
        for (BlockPos blockPos : BlockPos.betweenClosed(0, 120, 0, (int) (toAdd.size() * 5d + 3), 122, 0)) {
            level.setBlock(blockPos, glass, 2);
        }
        for (int i = 0; i < toAdd.size(); i++) {
            Prehistoric prehistoric = toAdd.get(i);
            double xOffset = (i % 20) * 5d + 3;
            List<Instruction> instructions = List.of(new Instruction.Sleep(999999));
            prehistoric.finalizeSpawn(level, level.getCurrentDifficultyAt(prehistoric.blockPosition()), MobSpawnType.SPAWN_EGG, null, null);
            prehistoric.moveTo(xOffset, 120, i/20f * 10 + 3, 0, 0);
            prehistoric.disableCustomAI((byte) 1, false);
            prehistoric.disableCustomAI((byte) 2, true);
            prehistoric.disableCustomAI((byte) 3, true);
            prehistoric.getInstructionSystem().start(instructions, true, true);
            level.addFreshEntity(prehistoric);
        }
    }

    private static void spawnTestStructure3(ServerLevel level, Player onlyStructure) {
        int length = 0;
        List<Prehistoric> toAdd = new ArrayList<>();
        for (PrehistoricEntityInfo info : PrehistoricEntityInfo.values()) {
            Entity entity = info.entityType().create(level);
            if (entity instanceof Prehistoric prehistoric) {
                toAdd.add(prehistoric);
                length++;
            }
        }
        BlockState ironBlock = Blocks.JUNGLE_PLANKS.defaultBlockState();
        for (BlockPos blockPos : BlockPos.betweenClosed(0, 119, 0, length * 5 + 20, 119, 50)) {
            level.setBlock(blockPos, ironBlock, 2);
        }
        for (int i = 0; i < toAdd.size(); i++) {
            Prehistoric prehistoric = toAdd.get(i);
            double xOffset = i * 5d + 3;
            List<Instruction> instructions = List.of(
                    new Instruction.TeleportTo(BlockPos.containing(xOffset, 120, 0), 0),
                    new Instruction.WalkTo(BlockPos.containing(xOffset, 120, 45)));
            prehistoric.finalizeSpawn(level, level.getCurrentDifficultyAt(prehistoric.blockPosition()), MobSpawnType.SPAWN_EGG, null, null);
            prehistoric.moveTo(xOffset, 120, 0, 0, 0);
            if (prehistoric instanceof PrehistoricSwimming swimming && !swimming.isAmphibious()) {
                swimming.setNoAi(true);
            } else {
                prehistoric.getInstructionSystem().start(instructions, true, true);
                //prehistoric.setNoAi(true);
            }
            if (prehistoric instanceof PrehistoricFlying flying) {
                flying.setNoAi(true);
            }
            prehistoric.getInstructionSystem().syncWithClients();
            level.addFreshEntity(prehistoric);
            /*
            PrehistoricLeaping velociraptor = ModEntities.DEINONYCHUS.get().create(level);
            velociraptor.moveTo(xOffset, 120, 0, 0, 0);
            velociraptor.finalizeSpawn(level, level.getCurrentDifficultyAt(velociraptor.blockPosition()), MobSpawnType.SPAWN_EGG, null, null);
            velociraptor.startAttackRiding(prehistoric);
            velociraptor.startRiding(prehistoric, true);
            level.addFreshEntity(velociraptor);
            */
        }
    }
}

package com.github.teamfossilsarcheology.fossil.network;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import dev.architectury.networking.NetworkChannel;
import dev.architectury.networking.NetworkManager;
import dev.architectury.utils.Env;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.function.Supplier;

public class C2SRidingActionMessage {
    private static final Component FLYING_DISABLED = new TranslatableComponent("entity.fossil.flying.disabled");
    private final int entityId;
    private final Action action;

    private C2SRidingActionMessage(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
        this.action = buf.readEnum(Action.class);
    }

    public C2SRidingActionMessage(int entityId, Action action) {
        this.entityId = entityId;
        this.action = action;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeEnum(action);
    }

    private static void setFlying(Player player, Entity entity, boolean flying) {
        if (player.getServer() != null && !player.getServer().isFlightAllowed()) {
            player.displayClientMessage(FLYING_DISABLED, false);
        } else if (entity instanceof PrehistoricFlying mob) {
            if (flying) {
                if (mob.hasTakeOffAnimation()) {
                    mob.startTakeOff();
                } else {
                    mob.setFlying(true);
                }
            } else {
                mob.setFlying(true);
                mob.setFlying(false);
            }
        }
    }

    private void apply(Supplier<NetworkManager.PacketContext> contextSupplier) {
        if (contextSupplier.get().getEnvironment() == Env.CLIENT) return;
        contextSupplier.get().queue(() -> {
            Player player = contextSupplier.get().getPlayer();
            Entity entity = player.level.getEntity(entityId);
            if (!(entity instanceof Prehistoric dino)) {
                return;
            }
            Entity rider = entity.getControllingPassenger();
            if (rider == null || rider.getId() != player.getId()) {
                return;
            }
            switch (action) {
                case START_FLYING -> {
                    setFlying(player, entity, true);
                }
                case STOP_FLYING -> {
                    setFlying(player, entity, false);
                }
                case START_SPRINTING -> {
                    entity.setSprinting(true);
                }
                case STOP_SPRINTING -> {
                    entity.setSprinting(false);
                }
                case START_CAMERA_UNLOCK -> {
                    //TODO: Implement server side so that other clients can see head turn?
                    //dino.ridingSystem.setUnlockedCamera(true);
                }
                case STOP_CAMERA_UNLOCK -> {
                    //dino.ridingSystem.setUnlockedCamera(false);
                }
                case ATTACK -> {
                    dino.attackSystem.startRidingAttack();
                }
            }
        });
    }

    public static void register(NetworkChannel channel) {
        channel.register(C2SRidingActionMessage.class, C2SRidingActionMessage::write, C2SRidingActionMessage::new, C2SRidingActionMessage::apply);
    }

    public enum Action {
        START_FLYING,
        STOP_FLYING,
        START_SPRINTING,
        STOP_SPRINTING,
        START_CAMERA_UNLOCK,
        STOP_CAMERA_UNLOCK,
        ATTACK
    }
}

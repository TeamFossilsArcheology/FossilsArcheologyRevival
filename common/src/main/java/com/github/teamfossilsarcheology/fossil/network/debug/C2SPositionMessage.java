package com.github.teamfossilsarcheology.fossil.network.debug;

import com.github.teamfossilsarcheology.fossil.network.MessageHandler;
import dev.architectury.networking.NetworkChannel;
import dev.architectury.networking.NetworkManager;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

public class C2SPositionMessage {
    private final int entityId;
    private final Direction.Axis axis;
    private final double position;

    private C2SPositionMessage(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readEnum(Direction.Axis.class), buf.readDouble());
    }

    public C2SPositionMessage(int entityId, Direction.Axis axis, double position) {
        this.entityId = entityId;
        this.axis = axis;
        this.position = position;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeEnum(axis);
        buf.writeDouble(position);
    }

    private void apply(Supplier<NetworkManager.PacketContext> contextSupplier) {
        contextSupplier.get().queue(() -> {
            if (!MessageHandler.canUseDebug(contextSupplier.get().getPlayer()) || !Double.isFinite(position)) {
                return;
            }
            Entity entity = contextSupplier.get().getPlayer().level().getEntity(entityId);
            if (entity != null) {
                Vec3 target = entity.position().with(axis, position);
                entity.teleportTo(target.x, target.y, target.z);
                entity.setDeltaMovement(Vec3.ZERO);
                entity.resetFallDistance();
                entity.hasImpulse = true;
            }
        });
    }

    public static void register(NetworkChannel channel) {
        channel.register(C2SPositionMessage.class, C2SPositionMessage::write, C2SPositionMessage::new, C2SPositionMessage::apply);
    }
}

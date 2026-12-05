package com.github.teamfossilsarcheology.fossil.network;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import dev.architectury.networking.NetworkChannel;
import dev.architectury.networking.NetworkManager;
import dev.architectury.utils.Env;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.function.Supplier;

/**
 * Sent when the client decided that the player wants to ride a mob
 */
public class C2SRideRequestMessage {
    private final int entityId;

    private C2SRideRequestMessage(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
    }

    public C2SRideRequestMessage(int entityId) {
        this.entityId = entityId;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
    }

    private void apply(Supplier<NetworkManager.PacketContext> contextSupplier) {
        if (contextSupplier.get().getEnvironment() == Env.CLIENT) return;
        contextSupplier.get().queue(() -> {
            if (!(contextSupplier.get().getPlayer() instanceof ServerPlayer player)) {
                return;
            }
            Entity entity = player.level().getEntity(entityId);
            if (entity instanceof Prehistoric prehistoric) {
                prehistoric.tryRide(player);
            }
        });
    }

    public static void register(NetworkChannel channel) {
        channel.register(C2SRideRequestMessage.class, C2SRideRequestMessage::write, C2SRideRequestMessage::new, C2SRideRequestMessage::apply);
    }
}

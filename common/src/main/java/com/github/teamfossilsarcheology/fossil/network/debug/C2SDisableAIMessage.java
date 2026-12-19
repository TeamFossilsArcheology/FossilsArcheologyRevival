package com.github.teamfossilsarcheology.fossil.network.debug;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricDebug;
import com.github.teamfossilsarcheology.fossil.network.MessageHandler;
import dev.architectury.networking.NetworkChannel;
import dev.architectury.networking.NetworkManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

import java.util.function.Supplier;

public class C2SDisableAIMessage {
    private final int id;
    private final boolean disableAI;
    private final byte type;

    private C2SDisableAIMessage(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readBoolean(), buf.readByte());
    }

    public C2SDisableAIMessage(int id, boolean disableAI, byte type) {
        this.id = id;
        this.disableAI = disableAI;
        this.type = type;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeInt(id);
        buf.writeBoolean(disableAI);
        buf.writeByte(type);
    }

    private void apply(Supplier<NetworkManager.PacketContext> contextSupplier) {
        contextSupplier.get().queue(() -> {
            if (!MessageHandler.canUseDebug(contextSupplier.get().getPlayer())) {
                return;
            }
            Entity entity = contextSupplier.get().getPlayer().level().getEntity(id);
            if (entity instanceof PrehistoricDebug prehistoric) {
                prehistoric.disableCustomAI(type, disableAI);
            } else if (entity instanceof Mob mob && type == 0) {
                mob.setNoAi(disableAI);
            }
        });
    }

    public static void register(NetworkChannel channel) {
        channel.register(C2SDisableAIMessage.class, C2SDisableAIMessage::write, C2SDisableAIMessage::new, C2SDisableAIMessage::apply);
    }
}

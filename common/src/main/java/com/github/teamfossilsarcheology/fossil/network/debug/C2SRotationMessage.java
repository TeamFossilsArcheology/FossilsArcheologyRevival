package com.github.teamfossilsarcheology.fossil.network.debug;

import com.github.teamfossilsarcheology.fossil.network.MessageHandler;
import dev.architectury.networking.NetworkChannel;
import dev.architectury.networking.NetworkManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Supplier;

public class C2SRotationMessage {
    public static final byte Y_ROT = 0;
    public static final byte X_ROT = 1;
    private final int entityId;
    private final double rotation;
    private final byte flag;

    private C2SRotationMessage(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readDouble(), buf.readByte());
    }

    public C2SRotationMessage(int entityId, double rotation, byte flag) {
        this.entityId = entityId;
        this.rotation = rotation;
        this.flag = flag;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeDouble(rotation);
        buf.writeByte(flag);
    }

    private void apply(Supplier<NetworkManager.PacketContext> contextSupplier) {
        contextSupplier.get().queue(() -> {
            if (!MessageHandler.canUseDebug(contextSupplier.get().getPlayer())) {
                return;
            }
            Entity entity = contextSupplier.get().getPlayer().level().getEntity(entityId);
            switch (flag) {
                case 0 -> {
                    if (entity instanceof LivingEntity) {
                        entity.setYBodyRot((float) rotation);
                        entity.setYHeadRot((float) rotation);
                    }
                    if (entity != null) {
                        entity.setYRot((float) rotation);
                        entity.hasImpulse = true;
                    }
                }
                case 1 -> {
                    if (entity != null) {
                        entity.setXRot((float) rotation);
                        entity.hasImpulse = true;
                    }
                }
            }
        });
    }

    public static void register(NetworkChannel channel) {
        channel.register(C2SRotationMessage.class, C2SRotationMessage::write, C2SRotationMessage::new, C2SRotationMessage::apply);
    }
}

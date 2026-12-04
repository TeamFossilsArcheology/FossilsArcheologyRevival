package com.github.teamfossilsarcheology.fossil.network;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import dev.architectury.networking.NetworkChannel;
import dev.architectury.networking.NetworkManager;
import dev.architectury.utils.Env;
import dev.architectury.utils.GameInstance;
import net.minecraft.network.FriendlyByteBuf;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Sync certain config options on server join to client. Also called when the player leaves a server world to reset overrides
 * <p>
 * Not applied in singleplayer or on a LAN host, where the client already uses the same config as the integrated server
 */
public class S2CSyncConfigMessage {
    private final Map<String, Integer> ints;
    private final Map<String, Boolean> bools;
    private final boolean flightAllowed;

    private S2CSyncConfigMessage(FriendlyByteBuf buf) {
        ints = buf.readMap(HashMap::new, FriendlyByteBuf::readUtf, FriendlyByteBuf::readInt);
        bools = buf.readMap(HashMap::new, FriendlyByteBuf::readUtf, FriendlyByteBuf::readBoolean);
        flightAllowed = buf.readBoolean();
    }

    public S2CSyncConfigMessage(boolean flightAllowed) {
        this.flightAllowed = flightAllowed;
        ints = new HashMap<>();
        bools = new HashMap<>();
        ints.put(FossilConfig.PREGNANCY_DURATION, FossilConfig.getInt(FossilConfig.PREGNANCY_DURATION));
        ints.put(FossilConfig.ANUBITE_COOLDOWN, FossilConfig.getInt(FossilConfig.ANUBITE_COOLDOWN));
        ints.put(FossilConfig.MACHINE_MAX_ENERGY, FossilConfig.getInt(FossilConfig.MACHINE_MAX_ENERGY));
        bools.put(FossilConfig.HEALING_DINOS, FossilConfig.isEnabled(FossilConfig.HEALING_DINOS));
        bools.put(FossilConfig.WHIP_TO_TAME_DINO, FossilConfig.isEnabled(FossilConfig.WHIP_TO_TAME_DINO));
        bools.put(FossilConfig.SNEAK_TO_RIDE, FossilConfig.isEnabled(FossilConfig.SNEAK_TO_RIDE));
        bools.put(FossilConfig.MACHINES_REQUIRE_ENERGY, FossilConfig.isEnabled(FossilConfig.MACHINES_REQUIRE_ENERGY));
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeMap(ints, FriendlyByteBuf::writeUtf, FriendlyByteBuf::writeInt);
        buf.writeMap(bools, FriendlyByteBuf::writeUtf, FriendlyByteBuf::writeBoolean);
        buf.writeBoolean(flightAllowed);
    }

    private void apply(Supplier<NetworkManager.PacketContext> contextSupplier) {
        if (contextSupplier.get().getEnvironment() == Env.SERVER) return;
        contextSupplier.get().queue(() -> {
            PrehistoricFlying.setClientFlightAllowed(flightAllowed);
            FossilMod.LOGGER.info("Received config from the server: {flightAllowed: {}}", flightAllowed);
            if (GameInstance.getServer() != null) {
                return;
            }
            FossilMod.LOGGER.info("Received config from the server: {}", ints.entrySet().stream().map(entry -> entry.getKey() + ": " + entry.getValue()).collect(Collectors.joining(", ", "{", "}")));
            FossilMod.LOGGER.info("Received config from the server: {}", bools.entrySet().stream().map(entry -> entry.getKey() + ": " + entry.getValue()).collect(Collectors.joining(", ", "{", "}")));
            FossilConfig.overrideEntries(ints, bools);
        });
    }

    public static void register(NetworkChannel channel) {
        channel.register(S2CSyncConfigMessage.class, S2CSyncConfigMessage::write, S2CSyncConfigMessage::new, S2CSyncConfigMessage::apply);
    }
}

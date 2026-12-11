package com.github.teamfossilsarcheology.fossil.network;

import com.github.teamfossilsarcheology.fossil.food.FoodMappingsManager;
import com.github.teamfossilsarcheology.fossil.food.FoodType;
import dev.architectury.networking.NetworkChannel;
import dev.architectury.networking.NetworkManager;
import dev.architectury.utils.Env;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.*;
import java.util.function.Supplier;

/**
 * Sync {@link com.github.teamfossilsarcheology.fossil.food.FoodMappings food mappings} on server join to client
 */
public class S2CSyncFoodMappingsMessage {
    private final Map<FoodType, Object2IntMap<Block>> blockValues;
    private final Map<FoodType, Object2IntMap<Item>> itemValues;
    private final Map<FoodType, Object2IntMap<EntityType<?>>> entityValues;
    private final Set<EntityType<?>> entities;

    private S2CSyncFoodMappingsMessage(FriendlyByteBuf buf) {
        blockValues = buf.readMap(HashMap::new, FoodType::readBuf, friendlyByteBuf -> friendlyByteBuf.readMap(Object2IntOpenHashMap::new, buf1 -> BuiltInRegistries.BLOCK.byId(buf1.readInt()), FriendlyByteBuf::readInt));
        itemValues = buf.readMap(HashMap::new, FoodType::readBuf, friendlyByteBuf -> friendlyByteBuf.readMap(Object2IntOpenHashMap::new, buf1 -> Item.byId(buf1.readInt()), FriendlyByteBuf::readInt));
        entityValues = buf.readMap(HashMap::new, FoodType::readBuf, S2CSyncFoodMappingsMessage::readEntityValues);
        int entityCount = buf.readVarInt();
        entities = new HashSet<>(entityCount);
        for (int i = 0; i < entityCount; i++) {
            BuiltInRegistries.ENTITY_TYPE.getOptional(buf.readResourceLocation()).ifPresent(entities::add);
        }
    }

    /**
     * Reads the entities, but skips entity types unknown to the client
     */
    private static Object2IntMap<EntityType<?>> readEntityValues(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        Object2IntMap<EntityType<?>> map = new Object2IntOpenHashMap<>(size);
        for (int i = 0; i < size; i++) {
            Optional<EntityType<?>> entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(buf.readResourceLocation());
            int value = buf.readInt();
            entityType.ifPresent(type -> map.put(type, value));
        }
        return map;
    }

    public S2CSyncFoodMappingsMessage(Map<FoodType, Object2IntMap<Block>> blockValues, Map<FoodType, Object2IntMap<Item>> itemValues, Map<FoodType, Object2IntMap<EntityType<?>>> entityValues, Set<EntityType<?>> entities) {
        this.blockValues = blockValues;
        this.itemValues = itemValues;
        this.entityValues = entityValues;
        this.entities = entities;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeMap(blockValues, FoodType::writeBuf, (innerBuf, map) -> innerBuf.writeMap(map, (buf1, block) -> buf1.writeInt(BuiltInRegistries.BLOCK.getId(block)), FriendlyByteBuf::writeInt));
        buf.writeMap(itemValues, FoodType::writeBuf, (innerBuf, map) -> innerBuf.writeMap(map, (buf1, item) -> buf1.writeInt(Item.getId(item)), FriendlyByteBuf::writeInt));
        buf.writeMap(entityValues, FoodType::writeBuf, (innerBuf, map) -> innerBuf.writeMap(map, (buf1, entityType) -> buf1.writeResourceLocation(EntityType.getKey(entityType)), FriendlyByteBuf::writeInt));
        buf.writeCollection(entities, (buf1, entityType) -> buf1.writeResourceLocation(EntityType.getKey(entityType)));
    }

    private void apply(Supplier<NetworkManager.PacketContext> contextSupplier) {
        if (contextSupplier.get().getEnvironment() == Env.SERVER) return;
        contextSupplier.get().queue(() -> FoodMappingsManager.INSTANCE.replaceValues(blockValues, itemValues, entityValues, entities));
    }

    public static void register(NetworkChannel channel) {
        channel.register(S2CSyncFoodMappingsMessage.class, S2CSyncFoodMappingsMessage::write, S2CSyncFoodMappingsMessage::new, S2CSyncFoodMappingsMessage::apply);
    }
}

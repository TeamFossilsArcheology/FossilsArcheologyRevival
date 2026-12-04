package com.github.teamfossilsarcheology.fossil.entity.data;

import com.google.gson.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;

import java.lang.reflect.Type;

/**
 * Riding settings of a mob. Read from the {@code "riding"} object of the entity info
 *
 * @param canBeRidden whether the owner can ride the mob. Defaults to {@code false}
 * @param moveCamera  whether riding the mob should move the third person camera. Defaults to {@code false}
 */
public record Riding(boolean canBeRidden, boolean moveCamera) {
    public static Riding readBuf(FriendlyByteBuf buf) {
        return new Riding(buf.readBoolean(), buf.readBoolean());
    }

    public static void writeBuf(FriendlyByteBuf buf, Riding riding) {
        buf.writeBoolean(riding.canBeRidden).writeBoolean(riding.moveCamera);
    }

    public static class Deserializer implements JsonDeserializer<Riding> {

        @Override
        public Riding deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            JsonObject jsonobject = json.getAsJsonObject();
            boolean canBeRidden = GsonHelper.getAsBoolean(jsonobject, "canBeRidden", false);
            boolean moveCamera = GsonHelper.getAsBoolean(jsonobject, "moveCamera", false);
            return new Riding(canBeRidden, moveCamera);
        }
    }
}

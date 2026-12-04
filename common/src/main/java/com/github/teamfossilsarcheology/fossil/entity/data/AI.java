package com.github.teamfossilsarcheology.fossil.entity.data;

import com.google.gson.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;

import java.lang.reflect.Type;
import java.util.Locale;

import static com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfoAI.*;

/**
 * AI Behaviour records
 */
public record AI(Activity activity, Attacking attacking, Climbing climbing, Response response, Taming taming, Moving moving) {

    public static AI readBuf(FriendlyByteBuf buf) {
        return new AI(buf.readEnum(Activity.class), buf.readEnum(Attacking.class), buf.readEnum(Climbing.class),
                buf.readEnum(Response.class), buf.readEnum(Taming.class), buf.readEnum(Moving.class));
    }

    public static void writeBuf(FriendlyByteBuf buf, AI ai) {
        buf.writeEnum(ai.activity).writeEnum(ai.attacking).writeEnum(ai.climbing).writeEnum(ai.response).writeEnum(ai.taming).writeEnum(ai.moving);
    }

    public static class Deserializer implements JsonDeserializer<AI> {

        @Override
        public AI deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            JsonObject jsonobject = json.getAsJsonObject();
            Activity activity = getInstance(Activity.class, jsonobject, Activity.BOTH);
            Attacking attacking = getInstance(Attacking.class, jsonobject, Attacking.BASIC);
            Climbing climbing = getInstance(Climbing.class, jsonobject, Climbing.NONE);
            Response response = getInstance(Response.class, jsonobject, Response.CALM);
            Taming taming = getInstance(Taming.class, jsonobject, Taming.NONE);
            Moving moving = getInstance(Moving.class, jsonobject, Moving.WALK);
            return new AI(activity, attacking, climbing, response, taming, moving);
        }

        private static <T extends Enum<T>> T getInstance(Class<T> enumClass, JsonObject jsonObject, T fallback) {
            String key = enumClass.getSimpleName().toLowerCase(Locale.ROOT);
            String value = GsonHelper.getAsString(jsonObject, key, fallback.name());
            try {
                return Enum.valueOf(enumClass, value.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                return fallback;
            }
        }
    }
}

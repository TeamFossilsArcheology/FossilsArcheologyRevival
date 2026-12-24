package com.github.teamfossilsarcheology.fossil.entity.variant;

import com.github.teamfossilsarcheology.fossil.datafixers.PrehistoricVariantFix;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

import java.lang.reflect.Type;

/**
 * Marks a variant that was given to a single mob and stays until it is removed. Only exists in the saved data of a mob
 * and can't be used in variant files
 *
 * @see PrehistoricVariantFix
 */
public class PermanentCondition extends VariantCondition {
    private PermanentCondition() {
        super(1);
    }

    @Override
    public boolean shouldSave() {
        return true;
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof PermanentCondition;
    }

    @Override
    public int hashCode() {
        return PermanentCondition.class.hashCode();
    }

    public static class Serializer implements VariantCondition.Serializer<PermanentCondition> {
        @Override
        public PermanentCondition deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            throw new JsonSyntaxException("The permanent condition can't be used in variant files");
        }

        @Override
        public void save(CompoundTag tag, PermanentCondition condition) {
        }

        @Override
        public PermanentCondition load(CompoundTag tag) {
            return new PermanentCondition();
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, PermanentCondition condition) {
        }

        @Override
        public PermanentCondition fromNetwork(FriendlyByteBuf buf) {
            return new PermanentCondition();
        }
    }
}

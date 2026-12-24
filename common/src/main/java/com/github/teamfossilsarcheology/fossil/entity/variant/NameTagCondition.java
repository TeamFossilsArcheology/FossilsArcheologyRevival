package com.github.teamfossilsarcheology.fossil.entity.variant;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;

import java.lang.reflect.Type;

/**
 * With this condition a variant will be applied when the entity has been named with a matching name tag.
 * Required json entries: <b>type: "nametag"</b>, <b>name</b>
 */
public class NameTagCondition extends VariantCondition {
    private final String nameTagName;

    public NameTagCondition(String nameTagName) {
        super(1);
        this.nameTagName = nameTagName;
    }

    @Override
    public boolean shouldSave() {
        return true;
    }

    /**
     * Conditions are compared after /reload and when restored from NBT, so compare by value
     */
    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        return nameTagName.equals(((NameTagCondition) object).nameTagName);
    }

    @Override
    public int hashCode() {
        return nameTagName.hashCode();
    }

    public boolean test(Component component) {
        return nameTagName.equals(ChatFormatting.stripFormatting(component.getString()));
    }

    public boolean test(Entity entity) {
        return entity.getCustomName() != null && test(entity.getCustomName());
    }

    public static class Serializer implements VariantCondition.Serializer<NameTagCondition> {
        @Override
        public NameTagCondition deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            return new NameTagCondition(GsonHelper.getAsString(json.getAsJsonObject(), "name"));
        }

        @Override
        public void save(CompoundTag tag, NameTagCondition condition) {
            tag.putString("NameTagName", condition.nameTagName);
        }

        @Override
        public NameTagCondition load(CompoundTag tag) {
            return new NameTagCondition(tag.getString("NameTagName"));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, NameTagCondition condition) {
            buf.writeUtf(condition.nameTagName);
        }

        @Override
        public NameTagCondition fromNetwork(FriendlyByteBuf buf) {
            return new NameTagCondition(buf.readUtf());
        }
    }
}

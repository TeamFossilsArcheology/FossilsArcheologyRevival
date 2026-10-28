package com.github.teamfossilsarcheology.fossil.advancements;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import org.jetbrains.annotations.NotNull;

public class FriendlyPiglinTrigger extends SimpleCriterionTrigger<FriendlyPiglinTrigger.TriggerInstance> {
    private static final ResourceLocation ID = FossilMod.location("friendly_piglin_interaction");

    public void trigger(ServerPlayer player, boolean tamed) {
        trigger(player, triggerInstance -> triggerInstance.tamed == tamed);
    }

    @Override
    protected @NotNull FriendlyPiglinTrigger.TriggerInstance createInstance(JsonObject json, EntityPredicate.Composite player, DeserializationContext context) {
        return new TriggerInstance(ID, player, GsonHelper.getAsBoolean(json, "tamed", false));
    }

    @Override
    public @NotNull ResourceLocation getId() {
        return ID;
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final boolean tamed;

        public TriggerInstance(ResourceLocation resourceLocation, EntityPredicate.Composite player, boolean tamed) {
            super(resourceLocation, EntityPredicate.Composite.ANY);
            this.tamed = tamed;
        }

        @Override
        public @NotNull JsonObject serializeToJson(SerializationContext context) {
            JsonObject jsonObject = super.serializeToJson(context);
            jsonObject.addProperty("tamed", tamed);
            return super.serializeToJson(context);
        }

        public static TriggerInstance tamed() {
            return new TriggerInstance(ID, EntityPredicate.Composite.ANY, true);
        }

        public static TriggerInstance buffed() {
            return new TriggerInstance(ID, EntityPredicate.Composite.ANY, false);
        }
    }
}

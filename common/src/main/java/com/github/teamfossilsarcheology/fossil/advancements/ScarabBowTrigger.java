package com.github.teamfossilsarcheology.fossil.advancements;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

public class ScarabBowTrigger extends SimpleCriterionTrigger<ScarabBowTrigger.TriggerInstance> {
    private static final ResourceLocation ID = FossilMod.location("apex_defeated_by_scarab_bow");

    public void trigger(ServerPlayer player) {
        trigger(player, triggerInstance -> true);
    }

    @Override
    protected @NotNull ScarabBowTrigger.TriggerInstance createInstance(JsonObject json, EntityPredicate.Composite player, DeserializationContext context) {
        return new ScarabBowTrigger.TriggerInstance(ID, player);
    }

    @Override
    public @NotNull ResourceLocation getId() {
        return ID;
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {

        public TriggerInstance(ResourceLocation resourceLocation, EntityPredicate.Composite player) {
            super(resourceLocation, player);
        }

        public static ScarabBowTrigger.TriggerInstance scarabBowDefeated() {
            return new ScarabBowTrigger.TriggerInstance(ID, EntityPredicate.Composite.ANY);
        }
    }
}

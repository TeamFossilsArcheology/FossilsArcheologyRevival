package com.github.teamfossilsarcheology.fossil.world.feature.placement;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import dev.architectury.registry.registries.DeferredRegister;
import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

public class ModPlacementTypes {
    private static final DeferredRegister<PlacementModifierType<?>> PLACEMENT_MODIFIERS = DeferredRegister.create(FossilMod.MOD_ID, Registry.PLACEMENT_MODIFIER_REGISTRY);
    private static final DeferredRegister<StructurePlacementType<?>> STRUCTURE_PLACEMENTS = DeferredRegister.create(FossilMod.MOD_ID, Registry.STRUCTURE_PLACEMENT_TYPE_REGISTRY);

    static {
        PLACEMENT_MODIFIERS.register("lazy_rarity_filter", () -> LazyRarityFilter.TYPE);
        PLACEMENT_MODIFIERS.register("lazy_count", () -> LazyCountPlacement.TYPE);
        STRUCTURE_PLACEMENTS.register("lazy_random_spread", () -> LazyRandomSpreadPlacement.TYPE);
    }

    public static void register() {
        PLACEMENT_MODIFIERS.register();
        STRUCTURE_PLACEMENTS.register();
    }
}

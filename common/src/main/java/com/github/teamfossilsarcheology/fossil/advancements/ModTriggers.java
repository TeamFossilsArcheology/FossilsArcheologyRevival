package com.github.teamfossilsarcheology.fossil.advancements;

import net.minecraft.advancements.CriteriaTriggers;

public class ModTriggers {
    public static final OpenSarcophagusTrigger OPEN_SARCOPHAGUS_TRIGGER = CriteriaTriggers.register(new OpenSarcophagusTrigger());
    public static final ScarabTameTrigger SCARAB_TAME_TRIGGER = CriteriaTriggers.register(new ScarabTameTrigger());
    public static final ImplantEmbryoTrigger IMPLANT_EMBRYO_TRIGGER = CriteriaTriggers.register(new ImplantEmbryoTrigger());
    public static final IncubateEggTrigger INCUBATE_EGG_TRIGGER = CriteriaTriggers.register(new IncubateEggTrigger());
    public static final ScarabBowTrigger APEX_DEFEATED_BY_SCARAB_BOW_TRIGGER = CriteriaTriggers.register(new ScarabBowTrigger());
    public static final FriendlyPiglinTrigger FRIENDLY_PIGLIN_TRIGGER = CriteriaTriggers.register(new FriendlyPiglinTrigger());

    public static void register() {
        //
    }
}

package com.github.teamfossilsarcheology.fossil.entity.prehistoric;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class Utahraptor extends Prehistoric {

    public Utahraptor(EntityType<Utahraptor> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public PrehistoricEntityInfo info() {
        return PrehistoricEntityInfo.UTAHRAPTOR;
    }/*

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
    }*/
}

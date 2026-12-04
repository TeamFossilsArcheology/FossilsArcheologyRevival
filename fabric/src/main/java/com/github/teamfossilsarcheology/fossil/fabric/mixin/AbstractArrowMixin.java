package com.github.teamfossilsarcheology.fossil.fabric.mixin;

import com.github.teamfossilsarcheology.fossil.entity.ScarabBowArrow;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin extends Entity implements ScarabBowArrow {
    @Unique
    private boolean fossilsArcheologyRevival$shotFromScarabBow;

    protected AbstractArrowMixin(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "addAdditionalSaveData", at = @At(value = "RETURN"))
    public void saveShotFromScarabBow(CompoundTag compound, CallbackInfo ci) {
        compound.putBoolean("ShotFromScarabBow", fossilsArcheologyRevival$shotFromScarabBow);
    }

    @Inject(method = "readAdditionalSaveData", at = @At(value = "RETURN"))
    public void readShotFromScarabBow(CompoundTag compound, CallbackInfo ci) {
        fossilsArcheologyRevival$shotFromScarabBow = compound.getBoolean("ShotFromScarabBow");
    }

    @Override
    public boolean fossilsArcheologyRevival$isShotFromScarabBow() {
        return fossilsArcheologyRevival$shotFromScarabBow;
    }

    @Override
    public void fossilsArcheologyRevival$setShotFromScarabBow(boolean shotFromScarabBow) {
        this.fossilsArcheologyRevival$shotFromScarabBow = shotFromScarabBow;
    }
}

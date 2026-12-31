package com.github.teamfossilsarcheology.fossil.fabric.mixin;

import com.github.teamfossilsarcheology.fossil.entity.ScarabBowArrow;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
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
    @Unique
    private boolean fossilsArcheologyRevival$improvedFlame;

    protected AbstractArrowMixin(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
    }

    @WrapOperation(method = "onHitEntity", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;setSecondsOnFire(I)V"))
    private void increaseFlameDuration(Entity entity, int seconds, Operation<Void> original) {
        original.call(entity, fossilsArcheologyRevival$improvedFlame && seconds == 5 ? 8 : seconds);
    }

    @Inject(method = "addAdditionalSaveData", at = @At(value = "RETURN"))
    public void saveShotFromScarabBow(CompoundTag compound, CallbackInfo ci) {
        compound.putBoolean("ShotFromScarabBow", fossilsArcheologyRevival$shotFromScarabBow);
        compound.putBoolean("ImprovedFlame", fossilsArcheologyRevival$improvedFlame);
    }

    @Inject(method = "readAdditionalSaveData", at = @At(value = "RETURN"))
    public void readShotFromScarabBow(CompoundTag compound, CallbackInfo ci) {
        fossilsArcheologyRevival$shotFromScarabBow = compound.getBoolean("ShotFromScarabBow");
        fossilsArcheologyRevival$improvedFlame = compound.getBoolean("ImprovedFlame");
    }

    @Override
    public boolean fossilsArcheologyRevival$isShotFromScarabBow() {
        return fossilsArcheologyRevival$shotFromScarabBow;
    }

    @Override
    public void fossilsArcheologyRevival$setShotFromScarabBow(boolean shotFromScarabBow) {
        fossilsArcheologyRevival$shotFromScarabBow = shotFromScarabBow;
    }

    @Override
    public boolean fossilsArcheologyRevival$hasImprovedFlame() {
        return fossilsArcheologyRevival$improvedFlame;
    }

    @Override
    public void fossilsArcheologyRevival$setImprovedFlame(boolean improvedFlame) {
        fossilsArcheologyRevival$improvedFlame = improvedFlame;
    }
}

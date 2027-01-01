package com.github.teamfossilsarcheology.fossil.entity.ai.control;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.SwimmingAnimal;
import com.github.teamfossilsarcheology.fossil.entity.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;

public class CustomSwimMoveControl<T extends Prehistoric & SwimmingAnimal> extends SmoothSwimmingMoveControl {

    private final T mob;

    public CustomSwimMoveControl(T mob) {
        super(mob, 85, 10, 0.1f, 0.1f, true);
        this.mob = mob;
    }

    @Override
    public void tick() {
        if (operation == Operation.MOVE_TO && !mob.getNavigation().isDone()) {
            double x = wantedX - mob.getX();
            double y = wantedY - mob.getY();
            double z = wantedZ - mob.getZ();
            double horizontalDist = x * x + z * z;
            double dist = horizontalDist + y * y;
            if (dist < 0.00000025) {
                mob.setZza(0);
            } else {
                if (horizontalDist > 0.3) {
                    float h = Util.clampTo360(Util.yawToYRot(Mth.atan2(z, x) * Mth.RAD_TO_DEG));
                    float g = rotlerp(Util.clampTo360(mob.getYRot()), h, mob.getMaxTurnDistancePerTick());
                    mob.setYRot(g);
                    mob.yBodyRot = mob.getYRot();
                    //The head is handled by SwimmingLookControl
                }
                if (mob.isInWater()) {
                    float i = (float) mob.swimSpeed();
                    if (horizontalDist < 4 && i > 0.12) {
                        i *= 0.5f;
                    }
                    mob.setSpeed(i);
                    double horDist = Math.sqrt(x * x + z * z);
                    float k;
                    if (Math.abs(y) > 0.00001 || Math.abs(horDist) > 0.00001) {
                        //Swim up at ledges. The angle to a target that is far away can be too small to ever get over them
                        double pitchDist = mob.horizontalCollision && y > 0 ? 0 : horDist;
                        k = (float) (-Mth.atan2(y, pitchDist) * Mth.RAD_TO_DEG) + 90;
                        k = Mth.clamp(k, 30, 150);
                        float g = rotlerp(mob.getXRot() + 90, k, 5);
                        mob.setXRot(g - 90);
                    }
                    k = Mth.cos(mob.getXRot() * Mth.DEG_TO_RAD);
                    float l = Mth.sin(mob.getXRot() * Mth.DEG_TO_RAD);
                    mob.zza = k * i;
                    mob.yya = -l * i;
                    if (mob.isAmphibious() && mob.horizontalCollision && mob.level.getFluidState(new BlockPos(wantedX, wantedY, wantedZ)).isEmpty()) {
                        mob.getJumpControl().jump();
                        operation = MoveControl.Operation.JUMPING;
                    }
                } else if (mob.isAmphibious() && !mob.isOnGround()) {
                    //Mob just left the water. Keep pushing it towards the target so that it lands on the shore instead of falling back into the water
                    double horDist = Math.sqrt(horizontalDist);
                    if (horDist > 0.1 && mob.getDeltaMovement().horizontalDistanceSqr() < 0.04) {
                        mob.setDeltaMovement(mob.getDeltaMovement().add(x / horDist * 0.05, 0, z / horDist * 0.05));
                    }
                    mob.setXRot(0);
                }
            }
        } else if (operation == MoveControl.Operation.JUMPING) {
            mob.setSpeed((float) mob.swimSpeed());
            if (!mob.isInWater() || mob.getDeltaMovement().y <= 0) {
                operation = MoveControl.Operation.WAIT;
            }
        } else {
            if (!mob.isInWater()) {
                //Mobs in water keep their pitch while idle
                mob.setXRot(Mth.approach(mob.getXRot(), 0, 5));
            }
            mob.setSpeed(0);
            mob.setXxa(0);
            mob.setYya(0);
            mob.setZza(0);
        }
    }
}

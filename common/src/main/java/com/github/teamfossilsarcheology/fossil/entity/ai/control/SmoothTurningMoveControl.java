package com.github.teamfossilsarcheology.fossil.entity.ai.control;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricSwimming;
import com.github.teamfossilsarcheology.fossil.entity.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SmoothTurningMoveControl extends MoveControl {
    protected float yawVelocity;

    public SmoothTurningMoveControl(Prehistoric prehistoric) {
        super(prehistoric);
    }

    @Override
    public void tick() {
        if (operation == Operation.MOVE_TO) {
            operation = Operation.WAIT;
            double x = wantedX - mob.getX();
            double y = wantedY - mob.getY();
            double z = wantedZ - mob.getZ();
            double horizontalDist = x * x + z * z;
            double dist = horizontalDist + y * y;
            if (dist < 2.500000277905201E-7) {
                yawVelocity = 0;
                mob.setZza(0);
                return;
            }
            double speed = speedModifier * mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
            float velocityMod = 1;
            if (horizontalDist > 0.12) {
                //Prevents spinning if mob overshoots the wanted position
                float newYRot = Util.yawToYRot(Mth.atan2(z, x) * Mth.RAD_TO_DEG);
                velocityMod = turnTowards(newYRot, Math.sqrt(horizontalDist), speed);
                if (!mob.getLookControl().isLookingAtTarget()) {
                    mob.getLookControl().setLookAt(wantedX, wantedY + mob.getEyeHeight(), wantedZ);
                }
            } else {
                yawVelocity = 0;
            }
            //Mob velocity scales with speed squared (see Util#attributeToSpeed)
            mob.setSpeed((float) (Math.sqrt(velocityMod) * speed));
            if (((Prehistoric) mob).isWalkingInWater() || mob instanceof PrehistoricSwimming swimming && swimming.isWading()) {
                mob.setSpeed(mob.getSpeed() * Mth.sqrt(((Prehistoric) mob).getWaterWalkingSpeed()));
            } else if (PrehistoricSwimming.isInSwimmableWater(mob)) {
                mob.setSpeed(mob.getSpeed() * 2);
            }
            BlockPos blockPos = mob.blockPosition();
            BlockState blockState = mob.level.getBlockState(blockPos);
            VoxelShape voxelShape = blockState.getCollisionShape(mob.level, blockPos);
            boolean jump = false;
            if (y > mob.maxUpStep && y <= 1.5) {
                if (mob.horizontalCollision) {
                    jump = true;
                } else {
                    //jumpDistance: horizontal speed * time until jump done
                    double jumpDistance = Math.max(0.5, Util.attributeToSpeed(mob.getSpeed()) * 0.4);
                    if (!mob.level.isEmptyBlock(new BlockPos(wantedX, wantedY - 1, wantedZ))) {//TODO: More tests
                        jumpDistance += 1.3;
                    }
                    if (horizontalDist < jumpDistance) {
                        jump = true;
                    }
                }
            }
            if (!jump && !voxelShape.isEmpty() && mob.getY() < voxelShape.max(Direction.Axis.Y) + blockPos.getY() && !blockState.is(BlockTags.DOORS) && !blockState.is(BlockTags.FENCES)) {
                jump = true;
            }
            if (jump) {
                mob.getJumpControl().jump();
                operation = Operation.JUMPING;
            }
        } else if (operation == Operation.JUMPING) {
            yawVelocity = 0;
            mob.setSpeed((float) (speedModifier * mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
            if (mob.isOnGround()) {
                operation = Operation.WAIT;
            }
        } else {
            yawVelocity = 0;
            super.tick();
        }
    }

    private float turnTowards(float targetYRot, double distance, double speed) {
        float maxTurn = ((Prehistoric) mob).getMaxTurnDistancePerTick();
        float diff = Mth.degreesDifference(mob.getYRot(), targetYRot);
        float absDiff = Math.abs(diff);
        float acceleration = maxTurn * 0.25f;
        //Highest turn speed from which the mob can still slow down before overshooting the target rotation
        float limit = Mth.sqrt(2 * acceleration * absDiff);
        float desiredVelocity = Math.copySign(Math.min(maxTurn, limit), diff);
        yawVelocity = Mth.approach(yawVelocity, desiredVelocity, acceleration);
        if (Math.abs(yawVelocity) > absDiff && Math.signum(yawVelocity) == Math.signum(diff)) {
            yawVelocity = diff;
        }
        mob.setYRot(Mth.wrapDegrees(mob.getYRot() + yawVelocity));

        if (absDiff < 1) {
            return 1;
        }
        //Goal: Find the arc that moves the mob from its current direction to the target and how fast can it move while following it

        double arcRadius = distance / (2 * Math.sin(Math.min(absDiff, 90) * Mth.DEG_TO_RAD));
        double maxVelocity = maxTurn * Mth.DEG_TO_RAD * arcRadius;
        double velocity = Util.attributeToSpeed(speed) / 20;
        if (velocity <= 0) {
            return 1;
        }
        return (float) Mth.clamp(maxVelocity / velocity, 0.05f, 1);
    }
}

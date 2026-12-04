package com.github.teamfossilsarcheology.fossil.entity.ai.control;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfoAI;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.control.LookControl;

public class PrehistoricLookControl extends LookControl {
    private final Prehistoric mob;

    public PrehistoricLookControl(Prehistoric mob) {
        super(mob);
        this.mob = mob;
    }

    @Override
    public void tick() {
        if (mob.aiClimbType() == PrehistoricEntityInfoAI.Climbing.ARTHROPOD && mob.isClimbing()) {
            return;
        }
        //How far the body has turned this tick
        float bodyTurn = Mth.degreesDifferenceAbs(mob.yRotO, mob.getYRot());
        if (resetXRotOnTick()) {
            mob.setXRot(0);
        }
        if (lookAtCooldown > 0) {
            lookAtCooldown--;
            getYRotD().ifPresent(yRot -> mob.yHeadRot = rotateTowards(mob.yHeadRot, yRot, yMaxRotSpeed + bodyTurn));
            getXRotD().ifPresent(xRot -> mob.setXRot(rotateTowards(mob.getXRot(), xRot, xMaxRotAngle)));
        } else {
            mob.yHeadRot = rotateTowards(mob.yHeadRot, mob.getYRot(), 10 + bodyTurn);
        }
        clampHeadRotationToBody();
    }

    @Override
    protected void clampHeadRotationToBody() {
        if (!mob.getNavigation().isDone()) {
            mob.yHeadRot = Mth.rotateIfNecessary(mob.yHeadRot, mob.getYRot(), mob.getMaxHeadYRot());
        }
    }
}

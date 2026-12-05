package com.github.teamfossilsarcheology.fossil.entity.ai;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfoAI;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;

public class DinoOwnerHurtTargetGoal extends OwnerHurtTargetGoal {
    private static final int GIVE_UP_TICKS = 200;
    private static final int PLAYER_GIVE_UP_TICKS = 400;
    private final TargetProgressTracker progressTracker;

    public DinoOwnerHurtTargetGoal(Prehistoric dino) {
        super(dino);
        progressTracker = new TargetProgressTracker(dino, GIVE_UP_TICKS, PLAYER_GIVE_UP_TICKS);
    }

    @Override
    public boolean canUse() {
        if (((Prehistoric) mob).aiResponseType() == PrehistoricEntityInfoAI.Response.SCARED) {
            return false;
        }
        return super.canUse();
    }

    @Override
    public void start() {
        progressTracker.reset();
        super.start();
    }

    @Override
    public boolean canContinueToUse() {
        if (!super.canContinueToUse()) {
            return false;
        }
        LivingEntity target = mob.getTarget();
        return target == null || progressTracker.isMakingProgress(target);
    }
}

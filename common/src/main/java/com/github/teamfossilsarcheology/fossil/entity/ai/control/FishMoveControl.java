package com.github.teamfossilsarcheology.fossil.entity.ai.control;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFish;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;

/**
 * {@link SmoothSwimmingMoveControl} but the y rotation turn speed comes from {@link PrehistoricFish#getMaxTurnDistancePerTick()} instead of a fixed value,
 * so that it can depend on the size of the fish
 */
public class FishMoveControl extends SmoothSwimmingMoveControl {
    /** Easy hack to recognize when the {@link #rotlerp} is dealing with a y rotation. The x rotation always uses 5 */
    private static final int SIZE_BASED_TURN = 671256;
    private final PrehistoricFish fish;

    public FishMoveControl(PrehistoricFish fish) {
        super(fish, 85, SIZE_BASED_TURN, 0.2f, 0.1f, true);
        this.fish = fish;
    }

    @Override
    public void tick() {
        //The super method sets the head to the body rotation while swimming. Instead, we want SwimmingLookControl to handle it
        float yHeadRot = mob.yHeadRot;
        super.tick();
        mob.yHeadRot = yHeadRot;
    }

    @Override
    protected float rotlerp(float sourceAngle, float targetAngle, float maximumChange) {
        if (maximumChange == SIZE_BASED_TURN) {
            maximumChange = fish.getMaxTurnDistancePerTick();
        }
        return super.rotlerp(sourceAngle, targetAngle, maximumChange);
    }
}

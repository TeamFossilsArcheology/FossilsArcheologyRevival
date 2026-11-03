package com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding;

import com.github.teamfossilsarcheology.fossil.entity.animation.AnimationCategory;
import com.github.teamfossilsarcheology.fossil.entity.animation.AnimationLogic;
import com.github.teamfossilsarcheology.fossil.entity.animation.ServerAnimationInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.AISystem;
import com.github.teamfossilsarcheology.fossil.network.C2SRidingActionMessage;
import com.github.teamfossilsarcheology.fossil.network.MessageHandler;
import net.minecraft.nbt.CompoundTag;

public class AttackSystem extends AISystem {
    protected long attackEndTick = -1;
    protected long attackDamageTick = -1;

    public AttackSystem(Prehistoric mob) {
        super(mob);
    }

    @Override
    public void serverTick() {
        long currentTime = mob.level.getGameTime();
        if (attackDamageTick > 0 && currentTime >= attackDamageTick) {
            //TODO: Attack all mobs
            attackDamageTick = -1;
        }
    }

    @Override
    public void saveAdditional(CompoundTag tag) {

    }

    @Override
    public void load(CompoundTag tag) {

    }

    public void startRidingAttack() {
        //TODO: Keep attacking when holding
        if (mob.level.isClientSide) {
            if (mob.getAnimationLogic().isAnimationDone(AnimationLogic.ATTACK_CTRL)) {
                MessageHandler.SYNC_CHANNEL.sendToServer(new C2SRidingActionMessage(mob.getId(), C2SRidingActionMessage.Action.ATTACK));
            }
        } else {
            long currentTime = mob.level.getGameTime();
            if (currentTime > attackEndTick) {
                ServerAnimationInfo attackAnim = (ServerAnimationInfo) mob.nextAttackAnimation();
                mob.getAnimationLogic().triggerAnimation(AnimationLogic.ATTACK_CTRL, attackAnim, AnimationCategory.ATTACK);
                attackEndTick = (long) (currentTime + attackAnim.animation.animationLength);
                attackDamageTick = Math.min((long) (currentTime + attackAnim.actionDelay), attackEndTick);
            }
        }
    }
}

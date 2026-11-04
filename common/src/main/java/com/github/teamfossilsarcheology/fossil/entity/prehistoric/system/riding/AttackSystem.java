package com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding;

import com.github.teamfossilsarcheology.fossil.entity.animation.AnimationCategory;
import com.github.teamfossilsarcheology.fossil.entity.animation.AnimationLogic;
import com.github.teamfossilsarcheology.fossil.entity.animation.ServerAnimationInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.AISystem;
import com.github.teamfossilsarcheology.fossil.network.C2SRidingActionMessage;
import com.github.teamfossilsarcheology.fossil.network.MessageHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class AttackSystem extends AISystem {
    private final Set<UUID> hit = new HashSet<>();
    protected long attackEndTick = -1;
    protected long attackDamageTick = -1;

    public AttackSystem(Prehistoric mob) {
        super(mob);
    }

    @Override
    public void serverTick() {
        long currentTime = mob.level.getGameTime();
        if (attackDamageTick > 0 && currentTime >= attackDamageTick) {
            performAttack();
        }
        if (currentTime >= attackEndTick) {
            attackDamageTick = -1;
            hit.clear();
        }
    }

    @Override
    public void saveAdditional(CompoundTag tag) {

    }

    @Override
    public void load(CompoundTag tag) {
    }

    private void performAttack() {
        Vec3 forward = Vec3.directionFromRotation(0, mob.getYRot()).normalize();
        double headRadius = mob.getEntityHitboxData().getHeadRadius() * mob.getScale();
        Vec3 headPos = mob.position().add(forward.scale(headRadius));

        double reach = Math.max(1, mob.getBbWidth() * 0.5 * 1.5);

        AABB area = new AABB(headPos.x - reach, mob.getY(), headPos.z - reach, headPos.x + reach, mob.getY() + mob.getBbHeight(), headPos.z + reach);

        var targets = mob.level.getEntitiesOfClass(LivingEntity.class, area, this::isValidTarget);
        for (LivingEntity target : targets) {
            hit.add(target.getUUID());
            mob.attackTarget(target);
        }
    }

    private boolean isValidTarget(LivingEntity target) {
        if (target == mob || !target.isAlive()) {
            return false;
        }
        if (mob.hasPassenger(target) || mob.isAlliedTo(target)) {
            return false;
        }
        if (hit.contains(target.getUUID())) {
            return false;
        }
        return true;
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

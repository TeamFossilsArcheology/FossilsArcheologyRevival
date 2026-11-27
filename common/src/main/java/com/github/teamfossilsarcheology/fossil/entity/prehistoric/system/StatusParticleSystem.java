package com.github.teamfossilsarcheology.fossil.entity.prehistoric.system;

import com.github.darkpred.morehitboxes.api.MultiPart;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfoAI;
import com.mojang.math.Vector3f;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * This system handles spawning particles that visualize the current status of a mob
 */
public class StatusParticleSystem extends AISystem {
    /** List of bone names to look. If head does not exist then head3 is more correct than head2 etc */
    private static final String[] HEAD_PARTS = {"head", "head3", "head2", "head1"};

    //Sleep
    private static final Vector3f BREATH_COLOR = new Vector3f(0.92f, 0.92f, 0.96f);
    private int breathCooldown = -1;

    //Knockout
    private static final int KNOCKOUT_STARS = 3;
    /** Radians per tick */
    private static final float KNOCKOUT_ROTATION_SPEED = 0.12f;
    private static final float TRAIL_SCALE = 0.8f;
    private static final Vector3f STAR_COLOR = new Vector3f(1, 0.9f, 0.25f);


    public StatusParticleSystem(Prehistoric mob) {
        super(mob);
    }

    @Override
    public void serverTick() {
    }

    @Override
    public void clientTick() {
        if (mob.isInvisible() || !mob.isAlive()) {
            breathCooldown = -1;
            return;
        }
        if (mob.isWeak() || mob.aiTameType() == PrehistoricEntityInfoAI.Taming.GEM || mob.aiTameType() == PrehistoricEntityInfoAI.Taming.AQUATIC_GEM) {
            spawnKnockoutParticles();
        }
        if (mob.isSleeping() && mob.getMobType() != MobType.ARTHROPOD) {
            tickBreathParticles();
        } else {
            breathCooldown = -1;
        }
    }

    private void tickBreathParticles() {
        if (breathCooldown < 0) {
            breathCooldown = mob.getRandom().nextInt(60);
        } else {
            breathCooldown--;
        }
        if (breathCooldown < 0) {
            //Larger mobs breathe slower
            breathCooldown = 50 + (int) (Mth.clamp(mob.getBbWidth(), 0.5f, 4) * 10) + mob.getRandom().nextInt(20);
            spawnBreathParticles();
        }
    }

    private void spawnBreathParticles() {
        Vec3 forward = Vec3.directionFromRotation(0, mob.yBodyRot);
        ;
        Vec3 snout = guessSnoutPosition(forward);
        float size = Mth.clamp(mob.getBbWidth(), 0.3f, 4);
        int count = Mth.clamp(Math.round(size * 2), 2, 6);
        if (mob.level.getFluidState(new BlockPos(snout)).is(FluidTags.WATER)) {
            //Underwater
            for (int i = 0; i < count; i++) {
                mob.level.addParticle(ParticleTypes.BUBBLE, snout.x + randomOffset(size), snout.y + randomOffset(size), snout.z + randomOffset(size),
                        forward.x * 0.1, 0.05, forward.z * 0.1);
            }
            return;
        }
        DustParticleOptions dust = new DustParticleOptions(BREATH_COLOR, Mth.clamp(size * 0.6f, 0.4f, 1.5f));
        for (int i = 0; i < count; i++) {
            mob.level.addParticle(dust, snout.x + randomOffset(size), snout.y + randomOffset(size), snout.z + randomOffset(size),
                    forward.x, 0.2, forward.z);
        }
    }

    /**
     * Spawns a few stars that circle above the head. Each star is a spark that moves along the circle followed by a short dust trail
     */
    private void spawnKnockoutParticles() {
        Vec3 center;
        float radius;
        AABB head = findHeadBox();
        if (head != null) {
            center = new Vec3(head.getCenter().x, head.maxY, head.getCenter().z);
            radius = (float) Math.max(head.getXsize(), head.getZsize()) * 0.6f;
        } else {
            Vec3 forward = Vec3.directionFromRotation(0, mob.yBodyRot);
            ;
            center = mob.position().add(forward.scale(mob.getBbWidth() * 0.3)).add(0, mob.getBbHeight(), 0);
            radius = mob.getBbWidth() * 0.4f;
        }
        radius = Mth.clamp(radius, 0.3f, 1.5f);
        double y = center.y + 0.15 + radius * 0.3;
        DustParticleOptions trail = new DustParticleOptions(STAR_COLOR, TRAIL_SCALE);
        float baseAngle = mob.tickCount * KNOCKOUT_ROTATION_SPEED;
        //Distance a star moves per tick
        float tangentSpeed = radius * KNOCKOUT_ROTATION_SPEED;
        for (int i = 0; i < KNOCKOUT_STARS; i++) {
            float angle = baseAngle + i * Mth.TWO_PI / KNOCKOUT_STARS;
            float cos = Mth.cos(angle);
            float sin = Mth.sin(angle);
            double bob = Mth.sin(angle * 2) * radius * 0.1;
            double x = center.x + cos * radius;
            double z = center.z + sin * radius;
            mob.level.addParticle(trail, x, y + bob, z, 0, -1, 0);
            mob.level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y + bob, z, -sin * tangentSpeed / 0.25, 0, cos * tangentSpeed / 0.25);
        }
    }

    private double randomOffset(float size) {
        return (mob.getRandom().nextDouble() - 0.5) * size * 0.15;
    }

    private @Nullable AABB findHeadBox() {
        if (!mob.getEntityHitboxData().hasCustomParts()) {
            return null;
        }

        for (String name : HEAD_PARTS) {
            for (MultiPart<Prehistoric> part : mob.getEntityHitboxData().getCustomParts()) {
                if (part.getPartName().equals(name)) {
                    return part.getEntity().getBoundingBox();
                }
            }
        }
        return null;
    }

    /**
     * @return the approximate position of the front of the head. Uses the head hitbox if the mob has one
     */
    private Vec3 guessSnoutPosition(Vec3 forward) {
        AABB box = findHeadBox();
        if (box != null) {
            return box.getCenter().add(forward.scale(box.getXsize() * 0.5));
        }
        return mob.position().add(forward.scale(mob.getBbWidth() * 0.5)).add(0, mob.getBbHeight() * 0.35, 0);
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
    }

    @Override
    public void load(CompoundTag tag) {
    }
}

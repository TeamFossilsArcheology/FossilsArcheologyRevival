package com.github.teamfossilsarcheology.fossil.entity.prehistoric.system;

import com.github.darkpred.morehitboxes.api.MultiPart;
import com.github.teamfossilsarcheology.fossil.client.particle.ClientParticleHelper;
import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricMoodType;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricSwimming;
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

    //Mood
    /** Note particles use their x motion as color */
    private static final double NOTE_GREEN = 22 / 24d;
    private static final double NOTE_RED = 6 / 24d;
    /** Ticks. Snort smoke lives between this and this + 4 ticks */
    private static final int SNORT_MIN_LIFETIME = 6;
    private int lastMood;

    //Wet
    /** Ticks a mob keeps dripping after leaving the water */
    private static final int WET_DURATION = 200;
    private int wetTicks;


    public StatusParticleSystem(Prehistoric mob) {
        super(mob);
    }

    @Override
    public void serverTick() {
    }

    @Override
    public void clientTick() {
        if (!isEnabled()) {
            breathCooldown = -1;
            lastMood = mob.moodSystem.getMood();
            return;
        }
        if (mob.isInvisible() || !mob.isAlive() || mob.tickCount < 20) {
            breathCooldown = -1;
            return;
        }
        if (mob.isWeak()) {
            spawnKnockoutParticles();
        }
        if (mob.isSleeping() && mob.getMobType() != MobType.ARTHROPOD) {
            tickBreathParticles();
        } else {
            breathCooldown = -1;
        }

        if (mob.isInWater()) {
            wetTicks = WET_DURATION;
        } else if (mob instanceof PrehistoricSwimming swimming && swimming.isBeached()) {
            spawnDripParticles(1);
        } else if (wetTicks > 0) {
            spawnDripParticles((float) wetTicks / WET_DURATION);
            wetTicks--;
        }
        if (mob.isSleeping() || mob.isWeak()) {
            //The remaining particles only make sense if the mob is awake
            return;
        }
        int currentMood = mob.moodSystem.getMood();
        if (currentMood != lastMood && mob.isTame()) {
            boolean increased = currentMood > lastMood;
            //only spawn negative particles if the mood change wasn't because of getting hurt
            if (increased || mob.hurtTime <= 0) {
                spawnMoodChangeParticles(increased);
            }
        }
        lastMood = currentMood;
        PrehistoricMoodType mood = mob.moodSystem.getMoodFace();
        if (mood == PrehistoricMoodType.ANGRY && mob.getRandom().nextInt(100) == 0) {
            spawnAngryParticles();
        }
    }

    private void tickBreathParticles() {
        if (breathCooldown < 0) {
            breathCooldown = 40 + mob.getRandom().nextInt(30);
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
        float dustSize = Mth.clamp(size * 0.6f, 0.4f, 1.5f);
        DustParticleOptions dust = new DustParticleOptions(BREATH_COLOR, dustSize);
        float scale = Math.min(size * 0.6f / dustSize, 1);
        for (int i = 0; i < count; i++) {
            double speed = 0.025 * (0.7 + mob.getRandom().nextDouble() * 0.6);
            ClientParticleHelper.spawnWithMotion(dust, snout.x + randomOffset(size), snout.y + randomOffset(size), snout.z + randomOffset(size),
                    0, 0, 0, forward.x * speed, 0.008, forward.z * speed, -1, scale);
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
        float scale = getParticleScale();
        DustParticleOptions trail = new DustParticleOptions(STAR_COLOR, TRAIL_SCALE);
        float baseAngle = mob.tickCount * KNOCKOUT_ROTATION_SPEED;
        float tangentSpeed = radius * KNOCKOUT_ROTATION_SPEED;
        for (int i = 0; i < KNOCKOUT_STARS; i++) {
            float angle = baseAngle + i * Mth.TWO_PI / KNOCKOUT_STARS;
            float cos = Mth.cos(angle);
            float sin = Mth.sin(angle);
            double bob = Mth.sin(angle * 2) * radius * 0.1;
            double x = center.x + cos * radius;
            double z = center.z + sin * radius;
            ClientParticleHelper.spawnWithMotion(trail, x, y + bob, z, 0, 0, 0, 0, 0, 0, 8, scale);
            ClientParticleHelper.spawnWithMotion(ParticleTypes.ELECTRIC_SPARK, x, y + bob, z, 0, 0, 0, -sin * tangentSpeed, 0, cos * tangentSpeed, 3, scale);
        }
    }

    /**
     * Smoke puffs out of the nostrils and sometimes an angry cloud above the head
     */
    private void spawnAngryParticles() {
        Vec3 forward = Vec3.directionFromRotation(0, mob.yBodyRot);
        Vec3 snout = guessSnoutPosition(forward);
        float size = getSize();
        int count = Mth.clamp(Math.round(size * 2), 2, 5);
        for (int i = 0; i < count; i++) {
            double speed = 0.08 * (0.7 + mob.getRandom().nextDouble() * 0.6);
            ClientParticleHelper.spawnWithMotion(ParticleTypes.SMOKE, snout.x + randomOffset(size), snout.y + randomOffset(size), snout.z + randomOffset(size),
                    0, 0, 0, forward.x * speed, -0.01, forward.z * speed, SNORT_MIN_LIFETIME + mob.getRandom().nextInt(5), getParticleScale());
        }
        if (mob.getRandom().nextInt(3) == 0) {
            Vec3 top = guessHeadTop();
            ClientParticleHelper.spawnScaled(ParticleTypes.ANGRY_VILLAGER, top.x, top.y + 0.3, top.z, 0, 0, 0, getParticleScale());
        }
    }

    /**
     * A green note that rises if the mood went up or a red note that falls if it went down
     */
    private void spawnMoodChangeParticles(boolean increased) {
        Vec3 top = guessHeadTop();
        if (increased) {
            ClientParticleHelper.spawnScaled(ParticleTypes.NOTE, top.x, top.y + 0.2, top.z, NOTE_GREEN, 0, 0, getParticleScale());
        } else {
            ClientParticleHelper.spawnWithMotion(ParticleTypes.NOTE, top.x, top.y + 0.8, top.z, NOTE_RED, 0, 0, 0, -0.2, 0, -1, getParticleScale());
        }
    }

    /**
     * Water dripping off the body
     */
    private void spawnDripParticles(float multiplier) {
        AABB box = mob.getBoundingBox();
        //Larger mobs get more drops
        float chance = Mth.clamp((float) (box.getXsize() * box.getZsize()) * 0.1f, 0.1f, 1) * multiplier;
        if (mob.getRandom().nextFloat() >= chance) {
            return;
        }
        double x = box.minX + mob.getRandom().nextDouble() * box.getXsize();
        double y = box.minY + (0.3 + mob.getRandom().nextDouble() * 0.7) * box.getYsize();
        double z = box.minZ + mob.getRandom().nextDouble() * box.getZsize();
        mob.level.addParticle(ParticleTypes.FALLING_WATER, x, y, z, 0, 0, 0);
    }

    public void spawnMatingParticles() {
        if (!isEnabled()) {
            return;
        }
        Vec3 top = guessHeadTop();
        float size = getSize();
        int count = 1 + mob.getRandom().nextInt(2);
        for (int i = 0; i < count; i++) {
            ClientParticleHelper.spawnScaled(ParticleTypes.HEART, top.x + randomOffset(size) * 2, top.y + 0.3, top.z + randomOffset(size) * 2, 0, 0, 0, getParticleScale());
        }
    }

    /**
     * Called from an entity event when the mob played with a toy
     */
    public void spawnPlayingParticles() {
        if (!isEnabled()) {
            return;
        }
        Vec3 top = guessHeadTop();
        float size = getSize();
        int count = 4 + mob.getRandom().nextInt(3);
        for (int i = 0; i < count; i++) {
            //The x motion of notes is their color
            ClientParticleHelper.spawnScaled(ParticleTypes.NOTE, top.x + randomOffset(size) * 3, top.y + 0.2 + mob.getRandom().nextDouble() * 0.4,
                    top.z + randomOffset(size) * 3, mob.getRandom().nextInt(25) / 24d, 0, 0, getParticleScale());
        }
    }

    /**
     * Called from an entity event when a taming attempt failed. A short huff of smoke like wolves
     */
    public void spawnTamingFailedParticles() {
        if (!isEnabled()) {
            return;
        }
        Vec3 top = guessHeadTop();
        float size = getSize();
        int count = Mth.clamp(Math.round(size * 3), 4, 10);
        for (int i = 0; i < count; i++) {
            ClientParticleHelper.spawnScaled(ParticleTypes.SMOKE, top.x + randomOffset(size) * 3, top.y + randomOffset(size), top.z + randomOffset(size) * 3,
                    mob.getRandom().nextGaussian() * 0.02, 0.05, mob.getRandom().nextGaussian() * 0.02, getParticleScale());
        }
    }

    private float getSize() {
        return Mth.clamp(mob.getBbWidth(), 0.3f, 4);
    }

    /**
     * @return size multiplier for particles. Babies are smaller than adults because the width depends on the age
     */
    private float getParticleScale() {
        return Mth.clamp(mob.getBbWidth() * 0.6f, 0.5f, 1.5f);
    }

    /**
     * Client config option only
     */
    private static boolean isEnabled() {
        return FossilConfig.isEnabled(FossilConfig.STATUS_PARTICLES);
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

    /**
     * @return the approximate position of the mouth, slightly below the snout
     */
    private Vec3 guessMouthPosition(Vec3 forward) {
        AABB box = findHeadBox();
        if (box != null) {
            return box.getCenter().add(forward.scale(box.getXsize() * 0.5)).subtract(0, box.getYsize() * 0.4, 0);
        }
        return mob.position().add(forward.scale(mob.getBbWidth() * 0.5)).add(0, mob.getBbHeight() * 0.25, 0);
    }

    /**
     * @return the approximate position of the top of the head. Uses the head hitbox if the mob has one
     */
    private Vec3 guessHeadTop() {
        AABB box = findHeadBox();
        if (box != null) {
            return new Vec3(box.getCenter().x, box.maxY, box.getCenter().z);
        }
        Vec3 forward = Vec3.directionFromRotation(0, mob.yBodyRot);
        return mob.position().add(forward.scale(mob.getBbWidth() * 0.3)).add(0, mob.getBbHeight(), 0);
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
    }

    @Override
    public void load(CompoundTag tag) {
    }
}

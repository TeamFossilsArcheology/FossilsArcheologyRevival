package com.github.teamfossilsarcheology.fossil.entity.util;

import com.github.teamfossilsarcheology.fossil.entity.data.Attribute;
import com.github.teamfossilsarcheology.fossil.entity.data.EntityDataLoader;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.SwimmingAnimal;
import com.github.teamfossilsarcheology.fossil.tags.ModBlockTags;
import it.unimi.dsi.fastutil.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.time.Month;
import java.time.MonthDay;
import java.time.ZoneId;
import java.util.List;
import java.util.function.Predicate;

public class Util {
    public static final int IMMOBILE = 0;
    public static final int ATTACK = 5;
    public static final int SLEEP = 10;
    public static final int NEEDS = 15;
    public static final int WANDER = 20;
    public static final int LOOK = 25;
    public static final float SWING_ANIM_THRESHOLD = 0.08f;

    public static boolean isAprilFools() {
        return MonthDay.now(ZoneId.systemDefault()).equals(MonthDay.of(Month.APRIL, 1));
    }

    public static void spawnParticles(Level level, ParticleOptions particleOptions, int count, AABB aabb) {
        for (int i = 0; i < count; i++) {
            double motionX = level.getRandom().nextGaussian() * 0.07;
            double motionY = level.getRandom().nextGaussian() * 0.07;
            double motionZ = level.getRandom().nextGaussian() * 0.07;
            float x = (float) (level.getRandom().nextFloat() * (aabb.maxX - aabb.minX) + aabb.minX);
            float y = (float) (level.getRandom().nextFloat() * (aabb.maxY - aabb.minY) + aabb.minY);
            float z = (float) (level.getRandom().nextFloat() * (aabb.maxZ - aabb.minZ) + aabb.minZ);
            level.addParticle(particleOptions, x, y, z, motionX, motionY, motionZ);
        }
    }

    public static void spawnParticles(Entity entity, ParticleOptions particleOptions, int count) {
        spawnParticles(entity.level, particleOptions, count, entity.getBoundingBoxForCulling());
    }

    public static void spawnItemParticles(Entity entity, Item item, int count) {
        spawnItemParticles(entity.level, item, count, entity.getBoundingBoxForCulling());
    }

    public static void spawnItemParticles(Level level, Item item, int count, AABB aabb) {
        spawnParticles(level, new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(item)), count, aabb);
    }

    public static boolean isEntitySmallerThan(Entity entity, float size) {
        return entity.getBbWidth() <= size;
    }

    public static boolean canBreak(Level level, BlockPos targetPos, float maxHardness) {
        BlockState state = level.getBlockState(targetPos);
        if (state.is(ModBlockTags.UNBREAKABLE) || state.getDestroySpeed(level, targetPos) >= maxHardness || state.getDestroySpeed(level, targetPos) < 0) {
            return false;
        }
        return !state.getCollisionShape(level, targetPos).isEmpty() && state.getFluidState().isEmpty();
    }

    public static boolean canReachPrey(Prehistoric prehistoric, Entity target) {
        return prehistoric.getEntityHitboxData().getAttackBounds().intersects(target.getBoundingBox()) && prehistoric.getSensing().hasLineOfSight(target);
    }

    public static boolean canSeeFood(Prehistoric dino, BlockPos position) {
        Vec3 target = new Vec3(position.getX() + 0.5, position.getY(), position.getZ() + 0.5);
        ClipContext.Fluid fluid = ClipContext.Fluid.NONE;
        if (!(dino instanceof SwimmingAnimal)) {
            fluid = ClipContext.Fluid.ANY;
        }
        BlockHitResult rayTrace = dino.getLevel().clip(new ClipContext(dino.getEyePosition(), target, ClipContext.Block.COLLIDER, fluid, dino));
        return position.equals(rayTrace.getBlockPos());
    }

    /**
     * Returns the average blocks per second for the given {@link net.minecraft.world.entity.ai.attributes.Attributes#MOVEMENT_SPEED MOVEMENT_SPEED} value.
     * Should be usable for all mobs using {@link com.github.teamfossilsarcheology.fossil.entity.ai.control.SmoothTurningMoveControl SmoothTurningMoveControl}
     * with speed values ranging from ~0.08 to ~0.25
     * <p>
     * Assumes default block friction of 0.6
     */
    public static double attributeToSpeed(double speed) {
        //Redid the calculations and both of my old values really could have been simplified
        //Version 1: 42.42624 * Math.pow(speed, 1.98832)
        //Version 2: 44.23174 * Mth.square(speed) - 0.504912 * speed + 0.0592455;
        //Full version: 20 * (0.98 * Mth.square(speed) * (0.21600002f / (friction * friction * friction))) / (1 - 0.91f * friction);
        //Final version with default friction:
        return 43.1718061674 * Mth.square(speed);
    }

    /**
     * @param referenceSize the size at which the mob turns 15 degrees per tick
     */
    public static float turnSpeedForSize(float size, float referenceSize) {
        return Mth.clamp(90 * (float) Math.pow(15 / 90d, size / referenceSize), 5, 90);
    }

    public static double calculateSpeed(EntityDataLoader.Data data, float scale, boolean swim) {
        Attribute attributes = data.attributes();
        double baseSpeed = swim ? attributes.baseSwimSpeed() : attributes.baseSpeed();
        double minSpeed = swim ? attributes.minSwimSpeed() : attributes.minSpeed();
        double maxSpeed = swim ? attributes.maxSwimSpeed() : attributes.maxSpeed();
        double newSpeed = baseSpeed;
        boolean minAbove1 = data.minScale() >= 1;
        boolean maxBelow1 = data.maxScale() <= 1;
        //baseSpeed is for scale=1
        if (scale < 1) {
            float min = data.minScale();
            float max = maxBelow1 ? data.maxScale() : 1;
            if (min != max) {
                //Sets maxSpeed as upper limit if maxScale is below 1
                newSpeed = Mth.lerp((scale - min) / (max - min), minSpeed, maxBelow1 ? maxSpeed : baseSpeed);
            }
        } else {
            float min = data.minScale() < 1 ? 1 : data.minScale();
            float max = data.maxScale();
            if (max != min) {
                //Sets minSpeed as lower limit if minScale is above 1
                newSpeed = Mth.lerp((scale - min) / (max - min), minAbove1 ? minSpeed : baseSpeed, maxSpeed);
            } else {
                //scale == maxScale == 1
                newSpeed = maxSpeed;
            }
        }
        return newSpeed;
    }

    /**
     * Returns the nearest visible entity of a given class
     *
     * @param entityClazz the class to search for
     * @param attacker    the mob to search around
     * @param searchArea  the area to search in
     * @param predicate   additional tests
     */
    @Nullable
    public static <T extends Entity> T getNearestEntity(Class<? extends T> entityClazz, Mob attacker, AABB searchArea, Predicate<T> predicate) {
        List<? extends T> entities = attacker.level.getEntitiesOfClass(entityClazz, searchArea, entity -> true);
        double shortestDist = -1;
        T target = null;
        for (T entity : entities) {
            if (!attacker.getSensing().hasLineOfSight(entity) || !predicate.test(entity)) continue;
            double currentDist = entity.distanceToSqr(attacker);
            if (shortestDist != -1 && currentDist >= shortestDist) continue;
            shortestDist = currentDist;
            target = entity;
        }
        return target;
    }

    /**
     * Rotates and wraps a given y rotation(0° pos Z, -90° pos X, 90° neg X, 180/-180° neg Z) 90° clockwise (90° pos Z, 0° pos X, 180/-180° neg X, -90 neg Z).
     */
    public static float yRotToYaw(double yRot) {
        return (float) Mth.wrapDegrees(yRot + 90);
    }

    /**
     * Rotates and wraps a given yaw rotation(90° pos Z, 0° pos X, 180/-180° neg X, -90 neg Z) 90° counter-clockwise (0° pos Z, -90° pos X, 90° neg X, 180/-180° neg Z)
     */
    public static float yawToYRot(double yaw) {
        return (float) Mth.wrapDegrees(yaw - 90);
    }

    public static float clampTo360(double x) {
        //x mod y behaving the same way as Math.floorMod but with doubles
        return (float) (x - Math.floor(x / 360) * 360);
    }

    /**
     * Maps the given value in the range [{@code -from}, {@code from}] to [{@code -to}, {@code to}]. Any value outside that range gets clamped
     */
    public static float clampedMap(float value, float from, float to) {
        return Mth.clamp(value / from, -1, 1) * to;
    }

    public static float clampedMap(float value, float fromStart, float fromEnd, float toStart, float toEnd) {
        return Mth.clampedMap(value, fromStart, fromEnd, toStart, toEnd);
    }

    /**
     * Returns the directional vector from start to end
     */
    public static Vec3 directionVecTo(Entity start, Entity end) {
        return end.position().subtract(start.position());
    }

    public static boolean movingAwayFrom(Entity target, Entity start) {
        return target.getDeltaMovement().length() > 0.2 && target.getDeltaMovement().dot(directionVecTo(start, target)) > 0;
    }

    /**
     * Returns the side of the given aabb closest to the edge of the block position
     */
    public static Pair<Direction, Double> getClosestSide(AABB bounding, BlockPos blockPos) {
        //I'm sure there is a smarter way to do this but this is simple enough
        AABB aabb = bounding.move(Vec3.atBottomCenterOf(blockPos).scale(-1));
        double maxX = Math.abs(Math.abs(aabb.maxX) - 0.5);
        double minZ = Math.abs(Math.abs(aabb.minZ) - 0.5);
        double maxZ = Math.abs(Math.abs(aabb.maxZ) - 0.5);
        double smallest = Math.abs(Math.abs(aabb.minX) - 0.5);
        Direction dir = Direction.WEST;
        if (maxX < smallest) {
            smallest = maxX;
            dir = Direction.EAST;
        }
        if (minZ < smallest) {
            smallest = minZ;
            dir = Direction.NORTH;
        }
        if (maxZ < smallest) {
            smallest = maxZ;
            dir = Direction.SOUTH;
        }
        return Pair.of(dir, smallest);
    }

    /**
     * Looks for a small offset that lets the current (already grown) bounding box of the entity fit without colliding with blocks. The center may move by up
     * to half the size difference in each direction, mirroring the search area of {@link Level#findFreePosition} without its cost for large entities.
     *
     * @return the offset to move by, or {@code null} if no free position was found
     */
    public static @Nullable Vec3 fastFindFreePosition(Entity entity, double wDiff, double hDiff) {
        AABB box = entity.getBoundingBox();
        if (isFreeOfBlocks(entity, box)) {
            //Don't bother searching if it's an adult mob or everything is fine
            return Vec3.ZERO;
        }
        //Number of steps depends on size difference. Only uncommon actions like chicken essence have a large difference and need more expensive checks
        int steps = Mth.clamp(Mth.ceil(wDiff / 0.5), 1, 4);
        double hStep = wDiff / 2 / steps;
        double[] yOffsets = {0, hDiff / 2, -hDiff / 2};
        Vec3 best = null;
        double bestDist = Double.MAX_VALUE;
        for (double dy : yOffsets) {
            for (int x = -steps; x <= steps; x++) {
                for (int z = -steps; z <= steps; z++) {
                    double dx = x * hStep;
                    double dz = z * hStep;
                    double dist = dx * dx + dy * dy + dz * dz;
                    if (dist < bestDist && isFreeOfBlocks(entity, box.move(dx, dy, dz))) {
                        best = new Vec3(dx, dy, dz);
                        bestDist = dist;
                    }
                }
            }
            if (best != null) {
                return best;
            }
        }
        return null;
    }

    private static boolean isFreeOfBlocks(Entity entity, AABB box) {
        return entity.level.getWorldBorder().isWithinBounds(box) && !entity.level.getBlockCollisions(entity, box).iterator().hasNext();
    }

    public static <E extends Enum<E>> E enumByOrdinal(E[] values, int ordinal, E fallback) {
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : fallback;
    }
}

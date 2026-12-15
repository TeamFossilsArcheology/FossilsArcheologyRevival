package com.github.teamfossilsarcheology.fossil.client.renderer;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricSwimming;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.util.RenderUtils;

import java.util.Map;
import java.util.WeakHashMap;

public class RidingPlayerRenderer {
    /**
     * The rider_pos bone matrix relative to the pose the mob was dispatched with to prevent it from breaking if thr mob gets rendered at different times from the player
     */
    private static final Map<Entity, Matrix4f> poses = new WeakHashMap<>();
    private static final Map<Entity, GeoBone> bones = new WeakHashMap<>();

    /**
     * @param dispatchedPose the pose at the start of the mob render call (GeoEntityRenderer#dispatchedMat)
     * @param bonePose       the current pose inside the rider_pos bone
     */
    public static void addPose(Entity entity, Matrix4f dispatchedPose, Matrix4f bonePose) {
        poses.put(entity, RenderUtils.invertAndMultiplyMatrices(bonePose.copy(), dispatchedPose));
    }

    public static void addBone(Entity entity, GeoBone bone) {
        bones.put(entity, bone);
    }

    /**
     * @return whether the player model should be attached to the rider_pos bone
     */
    public static boolean shouldApplyRidePose(Prehistoric prehistoric, Player player) {
        if (prehistoric instanceof PrehistoricSwimming swimming && swimming.isDoingGrabAttack()) {
            return false;
        }
        return prehistoric.getRidingPlayer() == player;
    }

    /**
     * Apply the rotation and position from the rider_pos bone. This way animations also move the player model
     */
    public static void applyRideOrientationToPoseStack(float partialTicks, PoseStack poseStack, Prehistoric prehistoric, Player player) {
        Matrix4f relativePose = poses.get(prehistoric);
        if (relativePose == null) {
            return;
        }
        GeoBone bone = bones.get(prehistoric);
        if (bone == null) {
            return;
        }
        //move pose stack to where the mob is rendered in this pass
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        Vec3 mobPos = lerpPos(prehistoric, partialTicks).add(dispatcher.getRenderer(prehistoric).getRenderOffset(prehistoric, partialTicks));
        Vec3 playerPos = lerpPos(player, partialTicks).add(dispatcher.getRenderer(player).getRenderOffset(player, partialTicks));
        Vec3 offset = mobPos.subtract(playerPos);
        poseStack.translate(offset.x, offset.y, offset.z);
        //apply the transformations of the mob renderer and bones down to rider_pos
        PoseStack.Pose last = poseStack.last();
        last.pose().multiply(relativePose);
        Matrix3f normal = new Matrix3f(relativePose);
        float det = normal.determinant();
        if (det > 1.0E-6f) {
            //remove the scale so that the normals stay correct
            normal.mul(1 / (float) Math.cbrt(det));
            last.normal().mul(normal);
        }
        //translate player model to rider pos
        RenderUtils.translateToPivotPoint(poseStack, bone); //poseStack.translate(x/16, y/16, z/16);
        //scale down player model
        float s = 1 / (prehistoric.getScale());
        poseStack.scale(s, s, s);
        //translate player model by riding offset 1.8 * 0.3125 + a little bit
        double playerTranslate = -0.65;
        poseStack.translate(0, playerTranslate, 0);
        float yaw = Mth.lerp(partialTicks, prehistoric.yBodyRotO, prehistoric.yBodyRot);
        //Fix player rotation to vehicle rotation
        poseStack.mulPose(Vector3f.YP.rotationDegrees(yaw - 180));
    }

    /**
     * Same interpolation as LevelRenderer#renderEntity
     */
    private static Vec3 lerpPos(Entity entity, float partialTicks) {
        return new Vec3(Mth.lerp(partialTicks, entity.xOld, entity.getX()), Mth.lerp(partialTicks, entity.yOld, entity.getY()), Mth.lerp(partialTicks, entity.zOld, entity.getZ()));
    }

    public static float getRotation(float partialTicks, LivingEntity livingEntity, float previous) {
        boolean returnPrevious = false;//TODO: Is there a use case?
        if (returnPrevious) {
            return previous;
        }
        return Mth.lerp(partialTicks, livingEntity.yBodyRotO, livingEntity.yBodyRot);
    }
}

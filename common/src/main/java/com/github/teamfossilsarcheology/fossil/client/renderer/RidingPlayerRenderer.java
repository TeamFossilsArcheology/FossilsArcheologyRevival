package com.github.teamfossilsarcheology.fossil.client.renderer;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricSwimming;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.util.RenderUtils;

import java.util.Map;
import java.util.WeakHashMap;

public class RidingPlayerRenderer {
    private static final Map<Entity, Matrix4f> poses = new WeakHashMap<>();
    private static final Map<Entity, GeoBone> bones = new WeakHashMap<>();

    public static void addPose(Entity entity, Matrix4f pose) {
        poses.put(entity, pose);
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
        Matrix4f matrix4f = poses.get(prehistoric);
        if (matrix4f == null) {
            return;
        }
        GeoBone bone = bones.get(prehistoric);
        if (bone == null) {
            return;
        }
        poseStack.last().pose().load(matrix4f);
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

    public static float getRotation(float partialTicks, LivingEntity livingEntity, float previous) {
        boolean returnPrevious = false;//TODO: Is there a use case?
        if (returnPrevious) {
            return previous;
        }
        return Mth.lerp(partialTicks, livingEntity.yBodyRotO, livingEntity.yBodyRot);
    }
}

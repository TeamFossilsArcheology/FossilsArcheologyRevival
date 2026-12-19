package com.github.teamfossilsarcheology.fossil.compat.geckolib;

import com.github.teamfossilsarcheology.fossil.entity.animation.ProceduralTurnAnimation;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricAnimatable;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.state.BoneSnapshot;

import java.util.*;
import java.util.regex.Pattern;

/**
 * Applies the rotations of {@link ProceduralTurnAnimation} to the neck, head and tail bones of a model.
 * <p>
 * The body bones are derived from the hierarchy: The deepest bone shared by the head and tail chain is treated as the hips.
 * Bones between the hips and the neck (e.g. upperBody, chest) follow the head and bones between the hips and the tail (e.g. basin) follow the tail.
 * The hips themselves are never rotated because the legs are often not attached to them.
 * <p>
 * If the model has a {@code pitch_root} bone it gets the x rotation of the body. The tail trails behind and the front (body, neck, head) leads that pitch
 */
public class ProceduralBoneRotations {
    //TODO: Unify bone names across models would help here. Or maybe define the bones in data/assets
    private static final Pattern TAIL = Pattern.compile("(?i)tail\\d*");
    private static final Pattern NECK = Pattern.compile("(?i)neck\\d*");
    private static final Pattern HEAD = Pattern.compile("(?i)head\\d*");
    private static final String PITCH_ROOT = "pitch_root";
    /** How much of the head rotation is applied to the actual head bone if there are neck bones */
    private static final float HEAD_SHARE = 0.4f;
    /** How much of the head rotation is applied to the front body bones (between hips and neck) */
    //TODO: Check triceratops. Its legs are also an issue on riding system
    private static final float FRONT_BODY_SHARE = 0.2f;
    /** How much of the tail curve is applied to the back body bones (between hips and tail) */
    private static final float BACK_BODY_SHARE = 0.15f;
    /** Keyed by the bone map of the AnimationProcessor which is replaced whenever the model is reloaded */
    private static final Map<Map<String, CoreGeoBone>, BoneChains> CACHE = Collections.synchronizedMap(new WeakHashMap<>());

    /**
     * Applies the procedural segments to the bones
     */
    public static void apply(PrehistoricAnimatable<?> mob, float partialTick, Map<String, CoreGeoBone> modelBones, Map<String, BoneSnapshot> boneSnapshots) {
        ProceduralTurnAnimation turnAnimation = mob.getProceduralTurnAnimation();
        if (modelBones.isEmpty()) {
            return;
        }
        BoneChains bones = CACHE.get(modelBones);
        CoreGeoBone firstBone = modelBones.values().iterator().next();
        if (bones == null || bones.firstBone != firstBone) {
            bones = BoneChains.create(modelBones.values(), firstBone);
            CACHE.put(modelBones, bones);
        }
        boolean pitch = bones.pitchRoot != null;
        if (pitch) {
            addRotation(bones.pitchRoot, turnAnimation.getBodyXRot(partialTick), 0, boneSnapshots);
            addCurveYRot(bones.front, 0, 1, turnAnimation::getFrontXRot, null, partialTick, boneSnapshots);
        }
        if ((turnAnimation.isFrozen() || mob.canRotateHeadProcedurally()) && bones.head != null) {
            float headYRot = turnAnimation.getHeadYRot(partialTick);
            if (!bones.frontBody.isEmpty()) {
                float frontYRot = headYRot * FRONT_BODY_SHARE / bones.frontBody.size();
                for (CoreGeoBone front : bones.frontBody) {
                    addRotation(front, 0, frontYRot, boneSnapshots);
                }
                headYRot *= 1 - FRONT_BODY_SHARE;
            }
            float headXRot = turnAnimation.getHeadXRot(partialTick);
            if (bones.necks.isEmpty()) {
                addRotation(bones.head, headXRot, headYRot, boneSnapshots);
            } else {
                addRotation(bones.head, headXRot * HEAD_SHARE, headYRot * HEAD_SHARE, boneSnapshots);
                //Split remaining share between neck bones
                //TODO: all bones are get the same values (also true for tails). This might look weird
                float neckYRot = headYRot * (1 - HEAD_SHARE) / bones.necks.size();
                float neckXRot = headXRot * (1 - HEAD_SHARE) / bones.necks.size();
                for (CoreGeoBone neck : bones.necks) {
                    addRotation(neck, neckXRot, neckYRot, boneSnapshots);
                }
            }
        }
        //The back body takes the start of the tail curve and the tail the rest so that the tip still ends up at the same angle
        float tailStart = bones.backBody.isEmpty() ? 0 : BACK_BODY_SHARE;
        Curve tailXRot = pitch ? turnAnimation::getTailXRot : null;
        addCurveYRot(bones.backBody, 0, tailStart, tailXRot, turnAnimation::getTailYRot, partialTick, boneSnapshots);
        addCurveYRot(bones.tail, tailStart, 1, tailXRot, turnAnimation::getTailYRot, partialTick, boneSnapshots);
    }

    private static void addCurveYRot(List<CoreGeoBone> bones, float from, float to, @Nullable Curve xCurve, @Nullable Curve yCurve, float partialTick,
                                     Map<String, BoneSnapshot> boneSnapshots) {
        int count = bones.size();
        for (int i = 0; i < count; i++) {
            float start = Mth.lerp((float) i / count, from, to);
            float end = Mth.lerp((float) (i + 1) / count, from, to);
            float xRot = xCurve == null ? 0 : xCurve.get(end, partialTick) - xCurve.get(start, partialTick);
            float yRot = yCurve == null ? 0 : yCurve.get(end, partialTick) - yCurve.get(start, partialTick);
            addRotation(bones.get(i), xRot, yRot, boneSnapshots);
        }
    }

    @FunctionalInterface
    private interface Curve {
        /**
         * @param position position along the curve from 0 to 1
         * @return rotation in degrees at that position
         */
        float get(float position, float partialTick);
    }

    /**
     * Adds the rotations on top of the animations
     *
     * @param xRot in degrees, positive looks down
     * @param yRot in degrees, relative to the body like {@link Entity#getYRot()}
     */
    private static void addRotation(CoreGeoBone bone, float xRot, float yRot, Map<String, BoneSnapshot> boneSnapshots) {
        BoneSnapshot snapshot = boneSnapshots.get(bone.getName());
        if (snapshot == null || (xRot == 0 && yRot == 0)) {
            return;
        }
        if (!bone.hasRotationChanged()) {
            //Start from the model values instead of the last frame
            BoneSnapshot initial = bone.getInitialSnapshot();
            bone.setRotX(initial.getRotX());
            bone.setRotY(initial.getRotY());
            bone.setRotZ(initial.getRotZ());
        }
        bone.setRotX(bone.getRotX() - xRot * Mth.DEG_TO_RAD);
        bone.setRotY(bone.getRotY() - yRot * Mth.DEG_TO_RAD);
        snapshot.updateRotation(bone.getRotX(), bone.getRotY(), bone.getRotZ());
        snapshot.startRotAnim();
        bone.markRotationAsChanged();
    }

    private record BoneChains(CoreGeoBone firstBone, List<CoreGeoBone> frontBody, List<CoreGeoBone> necks, CoreGeoBone head, List<CoreGeoBone> front,
                              List<CoreGeoBone> backBody, List<CoreGeoBone> tail, CoreGeoBone pitchRoot) {

        private static BoneChains create(Collection<CoreGeoBone> bones, CoreGeoBone firstBone) {
            CoreGeoBone pitchRoot = bones.stream().filter(bone -> PITCH_ROOT.equalsIgnoreCase(bone.getName())).findFirst().orElse(null);
            List<CoreGeoBone> neck = longestChain(bones, NECK);
            CoreGeoBone head = null;
            for (CoreGeoBone bone : bones) {
                if (HEAD.matcher(bone.getName()).matches() && !hasAncestor(bone, HEAD)) {
                    if (neck.isEmpty() || isAncestor(neck.get(neck.size() - 1), bone)) {
                        //The head closest to the neck
                        head = bone;
                        break;
                    }
                }
            }
            if (head == null) {
                //In case we have no head or a head not attached to the existing necks though idk if any of our mobs are like that
                neck = List.of();
            }
            List<CoreGeoBone> tail = longestChain(bones, TAIL);
            List<CoreGeoBone> frontBody = List.of();
            List<CoreGeoBone> backBody = List.of();
            CoreGeoBone headStart = neck.isEmpty() ? head : neck.get(0);
            if (!tail.isEmpty() && headStart != null) {
                List<CoreGeoBone> frontPath = pathFromRoot(headStart);
                List<CoreGeoBone> backPath = pathFromRoot(tail.get(0));
                int shared = 0;
                while (shared < frontPath.size() && shared < backPath.size() && frontPath.get(shared) == backPath.get(shared)) {
                    shared++;
                }
                //Only if both chains share a hip bone that is neither part of the head nor the tail chain
                if (shared > 0 && shared < frontPath.size() && shared < backPath.size()) {
                    frontBody = List.copyOf(frontPath.subList(shared, frontPath.size() - 1));
                    backBody = List.copyOf(backPath.subList(shared, backPath.size() - 1));
                }
            }
            List<CoreGeoBone> front = new ArrayList<>(frontBody);
            front.addAll(neck);
            if (head != null) {
                front.add(head);
            }
            //The pitch root rotates the whole body, so it must never be rotated again as part of a chain
            front.remove(pitchRoot);
            return new BoneChains(firstBone, frontBody, neck, head, List.copyOf(front), backBody, tail, pitchRoot);
        }

        private static List<CoreGeoBone> pathFromRoot(CoreGeoBone bone) {
            List<CoreGeoBone> path = new ArrayList<>();
            for (CoreGeoBone current = bone; current != null; current = current.getParent()) {
                path.add(current);
            }
            Collections.reverse(path);
            return path;
        }

        /**
         * @return the longest chain of bones matching the pattern where each bone is the child of the previous one
         */
        private static List<CoreGeoBone> longestChain(Collection<CoreGeoBone> bones, Pattern pattern) {
            List<CoreGeoBone> longest = List.of();
            for (CoreGeoBone root : bones) {
                if (!pattern.matcher(root.getName()).matches()) {
                    continue;
                }
                if (root.getParent() != null && pattern.matcher(root.getParent().getName()).matches()) {
                    //Not final neck/tail
                    continue;
                }
                List<CoreGeoBone> chain = new ArrayList<>();
                CoreGeoBone current = root;
                while (current != null) {
                    chain.add(current);
                    current = current.getChildBones().stream().filter(child -> pattern.matcher(child.getName()).matches()).findFirst().orElse(null);
                }
                if (chain.size() > longest.size()) {
                    longest = chain;
                }
            }
            return longest;
        }

        private static boolean hasAncestor(CoreGeoBone bone, Pattern pattern) {
            for (CoreGeoBone parent = bone.getParent(); parent != null; parent = parent.getParent()) {
                if (pattern.matcher(parent.getName()).matches()) {
                    return true;
                }
            }
            return false;
        }

        private static boolean isAncestor(CoreGeoBone ancestor, CoreGeoBone bone) {
            for (CoreGeoBone parent = bone.getParent(); parent != null; parent = parent.getParent()) {
                if (parent == ancestor) {
                    return true;
                }
            }
            return false;
        }
    }
}

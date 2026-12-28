package com.github.teamfossilsarcheology.fossil.compat.geckolib;

import com.github.teamfossilsarcheology.fossil.entity.animation.ProceduralTurnAnimation;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricAnimatable;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.core.snapshot.BoneSnapshot;
import software.bernie.geckolib3.core.snapshot.DirtyTracker;
import software.bernie.geckolib3.geo.render.built.GeoBone;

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
 * <p>
 * The top level bones are lowered by {@link ProceduralTurnAnimation#getSink}. The hitboxes follow the bones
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
    //Threadsafe? Probably
    private static final Map<List<IBone>, BoneChains> CACHE = new IdentityHashMap<>();

    /**
     * Applies the procedural segments to the bones
     */
    public static void apply(PrehistoricAnimatable<?> mob, float partialTick, List<IBone> modelRenderList, Map<String, DirtyTracker> modelTracker, Map<String, Pair<IBone, BoneSnapshot>> boneSnapshots) {
        ProceduralTurnAnimation turnAnimation = mob.getProceduralTurnAnimation();
        if (modelRenderList.isEmpty()) {
            return;
        }
        BoneChains bones = CACHE.get(modelRenderList);
        if (bones == null || bones.firstBone != modelRenderList.get(0)) {
            bones = BoneChains.create(modelRenderList);
            CACHE.put(modelRenderList, bones);
        }
        float sink = turnAnimation.getSink(partialTick);
        if (sink != 0) {
            for (IBone root : bones.roots) {
                lower(root, sink, modelTracker, boneSnapshots);
            }
        }
        boolean pitch = bones.pitchRoot != null;
        if (pitch) {
            addRotation(bones.pitchRoot, turnAnimation.getBodyXRot(partialTick), 0, modelTracker, boneSnapshots);
            addCurveYRot(bones.front, 0, 1, turnAnimation::getFrontXRot, null, partialTick, modelTracker, boneSnapshots);
        }
        if ((turnAnimation.isFrozen() || mob.canRotateHeadProcedurally()) && bones.head != null) {
            float headYRot = turnAnimation.getHeadYRot(partialTick);
            if (!bones.frontBody.isEmpty()) {
                float frontYRot = headYRot * FRONT_BODY_SHARE / bones.frontBody.size();
                for (IBone front : bones.frontBody) {
                    addRotation(front, 0, frontYRot, modelTracker, boneSnapshots);
                }
                headYRot *= 1 - FRONT_BODY_SHARE;
            }
            float headXRot = turnAnimation.getHeadXRot(partialTick);
            if (bones.necks.isEmpty()) {
                addRotation(bones.head, headXRot, headYRot, modelTracker, boneSnapshots);
            } else {
                addRotation(bones.head, headXRot * HEAD_SHARE, headYRot * HEAD_SHARE, modelTracker, boneSnapshots);
                //Split remaining share between neck bones
                //TODO: all bones are get the same values (also true for tails). This might look weird
                float neckYRot = headYRot * (1 - HEAD_SHARE) / bones.necks.size();
                float neckXRot = headXRot * (1 - HEAD_SHARE) / bones.necks.size();
                for (IBone neck : bones.necks) {
                    addRotation(neck, neckXRot, neckYRot, modelTracker, boneSnapshots);
                }
            }
        }
        //The back body takes the start of the tail curve and the tail the rest so that the tip still ends up at the same angle
        float tailStart = bones.backBody.isEmpty() ? 0 : BACK_BODY_SHARE;
        Curve tailXRot = pitch ? turnAnimation::getTailXRot : null;
        addCurveYRot(bones.backBody, 0, tailStart, tailXRot, turnAnimation::getTailYRot, partialTick, modelTracker, boneSnapshots);
        addCurveYRot(bones.tail, tailStart, 1, tailXRot, turnAnimation::getTailYRot, partialTick, modelTracker, boneSnapshots);
    }

    private static void addCurveYRot(List<IBone> bones, float from, float to, @Nullable Curve xCurve, @Nullable Curve yCurve, float partialTick,
                                     Map<String, DirtyTracker> modelTracker, Map<String, Pair<IBone, BoneSnapshot>> boneSnapshots) {
        int count = bones.size();
        for (int i = 0; i < count; i++) {
            float start = Mth.lerp((float) i / count, from, to);
            float end = Mth.lerp((float) (i + 1) / count, from, to);
            float xRot = xCurve == null ? 0 : xCurve.get(end, partialTick) - xCurve.get(start, partialTick);
            float yRot = yCurve == null ? 0 : yCurve.get(end, partialTick) - yCurve.get(start, partialTick);
            addRotation(bones.get(i), xRot, yRot, modelTracker, boneSnapshots);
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
    private static void addRotation(IBone bone, float xRot, float yRot, Map<String, DirtyTracker> modelTracker, Map<String, Pair<IBone, BoneSnapshot>> boneSnapshots) {
        DirtyTracker tracker = modelTracker.get(bone.getName());
        Pair<IBone, BoneSnapshot> snapshotPair = boneSnapshots.get(bone.getName());
        if (tracker == null || snapshotPair == null || (xRot == 0 && yRot == 0)) {
            return;
        }
        if (!tracker.hasRotationChanged) {
            //Start from the model values instead of the last frame
            BoneSnapshot initial = bone.getInitialSnapshot();
            bone.setRotationX(initial.rotationValueX);
            bone.setRotationY(initial.rotationValueY);
            bone.setRotationZ(initial.rotationValueZ);
        }
        bone.setRotationX(bone.getRotationX() - xRot * Mth.DEG_TO_RAD);
        bone.setRotationY(bone.getRotationY() - yRot * Mth.DEG_TO_RAD);
        BoneSnapshot snapshot = snapshotPair.getRight();
        snapshot.rotationValueX = bone.getRotationX();
        snapshot.rotationValueY = bone.getRotationY();
        snapshot.rotationValueZ = bone.getRotationZ();
        snapshot.isCurrentlyRunningRotationAnimation = true;
        tracker.hasRotationChanged = true;
    }

    /**
     * Lowers the bone on top of the animations
     */
    private static void lower(IBone bone, float sink, Map<String, DirtyTracker> modelTracker, Map<String, Pair<IBone, BoneSnapshot>> boneSnapshots) {
        DirtyTracker tracker = modelTracker.get(bone.getName());
        Pair<IBone, BoneSnapshot> snapshotPair = boneSnapshots.get(bone.getName());
        if (tracker == null || snapshotPair == null) {
            return;
        }
        if (!tracker.hasPositionChanged) {
            //Start from the model values instead of the last frame
            bone.setPositionX(0);
            bone.setPositionY(0);
            bone.setPositionZ(0);
        }
        bone.setPositionY(bone.getPositionY() - sink);
        BoneSnapshot snapshot = snapshotPair.getRight();
        snapshot.positionOffsetX = bone.getPositionX();
        snapshot.positionOffsetY = bone.getPositionY();
        snapshot.positionOffsetZ = bone.getPositionZ();
        snapshot.isCurrentlyRunningPositionAnimation = true;
        tracker.hasPositionChanged = true;
    }

    private record BoneChains(IBone firstBone, List<IBone> roots, List<IBone> frontBody, List<IBone> necks, IBone head, List<IBone> front,
                              List<IBone> backBody, List<IBone> tail, IBone pitchRoot) {

        private static BoneChains create(List<IBone> bones) {
            IBone pitchRoot = bones.stream().filter(bone -> PITCH_ROOT.equalsIgnoreCase(bone.getName())).findFirst().orElse(null);
            List<IBone> neck = longestChain(bones, NECK);
            IBone head = null;
            for (IBone bone : bones) {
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
            List<IBone> tail = longestChain(bones, TAIL);
            List<IBone> frontBody = List.of();
            List<IBone> backBody = List.of();
            if (!tail.isEmpty() && (neck.isEmpty() ? head : neck.get(0)) instanceof GeoBone headStart) {
                List<IBone> frontPath = pathFromRoot(headStart);
                List<IBone> backPath = pathFromRoot((GeoBone) tail.get(0));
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
            List<IBone> front = new ArrayList<>(frontBody);
            front.addAll(neck);
            if (head != null) {
                front.add(head);
            }
            //The pitch root rotates the whole body, so it must never be rotated again as part of a chain
            front.remove(pitchRoot);
            List<IBone> roots = bones.stream().filter(bone -> bone instanceof GeoBone geoBone && geoBone.getParent() == null).toList();
            return new BoneChains(bones.get(0), roots, frontBody, neck, head, List.copyOf(front), backBody, tail, pitchRoot);
        }

        private static List<IBone> pathFromRoot(GeoBone bone) {
            List<IBone> path = new ArrayList<>();
            for (GeoBone current = bone; current != null; current = current.getParent()) {
                path.add(current);
            }
            Collections.reverse(path);
            return path;
        }

        /**
         * @return the longest chain of bones matching the pattern where each bone is the child of the previous one
         */
        private static List<IBone> longestChain(List<IBone> bones, Pattern pattern) {
            List<IBone> longest = List.of();
            for (IBone bone : bones) {
                if (!(bone instanceof GeoBone root) || !pattern.matcher(root.getName()).matches()) {
                    continue;
                }
                if (root.getParent() != null && pattern.matcher(root.getParent().getName()).matches()) {
                    //Not final neck/tail
                    continue;
                }
                List<IBone> chain = new ArrayList<>();
                GeoBone current = root;
                while (current != null) {
                    chain.add(current);
                    current = current.childBones.stream().filter(child -> pattern.matcher(child.getName()).matches()).findFirst().orElse(null);
                }
                if (chain.size() > longest.size()) {
                    longest = chain;
                }
            }
            return longest;
        }

        private static boolean hasAncestor(IBone bone, Pattern pattern) {
            if (!(bone instanceof GeoBone geoBone)) {
                return false;
            }
            for (GeoBone parent = geoBone.getParent(); parent != null; parent = parent.getParent()) {
                if (pattern.matcher(parent.getName()).matches()) {
                    return true;
                }
            }
            return false;
        }

        private static boolean isAncestor(IBone ancestor, IBone bone) {
            if (!(bone instanceof GeoBone geoBone)) {
                return false;
            }
            for (GeoBone parent = geoBone.getParent(); parent != null; parent = parent.getParent()) {
                if (parent == ancestor) {
                    return true;
                }
            }
            return false;
        }
    }
}

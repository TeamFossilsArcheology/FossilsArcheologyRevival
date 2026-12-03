package com.github.teamfossilsarcheology.fossil.compat.geckolib;

import com.github.teamfossilsarcheology.fossil.entity.animation.ProceduralTurnAnimation;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import net.minecraft.util.Mth;
import org.apache.commons.lang3.tuple.Pair;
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
 * Bones between the hips and the neck (e.g. upperBody, chest) follow the head
 */
public class ProceduralBoneRotations {
    //TODO: Unify bone names across models would help here. Or maybe define the bones in data/assets
    private static final Pattern TAIL = Pattern.compile("(?i)tail\\d*");
    private static final Pattern NECK = Pattern.compile("(?i)neck\\d*");
    private static final Pattern HEAD = Pattern.compile("(?i)head\\d*");
    /** How much of the head rotation is applied to the actual head bone if there are neck bones */
    private static final float HEAD_SHARE = 0.4f;
    /** How much of the head rotation is applied to the front body bones (between hips and neck) */
    //TOOD: Check triceratops. Its legs are also an issue on riding system
    private static final float FRONT_BODY_SHARE = 0.2f;
    //Threadsafe? Probably
    private static final Map<List<IBone>, BoneChains> CACHE = new IdentityHashMap<>();

    /**
     * Applies the procedural segments to the bones
     */
    public static void apply(Prehistoric mob, float partialTick, List<IBone> modelRenderList, Map<String, DirtyTracker> modelTracker, Map<String, Pair<IBone, BoneSnapshot>> boneSnapshots) {
        ProceduralTurnAnimation turnAnimation = mob.proceduralTurnAnimation;
        if (modelRenderList.isEmpty() || !turnAnimation.isEnabled()) {
            return;
        }
        BoneChains bones = CACHE.get(modelRenderList);
        if (bones == null || bones.firstBone != modelRenderList.get(0)) {
            bones = BoneChains.create(modelRenderList);
            CACHE.put(modelRenderList, bones);
        }
        if (!mob.isSleeping() && !mob.isWeak() && bones.head != null) {
            float headYRot = turnAnimation.getHeadYRot(partialTick);
            if (!bones.frontBody.isEmpty()) {
                float frontYRot = headYRot * FRONT_BODY_SHARE / bones.frontBody.size();
                for (IBone front : bones.frontBody) {
                    addYRot(front, frontYRot, modelTracker, boneSnapshots);
                }
                headYRot *= 1 - FRONT_BODY_SHARE;
            }
            if (bones.necks.isEmpty()) {
                addYRot(bones.head, headYRot, modelTracker, boneSnapshots);
            } else {
                addYRot(bones.head, headYRot * HEAD_SHARE, modelTracker, boneSnapshots);
                //Split remaining share between neck bones
                //TODO: all bones are get the same values (also true for tails). This might look weird
                float neckYRot = headYRot * (1 - HEAD_SHARE) / bones.necks.size();
                for (IBone neck : bones.necks) {
                    addYRot(neck, neckYRot, modelTracker, boneSnapshots);
                }
            }
        }
        int tailCount = bones.tail.size();
        for (int i = 0; i < tailCount; i++) {
            float start = turnAnimation.getTailYRot((float) i / tailCount, partialTick);
            float end = turnAnimation.getTailYRot((float) (i + 1) / tailCount, partialTick);
            addYRot(bones.tail.get(i), end - start, modelTracker, boneSnapshots);
        }
    }

    private static void addYRot(IBone bone, float yRot, Map<String, DirtyTracker> modelTracker, Map<String, Pair<IBone, BoneSnapshot>> boneSnapshots) {
        DirtyTracker tracker = modelTracker.get(bone.getName());
        Pair<IBone, BoneSnapshot> snapshotPair = boneSnapshots.get(bone.getName());
        if (tracker == null || snapshotPair == null || yRot == 0) {
            return;
        }
        if (!tracker.hasRotationChanged) {
            //Start from the model values instead of the last frame
            BoneSnapshot initial = bone.getInitialSnapshot();
            bone.setRotationX(initial.rotationValueX);
            bone.setRotationY(initial.rotationValueY);
            bone.setRotationZ(initial.rotationValueZ);
        }
        bone.setRotationY(bone.getRotationY() - yRot * Mth.DEG_TO_RAD);
        BoneSnapshot snapshot = snapshotPair.getRight();
        snapshot.rotationValueX = bone.getRotationX();
        snapshot.rotationValueY = bone.getRotationY();
        snapshot.rotationValueZ = bone.getRotationZ();
        snapshot.isCurrentlyRunningRotationAnimation = true;
        tracker.hasRotationChanged = true;
    }

    private record BoneChains(IBone firstBone, List<IBone> frontBody, List<IBone> necks, IBone head, List<IBone> tail) {

        private static BoneChains create(List<IBone> bones) {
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
                }
            }
            return new BoneChains(bones.get(0), frontBody, neck, head, tail);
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

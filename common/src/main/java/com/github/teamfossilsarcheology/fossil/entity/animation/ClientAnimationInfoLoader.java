package com.github.teamfossilsarcheology.fossil.entity.animation;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.compat.geckolib.JsonKeyFrameUtilsOverride;
import com.google.common.collect.ImmutableMap;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import software.bernie.geckolib3.core.builder.Animation;
import software.bernie.geckolib3.core.easing.EasingType;
import software.bernie.geckolib3.core.keyframe.BoneAnimation;
import software.bernie.geckolib3.core.keyframe.KeyFrame;
import software.bernie.geckolib3.core.keyframe.VectorKeyFrameList;
import software.bernie.geckolib3.file.AnimationFile;
import software.bernie.geckolib3.resource.GeckoLibCache;
import software.bernie.shadowed.eliotlash.mclib.math.IValue;

import java.util.*;

/**
 * Loads dino animation server information from data/animations files
 */
public class ClientAnimationInfoLoader extends AnimationInfoLoader<ClientAnimationInfo> {
    private static final BakedAnimationInfo<ClientAnimationInfo> EMPTY = new BakedAnimationInfo<>(Object2ObjectMaps.emptyMap());
    public static final ClientAnimationInfoLoader INSTANCE = new ClientAnimationInfoLoader(new GsonBuilder().create());
    private Map<ResourceLocation, BakedAnimationInfo<ClientAnimationInfo>> clientAnimationInfos = ImmutableMap.of();

    public ClientAnimationInfoLoader(Gson gson) {
        super(gson, "animation_data");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> jsons, ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<ResourceLocation, Map<String, Double>> data = new Object2ObjectOpenHashMap<>();
        for (Map.Entry<ResourceLocation, JsonElement> fileEntry : jsons.entrySet()) {
            if (!(fileEntry.getValue() instanceof JsonObject root) || !fileEntry.getKey().getNamespace().equals(FossilMod.MOD_ID)) {
                continue;
            }
            ImmutableMap.Builder<String, Double> innerBuilder = ImmutableMap.builder();
            for (Map.Entry<String, JsonElement> entry : GsonHelper.getAsJsonObject(root, "animations").getAsJsonObject().entrySet()) {
                JsonObject animationObj = entry.getValue().getAsJsonObject();
                double blockSpeed = animationObj.has("blocks_per_second") ? GsonHelper.getAsDouble(animationObj, "blocks_per_second") : 0;
                innerBuilder.put(entry.getKey(), blockSpeed);
            }
            ResourceLocation path = FossilMod.location("animations/" + fileEntry.getKey().getPath() + ".animation.json");
            data.put(path, innerBuilder.build());
        }

        //Client side. Copy from geckolib
        ImmutableMap.Builder<ResourceLocation, BakedAnimationInfo<ClientAnimationInfo>> builder = ImmutableMap.builder();
        for (Map.Entry<ResourceLocation, AnimationFile> fileEntry : GeckoLibCache.getInstance().getAnimations().entrySet()) {
            if (!fileEntry.getKey().getNamespace().equals(FossilMod.MOD_ID)) {
                continue;
            }
            Map<String, ClientAnimationInfo> bakedMap = new Object2ObjectOpenHashMap<>();
            //Copy the animation set so that we can add the new backwards animation during the loop
            for (Map.Entry<String, Animation> animationEntry : new HashSet<>(fileEntry.getValue().animations().entrySet())) {
                double blocksPerSecond = data.getOrDefault(fileEntry.getKey(), new HashMap<>()).getOrDefault(animationEntry.getKey(), 0.0);
                bakedMap.put(animationEntry.getKey(), new ClientAnimationInfo(animationEntry.getValue(), blocksPerSecond));
                if (AnimationCategory.WALK.canMapAnimation(animationEntry.getKey())) {
                    Animation backwards = createBackwardsWalk(animationEntry.getValue());
                    fileEntry.getValue().putAnimation(backwards.animationName, backwards);
                    bakedMap.put(backwards.animationName, new ClientAnimationInfo(backwards, blocksPerSecond));
                }
            }
            builder.put(fileEntry.getKey(), new BakedAnimationInfo<>(bakedMap));
        }
        clientAnimationInfos = builder.build();
        FossilMod.LOGGER.info("Loaded {} client animations for {} entities", clientAnimationInfos.values().stream().map(info -> info.animations().size()).reduce(Integer::sum).orElse(0), clientAnimationInfos.size());
        AnimationCategoryLoader.CLIENT.apply(clientAnimationInfos);
    }

    @Override
    public Map<ResourceLocation, BakedAnimationInfo<ClientAnimationInfo>> getAnimationInfos() {
        return clientAnimationInfos;
    }

    /**
     * Returns all animations for a given dino in the same format as the client receives them
     *
     * @param animationFile the animation file "animations/xyz.animation.json"
     * @return a map containing all animations for a given dino
     */
    public BakedAnimationInfo<ClientAnimationInfo> getAnimations(ResourceLocation animationFile) {
        return clientAnimationInfos.getOrDefault(animationFile, EMPTY);
    }

    private Animation createBackwardsWalk(Animation walk) {
        Animation anim = new Animation();
        anim.animationName = walk.animationName + "_backwards";
        anim.animationLength = walk.animationLength;
        anim.loop = walk.loop;
        List<BoneAnimation> bones = new ArrayList<>();
        for (BoneAnimation boneAnimation : walk.boneAnimations) {
            BoneAnimation newBoneAnimation = new BoneAnimation(boneAnimation.boneName);

            VectorKeyFrameList<KeyFrame<IValue>> pos = new VectorKeyFrameList<>();
            pos.xKeyFrames = reverseKeyFrames(boneAnimation.positionKeyFrames.xKeyFrames);
            pos.yKeyFrames = reverseKeyFrames(boneAnimation.positionKeyFrames.yKeyFrames);
            pos.zKeyFrames = reverseKeyFrames(boneAnimation.positionKeyFrames.zKeyFrames);
            newBoneAnimation.positionKeyFrames = pos;

            VectorKeyFrameList<KeyFrame<IValue>> rot = new VectorKeyFrameList<>();
            rot.xKeyFrames = reverseKeyFrames(boneAnimation.rotationKeyFrames.xKeyFrames);
            rot.yKeyFrames = reverseKeyFrames(boneAnimation.rotationKeyFrames.yKeyFrames);
            rot.zKeyFrames = reverseKeyFrames(boneAnimation.rotationKeyFrames.zKeyFrames);
            newBoneAnimation.rotationKeyFrames = rot;

            VectorKeyFrameList<KeyFrame<IValue>> scale = new VectorKeyFrameList<>();
            scale.xKeyFrames = reverseKeyFrames(boneAnimation.scaleKeyFrames.xKeyFrames);
            scale.yKeyFrames = reverseKeyFrames(boneAnimation.scaleKeyFrames.yKeyFrames);
            scale.zKeyFrames = reverseKeyFrames(boneAnimation.scaleKeyFrames.zKeyFrames);
            newBoneAnimation.scaleKeyFrames = scale;

            bones.add(newBoneAnimation);
        }
        anim.boneAnimations = bones;
        anim.soundKeyFrames = reverseList(walk.soundKeyFrames);
        anim.particleKeyFrames = reverseList(walk.particleKeyFrames);
        anim.customInstructionKeyframes = reverseList(walk.customInstructionKeyframes);
        return anim;
    }

    private List<KeyFrame<IValue>> reverseKeyFrames(List<KeyFrame<IValue>> list) {
        return reverseList(list).stream().map(f -> new KeyFrame<>(f.getLength(), f.getEndValue(), f.getStartValue(), f.easingType, reverseEasingArgs(f))).toList();
    }

    /**
     * Catmullrom frames store [p0, p3] as easing args. Reversing the segment swaps their roles. Returns a new list because the forward animation still uses the original one
     * @see JsonKeyFrameUtilsOverride
     */
    private List<Double> reverseEasingArgs(KeyFrame<IValue> keyFrame) {
        if (keyFrame.easingType != EasingType.CUSTOM || keyFrame.easingArgs == null || keyFrame.easingArgs.size() < 2) {
            return keyFrame.easingArgs;
        }
        return DoubleArrayList.of(keyFrame.easingArgs.get(1), keyFrame.easingArgs.get(0));
    }

    private <T> List<T> reverseList(List<T> list) {
        var newList = new ArrayList<>(list);
        Collections.reverse(newList);
        return newList;
    }
}

package com.github.teamfossilsarcheology.fossil.entity.animation;

import com.eliotlash.mclib.math.IValue;
import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.compat.geckolib.CatmullRomKeyFrame;
import com.google.common.collect.ImmutableMap;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.keyframe.BoneAnimation;
import software.bernie.geckolib.core.keyframe.Keyframe;
import software.bernie.geckolib.core.keyframe.KeyframeStack;
import software.bernie.geckolib.core.keyframe.event.data.CustomInstructionKeyframeData;
import software.bernie.geckolib.core.keyframe.event.data.ParticleKeyframeData;
import software.bernie.geckolib.core.keyframe.event.data.SoundKeyframeData;
import software.bernie.geckolib.loading.object.BakedAnimations;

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
            ResourceLocation path = FossilMod.location("animations/entity/" + fileEntry.getKey().getPath() + ".animation.json");
            data.put(path, innerBuilder.build());
        }

        //Client side. Copy from geckolib
        ImmutableMap.Builder<ResourceLocation, BakedAnimationInfo<ClientAnimationInfo>> builder = ImmutableMap.builder();
        for (Map.Entry<ResourceLocation, BakedAnimations> fileEntry : GeckoLibCache.getBakedAnimations().entrySet()) {
            if (!fileEntry.getKey().getNamespace().equals(FossilMod.MOD_ID)) {
                continue;
            }
            Map<String, ClientAnimationInfo> bakedMap = new Object2ObjectOpenHashMap<>();
            for (Map.Entry<String, Animation> animationEntry : fileEntry.getValue().animations().entrySet()) {
                if (animationEntry.getValue() == null) {
                    continue;
                }
                double blocksPerSecond = data.getOrDefault(fileEntry.getKey(), new HashMap<>()).getOrDefault(animationEntry.getKey(), 0.0);
                bakedMap.put(animationEntry.getKey(), new ClientAnimationInfo(animationEntry.getValue(), blocksPerSecond));
                if (AnimationCategory.WALK.canMapAnimation(animationEntry.getKey())) {
                    Animation backwards = createBackwardsWalk(animationEntry.getValue());
                    bakedMap.put(backwards.name(), new ClientAnimationInfo(backwards, blocksPerSecond));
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

    /**
     * Returns an animation of the given file that geckolib doesn't know about because we generated it
     */
    public @Nullable Animation getAnimation(ResourceLocation animationFile, String name) {
        ClientAnimationInfo info = getAnimations(animationFile).animations().get(name);
        return info != null ? info.animation : null;
    }

    private Animation createBackwardsWalk(Animation walk) {
        List<BoneAnimation> bones = new ArrayList<>();
        for (BoneAnimation boneAnimation : walk.boneAnimations()) {
            var xKeyFrames = reverseKeyFrames(boneAnimation.positionKeyFrames().xKeyframes());
            var yKeyFrames = reverseKeyFrames(boneAnimation.positionKeyFrames().yKeyframes());
            var zKeyFrames = reverseKeyFrames(boneAnimation.positionKeyFrames().zKeyframes());
            KeyframeStack<Keyframe<IValue>> pos = new KeyframeStack<>(xKeyFrames, yKeyFrames, zKeyFrames);

            xKeyFrames = reverseKeyFrames(boneAnimation.rotationKeyFrames().xKeyframes());
            yKeyFrames = reverseKeyFrames(boneAnimation.rotationKeyFrames().yKeyframes());
            zKeyFrames = reverseKeyFrames(boneAnimation.rotationKeyFrames().zKeyframes());
            KeyframeStack<Keyframe<IValue>> rot = new KeyframeStack<>(xKeyFrames, yKeyFrames, zKeyFrames);

            xKeyFrames = reverseKeyFrames(boneAnimation.scaleKeyFrames().xKeyframes());
            yKeyFrames = reverseKeyFrames(boneAnimation.scaleKeyFrames().yKeyframes());
            zKeyFrames = reverseKeyFrames(boneAnimation.scaleKeyFrames().zKeyframes());
            KeyframeStack<Keyframe<IValue>> scale = new KeyframeStack<>(xKeyFrames, yKeyFrames, zKeyFrames);
            BoneAnimation newBoneAnimation = new BoneAnimation(boneAnimation.boneName(), rot, pos, scale);

            bones.add(newBoneAnimation);
        }
        var keyframes = new Animation.Keyframes(reverseKeyFrames(walk.keyFrames().sounds()), reverseKeyFrames(walk.keyFrames().particles()), reverseKeyFrames(walk.keyFrames().customInstructions()));
        return new Animation(walk.name() + "_backwards", walk.length(), walk.loopType(), bones.toArray(BoneAnimation[]::new), keyframes);
    }

    private List<Keyframe<IValue>> reverseKeyFrames(List<Keyframe<IValue>> list) {
        return reverseList(list).stream().map(this::reverseKeyFrame).toList();
    }

    private Keyframe<IValue> reverseKeyFrame(Keyframe<IValue> keyFrame) {
        if (CatmullRomKeyFrame.isCatmullRom(keyFrame)) {
            return CatmullRomKeyFrame.reversed(keyFrame);
        }
        return new Keyframe<>(keyFrame.length(), keyFrame.endValue(), keyFrame.startValue(), keyFrame.easingType(), keyFrame.easingArgs());
    }

    private SoundKeyframeData[] reverseKeyFrames(SoundKeyframeData[] array) {
        return reverseList(Arrays.stream(array).toList()).stream().map(f -> new SoundKeyframeData(f.getStartTick(), f.getSound())).toArray(SoundKeyframeData[]::new);
    }

    private ParticleKeyframeData[] reverseKeyFrames(ParticleKeyframeData[] array) {
        return reverseList(Arrays.stream(array).toList()).stream().map(f -> new ParticleKeyframeData(f.getStartTick(), f.getEffect(), f.getLocator(), f.script())).toArray(ParticleKeyframeData[]::new);
    }

    private CustomInstructionKeyframeData[] reverseKeyFrames(CustomInstructionKeyframeData[] array) {
        return reverseList(Arrays.stream(array).toList()).stream().map(f -> new CustomInstructionKeyframeData(f.getStartTick(), f.getInstructions())).toArray(CustomInstructionKeyframeData[]::new);
    }

    private <T> List<T> reverseList(List<T> list) {
        var newList = new ArrayList<>(list);
        Collections.reverse(newList);
        return newList;
    }
}

package com.github.teamfossilsarcheology.fossil.entity.animation;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.google.common.collect.ImmutableMap;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

import java.util.Map;

public class AnimationCategoryLoader {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final AnimationHolder EMPTY = new AnimationHolder();
    private ImmutableMap<ResourceLocation, Map<AnimationCategory, AnimationHolder>> animations = ImmutableMap.of();
    public static final AnimationCategoryLoader CLIENT = new AnimationCategoryLoader();
    public static final AnimationCategoryLoader SERVER = new AnimationCategoryLoader();

    protected void apply(Map<ResourceLocation, ? extends BakedAnimationInfo<? extends AnimationInfo>> allAnimations) {
        ImmutableMap.Builder<ResourceLocation, Map<AnimationCategory, AnimationHolder>> builder = ImmutableMap.builder();
        for (Map.Entry<ResourceLocation, ? extends BakedAnimationInfo<? extends AnimationInfo>> fileEntry : allAnimations.entrySet()) {
            Map<AnimationCategory, AnimationHolder> map = new Object2ObjectOpenHashMap<>();
            for (AnimationCategory category : AnimationCategory.CATEGORIES) {
                for (Map.Entry<String, ? extends AnimationInfo> entry : fileEntry.getValue().animations().entrySet()) {
                    if (category.canMapAnimation(entry.getKey())) {
                        map.computeIfAbsent(category, cat -> new AnimationHolder()).add(entry.getValue());
                    }
                }
            }

            //Add backup animations to prevent crashes
            for (AnimationCategory category : AnimationCategory.CATEGORIES) {
                if (!map.containsKey(category)) {
                    AnimationCategory backup = category.backup();
                    for (int i = 0; i < 5; i++) {
                        if (backup == null) {
                            map.put(category, new AnimationHolder());
                            break;
                        } else if (map.containsKey(backup)) {
                            //LOGGER.info("Animation missing: {} in {}. Replaced with {} or {}", category.name(), fileEntry.getKey(), category.backup(), backup);
                            map.put(category, map.get(backup));
                            break;
                        } else {
                            backup = backup.backup();
                        }
                    }
                }
            }
            builder.put(fileEntry.getKey(), map);
        }
        animations = builder.build();
        FossilMod.LOGGER.info("Loaded {} animation category entries for {} entities", animations.values().stream().map(Map::size).reduce(Integer::sum).orElse(0), animations.size());
    }

    public Map<AnimationCategory, AnimationHolder> getAnimations(ResourceLocation path) {
        if (animations.containsKey(path)) {
            return animations.get(path);
        }
        FossilMod.LOGGER.error("Mob at path {} has no animations", path);
        return Map.of();
    }

    public AnimationHolder getAnimations(ResourceLocation path, AnimationCategory animationCategory) {
        if (animations.containsKey(path)) {
            return animations.get(path).get(animationCategory);
        }
        return EMPTY;
    }
}

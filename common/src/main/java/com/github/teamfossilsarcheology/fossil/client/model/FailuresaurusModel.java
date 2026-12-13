package com.github.teamfossilsarcheology.fossil.client.model;

import com.github.teamfossilsarcheology.fossil.entity.monster.Failuresaurus;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.resource.GeckoLibCache;

import java.util.HashMap;
import java.util.Map;

public class FailuresaurusModel extends AnimatedGeoModel<Failuresaurus> {
    private static final Assets DEFAULT_ASSETS = Assets.of(Failuresaurus.DEFAULT_VARIANT);
    private final Map<String, Assets> assets = new HashMap<>();

    private Assets getAssets(Failuresaurus failuresaurus) {
        Assets result = assets.computeIfAbsent(failuresaurus.getVariant(), variant -> {
            ResourceLocation location = ResourceLocation.tryParse(variant);
            return location == null ? DEFAULT_ASSETS : Assets.of(location);
        });
        GeckoLibCache cache = GeckoLibCache.getInstance();
        if (!cache.getGeoModels().containsKey(result.model) || !cache.getAnimations().containsKey(result.animation)) {
            return DEFAULT_ASSETS;
        }
        return result;
    }

    @Override
    public ResourceLocation getModelLocation(Failuresaurus failuresaurus) {
        return getAssets(failuresaurus).model;
    }

    @Override
    public ResourceLocation getTextureLocation(Failuresaurus failuresaurus) {
        return getAssets(failuresaurus).texture;
    }

    @Override
    public ResourceLocation getAnimationFileLocation(Failuresaurus failuresaurus) {
        return getAssets(failuresaurus).animation;
    }

    private record Assets(ResourceLocation model, ResourceLocation texture, ResourceLocation animation) {
        private static Assets of(ResourceLocation variant) {
            String namespace = variant.getNamespace();
            String name = "failuresaurus_" + variant.getPath();
            return new Assets(
                    new ResourceLocation(namespace, "geo/entity/" + name + ".geo.json"),
                    new ResourceLocation(namespace, "textures/entity/failuresaurus/" + name + ".png"),
                    new ResourceLocation(namespace, "animations/" + name + ".animation.json"));
        }
    }
}

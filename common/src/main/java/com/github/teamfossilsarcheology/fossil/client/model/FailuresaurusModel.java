package com.github.teamfossilsarcheology.fossil.client.model;

import com.github.teamfossilsarcheology.fossil.entity.monster.Failuresaurus;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.model.GeoModel;

import java.util.HashMap;
import java.util.Map;

public class FailuresaurusModel extends GeoModel<Failuresaurus> {
    private static final Assets DEFAULT_ASSETS = Assets.of(Failuresaurus.DEFAULT_VARIANT);
    private final Map<String, Assets> assets = new HashMap<>();

    private Assets getAssets(Failuresaurus failuresaurus) {
        Assets result = assets.computeIfAbsent(failuresaurus.getVariant(), variant -> {
            ResourceLocation location = ResourceLocation.tryParse(variant);
            return location == null ? DEFAULT_ASSETS : Assets.of(location);
        });
        if (!GeckoLibCache.getBakedModels().containsKey(result.model) || !GeckoLibCache.getBakedAnimations().containsKey(result.animation)) {
            return DEFAULT_ASSETS;
        }
        return result;
    }

    @Override
    public ResourceLocation getModelResource(Failuresaurus failuresaurus) {
        return getAssets(failuresaurus).model;
    }

    @Override
    public ResourceLocation getTextureResource(Failuresaurus failuresaurus) {
        return getAssets(failuresaurus).texture;
    }

    @Override
    public ResourceLocation getAnimationResource(Failuresaurus failuresaurus) {
        return getAssets(failuresaurus).animation;
    }

    private record Assets(ResourceLocation model, ResourceLocation texture, ResourceLocation animation) {
        private static Assets of(ResourceLocation variant) {
            String namespace = variant.getNamespace();
            String name = "failuresaurus_" + variant.getPath();
            return new Assets(
                    new ResourceLocation(namespace, "geo/entity/" + name + ".geo.json"),
                    new ResourceLocation(namespace, "textures/entity/failuresaurus/" + name + ".png"),
                    new ResourceLocation(namespace, "animations/entity/" + name + ".animation.json"));
        }
    }
}

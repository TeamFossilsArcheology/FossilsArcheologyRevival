package com.github.teamfossilsarcheology.fossil.client.renderer.entity;

import com.github.teamfossilsarcheology.fossil.client.renderer.entity.layers.HeadLayer;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

/**
 * A renderer that renders an eyes-closed texture on top of the regular texture while the mob sleeps or blinks
 *
 * @see HeadLayer
 */
public class SleepingGeoRenderer<T extends Prehistoric> extends PrehistoricGeoRenderer<T> {

    /**
     * @param model the asset files name (excluding extension)
     */
    public SleepingGeoRenderer(EntityRendererProvider.Context renderManager, String model, Function<ResourceLocation, RenderType> renderType) {
        super(renderManager, model, renderType);
        addRenderLayer(new HeadLayer<>(this));
    }
}

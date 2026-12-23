package com.github.teamfossilsarcheology.fossil.client;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.entity.variant.Variant;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public final class VariantRenderTypes {
    private static final Set<String> WARNED = new HashSet<>();
    private static final Map<String, Function<ResourceLocation, RenderType>> TYPES = Map.ofEntries(
            Map.entry("solid", location -> RenderType.solid()),
            Map.entry("cutout_mipped", location -> RenderType.cutoutMipped()),
            Map.entry("cutout", location -> RenderType.cutout()),
            Map.entry("translucent", location -> RenderType.translucent()),
            Map.entry("entity_solid", RenderType::entitySolid),
            Map.entry("entity_cutout", RenderType::entityCutout),
            Map.entry("entity_cutout_no_cull", RenderType::entityCutoutNoCull),
            Map.entry("entity_cutout_no_cull_z_offset", RenderType::entityCutoutNoCullZOffset),
            Map.entry("entity_translucent_cull", RenderType::entityTranslucentCull),
            Map.entry("entity_translucent", RenderType::entityTranslucent),
            Map.entry("entity_smooth_cutout", RenderType::entitySmoothCutout),
            Map.entry("entity_no_outline", RenderType::entityNoOutline),
            Map.entry("entity_shadow", RenderType::entityShadow),
            Map.entry("eyes", RenderType::eyes),
            Map.entry("entity_glint", location -> RenderType.entityGlint()),
            Map.entry("entity_glint_direct", location -> RenderType.entityGlintDirect())
    );

    public static RenderType resolve(Variant variant, ResourceLocation texture, RenderType fallback) {
        if (variant.renderType().isBlank()) {
            return fallback;
        }
        var type = TYPES.get(variant.renderType());
        if (type == null) {
            if (WARNED.add(variant.variantId() + "/" + variant.renderType())) {
                FossilMod.LOGGER.warn("Unknown render type '{}' for variant '{}'", variant.renderType(), variant.variantId());
            }
            return fallback;
        }
        return type.apply(texture);
    }
}

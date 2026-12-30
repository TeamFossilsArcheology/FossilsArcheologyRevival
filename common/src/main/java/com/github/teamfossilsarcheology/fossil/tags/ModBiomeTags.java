package com.github.teamfossilsarcheology.fossil.tags;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

public class ModBiomeTags {
    private static final ResourceKey<Registry<Biome>> key = Registry.BIOME_REGISTRY;
    public static final TagKey<Biome> HAS_AZTEC_TEMPLE = hasStructure("aztec_temple");
    public static final TagKey<Biome> HAS_AZTEC_WEAPON_SHOP = hasStructure("aztec_weapon_shop");
    public static final TagKey<Biome> HAS_EGYPTIAN_ACADEMY = hasStructure("egyptian_academy");
    public static final TagKey<Biome> HAS_FOSSIL_SITE_BADLANDS = hasStructure("fossil_site_badlands");
    public static final TagKey<Biome> HAS_FOSSIL_SITE_DESERT = hasStructure("fossil_site_desert");
    public static final TagKey<Biome> HAS_FOSSIL_SITE_NORMAL = hasStructure("fossil_site_normal");
    public static final TagKey<Biome> HAS_FOSSIL_SITE_SNOWY = hasStructure("fossil_site_snowy");
    public static final TagKey<Biome> HAS_HELL_BOAT = hasStructure("hell_boat");
    public static final TagKey<Biome> HAS_TAR_SITE_LARGE = hasStructure("tar_site_large");
    public static final TagKey<Biome> HAS_TAR_SITE_LARGE_SNOWY = hasStructure("tar_site_large_snowy");
    public static final TagKey<Biome> HAS_TAR_SITE_SMALL = hasStructure("tar_site_small");
    public static final TagKey<Biome> HAS_TAR_SITE_SMALL_SNOWY = hasStructure("tar_site_small_snowy");
    public static final TagKey<Biome> HAS_TAR_SITE_TENT = hasStructure("tar_site_tent");
    public static final TagKey<Biome> HAS_TAR_SITE_TENT_SNOWY = hasStructure("tar_site_tent_snowy");

    private static TagKey<Biome> hasStructure(String structure) {
        return TagKey.create(key, FossilMod.location("has_structure/" + structure));
    }
}

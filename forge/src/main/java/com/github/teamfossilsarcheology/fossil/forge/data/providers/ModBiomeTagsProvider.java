package com.github.teamfossilsarcheology.fossil.forge.data.providers;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.tags.ModBiomeTags;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biomes;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ModBiomeTagsProvider extends BiomeTagsProvider {

    public ModBiomeTagsProvider(DataGenerator arg, @Nullable ExistingFileHelper existingFileHelper) {
        super(arg, FossilMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags() {
        tag(ModBiomeTags.HAS_AZTEC_TEMPLE).add(Biomes.JUNGLE);
        tag(ModBiomeTags.HAS_AZTEC_WEAPON_SHOP).add(Biomes.JUNGLE);
        tag(ModBiomeTags.HAS_EGYPTIAN_ACADEMY).addTag(BiomeTags.HAS_DESERT_PYRAMID);
        tag(ModBiomeTags.HAS_FOSSIL_SITE_BADLANDS).add(Biomes.BADLANDS);
        tag(ModBiomeTags.HAS_FOSSIL_SITE_DESERT).add(Biomes.DESERT);
        tag(ModBiomeTags.HAS_FOSSIL_SITE_NORMAL).add(Biomes.PLAINS, Biomes.SAVANNA, Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA);
        tag(ModBiomeTags.HAS_FOSSIL_SITE_SNOWY).add(Biomes.SNOWY_TAIGA, Biomes.SNOWY_PLAINS);
        tag(ModBiomeTags.HAS_HELL_BOAT).addTag(BiomeTags.IS_NETHER);
        tag(ModBiomeTags.HAS_TAR_SITE_LARGE).add(Biomes.PLAINS, Biomes.SAVANNA, Biomes.SWAMP);
        tag(ModBiomeTags.HAS_TAR_SITE_LARGE_SNOWY).add(Biomes.SNOWY_TAIGA, Biomes.SNOWY_PLAINS);
        tag(ModBiomeTags.HAS_TAR_SITE_SMALL).add(Biomes.PLAINS, Biomes.SAVANNA, Biomes.MEADOW);
        tag(ModBiomeTags.HAS_TAR_SITE_SMALL_SNOWY).add(Biomes.SNOWY_TAIGA, Biomes.SNOWY_PLAINS);
        tag(ModBiomeTags.HAS_TAR_SITE_TENT).add(Biomes.PLAINS, Biomes.SAVANNA, Biomes.MEADOW);
        tag(ModBiomeTags.HAS_TAR_SITE_TENT_SNOWY).add(Biomes.SNOWY_TAIGA, Biomes.SNOWY_PLAINS);
    }

    @Override
    public @NotNull String getName() {
        return "Fossil Biome Tags";
    }
}

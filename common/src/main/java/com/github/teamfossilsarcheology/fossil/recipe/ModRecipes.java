package com.github.teamfossilsarcheology.fossil.recipe;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.util.Version;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.Registry;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(FossilMod.MOD_ID,
            Registry.RECIPE_SERIALIZER_REGISTRY);
    public static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(FossilMod.MOD_ID, Registry.RECIPE_TYPE_REGISTRY);

    public static final RegistrySupplier<RecipeSerializer<AnalyzerRecipe>> ANALYZER_SERIALIZER = SERIALIZERS.register("analyzer",
            () -> AnalyzerRecipe.Serializer.INSTANCE);
    public static final RegistrySupplier<RecipeSerializer<CultureVatRecipe>> CULTURE_VAT_SERIALIZER = SERIALIZERS.register("culture_vat",
            () -> CultureVatRecipe.Serializer.INSTANCE);
    public static final RegistrySupplier<RecipeSerializer<SifterRecipe>> SIFTER_SERIALIZER = SERIALIZERS.register("sifter",
            () -> SifterRecipe.Serializer.INSTANCE);
    public static final RegistrySupplier<RecipeSerializer<WorktableRecipe>> WORKTABLE_SERIALIZER = SERIALIZERS.register("worktable",
            () -> WorktableRecipe.Serializer.INSTANCE);
    public static final RegistrySupplier<RecipeType<AnalyzerRecipe>> ANALYZER_TYPE = TYPES.register("analyzer", () -> AnalyzerRecipe.Type.INSTANCE);
    public static final RegistrySupplier<RecipeType<CultureVatRecipe>> CULTURE_VAT_TYPE = TYPES.register("culture_vat", () -> CultureVatRecipe.Type.INSTANCE);
    public static final RegistrySupplier<RecipeType<SifterRecipe>> SIFTER_TYPE = TYPES.register("sifter", () -> SifterRecipe.Type.INSTANCE);
    public static final RegistrySupplier<RecipeType<WorktableRecipe>> WORKTABLE_TYPE = TYPES.register("worktable", () -> WorktableRecipe.Type.INSTANCE);

    public static final RegistrySupplier<RecipeType<MachineFuel>> CULTURE_VAT_FUEL_TYPE = TYPES.register("culture_vat_fuel", () -> fuelType("culture_vat_fuel"));
    public static final RegistrySupplier<RecipeType<MachineFuel>> WORKTABLE_FUEL_TYPE = TYPES.register("worktable_fuel", () -> fuelType("worktable_fuel"));
    public static final RegistrySupplier<MachineFuel.Serializer> CULTURE_VAT_FUEL_SERIALIZER = SERIALIZERS.register("culture_vat_fuel",
            () -> new MachineFuel.Serializer(CULTURE_VAT_FUEL_TYPE));
    public static final RegistrySupplier<MachineFuel.Serializer> WORKTABLE_FUEL_SERIALIZER = SERIALIZERS.register("worktable_fuel",
            () -> new MachineFuel.Serializer(WORKTABLE_FUEL_TYPE));

    public static void register() {
        SERIALIZERS.register();
        TYPES.register();
    }

    @Nullable
    public static SifterRecipe getSifterRecipeForItem(Container container, Level level) {
        return level.getRecipeManager().getRecipeFor(SIFTER_TYPE.get(), container, level).orElse(null);
    }

    @Nullable
    public static AnalyzerRecipe getAnalyzerRecipeForItem(Container container, Level level) {
        return level.getRecipeManager().getRecipeFor(ANALYZER_TYPE.get(), container, level).orElse(null);
    }

    @Nullable
    public static WorktableRecipe getWorktableRecipeForItem(WithFuelRecipe.ContainerWithAnyFuel container, Level level) {
        return level.getRecipeManager().getRecipeFor(WORKTABLE_TYPE.get(), container, level).orElse(null);
    }

    @Nullable
    public static CultureVatRecipe getCultureVatRecipeForItem(WithFuelRecipe.ContainerWithAnyFuel container, Level level) {
        return level.getRecipeManager().getRecipeFor(CULTURE_VAT_TYPE.get(), container, level).orElse(null);
    }

    public static int getFuelDuration(@Nullable Level level, RecipeType<MachineFuel> fuelType, ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return 0;
        }
        int duration = 0;
        for (MachineFuel recipe : level.getRecipeManager().getAllRecipesFor(fuelType)) {
            if (recipe.getDuration() > duration && recipe.getFuel().test(stack)) {
                duration = recipe.getDuration();
            }
        }
        if (duration != 0 && Version.debugEnabled()) {
            return 1000;
        }
        return duration;
    }

    public static boolean isWorktableFuel(@Nullable Level level, ItemStack stack) {
        return getWorktableFuelDuration(level, stack) > 0;
    }

    public static int getWorktableFuelDuration(@Nullable Level level, ItemStack stack) {
        return getFuelDuration(level, WORKTABLE_FUEL_TYPE.get(), stack);
    }

    public static boolean isCultureVatFuel(@Nullable Level level, ItemStack stack) {
        return getCultureVatFuelDuration(level, stack) > 0;
    }

    public static int getCultureVatFuelDuration(@Nullable Level level, ItemStack stack) {
        return getFuelDuration(level, CULTURE_VAT_FUEL_TYPE.get(), stack);
    }

    public static Ingredient getAllFuels(RecipeManager recipeManager, RecipeType<MachineFuel> fuelType) {
        return Ingredient.of(recipeManager.getAllRecipesFor(fuelType).stream()
                .flatMap(recipe -> Arrays.stream(recipe.getFuel().getItems())).toArray(ItemStack[]::new));
    }

    public static Ingredient getDisplayFuel(RecipeManager recipeManager, WithFuelRecipe recipe) {
        return recipe.acceptsAnyFuel() ? getAllFuels(recipeManager, recipe.getFuelType()) : recipe.getFuel();
    }

    private static RecipeType<MachineFuel> fuelType(String name) {
        return new RecipeType<>() {
            @Override
            public String toString() {
                return FossilMod.MOD_ID + ":" + name;
            }
        };
    }
}

package com.github.teamfossilsarcheology.fossil.block.entity;

import com.github.teamfossilsarcheology.fossil.block.ModBlocks;
import com.github.teamfossilsarcheology.fossil.block.custom_blocks.CultureVatBlock;
import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import com.github.teamfossilsarcheology.fossil.inventory.CultureVatMenu;
import com.github.teamfossilsarcheology.fossil.recipe.CultureVatRecipe;
import com.github.teamfossilsarcheology.fossil.recipe.ModRecipes;
import com.github.teamfossilsarcheology.fossil.recipe.WithFuelRecipe;
import com.github.teamfossilsarcheology.fossil.tags.ModItemTags;
import com.github.teamfossilsarcheology.fossil.util.Version;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class CultureVatBlockEntity extends EnergyContainerBlockEntity {
    private static final int[] SLOTS_FOR_UP = {CultureVatMenu.INPUT_SLOT_ID}; //Input
    private static final int[] SLOTS_FOR_SIDES = {CultureVatMenu.INPUT_SLOT_ID, CultureVatMenu.FUEL_SLOT_ID}; //Input, Fuel
    private static final int[] SLOTS_FOR_DOWN = {CultureVatMenu.OUTPUT_SLOT_ID}; //Output

    public CultureVatBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlockEntities.CULTURE_VAT.get(), blockPos, blockState, 3);
    }

    public static int getItemFuelTime(ItemStack stack) {
        return ModRecipes.getCultureVatFuelValue(stack.getItem());
    }

    @Override
    protected int getFuelSlot() {
        return CultureVatMenu.FUEL_SLOT_ID;
    }

    @Override
    protected int getFuelTime(ItemStack fuel) {
        return getItemFuelTime(fuel);
    }

    @Override
    protected boolean isActive() {
        return litTime > 0 && hasEnoughPower();
    }

    @Override
    protected BlockState getUpdatedBlockState(BlockState state) {
        return super.getUpdatedBlockState(state).setValue(CultureVatBlock.EMBRYO, getDNAType());
    }

    @Override
    protected void afterTick(Level level, BlockPos pos, BlockState state) {
        if (cookingProgress == 3001 && level.getRandom().nextInt(100) < FossilConfig.getInt(FossilConfig.CULTURE_VAT_FAIL_CHANCE)) {
            ModBlocks.CULTURE_VAT.get().onFailedCultivation(level, pos);
        }
    }

    public CultureVatBlock.EmbryoType getDNAType() {
        ItemStack input = items.get(CultureVatMenu.INPUT_SLOT_ID);
        if (input.isEmpty()) {
            return CultureVatBlock.EmbryoType.NONE;
        }
        if (input.is(ModItemTags.FOSSIL_SAPLINGS)) {
            return CultureVatBlock.EmbryoType.TREE;
        } else if (input.is(ModItemTags.DNA_PLANTS)) {
            return CultureVatBlock.EmbryoType.PLANT;
        } else if (input.is(ModItemTags.DNA_LIMBLESS)) {
            return CultureVatBlock.EmbryoType.LIMBLESS;
        } else if (input.is(ModItemTags.DNA_INSECTS)) {
            return CultureVatBlock.EmbryoType.INSECT;
        }
        return CultureVatBlock.EmbryoType.GENERIC;
    }

    private CultureVatRecipe getRecipe(ItemStack input, ItemStack fuel) {
        return ModRecipes.getCultureVatRecipeForItem(new WithFuelRecipe.ContainerWithAnyFuel(input, fuel), level);
    }

    @Override
    protected boolean canProcess(ItemStack fuelStack) {
        ItemStack inputStack = items.get(CultureVatMenu.INPUT_SLOT_ID);
        if (inputStack.isEmpty() || fuelStack.isEmpty()) {
            return false;
        }
        CultureVatRecipe recipe = getRecipe(inputStack, fuelStack);
        if (recipe == null) {
            return false;
        }
        return canOutputAccept(items.get(CultureVatMenu.OUTPUT_SLOT_ID), recipe.getResultItem());
    }

    @Override
    protected void createItem() {
        if (canProcess(fuel)) {
            ItemStack inputStack = items.get(CultureVatMenu.INPUT_SLOT_ID);
            ItemStack result = getRecipe(inputStack, fuel).getResultItem();
            ItemStack output = items.get(CultureVatMenu.OUTPUT_SLOT_ID);
            if (output.isEmpty()) {
                items.set(CultureVatMenu.OUTPUT_SLOT_ID, result.copy());
            } else if (output.sameItem(result)) {
                output.grow(result.getCount());
            }
            inputStack.shrink(1);
        }
    }

    public int timeToSmelt(ItemStack input, ItemStack fuel) {
        if (Version.debugEnabled()) {
            return 100;
        }
        CultureVatRecipe recipe = getRecipe(input, fuel);
        return recipe != null ? recipe.getDuration() : CultureVatMenu.DEFAULT_DURATION;
    }

    @Override
    protected int getProcessingTime() {
        return timeToSmelt(items.get(CultureVatMenu.INPUT_SLOT_ID), fuel);
    }

    @Override
    protected void onItemReplaced(int slot) {
        if (slot == CultureVatMenu.INPUT_SLOT_ID) {
            resetProgress();
        }
    }

    @Override
    protected @NotNull Component getDefaultName() {
        return new TranslatableComponent("container.fossil.culture_vat");
    }

    @Override
    protected @NotNull AbstractContainerMenu createMenu(int containerId, @NotNull Inventory inventory) {
        return new CultureVatMenu(containerId, inventory, this, getDataAccess());
    }

    @Override
    public boolean canPlaceItem(int index, @NotNull ItemStack stack) {
        if (index == CultureVatMenu.OUTPUT_SLOT_ID) {
            return false;
        }
        if (index == CultureVatMenu.FUEL_SLOT_ID) {
            return ModRecipes.isCultureVatFuel(stack.getItem());
        }
        return ModRecipes.getCultureVatRecipeForItem(new WithFuelRecipe.ContainerWithAnyFuel(true, stack), level) != null;
    }

    @Override
    public int @NotNull [] getSlotsForFace(@NotNull Direction side) {
        return side == Direction.DOWN ? SLOTS_FOR_DOWN : (side == Direction.UP ? SLOTS_FOR_UP : SLOTS_FOR_SIDES);
    }
}

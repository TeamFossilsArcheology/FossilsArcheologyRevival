package com.github.teamfossilsarcheology.fossil.block.entity;

import com.github.teamfossilsarcheology.fossil.block.custom_blocks.CustomEntityBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.Optional;

/**
 * Base class for all machines that turn input items into output items over time. Handles the tick loop, the optional
 * fuel slot, syncing via {@link ContainerData}, saving and the common container/sided inventory logic.
 */
public abstract class MachineContainerBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    public static final int LIT_TIME = 0;
    public static final int LIT_DURATION = 1;
    public static final int COOKING_PROGRESS = 2;
    public static final int COOKING_TOTAL_TIME = 3;
    protected static final int NO_FUEL_SLOT = -1;
    private static final String FUEL_ITEM_KEY = "FuelItem";
    protected final NonNullList<ItemStack> items;
    protected int litTime; //fuel goes from x to 0
    protected int litDuration; //fuel x
    protected int cookingProgress; //item goes from 0 to x
    protected int cookingTotalTime; //item x
    /** Copy of the fuel item that is currently burning. Used by the machines where different recipes can have with different fuel */
    protected ItemStack fuel = ItemStack.EMPTY;
    //TODO: Use vanilla quickcheck in later versions
    @Nullable
    private Recipe<?> cachedRecipe;
    private WeakReference<RecipeManager> cachedRecipeManager = new WeakReference<>(null);
    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return getDataValue(index);
        }

        @Override
        public void set(int index, int value) {
            setDataValue(index, value);
        }

        @Override
        public int getCount() {
            return getDataCount();
        }
    };

    protected MachineContainerBlockEntity(BlockEntityType<?> blockEntityType, BlockPos blockPos, BlockState blockState, int containerSize) {
        super(blockEntityType, blockPos, blockState);
        items = NonNullList.withSize(containerSize, ItemStack.EMPTY);
    }

    public ContainerData getDataAccess() {
        return dataAccess;
    }

    protected int getDataValue(int index) {
        return switch (index) {
            case LIT_TIME -> litTime;
            case LIT_DURATION -> litDuration;
            case COOKING_PROGRESS -> cookingProgress;
            case COOKING_TOTAL_TIME -> cookingTotalTime;
            default -> 0;
        };
    }

    protected void setDataValue(int index, int value) {
        switch (index) {
            case LIT_TIME -> litTime = value;
            case LIT_DURATION -> litDuration = value;
            case COOKING_PROGRESS -> cookingProgress = value;
            case COOKING_TOTAL_TIME -> cookingTotalTime = value;
        }
    }

    protected int getDataCount() {
        return 4;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MachineContainerBlockEntity blockEntity) {
        blockEntity.serverTick(level, pos, state);
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        boolean dirty = tickFuel();

        if (canProcessNow()) {
            cookingProgress++;
            cookingTotalTime = getProcessingTime();
            consumePower();
            if (cookingProgress >= cookingTotalTime) {
                cookingProgress = 0;
                createItem();
                dirty = true;
            }
        } else {
            cookingProgress = Mth.clamp(cookingProgress - 2, 0, cookingTotalTime);
        }

        BlockState newState = getUpdatedBlockState(state);
        if (newState != state) {
            state = newState;
            level.setBlock(pos, state, Block.UPDATE_ALL);
            dirty = true;
        }

        if (dirty) {
            setChanged(level, pos, state);
        }
        afterTick(level, pos, state);
    }

    /**
     * Ticks down the current fuel and consumes the next fuel item if needed
     *
     * @return {@code true} if a fuel item was consumed
     */
    private boolean tickFuel() {
        if (!usesFuel() || !hasEnoughPower()) {
            return false;
        }
        if (litTime > 0) {
            litTime--;
        }
        ItemStack fuelStack = items.get(getFuelSlot());
        //If the current fuel has been used up or does not match the recipe and the new fuel can be consumed
        if ((litTime == 0 || !canProcess(fuel)) && canProcess(fuelStack)) {
            litDuration = getFuelTime(fuelStack);
            litTime = litDuration;
            fuel = fuelStack.copy();
            if (litTime > 0) {
                Item fuelItem = fuelStack.getItem();
                fuelStack.shrink(1);
                if (fuelStack.isEmpty() && fuelItem.hasCraftingRemainingItem()) {
                    items.set(getFuelSlot(), new ItemStack(fuelItem.getCraftingRemainingItem()));
                }
                return true;
            }
        }
        return false;
    }

    private boolean canProcessNow() {
        if (!hasEnoughPower()) {
            return false;
        }
        if (!usesFuel()) {
            return canProcess(ItemStack.EMPTY);
        }
        return litTime > 0 && canProcess(fuel);
    }

    /**
     * @param fuel the fuel to check with. Always {@link ItemStack#EMPTY} if {@link #usesFuel()} is {@code false}
     * @return whether the inputs and outputs currently allow processing an item
     */
    protected abstract boolean canProcess(ItemStack fuel);

    /**
     * Consumes the input and adds the result to the output
     */
    protected abstract void createItem();

    /**
     * @return the total time the current input needs to be processed
     */
    protected abstract int getProcessingTime();

    /**
     * @return the slot of the fuel item or {@link #NO_FUEL_SLOT} if this machine does not use fuel
     */
    protected int getFuelSlot() {
        return NO_FUEL_SLOT;
    }

    protected int getFuelTime(ItemStack fuel) {
        return 0;
    }

    private boolean usesFuel() {
        return getFuelSlot() != NO_FUEL_SLOT;
    }

    protected boolean hasEnoughPower() {
        return true;
    }

    /**
     * Called every tick the machine makes progress
     */
    protected void consumePower() {
    }

    protected boolean isActive() {
        return cookingProgress > 0;
    }

    protected BlockState getUpdatedBlockState(BlockState state) {
        return state.setValue(CustomEntityBlock.ACTIVE, isActive());
    }

    protected void afterTick(Level level, BlockPos pos, BlockState state) {
    }

    @Nullable
    protected <C extends Container, T extends Recipe<C>> T findRecipe(RecipeType<T> type, C container) {
        RecipeManager recipeManager = level.getRecipeManager();
        if (level.isClientSide) {
            return recipeManager.getRecipeFor(type, container, level).orElse(null);
        }
        //First check cached recipe
        if (cachedRecipe != null && cachedRecipe.getType() == type && cachedRecipeManager.get() == recipeManager) {
            T recipe = (T) cachedRecipe;
            if (recipe.matches(container, level)) {
                return recipe;
            }
        }
        Optional<T> recipe = recipeManager.getRecipeFor(type, container, level);
        if (recipe.isPresent()) {
            cachedRecipe = recipe.get();
            cachedRecipeManager = new WeakReference<>(recipeManager);
        }
        return recipe.orElse(null);
    }

    protected boolean insertIntoOutputs(ItemStack result, int from, int to) {
        for (int slot = from; slot < to; slot++) {
            ItemStack stack = items.get(slot);
            if (canMerge(stack, result)) {
                stack.grow(result.getCount());
                return true;
            }
        }
        for (int slot = from; slot < to; slot++) {
            if (items.get(slot).isEmpty()) {
                items.set(slot, result);
                return true;
            }
        }
        return false;
    }

    private static boolean canMerge(ItemStack stack, ItemStack result) {
        return stack.sameItem(result) && stack.getCount() + result.getCount() <= stack.getMaxStackSize();
    }

    /**
     * @return {@code true} if the output slot is empty or the result can be fully added to it
     */
    protected static boolean canOutputAccept(ItemStack output, ItemStack result) {
        return output.isEmpty() || canMerge(output, result);
    }

    protected boolean hasAnyEmptySlot(int from, int to) {
        for (int slot = from; slot < to; slot++) {
            if (items.get(slot).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        ContainerHelper.loadAllItems(tag, items);
        litTime = tag.getShort("LitTime");
        litDuration = tag.getShort("LitDuration");
        cookingProgress = tag.getShort("CookingProgress");
        cookingTotalTime = tag.getShort("CookingTotalTime");
        if (usesFuel()) {
            ListTag listTag = tag.getList(FUEL_ITEM_KEY, Tag.TAG_COMPOUND);
            if (!listTag.isEmpty()) {
                fuel = ItemStack.of(listTag.getCompound(0));
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putShort("LitTime", (short) litTime);
        tag.putShort("LitDuration", (short) litDuration);
        tag.putShort("CookingProgress", (short) cookingProgress);
        tag.putShort("CookingTotalTime", (short) cookingTotalTime);
        ContainerHelper.saveAllItems(tag, items);
        if (usesFuel()) {
            ListTag listTag = new ListTag();
            listTag.add(fuel.save(new CompoundTag()));
            tag.put(FUEL_ITEM_KEY, listTag);
        }
    }

    public @NotNull NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemStack : items) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        return ContainerHelper.removeItem(items, slot, amount);
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    /**
     * Called if the slot now contains a different item or was emptied
     */
    protected void onItemReplaced(int slot) {
    }

    protected void resetProgress() {
        cookingProgress = 0;
        if (level != null) {
            level.setBlock(worldPosition, getUpdatedBlockState(getBlockState()), Block.UPDATE_ALL);
        }
    }

    @Override
    public void setItem(int slot, @NotNull ItemStack stack) {
        ItemStack current = items.get(slot);
        boolean sameItem = !stack.isEmpty() && stack.sameItem(current) && ItemStack.tagMatches(stack, current);
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) {
            stack.setCount(getMaxStackSize());
        }
        if (!sameItem) {
            onItemReplaced(slot);
        }
        setChanged();
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, @NotNull ItemStack itemStack, @Nullable Direction direction) {
        return canPlaceItem(slot, itemStack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, @NotNull ItemStack stack, @NotNull Direction direction) {
        if (direction == Direction.UP) {
            return false;
        }
        for (int outputSlot : getSlotsForFace(Direction.DOWN)) {
            if (outputSlot == slot) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        if (level.getBlockEntity(worldPosition) != this) {
            return false;
        }
        return player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64.0;
    }

    @Override
    public void clearContent() {
        items.clear();
    }
}

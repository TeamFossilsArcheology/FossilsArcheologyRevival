package com.github.teamfossilsarcheology.fossil.forge.tests;


import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.block.entity.CultureVatBlockEntity;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.inventory.CultureVatMenu;
import com.github.teamfossilsarcheology.fossil.item.ModItems;
import com.github.teamfossilsarcheology.fossil.recipe.ModRecipes;
import com.github.teamfossilsarcheology.fossil.recipe.WithFuelRecipe;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Arrays;

import static com.github.teamfossilsarcheology.fossil.block.entity.MachineContainerBlockEntity.*;
import static com.github.teamfossilsarcheology.fossil.inventory.CultureVatMenu.*;

@PrefixGameTestTemplate(value = false)
@GameTestHolder(FossilMod.MOD_ID)
public class CultureVatTests extends MachineTests {
    private static Item fuelItem() {
        return ModItems.BIO_GOO.get();
    }

    private static Item inputItem() {
        return PrehistoricEntityInfo.ALLOSAURUS.dnaItem;
    }

    //if a fail happens on any tick before the last tick: retry else fail
    //if a success happens on any tick before the last tick: success
    //failIf: fails if no exception is thrown
    //failIfEver: fails if an exception is thrown at any point
    //succeedIf: succeeds if no exception is thrown on this tick
    //succeedWhen: succeeds if no exception is thrown on any tick

    /**
     * Tests that the fuel item gets added correctly and does get removed when adding the input
     */
    @GameTest(batch = "culture_vat", template = "culture_vat", timeoutTicks = 20)
    public static void cultureVatFuel(GameTestHelper helper) {
        CultureVatBlockEntity be = cultureVat(helper);
        Item fuelItem = fuelItem();
        Item inputItem = inputItem();
        be.setItem(CultureVatMenu.FUEL_SLOT_ID, new ItemStack(fuelItem));
        helper.assertContainerContains(MACHINE_POS, fuelItem);
        be.setItem(CultureVatMenu.INPUT_SLOT_ID, new ItemStack(inputItem));
        helper.succeedOnTickWhen(1, () -> assertContainerDoesNotContain(helper, MACHINE_POS, fuelItem));
    }

    /**
     * Tests that the input item gets added correctly and does not get removed when adding fuel
     */
    @GameTest(batch = "culture_vat", template = "culture_vat", timeoutTicks = 20)
    public static void cultureVatInput(GameTestHelper helper) {
        CultureVatBlockEntity be = cultureVat(helper);
        Item fuelItem = fuelItem();
        Item inputItem = inputItem();
        be.setItem(CultureVatMenu.INPUT_SLOT_ID, new ItemStack(inputItem));
        helper.assertContainerContains(MACHINE_POS, inputItem);
        be.setItem(CultureVatMenu.FUEL_SLOT_ID, new ItemStack(fuelItem));
        helper.runAtTickTime(5, () -> helper.succeedIf(() -> helper.assertContainerContains(MACHINE_POS, inputItem)));

    }

    /**
     * Tests if the correct container data is set
     */
    @GameTest(batch = "culture_vat", template = "culture_vat", timeoutTicks = 5)
    public static void cultureVatData(GameTestHelper helper) {
        CultureVatBlockEntity be = cultureVat(helper);
        Item fuelItem = fuelItem();
        Item inputItem = inputItem();
        be.setItem(CultureVatMenu.FUEL_SLOT_ID, new ItemStack(fuelItem));
        ContainerData dataAccess = be.getDataAccess();
        helper.runAtTickTime(0, () -> {
            if (dataAccess.get(LIT_TIME) != 0) {
                throw new GameTestAssertException("LitTime should be 0 but is " + dataAccess.get(LIT_TIME));
            } else if (dataAccess.get(LIT_DURATION) != 0) {
                throw new GameTestAssertException("LitDuration should be 0 but is " + dataAccess.get(LIT_DURATION));
            } else if (dataAccess.get(COOKING_PROGRESS) != 0) {
                throw new GameTestAssertException("CookingProgress should be 0 but is " + dataAccess.get(COOKING_PROGRESS));
            } else if (dataAccess.get(COOKING_TOTAL_TIME) != 0) {
                throw new GameTestAssertException("CookingTotalTime should be 0 but is " + dataAccess.get(COOKING_TOTAL_TIME));
            }
            be.setItem(CultureVatMenu.INPUT_SLOT_ID, new ItemStack(inputItem));
        });
        int fuelTime = ModRecipes.getCultureVatFuelDuration(helper.getLevel(), new ItemStack(fuelItem));
        int smeltTime = be.timeToSmelt(new ItemStack(inputItem), new ItemStack(fuelItem));
        helper.runAtTickTime(1, () -> {
            if (dataAccess.get(LIT_TIME) != fuelTime) {
                throw new GameTestAssertException("LitTime should be " + fuelTime + " but is " + dataAccess.get(LIT_TIME));
            } else if (dataAccess.get(LIT_DURATION) != fuelTime) {
                throw new GameTestAssertException("LitDuration should be " + fuelTime + " but is " + dataAccess.get(LIT_DURATION));
            } else if (dataAccess.get(COOKING_PROGRESS) != 1) {
                throw new GameTestAssertException("CookingProgress should be 1 but is " + dataAccess.get(COOKING_PROGRESS));
            } else if (dataAccess.get(COOKING_TOTAL_TIME) != smeltTime) {
                throw new GameTestAssertException("CookingTotalTime should be " + smeltTime + " but is " + dataAccess.get(COOKING_TOTAL_TIME));
            }
        });
        helper.runAtTickTime(2, helper::succeed);
    }

    /**
     * Tests if all recipes return the correct output
     */
    @GameTest(batch = "culture_vat", template = "culture_vat", timeoutTicks = 2000)
    public static void cultureVatRecipes(GameTestHelper helper) {
        CultureVatBlockEntity be = cultureVat(helper);
        var list = helper.getLevel().getRecipeManager().getAllRecipesFor(ModRecipes.CULTURE_VAT_TYPE.get());
        ContainerData dataAccess = be.getDataAccess();
        for (int i = 0; i < list.size(); i++) {
            var recipe = list.get(i);
            Item fuelItem = ModRecipes.getDisplayFuel(helper.getLevel().getRecipeManager(), recipe).getItems()[0].getItem();
            Item inputItem = recipe.getInput().getItems()[0].getItem();
            int fuelNeeded = recipe.getDuration() / ModRecipes.getCultureVatFuelDuration(helper.getLevel(), new ItemStack(fuelItem));
            long startTick = i * 3L;
            helper.runAtTickTime(startTick, () -> {
                be.setItem(CultureVatMenu.FUEL_SLOT_ID, new ItemStack(fuelItem, fuelNeeded));
                be.setItem(CultureVatMenu.INPUT_SLOT_ID, new ItemStack(inputItem));
            });
            int smeltTime = be.timeToSmelt(new ItemStack(inputItem), new ItemStack(fuelItem));
            helper.runAtTickTime(startTick + 1, () -> dataAccess.set(COOKING_PROGRESS, smeltTime - 1));
            helper.runAtTickTime(startTick + 2, () -> {
                if (!ItemStack.isSameItem(be.getItem(CultureVatMenu.OUTPUT_SLOT_ID), recipe.getResultItem(helper.getLevel().registryAccess()))) {
                    throw new GameTestAssertException("Output does not contain " + recipe.getResultItem(helper.getLevel().registryAccess()).getItem() + " but instead " + be.getItem(CultureVatMenu.OUTPUT_SLOT_ID));
                }
                be.setItem(CultureVatMenu.OUTPUT_SLOT_ID, ItemStack.EMPTY);
            });
        }
        helper.runAtTickTime(list.size() * 3L, helper::succeed);
    }

    /**
     * Tests if the correct recipe result get added at the correct point in time
     */
    @GameTest(batch = "culture_vat", template = "culture_vat", timeoutTicks = 20)
    public static void cultureVatResult(GameTestHelper helper) {
        CultureVatBlockEntity be = cultureVat(helper);
        Item fuelItem = fuelItem();
        Item inputItem = inputItem();
        var recipe = ModRecipes.getCultureVatRecipeForItem(new WithFuelRecipe.ContainerWithAnyFuel(new ItemStack(inputItem), new ItemStack(fuelItem)), helper.getLevel());
        int fuelNeeded = recipe.getDuration() / ModRecipes.getCultureVatFuelDuration(helper.getLevel(), new ItemStack(fuelItem));
        be.setItem(CultureVatMenu.FUEL_SLOT_ID, new ItemStack(fuelItem, fuelNeeded));
        be.setItem(CultureVatMenu.INPUT_SLOT_ID, new ItemStack(inputItem));
        ContainerData dataAccess = be.getDataAccess();
        int smeltTime = be.timeToSmelt(new ItemStack(inputItem), new ItemStack(fuelItem));
        helper.runAtTickTime(1, () -> dataAccess.set(COOKING_PROGRESS, smeltTime - 10));
        helper.runAtTickTime(11, () -> {
            if (!ItemStack.isSameItem(be.getItem(CultureVatMenu.OUTPUT_SLOT_ID), recipe.getResultItem(helper.getLevel().registryAccess()))) {
                throw new GameTestAssertException("Output does not contain " + recipe.getResultItem(helper.getLevel().registryAccess()).getItem() + " but instead " + be.getItem(CultureVatMenu.OUTPUT_SLOT_ID));
            }
        });
        helper.runAtTickTime(12, helper::succeed);
    }

    /**
     * Tests that each face is mapped to the correct slot
     */
    @GameTest(batch = "culture_vat", template = "culture_vat", timeoutTicks = 5)
    public static void cultureVatSlotsForFace(GameTestHelper helper) {
        CultureVatBlockEntity be = cultureVat(helper);
        check(Arrays.equals(be.getSlotsForFace(Direction.UP), new int[]{INPUT_SLOT_ID}), "Top should only expose the input slot");
        check(Arrays.equals(be.getSlotsForFace(Direction.DOWN), new int[]{OUTPUT_SLOT_ID}), "Bottom should only expose the output slot");
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            check(Arrays.equals(be.getSlotsForFace(direction), new int[]{INPUT_SLOT_ID, FUEL_SLOT_ID}), "Side " + direction + " should only expose the input and fuel slots");
        }
        helper.succeed();
    }

    @GameTest(batch = "culture_vat", template = "culture_vat", timeoutTicks = 5)
    public static void cultureVatCanPlaceItem(GameTestHelper helper) {
        CultureVatBlockEntity be = cultureVat(helper);
        ItemStack any = new ItemStack(Items.BARRIER);
        ItemStack input = new ItemStack(inputItem());
        check(!be.canPlaceItem(OUTPUT_SLOT_ID, input), "Output slot should reject all items");
        check(!be.canPlaceItem(FUEL_SLOT_ID, input), "Fuel slot should reject all non-fuel items");
        check(!be.canPlaceItem(INPUT_SLOT_ID, any), "Input slot should reject all items without a recipe");

        ItemStack fuel = new ItemStack(fuelItem());
        check(be.canPlaceItem(FUEL_SLOT_ID, fuel), "Fuel slot should accept all fuel items");
        check(be.canPlaceItem(INPUT_SLOT_ID, input), "Input slot should accept all items with a recipe");
        helper.succeed();
    }

    @GameTest(batch = "culture_vat", template = "culture_vat", timeoutTicks = 5)
    public static void cultureVatCanPlaceItemThroughFace(GameTestHelper helper) {
        CultureVatBlockEntity be = cultureVat(helper);
        ItemStack any = new ItemStack(Items.BARRIER);
        ItemStack input = new ItemStack(inputItem());
        ItemStack fuel = new ItemStack(fuelItem());
        for (Direction direction : Direction.values()) {
            check(!be.canPlaceItemThroughFace(OUTPUT_SLOT_ID, any, direction), "Output slot should not accept items from side: " + direction);
            check(be.canPlaceItemThroughFace(FUEL_SLOT_ID, fuel, direction), "Fuel slot should accept items from side: " + direction);
            check(be.canPlaceItemThroughFace(INPUT_SLOT_ID, input, direction), "Input slot should accept items from side: " + direction);
        }
        helper.succeed();
    }

    @GameTest(batch = "culture_vat", template = "culture_vat", timeoutTicks = 5)
    public static void cultureVatCanTakeItemThroughFace(GameTestHelper helper) {
        CultureVatBlockEntity be = cultureVat(helper);
        ItemStack any = new ItemStack(Items.BARRIER);
        check(!be.canTakeItemThroughFace(OUTPUT_SLOT_ID, any, Direction.UP), "Should not be able to take from output slot from side: " + Direction.UP);
        check(be.canTakeItemThroughFace(OUTPUT_SLOT_ID, any, Direction.DOWN), "Should be able to take from output slot from side: " + Direction.DOWN);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            check(be.canTakeItemThroughFace(OUTPUT_SLOT_ID, any, direction), "Should be able to take from output slot from side: " + direction);
        }
        for (Direction direction : Direction.values()) {
            check(!be.canTakeItemThroughFace(FUEL_SLOT_ID, any, direction), "Should not be able to take from fuel slot from side: " + direction);
            check(!be.canTakeItemThroughFace(INPUT_SLOT_ID, any, direction), "Should not be able to take from input slot from side: " + direction);
        }
        helper.succeed();
    }
}

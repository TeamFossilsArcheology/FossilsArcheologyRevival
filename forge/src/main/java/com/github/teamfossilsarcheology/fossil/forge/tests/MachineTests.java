package com.github.teamfossilsarcheology.fossil.forge.tests;

import com.github.teamfossilsarcheology.fossil.block.custom_blocks.AnalyzerBlock;
import com.github.teamfossilsarcheology.fossil.block.custom_blocks.CultureVatBlock;
import com.github.teamfossilsarcheology.fossil.block.custom_blocks.SifterBlock;
import com.github.teamfossilsarcheology.fossil.block.custom_blocks.WorktableBlock;
import com.github.teamfossilsarcheology.fossil.block.entity.AnalyzerBlockEntity;
import com.github.teamfossilsarcheology.fossil.block.entity.CultureVatBlockEntity;
import com.github.teamfossilsarcheology.fossil.block.entity.SifterBlockEntity;
import com.github.teamfossilsarcheology.fossil.block.entity.WorktableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;

public class MachineTests {
    protected static final BlockPos MACHINE_POS = new BlockPos(0, 1, 0);

    //if a fail happens on any tick before the last tick: retry else fail
    //if a success happens on any tick before the last tick: success
    //failIf: fails if no exception is thrown
    //failIfEver: fails if an exception is thrown at any point
    //succeedIf: succeeds if no exception is thrown on this tick
    //succeedWhen: succeeds if no exception is thrown on any tick

    protected static void check(boolean toBeTrue, String message) {
        if (!toBeTrue) {
            throw new GameTestAssertException(message);
        }
    }

    protected static void assertContainerDoesNotContain(GameTestHelper helper, BlockPos pos, Item item) {
        BlockPos blockPos = helper.absolutePos(pos);
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(blockPos);
        if (blockEntity instanceof BaseContainerBlockEntity && ((BaseContainerBlockEntity) blockEntity).countItem(item) > 0) {
            throw new GameTestAssertException("Container should not contain: " + item);
        }
    }

    public static BlockEntity getBlockEntity(BlockPos machinePos, GameTestHelper helper, Class<?> machineBlockClass) {
        helper.assertBlock(machinePos, machineBlockClass::isInstance, "Machine block not found");
        return helper.getBlockEntity(machinePos);
    }

    public static <T extends BlockEntity> T getBlockEntity(BlockPos machinePos, GameTestHelper helper, Class<?> machineBlockClass, Class<T> blockentityclass) {
        BlockEntity blockEntity = getBlockEntity(machinePos, helper, machineBlockClass);
        if (blockEntity != null && blockEntity.getClass().isAssignableFrom(blockentityclass)) {
            return (T) blockEntity;
        }
        throw new GameTestAssertException("Block entity at machine position is not a " + blockentityclass.getSimpleName());
    }

    public static <T extends BlockEntity> T getBlockEntity(GameTestHelper helper, Class<?> machineBlockClass, Class<T> blockentityclass) {
        return getBlockEntity(MACHINE_POS, helper, machineBlockClass, blockentityclass);
    }

    public static AnalyzerBlockEntity analyzer(GameTestHelper helper) {
        return getBlockEntity(helper, AnalyzerBlock.class, AnalyzerBlockEntity.class);
    }

    public static CultureVatBlockEntity cultureVat(GameTestHelper helper) {
        return getBlockEntity(helper, CultureVatBlock.class, CultureVatBlockEntity.class);
    }

    public static SifterBlockEntity sifter(GameTestHelper helper) {
        return getBlockEntity(helper, SifterBlock.class, SifterBlockEntity.class);
    }

    public static WorktableBlockEntity worktable(GameTestHelper helper) {
        return getBlockEntity(helper, WorktableBlock.class, WorktableBlockEntity.class);
    }
}

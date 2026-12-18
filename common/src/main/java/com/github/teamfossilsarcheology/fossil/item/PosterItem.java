package com.github.teamfossilsarcheology.fossil.item;

import com.github.teamfossilsarcheology.fossil.entity.Poster;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PosterItem extends Item {
    private final Poster.Variant variant;

    public PosterItem(Poster.Variant variant) {
        super(new Item.Properties().arch$tab(ModTabs.FA_OTHER_ITEM_TAB));
        this.variant = variant;
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        BlockPos blockPos = context.getClickedPos();
        Direction direction = context.getClickedFace();
        BlockPos placePos = blockPos.relative(direction);
        Player player = context.getPlayer();
        ItemStack itemStack = context.getItemInHand();
        if (player != null && !mayPlace(player, direction, itemStack, placePos)) {
            return InteractionResult.FAIL;
        }
        Level level = context.getLevel();
        Poster poster = new Poster(variant, level, placePos, direction);
        CompoundTag compoundTag = itemStack.getTag();
        if (compoundTag != null) {
            EntityType.updateCustomEntityTag(level, player, poster, compoundTag);
        }
        //All posters are 64x32 therefore try a few more position so the player doesn't have to find that one spot
        if (!findValidPosition(poster, placePos, direction)) {
            return InteractionResult.CONSUME;
        }
        if (!level.isClientSide) {
            poster.playPlacementSound();
            poster.gameEvent(GameEvent.ENTITY_PLACE, player);
            level.addFreshEntity(poster);
        }
        itemStack.shrink(1);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static boolean findValidPosition(Poster poster, BlockPos placePos, Direction direction) {
        int width = poster.getWidth() / 16;
        int height = poster.getHeight() / 16;
        Direction left = direction.getCounterClockWise();
        List<BlockPos> candidates = new ArrayList<>();
        for (int x = -(width - 1) / 2; x <= width / 2; x++) {
            for (int y = -(height - 1) / 2; y <= height / 2; y++) {
                candidates.add(placePos.relative(left, -x).relative(Direction.UP, -y));
            }
        }
        candidates.sort(Comparator.comparingInt(pos -> pos.distManhattan(placePos)));
        for (BlockPos candidate : candidates) {
            poster.setPosition(candidate);
            if (poster.survives()) {
                return true;
            }
        }
        return false;
    }

    protected boolean mayPlace(Player player, Direction direction, ItemStack hangingEntityStack, BlockPos pos) {
        return !direction.getAxis().isVertical() && player.mayUseItemAt(pos, direction, hangingEntityStack);
    }
}

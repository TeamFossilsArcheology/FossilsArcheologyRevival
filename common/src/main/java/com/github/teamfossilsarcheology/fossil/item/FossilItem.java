package com.github.teamfossilsarcheology.fossil.item;

import com.github.teamfossilsarcheology.fossil.entity.ModEntities;
import com.github.teamfossilsarcheology.fossil.entity.PrehistoricSkeleton;
import com.github.teamfossilsarcheology.fossil.entity.data.EntityDataLoader;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.util.TimePeriod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FossilItem extends Item {

    private final @Nullable TimePeriod timePeriod;

    public FossilItem(@Nullable TimePeriod timePeriod) {
        super(new Properties().arch$tab(ModTabs.FA_OTHER_ITEM_TAB));
        this.timePeriod = timePeriod;
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        if (timePeriod == null) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        if (level instanceof ServerLevel serverLevel) {
            List<PrehistoricEntityInfo> entityInfos = PrehistoricEntityInfo.entitiesWithSkeleton(timePeriod);
            if (entityInfos.isEmpty()) {
                return InteractionResult.PASS;
            }
            PrehistoricEntityInfo info = entityInfos.get(level.getRandom().nextInt(entityInfos.size()));
            BlockPos blockPos = new BlockPlaceContext(context).getClickedPos();
            Vec3 vec3 = Vec3.atBottomCenterOf(blockPos);
            AABB aABB = info.entityType().getDimensions().scale(EntityDataLoader.INSTANCE.getData(info.resourceName).minScale()).makeBoundingBox(vec3.x, vec3.y, vec3.z);
            if (!level.noCollision(null, aABB) || !level.getEntities(null, aABB).isEmpty()) {
                return InteractionResult.PASS;
            }
            Player player = context.getPlayer();
            PrehistoricSkeleton fossil = ModEntities.SKELETON.get().create(serverLevel, null, null, blockPos, MobSpawnType.SPAWN_EGG, true, false);
            if (fossil == null) {
                return InteractionResult.PASS;
            }
            float yRot = player != null ? -player.yHeadRot : context.getRotation();
            fossil.moveTo(fossil.getX(), fossil.getY(), fossil.getZ(), yRot, 0);
            fossil.setInfoType(info);
            fossil.setFossilItem(context.getItemInHand());
            serverLevel.addFreshEntityWithPassengers(fossil);
            level.playSound(null, fossil.getX(), fossil.getY(), fossil.getZ(), SoundEvents.SKELETON_AMBIENT, SoundSource.BLOCKS, 0.75f, 0.8f);
            fossil.gameEvent(GameEvent.ENTITY_PLACE, player);
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
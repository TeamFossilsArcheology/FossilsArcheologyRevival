package com.github.teamfossilsarcheology.fossil.entity;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.EntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.item.ModItems;
import dev.architectury.extensions.network.EntitySpawnExtension;
import dev.architectury.networking.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class Poster extends HangingEntity implements EntitySpawnExtension {
    private Variant variant;

    public Poster(EntityType<? extends HangingEntity> entityType, Level level) {
        super(entityType, level);
    }

    public Poster(Level level, BlockPos blockPos, Direction direction) {
        super(ModEntities.POSTER.get(), level, blockPos);
        List<Variant> validVariants = new ArrayList<>();
        this.variant = Variant.CITIPATI;
        for (Variant variant : Variant.values()) {
            this.variant = variant;
            setDirection(direction);
            if (!this.survives()) continue;
            validVariants.add(variant);
        }
        if (!validVariants.isEmpty()) {
            variant = validVariants.get(level.random.nextInt(validVariants.size()));
        }
        setDirection(direction);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("Variant", variant.ordinal());
        compound.putByte("Facing", (byte) direction.get2DDataValue());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        variant = Variant.values()[compound.getInt("Variant")];
        direction = Direction.from2DDataValue(compound.getByte("Facing"));
        setDirection(direction);
    }

    public Variant getVariant() {
        return variant;
    }

    public void setPosition(BlockPos pos) {
        this.pos = pos;
    }

    @Override
    public int getWidth() {
        if (variant == null) {
            return 0;
        }
        return variant.sizeX;
    }

    @Override
    public int getHeight() {
        if (variant == null) {
            return 0;
        }
        return variant.sizeY;
    }

    @Override
    public void dropItem(@Nullable Entity brokenEntity) {
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            return;
        }
        playSound(SoundEvents.STONE_BREAK, 1.0f, 1.0f);
        if (brokenEntity instanceof Player player && player.getAbilities().instabuild) {
            return;
        }
        spawnAtLocation(ModItems.POSTER.get());
    }

    @Override
    public void playPlacementSound() {
        playSound(SoundEvents.STONE_PLACE, 1.0f, 1.0f);
    }

    @Override
    public @NotNull Packet<?> getAddEntityPacket() {
        return NetworkManager.createAddEntityPacket(this);
    }

    @Override
    public void saveAdditionalSpawnData(FriendlyByteBuf buf) {
        buf.writeVarInt(this.variant.ordinal());
        buf.writeBlockPos(this.pos);
        buf.writeByte(this.direction.get2DDataValue());
    }

    @Override
    public void loadAdditionalSpawnData(FriendlyByteBuf buf) {
        this.variant = Variant.values()[buf.readVarInt()];
        this.pos = buf.readBlockPos();
        setDirection(Direction.from2DDataValue(buf.readUnsignedByte()));
    }

    public enum Variant {
        CITIPATI(PrehistoricEntityInfo.CITIPATI, 64, 32),
        DEINONYCHUS(PrehistoricEntityInfo.DEINONYCHUS, 64, 32),
        PACHYCEPHALOSAURUS(PrehistoricEntityInfo.PACHYCEPHALOSAURUS, 64, 32),
        PROTOCERATOPS(PrehistoricEntityInfo.PROTOCERATOPS, 64, 32),
        PSITTACOSAURUS(PrehistoricEntityInfo.PSITTACOSAURUS, 64, 32),
        VELOCIRAPTOR(PrehistoricEntityInfo.VELOCIRAPTOR, 64, 32);

        public final EntityInfo info;
        public final int sizeX;
        public final int sizeY;

        Variant(EntityInfo info, int xSize, int ySize) {
            this.info = info;
            this.sizeX = xSize;
            this.sizeY = ySize;
        }
    }
}

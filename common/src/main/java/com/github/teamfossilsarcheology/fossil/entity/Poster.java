package com.github.teamfossilsarcheology.fossil.entity;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.EntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.item.DNAItem;
import com.github.teamfossilsarcheology.fossil.item.ModItems;
import dev.architectury.extensions.network.EntitySpawnExtension;
import dev.architectury.networking.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Poster extends HangingEntity implements EntitySpawnExtension {
    private static final EntityDataAccessor<String> VARIANT = SynchedEntityData.defineId(Poster.class, EntityDataSerializers.STRING);
    public static final int WIDTH = 64;
    public static final int HEIGHT = 32;

    public Poster(EntityType<? extends HangingEntity> entityType, Level level) {
        super(entityType, level);
    }

    public Poster(Level level, BlockPos blockPos, Direction direction) {
        super(ModEntities.POSTER.get(), level, blockPos);
        setDirection(direction);
        setVariant(Variant.values()[(level.random.nextInt(Variant.values().length))]);
    }

    public Poster(Variant variant, Level level, BlockPos blockPos, Direction direction) {
        super(ModEntities.POSTER.get(), level, blockPos);
        setVariant(variant);
        setDirection(direction);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(VARIANT, Variant.BLANK.name());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putString("Variant", getVariantName());
        compound.putByte("Facing", (byte) direction.get2DDataValue());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        setVariant(Variant.byName().getOrDefault(compound.getString("Variant"), Variant.BLANK));
        setDirection(Direction.from2DDataValue(compound.getByte("Facing")));
    }

    @Override
    public @NotNull InteractionResult interactAt(Player player, Vec3 vec, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        boolean success = false;
        if (itemStack.is(ModItems.FAILURESAURUS_FLESH.get())) {
            setVariant(Variant.FAILURESAURUS);
            success = true;
        } else if (itemStack.getItem() instanceof DNAItem dnaItem) {
            String name = dnaItem.getInfo().name();
            if (Variant.byName().containsKey(name)) {
                setVariant(Variant.byName().get(name));
                success = true;
            }
        }
        if (success) {
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        }
        return InteractionResult.FAIL;
    }

    public String getVariantName() {
        return entityData.get(VARIANT);
    }

    public Variant getVariant() {
        return Variant.byName().getOrDefault(getVariantName(), Variant.BLANK);
    }

    public void setVariant(Variant variant) {
        entityData.set(VARIANT, variant.name());
    }

    public void setPosition(BlockPos pos) {
        this.pos = pos;
        recalculateBoundingBox();
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public void dropItem(@Nullable Entity brokenEntity) {
        if (!level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            return;
        }
        playSound(SoundEvents.STONE_BREAK, 1.0f, 1.0f);
        if (brokenEntity instanceof Player player && player.getAbilities().instabuild) {
            return;
        }
        //TODO: Fix for poster that was crafted
        spawnAtLocation(ModItems.BLANK_POSTER.get());
    }

    @Override
    public ItemStack getPickResult() {
        //TODO: All posters should return the correct item
        return new ItemStack(ModItems.BLANK_POSTER.get());
    }

    @Override
    public void playPlacementSound() {
        playSound(SoundEvents.STONE_PLACE, 1.0f, 1.0f);
    }

    @Override
    public @NotNull Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkManager.createAddEntityPacket(this);
    }

    @Override
    public void saveAdditionalSpawnData(FriendlyByteBuf buf) {
        buf.writeEnum(getVariant());
        buf.writeBlockPos(this.pos);
        buf.writeByte(this.direction.get2DDataValue());
    }

    @Override
    public void loadAdditionalSpawnData(FriendlyByteBuf buf) {
        setVariant(buf.readEnum(Variant.class));
        this.pos = buf.readBlockPos();
        setDirection(Direction.from2DDataValue(buf.readUnsignedByte()));
    }

    public enum Variant {
        BLANK("BLANK"),
        ACROCANTHOSAURUS(PrehistoricEntityInfo.ACROCANTHOSAURUS),
        ALLIGATOR_GAR(PrehistoricEntityInfo.ALLIGATOR_GAR),
        ALLOSAURUS(PrehistoricEntityInfo.ALLOSAURUS),
        AQUILOLAMNA(PrehistoricEntityInfo.AQUILOLAMNA),
        ARTHROPLEURA(PrehistoricEntityInfo.ARTHROPLEURA),
        CITIPATI(PrehistoricEntityInfo.CITIPATI),
        COELACANTH(PrehistoricEntityInfo.COELACANTH),
        DEINONYCHUS(PrehistoricEntityInfo.DEINONYCHUS),
        DESMATOSUCHUS(PrehistoricEntityInfo.DESMATOSUCHUS),
        DILOPHOSAURUS(PrehistoricEntityInfo.DILOPHOSAURUS),
        DIMETRODON(PrehistoricEntityInfo.DIMETRODON),
        FAILURESAURUS("FAILURESAURUS"),
        FALCARIUS(PrehistoricEntityInfo.FALCARIUS),
        GASTONIA(PrehistoricEntityInfo.GASTONIA),
        HYBODUS(PrehistoricEntityInfo.HYBODUS),
        LONGNOSE_GAR(PrehistoricEntityInfo.LONGNOSE_GAR),
        MOSASAURUS(PrehistoricEntityInfo.MOSASAURUS),
        NAUTILUS(PrehistoricEntityInfo.NAUTILUS),
        PACHYCEPHALOSAURUS(PrehistoricEntityInfo.PACHYCEPHALOSAURUS),
        PACHYRHINOSAURUS(PrehistoricEntityInfo.PACHYRHINOSAURUS),
        PARASAUROLOPHUS(PrehistoricEntityInfo.PARASAUROLOPHUS),
        PROTOCERATOPS(PrehistoricEntityInfo.PROTOCERATOPS),
        PSITTACOSAURUS(PrehistoricEntityInfo.PSITTACOSAURUS),
        SAUROPELTA(PrehistoricEntityInfo.SAUROPELTA),
        SHOVELNOSE_STURGEON(PrehistoricEntityInfo.SHOVELNOSE_STURGEON),
        SPINOSAURUS(PrehistoricEntityInfo.SPINOSAURUS),
        BELUGA_STURGEON(PrehistoricEntityInfo.BELUGA_STURGEON),
        WHITE_STURGEON(PrehistoricEntityInfo.WHITE_STURGEON),
        TENONTOSAURUS(PrehistoricEntityInfo.TENONTOSAURUS),
        TRICERATOPS(PrehistoricEntityInfo.TRICERATOPS),
        TYRANNOSAURUS(PrehistoricEntityInfo.TYRANNOSAURUS),
        UTAHRAPTOR(PrehistoricEntityInfo.UTAHRAPTOR),
        VELOCIRAPTOR(PrehistoricEntityInfo.VELOCIRAPTOR);

        private static final Map<String, Variant> BY_NAME = Arrays.stream(values()).collect(Collectors.toMap(Enum::name, Function.identity()));
        public final ResourceLocation textureLocation;

        Variant(EntityInfo info) {
            this.textureLocation = FossilMod.location("textures/entity/poster/poster_" + info.name().toLowerCase(Locale.ROOT) + ".png");
        }

        Variant(String textureName) {
            this.textureLocation = FossilMod.location("textures/entity/poster/poster_" + textureName.toLowerCase(Locale.ROOT) + ".png");
        }

        public static Map<String, Variant> byName() {
            return BY_NAME;
        }
    }
}

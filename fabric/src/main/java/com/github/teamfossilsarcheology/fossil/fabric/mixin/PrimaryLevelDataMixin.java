package com.github.teamfossilsarcheology.fossil.fabric.mixin;

import com.github.teamfossilsarcheology.fossil.datafixers.ModDataFixers;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.storage.PrimaryLevelData;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PrimaryLevelData.class)
public abstract class PrimaryLevelDataMixin {

    @Shadow @Nullable private CompoundTag loadedPlayerTag;

    @Inject(method = "updatePlayerTag", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/storage/PrimaryLevelData;upgradedPlayerTag:Z", opcode = Opcodes.PUTFIELD))
    private void injectDataFixers(CallbackInfo ci) {
        if (loadedPlayerTag != null) {
            loadedPlayerTag = ModDataFixers.injectDataFixers(DataFixTypes.PLAYER, loadedPlayerTag);
        }
    }
}

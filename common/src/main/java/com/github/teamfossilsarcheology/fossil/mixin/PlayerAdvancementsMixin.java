package com.github.teamfossilsarcheology.fossil.mixin;

import com.github.teamfossilsarcheology.fossil.datafixers.ModDataFixers;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.util.datafix.DataFixTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerAdvancements.class)
public abstract class PlayerAdvancementsMixin {
    @WrapOperation(method = "load", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/datafix/DataFixTypes;updateToCurrentVersion(Lcom/mojang/datafixers/DataFixer;Lcom/mojang/serialization/Dynamic;I)Lcom/mojang/serialization/Dynamic;"))
    private <T extends JsonElement> Dynamic<T> injectDataFixers(DataFixTypes instance, DataFixer dataFixer, Dynamic<T> tDynamic, int version, Operation<Dynamic<T>> original) {
        Dynamic<T> dyn = original.call(instance, dataFixer, tDynamic, version);
        dyn = ModDataFixers.injectDataFixers(instance, dyn);
        return dyn;
    }

    @WrapOperation(method = "save", at = @At(value = "INVOKE", target = "Lcom/google/gson/JsonObject;addProperty(Ljava/lang/String;Ljava/lang/Number;)V"))
    private void writeModDataVersion(JsonObject jsonObject, String key, Number version, Operation<Void> original) {
        original.call(jsonObject, key, version);
        ModDataFixers.writeModDataVersion(jsonObject);
    }
}

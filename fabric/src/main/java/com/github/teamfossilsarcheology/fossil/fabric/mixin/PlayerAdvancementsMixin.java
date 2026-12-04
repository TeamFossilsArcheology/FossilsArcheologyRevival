package com.github.teamfossilsarcheology.fossil.fabric.mixin;

import com.github.teamfossilsarcheology.fossil.datafixers.ModDataFixers;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;
import net.minecraft.server.PlayerAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerAdvancements.class)
public abstract class PlayerAdvancementsMixin {
    @WrapOperation(method = "load", at = @At(value = "INVOKE", target = "Lcom/mojang/datafixers/DataFixer;update(Lcom/mojang/datafixers/DSL$TypeReference;Lcom/mojang/serialization/Dynamic;II)Lcom/mojang/serialization/Dynamic;"))
    private <T extends JsonElement> Dynamic<T> injectDataFixers(DataFixer instance, DSL.TypeReference typeReference, Dynamic<T> tDynamic, int v1, int v2, Operation<Dynamic<T>> original) {
        Dynamic<T> dyn = original.call(instance, typeReference, tDynamic, v1, v2);
        dyn = ModDataFixers.injectDataFixers(typeReference, dyn);
        return dyn;
    }

    @WrapOperation(method = "save", at = @At(value = "INVOKE", target = "Lcom/google/gson/JsonObject;addProperty(Ljava/lang/String;Ljava/lang/Number;)V"))
    private void writeModDataVersion(JsonObject jsonObject, String key, Number version, Operation<Void> original) {
        original.call(jsonObject, key, version);
        ModDataFixers.writeModDataVersion(jsonObject);
    }
}

package com.github.teamfossilsarcheology.fossil.mixin;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.compat.geckolib.CurrentFileHolder;
import com.github.teamfossilsarcheology.fossil.compat.geckolib.JsonKeyFrameUtilsOverride;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.core.keyframe.Keyframe;
import software.bernie.geckolib.core.keyframe.KeyframeStack;
import software.bernie.geckolib.loading.json.typeadapter.BakedAnimationsAdapter;
import software.bernie.shadowed.eliotlash.mclib.math.IValue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mixin(BakedAnimationsAdapter.class)
public abstract class BakedAnimationsAdapterMixin {

    @ModifyVariable(method = "getTripletObj", remap = false, at = @At(value = "HEAD"), argsOnly = true)
    private static JsonElement convertCatmullRomFrames(JsonElement element) {
        ResourceLocation file = CurrentFileHolder.get();
        if (file == null || !file.getNamespace().equals(FossilMod.MOD_ID) || !(element instanceof JsonObject keyFrames)) {
            return element;
        }
        JsonObject converted = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : JsonKeyFrameUtilsOverride.convertCatmullRomToCustomEasing(new ArrayList<>(keyFrames.entrySet()))) {
            converted.add(entry.getKey(), entry.getValue());
        }
        return converted;
    }

    @Inject(method = "buildKeyframeStack", remap = false, at = @At(value = "RETURN"))
    private void addCatmullRomSplineArgs(List<Pair<String, JsonElement>> entries, boolean isForRotation, CallbackInfoReturnable<KeyframeStack<Keyframe<IValue>>> cir) {
        ResourceLocation file = CurrentFileHolder.get();
        if (file == null || !file.getNamespace().equals(FossilMod.MOD_ID)) {
            return;
        }
        KeyframeStack<Keyframe<IValue>> list = cir.getReturnValue();
        JsonKeyFrameUtilsOverride.addSplineArgs(list.xKeyframes());
        JsonKeyFrameUtilsOverride.addSplineArgs(list.yKeyframes());
        JsonKeyFrameUtilsOverride.addSplineArgs(list.zKeyframes());
    }
}

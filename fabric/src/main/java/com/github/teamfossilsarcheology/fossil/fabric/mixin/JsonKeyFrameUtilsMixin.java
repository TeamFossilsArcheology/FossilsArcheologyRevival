package com.github.teamfossilsarcheology.fossil.fabric.mixin;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.compat.geckolib.CurrentFileHolder;
import com.github.teamfossilsarcheology.fossil.compat.geckolib.JsonKeyFrameUtilsOverride;
import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib3.core.keyframe.KeyFrame;
import software.bernie.geckolib3.core.keyframe.VectorKeyFrameList;
import software.bernie.geckolib3.core.molang.MolangParser;
import software.bernie.geckolib3.util.json.JsonKeyFrameUtils;
import software.bernie.shadowed.eliotlash.mclib.math.IValue;

import java.util.List;
import java.util.Map;

@Mixin(JsonKeyFrameUtils.class)
public abstract class JsonKeyFrameUtilsMixin {

    @ModifyVariable(method = "convertJson", remap = false, at = @At(value = "HEAD"), argsOnly = true)
    private static List<Map.Entry<String, JsonElement>> convertCatmullRomFrames(List<Map.Entry<String, JsonElement>> keyFrames) {
        ResourceLocation file = CurrentFileHolder.get();
        if (file == null || !file.getNamespace().equals(FossilMod.MOD_ID)) {
            return keyFrames;
        }
        return JsonKeyFrameUtilsOverride.convertCatmullRomToCustomEasing(keyFrames);
    }

    @Inject(method = "convertJson", remap = false, at = @At(value = "RETURN"))
    private static void addCatmullRomSplineArgs(List<Map.Entry<String, JsonElement>> element, boolean isRotation, MolangParser parser, CallbackInfoReturnable<VectorKeyFrameList<KeyFrame<IValue>>> cir) {
        ResourceLocation file = CurrentFileHolder.get();
        if (file == null || !file.getNamespace().equals(FossilMod.MOD_ID)) {
            return;
        }
        VectorKeyFrameList<KeyFrame<IValue>> list = cir.getReturnValue();
        JsonKeyFrameUtilsOverride.addSplineArgs(list.xKeyFrames);
        JsonKeyFrameUtilsOverride.addSplineArgs(list.yKeyFrames);
        JsonKeyFrameUtilsOverride.addSplineArgs(list.zKeyFrames);
    }
}

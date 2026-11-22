package com.github.teamfossilsarcheology.fossil.fabric.mixin;

import com.github.teamfossilsarcheology.fossil.compat.geckolib.CurrentFileHolder;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import software.bernie.geckolib3.core.molang.MolangParser;
import software.bernie.geckolib3.file.AnimationFile;
import software.bernie.geckolib3.file.AnimationFileLoader;

@Mixin(AnimationFileLoader.class)
public abstract class AnimationFileLoaderMixin {

    @WrapMethod(method = "loadAllAnimations", remap = false)
    private AnimationFile trackCurrentAnimationFile(MolangParser parser, ResourceLocation location, ResourceManager manager, Operation<AnimationFile> original) {
        CurrentFileHolder.set(location);
        try {
            return original.call(parser, location, manager);
        } finally {
            CurrentFileHolder.clear();
        }
    }
}

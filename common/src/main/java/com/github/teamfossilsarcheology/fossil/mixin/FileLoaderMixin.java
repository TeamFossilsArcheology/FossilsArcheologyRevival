package com.github.teamfossilsarcheology.fossil.mixin;

import com.github.teamfossilsarcheology.fossil.compat.geckolib.CurrentFileHolder;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import software.bernie.geckolib.loading.FileLoader;
import software.bernie.geckolib.loading.object.BakedAnimations;

/**
 * Tracks which animation file is being parsed on the current thread
 */
@Mixin(FileLoader.class)
public abstract class FileLoaderMixin {

    @WrapMethod(method = "loadAnimationsFile", remap = false)
    private static BakedAnimations trackCurrentAnimationFile(ResourceLocation location, ResourceManager manager, Operation<BakedAnimations> original) {
        CurrentFileHolder.set(location);
        try {
            return original.call(location, manager);
        } finally {
            CurrentFileHolder.clear();
        }
    }
}

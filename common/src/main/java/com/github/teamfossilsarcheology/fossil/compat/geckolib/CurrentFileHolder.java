package com.github.teamfossilsarcheology.fossil.compat.geckolib;

import net.minecraft.resources.ResourceLocation;

/**
 * Used to store the current animation file Geckolib has loaded on this thread so that we can reference it in other mixins
 *
 * @see JsonKeyFrameUtilsOverride
 */
public final class CurrentFileHolder {
    private static final ThreadLocal<ResourceLocation> CURRENT = new ThreadLocal<>();

    /**
     * @return the animation file being loaded on this thread, or {@code null} if no file is being loaded
     */
    public static ResourceLocation get() {
        return CURRENT.get();
    }

    /**
     * Marks {@code location} as the animation file being loaded on this thread
     */
    public static void set(ResourceLocation location) {
        CURRENT.set(location);
    }

    /**
     * Clears the current animation file for this thread
     */
    public static void clear() {
        CURRENT.remove();
    }

    private CurrentFileHolder() {
    }
}

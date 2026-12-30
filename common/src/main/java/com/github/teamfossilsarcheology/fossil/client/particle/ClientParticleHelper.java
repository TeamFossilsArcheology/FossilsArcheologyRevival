package com.github.teamfossilsarcheology.fossil.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;
import org.jetbrains.annotations.Nullable;

/**
 * Some internal particle logic to better handle lifetime and motion
 */
public final class ClientParticleHelper {

    private ClientParticleHelper() {
    }

    /**
     * @param scale multiplier for the size the provider set
     */
    public static void spawnScaled(ParticleOptions options, double x, double y, double z, double xParam, double yParam, double zParam, float scale) {
        Particle particle = createParticle(options, x, y, z, xParam, yParam, zParam);
        if (particle != null) {
            particle.scale(scale);
        }
    }

    /**
     * Spawns a particle and overrides the motion and lifetime that its provider set
     *
     * @param xParam   the x passed to the particle provider
     * @param yParam   the y passed to the particle provider
     * @param zParam   the z passed to the particle provider
     * @param xd       the actual x motion
     * @param yd       the actual y motion
     * @param zd       the actual z motion
     * @param lifetime the lifetime in ticks or a value {@code <= 0} to keep the lifetime the provider set
     * @param scale    multiplier for the size the provider set
     */
    public static void spawnWithMotion(ParticleOptions options, double x, double y, double z, double xParam, double yParam, double zParam, double xd, double yd, double zd, int lifetime, float scale) {
        Particle particle = createParticle(options, x, y, z, xParam, yParam, zParam);
        if (particle != null) {
            particle.setParticleSpeed(xd, yd, zd);
            particle.scale(scale);
            if (lifetime > 0) {
                particle.setLifetime(lifetime);
            }
        }
    }

    private static @Nullable Particle createParticle(ParticleOptions options, double x, double y, double z, double xParam, double yParam, double zParam) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!shouldSpawn(minecraft, x, y, z)) {
            return null;
        }
        return minecraft.particleEngine.createParticle(options, x, y, z, xParam, yParam, zParam);
    }

    /**
     * Copy of the vanilla checks in {@code LevelRenderer#addParticleInternal}
     */
    private static boolean shouldSpawn(Minecraft minecraft, double x, double y, double z) {
        if (minecraft.level == null) {
            return false;
        }
        ParticleStatus status = minecraft.options.particles;
        if (status == ParticleStatus.DECREASED && minecraft.level.random.nextInt(3) == 0) {
            status = ParticleStatus.MINIMAL;
        }
        if (status == ParticleStatus.MINIMAL) {
            return false;
        }
        return minecraft.gameRenderer.getMainCamera().getPosition().distanceToSqr(x, y, z) <= 1024;
    }
}

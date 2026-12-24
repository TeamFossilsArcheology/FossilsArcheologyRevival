package com.github.teamfossilsarcheology.fossil.config.forge;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;

import java.util.*;
import java.util.function.Predicate;

/**
 * Simple way to forcefully update user configs
 */
public class ForgeConfigFix {
    private static final Map<Integer, Set<Update<?>>> FIXES = new HashMap<>();

    static {
        add(1, ForgeConfig.PERMAFROST_RARITY, 12, oldValue -> oldValue < 12);
        add(1, ForgeConfig.FOSSIL_ORE_RARITY, 13, oldValue -> oldValue < 13);
        add(3, ForgeConfig.MACHINE_MAX_ENERGY, (int) Short.MAX_VALUE, oldValue -> oldValue > Short.MAX_VALUE);
        add(5, ForgeConfig.HELL_SHIP_SPACING, 18, oldValue -> oldValue > 18 && oldValue <= 24);
    }

    private static <T> void add(int version, ForgeConfigSpec.ConfigValue<T> spec, T newValue, Predicate<T> predicate) {
        FIXES.computeIfAbsent(version, k -> new HashSet<>()).add(new Update<>(spec.getPath(), newValue, predicate));
    }

    private static <T> void add(int version, ForgeConfigSpec.ConfigValue<T> spec, T newValue) {
        add(version, spec, newValue, t -> true);
    }

    public static void fixConfig(ModConfigEvent.Loading event) {
        if (event.getConfig().getModId().equals(FossilMod.MOD_ID) && event.getConfig().getType() == ModConfig.Type.COMMON) {
            var config = event.getConfig().getConfigData();
            Object versionField = config.get(ForgeConfig.VERSION.getPath());
            int version;
            if (versionField instanceof Integer) {
                version = (int) versionField;
            } else {
                version = 0;
            }
            if (version < FossilConfig.VERSION_VALUE) {
                FossilMod.LOGGER.info("Config version is outdated: {} -> {}", version, FossilConfig.VERSION_VALUE);
                //Run all updates from the last version to the new version
                var updates = FIXES.keySet().stream().filter(integer -> integer > version).sorted().flatMap(integer -> FIXES.get(integer).stream()).toList();
                for (Update<?> update : updates) {
                    Object object = config.get(update.path);
                    if (object != null && update.canReplace(object)) {
                        FossilMod.LOGGER.info("Updating {}: {} -> {}", update.path, object, update.newValue);
                        config.set(update.path, update.newValue);
                    }
                }
                config.set(ForgeConfig.VERSION.getPath(), FossilConfig.VERSION_VALUE);
            }
        }
    }

    private record Update<T>(List<String> path, T newValue, Predicate<T> predicate) {
        public boolean canReplace(Object oldValue) {
            return oldValue.getClass().isAssignableFrom(newValue.getClass()) && predicate.test((T) oldValue);
        }
    }
}

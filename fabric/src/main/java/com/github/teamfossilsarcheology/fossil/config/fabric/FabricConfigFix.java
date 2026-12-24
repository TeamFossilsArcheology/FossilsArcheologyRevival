package com.github.teamfossilsarcheology.fossil.config.fabric;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import eu.midnightdust.lib.config.MidnightConfig;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Simple way to forcefully update user configs
 */
public class FabricConfigFix {
    private static final Map<Integer, Set<Update<?>>> FIXES = new HashMap<>();

    static {
        add(1, FossilConfig.PERMAFROST_RARITY, 12, oldValue -> oldValue < 12);
        add(1, FossilConfig.FOSSIL_ORE_RARITY, 13, oldValue -> oldValue < 13);
        add(3, FossilConfig.MACHINE_MAX_ENERGY, (int) Short.MAX_VALUE, oldValue -> oldValue > Short.MAX_VALUE);
        add(5, FossilConfig.HELL_SHIP_SPACING, 18, oldValue -> oldValue > 18 && oldValue <= 24);
    }

    private static <T> void add(int version, String name, T newValue, Predicate<T> predicate) {
        FIXES.computeIfAbsent(version, k -> new HashSet<>()).add(new Update<>(name, newValue, predicate));
    }

    private static <T> void add(int version, String name, T newValue) {
        add(version, name, newValue, t -> true);
    }

    public static void fixConfig(Map<String, Field> fields) {
        Field versionField = fields.get(FossilConfig.VERSION);
        try {
            int version;
            if (versionField != null) {
                version = (int) versionField.get(null);
            } else {
                version = 0;
            }
            if (version < FossilConfig.VERSION_VALUE) {
                FossilMod.LOGGER.info("Config version is outdated: {} -> {}", version, FossilConfig.VERSION_VALUE);
                //Run all updates from the last version to the new version
                var updates = FIXES.keySet().stream().filter(integer -> integer > version).sorted().flatMap(integer -> FIXES.get(integer).stream()).toList();
                for (Update<?> update : updates) {
                    Field field = fields.get(update.name);
                    if (field == null) continue;
                    Object oldValue = field.get(null);
                    if (!update.canReplace(oldValue)) continue;
                    FossilMod.LOGGER.info("Updating {}: {} -> {}", update.name, oldValue, update.newValue);
                    field.set(null, update.newValue);
                }
                versionField.set(null, FossilConfig.VERSION_VALUE);
                MidnightConfig.write(FossilMod.MOD_ID);
            }
        } catch (IllegalAccessException e) {
            FossilMod.LOGGER.error("Error while trying to update config", e);
        }
    }

    private record Update<T>(String name, T newValue, Predicate<T> predicate) {
        public boolean canReplace(Object oldValue) {
            return oldValue.getClass().isAssignableFrom(newValue.getClass()) && predicate.test((T) oldValue);
        }
    }
}

package com.github.teamfossilsarcheology.fossil.entity.variant;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.function.Predicate;

/**
 * Manages the {@link Variant}s of an entity
 */
public class VariantHolder {
    private final LivingEntity entity;
    private final String entityName;
    private final EntityDataAccessor<String> dataAccessor;
    private final Map<VariantRegistry.RegistryObject<?>, VariantCondition.WithVariant<?>> allVariants = new HashMap<>();
    /** Saved entries where the variant could not be found. They are saved again so that the variant isn't lost */
    private final List<CompoundTag> unresolved = new ArrayList<>();

    public VariantHolder(LivingEntity entity, String entityName, EntityDataAccessor<String> dataAccessor) {
        this.entity = entity;
        this.entityName = entityName;
        this.dataAccessor = dataAccessor;
    }

    public Optional<Variant> getActiveVariant() {
        return Optional.ofNullable(variants().get(getVariantId()));
    }

    public @NotNull String getVariantId() {
        return entity.getEntityData().get(dataAccessor);
    }

    public void onSpawn(@Nullable CompoundTag dataTag) {
        ZonedDateTime now = ZonedDateTime.now(ZoneId.systemDefault());
        testCondition(VariantRegistry.CONFIG, ConfigCondition.class, ConfigCondition::test);
        testCondition(VariantRegistry.DATE, DateCondition.class, condition -> condition.test(entity.getRandom(), now, true));
        if (dataTag != null) {
            testCondition(VariantRegistry.NBT, NbtCondition.class, condition -> condition.test(dataTag));
        }
        testTemporaryDate(now);
        refresh();
    }

    public void onNameChanged() {
        allVariants.remove(VariantRegistry.NAME_TAG);
        testCondition(VariantRegistry.NAME_TAG, NameTagCondition.class, condition -> condition.test(entity));
        refresh();
    }

    public void save(CompoundTag compound) {
        ListTag saved = new ListTag();
        allVariants.forEach((type, pair) -> {
            //Save condition
            if (pair.condition().shouldSave()) {
                saved.add(type.save(new CompoundTag(), pair));
            }
        });
        unresolved.forEach(tag -> saved.add(tag.copy()));
        compound.put("Variants", saved);
    }

    public void load(CompoundTag compound) {
        allVariants.clear();
        unresolved.clear();
        ListTag saved = compound.getList("Variants", Tag.TAG_COMPOUND);
        for (Tag savedTag : saved) {
            CompoundTag tag = (CompoundTag) savedTag;
            VariantRegistry.RegistryObject<? extends VariantCondition> type = VariantRegistry.RegistryObject.parse(tag);
            Variant variant = EntityVariantLoader.INSTANCE.findSavedVariant(entityName, tag.getString("VariantId")).orElse(null);
            if (type == null) {
                unresolved.add(tag.copy());
                continue;
            }
            VariantCondition condition = type.serializer().load(tag);
            if (!condition.shouldSave()) {
                continue;
            }
            if (variant != null) {
                allVariants.put(type, VariantCondition.WithVariant.of(condition, variant));
            } else {
                unresolved.add(tag.copy());
            }
        }
        testCondition(VariantRegistry.CONFIG, ConfigCondition.class, ConfigCondition::test);
        testCondition(VariantRegistry.NBT, NbtCondition.class, condition -> condition.test(compound));
        testTemporaryDate(ZonedDateTime.now(ZoneId.systemDefault()));
        onNameChanged();
    }

    private void testTemporaryDate(ZonedDateTime now) {
        VariantCondition.WithVariant<?> current = allVariants.get(VariantRegistry.DATE);
        if (current == null || !current.condition().shouldSave()) {
            allVariants.remove(VariantRegistry.DATE);
            RandomSource sessionRandom = DateCondition.sessionRandom(entity.getUUID());
            testCondition(VariantRegistry.DATE, DateCondition.class, condition -> condition.test(sessionRandom, now, false));
        }
    }

    private Map<String, Variant> variants() {
        return EntityVariantLoader.INSTANCE.getVariants(entityName);
    }

    private <T extends VariantCondition> void testCondition(VariantRegistry.RegistryObject<T> type, Class<T> clazz, Predicate<T> predicate) {
        for (VariantCondition.WithVariant<T> pair : EntityVariantLoader.INSTANCE.getVariantsByCondition(clazz, entityName)) {
            if (predicate.test(pair.condition())) {
                allVariants.put(type, pair);
                return;
            }
        }
    }

    private void refresh() {
        entity.getEntityData().set(dataAccessor, VariantRegistry.getHighestPriority(allVariants).map(Variant::getVariantId).orElse(""));
    }
}

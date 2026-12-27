package com.github.teamfossilsarcheology.fossil.forge.data.providers;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.data.DataGenerator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.SoundDefinition;
import net.minecraftforge.common.data.SoundDefinitionsProvider;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

import static com.github.teamfossilsarcheology.fossil.sounds.ModSounds.*;

public class ModSoundProvider extends SoundDefinitionsProvider {
    private final Set<ResourceLocation> defined = new HashSet<>();

    public ModSoundProvider(DataGenerator generator, ExistingFileHelper existingFileHelper) {
        super(generator, FossilMod.MOD_ID, existingFileHelper);
    }

    @Override
    public void registerSounds() {
        defined.clear();
        files(ANU_COUGH, "anu_cough");
        files(ANU_DEATH, "anu_death");
        files(ANU_LAUGH, "anu_laugh_1", "anu_laugh_2", "anu_laugh_3", "anu_laugh_4");
        files(ANU_TOTEM, "anu_totem");
        files(DRUM_SINGLE, "drum_single");
        files(TAR, "tar");
        files(WHIP, "whip");
        music(ANU_MUSIC, "music_anu_boss");
        music(MUSIC_ANU_DISC, "music_anu_disc");
        music(MUSIC_BONES, "music_bones");
        music(MUSIC_DISCOVERY, "music_discovery");
        music(MUSIC_SCARAB, "music_scarab");
        music(MUSIC_FIRST_DINOSAUR, "music_first_dinosaur");
        music(MUSIC_MATING, "music_mating_0", "music_mating_1", "music_mating_2");
        numbered(ACROCANTHOSAURUS_AMBIENT, 3);
        numbered(ACROCANTHOSAURUS_HURT, 2);
        single(ACROCANTHOSAURUS_DEATH);
        numbered(ALLOSAURUS_AMBIENT, 3);
        numbered(ALLOSAURUS_HURT, 2);
        single(ALLOSAURUS_DEATH);
        numbered(ANKYLOSAURUS_AMBIENT, 3);
        numbered(ANKYLOSAURUS_HURT, 2);
        single(ANKYLOSAURUS_DEATH);
        numbered(ARTHROPLEURA_AMBIENT, 7);
        numbered(ARTHROPLEURA_HURT, 5);
        numbered(ARTHROPLEURA_DEATH, 1);
        numbered(ARTHROPLEURA_WALK, 5);
        numbered(BRACHIOSAURUS_AMBIENT, 9);
        numbered(BRACHIOSAURUS_HURT, 1);
        numbered(BRACHIOSAURUS_DEATH, 1);
        numbered(CERATOSAURUS_AMBIENT, 3);
        numbered(CERATOSAURUS_HURT, 2);
        numbered(CERATOSAURUS_DEATH, 1);
        numbered(CITIPATI_AMBIENT, 7);
        numbered(CITIPATI_HURT, 3);
        numbered(CITIPATI_DEATH, 1);
        numbered(COMPSOGNATHUS_AMBIENT, 2);
        single(COMPSOGNATHUS_HURT);
        single(COMPSOGNATHUS_DEATH);
        numbered(CONFUCIUSORNIS_AMBIENT, 5);
        numbered(CONFUCIUSORNIS_HURT, 2);
        numbered(CONFUCIUSORNIS_DEATH, 2);
        numbered(DEINONYCHUS_AMBIENT, 3);
        single(DEINONYCHUS_HURT);
        single(DEINONYCHUS_DEATH);
        numbered(DESMATOSUCHUS_AMBIENT, 3);
        numbered(DESMATOSUCHUS_HURT, 2);
        single(DESMATOSUCHUS_DEATH);
        single(DILOPHOSAURUS_AMBIENT);
        single(DILOPHOSAURUS_HURT);
        single(DILOPHOSAURUS_DEATH);
        numbered(DIPLODOCUS_AMBIENT, 9);
        numbered(DIPLODOCUS_HURT, 4);
        numbered(DIPLODOCUS_DEATH, 1);
        numbered(DODO_AMBIENT, 2);
        numbered(DODO_HURT, 1);
        numbered(DODO_DEATH, 1);
        numbered(DRYOSAURUS_AMBIENT, 2);
        numbered(DRYOSAURUS_HURT, 2);
        numbered(DRYOSAURUS_DEATH, 2);
        numbered(EDAPHOSAURUS_AMBIENT, 7);
        numbered(EDAPHOSAURUS_HURT, 4);
        numbered(EDAPHOSAURUS_DEATH, 1);
        numbered(ELASMOTHERIUM_AMBIENT, 1);
        numbered(ELASMOTHERIUM_HURT, 1);
        numbered(ELASMOTHERIUM_DEATH, 1);
        numbered(FALCARIUS_AMBIENT, 3);
        numbered(FALCARIUS_HURT, 2);
        single(FALCARIUS_DEATH);
        single(GALLIMIMUS_AMBIENT);
        single(GALLIMIMUS_HURT);
        single(GALLIMIMUS_DEATH);
        withSubtitle(GALLIMIMUS_APRIL_FOOLS_AMBIENT, "gallimimus_ambient", "prehistoric/gallimimus_aprilfools_ambient1", "prehistoric/gallimimus_aprilfools_ambient2");
        withSubtitle(GALLIMIMUS_APRIL_FOOLS_DEATH, "gallimimus_death", "prehistoric/gallimimus_aprilfools_death");
        numbered(GASTONIA_AMBIENT, 3);
        numbered(GASTONIA_HURT, 3);
        single(GASTONIA_DEATH);
        numbered(HENODUS_AMBIENT, 3);
        numbered(HENODUS_HURT, 2);
        numbered(HENODUS_DEATH, 1);
        numbered(HYBODUS_AMBIENT, 3);
        numbered(HYBODUS_HURT, 2);
        single(HYBODUS_DEATH);
        numbered(ICHTHYOSAURUS_AMBIENT, 3);
        numbered(ICHTHYOSAURUS_HURT, 2);
        single(ICHTHYOSAURUS_DEATH);
        numbered(ICHTHYOSAURUS_AMBIENT_OUTSIDE, 2);
        files(LIOPLEURODON_AMBIENT_INSIDE, "prehistoric/mosasaurus_ambient1", "prehistoric/mosasaurus_ambient2");
        files(LIOPLEURODON_AMBIENT_OUTSIDE, "prehistoric/mosasaurus_outside1", "prehistoric/mosasaurus_outside2", "prehistoric/mosasaurus_outside3", "prehistoric/mosasaurus_outside4");
        files(LIOPLEURODON_HURT, "prehistoric/mosasaurus_hurt");
        files(LIOPLEURODON_DEATH, "prehistoric/mosasaurus_death1", "prehistoric/mosasaurus_death2");
        single(MAMMOTH_AMBIENT);
        single(MAMMOTH_HURT);
        single(MAMMOTH_DEATH);
        numbered(MEGALANIA_AMBIENT, 3);
        numbered(MEGALANIA_HURT, 2);
        numbered(MEGALANIA_DEATH, 2);
        numbered(MEGALOCEROS_AMBIENT, 2);
        numbered(MEGALOCEROS_HURT, 2);
        numbered(MEGALOCEROS_DEATH, 1);
        numbered(MEGALODON_AMBIENT, 5);
        files(MEGALODON_HURT, "prehistoric/megalodon_hurt0", "prehistoric/megalodon_hurt1");
        files(MEGALODON_HURT_OUTSIDE, "prehistoric/megalodon_hurt0_outside", "prehistoric/megalodon_hurt1_outside");
        files(MEGALODON_DEATH, "prehistoric/megalodon_hurt0_outside");
        numbered(MEGALOGRAPTUS_AMBIENT, 2);
        numbered(MEGALOGRAPTUS_HURT, 2);
        numbered(MEGALOGRAPTUS_DEATH, 1);
        numbered(MEGANEURA_AMBIENT, 2);
        numbered(MEGANEURA_HURT, 2);
        numbered(MEGANEURA_DEATH, 1);
        files(MOSASAURUS_AMBIENT_INSIDE, "prehistoric/mosasaurus_ambient1", "prehistoric/mosasaurus_ambient2");
        files(MOSASAURUS_AMBIENT_OUTSIDE, "prehistoric/mosasaurus_outside1", "prehistoric/mosasaurus_outside2", "prehistoric/mosasaurus_outside3", "prehistoric/mosasaurus_outside4");
        single(MOSASAURUS_HURT);
        numbered(MOSASAURUS_DEATH, 2);
        numbered(ORNITHOLESTES_AMBIENT, 11);
        numbered(ORNITHOLESTES_HURT, 3);
        numbered(ORNITHOLESTES_DEATH, 1);
        numbered(PACHYCEPHALOSAURUS_AMBIENT, 3);
        numbered(PACHYCEPHALOSAURUS_HURT, 2);
        single(PACHYCEPHALOSAURUS_DEATH);
        numbered(PARASAUROLOPHUS_AMBIENT, 3);
        numbered(PARASAUROLOPHUS_HURT, 2);
        single(PARASAUROLOPHUS_DEATH);
        numbered(PLATYBELODON_AMBIENT, 4);
        numbered(PLATYBELODON_HURT, 2);
        single(PLATYBELODON_DEATH);
        single(PLATYBELODON_ROAR);
        files(PLESIOSAURUS_AMBIENT_INSIDE, "prehistoric/plesiosaurus_ambient1", "prehistoric/plesiosaurus_ambient2", "prehistoric/plesiosaurus_ambient3");
        files(PLESIOSAURUS_AMBIENT_OUTSIDE, "prehistoric/plesiosaurus_ambient1", "prehistoric/plesiosaurus_ambient2", "prehistoric/plesiosaurus_ambient3");
        numbered(PLESIOSAURUS_HURT, 2);
        single(PLESIOSAURUS_DEATH);
        numbered(PTERANODON_AMBIENT, 4);
        numbered(PTERANODON_HURT, 3);
        single(PTERANODON_DEATH);
        numbered(QUAGGA_AMBIENT, 10);
        numbered(QUAGGA_HURT, 3);
        single(QUAGGA_DEATH);
        numbered(QUETZALCOATLUS_AMBIENT, 3);
        numbered(QUETZALCOATLUS_HURT, 2);
        single(QUETZALCOATLUS_DEATH);
        numbered(SARCOSUCHUS_BABY_AMBIENT, 3);
        withSubtitle(SARCOSUCHUS_BABY_HURT, "sarcosuchus_hurt", "prehistoric/sarcosuchus_baby_hurt_death");
        withSubtitle(SARCOSUCHUS_BABY_DEATH, "sarcosuchus_death", "prehistoric/sarcosuchus_baby_hurt_death");
        numbered(SARCOSUCHUS_AMBIENT, 4);
        numbered(SARCOSUCHUS_HURT, 2);
        numbered(SARCOSUCHUS_DEATH, 1);
        numbered(SAUROPELTA_AMBIENT, 3);
        numbered(SAUROPELTA_HURT, 2);
        single(SAUROPELTA_DEATH);
        numbered(SMILODON_AMBIENT, 3);
        numbered(SMILODON_HURT, 2);
        single(SMILODON_DEATH);
        withSubtitle(SMILODON_EASTER_EGG, "smilodon_ambient", "prehistoric/smilodon_easter_egg");
        withSubtitle(SPINOSAURUS_AMBIENT_RARE, "spinosaurus_ambient", "prehistoric/spinosaurus_ambient_rare");
        numbered(SPINOSAURUS_AMBIENT, 5);
        numbered(SPINOSAURUS_HURT, 2);
        single(SPINOSAURUS_DEATH);
        withSubtitle(SPINOSAURUS_EASTER_EGG, "spinosaurus_ambient", "prehistoric/spinosaurus_rare_easter_egg");
        numbered(STEGOSAURUS_AMBIENT, 3);
        single(STEGOSAURUS_HURT);
        single(STEGOSAURUS_DEATH);
        numbered(TENONTOSAURUS_AMBIENT, 4);
        numbered(TENONTOSAURUS_HURT, 3);
        single(TENONTOSAURUS_DEATH);
        single(TERROR_BIRD_AMBIENT);
        single(TERROR_BIRD_HURT);
        single(TERROR_BIRD_DEATH);
        numbered(THERIZINOSAURUS_TEEN_AMBIENT, 3);
        files(THERIZINOSAURUS_AMBIENT_RARE, "prehistoric/therizinosaurus_bellow");
        numbered(THERIZINOSAURUS_AMBIENT, 5);
        numbered(THERIZINOSAURUS_HURT, 2);
        single(THERIZINOSAURUS_DEATH);
        numbered(TIKTAALIK_AMBIENT, 4);
        numbered(TIKTAALIK_HURT, 2);
        numbered(TIKTAALIK_DEATH, 2);
        numbered(TRICERATOPS_AMBIENT, 3);
        single(TRICERATOPS_HURT);
        single(TRICERATOPS_DEATH);
        numbered(TRILOBITE_HURT, 2);
        single(TRILOBITE_DEATH);
        numbered(TYRANNOSAURUS_AMBIENT, 3);
        numbered(TYRANNOSAURUS_HURT, 2);
        single(TYRANNOSAURUS_DEATH);
        single(TYRANNOSAURUS_WEAK);
        numbered(UTAHRAPTOR_AMBIENT, 3);
        numbered(UTAHRAPTOR_HURT, 2);
        single(UTAHRAPTOR_DEATH);
        numbered(VELOCIRAPTOR_AMBIENT, 6);
        numbered(VELOCIRAPTOR_HURT, 2);
        numbered(VELOCIRAPTOR_DEATH, 1);

        //TODO: Future
        define("dilophosaurus_call", null, "prehistoric/dilophosaurus_call1", "prehistoric/dilophosaurus_call2");
        define("liopleurodon_attack", "liopleurodon_attack", "prehistoric/mosasaurus_attack1");
        define("tyrannosaurus_roar", "tyrannosaurus_roar", "prehistoric/tyrannosaurus_roar");

        checkAllDefined();
    }

    /**
     * prehistoric/id
     */
    private void single(RegistrySupplier<SoundEvent> event) {
        files(event, "prehistoric/" + event.getId().getPath());
    }

    /**
     * prehistoric/id1 to prehistoric/idN
     */
    private void numbered(RegistrySupplier<SoundEvent> event, int count) {
        String path = "prehistoric/" + event.getId().getPath();
        files(event, IntStream.rangeClosed(1, count).mapToObj(i -> path + i).toArray(String[]::new));
    }

    private void files(RegistrySupplier<SoundEvent> event, String... files) {
        withSubtitle(event, event.getId().getPath(), files);
    }

    private void withSubtitle(RegistrySupplier<SoundEvent> event, String subtitle, String... files) {
        define(event.getId().getPath(), subtitle, files);
    }

    private void music(RegistrySupplier<SoundEvent> event, String... files) {
        SoundDefinition definition = definition();
        for (String file : files) {
            definition.with(sound(FossilMod.location(file)).stream());
        }
        addDefinition(event.getId().getPath(), definition);
    }

    private void define(String id, @Nullable String subtitle, String... files) {
        SoundDefinition definition = definition();
        if (subtitle != null) {
            definition.subtitle("subtitle.fossil." + subtitle);
        }
        for (String file : files) {
            definition.with(sound(FossilMod.location(file)));
        }
        addDefinition(id, definition);
    }

    private void addDefinition(String id, SoundDefinition definition) {
        ResourceLocation location = FossilMod.location(id);
        add(location, definition);
        defined.add(location);
    }

    private void checkAllDefined() {
        List<ResourceLocation> missing = ForgeRegistries.SOUND_EVENTS.getKeys().stream().filter(key -> key.getNamespace().equals(FossilMod.MOD_ID) && !defined.contains(key)).sorted().toList();
        if (!missing.isEmpty()) {
            throw new IllegalStateException("Sound events without definition: " + missing);
        }
    }

    @Override
    public @NotNull String getName() {
        return "Fossil Sound Definitions";
    }
}

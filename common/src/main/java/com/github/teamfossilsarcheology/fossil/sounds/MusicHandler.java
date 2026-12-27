package com.github.teamfossilsarcheology.fossil.sounds;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.Music;

public class MusicHandler {

    public static void startMusic(Music music) {
        if (!Minecraft.getInstance().getMusicManager().isPlayingMusic(music)) {
            Minecraft.getInstance().getMusicManager().startPlaying(music);
        }
    }

    public static void stopMusic(Music music) {
        if (Minecraft.getInstance().getMusicManager().isPlayingMusic(music)) {
            Minecraft.getInstance().getMusicManager().stopPlaying();
        }
    }

    public static void stopMusicIfPlayerDead(Music music) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.isAlive()) {
            stopMusic(music);
        }
    }
}

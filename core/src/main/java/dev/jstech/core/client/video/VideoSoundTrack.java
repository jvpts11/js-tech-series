/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.video;

import dev.jstech.core.audio.AudioChannel;
import dev.jstech.core.client.audio.AudioEngine;
import dev.jstech.core.video.VideoIndex;
import dev.jstech.core.video.VideoSound;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleSupplier;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Plays again what was heard while a video was taken, as its pictures reach each sound's time: from the side it came
 * from, as loud as it came and as the machine it is watched on is turned up, and for as long as it was heard. A sound
 * this game has no file for is left out.
 */
final class VideoSoundTrack {

    private final AudioChannel channel;
    private final DoubleSupplier volume;
    private final List<Playing> playing = new ArrayList<>();
    @Nullable
    private VideoIndex index;
    private int next;

    /* A sound begun this long before, in milliseconds, is not begun again in its middle, unless it goes round. */
    private static final int MISSED = 250;

    VideoSoundTrack(final AudioChannel channel, final DoubleSupplier volume) {
        this.channel = channel;
        this.volume = volume;
    }

    /** Goes on from {@code time}, in milliseconds of what the video shows. */
    void from(@Nullable final VideoIndex video, final int time) {
        stop();
        index = video;
        next = 0;
        if (video == null) {
            return;
        }
        final int at = time + video.from();
        final List<VideoSound> sounds = video.sounds();
        while (next < sounds.size() && sounds.get(next).at() < at - MISSED) {
            final VideoSound sound = sounds.get(next++);
            if (sound.loops() && sound.at() + sound.lasts() > at) {
                begin(sound);
            }
        }
    }

    /** The video is at {@code time}: what begins by then begins, and what was heard no longer stops. */
    void at(final int time) {
        if (index == null) {
            return;
        }
        final int at = time + index.from();
        while (next < index.sounds().size() && index.sounds().get(next).at() <= at) {
            begin(index.sounds().get(next++));
        }
        playing.removeIf(sound -> {
            if (sound.until() > at) {
                return false;
            }
            AudioEngine.stop(sound.instance());
            return true;
        });
    }

    void stop() {
        playing.forEach(sound -> AudioEngine.stop(sound.instance()));
        playing.clear();
        index = null;
    }

    private void begin(final VideoSound sound) {
        final ResourceLocation file = ResourceLocation.tryParse(sound.sound());
        final SoundInstance instance = file == null ? null : AudioEngine.playFile(file, channel,
                () -> volume.getAsDouble() * sound.volume(), sound.pitch(), sound.side(), sound.loops());
        if (instance != null) {
            playing.add(new Playing(instance, sound.at() + sound.lasts()));
        }
    }

    /* A sound playing, and until when in the video. */
    private record Playing(SoundInstance instance, int until) {
    }
}

/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.audio;

import dev.jstech.core.audio.SoundKey;
import dev.jstech.core.moving.MovingStructures;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.sound.sampled.AudioFormat;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A running sound the director keeps: it fades in when it starts, follows the volume and pitch its source asks for,
 * is muffled by the walls in the way, and fades out rather than stopping dead when it is no longer wanted.
 *
 * <p>A piece of music that has a place to be in starts there: its stream is read ahead to that place, off the game's
 * thread as the game opens its files, the place wrapped round the file's length as the loop wraps it.
 */
final class LoopSoundInstance extends AbstractTickableSoundInstance {

    private final SoundKey sound;
    /* Heard all round its listener, from no place: it stands on them, where the game plays a sound of no place. */
    private final boolean around;
    /* Where in the sound it starts, in milliseconds from its beginning: none for its beginning. */
    private final long startMs;
    private Vec3 place;
    private float wantedVolume;
    private float wantedPitch;
    private float muffle = 1.0F;
    private boolean leaving;

    /** How far the volume moves toward what is wanted in one tick, as a share of the way. */
    private static final float EASE = 0.15F;
    /** Below this the sound is as good as silent, and a sound on its way out stops. */
    private static final float SILENT = 0.002F;
    /** How much of a stream is read ahead in one go on the way to where a sound starts. */
    private static final int AHEAD = 1 << 16;
    /* How long each file a loop has been joined in played, read once from its bytes. */
    private static final Map<ResourceLocation, Long> LENGTHS = new ConcurrentHashMap<>();

    /**
     * A sound running from {@code place}, as its source gives it: a place among a moving structure's blocks is
     * followed every tick to where the structure carries it; or, {@code around}, heard all round its listener from
     * no place at all; heard from {@code startMs} into it, or from its beginning for none.
     */
    LoopSoundInstance(final SoundKey sound, final Vec3 place, final float volume, final float pitch,
                      final boolean around, final long startMs) {
        super(sound.event().get(), sound.spec().channel().source(), SoundInstance.createUnseededRandom());
        this.sound = sound;
        this.around = around;
        this.startMs = startMs;
        this.looping = true;
        this.delay = 0;
        this.attenuation = around ? SoundInstance.Attenuation.NONE : SoundInstance.Attenuation.LINEAR;
        this.relative = around;
        this.volume = 0.0F;
        this.pitch = pitch;
        this.place = place;
        follow();
        this.wantedVolume = volume;
        this.wantedPitch = pitch;
    }

    /** The sound it plays. */
    SoundKey sound() {
        return sound;
    }

    /** What its source asks for now: where it is, how loud and how high. */
    void retarget(final Vec3 at, final float volume, final float pitch) {
        this.place = at;
        this.wantedVolume = volume;
        this.wantedPitch = pitch;
        this.leaving = false;
    }

    /** How much of it gets through the walls between it and the listener now. */
    float muffled() {
        return muffle;
    }

    /** How much of it gets through the walls between it and the listener. */
    void muffle(final float share) {
        this.muffle = share;
    }

    /** Fades it out; it stops by itself once it is silent. */
    void leave() {
        this.leaving = true;
    }

    /** Whether it is on its way out. */
    boolean leaving() {
        return leaving;
    }

    /** Whether it has finished, faded out or dropped by the game, and so needs starting again to be heard. */
    boolean finished() {
        return isStopped();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public CompletableFuture<AudioStream> getStream(final SoundBufferLibrary buffers, final Sound played,
                                                    final boolean looping) {
        final CompletableFuture<AudioStream> opened = buffers.getStream(played.getPath(), looping);
        if (startMs <= 0L) {
            return opened;
        }
        return opened.thenApplyAsync(stream -> readAhead(stream, played.getPath()), Util.nonCriticalIoPool());
    }

    /* The stream moved on to where the sound has got to, wrapped round the file's length as the loop wraps it. */
    private AudioStream readAhead(final AudioStream stream, final ResourceLocation file) {
        final long length = LENGTHS.computeIfAbsent(file, LoopSoundInstance::lengthOf);
        if (length <= 0L) {
            return stream;
        }
        final AudioFormat format = stream.getFormat();
        final int frame = Math.max(1, format.getFrameSize());
        long left = (long) ((startMs % length) / 1000.0 * format.getSampleRate()) * frame;
        try {
            while (left > 0L) {
                final ByteBuffer got = stream.read((int) Math.min(left, AHEAD));
                if (got == null || !got.hasRemaining()) {
                    break;
                }
                left -= got.remaining();
            }
        } catch (final IOException unreadable) {
            // A stream that cannot be read ahead plays from wherever it got to.
        }
        return stream;
    }

    /* How long the file plays, in milliseconds, or nothing known for a file that cannot be read. */
    private static long lengthOf(final ResourceLocation file) {
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(file)) {
            return OggLength.millis(in.readAllBytes());
        } catch (final IOException unreadable) {
            return OggLength.UNKNOWN;
        }
    }

    @Override
    public void tick() {
        follow();
        final float target = leaving ? 0.0F : wantedVolume * muffle;
        volume += (target - volume) * EASE;
        pitch += (wantedPitch - pitch) * EASE;
        if (leaving && volume < SILENT) {
            stop();
        }
    }

    /* Stands where its place is in the world now; heard all round, on its listener. */
    private void follow() {
        if (this.around) {
            this.x = 0;
            this.y = 0;
            this.z = 0;
            return;
        }
        final Level level = Minecraft.getInstance().level;
        final Vec3 at = level == null ? this.place : MovingStructures.inWorld(level, this.place);
        this.x = at.x;
        this.y = at.y;
        this.z = at.z;
    }
}

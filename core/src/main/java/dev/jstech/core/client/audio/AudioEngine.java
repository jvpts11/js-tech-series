/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.audio;

import dev.jstech.core.audio.AudioChannel;
import dev.jstech.core.audio.ChordSoundPayload;
import dev.jstech.core.audio.CueSoundPayload;
import dev.jstech.core.audio.FrequencyResponse;
import dev.jstech.core.audio.SoundContext;
import dev.jstech.core.audio.SoundCue;
import dev.jstech.core.audio.SoundCues;
import dev.jstech.core.audio.SoundKey;
import dev.jstech.core.audio.SoundKeys;
import dev.jstech.core.audio.SoundSpace;
import dev.jstech.core.audio.StereoSide;
import dev.jstech.core.audio.ToneSoundPayload;
import dev.jstech.core.audio.pcm.IPcmOpener;
import dev.jstech.core.audio.pcm.MixSource;
import dev.jstech.core.audio.pcm.ResponseFilter;
import dev.jstech.core.audio.pcm.StereoSelect;
import dev.jstech.core.audio.pcm.SynthSource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.DoubleSupplier;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * How a client plays the series' sounds itself: a program answering a click, a screen opening, a tune a program
 * plays, a recording from a disk. Whatever the server plays arrives here too when it belongs to the interface or is
 * made as it plays. Everything goes to one sink, which is the game's sound manager outside a test and a recording one
 * inside it.
 */
public final class AudioEngine {

    private static final IAudioSink GAME = new GameAudioSink();
    /** The notes playing in each voice the server named, which it may stop; touched on the client's thread only. */
    private static final Map<String, List<SoundInstance>> VOICES = new HashMap<>();

    private static volatile IAudioSink sink = GAME;

    private AudioEngine() {
    }

    /** Plays a sound of the interface, from the player's own screen, as loud and as high as it was recorded. */
    public static void playOnScreen(final SoundKey sound) {
        playOnScreen(sound, 1.0F, 1.0F);
    }

    /**
     * Plays a sound of the interface from the player's own screen.
     *
     * @throws IllegalArgumentException when the sound belongs to the world, or is made as it plays
     */
    public static void playOnScreen(final SoundKey sound, final float volume, final float pitch) {
        if (sound.spec().made()) {
            throw new IllegalArgumentException(sound.id() + " is made as it plays, so it is played from samples");
        }
        requireSpace(sound, SoundSpace.INTERFACE);
        sink.play(SimpleSoundInstance.forUI(sound.event().get(), pitch, volume));
    }

    /**
     * Plays the declared sound of the world {@code sound} from the point {@code (x, y, z)} on this client alone, in its
     * channel: for a moment only the player's game knows, as a machine's moving parts reach a point of their drawn
     * work. What the server plays reaches every player near; this reaches the one whose game drew it.
     */
    public static void playAt(final SoundKey sound, final double x, final double y, final double z,
                              final float volume, final float pitch) {
        if (sound.spec().made()) {
            throw new IllegalArgumentException(sound.id() + " is made as it plays, so it is played from samples");
        }
        requireSpace(sound, SoundSpace.WORLD);
        sink.play(new SimpleSoundInstance(sound.event().get(), sound.spec().channel().source(), volume, pitch,
                SoundInstance.createUnseededRandom(), x, y, z));
    }

    /** Plays the declared sound of the interface with that id, as the server asked; an unknown id is ignored. */
    public static void playOnScreen(final ResourceLocation id, final float volume, final float pitch) {
        final SoundKey sound = SoundKeys.find(id);
        if (sound != null && !sound.spec().made() && sound.spec().space() == SoundSpace.INTERFACE) {
            playOnScreen(sound, volume, pitch);
        }
    }

    /**
     * Plays samples as a declared sound made as it plays, from that point in the world: a speaker playing a
     * recording, a machine's chime. A stereo recording is heard in mono, which is how a sound is placed in the world.
     *
     * @return the sound as it plays, which {@link #stop} stops before its end
     * @throws IllegalArgumentException when the sound is not a sound of the world made as it plays
     */
    public static SoundInstance playMade(final SoundKey sound, final IPcmOpener samples, final double x,
                                         final double y, final double z, final float volume) {
        requireMade(sound);
        requireSpace(sound, SoundSpace.WORLD);
        final SoundInstance playing = new MadeSoundInstance(sound, samples, volume, false, x, y, z);
        sink.play(playing);
        return playing;
    }

    /**
     * Plays samples as {@link #playMade} does, for a sound that may be carried about while it plays, which
     * {@link #move} takes to another place without starting it again.
     *
     * @throws IllegalArgumentException when the sound is not a sound of the world made as it plays
     */
    public static SoundInstance playCarried(final SoundKey sound, final IPcmOpener samples, final double x,
                                            final double y, final double z, final float volume) {
        requireMade(sound);
        requireSpace(sound, SoundSpace.WORLD);
        final SoundInstance playing = new CarriedSoundInstance(sound, samples, volume, x, y, z);
        sink.play(playing);
        return playing;
    }

    /** Takes a sound {@link #playCarried} started to that point of the world; it goes on playing. */
    public static void move(final SoundInstance sound, final double x, final double y, final double z) {
        if (sound instanceof CarriedSoundInstance carried) {
            carried.moveTo(x, y, z);
        }
    }

    /**
     * Plays samples as a declared sound made as it plays, from the player's own screen.
     *
     * @return the sound as it plays, which {@link #stop} stops before its end
     * @throws IllegalArgumentException when the sound is not a sound of the interface made as it plays
     */
    public static SoundInstance playMadeOnScreen(final SoundKey sound, final IPcmOpener samples, final float volume) {
        requireMade(sound);
        requireSpace(sound, SoundSpace.INTERFACE);
        final SoundInstance playing = new MadeSoundInstance(sound, samples, volume, true, 0, 0, 0);
        sink.play(playing);
        return playing;
    }

    /**
     * Synthesises the notes the server sent; a sound this client does not know as one made as it plays is ignored.
     * Notes played in a voice are kept by it, so the server can stop them when another sound takes the voice.
     */
    public static void playTones(final ToneSoundPayload payload) {
        final SoundKey sound = SoundKeys.find(payload.sound());
        if (sound == null || !sound.spec().made() || payload.tones().isEmpty()) {
            return;
        }
        final IPcmOpener notes = () -> new SynthSource(payload.tones());
        SoundInstance playing = null;
        if (payload.onScreen() && sound.spec().space() == SoundSpace.INTERFACE) {
            playing = playMadeOnScreen(sound, notes, 1.0F);
        } else if (!payload.onScreen() && sound.spec().space() == SoundSpace.WORLD) {
            playing = playMade(sound, notes, payload.x(), payload.y(), payload.z(), 1.0F);
        }
        if (playing != null) {
            keepIn(payload.voice(), playing);
        }
    }

    /**
     * Synthesises the lines of notes the server sent and mixes them into one sound from the point it names, kept in
     * its voice as {@link #playTones} keeps one line; a sound this client does not know as one of the world made as it
     * plays is ignored.
     */
    public static void playChord(final ChordSoundPayload payload) {
        final SoundKey sound = SoundKeys.find(payload.sound());
        if (sound == null || !sound.spec().made() || sound.spec().space() != SoundSpace.WORLD
                || payload.parts().isEmpty() || payload.parts().stream().anyMatch(List::isEmpty)) {
            return;
        }
        final IPcmOpener notes = () -> new MixSource(payload.parts().stream().map(SynthSource::new).toList());
        keepIn(payload.voice(), playMade(sound, notes, payload.x(), payload.y(), payload.z(), 1.0F));
    }

    /** Stops the notes playing in that voice, another sound having taken it; nothing happens when none play. */
    public static void stopVoice(final String voice) {
        final List<SoundInstance> sounds = VOICES.remove(voice);
        if (sounds != null) {
            sounds.forEach(AudioEngine::stop);
        }
    }

    /** Whether notes are still playing in that voice, for a test. */
    public static boolean voicePlaying(final String voice) {
        final List<SoundInstance> sounds = VOICES.get(voice);
        return sounds != null && sounds.stream().anyMatch(AudioEngine::isPlaying);
    }

    /**
     * Plays what a cue the server raised is bound to here; an unknown cue, or one bound to nothing, is silent. It
     * hands nothing back, so the server's network code, which calls it, never names a class only a client has.
     */
    public static void playCue(final CueSoundPayload payload) {
        final SoundCue cue = SoundCues.find(payload.cue());
        if (cue != null && payload.onScreen() == (cue.space() == SoundSpace.INTERFACE)) {
            playCue(cue, payload.context(), payload.x(), payload.y(), payload.z(), payload.volume(), payload.pitch(),
                    payload.side(), payload.response());
        }
    }

    /**
     * Plays the sound a cue is bound to on this client for that context: from that point for a cue of the world, from
     * the player's own screen for one of the interface. A sound the series did not declare plays in the cue's
     * channel; a cue bound to nothing for that context, or to a sound made as it plays, is silent.
     *
     * @return the sound as it plays, or null when the cue is silent
     */
    @Nullable
    public static SoundInstance playCue(final SoundCue cue, final SoundContext context, final double x,
                                        final double y, final double z, final float volume, final float pitch) {
        return playCue(cue, context, x, y, z, volume, pitch, StereoSide.BOTH, FrequencyResponse.FULL);
    }

    /**
     * Plays {@code cue} out of a speaker that plays {@code side} of a stereo recording and reproduces what
     * {@code response} lets it. A declared sound that is a stereo recording, or one such a speaker changes, is read
     * from its file and played as it is read, one channel at the point; anything else plays as the game plays it.
     */
    public static SoundInstance playCue(final SoundCue cue, final SoundContext context, final double x,
                                        final double y, final double z, final float volume, final float pitch,
                                        final StereoSide side, final FrequencyResponse response) {
        final String picked = SoundCueBindings.of(cue).pick(context);
        final ResourceLocation id = picked == null ? null : ResourceLocation.tryParse(picked);
        final SoundKey declared = id == null ? null : SoundKeys.find(id);
        if (id == null || declared != null && declared.spec().made()) {
            return null;
        }
        final boolean screen = cue.space() == SoundSpace.INTERFACE;
        // Through a device that changes it, a cue is read from its file and played as it is read: from a speaker in
        // the world, or from inside the player's own helmet, a radio's.
        if (declared != null && (screen ? !response.full()
                : declared.spec().stereo() || side != StereoSide.BOTH || !response.full())) {
            final SoundInstance recorded = new MadeSoundInstance(declared,
                    () -> ResponseFilter.of(StereoSelect.of(RecordingFiles.open(declared), side), response),
                    volume, screen, screen ? 0 : x, screen ? 0 : y, screen ? 0 : z);
            sink.play(recorded);
            return recorded;
        }
        final AudioChannel channel = declared != null ? declared.spec().channel() : cue.channel();
        final SoundInstance sound = ScaledSoundInstance.of(new SimpleSoundInstance(id, channel.source(), volume, pitch,
                SoundInstance.createUnseededRandom(), false, 0,
                screen ? SoundInstance.Attenuation.NONE : SoundInstance.Attenuation.LINEAR,
                screen ? 0 : x, screen ? 0 : y, screen ? 0 : z, screen), channel.id().toString());
        sink.play(sound);
        return sound;
    }

    /**
     * Plays one of the game's sound files by its own name from the player's screen, as a video plays again what was
     * heard when it was taken.
     *
     * @param channel  what the player sets its volume by
     * @param loudness how loud it is, from 0 to 1, asked again as it plays
     * @param side     where on the screen it comes from: -1 the left, 1 the right
     * @param loops    whether it goes round until it is stopped
     * @return the sound as it plays, or null when this game has no file by that name
     */
    @Nullable
    public static SoundInstance playFile(final ResourceLocation file, final AudioChannel channel,
                                         final DoubleSupplier loudness, final float pitch, final float side,
                                         final boolean loops) {
        if (!FileSoundInstance.has(file)) {
            return null;
        }
        final SoundInstance sound = ScaledSoundInstance.of(new FileSoundInstance(file, channel.source(), loudness,
                pitch, side, loops), channel.id().toString());
        sink.play(sound);
        return sound;
    }

    /** Plays a sound once from the player's own screen for them to recognise it, even one they turned off. */
    public static SoundInstance preview(final ResourceLocation id) {
        final SoundInstance sound = new PreviewSoundInstance(id);
        sink.play(sound);
        return sound;
    }

    /** Stops a sound this engine started. */
    public static void stop(final SoundInstance sound) {
        // A made sound whose stream is still being opened would start again once it is; its stream ends instead.
        if (sound instanceof MadeSoundInstance made) {
            made.stop();
        }
        sink.stop(sound);
    }

    /** Whether a sound this engine started is still being heard. */
    public static boolean isPlaying(final SoundInstance sound) {
        return sink.active(sound);
    }

    /** Starts a sound the engine's own parts made, the director's running sounds, through the same sink. */
    static void play(final SoundInstance sound) {
        sink.play(sound);
    }

    /** Sends everything to that sink instead of the game's, for a test; {@link #restoreSink()} puts the game's back. */
    public static void useSink(final IAudioSink testSink) {
        sink = testSink;
    }

    /** Puts the game's own sound manager back as the sink. */
    public static void restoreSink() {
        sink = GAME;
    }

    /* Keeps a sound in the voice it plays in, for the server to stop it by; one played in no voice is let play. */
    private static void keepIn(final String voice, final SoundInstance playing) {
        if (voice.isEmpty()) {
            return;
        }
        VOICES.values().removeIf(sounds -> {
            sounds.removeIf(one -> !isPlaying(one));
            return sounds.isEmpty();
        });
        VOICES.computeIfAbsent(voice, named -> new ArrayList<>()).add(playing);
    }

    private static void requireMade(final SoundKey sound) {
        if (!sound.spec().made()) {
            throw new IllegalArgumentException(sound.id() + " plays its own files, not samples it is handed");
        }
    }

    private static void requireSpace(final SoundKey sound, final SoundSpace space) {
        if (sound.spec().space() != space) {
            throw new IllegalArgumentException(sound.id() + " is a sound of the "
                    + sound.spec().space().name().toLowerCase(Locale.ROOT) + ", not of the "
                    + space.name().toLowerCase(Locale.ROOT));
        }
    }
}

/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

/**
 * A sound heard while a video was taken: which one, when, how loud it came and from which side. The video keeps no
 * recording of it, as whoever watches has the game's own sounds and hears it played again.
 *
 * @param at     when it began, in milliseconds from the video's first picture
 * @param sound  the game's name for its file, as {@code minecraft:step/stone1}
 * @param volume how loud it came where the video was taken, from 0 to 1
 * @param pitch  how high it was played, 1 for as it was made
 * @param side   where it came from: -1 for the left, 1 for the right, 0 for before or behind
 * @param lasts  how long it was heard for, in milliseconds
 * @param loops  whether it was played over and over for that long, as a machine's hum is
 */
public record VideoSound(int at, String sound, float volume, float pitch, float side, int lasts, boolean loops) {

    /** The longest name of a sound a video keeps. */
    public static final int MOST_NAME = 128;

    private static final float FINE = 100.0F;
    private static final float LEAST_PITCH = 0.1F;
    private static final float MOST_PITCH = 4.0F;

    public VideoSound {
        at = Math.max(0, at);
        sound = sound == null || sound.length() > MOST_NAME ? "" : sound;
        volume = Float.isFinite(volume) ? Math.max(0.0F, Math.min(1.0F, volume)) : 0.0F;
        pitch = Float.isFinite(pitch) ? Math.max(LEAST_PITCH, Math.min(MOST_PITCH, pitch)) : 1.0F;
        side = Float.isFinite(side) ? Math.max(-1.0F, Math.min(1.0F, side)) : 0.0F;
        lasts = Math.max(1, lasts);
    }

    /** The same sound begun at {@code when} and heard for {@code howLong}. */
    public VideoSound heard(final int when, final int howLong) {
        return new VideoSound(when, sound, volume, pitch, side, howLong, loops);
    }

    /** The same sound in a video shown {@code times} slower than it was taken: later, longer and lower. */
    public VideoSound slower(final int times) {
        return new VideoSound(at * times, sound, volume, pitch / times, side, lasts * times, loops);
    }

    void write(final DataOutput out) throws IOException {
        out.writeInt(at);
        out.writeUTF(sound);
        out.writeByte(Math.round(volume * FINE));
        out.writeShort(Math.round(pitch * FINE));
        out.writeByte(Math.round(side * FINE));
        out.writeInt(loops ? -lasts : lasts);
    }

    static VideoSound read(final DataInput in) throws IOException {
        final int at = in.readInt();
        final String sound = in.readUTF();
        final float volume = in.readByte() / FINE;
        final float pitch = in.readShort() / FINE;
        final float side = in.readByte() / FINE;
        final int lasts = in.readInt();
        return new VideoSound(at, sound, volume, pitch, side, Math.abs(lasts), lasts < 0);
    }
}

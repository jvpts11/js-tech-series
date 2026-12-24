/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.audio;

/**
 * How many sounds made as they play a machine's programs may start, so a program that asks for one in a loop costs
 * the players round it no more than one that plays a tune. Every one of them is sent to each player who hears it and
 * cuts off the one before, and a fast machine asks for hundreds in a tick, none of which is heard.
 *
 * <p>The speaker in the case takes one beep a tick. A tune is paid for by its notes, out of an allowance that comes
 * back with time: any tune at all plays while there is some left, however long, and the next one waits for what it
 * took to come back.
 *
 * <p>This class is pure and carries no Minecraft dependency.
 */
final class SoundAllowance {

    /* The tick of the last beep, and the notes left at the tick they were last counted. */
    private long beepAt = Long.MIN_VALUE;
    private long left = MOST_NOTES;
    private long countedAt;

    /** The most notes the allowance holds. */
    static final long MOST_NOTES = 4_096L;
    /** The notes that come back each tick. */
    static final long NOTES_A_TICK = 100L;
    /** What each part of a tune costs at the least, a line of its own to every player, however short it is. */
    static final int LEAST_A_PART = 64;

    /** Whether a beep asked for in tick {@code now} is played: the first of the tick. */
    boolean beep(final long now) {
        if (now == beepAt) {
            return false;
        }
        beepAt = now;
        return true;
    }

    /** Whether a tune of {@code notes} notes in {@code parts} parts, asked for in tick {@code now}, is played. */
    boolean tune(final long now, final int parts, final int notes) {
        left = Math.min(MOST_NOTES, left + Math.max(0L, now - countedAt) * NOTES_A_TICK);
        countedAt = now;
        if (left <= 0L) {
            return false;
        }
        left -= Math.max(notes, (long) parts * LEAST_A_PART);
        return true;
    }
}

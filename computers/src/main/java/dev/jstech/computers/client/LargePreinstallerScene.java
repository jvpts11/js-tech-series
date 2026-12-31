/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

/**
 * Where the Large Preinstaller stands in its job (computers/docs/design/survival.md), as the loop of its approved mock
 * has it, each moment a share of that loop: the shutter up by 0.04, the machine out by 0.11, the head down on it by
 * 0.16 and plugged in from 0.19 to 0.81, the disc on its way to the reader until 0.34, the writing from 0.20 to 0.79,
 * and everything back where it was by the end. Of the writing each of the three takes its own share, one after the
 * other; nothing is read off the disc before it is in the reader. Pure.
 *
 * @param working   whether it has a job
 * @param shutter   how far the shutter is up, 0 shut to 1
 * @param out       how far the machine is out, 0 in the housing to 1 between the towers
 * @param lowerHead how far the head is down, 0 to 1
 * @param plugged   how far it is in, 0 to 1 plugged
 * @param docked    whether the head is plugged in and the console says what it writes
 * @param fetched   how far the lift is on its way to the disc's shelf, 0 to 1
 * @param lowered   how far it is from the shelf down to the reader, 0 to 1
 * @param reading   whether the reader reads the disc
 * @param firmware  how much of the firmware is written, 0 to 1
 * @param system    how much of the system
 * @param programs  how much of the programs
 * @param done      whether all of it is written and the head is on its way back
 */
record LargePreinstallerScene(boolean working, float shutter, float out, float lowerHead, float plugged,
                              boolean docked, float fetched, float lowered, boolean reading, float firmware,
                              float system, float programs, boolean done) {

    /** With no job: the shutter shut, the head up, the disc on its shelf. */
    static final LargePreinstallerScene IDLE = new LargePreinstallerScene(false, 0, 0, 0, 0, false, 0, 0, false, 0, 0,
            0, false);
    private static final float HALF = 0.5F;
    private static final float WRITE_FROM = 0.20F;
    private static final float WRITE_TO = 0.79F;
    /* When the disc is in the reader. */
    private static final float DISC_IN = 0.35F;
    private static final float DONE_TO = 0.93F;
    private static final float NEARLY = 0.98F;
    /* The least of the writing one of the three is shown to take, and what rounding leaves of one there is none of. */
    private static final float LEAST = 0.25F;
    private static final float NOTHING = 0.002F;

    /**
     * The scene {@code a} of the way through a job of whose writing the firmware is {@code firmwareShare} and the
     * system {@code systemShare}, the rest programs.
     */
    static LargePreinstallerScene at(final float a, final float firmwareShare, final float systemShare) {
        final boolean coming = a < HALF;
        // A small system beside a large firmware is still seen being written.
        final float firmwarePart = seen(firmwareShare);
        final float osPart = seen(systemShare);
        final float programsPart = seen(1 - firmwareShare - systemShare);
        final float read = osPart + programsPart;
        final boolean disc = read > 0;
        final float firmwareTo = WRITE_FROM + (WRITE_TO - WRITE_FROM) * firmwarePart
                / Math.max(firmwarePart + read, NOTHING);
        // The disc is on its way while the firmware is written; what is read off it waits for it.
        final float readFrom = disc ? Math.min(Math.max(DISC_IN, firmwareTo), WRITE_TO) : WRITE_TO;
        final float systemPart = disc ? osPart / read : 0;
        final float systemTo = readFrom + (WRITE_TO - readFrom) * systemPart;
        final boolean back = a >= WRITE_TO;
        return new LargePreinstallerScene(true,
                coming ? ease(a, 0, 0.04F) : 1 - ease(a, 0.96F, 1),
                coming ? ease(a, 0.03F, 0.11F) : 1 - ease(a, 0.89F, 0.97F),
                coming ? ease(a, 0.11F, 0.16F) : 1 - ease(a, 0.84F, 0.89F),
                coming ? ease(a, 0.16F, 0.19F) : 1 - ease(a, 0.81F, 0.84F),
                a >= 0.19F && a < 0.81F,
                !disc ? 0 : back ? 1 - ease(a, 0.90F, 0.97F) : ease(a, 0.20F, 0.25F),
                !disc ? 0 : back ? 1 - ease(a, 0.80F, 0.87F) : ease(a, 0.27F, 0.34F),
                disc && a >= readFrom && a < WRITE_TO,
                firmwareShare <= 0 ? 0 : ease(a, WRITE_FROM, Math.max(firmwareTo, WRITE_FROM + 1e-4F)),
                systemPart <= 0 ? 0 : straight(a, readFrom, systemTo),
                !disc || systemPart >= 1 ? 0 : straight(a, systemTo, WRITE_TO),
                a >= WRITE_TO && a < DONE_TO);
    }

    /** Whether the disc is off its shelf. */
    boolean discOut() {
        return fetched > NEARLY || lowered > 1 - NEARLY;
    }

    /** Whether it is in the reader. */
    boolean discIn() {
        return lowered > NEARLY;
    }

    /* How much of the writing something of {@code share} of it is shown to take: none, or enough to be seen. */
    private static float seen(final float share) {
        return share <= NOTHING ? 0 : Math.max(share, LEAST);
    }

    /* How far a move from {@code from} to {@code to} has gone at {@code a}, eased in and out. */
    private static float ease(final float a, final float from, final float to) {
        return (float) (0.5 - 0.5 * Math.cos(Math.PI * straight(a, from, to)));
    }

    private static float straight(final float a, final float from, final float to) {
        return Math.clamp((a - from) / (to - from), 0, 1);
    }
}

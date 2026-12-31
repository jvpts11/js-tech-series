/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import java.util.Arrays;
import net.minecraft.util.Mth;

/**
 * How the bays of a module are seen to move, on the client: each comes out and goes back in rather than jumps, one seen
 * for the first time stands as it is, and a disk's lamp blinks for a moment once its sled is home, as the disk wakes,
 * or when its sled will not come out.
 */
public final class BayRide {

    /* How far out each bay is, 0 home to 1, when it was last looked at, and until when its lamp blinks. */
    private final double[] out;
    private final double[] seenAt;
    private final double[] blinksUntil;

    private static final double SECONDS = 0.45;
    private static final double WAKES = 1.2;
    private static final double REFUSES = 1.6;
    private static final double BLINKS_A_SECOND = 6.0;
    private static final double NEVER = Double.NEGATIVE_INFINITY;

    BayRide(final int bays) {
        this.out = new double[bays];
        this.seenAt = new double[bays];
        this.blinksUntil = new double[bays];
        Arrays.fill(seenAt, NEVER);
        Arrays.fill(blinksUntil, NEVER);
    }

    /** How far out bay {@code bay} is seen at {@code seconds} of the client's clock, 0 to 1, {@code open} or not. */
    public float at(final int bay, final boolean open, final double seconds) {
        final double wanted = open ? 1.0 : 0.0;
        if (seenAt[bay] == NEVER) {
            out[bay] = wanted;
        } else if (out[bay] != wanted) {
            final double step = Math.max(0.0, seconds - seenAt[bay]) / SECONDS;
            out[bay] = open ? Math.min(wanted, out[bay] + step) : Math.max(wanted, out[bay] - step);
            if (out[bay] == 0.0) {
                blinksUntil[bay] = seconds + WAKES;
            }
        }
        seenAt[bay] = seconds;
        return (float) Mth.smoothstep(out[bay]);
    }

    /** Its lamp says that bay {@code bay} will not come out now. */
    void refuse(final int bay, final double seconds) {
        if (bay >= 0 && bay < blinksUntil.length) {
            blinksUntil[bay] = seconds + REFUSES;
        }
    }

    /** Whether the lamp of bay {@code bay} is blinking at {@code seconds}, home and saying something. */
    public boolean blinks(final int bay, final double seconds) {
        return seconds < blinksUntil[bay];
    }

    /** Whether a blinking lamp is lit at {@code seconds}. */
    public static boolean lit(final double seconds) {
        return (long) Math.floor(seconds * BLINKS_A_SECOND) % 2 == 0;
    }
}

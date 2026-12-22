/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

/**
 * How coarsely each picture of a video is kept, so the whole comes to about so many bits a second however much moves
 * in it: what the last picture of its kind took says what this one will take at each coarseness.
 */
final class RateKeeper {

    /* The finest and the coarsest it goes: nobody sees finer, and past the other there is no picture left to see. */
    private static final int FINEST = 14;
    private static final int MOST = 44;
    private static final int FIRST = 28;
    /* How much coarser or finer a picture may be than the last, so the whole does not pulse. */
    private static final int CHANGE = 3;
    /* Over how long what was overspent, or saved, is made even. */
    private static final double EVEN_OUT = 1.0;
    /* How many times a moving picture's share one drawn whole may take. */
    private static final double WHOLE = 6.0;

    private final double bitsASecond;
    private double owed;
    private int coarseness = FIRST;
    private boolean began;

    RateKeeper(final int bitsASecond) {
        this.bitsASecond = bitsASecond;
    }

    /** How coarsely the next picture, shown for {@code seconds}, is kept. */
    int next(final double seconds, final boolean whole) {
        owed = Math.max(-bitsASecond, Math.min(bitsASecond, owed + bitsASecond * seconds));
        return whole && began ? Math.max(FINEST, coarseness - 1) : coarseness;
    }

    /** What it came to, in bits; {@code used} is the coarseness it was kept at. */
    void came(final int bits, final double seconds, final boolean whole, final int used) {
        owed -= bits;
        final double share = Math.max(bitsASecond * seconds * 0.1, bitsASecond * seconds
                + owed * Math.min(1.0, seconds / EVEN_OUT));
        // Twice the bits is six steps finer.
        final double off = 6.0 * Math.log(Math.max(64, bits) / (whole ? share * WHOLE : share)) / Math.log(2.0);
        final int change = began ? CHANGE : 2 * CHANGE;
        coarseness = (int) Math.max(FINEST, Math.min(MOST,
                Math.round(used + Math.max(-change, Math.min(change, off * (whole ? 1.0 : 0.5))))));
        began = true;
    }
}

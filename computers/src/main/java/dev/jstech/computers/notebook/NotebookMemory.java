/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

/**
 * A notebook's memory as it leaves the factory (computers/docs/design/new-parts.md): soldered on its board or in its
 * processor's package, so nothing of it swaps, or in modules in its seats, which take its era's SO-DIMMs.
 *
 * <p>Pure: no part of the game.
 *
 * @param soldered   whether it is soldered or in the package, with no seat
 * @param shippedMb  how much it comes with, in megabytes
 * @param seats      how many module seats it has; none when soldered
 */
public record NotebookMemory(boolean soldered, int shippedMb, int seats) {

    public NotebookMemory {
        if (shippedMb <= 0) {
            throw new IllegalArgumentException("a notebook comes with some memory; got " + shippedMb);
        }
        if (soldered != (seats == 0) || seats < 0 || seats > 2) {
            throw new IllegalArgumentException("soldered memory has no seat, modules one or two; got " + seats);
        }
    }

    /** Memory soldered on the board or in the package, {@code mb} of it. */
    public static NotebookMemory soldered(final int mb) {
        return new NotebookMemory(true, mb, 0);
    }

    /** Memory in {@code seats} module seats, {@code mb} of it filled at the factory. */
    public static NotebookMemory modules(final int mb, final int seats) {
        return new NotebookMemory(false, mb, seats);
    }
}

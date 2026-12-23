/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

/**
 * The context window a language model is loaded with: as much of the longest it takes as the machine has memory for, as
 * the real programs that serve them do. A model found in a chest comes with its whole window, which few machines hold;
 * it loads all the same and remembers less of a conversation there (computers/docs/design/ai.md).
 */
public final class SpokenWindow {

    /** The shortest window worth loading one with: a question, its answer and what both are about. */
    public static final long LEAST = 4_096L;

    private SpokenWindow() {
    }

    /**
     * The window {@code model} is loaded with where {@code freeVram} bytes of video memory and {@code freeMemory} of
     * system memory are free, or 0 when not even the shortest fits. The window grows into the video memory the weights
     * leave; where the weights spill out of it, or there is none, into half of the memory they leave, so the machine
     * keeps some for whatever else it runs.
     */
    public static long fitted(final ModelFile model, final long freeVram, final long freeMemory) {
        final long least = Math.min(LEAST, model.window());
        final Offload shortest = Offload.place(bytes(model, least), freeVram, freeMemory);
        if (shortest == null) {
            return 0L;
        }
        final long room = !shortest.spilled() ? freeVram
                : freeVram + shortest.memoryBytes() + (freeMemory - shortest.memoryBytes()) / 2L;
        long fits = least;
        long past = model.window() + 1L;
        // What it takes grows with the window, so the longest that fits is found by halving.
        while (past - fits > 1L) {
            final long middle = fits + (past - fits) / 2L;
            if (bytes(model, middle) <= room) {
                fits = middle;
            } else {
                past = middle;
            }
        }
        return fits;
    }

    /** What it takes loaded with a window of {@code window} tokens: its weights and the window's own. */
    public static long bytes(final ModelFile model, final long window) {
        final long held = model.architecture().windowBytes(window, model.parameters());
        return held > Long.MAX_VALUE - model.bytes() ? Long.MAX_VALUE : model.bytes() + held;
    }
}

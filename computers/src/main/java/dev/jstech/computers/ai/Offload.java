/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import org.jetbrains.annotations.Nullable;

/**
 * Where a loaded model sits (computers/docs/design/ai.md): its weights and its window go into video memory while they
 * fit; what does not spills into the server's memory, where it works at a tenth of the speed; what does not fit even in
 * both does not load.
 *
 * <p>Pure: no part of the game.
 *
 * @param vramBytes   the part in video memory
 * @param memoryBytes the part spilled into system memory
 */
public record Offload(long vramBytes, long memoryBytes) {

    /** Nothing loaded. */
    public static final Offload NONE = new Offload(0L, 0L);

    public Offload {
        if (vramBytes < 0L || memoryBytes < 0L) {
            throw new IllegalArgumentException("an offload holds no negative bytes");
        }
    }

    /**
     * Where a model of {@code bytes} sits with {@code freeVram} of video memory and {@code freeMemory} of system
     * memory free, or null when it does not fit in both.
     */
    @Nullable
    public static Offload place(final long bytes, final long freeVram, final long freeMemory) {
        final long vram = Math.max(0L, Math.min(bytes, freeVram));
        final long rest = Math.max(0L, bytes - vram);
        if (rest > Math.max(0L, freeMemory)) {
            return null;
        }
        return new Offload(vram, rest);
    }

    public long bytes() {
        return vramBytes + memoryBytes;
    }

    /** The share of it in system memory, in basis points. */
    public int memoryBp() {
        return SyntheticCeiling.shareBp(memoryBytes, bytes());
    }

    /** Whether any of it spilled out of video memory, which the program shows in red. */
    public boolean spilled() {
        return memoryBytes > 0L;
    }
}

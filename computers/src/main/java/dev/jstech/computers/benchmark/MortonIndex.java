/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.benchmark;

import java.util.ArrayList;
import java.util.List;

/** Morton SysInfo's computing index: how many times an IMB PC XT a machine is. */
public final class MortonIndex {

    /* A 486 at 33 MHz, and what the original gave it. */
    private static final double KNOWN_CORE = 0.01485;
    private static final double KNOWN_INDEX = 72.0;
    private static final double TENTHS = 10.0;
    /** The machines it compares with, the fastest first. */
    private static final List<Reference> ALL = List.of(new Reference("Dwell Dimension P133", 4_216),
            new Reference("Kompakt Pentix/60", 1_908), new Reference("Dwell 486DX2/66", 1_441),
            new Reference("Kompakt 486/33", 720), new Reference("Kompakt 386/25", 267), new Reference(
                    "IMB PC AT, 8 MHz", 77), new Reference("IMB PC XT", 10));

    private MortonIndex() {
    }

    /** A machine it knows, and its index in tenths. */
    public record Reference(String name, int tenths) {
    }

    /** The index of a machine as {@code rig} with {@code share} of its clock left it, in tenths. */
    public static int of(final BenchRig rig, final double share) {
        return (int) Math.max(1L, Math.round(rig.one() * share / KNOWN_CORE * KNOWN_INDEX * TENTHS));
    }

    /** The {@code count} machines worth comparing one of {@code tenths} with: those next under it, or the slowest. */
    public static List<Reference> beside(final int tenths, final int count) {
        final List<Reference> out = new ArrayList<>();
        for (final Reference one : ALL) {
            if (one.tenths() < tenths && out.size() < count) {
                out.add(one);
            }
        }
        for (int i = ALL.size() - 1; i >= 0 && out.size() < count; i--) {
            if (!out.contains(ALL.get(i))) {
                out.addFirst(ALL.get(i));
            }
        }
        return out;
    }
}

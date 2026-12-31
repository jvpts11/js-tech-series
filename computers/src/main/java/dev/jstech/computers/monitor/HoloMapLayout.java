/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.monitor;

import java.util.Arrays;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * Where a Holographic Monitor stands a network's machines and their names (computers/docs/design/peripherals.md): each
 * machine where it is among the others, but with the far ones brought near, so one across the valley does not shrink
 * the rest to specks; and each name on the lowest row where it meets no other's.
 */
public final class HoloMapLayout {

    /* Two machines this far apart stand as far apart as they are; past it the way between them is drawn shorter. */
    private static final double TRUE_GAP = 3.0;
    /* Two rows a whole row apart do not meet, however the halves were rounded. */
    private static final double NEARLY = 1.0e-6;

    private HoloMapLayout() {
    }

    /**
     * {@code places} along one axis, the wide gaps between them drawn in: their order stays, what is near stays as
     * near as it is, and each doubling of a longer way adds the same little to it.
     */
    public static double[] drawnIn(final double[] places) {
        final double[] sorted = Arrays.stream(places).distinct().sorted().toArray();
        final NavigableMap<Double, Double> to = new TreeMap<>();
        double at = 0.0;
        for (int i = 0; i < sorted.length; i++) {
            if (i > 0) {
                at += gap(sorted[i] - sorted[i - 1]);
            }
            to.put(sorted[i], at);
        }
        return Arrays.stream(places).map(to::get).toArray();
    }

    /**
     * How high each name stands, so none is written over another: {@code middles} where each is centred across,
     * {@code heights} where it would stand over its own machine and {@code widths} how wide it is, the ones that
     * matter most first. One that would meet another rises a row, {@code tall} high, up to {@code most} of them; NaN
     * for a name with no room even there.
     */
    public static double[] lifted(final double[] middles, final double[] heights, final double[] widths,
                                  final double tall, final int most) {
        final double[] lifted = new double[middles.length];
        for (int i = 0; i < lifted.length; i++) {
            lifted[i] = Double.NaN;
            for (int row = 0; row < most && Double.isNaN(lifted[i]); row++) {
                final double at = heights[i] + row * tall;
                if (free(middles, widths, lifted, i, at, tall)) {
                    lifted[i] = at;
                }
            }
        }
        return lifted;
    }

    private static double gap(final double way) {
        return way <= TRUE_GAP ? way : TRUE_GAP + Math.log(way / TRUE_GAP) / Math.log(2.0);
    }

    /* Whether name {@code i} meets none of those before it, standing {@code at} high; one left out is met by none. */
    private static boolean free(final double[] middles, final double[] widths, final double[] lifted, final int i,
                                final double at, final double tall) {
        for (int other = 0; other < i; other++) {
            if (Math.abs(lifted[other] - at) < tall - NEARLY
                    && Math.abs(middles[other] - middles[i]) < (widths[other] + widths[i]) / 2.0) {
                return false;
            }
        }
        return true;
    }
}

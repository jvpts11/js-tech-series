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

/**
 * Nerdbench's scores of a machine.
 *
 * @param one      what one core is worth
 * @param every    what all of them are together
 * @param graphics what its graphics are; 0 for a machine that has none
 * @param tests    what one core made of each test, in their order
 */
public record BenchScores(int one, int every, int graphics, List<Integer> tests) {

    public static final BenchScores NONE = new BenchScores(0, 0, 0, List.of());
    /* A core of three gigahertz at the design of everyday machines comes near three thousand. */
    private static final double A_CORE = 200.0;
    /* More cores are worth less each: what they do together is never shared out evenly. */
    private static final double SHARED = 0.69;
    private static final double A_CARD = 0.68;
    /* The part of drawing the processor does, which is all a faster one makes of it. */
    private static final double HANDED = 0.12;

    public BenchScores {
        tests = List.copyOf(tests);
    }

    /** What a machine as {@code rig} makes, kept to its whole clock all along. */
    public static BenchScores of(final BenchRig rig) {
        final List<Double> whole = new ArrayList<>();
        for (int i = 0; i < BenchTest.values().length; i++) {
            whole.add(1.0);
        }
        return of(rig, whole, 1.0, 1.0);
    }

    /**
     * What a machine as {@code rig} made.
     *
     * @param each    the share of the clock its heat left it in each test of one core
     * @param all     the share it left it with every core at work
     * @param drawing the share it left it as it drew
     */
    public static BenchScores of(final BenchRig rig, final List<Double> each, final double all,
                                 final double drawing) {
        final List<Integer> tests = new ArrayList<>();
        double sum = 0.0;
        int counted = 0;
        for (final BenchTest test : BenchTest.values()) {
            final double share = tests.size() < each.size() ? each.get(tests.size()) : 1.0;
            final int points = test.points(rig.one() * share * A_CORE, rig.memory(), rig.disk());
            tests.add(points);
            if (test != BenchTest.DISK) {
                sum += Math.log(points);
                counted++;
            }
        }
        final double cores = rig.one() <= 0.0 ? 1.0 : Math.max(1.0, rig.every() / rig.one());
        final int every = (int) Math.round(rig.one() * all * A_CORE * Math.pow(cores, SHARED));
        return new BenchScores((int) Math.round(Math.exp(sum / counted)), Math.max(1, every), drawn(rig, drawing),
                tests);
    }

    /** How much more than {@code other} a score is, in whole hundredths, or 0 where there is nothing to compare. */
    public static int over(final int score, final int other) {
        return other <= 0 ? 0 : (int) Math.round(score * 100.0 / other) - 100;
    }

    private static int drawn(final BenchRig rig, final double share) {
        if (!rig.draws()) {
            return 0;
        }
        final double card = rig.graphics() * A_CARD;
        // The processor hands the card its work: at the clock it was sold with, it never holds the card back.
        return (int) Math.max(1L, Math.round(card * (1.0 - HANDED + HANDED * share)));
    }
}

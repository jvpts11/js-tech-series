/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.benchmark;

import java.util.List;

/**
 * What 3DMarc 2001 made of a machine.
 *
 * @param games     the frames a second of each of its four games, in tenths
 * @param fill      the texels a second its card fills, in millions
 * @param triangles the triangles a second it draws, in tenths of a million
 */
public record MarcScores(List<Integer> games, int fill, int triangles, int score) {

    /** How many games it plays, the last two tests being the card's alone. */
    public static final int GAMES = 4;
    /* A fast card of 2002 with a fast processor of the same year, which made what is under it of each game. */
    private static final double CARD = 36.0;
    private static final double CORE = 1.771;
    private static final double[] FRAMES = {71.0, 47.3, 88.6, 31.9};
    /* How much of each game's frame the processor takes, the rest being the card's. */
    private static final double[] PROCESSOR = {0.45, 0.35, 0.30, 0.15};
    private static final double FILL = 3_120.0;
    private static final double TRIANGLES = 58.4;
    private static final double A_FRAME = 35.0;
    private static final double TENTHS = 10.0;

    public MarcScores {
        games = List.copyOf(games);
    }

    /** What a machine as {@code rig} made, its heat leaving it the shares {@code clocks} of its clock, a test each. */
    public static MarcScores of(final BenchRig rig, final List<Double> clocks) {
        final int[] frames = new int[GAMES];
        double sum = 0.0;
        for (int i = 0; i < GAMES; i++) {
            final double core = Math.max(1.0E-4, rig.one() * (i < clocks.size() ? clocks.get(i) : 1.0)) / CORE;
            final double card = Math.max(1.0E-4, rig.graphics()) / CARD;
            final double each = FRAMES[i] / (PROCESSOR[i] / core + (1.0 - PROCESSOR[i]) / card);
            frames[i] = (int) Math.max(1L, Math.round(each * TENTHS));
            sum += each;
        }
        final double card = rig.graphics() / CARD;
        return new MarcScores(List.of(frames[0], frames[1], frames[2], frames[3]), (int) Math.round(FILL * card),
                (int) Math.round(TRIANGLES * card * TENTHS), (int) Math.max(1L, Math.round(sum * A_FRAME
                + TRIANGLES * card)));
    }
}

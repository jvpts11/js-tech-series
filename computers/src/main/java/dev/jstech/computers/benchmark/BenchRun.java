/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.benchmark;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * A run of Nerdbench a machine keeps.
 *
 * @param id     which it is, among the machine's own
 * @param number which of its overclocks, from 1, or 0 for a run at the processors' own settings
 * @param at     the world's time of day it ended, in ticks
 * @param own    what the same machine makes at its own settings, kept to its whole clock
 * @param slowed in how many tests its heat slowed it
 * @param cooler how many degrees it stayed under the heat that would have
 * @param watts  how many watts its cooling had left
 */
public record BenchRun(int id, int number, long at, BenchSetting setting, BenchScores scores, BenchScores own,
                       int slowed, int cooler, int watts) {

    /** How many tests a run has: each once for one core and once for all of them, and the graphics. */
    public static final int TESTS = BenchTest.values().length * 2 + 1;
    private static final Codec<BenchScores> SCORES = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("one").forGetter(BenchScores::one),
            Codec.INT.fieldOf("every").forGetter(BenchScores::every),
            Codec.INT.fieldOf("graphics").forGetter(BenchScores::graphics),
            Codec.INT.listOf().fieldOf("tests").forGetter(BenchScores::tests)
    ).apply(instance, BenchScores::new));
    public static final Codec<BenchRun> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("id").forGetter(BenchRun::id),
            Codec.INT.fieldOf("number").forGetter(BenchRun::number),
            Codec.LONG.fieldOf("at").forGetter(BenchRun::at),
            BenchSetting.CODEC.fieldOf("setting").forGetter(BenchRun::setting),
            SCORES.fieldOf("scores").forGetter(BenchRun::scores),
            SCORES.fieldOf("own").forGetter(BenchRun::own),
            Codec.INT.optionalFieldOf("slowed", 0).forGetter(BenchRun::slowed),
            Codec.INT.optionalFieldOf("cooler", 0).forGetter(BenchRun::cooler),
            Codec.INT.optionalFieldOf("watts", 0).forGetter(BenchRun::watts)
    ).apply(instance, BenchRun::new));
}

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
 * How far a benchmark at work is.
 *
 * @param what    which it is, by one of the names below; empty for none
 * @param step    the test it is at, from 0, of {@code steps}
 * @param percent how much of the whole is done, in hundredths
 * @param made    what the tests before made
 */
public record BenchJob(String what, int step, int steps, int percent, List<Integer> made) {

    public static final BenchJob NONE = new BenchJob("", 0, 0, 0, List.of());
    public static final String RUN = "run";
    public static final String STRESS = "stress";
    public static final String MARC = "marc";
    public static final String INDEX = "index";

    public BenchJob {
        made = List.copyOf(made);
    }

    public boolean at(final String which) {
        return this.what.equals(which);
    }
}

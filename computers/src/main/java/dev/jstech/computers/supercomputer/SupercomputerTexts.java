/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.supercomputer;

import dev.jstech.computers.slurry.JobKind;
import dev.jstech.computers.slurry.JobState;
import dev.jstech.computers.slurry.SlurryJob;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Locale;

/**
 * What the supercomputers' uses say, wherever they are shown: what each job works on, where it stands, how long
 * things take, and what a big query says while it runs. A job keeps what it works on as its kind's own words; these
 * say them in the reader's language.
 */
@TextHolder
public final class SupercomputerTexts {

    public static final TextKey WEATHER_WHAT = TextKey.of("jsc.supercomputer.what.weather", "%s days ahead");
    public static final TextKey WEATHER_DAY = TextKey.of("jsc.supercomputer.what.weather_day", "1 day ahead");
    public static final TextKey SEISMIC_WHAT = TextKey.of("jsc.supercomputer.what.seismic", "survey %s");
    public static final TextKey IQL_WHAT = TextKey.of("jsc.supercomputer.what.iql", "query of %s rows");
    public static final TextKey HPL_WHAT = TextKey.of("jsc.supercomputer.what.hpl", "LINPACK for the TOP500");
    public static final TextKey TRAIN_WHAT = TextKey.of("jsc.supercomputer.what.train", "model %s");
    public static final TextKey RESEARCH_WHAT = TextKey.of("jsc.supercomputer.what.research", "%s");
    public static final TextKey WAITING = TextKey.of("jsc.supercomputer.state.waiting", "Waiting");
    public static final TextKey RUNNING = TextKey.of("jsc.supercomputer.state.running", "Running");
    public static final TextKey HELD = TextKey.of("jsc.supercomputer.state.held", "Held");
    public static final TextKey DONE = TextKey.of("jsc.supercomputer.state.done", "Done");
    public static final TextKey CANCELLED = TextKey.of("jsc.supercomputer.state.cancelled", "Cancelled");
    public static final TextKey FAILED = TextKey.of("jsc.supercomputer.state.failed", "Failed");
    public static final TextKey SECONDS = TextKey.of("jsc.supercomputer.time.seconds", "%s s");
    public static final TextKey MINUTES_SECONDS = TextKey.of("jsc.supercomputer.time.minutes_seconds",
            "%s min %s s");
    public static final TextKey MINUTES = TextKey.of("jsc.supercomputer.time.minutes", "%s min");
    public static final TextKey HOURS_MINUTES = TextKey.of("jsc.supercomputer.time.hours_minutes", "%s h %s");
    public static final TextKey PARALLEL = TextKey.of("jsc.supercomputer.iql.parallel",
            "Running on %s in parallel over %s nodes (job %s): about %s");
    public static final TextKey ALONE = TextKey.of("jsc.supercomputer.iql.alone",
            "Scanning %s rows on this machine alone: about %s");
    public static final TextKey MPP_PLAN = TextKey.of("jsc.supercomputer.iql.mpp_plan",
            "Plan on %s, in parallel over %s nodes (MPP): about %s here; about %s on the Mainframe alone.");
    public static final TextKey PETAFLOPS = TextKey.of("jsc.supercomputer.petaflops", "%s PFLOPS");
    public static final TextKey TERAFLOPS = TextKey.of("jsc.supercomputer.teraflops", "%s TFLOPS");

    /* The days a WEATHER job keeps, written as the queue keeps them, that say a day and not days. */
    private static final String ONE_DAY = "1";
    private static final int MINUTE = 60;
    private static final int HOUR = 60 * MINUTE;
    private static final double PETA = 1.0E15;
    private static final double TERA = 1.0E12;

    private SupercomputerTexts() {
    }

    /** What {@code job} works on, as its kind says it. */
    public static Text what(final SlurryJob job) {
        return switch (job.kind()) {
            case WEATHER -> ONE_DAY.equals(job.what()) ? WEATHER_DAY.text() : WEATHER_WHAT.with(job.what());
            case SEISMIC -> SEISMIC_WHAT.with(job.what());
            case IQL -> IQL_WHAT.with(job.what());
            case HPL -> HPL_WHAT.text();
            case TRAIN -> TRAIN_WHAT.with(job.what());
            case RESEARCH -> RESEARCH_WHAT.with(job.what());
        };
    }

    /** Where {@code state} stands, in a word. */
    public static Text state(final JobState state) {
        return switch (state) {
            case WAITING -> WAITING.text();
            case RUNNING -> RUNNING.text();
            case HELD -> HELD.text();
            case DONE -> DONE.text();
            case CANCELLED -> CANCELLED.text();
            case FAILED -> FAILED.text();
        };
    }

    /** A kind's name as the queue shows it: TRAIN, WEATHER, SEISMIC, IQL, HPL, RESEARCH. */
    public static String kind(final JobKind kind) {
        return kind.name();
    }

    /** How long {@code seconds} is, as a queue shows it: 4 s, 3 min 10 s, 12 min, 1 h 12. */
    public static Text duration(final long seconds) {
        final long at = Math.max(0L, seconds);
        if (at < MINUTE) {
            return SECONDS.with(at);
        }
        if (at < 10L * MINUTE) {
            return MINUTES_SECONDS.with(at / MINUTE, at % MINUTE);
        }
        if (at < HOUR) {
            return MINUTES.with(at / MINUTE);
        }
        return HOURS_MINUTES.with(at / HOUR, String.format(Locale.ROOT, "%02d", at % HOUR / MINUTE));
    }

    /** A speed in operations a second, as LINPACK's lists say it: 1.21 PFLOPS, or 480 TFLOPS under a petaflop. */
    public static Text speed(final double flops) {
        if (flops >= PETA) {
            return PETAFLOPS.with(String.format(Locale.ROOT, "%.2f", flops / PETA));
        }
        return TERAFLOPS.with(String.format(Locale.ROOT, "%.1f", flops / TERA));
    }
}

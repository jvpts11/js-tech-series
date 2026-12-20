/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.weather.cycle;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleSupplier;
import java.util.function.IntUnaryOperator;

/**
 * The game's weather cycle worked out ahead of the game, tick by tick, exactly as the game works it out (its clear
 * spell, then its two timers that each flip their flag when they run out and draw a new length when they reach
 * nothing), taking the draws from a {@link WeatherPlan} instead of the dice. What it finds is what the game will do,
 * as long as the plan holds.
 *
 * <p>A plan's far draws are drawn again once a day with a chance ({@link #rerolled}), so a forecast is honest: a spell
 * a day off holds, one five days off may still change, and how sure a forecast is of a spell is the chance its draws
 * survive the days until it starts.
 */
public final class WeatherCycle {

    /** A day of the game, in ticks. */
    public static final int DAY = 24_000;
    /** The surest a forecast says it is: even a spell under way is a forecast, not a promise. */
    public static final double SUREST = 0.99;

    private WeatherCycle() {
    }

    /**
     * The weather from {@code now} for {@code ticks}, its draws taken from {@code plan} in order; it stops early where
     * the plan runs out of draws, and says how far it reached.
     */
    public static Run run(final WeatherTimers now, final WeatherPlan plan, final int ticks) {
        int clear = now.clear();
        int thunder = now.thunder();
        int rain = now.rain();
        boolean thundering = now.thundering();
        boolean raining = now.raining();
        final Map<WeatherDraw, List<Integer>> drawnAt = new EnumMap<>(WeatherDraw.class);
        for (final WeatherDraw draw : WeatherDraw.values()) {
            drawnAt.put(draw, new ArrayList<>());
        }
        final List<Stretch> stretches = new ArrayList<>();
        Sky sky = now.sky();
        int since = 0;
        int reached = ticks;
        for (int tick = 1; tick <= ticks; tick++) {
            if (clear > 0) {
                clear--;
                thunder = thundering ? 0 : 1;
                rain = raining ? 0 : 1;
                thundering = false;
                raining = false;
            } else {
                if (thunder > 0) {
                    thunder--;
                    if (thunder == 0) {
                        thundering = !thundering;
                    }
                } else {
                    final WeatherDraw draw = thundering ? WeatherDraw.THUNDER_LENGTH : WeatherDraw.THUNDER_DELAY;
                    final int value = next(plan, draw, drawnAt, tick);
                    if (value < 0) {
                        reached = tick - 1;
                        break;
                    }
                    thunder = value;
                }
                if (rain > 0) {
                    rain--;
                    if (rain == 0) {
                        raining = !raining;
                    }
                } else {
                    final WeatherDraw draw = raining ? WeatherDraw.RAIN_LENGTH : WeatherDraw.RAIN_DELAY;
                    final int value = next(plan, draw, drawnAt, tick);
                    if (value < 0) {
                        reached = tick - 1;
                        break;
                    }
                    rain = value;
                }
            }
            final Sky after = Sky.of(raining, thundering);
            if (after != sky) {
                stretches.add(new Stretch(since, tick, sky));
                sky = after;
                since = tick;
            }
        }
        if (reached > since) {
            stretches.add(new Stretch(since, reached, sky));
        }
        final Map<WeatherDraw, List<Integer>> taken = new EnumMap<>(WeatherDraw.class);
        drawnAt.forEach((draw, ticksAt) -> taken.put(draw, List.copyOf(ticksAt)));
        return new Run(List.copyOf(stretches), Map.copyOf(taken), reached);
    }

    /**
     * The stretches of {@code run}, each with how sure a forecast is of it: a stretch that starts {@code k} whole
     * days ahead has had its draws face {@code k} daily redraws, each keeping them with {@code 1 - redraw}.
     */
    public static List<Span> outlook(final Run run, final double redraw) {
        final List<Span> spans = new ArrayList<>(run.stretches().size());
        for (final Stretch stretch : run.stretches()) {
            final int days = stretch.from() / DAY;
            spans.add(new Span(stretch.from(), stretch.to(), stretch.sky(),
                    Math.min(SUREST, Math.pow(1.0 - redraw, days))));
        }
        return List.copyOf(spans);
    }

    /**
     * {@code plan} after a day's redraw: every draw the weather from {@code now} will not take within a day is drawn
     * again with the chance {@code redraw}; what falls within the day stays, so the next day's weather never changes.
     *
     * @param chance answers a number from 0 up to 1, left out
     * @param below  answers a number from 0 up to the bound it is given, left out
     */
    public static WeatherPlan rerolled(final WeatherTimers now, final WeatherPlan plan, final double redraw,
                                       final DoubleSupplier chance, final IntUnaryOperator below) {
        final Run run = run(now, plan, DAY + 1);
        WeatherPlan next = plan;
        for (final WeatherDraw draw : WeatherDraw.values()) {
            final List<Integer> at = run.drawnAt().get(draw);
            final int kept = plan.of(draw).size();
            for (int index = 0; index < kept; index++) {
                final boolean soon = index < at.size() && at.get(index) <= DAY;
                if (!soon && chance.getAsDouble() < redraw) {
                    next = next.redrawn(draw, index, below);
                }
            }
        }
        return next;
    }

    /* The next value of {@code draw} the run takes, noting the tick it takes it at; -1 where the plan has no more. */
    private static int next(final WeatherPlan plan, final WeatherDraw draw,
                            final Map<WeatherDraw, List<Integer>> drawnAt, final int tick) {
        final List<Integer> taken = drawnAt.get(draw);
        final List<Integer> values = plan.of(draw);
        if (taken.size() >= values.size()) {
            return -1;
        }
        taken.add(tick);
        return values.get(taken.size() - 1);
    }

    /** A stretch of one sky, in ticks from now, the end left out. */
    public record Stretch(int from, int to, Sky sky) {
    }

    /** A stretch as a forecast tells it: its sky, and how sure the forecast is of it, from 0 to 1. */
    public record Span(int from, int to, Sky sky, double sure) {
    }

    /**
     * The weather a run found: its stretches, the tick at which each draw's values were taken, the first one first,
     * and how far it reached before the plan ran out.
     */
    public record Run(List<Stretch> stretches, Map<WeatherDraw, List<Integer>> drawnAt, int reached) {
    }
}

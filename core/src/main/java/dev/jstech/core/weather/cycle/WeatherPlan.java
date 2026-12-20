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
import java.util.function.IntUnaryOperator;

/**
 * The game's weather drawn ahead: for each of its four draws, the values it will take next, in order. The game draws
 * each value when a timer runs out; drawn here first, the weather to come is known before it comes, which is what a
 * forecast reads. {@code rerolledOn} is the last day the far draws were drawn again.
 */
public record WeatherPlan(Map<WeatherDraw, List<Integer>> draws, long rerolledOn) {

    /**
     * How many values each draw keeps ahead: enough for ten days at the shortest spells the game draws (a twelve
     * thousand tick wait and a thirty-six hundred tick storm), with room for the days a forecast's reach adds.
     */
    public static final int KEPT = 24;
    public static final WeatherPlan EMPTY = new WeatherPlan(Map.of(), Long.MIN_VALUE);

    public WeatherPlan {
        final Map<WeatherDraw, List<Integer>> copy = new EnumMap<>(WeatherDraw.class);
        for (final WeatherDraw draw : WeatherDraw.values()) {
            copy.put(draw, List.copyOf(draws.getOrDefault(draw, List.of())));
        }
        draws = Map.copyOf(copy);
    }

    /** The values the draw {@code draw} takes next, the first one first. */
    public List<Integer> of(final WeatherDraw draw) {
        return draws.get(draw);
    }

    /** This plan with every draw topped up to {@link #KEPT} values, drawn with {@code below}. */
    public WeatherPlan filled(final IntUnaryOperator below) {
        final Map<WeatherDraw, List<Integer>> next = new EnumMap<>(WeatherDraw.class);
        for (final WeatherDraw draw : WeatherDraw.values()) {
            final List<Integer> values = new ArrayList<>(of(draw));
            while (values.size() < KEPT) {
                values.add(draw.draw(below));
            }
            next.put(draw, values);
        }
        return new WeatherPlan(next, rerolledOn);
    }

    /** The value the game takes for {@code draw} now, and the plan without it, topped up again. */
    public Taken take(final WeatherDraw draw, final IntUnaryOperator below) {
        final WeatherPlan full = of(draw).isEmpty() ? filled(below) : this;
        final List<Integer> values = full.of(draw);
        final Map<WeatherDraw, List<Integer>> next = new EnumMap<>(full.draws);
        next.put(draw, values.subList(1, values.size()));
        return new Taken(values.getFirst(), new WeatherPlan(next, rerolledOn).filled(below));
    }

    /** This plan with the value at {@code index} of {@code draw} drawn again with {@code below}. */
    public WeatherPlan redrawn(final WeatherDraw draw, final int index, final IntUnaryOperator below) {
        final List<Integer> values = new ArrayList<>(of(draw));
        values.set(index, draw.draw(below));
        final Map<WeatherDraw, List<Integer>> next = new EnumMap<>(draws);
        next.put(draw, values);
        return new WeatherPlan(next, rerolledOn);
    }

    /** This plan, its far draws drawn again on the day {@code day}. */
    public WeatherPlan rerolledOn(final long day) {
        return new WeatherPlan(draws, day);
    }

    /** A value the game takes, and the plan left after it. */
    public record Taken(int value, WeatherPlan rest) {
    }
}

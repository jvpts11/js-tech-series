/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram.plan;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Works out a plan of production (computers/docs/design/programs.md): from what is wanted a minute and what each step
 * takes and gives, how often every step runs, what has to be brought and what is left over.
 *
 * <p>A step runs for the thing it is there for, the first it gives; what it gives besides is taken off what the others
 * have to make of it before they are asked for any. So a plan whose steps feed one another, or a step that takes some
 * of what it gives, comes to rest on the rates that keep it going, and one that never could is said not to.
 *
 * <p>Pure: no part of the game. A thing is the id a network's storage knows it by, or any word of the player's.
 */
public final class PlanSolver {

    /** The seconds of a minute, which every rate is by. */
    public static final double MINUTE = 60.0;
    /* Two rates nearer than this are the same one, and how many rounds a plan is given to come to rest. */
    private static final double SAME = 1.0E-7;
    private static final int ROUNDS = 5_000;
    /* A plan that asks for more than this of anything is feeding itself without end. */
    private static final double ENDLESS = 1.0E12;

    private PlanSolver() {
    }

    /** A thing and how much of it. */
    public record Amount(String thing, double amount) {
    }

    /**
     * A step.
     *
     * @param id      which shape of the drawing it is
     * @param takes   what a run takes
     * @param gives   what a run gives on the average, what it is there for first
     * @param seconds how long a run takes
     * @param joules  the energy a run takes
     * @param atOnce  how many runs one machine, or one player, does at a time
     */
    public record Step(int id, List<Amount> takes, List<Amount> gives, double seconds, double joules, int atOnce) {

        public Step {
            takes = List.copyOf(takes);
            gives = List.copyOf(gives);
            atOnce = Math.max(1, atOnce);
        }

        /** How many machines it keeps busy at so many runs a minute: a part of one is a machine not always busy. */
        public double machines(final double runs) {
            return runs * this.seconds / MINUTE / this.atOnce;
        }

        /** The watts it takes on the average at so many runs a minute. */
        public double watts(final double runs) {
            return runs * this.joules / MINUTE;
        }
    }

    /**
     * What a plan comes to.
     *
     * @param runs    how many times a minute each step runs, by its id
     * @param brought what no step makes enough of, and how much of it a minute has to come from elsewhere
     * @param left    what is made and nobody takes
     * @param settles whether it comes to rest: a plan that eats more of a thing than it makes of it never does
     */
    public record Answer(Map<Integer, Double> runs, Map<String, Double> brought, Map<String, Double> left,
                         boolean settles) {

        public Answer {
            runs = Map.copyOf(runs);
            brought = new LinkedHashMap<>(brought);
            left = new LinkedHashMap<>(left);
        }

        /** How many times a minute the step of that id runs. */
        public double runs(final int id) {
            return this.runs.getOrDefault(id, 0.0);
        }
    }

    /** Works out {@code steps} for {@code goals}, how much of each thing a minute, with nothing given. */
    public static Answer solve(final List<Step> steps, final Map<String, Double> goals) {
        return solve(steps, goals, Map.of());
    }

    /**
     * The same, with {@code given} of some things a minute taken before any step is asked for them: what another
     * network gives, say, for a thing the plan makes part of itself.
     */
    public static Answer solve(final List<Step> steps, final Map<String, Double> goals,
                               final Map<String, Double> given) {
        final Answer all = solve(steps, goals, given, makers(steps, true));
        if (all.settles()) {
            return all;
        }
        /*
         * A thing only made besides something else is asked of whoever makes it, unless making more of it takes more of
         * it still: then it is what it comes to, and the rest is brought.
         */
        final Answer first = solve(steps, goals, given, makers(steps, false));
        return first.settles() ? first : all;
    }

    private static Answer solve(final List<Step> steps, final Map<String, Double> goals,
                                final Map<String, Double> given, final Map<String, List<Integer>> makers) {
        final double[] runs = new double[steps.size()];
        boolean rests = false;
        boolean endless = false;
        for (int round = 0; round < ROUNDS && !rests && !endless; round++) {
            rests = true;
            for (int i = 0; i < runs.length; i++) {
                final double now = wanted(steps, makers, goals, given, runs, i);
                rests &= Math.abs(now - runs[i]) <= SAME * Math.max(1.0, now);
                endless |= now > ENDLESS;
                runs[i] = now;
            }
        }
        final Map<String, Double> balance = new LinkedHashMap<>();
        goals.forEach((thing, rate) -> balance.merge(thing, -rate, Double::sum));
        final Map<Integer, Double> byId = new LinkedHashMap<>();
        for (int i = 0; i < runs.length; i++) {
            final double times = runs[i];
            byId.put(steps.get(i).id(), times);
            steps.get(i).takes().forEach(one -> balance.merge(one.thing(), -one.amount() * times, Double::sum));
            steps.get(i).gives().forEach(one -> balance.merge(one.thing(), one.amount() * times, Double::sum));
        }
        final Map<String, Double> brought = new LinkedHashMap<>();
        final Map<String, Double> left = new LinkedHashMap<>();
        balance.forEach((thing, rate) -> {
            final double near = SAME * 100 * Math.max(1.0, Math.abs(rate));
            if (rate < -near) {
                brought.put(thing, -rate);
            } else if (rate > near) {
                left.put(thing, rate);
            }
        });
        return new Answer(byId, brought, left, rests && !endless);
    }

    /**
     * How much of a plan can be had with the machines there are, from none of it to all: what the step furthest behind
     * allows. A step with nothing said of its machines holds nothing back.
     *
     * @param have how many machines there are for each step, by its id
     */
    public static double share(final List<Step> steps, final Answer answer, final Map<Integer, Integer> have) {
        double least = 1.0;
        for (final Step step : steps) {
            final double needed = step.machines(answer.runs(step.id()));
            if (needed > 0.0 && have.containsKey(step.id())) {
                least = Math.min(least, have.get(step.id()) / needed);
            }
        }
        return Math.max(0.0, least);
    }

    /** How many whole machines a step needs for its share of one. */
    public static int whole(final double machines) {
        return (int) Math.min(Integer.MAX_VALUE, Math.ceil(machines - 1.0E-6));
    }

    /* The steps asked for each thing, by their places: those there for it, or with none, {@code anybody} giving it. */
    private static Map<String, List<Integer>> makers(final List<Step> steps, final boolean anybody) {
        final Map<String, List<Integer>> first = new LinkedHashMap<>();
        final Map<String, List<Integer>> besides = new LinkedHashMap<>();
        for (int i = 0; i < steps.size(); i++) {
            final List<Amount> gives = steps.get(i).gives();
            for (int k = 0; k < gives.size(); k++) {
                if (gives.get(k).amount() > 0.0) {
                    (k == 0 ? first : besides).computeIfAbsent(gives.get(k).thing(), thing -> new ArrayList<>()).add(i);
                }
            }
        }
        final Map<String, List<Integer>> out = new LinkedHashMap<>(anybody ? besides : Map.of());
        out.putAll(first);
        return out;
    }

    /* How often the step at that place has to run, going by how often the others do now. */
    private static double wanted(final List<Step> steps, final Map<String, List<Integer>> makers,
                                 final Map<String, Double> goals, final Map<String, Double> given, final double[] runs,
                                 final int place) {
        double most = 0.0;
        for (final Amount gives : steps.get(place).gives()) {
            final List<Integer> asked = makers.get(gives.thing());
            if (gives.amount() <= 0.0 || asked == null || !asked.contains(place)) {
                continue;
            }
            double need = goals.getOrDefault(gives.thing(), 0.0) - given.getOrDefault(gives.thing(), 0.0);
            for (int i = 0; i < runs.length; i++) {
                for (final Amount one : steps.get(i).takes()) {
                    need += one.thing().equals(gives.thing()) ? one.amount() * runs[i] : 0.0;
                }
                if (!asked.contains(i)) {
                    for (final Amount one : steps.get(i).gives()) {
                        need -= one.thing().equals(gives.thing()) ? one.amount() * runs[i] : 0.0;
                    }
                }
            }
            most = Math.max(most, need / asked.size() / gives.amount());
        }
        return most;
    }
}

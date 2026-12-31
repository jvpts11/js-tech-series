/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram.plan;

import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.plan.PlanSolver.Amount;
import dev.jstech.computers.diagram.plan.PlanSolver.Answer;
import dev.jstech.computers.diagram.plan.PlanSolver.Step;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import org.jetbrains.annotations.Nullable;

/**
 * What a drawn plan comes to: how busy each of its steps is and what goes through it a minute, what the whole takes,
 * makes and leaves over, the machines and the watts it needs, and which shapes a thing goes between. Pure.
 *
 * @param parts    each step of it, by its shape's number
 * @param makes    its goals, a minute
 * @param takes    what has to be brought to it a minute
 * @param left     what it makes and nothing takes
 * @param machines how many whole machines of each kind it needs, by the item that shows the machine
 * @param busy     how many of each kind it keeps busy, one busy half the time counting as half
 * @param watts    the energy it takes while it runs
 * @param flows    every line between its shapes
 * @param settles  whether it adds up at all
 */
public record PlanReading(Map<Integer, Part> parts, Map<String, Double> makes, Map<String, Double> takes,
                          Map<String, Double> left, Map<String, Integer> machines, Map<String, Double> busy,
                          double watts, List<Flow> flows, boolean settles) {

    /* A plan inside a plan is read this deep; one that holds itself stops there. */
    private static final int DEEPEST = 6;
    /* How far apart the numbers of a plan's own goals are kept, each worked as a step of the plan it is in. */
    private static final int APART = 10_000;

    /**
     * A step of a plan as it runs.
     *
     * @param takes    what goes into it a minute
     * @param gives    what comes out of it a minute
     * @param machines how many machines it keeps busy, or how many a plan inside it needs in all
     * @param watts    what it takes while it runs
     */
    public record Part(List<Amount> takes, List<Amount> gives, double machines, double watts) {

        /** How many whole machines it needs. */
        public int whole() {
            return PlanSolver.whole(this.machines);
        }

        /** How busy those are, from none of the time to all of it. */
        public double busy() {
            return this.whole() == 0 ? 0.0 : this.machines / this.whole();
        }
    }

    /** A thing going from one shape to another. */
    public record Flow(int from, int to, String thing) {
    }

    /** Reads a plan that no other is a step of. */
    public static PlanReading of(final Drawing plan) {
        return of(plan, file -> null);
    }

    /** @param others finds the plan a file holds, for one used as a step; null while it is not read, or is none */
    public static PlanReading of(final Drawing plan, final Function<String, Drawing> others) {
        return read(plan, goals(plan), others, 0);
    }

    /* What other networks give a plan a minute, at the most, of things it would make itself otherwise. */
    private static Map<String, Double> given(final Drawing plan) {
        final Map<String, Double> out = new LinkedHashMap<>();
        for (final Shape store : plan.of(PlanShapes.STORE)) {
            if (!store.says(PlanShapes.FROM).isEmpty() && store.number(PlanShapes.RATE, 0.0) > 0.0) {
                out.merge(store.says(PlanShapes.THING), store.number(PlanShapes.RATE, 0.0), Double::sum);
            }
        }
        return out;
    }

    /** What a plan is for, a minute. */
    public static Map<String, Double> goals(final Drawing plan) {
        final Map<String, Double> out = new LinkedHashMap<>();
        for (final Shape goal : plan.of(PlanShapes.GOAL)) {
            if (!goal.says(PlanShapes.THING).isEmpty()) {
                out.merge(goal.says(PlanShapes.THING), PlanShapes.rate(goal), Double::sum);
            }
        }
        return out;
    }

    private static PlanReading read(final Drawing plan, final Map<String, Double> goals,
                                    final Function<String, Drawing> others, final int deep) {
        final List<Step> steps = new ArrayList<>();
        final Map<Integer, Drawing> inside = new LinkedHashMap<>();
        for (final Shape shape : plan.shapes()) {
            if (shape.type().equals(PlanShapes.PLAN)) {
                final Drawing other = deep >= DEEPEST ? null : others.apply(shape.says(PlanShapes.FILE));
                if (other != null && other.kind() == Drawing.Kind.PLAN) {
                    inside.put(shape.id(), other);
                    steps.addAll(asSteps(shape.id(), other, others, deep));
                }
            } else if (PlanShapes.works(shape)) {
                steps.add(PlanShapes.step(shape));
            }
        }
        final Answer answer = PlanSolver.solve(steps, goals, given(plan));
        final Map<Integer, Part> parts = new LinkedHashMap<>();
        final Map<String, Integer> machines = new LinkedHashMap<>();
        final Map<String, Double> busy = new LinkedHashMap<>();
        double watts = 0.0;
        for (final Shape shape : plan.shapes()) {
            if (!PlanShapes.works(shape)) {
                continue;
            }
            final Part part = shape.type().equals(PlanShapes.PLAN)
                    ? within(shape.id(), inside.get(shape.id()), answer, others, deep, machines, busy)
                    : part(PlanShapes.step(shape), answer.runs(shape.id()));
            parts.put(shape.id(), part);
            watts += part.watts();
            if (shape.type().equals(PlanShapes.STEP) && part.whole() > 0) {
                machines.merge(shape.says(PlanShapes.MACHINE), part.whole(), Integer::sum);
                busy.merge(shape.says(PlanShapes.MACHINE), part.machines(), Double::sum);
            }
        }
        // A bench goes from one recipe to the next by itself, so all of them share as many as they keep busy.
        machines.computeIfPresent(PlanShapes.BENCH, (bench, each) ->
                Math.max(1, PlanSolver.whole(busy.getOrDefault(bench, 0.0))));
        return new PlanReading(parts, goals, answer.brought(), answer.left(), machines, busy, watts,
                flows(plan, parts, answer), answer.settles());
    }

    /**
     * How much of the plan can be had with the machines there are, from none of it to all.
     *
     * @param have how many machines of each kind there are; one it does not name holds nothing back
     */
    public double share(final Map<String, Integer> have) {
        double least = 1.0;
        for (final Map.Entry<String, Double> needed : this.busy.entrySet()) {
            final Integer there = have.get(needed.getKey());
            if (there != null && needed.getValue() > 0.0) {
                least = Math.min(least, there / needed.getValue());
            }
        }
        return Math.max(0.0, least);
    }

    /** The kind of machine furthest behind what the plan needs, or null while there are enough of every one. */
    @Nullable
    public String holdsBack(final Map<String, Integer> have) {
        String found = null;
        double least = 1.0;
        for (final Map.Entry<String, Integer> needed : this.machines.entrySet()) {
            final Integer there = have.get(needed.getKey());
            final double share = there == null ? 1.0 : (double) there / needed.getValue();
            if (share < least) {
                least = share;
                found = needed.getKey();
            }
        }
        return found;
    }

    /** How many machines of each kind are lacking, those of which there are enough left out. */
    public Map<String, Integer> lacking(final Map<String, Integer> have) {
        final Map<String, Integer> out = new LinkedHashMap<>();
        this.machines.forEach((machine, needed) -> {
            final int lack = needed - have.getOrDefault(machine, 0);
            if (lack > 0) {
                out.put(machine, lack);
            }
        });
        return out;
    }

    /*
     * A plan inside this one: a step for each of its goals, giving one of it, that takes what the plan takes for it. So
     * what is asked of one of its goals asks for nothing of the others.
     */
    private static List<Step> asSteps(final int id, final Drawing other, final Function<String, Drawing> others,
                                      final int deep) {
        final List<Step> out = new ArrayList<>();
        for (final String goal : goals(other).keySet()) {
            final PlanReading alone = read(other, Map.of(goal, 1.0), others, deep + 1);
            final List<Amount> gives = new ArrayList<>(List.of(new Amount(goal, 1.0)));
            alone.left().forEach((thing, much) -> gives.add(new Amount(thing, much)));
            out.add(new Step(id * APART + out.size(), amounts(alone.takes()), gives, 0.0,
                    alone.watts() * PlanSolver.MINUTE, 1));
        }
        return out;
    }

    /* What is asked of the plan inside, worked out in it: its steps feed one another there. */
    private static Part within(final int id, @Nullable final Drawing other, final Answer answer,
                               final Function<String, Drawing> others, final int deep,
                               final Map<String, Integer> machines, final Map<String, Double> busy) {
        if (other == null) {
            return new Part(List.of(), List.of(), 0.0, 0.0);
        }
        final Map<String, Double> asked = new LinkedHashMap<>();
        int place = 0;
        for (final String goal : goals(other).keySet()) {
            asked.put(goal, answer.runs(id * APART + place));
            place++;
        }
        final PlanReading there = read(other, asked, others, deep + 1);
        there.machines().forEach((machine, many) -> machines.merge(machine, many, Integer::sum));
        there.busy().forEach((machine, many) -> busy.merge(machine, many, Double::sum));
        final List<Amount> gives = new ArrayList<>(amounts(asked));
        gives.addAll(amounts(there.left()));
        return new Part(amounts(there.takes()), gives,
                there.machines().values().stream().mapToInt(Integer::intValue).sum(), there.watts());
    }

    private static Part part(final Step step, final double runs) {
        return new Part(times(step.takes(), runs), times(step.gives(), runs), step.machines(runs), step.watts(runs));
    }

    private static List<Amount> times(final List<Amount> all, final double runs) {
        return all.stream().map(one -> new Amount(one.thing(), one.amount() * runs)).toList();
    }

    private static List<Amount> amounts(final Map<String, Double> all) {
        return all.entrySet().stream().map(one -> new Amount(one.getKey(), one.getValue())).toList();
    }

    /* Every line of a plan: from whoever gives a thing, a store it comes from too, to whoever takes it. */
    private static List<Flow> flows(final Drawing plan, final Map<Integer, Part> parts, final Answer answer) {
        final Map<String, List<Integer>> from = new LinkedHashMap<>();
        final Map<String, List<Integer>> to = new LinkedHashMap<>();
        for (final Shape shape : plan.shapes()) {
            final String thing = shape.says(PlanShapes.THING);
            if (shape.type().equals(PlanShapes.GOAL)) {
                to.computeIfAbsent(thing, none -> new ArrayList<>()).add(shape.id());
            } else if (shape.type().equals(PlanShapes.STORE)) {
                (answer.brought().containsKey(thing) ? from : answer.left().containsKey(thing) ? to
                        : new LinkedHashMap<String, List<Integer>>())
                        .computeIfAbsent(thing, none -> new ArrayList<>()).add(shape.id());
            } else if (parts.containsKey(shape.id())) {
                parts.get(shape.id()).gives().stream().filter(one -> one.amount() > 0.0).forEach(one ->
                        from.computeIfAbsent(one.thing(), none -> new ArrayList<>()).add(shape.id()));
                parts.get(shape.id()).takes().stream().filter(one -> one.amount() > 0.0).forEach(one ->
                        to.computeIfAbsent(one.thing(), none -> new ArrayList<>()).add(shape.id()));
            }
        }
        final Set<Flow> out = new LinkedHashSet<>();
        from.forEach((thing, givers) -> givers.forEach(giver -> to.getOrDefault(thing, List.of()).stream()
                .filter(taker -> !taker.equals(giver)).forEach(taker -> out.add(new Flow(giver, taker, thing)))));
        return List.copyOf(out);
    }
}

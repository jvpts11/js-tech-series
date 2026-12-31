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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Keeps the stores of a plan as what it comes to asks: one for everything that has to be brought and everything left
 * over, drawn beside the step it belongs to, and none the program drew itself for what is neither any more. And lays a
 * whole plan out, each step a column after the ones that feed it. Pure.
 */
public final class PlanStores {

    /** How far apart the columns of a plan stand, and how wide a step, a store and a goal are drawn. */
    public static final int COLUMN = 111;
    public static final int STEP_W = 98;
    public static final int CHIP_W = 82;
    public static final int CHIP_H = 24;
    /** Where the drawing begins, under its title. */
    public static final int TOP = 30;
    private static final int LEFT = 6;
    private static final int UNDER = 15;
    private static final int APART = 14;
    private static final int GRID = 4;

    private PlanStores() {
    }

    /** Draws the stores a plan lacks and takes off those it has no use for; whether anything changed. */
    public static boolean settle(final Drawing plan, final PlanReading read) {
        boolean changed = false;
        for (final Shape store : plan.of(PlanShapes.STORE)) {
            final String thing = store.says(PlanShapes.THING);
            if (!store.says(PlanShapes.BY_ITSELF).isEmpty() && !read.takes().containsKey(thing)
                    && !read.left().containsKey(thing)) {
                plan.remove(store);
                changed = true;
            }
        }
        for (final String thing : read.takes().keySet()) {
            changed |= draw(plan, read, thing, true);
        }
        for (final String thing : read.left().keySet()) {
            changed |= draw(plan, read, thing, false);
        }
        return changed;
    }

    private static boolean draw(final Drawing plan, final PlanReading read, final String thing,
                                final boolean brought) {
        if (plan.of(PlanShapes.STORE).stream().anyMatch(one -> one.says(PlanShapes.THING).equals(thing))) {
            return false;
        }
        final Shape beside = plan.shapes().stream().filter(shape -> read.parts().containsKey(shape.id())
                && (brought ? read.parts().get(shape.id()).takes() : read.parts().get(shape.id()).gives()).stream()
                .anyMatch(one -> one.thing().equals(thing))).findFirst().orElse(null);
        final int[] at = beside == null ? plan.free(CHIP_W, CHIP_H, COLUMN * 4)
                : brought ? clear(plan, beside.x() - COLUMN + APART, beside.y())
                : clear(plan, beside.x() + APART / 2, beside.y() + height(beside) + UNDER);
        plan.add(PlanShapes.STORE, at[0], at[1]).say(PlanShapes.THING, thing).say(PlanShapes.BY_ITSELF, "1")
                .size(CHIP_W, CHIP_H);
        return true;
    }

    /* The first place at or under that one with nothing on it. */
    private static int[] clear(final Drawing plan, final int x, final int y) {
        final int atX = Math.max(LEFT, x);
        int atY = Math.max(TOP, y);
        while (taken(plan, atX, atY)) {
            atY += GRID;
        }
        return new int[] {atX, atY};
    }

    private static boolean taken(final Drawing plan, final int x, final int y) {
        return plan.shapes().stream().anyMatch(shape -> x < shape.x() + Math.max(CHIP_W, shape.w()) + 4
                && shape.x() < x + CHIP_W + 4 && y < shape.y() + height(shape) + 6 && shape.y() < y + CHIP_H + 6);
    }

    private static int height(final Shape shape) {
        return shape.h() > 0 ? shape.h() : CHIP_H;
    }

    /**
     * Lays the whole plan out: a column for the steps nothing of the plan feeds, one for those these feed, and so on;
     * under each step what it is for and what it leaves over; and what has to be brought to a step in the column
     * before it.
     */
    public static void arrange(final Drawing plan, final PlanReading read) {
        final Map<Integer, Integer> columns = columns(plan, read);
        final Map<Integer, List<Shape>> stacks = new LinkedHashMap<>();
        final Set<Shape> placed = new LinkedHashSet<>();
        for (final Shape shape : plan.shapes()) {
            if (!columns.containsKey(shape.id())) {
                continue;
            }
            final List<Shape> stack = stacks.computeIfAbsent(columns.get(shape.id()), none -> new ArrayList<>());
            for (final Shape other : plan.shapes()) {
                if (other.type().equals(PlanShapes.STORE) && !placed.contains(other)
                        && between(read, other.id(), shape.id())) {
                    stacks.computeIfAbsent(columns.get(shape.id()) - 1, none -> new ArrayList<>()).add(other);
                    placed.add(other);
                }
            }
            stack.add(shape);
            for (final Shape other : plan.shapes()) {
                if (!columns.containsKey(other.id()) && !placed.contains(other)
                        && between(read, shape.id(), other.id())) {
                    stack.add(other);
                    placed.add(other);
                }
            }
        }
        final int first = stacks.keySet().stream().mapToInt(Integer::intValue).min().orElse(0);
        final int tallest = stacks.values().stream().mapToInt(PlanStores::tall).max().orElse(0);
        stacks.forEach((column, stack) -> {
            int y = TOP + (tallest - tall(stack)) / 2;
            for (final Shape shape : stack) {
                final boolean step = columns.containsKey(shape.id());
                shape.move(LEFT + (column - first) * COLUMN + (step ? 0 : APART / 2), y);
                y += height(shape) + (step ? UNDER : APART);
            }
        });
    }

    private static int tall(final List<Shape> stack) {
        return stack.stream().mapToInt(shape -> height(shape) + APART).sum();
    }

    private static boolean between(final PlanReading read, final int from, final int to) {
        return read.flows().stream().anyMatch(flow -> flow.from() == from && flow.to() == to);
    }

    /* How many steps come before each at the most, steps that feed one another left at where they were first met. */
    private static Map<Integer, Integer> columns(final Drawing plan, final PlanReading read) {
        final Map<Integer, Integer> out = new HashMap<>();
        for (final Shape shape : plan.shapes()) {
            if (PlanShapes.works(shape)) {
                out.put(shape.id(), 1);
            }
        }
        for (int round = 0; round < out.size(); round++) {
            boolean moved = false;
            for (final PlanReading.Flow flow : read.flows()) {
                if (out.containsKey(flow.from()) && out.containsKey(flow.to())
                        && out.get(flow.to()) <= out.get(flow.from()) && out.get(flow.from()) < out.size()) {
                    out.put(flow.to(), out.get(flow.from()) + 1);
                    moved = true;
                }
            }
            if (!moved) {
                break;
            }
        }
        return out;
    }
}

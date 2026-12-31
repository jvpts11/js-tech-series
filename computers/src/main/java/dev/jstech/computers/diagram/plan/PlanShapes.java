/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram.plan;

import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.plan.PlanSolver.Amount;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The shapes a plan of production is drawn with, and what each says of itself by name: the steps, done by a machine, by
 * a player or by another plan; the stores it takes from and gives to; its goals; and the notes on it. Pure.
 */
public final class PlanShapes {

    /** A recipe a machine runs, or a bench. */
    public static final String STEP = "step";
    /** A step no recipe tells of: what a player does, or anything else. */
    public static final String FREE = "free";
    /** Where a thing comes from, or what is left over goes. */
    public static final String STORE = "store";
    /** What the plan is for, and how much of it a minute. */
    public static final String GOAL = "goal";
    /** Words. */
    public static final String NOTE = "note";
    /** Another plan, as one step of this one. */
    public static final String PLAN = "plan";

    /** What a step takes and gives a run, each {@code thing amount}. */
    public static final String TAKES = "takes";
    public static final String GIVES = "gives";
    /** The item that shows the machine, which is also how the machines of a network are counted. */
    public static final String MACHINE = "machine";
    public static final String NAME = "name";
    public static final String RECIPE = "recipe";
    /** How long a run takes: what its recipe says, what the network's machines were seen to take, and the player's. */
    public static final String SECONDS = "seconds";
    public static final String MEASURED = "measured";
    public static final String OWN = "own";
    /** Which of the three it goes by: {@link #MEASURED}, {@link #OWN}, or the recipe's. */
    public static final String TIME = "time";
    /** The energy of a run, in joules. */
    public static final String JOULES = "joules";
    public static final String AT_ONCE = "at_once";
    /** Who does a free step, and how often it works out, in a hundred. */
    public static final String BY = "by";
    public static final String BY_PLAYER = "player";
    public static final String BY_MACHINE = "machine";
    public static final String WORKS_OUT = "works_out";
    /** The thing of a store or a goal. */
    public static final String THING = "thing";
    /** How much of a goal is wanted a minute. */
    public static final String RATE = "rate";
    /** A goal read from a table: the table, the column added up, which rows, the minutes it is wanted in, the sum. */
    public static final String TABLE = "table";
    public static final String COLUMN = "column";
    public static final String WHERE = "where";
    public static final String MINUTES = "minutes";
    public static final String SUM = "sum";
    /** A store the program drew by itself, which goes when nothing of it is needed any more. */
    public static final String BY_ITSELF = "by_itself";
    /** Another network a store's thing comes from, its name. */
    public static final String FROM = "from";
    public static final String WORDS = "words";
    /** The file of a plan used as a step. */
    public static final String FILE = "file";

    /** The machine of what is made at a bench: one computer's bench makes all of them, one after the other. */
    public static final String BENCH = "minecraft:crafting_table";
    /** What begins the id of a thing that is only a word of the player's. */
    public static final String WORD = "word|";

    private PlanShapes() {
    }

    /** The things a shape names in a list, each with its amount. */
    public static List<Amount> amounts(final Shape shape, final String name) {
        final List<Amount> out = new ArrayList<>();
        for (final String one : shape.list(name)) {
            final int space = one.lastIndexOf(' ');
            try {
                out.add(space < 0 ? new Amount(one, 1.0)
                        : new Amount(one.substring(0, space), Double.parseDouble(one.substring(space + 1))));
            } catch (final NumberFormatException none) {
                out.add(new Amount(one, 1.0));
            }
        }
        return out;
    }

    /** Has a shape name those things in a list. */
    public static void amounts(final Shape shape, final String name, final List<Amount> all) {
        shape.list(name, all.stream().map(one -> one.thing() + " " + plain(one.amount())).toList());
    }

    /** How long a run of a step takes, by whichever time it was told to go by. */
    public static double seconds(final Shape shape) {
        final double recipe = shape.number(SECONDS, 1.0);
        return Math.max(0.0, switch (shape.says(TIME)) {
            case MEASURED -> shape.number(MEASURED, recipe);
            case OWN -> shape.number(OWN, recipe);
            default -> recipe;
        });
    }

    /** How much of a goal is wanted a minute. */
    public static double rate(final Shape goal) {
        return Math.max(0.0, goal.says(TABLE).isEmpty() ? goal.number(RATE, 0.0)
                : goal.number(SUM, 0.0) / Math.max(1.0, goal.number(MINUTES, PlanSolver.MINUTE)));
    }

    /** Whether a shape is a step of some kind. */
    public static boolean works(final Shape shape) {
        return shape.type().equals(STEP) || shape.type().equals(FREE) || shape.type().equals(PLAN);
    }

    /** What a step takes and gives, how long and at what cost. */
    public static PlanSolver.Step step(final Shape shape) {
        final double share = shape.type().equals(FREE)
                ? Math.max(0.0, Math.min(100.0, shape.number(WORKS_OUT, 100.0))) / 100.0 : 1.0;
        final List<Amount> gives = amounts(shape, GIVES).stream()
                .map(one -> new Amount(one.thing(), one.amount() * share)).toList();
        return new PlanSolver.Step(shape.id(), amounts(shape, TAKES), gives, seconds(shape),
                shape.number(JOULES, 0.0), (int) shape.number(AT_ONCE, 1.0));
    }

    /** A number as short as it can be written without losing what it says. */
    public static String plain(final double number) {
        return number == Math.rint(number) && Math.abs(number) < 1.0E15 ? Long.toString((long) number)
                : String.format(Locale.ROOT, "%.6f", number).replaceAll("0+$", "");
    }
}

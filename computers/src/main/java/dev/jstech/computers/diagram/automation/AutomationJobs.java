/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram.automation;

import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Line;
import dev.jstech.computers.diagram.Drawing.Shape;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.jetbrains.annotations.Nullable;

/**
 * What a drawing of automation becomes: a job of the network's for every way through it, from what sets it going,
 * through each question by its yes or its no, to what is done (computers/docs/design/programs.md). So a question makes
 * two jobs, each with its own condition. Pure.
 */
public final class AutomationJobs {

    /** What sets it going. */
    public static final String WHEN = "when";
    /** A question with a yes and a no. */
    public static final String IF = "if";
    /** What is done. */
    public static final String DO = "do";
    /** What the network says in its Messenger. */
    public static final String TELL = "tell";
    /** A title over a part of the drawing, and words on it. */
    public static final String HEADING = "heading";
    public static final String NOTE = "note";

    /** The lines: what comes after, and the two ways out of a question. */
    public static final String THEN = "then";
    public static final String YES = "yes";
    public static final String NO = "no";

    /** What a shape is of its type, by this name. */
    public static final String KIND = "kind";
    public static final String BELOW = "below";
    public static final String ABOVE = "above";
    public static final String CLOCK = "clock";
    public static final String EVENT = "event";
    public static final String EVERY = "every";
    public static final String DAY = "day";
    public static final String CRAFT = "craft";
    public static final String BRING = "bring";
    public static final String BUS = "bus";
    public static final String REDSTONE = "redstone";
    public static final String BACKUP = "backup";
    public static final String STATEMENT = "statement";

    /** What a shape says besides. */
    public static final String THING = "thing";
    public static final String AMOUNT = "amount";
    public static final String STAGE = "stage";
    public static final String FROM = "from";
    public static final String NAME = "name";
    public static final String STATE = "state";
    public static final String WORDS = "words";
    public static final String ROOM = "room";

    private static final int MOST_NAME = 64;
    private static final int DEEPEST = 32;

    private AutomationJobs() {
    }

    /**
     * One condition of a job.
     *
     * @param thing  the thing counted, or empty for a day or a time of day
     * @param less   whether it holds below the amount rather than at or over it
     * @param amount how much of the thing
     * @param clock  the time of day, or empty
     * @param day    the day of the week, or empty
     * @param isDay  whether it holds on that day rather than on every other
     */
    public record Condition(String thing, boolean less, long amount, String clock, String day, boolean isDay) {

        /** As a job's WHEN writes it. */
        public String written() {
            if (!this.thing.isEmpty()) {
                return "qty(" + item(this.thing) + ") " + (this.less ? "<" : ">=") + " " + this.amount;
            }
            return this.clock.isEmpty() ? "weekday " + (this.isDay ? "=" : "!=") + " " + quoted(this.day)
                    : "clock = " + quoted(this.clock);
        }

        Condition not() {
            return new Condition(this.thing, !this.less, this.amount, this.clock, this.day, !this.isDay);
        }

        /** Whether it holds with that much of each thing, at that time on that day. */
        public boolean holds(final Map<String, Long> stock, final String clockNow, final String dayNow) {
            if (!this.thing.isEmpty()) {
                return this.less == stock.getOrDefault(this.thing, 0L) < this.amount;
            }
            return this.clock.isEmpty() ? this.isDay == this.day.equalsIgnoreCase(dayNow)
                    : this.clock.equals(clockNow);
        }
    }

    /**
     * A job.
     *
     * @param name       what it is called on the network
     * @param body       what it runs
     * @param trigger    when, from the word EVERY or WHEN on
     * @param conditions what has to hold for it to run, empty for one that goes by the time passed or by an event
     * @param path       the shapes it goes through, from what sets it going to the last thing done
     */
    public record Job(String name, String body, String trigger, List<Condition> conditions, List<Integer> path) {

        public Job {
            conditions = List.copyOf(conditions);
            path = List.copyOf(path);
        }

        /** The statement that makes it. */
        public String written() {
            return "CREATE JOB " + this.name + " AS " + this.body + " " + this.trigger;
        }

        /** Whether it would run now; false for one that no condition tells of. */
        public boolean holds(final Map<String, Long> stock, final String clockNow, final String dayNow) {
            return !this.conditions.isEmpty()
                    && this.conditions.stream().allMatch(one -> one.holds(stock, clockNow, dayNow));
        }

        /** The time of day it waits for, or empty. */
        public String clock() {
            return this.conditions.stream().map(Condition::clock).filter(one -> !one.isEmpty()).findFirst().orElse("");
        }

        /** The day of the week it waits for, or empty for any. */
        public String day() {
            return this.conditions.stream().filter(one -> !one.day().isEmpty() && one.isDay()).map(Condition::day)
                    .findFirst().orElse("");
        }
    }

    /** What keeps a drawing, or a part of it, from being jobs: which shape, and what of it. */
    public record Trouble(int shape, Kind kind) {

        public enum Kind {
            /** A shape does not say all it has to. */
            UNFINISHED,
            /** Nothing comes after it. */
            LEADS_NOWHERE,
            /** Nothing leads to it. */
            NEVER_REACHED,
            /** An event or the time passed cannot wait for a question as well: a job goes by one or the other. */
            ONE_OR_THE_OTHER
        }
    }

    /** What a drawing becomes. */
    public record Reading(List<Job> jobs, List<Trouble> troubles) {

        public Reading {
            jobs = List.copyOf(jobs);
            troubles = List.copyOf(troubles);
        }

        /** The troubles a shape has. */
        public boolean wrong(final int shape) {
            return this.troubles.stream().anyMatch(one -> one.shape() == shape);
        }
    }

    public static Reading of(final Drawing drawing) {
        final List<Job> jobs = new ArrayList<>();
        final Set<Trouble> troubles = new LinkedHashSet<>();
        final Set<String> names = new HashSet<>();
        final Set<Integer> reached = new HashSet<>();
        for (final Shape when : drawing.of(WHEN)) {
            reached.add(when.id());
            if (trigger(when) == null) {
                troubles.add(new Trouble(when.id(), Trouble.Kind.UNFINISHED));
            }
            follow(drawing, when, when, List.of(), List.of(when.id()), new Out(jobs, troubles, names, reached));
        }
        for (final Shape shape : drawing.shapes()) {
            final boolean part = shape.type().equals(IF) || shape.type().equals(DO) || shape.type().equals(TELL);
            if (part && !reached.contains(shape.id())) {
                troubles.add(new Trouble(shape.id(), Trouble.Kind.NEVER_REACHED));
            }
        }
        return new Reading(jobs, List.copyOf(troubles));
    }

    private record Out(List<Job> jobs, Set<Trouble> troubles, Set<String> names, Set<Integer> reached) {
    }

    /* Everything after a shape that is no work: a question's two ways, or what is done, which makes a job. */
    private static void follow(final Drawing drawing, final Shape when, final Shape at,
                               final List<Condition> conditions, final List<Integer> path, final Out out) {
        boolean goesOn = false;
        for (final Line line : drawing.lines()) {
            final Shape next = line.from() == at.id() ? drawing.shape(line.to()) : null;
            if (next == null || path.contains(next.id()) || path.size() > DEEPEST) {
                continue;
            }
            goesOn = true;
            out.reached().add(next.id());
            final List<Integer> longer = with(path, next.id());
            final List<Condition> asked = asked(at, line, conditions);
            if (next.type().equals(IF)) {
                if (question(next) == null) {
                    out.troubles().add(new Trouble(next.id(), Trouble.Kind.UNFINISHED));
                }
                follow(drawing, when, next, asked, longer, out);
            } else if (next.type().equals(DO) || next.type().equals(TELL)) {
                job(drawing, when, next, asked, longer, out);
            }
        }
        if (!goesOn) {
            out.troubles().add(new Trouble(at.id(), Trouble.Kind.LEADS_NOWHERE));
        }
    }

    /* What is asked once a line out of a shape was taken: a question asks its own or the opposite. */
    private static List<Condition> asked(final Shape at, final Line line, final List<Condition> before) {
        final Condition question = at.type().equals(IF) ? question(at) : null;
        return question == null ? before : with(before, line.kind().equals(NO) ? question.not() : question);
    }

    private static void job(final Drawing drawing, final Shape when, final Shape first,
                            final List<Condition> asked, final List<Integer> path, final Out out) {
        final List<String> statements = new ArrayList<>();
        List<Integer> whole = path;
        Shape at = first;
        while (at != null) {
            final String statement = statement(at);
            if (statement == null) {
                out.troubles().add(new Trouble(at.id(), Trouble.Kind.UNFINISHED));
                return;
            }
            statements.add(statement);
            final Shape next = after(drawing, at, whole);
            if (next != null) {
                out.reached().add(next.id());
                whole = with(whole, next.id());
            }
            at = next;
        }
        final String trigger = trigger(when);
        if (trigger == null || path.stream().map(drawing::shape).anyMatch(one -> one != null
                && one.type().equals(IF) && question(one) == null)) {
            return;
        }
        final List<Condition> all = new ArrayList<>(conditions(when));
        if (all.isEmpty() && !asked.isEmpty()) {
            out.troubles().add(new Trouble(when.id(), Trouble.Kind.ONE_OR_THE_OTHER));
            return;
        }
        all.addAll(asked);
        final String body = statements.size() == 1 ? statements.getFirst()
                : "{ " + String.join("; ", statements) + " }";
        out.jobs().add(new Job(name(when, first, out.names()), body, all.isEmpty() ? trigger
                : "WHEN " + all.stream().map(Condition::written).collect(Collectors.joining(" AND ")), all, whole));
    }

    @Nullable
    private static Shape after(final Drawing drawing, final Shape at, final List<Integer> path) {
        return drawing.lines().stream().filter(line -> line.from() == at.id() && !path.contains(line.to()))
                .map(line -> drawing.shape(line.to())).filter(one -> one != null
                        && (one.type().equals(DO) || one.type().equals(TELL))).findFirst().orElse(null);
    }

    // what each shape says, as IQL

    /** What sets a job going, as IQL, or null while the shape does not say it all. */
    @Nullable
    public static String trigger(final Shape when) {
        if (!conditions(when).isEmpty()) {
            return "WHEN " + conditions(when).stream().map(Condition::written).collect(Collectors.joining(" AND "));
        }
        return switch (when.says(KIND)) {
            case EVENT -> when.says(EVENT).isEmpty() ? null : "WHEN EVENT " + when.says(EVENT) + " "
                    + (when.says(STAGE).isEmpty() ? "COMING" : when.says(STAGE));
            case EVERY -> when.says(EVERY).isEmpty() ? null : "EVERY " + when.says(EVERY);
            default -> null;
        };
    }

    private static List<Condition> conditions(final Shape when) {
        return switch (when.says(KIND)) {
            case BELOW, ABOVE -> when.says(THING).isEmpty() ? List.of() : List.of(new Condition(when.says(THING),
                    when.says(KIND).equals(BELOW), (long) when.number(AMOUNT, 0.0), "", "", true));
            case CLOCK -> {
                final List<Condition> out = new ArrayList<>();
                if (when.says(CLOCK).matches("\\d{2}:\\d{2}")) {
                    out.add(new Condition("", false, 0L, when.says(CLOCK), "", true));
                    if (!when.says(DAY).isEmpty()) {
                        out.addFirst(new Condition("", false, 0L, "", when.says(DAY), true));
                    }
                }
                yield out;
            }
            default -> List.of();
        };
    }

    @Nullable
    private static Condition question(final Shape shape) {
        if (shape.says(KIND).equals(DAY)) {
            return shape.says(DAY).isEmpty() ? null : new Condition("", false, 0L, "", shape.says(DAY), true);
        }
        return shape.says(THING).isEmpty() ? null : new Condition(shape.says(THING),
                shape.says(KIND).equals(BELOW), (long) shape.number(AMOUNT, 0.0), "", "", true);
    }

    /** What is done, as IQL, or null while the shape does not say it all. */
    @Nullable
    public static String statement(final Shape shape) {
        final long amount = Math.max(1L, (long) shape.number(AMOUNT, 1.0));
        final String thing = shape.says(THING);
        final String name = shape.says(NAME);
        if (shape.type().equals(TELL)) {
            return shape.says(WORDS).isBlank() ? null : "TELL " + quoted(shape.says(WORDS))
                    + (shape.says(ROOM).isBlank() ? "" : " IN " + quoted(shape.says(ROOM)));
        }
        return switch (shape.says(KIND)) {
            case CRAFT -> thing.isEmpty() ? null : "CRAFT " + amount + " " + item(thing);
            case BRING -> thing.isEmpty() || shape.says(FROM).isEmpty() ? null : "RECEIVE " + amount + " "
                    + item(thing) + " FROM NETWORK " + quoted(shape.says(FROM));
            case BUS -> name.isEmpty() ? null : "SET BUS " + quoted(name) + " " + on(shape);
            case REDSTONE -> name.isEmpty() ? null : "SET REDSTONE " + quoted(name) + " OUT "
                    + (on(shape).equals("ON") ? "15" : "0");
            case BACKUP -> name.isEmpty() ? null : "BACKUP " + (name.matches("\\w+") ? name : quoted(name));
            case STATEMENT -> shape.says(WORDS).isBlank() ? null
                    : shape.says(WORDS).strip().replaceAll(";\\s*$", "");
            default -> null;
        };
    }

    private static String on(final Shape shape) {
        return shape.says(STATE).equalsIgnoreCase("off") ? "OFF" : "ON";
    }

    /** What the language calls a thing: its id, a game's own without the {@code minecraft:}. */
    public static String item(final String thing) {
        final String id = thing.substring(thing.indexOf('|') + 1);
        return id.startsWith("minecraft:") ? id.substring("minecraft:".length()) : id;
    }

    private static String quoted(final String words) {
        final String line = words.replace('\n', ' ');
        return line.contains("'") ? "\"" + line.replace('"', '\'') + "\"" : "'" + line + "'";
    }

    // names

    /* A name of its own for each job, made of what it does and why, unless the player gave the first thing done one. */
    private static String name(final Shape when, final Shape first, final Set<String> taken) {
        final String given = plain(first.says("job"));
        final String base = given.isEmpty() ? made(when, first) : given;
        String name = base;
        for (int number = 2; !taken.add(name); number++) {
            name = base + "_" + number;
        }
        return name;
    }

    private static String made(final Shape when, final Shape first) {
        final String why = switch (when.says(KIND)) {
            case BELOW -> "low";
            case ABOVE -> "high";
            case CLOCK -> when.says(DAY).isEmpty() ? "day" : "week";
            case EVENT -> when.says(STAGE).isEmpty() ? "coming" : when.says(STAGE);
            default -> "often";
        };
        final String what = !first.says(THING).isEmpty() ? item(first.says(THING))
                : !first.says(NAME).isEmpty() ? first.says(NAME) : first.type().equals(TELL) ? TELL
                : first.says(KIND);
        final String both = plain(what.substring(what.indexOf(':') + 1) + "_" + why);
        return both.isEmpty() ? "job" : both;
    }

    private static String plain(final String words) {
        final String out = words.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
        return out.length() > MOST_NAME - 4 ? out.substring(0, MOST_NAME - 4) : out;
    }

    private static <T> List<T> with(final List<T> list, final T one) {
        final List<T> out = new ArrayList<>(list);
        out.add(one);
        return out;
    }
}

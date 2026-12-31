/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * {@code WAIT} in a procedure's, a trigger's or a job's body (computers/docs/design/databases.md and operations.md):
 * the rest of the body runs later, and nothing holds the tick meanwhile. {@code WAIT n} waits that much of the game's
 * time: a bare number is seconds ({@code WAIT 30}); {@code t}, {@code s}, {@code m} and {@code h} name ticks, seconds,
 * minutes and hours. {@code WAIT FOR OPERATION id} waits until that Operation settles, {@code @last} being the last one
 * the body started; {@code WAIT UNTIL STOCK item >= n} until the network keeps that much of an item. Either may end
 * with {@code TIMEOUT t}, after which the body stops instead of going on.
 *
 * <p>Pure: no part of the game.
 */
public final class IqlWait {

    /** What a statement that is no WAIT waits: nothing. */
    public static final long NOT_A_WAIT = -1L;
    /** No time given: a wait for a condition kept until the condition holds. */
    public static final long NO_TIMEOUT = 0L;
    /** The last Operation the body started, in a WAIT FOR OPERATION. */
    public static final String LAST = "@last";

    private IqlWait() {
    }

    /** Whether {@code statement} is a WAIT. */
    public static boolean isWait(final String statement) {
        final String text = statement.strip();
        return text.length() >= 4 && text.substring(0, 4).equalsIgnoreCase("WAIT")
                && (text.length() == 4 || Character.isWhitespace(text.charAt(4)));
    }

    /**
     * The ticks {@code statement} waits, or {@link #NOT_A_WAIT} for a statement that is no WAIT; for a wait on a
     * condition, its timeout ({@link #NO_TIMEOUT} for none).
     */
    public static long ticksOf(final String statement) {
        final Wait wait = read(statement);
        return wait == null ? NOT_A_WAIT : wait.ticks();
    }

    /** What the WAIT {@code statement} waits for, or null for a statement that is no WAIT. */
    public static Wait read(final String statement) {
        if (!isWait(statement)) {
            return null;
        }
        final String after = statement.strip().substring(4).strip();
        if (after.isEmpty()) {
            throw IqlError.of(IqlError.WAIT_NEEDS_TIME);
        }
        final IqlCursor at = new IqlCursor(IqlLexer.lex(after));
        if (at.take("FOR")) {
            at.expect("OPERATION");
            final String id = at.name(IqlError.AN_OPERATION_ID);
            return new Wait(timeout(at), new Until(Until.Kind.OPERATION, id, "", Compare.AT_LEAST, 0L));
        }
        if (at.take("UNTIL")) {
            at.expect("STOCK");
            final String item = at.name(IqlError.AN_ITEM);
            final Compare compare = Compare.read(at.operator());
            final long amount = at.count();
            if (amount < 0L) {
                throw IqlError.of(IqlError.EXPECTED, IqlError.A_QUANTITY);
            }
            return new Wait(timeout(at), new Until(Until.Kind.STOCK, "", item, compare, amount));
        }
        return new Wait(IqlDuration.toTicks(after.toLowerCase(Locale.ROOT)), null);
    }

    /* An optional TIMEOUT closing a wait on a condition, and nothing after it. */
    private static long timeout(final IqlCursor at) {
        final long ticks = at.take("TIMEOUT") ? at.duration() : NO_TIMEOUT;
        at.end();
        return ticks;
    }

    /** How a WAIT UNTIL STOCK compares the stock with its amount, with the name it is saved by. */
    public enum Compare implements IStableName {
        /** {@code >=} */
        AT_LEAST(">=", "at_least"),
        /** {@code >} */
        MORE(">", "more"),
        /** {@code <=} */
        AT_MOST("<=", "at_most"),
        /** {@code <} */
        LESS("<", "less"),
        /** {@code =} */
        EQUAL("=", "equal");

        private final String symbol;
        private final String serializedName;

        private static final StableNames<Compare> NAMES = StableNames.of(Compare.class);

        Compare(final String symbol, final String serializedName) {
            this.symbol = symbol;
            this.serializedName = serializedName;
        }

        /** The comparison saved as {@code name}, or null when none is. */
        @Nullable
        public static Compare named(final String name) {
            return NAMES.find(name);
        }

        @Override
        public String serializedName() {
            return serializedName;
        }

        /** Whether {@code stock} meets {@code amount} as this compares them. */
        public boolean holds(final long stock, final long amount) {
            return switch (this) {
                case AT_LEAST -> stock >= amount;
                case MORE -> stock > amount;
                case AT_MOST -> stock <= amount;
                case LESS -> stock < amount;
                case EQUAL -> stock == amount;
            };
        }

        /** How it is written. */
        public String symbol() {
            return symbol;
        }

        /** The comparison written {@code symbol}. */
        public static Compare read(final String symbol) {
            for (final Compare compare : values()) {
                if (compare.symbol.equals(symbol)) {
                    return compare;
                }
            }
            throw IqlError.of(IqlError.EXPECTED_GOT, IqlError.A_COMPARISON, symbol);
        }
    }

    /**
     * What a WAIT waits for.
     *
     * @param ticks for a timed wait, how long; for a wait on a condition, its timeout or {@link #NO_TIMEOUT}
     * @param until the condition, or null for a timed wait
     */
    public record Wait(long ticks, Until until) {
    }

    /**
     * The condition a WAIT waits on.
     *
     * @param kind      an Operation settling or the stock reaching an amount
     * @param operation the Operation's id, or {@link #LAST}, for an Operation
     * @param item      the item, for the stock
     * @param compare   how the stock compares with {@code amount}
     * @param amount    the amount, for the stock
     */
    public record Until(Kind kind, String operation, String item, Compare compare, long amount) {

        /** What it waits on, with the name it is saved by. */
        public enum Kind implements IStableName {
            /** An Operation settling. */
            OPERATION("operation"),
            /** The stock of an item. */
            STOCK("stock");

            private final String serializedName;

            private static final StableNames<Kind> NAMES = StableNames.of(Kind.class);

            Kind(final String serializedName) {
                this.serializedName = serializedName;
            }

            /** The kind saved as {@code name}, or null when none is. */
            @Nullable
            public static Kind named(final String name) {
                return NAMES.find(name);
            }

            @Override
            public String serializedName() {
                return serializedName;
            }
        }
    }

    /**
     * A body left waiting: when it goes on, whose it is, and the statements still to run.
     *
     * @param due        the game time it goes on at, or, waiting on a condition, gives up at ({@link Long#MAX_VALUE}
     *                   for never)
     * @param name       the procedure, trigger or job it belongs to
     * @param statements the statements still to run, their parameters already given
     * @param actor      who it runs for: "job:" and a job's name, a player's id, or none
     * @param until      the condition it waits on, or null for a timed wait; an Operation's id already the full id
     * @param last       the id of the last Operation the body started, for a later {@code @last}; empty for none
     * @param done       how many statements of the body came before those still to run, the WAIT among them, so that
     *                   one that stops is named by its place in the body as it was written
     */
    public record Paused(long due, String name, List<String> statements, String actor, Until until, String last,
                         int done) {

        public Paused {
            statements = List.copyOf(statements);
            last = last == null ? "" : last;
            done = Math.max(0, done);
        }

        /** A body left waiting whose place in the body is not known, as one saved before places were kept. */
        public Paused(final long due, final String name, final List<String> statements, final String actor,
                      final Until until, final String last) {
            this(due, name, statements, actor, until, last, 0);
        }

        /** A body left at a timed WAIT, having started no Operation. */
        public Paused(final long due, final String name, final List<String> statements, final String actor) {
            this(due, name, statements, actor, null, "");
        }
    }
}

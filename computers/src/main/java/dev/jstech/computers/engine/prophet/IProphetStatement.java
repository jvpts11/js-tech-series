/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jetbrains.annotations.Nullable;

/**
 * A statement of the Prophet Database that the language's core does not have: a state the network is to keep, a
 * watch, a state or a watch let go, or the list of them.
 *
 * <pre>
 * KEEP steel_ingot &gt;= 10000
 * KEEP Tin Ingot &gt;= 128
 * KEEP uranium_fuel BETWEEN 500 AND 1000
 * WATCH redstone &lt; 500 DO CRAFT redstone TO 1000
 * FORGET steel_ingot
 * FORGET WATCH 2
 * SHOW STATES
 * </pre>
 *
 * <p>Anything else is the language's core, which the engine hands on as it came. Pure logic, so its tests run
 * without the game.
 */
public sealed interface IProphetStatement {

    /** A KEEP with no upper end to its band. */
    long UNBOUNDED = Long.MAX_VALUE;

    /** What a statement that starts with one of YourIQL's words but goes on wrong is about, for the usage to show. */
    String BAD_KEEP = "keep";
    String BAD_WATCH = "watch";
    String BAD_FORGET = "forget";

    /**
     * Reads {@code input}: the statement it is, a {@link Malformed} one when it starts with one of YourIQL's own words
     * and goes on wrong, or null when it is the language's core.
     */
    @Nullable
    static IProphetStatement parse(final String input) {
        String text = input.strip();
        while (text.endsWith(";")) {
            text = text.substring(0, text.length() - 1).strip();
        }
        final String[] words = text.split("\\s+");
        if (words.length == 0 || words[0].isEmpty()) {
            return null;
        }
        final String first = words[0].toUpperCase(Locale.ROOT);
        return switch (first) {
            case "KEEP" -> keep(words);
            case "WATCH" -> watch(text, words);
            case "FORGET" -> forget(words);
            case "SHOW" -> words.length == 2 && words[1].equalsIgnoreCase("STATES") ? new ShowStates() : null;
            default -> null;
        };
    }

    /*
     * The item is every word between the statement's own word and what follows the item, so a name of several words
     * (the name the game shows, as Tin Ingot) needs no quotes; quotes round it are taken off.
     */
    private static IProphetStatement keep(final String[] words) {
        final int last = words.length - 1;
        if (words.length >= 4 && words[last - 1].equals(">=")) {
            final long lower = number(words[last]);
            return lower < 0 ? new Malformed(BAD_KEEP) : new Keep(name(words, 1, last - 1), lower, UNBOUNDED);
        }
        if (words.length >= 6 && words[last - 3].equalsIgnoreCase("BETWEEN")
                && words[last - 1].equalsIgnoreCase("AND")) {
            final long lower = number(words[last - 2]);
            final long upper = number(words[last]);
            return lower < 0 || upper < lower ? new Malformed(BAD_KEEP)
                    : new Keep(name(words, 1, last - 3), lower, upper);
        }
        return new Malformed(BAD_KEEP);
    }

    private static IProphetStatement watch(final String text, final String[] words) {
        // The comparison is the first word after the item that is one, with a number and DO after it.
        for (int at = 2; at + 3 < words.length; at++) {
            final Comparison comparison = Comparison.of(words[at]);
            final long threshold = number(words[at + 1]);
            if (comparison == null || threshold < 0 || !words[at + 2].equalsIgnoreCase("DO")) {
                continue;
            }
            /*
             * The action is the rest of the statement as written, from the word after DO, found by counting words in
             * the text itself: a place found in an upper-cased copy is off wherever a letter grows when upper-cased
             * (an item named with an "ß" put it past the end), and an item named "do" is not the DO before the action.
             */
            final Matcher word = Pattern.compile("\\S+").matcher(text);
            int actionAt = text.length();
            for (int i = 0; i < at + 3 && word.find(); i++) {
                actionAt = word.end();
            }
            final String action = text.substring(actionAt).strip();
            return action.isEmpty() ? new Malformed(BAD_WATCH)
                    : new Watch(name(words, 1, at), comparison, threshold, action);
        }
        return new Malformed(BAD_WATCH);
    }

    private static IProphetStatement forget(final String[] words) {
        if (words.length == 3 && words[1].equalsIgnoreCase("WATCH")) {
            final long number = number(words[2]);
            return number <= 0 || number > Integer.MAX_VALUE ? new Malformed(BAD_FORGET)
                    : new ForgetWatch((int) number);
        }
        return words.length >= 2 ? new Forget(name(words, 1, words.length)) : new Malformed(BAD_FORGET);
    }

    /* The words from {@code from} up to {@code to} as one name, with quotes round it taken off. */
    private static String name(final String[] words, final int from, final int to) {
        final String joined = String.join(" ", List.of(words).subList(from, to));
        final boolean quoted = joined.length() >= 2 && (joined.startsWith("\"") && joined.endsWith("\"")
                || joined.startsWith("'") && joined.endsWith("'"));
        return quoted ? joined.substring(1, joined.length() - 1).strip() : joined;
    }

    /* A whole number written in digits, or -1 when it is not one. */
    private static long number(final String word) {
        if (word.isEmpty() || word.length() > 18) {
            return -1;
        }
        for (int i = 0; i < word.length(); i++) {
            if (!Character.isDigit(word.charAt(i))) {
                return -1;
            }
        }
        return Long.parseLong(word);
    }

    /**
     * Keep at least {@code lower} of {@code item}, counting what is on its way; an upper end only says where the
     * level stops being where it should be, since nothing is thrown away to bring it down.
     */
    record Keep(String item, long lower, long upper) implements IProphetStatement {
    }

    /** When {@code item} meets the comparison, run {@code action} once, and again only after it stopped meeting it. */
    record Watch(String item, Comparison comparison, long threshold, String action) implements IProphetStatement {
    }

    /** Let go of the state kept for {@code item}. */
    record Forget(String item) implements IProphetStatement {
    }

    /** Let go of watch number {@code number}. */
    record ForgetWatch(int number) implements IProphetStatement {
    }

    /** List the states and the watches. */
    record ShowStates() implements IProphetStatement {
    }

    /** One of YourIQL's own statements written wrong: {@code what} is one of the {@code BAD_} words. */
    record Malformed(String what) implements IProphetStatement {
    }

    /** How a watch compares a level with its threshold. */
    enum Comparison {
        BELOW("<"),
        AT_MOST("<="),
        ABOVE(">"),
        AT_LEAST(">=");

        private final String symbol;

        Comparison(final String symbol) {
            this.symbol = symbol;
        }

        /** The comparison written {@code symbol}, or null when there is none. */
        @Nullable
        static Comparison of(final String symbol) {
            for (final Comparison comparison : List.of(BELOW, AT_MOST, ABOVE, AT_LEAST)) {
                if (comparison.symbol.equals(symbol)) {
                    return comparison;
                }
            }
            return null;
        }

        /** How it is written. */
        String symbol() {
            return symbol;
        }

        /** Whether {@code level} meets it against {@code threshold}. */
        boolean test(final long level, final long threshold) {
            return switch (this) {
                case BELOW -> level < threshold;
                case AT_MOST -> level <= threshold;
                case ABOVE -> level > threshold;
                case AT_LEAST -> level >= threshold;
            };
        }
    }
}

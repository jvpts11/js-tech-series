/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.hyper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiPredicate;

/**
 * HyperDeck's scripting language (computers/docs/design/programs.md), the part of HyperTalk a button's script needs:
 * a handler ({@code on mouseUp} to {@code end mouseUp}), {@code put <value> into <name>}, {@code if <test> then},
 * {@code else}, {@code end if}, {@code craft <count> of <item>}, {@code answer <value>} and {@code go to next card},
 * {@code go to previous card} or {@code go home}. A value is a number, a quoted word, a name put into before,
 * {@code field "Name"}, {@code the count of <item> in the network}, or two of them joined by {@code &}, {@code +} or
 * {@code -}; a test compares two values with {@code <}, {@code >}, {@code =}, {@code <=} or {@code >=}.
 *
 * <p>Pure: what a script reads and does goes through {@link IHost}, so it runs the same in a window and in a test.
 */
public final class HyperScript {

    /** What a script asks of the stack and the network it runs in. */
    public interface IHost {

        /** The words in the card's field {@code name}, empty for no such field. */
        String field(String name);

        /** How many of {@code item} the network holds. */
        long countInNetwork(String item);

        /** Asks the network to craft {@code count} of {@code item}. */
        void craft(long count, String item);

        /** Shows {@code words} in a dialog, as answer does. */
        void answer(String words);

        /** Goes to the next card (+1), the previous (-1), or home (0). */
        void go(int where);
    }

    /** What a run came to: whether it ran to its end, and the line it stopped on when it did not. */
    public record Outcome(boolean ran, String stoppedAt) {
    }

    /* How many lines one run may run, so a script that loops on itself ends. */
    private static final int MOST_STEPS = 1_000;
    /* Where what follows "craft " starts in a line. */
    private static final int CRAFT_WORD = 6;
    /* The comparisons a test makes, the two-letter signs first so "<=" is not read as "<". */
    private static final Map<String, BiPredicate<Long, Long>> COMPARISONS = comparisons();

    private HyperScript() {
    }

    /** Runs the {@code handler} of {@code script} ("mouseUp"), against {@code host}. */
    public static Outcome run(final String script, final String handler, final IHost host) {
        final List<String> lines = new ArrayList<>();
        boolean inside = false;
        for (final String raw : script.split("\n")) {
            final String line = raw.trim();
            if (line.equalsIgnoreCase("on " + handler)) {
                inside = true;
            } else if (line.equalsIgnoreCase("end " + handler)) {
                inside = false;
            } else if (inside && !line.isEmpty() && !line.startsWith("--")) {
                lines.add(line);
            }
        }
        final Map<String, String> names = new HashMap<>();
        // Each if's state: whether its branch runs now, and whether the if it sits in runs at all.
        final List<boolean[]> ifs = new ArrayList<>();
        int steps = 0;
        for (final String line : lines) {
            if (++steps > MOST_STEPS) {
                return new Outcome(false, line);
            }
            final String lower = line.toLowerCase(Locale.ROOT);
            final boolean live = ifs.isEmpty() || ifs.getLast()[0];
            if (lower.startsWith("if ") && lower.endsWith(" then")) {
                final boolean outer = live;
                final boolean test = outer && test(line.substring(3, line.length() - 5).trim(), names, host);
                ifs.add(new boolean[] {test, outer});
                continue;
            }
            if (lower.equals("else")) {
                if (ifs.isEmpty()) {
                    return new Outcome(false, line);
                }
                final boolean[] top = ifs.getLast();
                top[0] = top[1] && !top[0];
                continue;
            }
            if (lower.equals("end if")) {
                if (ifs.isEmpty()) {
                    return new Outcome(false, line);
                }
                ifs.removeLast();
                continue;
            }
            if (!live) {
                continue;
            }
            if (!step(line, lower, names, host)) {
                return new Outcome(false, line);
            }
        }
        return new Outcome(true, "");
    }

    /* One command; false for one the language does not know. */
    private static boolean step(final String line, final String lower, final Map<String, String> names,
                                final IHost host) {
        if (lower.startsWith("put ") && lower.contains(" into ")) {
            final int into = lower.lastIndexOf(" into ");
            names.put(line.substring(into + 6).trim().toLowerCase(Locale.ROOT),
                    value(line.substring(4, into).trim(), names, host));
            return true;
        }
        if (lower.startsWith("craft ")) {
            // The "of" between the count and the item, never one inside a quoted name ("Block of Iron") nor in a count
            // read from the network ("the count of x in the network").
            final int network = lower.indexOf(" in the network");
            final int from = lower.startsWith("craft the count of ") && network > 0 ? network : CRAFT_WORD;
            final int of = firstOutsideQuotes(lower, " of ", from);
            if (of < 0) {
                return false;
            }
            final long count = number(value(line.substring(CRAFT_WORD, of).trim(), names, host));
            if (count < 1) {
                return false;
            }
            host.craft(count, value(line.substring(of + 4).trim(), names, host));
            return true;
        }
        if (lower.startsWith("answer ")) {
            host.answer(value(line.substring(7).trim(), names, host));
            return true;
        }
        if (lower.equals("go to next card") || lower.equals("go next card") || lower.equals("go next")) {
            host.go(1);
            return true;
        }
        if (lower.equals("go to previous card") || lower.equals("go prev") || lower.equals("go previous card")) {
            host.go(-1);
            return true;
        }
        if (lower.equals("go home")) {
            host.go(0);
            return true;
        }
        return false;
    }

    /* A test: two values compared, the longest comparison sign first. */
    private static boolean test(final String expr, final Map<String, String> names, final IHost host) {
        for (final Map.Entry<String, BiPredicate<Long, Long>> sign : COMPARISONS.entrySet()) {
            final int at = firstOutsideQuotes(expr, sign.getKey(), 1);
            if (at > 0) {
                final String left = value(expr.substring(0, at).trim(), names, host);
                final String right = value(expr.substring(at + sign.getKey().length()).trim(), names, host);
                // Words are equal whatever their case; only numbers are greater or smaller.
                if (sign.getKey().equals("=") && !(isNumber(left) && isNumber(right))) {
                    return left.equalsIgnoreCase(right);
                }
                return sign.getValue().test(number(left), number(right));
            }
        }
        return !value(expr, names, host).isEmpty();
    }

    /* A value: a join of parts by &, then sums and differences of numbers. */
    static String value(final String expr, final Map<String, String> names, final IHost host) {
        final int amp = outsideQuotes(expr, '&');
        if (amp >= 0) {
            return value(expr.substring(0, amp).trim(), names, host) + value(expr.substring(amp + 1).trim(), names,
                    host);
        }
        // Split at the last sign of either kind, so a run of sums and differences is read from left to right.
        final int sign = Math.max(outsideQuotes(expr, '-'), outsideQuotes(expr, '+'));
        if (sign > 0) {
            final long left = number(value(expr.substring(0, sign).trim(), names, host));
            final long right = number(value(expr.substring(sign + 1).trim(), names, host));
            return String.valueOf(expr.charAt(sign) == '+' ? left + right : left - right);
        }
        return atom(expr, names, host);
    }

    private static String atom(final String expr, final Map<String, String> names, final IHost host) {
        final String lower = expr.toLowerCase(Locale.ROOT);
        if (expr.length() >= 2 && expr.startsWith("\"") && expr.endsWith("\"")) {
            return expr.substring(1, expr.length() - 1);
        }
        if (lower.startsWith("field ")) {
            return host.field(atom(expr.substring(6).trim(), names, host));
        }
        if (lower.startsWith("the count of ") && lower.endsWith(" in the network")) {
            final String item = value(expr.substring(13, expr.length() - 15).trim(), names, host);
            return String.valueOf(host.countInNetwork(item));
        }
        if (isNumber(expr)) {
            return expr;
        }
        return names.getOrDefault(lower, expr);
    }

    private static Map<String, BiPredicate<Long, Long>> comparisons() {
        final Map<String, BiPredicate<Long, Long>> out = new LinkedHashMap<>();
        out.put("<=", (a, b) -> a <= b);
        out.put(">=", (a, b) -> a >= b);
        out.put("<", (a, b) -> a < b);
        out.put(">", (a, b) -> a > b);
        out.put("=", Long::equals);
        return out;
    }

    /* Where {@code needle} first stands outside quotes in {@code text}, at or after {@code from}, or -1. */
    private static int firstOutsideQuotes(final String text, final String needle, final int from) {
        boolean quoted = false;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '"') {
                quoted = !quoted;
            } else if (!quoted && i >= from && text.startsWith(needle, i)) {
                return i;
            }
        }
        return -1;
    }

    private static int outsideQuotes(final String expr, final char sign) {
        boolean quoted = false;
        for (int i = expr.length() - 1; i >= 0; i--) {
            final char c = expr.charAt(i);
            if (c == '"') {
                quoted = !quoted;
            } else if (c == sign && !quoted) {
                return i;
            }
        }
        return -1;
    }

    private static boolean isNumber(final String text) {
        if (text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i)) && !(i == 0 && text.charAt(i) == '-')) {
                return false;
            }
        }
        return true;
    }

    private static long number(final String text) {
        try {
            return Long.parseLong(text.trim());
        } catch (final NumberFormatException e) {
            return 0L;
        }
    }
}

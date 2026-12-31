/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.sh;

import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * What {@code sed} is told to do with the lines it reads: {@code s/old/new/}, {@code d}, {@code p}, {@code q},
 * {@code y/abc/xyz/}, and {@code a}, {@code i} and {@code c} with the text after them, each on every line or only on
 * the ones an address picks: a number, {@code $} for the last, a pattern between slashes, or two of those for all the
 * lines from one to the other.
 *
 * <p>Pure: lines in, lines out.
 */
public final class SedScript {

    private final List<Order> orders;

    private SedScript(final List<Order> orders) {
        this.orders = List.copyOf(orders);
    }

    /** Reads one, or gives null when it is not written as sed's are. */
    @Nullable
    public static SedScript of(final String written, final boolean extended) {
        final Reader reader = new Reader(written, extended);
        final List<Order> orders = reader.read();
        return orders == null ? null : new SedScript(orders);
    }

    /**
     * Does it to {@code lines}.
     *
     * @param quiet whether only what a {@code p} asks for is printed, as {@code -n} has it
     */
    public List<String> run(final List<String> lines, final boolean quiet) {
        final List<String> out = new ArrayList<>();
        final boolean[] within = new boolean[this.orders.size()];
        for (int number = 1; number <= lines.size(); number++) {
            String line = lines.get(number - 1);
            final boolean last = number == lines.size();
            final List<String> after = new ArrayList<>();
            boolean gone = false;
            boolean over = false;
            for (int at = 0; at < this.orders.size() && !gone && !over; at++) {
                final Order order = this.orders.get(at);
                if (!order.picks(line, number, last, within, at)) {
                    continue;
                }
                switch (order.verb()) {
                    case 's' -> {
                        final String changed = order.pattern().replaced(line, order.text(), order.from(),
                                order.every());
                        line = changed == null ? line : changed;
                        if (changed != null && order.prints()) {
                            out.add(line);
                        }
                    }
                    case 'y' -> line = turned(line, order.text(), order.other());
                    case 'p' -> out.add(line);
                    case 'i' -> out.add(order.text());
                    case 'a' -> after.add(order.text());
                    case 'c' -> {
                        out.add(order.text());
                        gone = true;
                    }
                    case 'd' -> gone = true;
                    default -> over = true;
                }
            }
            if (!gone && !quiet) {
                out.add(line);
            }
            out.addAll(after);
            if (over) {
                break;
            }
        }
        return out;
    }

    private static String turned(final String line, final String from, final String to) {
        final StringBuilder out = new StringBuilder(line.length());
        for (int i = 0; i < line.length(); i++) {
            final int at = from.indexOf(line.charAt(i));
            out.append(at < 0 ? line.charAt(i) : to.charAt(at));
        }
        return out.toString();
    }

    /** Which lines an order is for: one by number, the last ({@code $}), or those holding a pattern. */
    private record Address(int number, boolean last, @Nullable LinePattern pattern) {

        boolean is(final String line, final int at, final boolean lastLine) {
            return this.pattern != null ? this.pattern.in(line) : this.last ? lastLine : at == this.number;
        }
    }

    /**
     * One order.
     *
     * @param first  the lines it is for, or where they begin; null for every line
     * @param second where they end, or null for a single address
     * @param not    whether it is for the lines the address does not pick
     * @param from   the first find an {@code s} changes, counted from 1
     * @param every  whether it changes the ones after it too
     * @param prints whether it prints a line it changed
     */
    private record Order(@Nullable Address first, @Nullable Address second, boolean not, char verb,
                         @Nullable LinePattern pattern, String text, String other, int from, boolean every,
                         boolean prints) {

        /* Whether it is for this line; {@code within} keeps which orders are between their two addresses. */
        boolean picks(final String line, final int number, final boolean last, final boolean[] within, final int at) {
            if (this.first == null) {
                return true;
            }
            if (this.second == null) {
                return this.first.is(line, number, last) != this.not;
            }
            boolean in = within[at];
            if (in) {
                within[at] = !ends(line, number, last);
            } else if (this.first.is(line, number, last)) {
                in = true;
                // A second address that is a number already gone by picks the first line alone.
                within[at] = this.second.pattern() != null || this.second.last() && !last
                        || this.second.number() > number;
            }
            return in != this.not;
        }

        private boolean ends(final String line, final int number, final boolean last) {
            return this.second.is(line, number, last) || this.second.pattern() == null && !this.second.last()
                    && number >= this.second.number();
        }
    }

    /** One pass over a script, letter by letter. */
    private static final class Reader {

        private final String written;
        private final boolean extended;
        private int at;

        Reader(final String written, final boolean extended) {
            this.written = written;
            this.extended = extended;
        }

        @Nullable
        List<Order> read() {
            final List<Order> orders = new ArrayList<>();
            while (true) {
                skip(" \t;\n");
                if (this.at >= this.written.length()) {
                    return orders;
                }
                final Order order = order();
                if (order == null) {
                    return null;
                }
                orders.add(order);
            }
        }

        @Nullable
        private Order order() {
            final int before = this.at;
            final Address first = address();
            if (first == null && this.at != before) {
                return null;
            }
            Address second = null;
            if (first != null && take(',')) {
                second = address();
                if (second == null) {
                    return null;
                }
            }
            skip(" \t");
            final boolean not = take('!');
            skip(" \t");
            if (this.at >= this.written.length()) {
                return null;
            }
            final char verb = this.written.charAt(this.at++);
            return switch (verb) {
                case 's' -> change(first, second, not);
                case 'y' -> {
                    final char mark = mark();
                    final String from = until(mark, false);
                    final String to = from == null ? null : until(mark, false);
                    yield to == null || from.length() != to.length() ? null
                            : new Order(first, second, not, 'y', null, from, to, 1, false, false);
                }
                case 'a', 'i', 'c' -> new Order(first, second, not, verb, null, rest(), "", 1, false, false);
                case 'd', 'p', 'q' -> new Order(first, second, not, verb, null, "", "", 1, false, false);
                default -> null;
            };
        }

        @Nullable
        private Order change(@Nullable final Address first, @Nullable final Address second, final boolean not) {
            final char mark = mark();
            final String old = until(mark, true);
            final String put = old == null ? null : until(mark, false);
            if (put == null) {
                return null;
            }
            boolean every = false;
            boolean prints = false;
            boolean ignoreCase = false;
            int from = 0;
            while (this.at < this.written.length() && " \t;\n}".indexOf(this.written.charAt(this.at)) < 0) {
                final char flag = this.written.charAt(this.at++);
                if (flag == 'g') {
                    every = true;
                } else if (flag == 'p') {
                    prints = true;
                } else if (flag == 'i' || flag == 'I') {
                    ignoreCase = true;
                } else if (Character.isDigit(flag) && from < 1_000) {
                    from = from * 10 + flag - '0';
                } else {
                    return null;
                }
            }
            final LinePattern pattern = LinePattern.of(old, this.extended, ignoreCase);
            return pattern == null ? null : new Order(first, second, not, 's', pattern, put, "", Math.max(1, from),
                    every, prints);
        }

        @Nullable
        private Address address() {
            if (this.at >= this.written.length()) {
                return null;
            }
            final char c = this.written.charAt(this.at);
            if (c == '$') {
                this.at++;
                return new Address(0, true, null);
            }
            if (c == '/') {
                this.at++;
                final String held = until('/', true);
                final LinePattern pattern = held == null ? null : LinePattern.of(held, this.extended, false);
                return pattern == null ? null : new Address(0, false, pattern);
            }
            int number = 0;
            final int from = this.at;
            while (this.at < this.written.length() && Character.isDigit(this.written.charAt(this.at))
                    && number < 100_000_000) {
                number = number * 10 + this.written.charAt(this.at++) - '0';
            }
            return this.at == from ? null : new Address(number, false, null);
        }

        /* The mark an s or a y is written with, any letter at all: s/a/b/ and s|a|b| are one. */
        private char mark() {
            return this.at < this.written.length() ? this.written.charAt(this.at++) : 0;
        }

        /* What comes before the next {@code mark}; one after a backslash is a letter, and in brackets too. */
        @Nullable
        private String until(final char mark, final boolean pattern) {
            final StringBuilder out = new StringBuilder();
            boolean brackets = false;
            while (this.at < this.written.length()) {
                final char c = this.written.charAt(this.at++);
                if (c == '\\' && this.at < this.written.length()) {
                    final char next = this.written.charAt(this.at++);
                    if (next != mark) {
                        out.append(c);
                    }
                    out.append(next);
                    continue;
                }
                if (c == mark && !brackets) {
                    return out.toString();
                }
                if (pattern) {
                    brackets = c == '[' || brackets && c != ']';
                }
                out.append(c);
            }
            return null;
        }

        /* The text after an a, an i or a c, to the end of its line, the backslash some write before it left out. */
        private String rest() {
            skip(" \t");
            if (take('\\')) {
                skip(" \t\n");
            }
            final int end = this.written.indexOf('\n', this.at);
            final String text = this.written.substring(this.at, end < 0 ? this.written.length() : end);
            this.at = end < 0 ? this.written.length() : end;
            return text;
        }

        private boolean take(final char c) {
            if (this.at < this.written.length() && this.written.charAt(this.at) == c) {
                this.at++;
                return true;
            }
            return false;
        }

        private void skip(final String letters) {
            while (this.at < this.written.length() && letters.indexOf(this.written.charAt(this.at)) >= 0) {
                this.at++;
            }
        }
    }
}

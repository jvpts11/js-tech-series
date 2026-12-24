/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.tab;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import org.jetbrains.annotations.Nullable;

/**
 * How a command is typed, read from the way it is written down for whoever reads its page: {@code [-l] <file>},
 * {@code install <package> | list}. Given the words already typed it says which may come next, still as written: a
 * word to type as it is, or one in angle brackets that stands for something.
 *
 * <p>What stands in square brackets may be left out, a bar with room round it parts two ways of typing the command, a
 * bar without it two words that may stand in one place, and three dots say the word before them may come again. A
 * switch the command takes that its usage does not name is passed over, so {@code ls -la} still goes on to a folder.
 */
final class UsageWords {

    private final List<List<INode>> ways;
    /* Whether a word written with no angle brackets stands for something all the same, as file in "[file]" does. */
    private final Predicate<String> stands;

    /* How far a usage is followed before it is given up on: one another mod wrote may fold in on itself. */
    private static final int MOST_STEPS = 4_096;

    private UsageWords(final List<List<INode>> ways, final Predicate<String> stands) {
        this.ways = ways;
        this.stands = stands;
    }

    /**
     * Reads a usage.
     *
     * @param stands whether a bare word of it stands for something rather than being typed as it is
     */
    static UsageWords of(final String usage, final Predicate<String> stands) {
        return new UsageWords(new Reader(tokens(usage)).ways(false), stands);
    }

    /**
     * What may come after the words {@code before}, each as the usage writes it.
     *
     * @param strokes whether the shell writes its switches after a stroke, as the DOS family does
     */
    Set<String> expected(final List<String> before, final boolean strokes) {
        final Walk exact = new Walk(before, strokes, false);
        this.ways.forEach(way -> exact.follow(Rest.of(way, 0, null), 0));
        if (!exact.found.isEmpty()) {
            return exact.found;
        }
        // Nothing follows them as they are written, so the switches among them that it does not name are let pass.
        final Walk lenient = new Walk(before, strokes, true);
        this.ways.forEach(way -> lenient.follow(Rest.of(way, 0, null), 0));
        return lenient.found;
    }

    /** The switches that may be left out, which may as well stand anywhere on the line. */
    Set<String> switches() {
        final Set<String> out = new LinkedHashSet<>();
        this.ways.forEach(way -> switchesOf(way, out));
        return out;
    }

    private static void switchesOf(final List<INode> way, final Set<String> out) {
        for (final INode node : way) {
            if (node instanceof Group group) {
                for (final List<INode> inside : group.ways()) {
                    if (!inside.isEmpty() && inside.getFirst() instanceof Word first) {
                        choices(first.text()).stream().filter(UsageWords::isSwitch).forEach(out::add);
                    }
                    switchesOf(inside, out);
                }
            }
        }
    }

    /** Whether a word written like that is a switch: a dash or a stroke, then a letter or another dash. */
    static boolean isSwitch(final String word) {
        return word.length() > 1 && (word.charAt(0) == '-' || word.charAt(0) == '/')
                && (Character.isLetter(word.charAt(1)) || word.charAt(1) == '-');
    }

    /*
     * The words that may stand in the place one word of a usage is written in. In "dir=in|out" what the bar parts are
     * the values, so the name goes before each of them.
     */
    private static List<String> choices(final String text) {
        final List<String> out = new ArrayList<>();
        int from = 0;
        int depth = 0;
        for (int i = 0; i <= text.length(); i++) {
            if (i == text.length() || text.charAt(i) == '|' && depth == 0) {
                if (i > from) {
                    out.add(text.substring(from, i));
                }
                from = i + 1;
            } else if (text.charAt(i) == '<') {
                depth++;
            } else if (text.charAt(i) == '>') {
                depth--;
            }
        }
        final int equals = out.isEmpty() ? -1 : out.getFirst().indexOf('=');
        if (equals > 0) {
            final String name = out.getFirst().substring(0, equals + 1);
            out.replaceAll(one -> one.indexOf('=') >= 0 ? one : name + one);
        }
        return out;
    }

    /* The marks and words of a usage. What is in angle brackets or in quotes is one word however it is spaced. */
    private static List<String> tokens(final String usage) {
        final List<String> out = new ArrayList<>();
        final StringBuilder word = new StringBuilder();
        int i = 0;
        while (i < usage.length()) {
            final char c = usage.charAt(i);
            if (c == '[' || c == ']') {
                flush(word, out);
                out.add(String.valueOf(c));
            } else if (Character.isWhitespace(c)) {
                flush(word, out);
            } else if (c == '<' || c == '\'' || c == '"') {
                final int close = usage.indexOf(c == '<' ? '>' : c, i + 1);
                final int to = close < 0 ? usage.length() - 1 : close;
                word.append(usage, i, to + 1);
                i = to;
            } else {
                word.append(c);
            }
            i++;
        }
        flush(word, out);
        return out;
    }

    private static void flush(final StringBuilder word, final List<String> out) {
        if (!word.isEmpty()) {
            out.add(word.toString());
            word.setLength(0);
        }
    }

    /** One place of a usage: a word, or a part that may be left out. */
    private sealed interface INode permits Word, Group {
    }

    /** A word, or several any one of which may stand there; {@code again} when it may come more than once. */
    private record Word(String text, boolean again) implements INode {
    }

    /** A part that may be left out, with the ways it may be typed. */
    private record Group(List<List<INode>> ways) implements INode {
    }

    /** What is left of a usage from one place on. */
    private record Rest(INode node, @Nullable Rest after) {

        @Nullable
        static Rest of(final List<INode> way, final int from, @Nullable final Rest after) {
            return from >= way.size() ? after : new Rest(way.get(from), of(way, from + 1, after));
        }
    }

    /** Builds the ways of a usage out of its marks and words. */
    private static final class Reader {

        private final List<String> tokens;
        private int at;

        Reader(final List<String> tokens) {
            this.tokens = tokens;
        }

        /* Up to the bracket that closes the part being read, or to the end. */
        List<List<INode>> ways(final boolean inside) {
            final List<List<INode>> out = new ArrayList<>();
            List<INode> way = new ArrayList<>();
            while (this.at < this.tokens.size()) {
                final String token = this.tokens.get(this.at++);
                if (token.equals("]")) {
                    if (inside) {
                        break;
                    }
                } else if (token.equals("[")) {
                    way.add(new Group(this.ways(true)));
                } else if (token.equals("|")) {
                    out.add(way);
                    way = new ArrayList<>();
                } else if (token.equals("...")) {
                    repeat(way);
                } else if (token.endsWith("...")) {
                    way.add(new Word(token.substring(0, token.length() - 3), true));
                } else {
                    way.add(new Word(token, false));
                }
            }
            out.add(way);
            return out;
        }

        /* Three dots on their own speak of the word before them, the last one of a part in brackets when that is it. */
        private static void repeat(final List<INode> way) {
            if (way.isEmpty()) {
                return;
            }
            final INode last = way.removeLast();
            if (last instanceof Word word) {
                way.add(new Word(word.text(), true));
            } else if (last instanceof Group group) {
                final List<List<INode>> again = new ArrayList<>();
                for (final List<INode> one : group.ways()) {
                    final List<INode> copy = new ArrayList<>(one);
                    repeat(copy);
                    again.add(copy);
                }
                way.add(new Group(again));
            }
        }
    }

    /** One following of a usage along the words typed. */
    private final class Walk {

        private final List<String> before;
        private final boolean strokes;
        private final boolean lenient;
        private final Set<String> found = new LinkedHashSet<>();
        private int steps;

        Walk(final List<String> before, final boolean strokes, final boolean lenient) {
            this.before = before;
            this.strokes = strokes;
            this.lenient = lenient;
        }

        void follow(@Nullable final Rest rest, final int at) {
            if (rest == null || ++this.steps > MOST_STEPS) {
                return;
            }
            if (rest.node() instanceof Group group) {
                for (final List<INode> way : group.ways()) {
                    this.follow(Rest.of(way, 0, rest.after()), at);
                }
                this.follow(rest.after(), at);
                return;
            }
            final Word word = (Word) rest.node();
            if (at == this.before.size()) {
                this.found.addAll(choices(word.text()));
                return;
            }
            final String typed = this.before.get(at);
            if (this.takes(word, typed)) {
                this.follow(rest.after(), at + 1);
                if (word.again()) {
                    this.follow(rest, at + 1);
                }
            } else if (this.lenient && this.passedOver(typed)) {
                this.follow(rest, at + 1);
            }
        }

        private boolean takes(final Word word, final String typed) {
            for (final String choice : choices(word.text())) {
                final int open = choice.indexOf('<');
                if (open < 0 && !UsageWords.this.stands.test(choice)) {
                    if (choice.equalsIgnoreCase(typed)) {
                        return true;
                    }
                } else if (open > 0) {
                    if (typed.regionMatches(true, 0, choice, 0, open)) {
                        return true;
                    }
                } else if (!this.passedOver(typed)) {
                    return true;
                }
            }
            return false;
        }

        /* A switch, which no word that stands for something is; a number below nought is one that does. */
        private boolean passedOver(final String typed) {
            return isSwitch(typed) && (typed.charAt(0) == '-' || this.strokes);
        }
    }
}

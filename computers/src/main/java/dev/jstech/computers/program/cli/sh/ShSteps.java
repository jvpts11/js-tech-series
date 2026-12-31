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
import java.util.function.Predicate;

/**
 * A typed line taken apart at the marks that put several commands on it, the way a Unix shell takes one apart:
 * {@code ;} runs the next whatever became of the last, {@code &&} only when it worked, {@code ||} only when it did
 * not, and {@code &} leaves what stands before it with the machine and goes on.
 *
 * <p>Each command keeps its text exactly as it was typed, quotes, pipes and names not yet filled in: it is read on its
 * own when its turn comes, so {@code cd box && ls} lists the folder the first one went to. A mark in quotes, or after
 * a backslash, is a letter like any other.
 *
 * @param steps    the commands, in the order they run
 * @param badToken the mark a shell would report as unexpected, {@code newline} when the line ended too soon, or empty
 *                 for a line that is well formed
 */
public record ShSteps(List<Step> steps, String badToken) {

    private static final String NEWLINE = "newline";

    /** How a command hangs on the one before it. */
    public enum Join {
        /** It runs whatever became of the one before, as the first of a line does. */
        ALWAYS,
        /** It runs when the one before it worked. */
        IF_WORKED,
        /** It runs when the one before it did not. */
        IF_FAILED
    }

    /**
     * One command of the line, or a row of them with pipes between.
     *
     * @param join how it hangs on the one before
     * @param text what was typed for it, with the {@code &} that sends it to the background still at its end
     */
    public record Step(Join join, String text) {
    }

    public ShSteps {
        steps = List.copyOf(steps);
    }

    /**
     * Reads a typed line.
     *
     * @param takesTheRest whether the command a word names takes the rest of the line as text of its own, marks and
     *                     all, as a statement in another language does
     */
    public static ShSteps of(final String typed, final Predicate<String> takesTheRest) {
        return new Reader(typed == null ? "" : typed, takesTheRest).read();
    }

    /** Whether there is one command on it or none, which a prompt runs as it always has. */
    public boolean simple() {
        return this.badToken.isEmpty() && this.steps.size() < 2;
    }

    /** One pass over a line, letter by letter. */
    private static final class Reader {

        private final String line;
        private final Predicate<String> takesTheRest;
        private final List<Step> steps = new ArrayList<>();
        /* Where the command being read starts, and where the row of them joined by && and || does. */
        private int from;
        private int rowFrom;
        private int rowStep;
        private Join join = Join.ALWAYS;
        private boolean asked;
        private int at;

        Reader(final String line, final Predicate<String> takesTheRest) {
            this.line = line;
            this.takesTheRest = takesTheRest;
        }

        ShSteps read() {
            char quote = 0;
            while (this.at < this.line.length()) {
                final char c = this.line.charAt(this.at);
                if (quote != 0) {
                    quote = c == quote ? 0 : quote;
                    this.at++;
                } else if (c == '"' || c == '\'') {
                    quote = c;
                    this.at++;
                } else if (c == '\\') {
                    this.at += 2;
                } else if (Character.isWhitespace(c) && theRestIsText()) {
                    break;
                } else if (marked(c)) {
                    final String wrong = mark(c);
                    if (!wrong.isEmpty()) {
                        return new ShSteps(this.steps, wrong);
                    }
                } else {
                    this.at++;
                }
            }
            final String last = this.line.substring(this.from).strip();
            if (!last.isEmpty()) {
                this.steps.add(new Step(this.join, last));
            } else if (this.join != Join.ALWAYS) {
                return new ShSteps(this.steps, NEWLINE);
            }
            return new ShSteps(this.steps, "");
        }

        /* Whether the letter here is one of the marks, rather than a pipe or part of an arrow (2>&1, &>). */
        private boolean marked(final char c) {
            final char next = this.at + 1 < this.line.length() ? this.line.charAt(this.at + 1) : 0;
            final char before = this.at == 0 ? 0 : this.line.charAt(this.at - 1);
            return c == ';' || c == '|' && next == '|' || c == '&' && next != '>' && before != '>' && before != '<';
        }

        /* Ends the command before the mark; the mark itself when there is none, or empty. */
        private String mark(final char c) {
            final boolean twice = this.at + 1 < this.line.length() && this.line.charAt(this.at + 1) == c;
            final String mark = String.valueOf(c).repeat(twice ? 2 : 1);
            final String text = this.line.substring(this.from, this.at).strip();
            if (text.isEmpty() || mark.equals(";;")) {
                return mark;
            }
            this.at += mark.length();
            if (mark.equals("&")) {
                // The whole row up to here is left with the machine, not its last command alone.
                while (this.steps.size() > this.rowStep) {
                    this.steps.removeLast();
                }
                this.steps.add(new Step(Join.ALWAYS, this.line.substring(this.rowFrom, this.at).strip()));
            } else {
                this.steps.add(new Step(this.join, text));
            }
            this.join = mark.equals("&&") ? Join.IF_WORKED : mark.equals("||") ? Join.IF_FAILED : Join.ALWAYS;
            this.from = this.at;
            this.asked = false;
            if (this.join == Join.ALWAYS) {
                this.rowFrom = this.at;
                this.rowStep = this.steps.size();
            }
            return "";
        }

        /* Whether the word just ended names a command whose line goes on to its end; asked once for each command. */
        private boolean theRestIsText() {
            final String word = this.line.substring(this.from, this.at).strip();
            if (this.asked || word.isEmpty()) {
                return false;
            }
            this.asked = true;
            return this.takesTheRest.test(word);
        }
    }
}

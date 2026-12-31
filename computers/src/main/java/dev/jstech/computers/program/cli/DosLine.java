/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * A line taken apart the way the DOS family's interpreter takes one apart: the commands on it, how each hangs on the
 * one before ({@code &} always, {@code &&} when that one worked, {@code ||} when it did not), the pipes inside each,
 * and the file each reads from or writes to.
 *
 * <p>Its marks are its own. Only a double quote keeps a mark from being one, since an apostrophe is a letter like any
 * other here, and a caret takes the meaning off the mark after it: {@code echo 2 ^> 1} says so rather than writing a
 * file. What is left of each command is its text exactly as it was typed, quotes and spacing kept, because that is
 * what this interpreter hands a command.
 *
 * @param steps the commands, in the order they run
 * @param wrong the mark that has nothing on one of its sides, or empty when the line is well formed
 */
record DosLine(List<Step> steps, String wrong) {

    private static final String NEWLINE = "newline";

    /** How a command hangs on the one before it. */
    enum Join {
        /** It runs whatever became of the one before, as the first of a line does. */
        ALWAYS,
        /** It runs when the one before it worked. */
        IF_WORKED,
        /** It runs when the one before it did not. */
        IF_FAILED
    }

    /**
     * One command of a pipe.
     *
     * @param text  what was typed for it, its marks taken off and its carets with them
     * @param plain whether nothing was taken off it, so it can be typed again as it stands
     */
    record Stage(String text, boolean plain) {

        /** The word that names the command, its quotes taken off, or empty for a stage with nothing in it. */
        String word() {
            final List<String> words = CliTokenizer.tokenize(this.text);
            return words.isEmpty() ? "" : words.getFirst();
        }
    }

    /**
     * One command of the line, or a row of them with pipes between.
     *
     * @param join   how it hangs on the one before
     * @param stages the commands, each handing what it prints to the next
     * @param from   the file the first reads, or empty
     * @param into   the file the last writes, or empty
     * @param append whether writing adds to that file rather than replacing it
     */
    record Step(Join join, List<Stage> stages, String from, String into, boolean append) {

        Step {
            stages = List.copyOf(stages);
        }

        /** Whether it is one command alone, which the prompt runs as if it had been typed by itself. */
        boolean alone() {
            return this.stages.size() == 1 && this.stages.getFirst().plain() && this.from.isEmpty()
                    && this.into.isEmpty();
        }
    }

    DosLine {
        steps = List.copyOf(steps);
    }

    /**
     * Reads a typed line.
     *
     * @param takesTheRest whether the command a word names takes the rest of its line as text of its own, marks and
     *                     all, as a statement in another language does
     */
    static DosLine of(final String typed, final Predicate<String> takesTheRest) {
        return new Reader(typed, takesTheRest).read();
    }

    /** Whether it is one command alone, with none of this interpreter's marks on it. */
    boolean simple() {
        return this.wrong.isEmpty() && (this.steps.isEmpty() || this.steps.size() == 1
                && this.steps.getFirst().alone());
    }

    /** One pass over a line, letter by letter. */
    private static final class Reader {

        private final String line;
        private final Predicate<String> takesTheRest;
        private final List<Step> steps = new ArrayList<>();
        private final List<Stage> stages = new ArrayList<>();
        private final StringBuilder text = new StringBuilder();
        private boolean plain = true;
        private boolean asked;
        private Join join = Join.ALWAYS;
        private String from = "";
        private String into = "";
        private boolean append;
        private String wrong = "";
        private int at;

        Reader(final String line, final Predicate<String> takesTheRest) {
            this.line = line == null ? "" : line;
            this.takesTheRest = takesTheRest;
        }

        DosLine read() {
            boolean quoted = false;
            while (this.at < this.line.length() && this.wrong.isEmpty()) {
                final char c = this.line.charAt(this.at);
                if (c == '"') {
                    quoted = !quoted;
                    take(c);
                } else if (quoted) {
                    take(c);
                } else if (c == '^' && this.at + 1 < this.line.length()) {
                    this.at++;
                    take(this.line.charAt(this.at));
                    this.plain = false;
                } else if (c == '&' || c == '|') {
                    mark(c);
                } else if (c == '<' || c == '>') {
                    arrow(c);
                } else {
                    if (Character.isWhitespace(c) && theRestIsText()) {
                        this.text.append(this.line, this.at, this.line.length());
                        this.at = this.line.length();
                        break;
                    }
                    take(c);
                }
            }
            if (this.wrong.isEmpty()) {
                end();
            }
            return new DosLine(this.steps, this.wrong);
        }

        private void take(final char c) {
            this.text.append(c);
            this.at++;
        }

        /* Whether the word just ended names a command whose line goes on to its end; asked once for each command. */
        private boolean theRestIsText() {
            if (this.asked || this.text.toString().isBlank()) {
                return false;
            }
            this.asked = true;
            return this.takesTheRest.test(this.text.toString().strip());
        }

        /* A pipe hands on what this command prints; any other mark ends it. */
        private void mark(final char c) {
            final boolean twice = this.at + 1 < this.line.length() && this.line.charAt(this.at + 1) == c;
            final String written = twice ? String.valueOf(c).repeat(2) : String.valueOf(c);
            if (this.text.toString().isBlank() && this.into.isEmpty()) {
                this.wrong = written;
                return;
            }
            this.at += written.length();
            if (c == '|' && !twice) {
                endStage();
                if (atEnd()) {
                    this.wrong = NEWLINE;
                }
                return;
            }
            endStep();
            this.join = c == '|' ? Join.IF_FAILED : twice ? Join.IF_WORKED : Join.ALWAYS;
            // A line may end in &, which has nothing more to run; one that ends in && or || was left half typed.
            if (twice && atEnd()) {
                this.wrong = NEWLINE;
            }
        }

        private void arrow(final char c) {
            // The 2 of 2> names the errors, which this prompt prints where it prints the rest: it is part of the arrow.
            final int last = this.text.length() - 1;
            final boolean errors = c == '>' && last >= 0 && this.text.charAt(last) == '2'
                    && (last == 0 || Character.isWhitespace(this.text.charAt(last - 1)));
            if (errors) {
                this.text.setLength(last);
            }
            this.at++;
            final boolean adds = c == '>' && this.at < this.line.length() && this.line.charAt(this.at) == '>';
            if (adds) {
                this.at++;
            }
            final String name = nameAfter();
            if (name.isEmpty()) {
                this.wrong = atEnd() ? NEWLINE : String.valueOf(this.line.charAt(this.at));
            } else if (errors) {
                this.plain = false;
            } else if (c == '<') {
                this.from = name;
            } else {
                this.into = name;
                this.append = adds;
            }
        }

        /* The file named after an arrow, its quotes taken off; &1 after 2> names the glass, where errors go already. */
        private String nameAfter() {
            while (!atEnd() && Character.isWhitespace(this.line.charAt(this.at))) {
                this.at++;
            }
            final StringBuilder name = new StringBuilder();
            boolean quoted = false;
            if (this.line.startsWith("&1", this.at) || this.line.startsWith("&2", this.at)) {
                this.at += 2;
                return "&";
            }
            while (!atEnd()) {
                final char c = this.line.charAt(this.at);
                if (c == '"') {
                    quoted = !quoted;
                } else if (!quoted && (Character.isWhitespace(c) || "&|<>".indexOf(c) >= 0)) {
                    break;
                } else {
                    name.append(c);
                }
                this.at++;
            }
            return name.toString();
        }

        private boolean atEnd() {
            for (int i = this.at; i < this.line.length(); i++) {
                if (!Character.isWhitespace(this.line.charAt(i))) {
                    return false;
                }
            }
            return true;
        }

        private void end() {
            if (!this.text.toString().isBlank() || !this.stages.isEmpty() || !this.into.isEmpty()
                    || !this.from.isEmpty()) {
                endStep();
            }
        }

        private void endStage() {
            this.stages.add(new Stage(this.text.toString().strip(), this.plain));
            this.text.setLength(0);
            this.plain = true;
            this.asked = false;
        }

        private void endStep() {
            endStage();
            this.steps.add(new Step(this.join, this.stages, this.from, this.into, this.append));
            this.stages.clear();
            this.from = "";
            this.into = "";
            this.append = false;
        }
    }
}

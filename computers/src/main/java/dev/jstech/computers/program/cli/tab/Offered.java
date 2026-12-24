/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.tab;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * What a command says may stand at a word of its line: words, files, or the start of another line. It is only what
 * may stand there; which of it begins with what is typed, and how each is written, is worked out for it.
 *
 * @param words the words, each as it would be written with no quotes round it
 * @param files the kinds of file that fit
 * @param line  which of the words typed after the command begins a line of its own, as the one a job runs does, or
 *              {@link #NO_LINE}
 */
public record Offered(List<LineChoice> words, List<Files> files, int line) {

    /** What stands for no line in the line. */
    public static final int NO_LINE = -1;

    /** Nothing that anybody could name. */
    public static final Offered NOTHING = new Offered(List.of(), List.of(), NO_LINE);

    public Offered {
        words = List.copyOf(words);
        files = List.copyOf(files);
    }

    /** These words. */
    public static Offered words(final String... words) {
        return words(List.of(words));
    }

    /** These words. */
    public static Offered words(final Collection<String> words) {
        final List<LineChoice> choices = new ArrayList<>(words.size());
        for (final String word : words) {
            if (word != null && !word.isEmpty()) {
                choices.add(new LineChoice(word));
            }
        }
        return new Offered(choices, List.of(), NO_LINE);
    }

    /** These choices, which say for themselves how they are listed. */
    public static Offered choices(final List<LineChoice> choices) {
        return new Offered(choices, List.of(), NO_LINE);
    }

    /** The beginning of a word whose rest nobody can list, such as {@code cpu-shares=}. */
    public static Offered goingOn(final String beginning) {
        return new Offered(List.of(new LineChoice(beginning, true, beginning)), List.of(), NO_LINE);
    }

    /** Any file, and the folders on the way to one. */
    public static Offered anyFile() {
        return new Offered(List.of(), List.of(new Files("", Kind.FILES, List.of())), NO_LINE);
    }

    /** The files whose names end one of these ways, with the dot, and the folders on the way to one. */
    public static Offered filesEnding(final Collection<String> endings) {
        return new Offered(List.of(), List.of(new Files("", Kind.FILES, List.copyOf(endings))), NO_LINE);
    }

    /** Folders alone. */
    public static Offered folders() {
        return new Offered(List.of(), List.of(new Files("", Kind.FOLDERS, List.of())), NO_LINE);
    }

    /** The files the prompt runs by name, and the folders on the way to one. */
    public static Offered programs() {
        return new Offered(List.of(), List.of(new Files("", Kind.PROGRAMS, List.of())), NO_LINE);
    }

    /** A line of its own, which begins at the word {@code from} after the command, counted from none. */
    public static Offered lineFrom(final int from) {
        return new Offered(List.of(), List.of(), from);
    }

    /** This and that. */
    public Offered and(final Offered other) {
        if (this.isNothing()) {
            return other;
        }
        if (other.isNothing()) {
            return this;
        }
        final List<LineChoice> allWords = new ArrayList<>(this.words);
        allWords.addAll(other.words);
        final List<Files> allFiles = new ArrayList<>(this.files);
        allFiles.addAll(other.files);
        return new Offered(allWords, allFiles, this.line == NO_LINE ? other.line : this.line);
    }

    /** The same, each written after {@code lead} in one word: a network's name after {@code name=}. */
    public Offered after(final String lead) {
        if (lead.isEmpty() || this.isNothing()) {
            return this;
        }
        final List<LineChoice> led = new ArrayList<>(this.words.size());
        for (final LineChoice word : this.words) {
            led.add(new LineChoice(lead + word.word(), word.goesOn(), word.shown()));
        }
        final List<Files> ledFiles = new ArrayList<>(this.files.size());
        for (final Files one : this.files) {
            ledFiles.add(new Files(lead + one.lead(), one.kind(), one.endings()));
        }
        return new Offered(led, ledFiles, this.line);
    }

    /** Whether there is nothing to offer. */
    public boolean isNothing() {
        return this.words.isEmpty() && this.files.isEmpty() && this.line == NO_LINE;
    }

    /** Which files fit a word that names one. */
    public enum Kind {
        /** Folders alone. */
        FOLDERS,
        /** Files, with the folders on the way to them. */
        FILES,
        /** What the prompt runs by its name, with the folders on the way to it. */
        PROGRAMS
    }

    /**
     * Files that fit.
     *
     * @param lead    what stands before the path in the same word, or empty
     * @param kind    which files
     * @param endings how their names end, or none for any
     */
    public record Files(String lead, Kind kind, List<String> endings) {

        public Files {
            endings = List.copyOf(endings);
        }

        /** Whether a file of that name ends as they do. */
        boolean takes(final String name) {
            if (this.endings.isEmpty()) {
                return true;
            }
            for (final String ending : this.endings) {
                if (name.regionMatches(true, name.length() - ending.length(), ending, 0, ending.length())) {
                    return true;
                }
            }
            return false;
        }
    }
}

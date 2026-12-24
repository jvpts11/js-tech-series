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

/**
 * Splits a command line into tokens on whitespace, honouring single and double quotes so an item name with spaces can
 * be passed as one argument ({@code select 4 "oak planks"}). Pure and side-effect free.
 */
public final class CliTokenizer {

    /** What stands for no quote at all where a quote is told. */
    public static final char NO_QUOTE = 0;

    private CliTokenizer() {
    }

    /** The tokens of a line, as text. */
    public static List<String> tokenize(final String line) {
        final List<Token> tokens = words(line);
        final List<String> texts = new ArrayList<>(tokens.size());
        for (final Token token : tokens) {
            texts.add(token.text());
        }
        return texts;
    }

    /**
     * The tokens of a line, each saying whether any of it was written in quotes: a quoted {@code ">"} is a word to
     * hand to a command, where the same arrow written bare is the shell's own.
     */
    public static List<Token> words(final String line) {
        final List<Placed> placed = placed(line);
        final List<Token> tokens = new ArrayList<>(placed.size());
        for (final Placed one : placed) {
            tokens.add(one.token());
        }
        return tokens;
    }

    /**
     * The tokens of a line, read as {@link #words} reads them, each with where it stands in the line: what finishing
     * a half-typed word needs, so that the word it finishes is the very one the shell is going to read.
     */
    public static List<Placed> placed(final String line) {
        final List<Placed> tokens = new ArrayList<>();
        if (line == null) {
            return tokens;
        }
        final StringBuilder current = new StringBuilder();
        char quote = NO_QUOTE;
        int start = 0;
        boolean inToken = false;
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            final char c = line.charAt(i);
            if (quote != NO_QUOTE) {
                if (c == quote) {
                    quote = NO_QUOTE;
                } else {
                    current.append(c);
                }
            } else if (c == '"' || c == '\'') {
                if (!inToken) {
                    start = i;
                }
                quote = c;
                inToken = true;
                quoted = true;
            } else if (Character.isWhitespace(c)) {
                if (inToken) {
                    tokens.add(new Placed(new Token(current.toString(), quoted), start, i, NO_QUOTE));
                    current.setLength(0);
                    inToken = false;
                    quoted = false;
                }
            } else if (c == '|') {
                // A bare pipe stands on its own, written against its words or not: dir|more is two commands.
                if (inToken) {
                    tokens.add(new Placed(new Token(current.toString(), quoted), start, i, NO_QUOTE));
                    current.setLength(0);
                    quoted = false;
                }
                tokens.add(new Placed(new Token("|", false), i, i + 1, NO_QUOTE));
                inToken = false;
            } else if ((c == '>' || c == '<') && inToken && !arrowSoFar(current)) {
                /*
                 * A bare arrow ends the word before it and starts its own, so echo text> file.txt writes the file as
                 * a shell does. A descriptor's number before it (2>&1) keeps the arrow, as it always read.
                 */
                tokens.add(new Placed(new Token(current.toString(), quoted), start, i, NO_QUOTE));
                current.setLength(0);
                quoted = false;
                current.append(c);
                start = i;
            } else {
                if (!inToken) {
                    start = i;
                }
                current.append(c);
                inToken = true;
            }
        }
        if (inToken) {
            tokens.add(new Placed(new Token(current.toString(), quoted), start, line.length(), quote));
        }
        return tokens;
    }

    /* Whether the word so far is only arrows, the start of >> or <<, or a descriptor's number such as the 2 of 2>. */
    private static boolean arrowSoFar(final CharSequence word) {
        boolean digits = true;
        boolean arrows = true;
        for (int i = 0; i < word.length(); i++) {
            final char c = word.charAt(i);
            digits &= Character.isDigit(c);
            arrows &= c == '>' || c == '<';
        }
        return word.length() > 0 && (digits || arrows);
    }

    /**
     * One token of a line.
     *
     * @param text   what it says, its quotes taken off
     * @param quoted whether any of it was written in quotes
     */
    public record Token(String text, boolean quoted) {
    }

    /**
     * One token with its place in the line.
     *
     * @param token what it says
     * @param start where it begins, its opening quote included
     * @param end   just past where it ends, its closing quote included
     * @param open  the quote it was still inside of when the line ended, or {@link #NO_QUOTE}
     */
    public record Placed(Token token, int start, int end, char open) {
    }
}

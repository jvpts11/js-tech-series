/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.tab;

import dev.jstech.computers.program.cli.CliTokenizer;
import dev.jstech.computers.program.cli.sh.ShWord;
import java.util.ArrayList;
import java.util.List;

/**
 * The word the caret is in, and the words of the same command before it, taken apart exactly as the shell takes the
 * line apart when it runs it.
 *
 * @param text   what is typed of the word up to the caret, its quotes taken off; empty for a word not begun
 * @param start  where the word begins in the line, its opening quote included
 * @param end    just past where the word ends, which is past the caret when the caret is inside it
 * @param quote  the quote it was begun with, or {@link CliTokenizer#NO_QUOTE}
 * @param before the words of its command before it, the command's own first, each with its place in the line
 * @param file   whether it is the file an arrow reads from or writes to, whatever command stands before the arrow
 * @param piped  whether its command is fed by another one before a pipe
 */
public record TypedWord(String text, int start, int end, char quote, List<CliTokenizer.Placed> before, boolean file,
                        boolean piped) {

    public TypedWord {
        before = List.copyOf(before);
    }

    /** The word at {@code caret} of the part of {@code line} that begins at {@code from}. */
    public static TypedWord at(final String line, final int from, final int caret) {
        final List<CliTokenizer.Placed> upTo = CliTokenizer.placed(line.substring(from, caret));
        final CliTokenizer.Placed last = upTo.isEmpty() ? null : upTo.getLast();
        final boolean begun = last != null && last.end() == caret - from && !pipe(last);
        final List<CliTokenizer.Placed> before = new ArrayList<>();
        boolean file = false;
        boolean piped = false;
        for (final CliTokenizer.Placed one : begun ? upTo.subList(0, upTo.size() - 1) : upTo) {
            if (pipe(one)) {
                before.clear();
                file = false;
                piped = true;
            } else if (file) {
                // The word an arrow took for its file is none of the command's.
                file = false;
            } else if (arrow(one)) {
                file = arrowLength(one.token().text()) == one.token().text().length();
            } else {
                before.add(new CliTokenizer.Placed(one.token(), from + one.start(), from + one.end(), one.open()));
            }
        }
        if (!begun) {
            return new TypedWord("", caret, caret, CliTokenizer.NO_QUOTE, before, file, piped);
        }
        final int start = from + last.start();
        final int end = Math.max(caret, endOf(line, from, last.start()));
        if (!file && arrow(last)) {
            // Written against its arrow, the file begins where the arrow ends.
            final int arrow = arrowLength(last.token().text());
            return new TypedWord(last.token().text().substring(arrow), start + arrow, end, CliTokenizer.NO_QUOTE,
                    before, true, piped);
        }
        return new TypedWord(last.token().text(), start, end, quoteOf(line.charAt(start), last.open()), before, file,
                piped);
    }

    /** What the words before it say, in order. */
    public List<String> words() {
        final List<String> texts = new ArrayList<>(this.before.size());
        for (final CliTokenizer.Placed one : this.before) {
            texts.add(one.token().text());
        }
        return texts;
    }

    /* Where the word that begins at start ends, the part past the caret read as well. */
    private static int endOf(final String line, final int from, final int start) {
        for (final CliTokenizer.Placed one : CliTokenizer.placed(line.substring(from))) {
            if (one.start() == start) {
                return from + one.end();
            }
        }
        return 0;
    }

    private static char quoteOf(final char first, final char open) {
        return open != CliTokenizer.NO_QUOTE ? open : first == '"' || first == '\'' ? first : CliTokenizer.NO_QUOTE;
    }

    private static boolean pipe(final CliTokenizer.Placed one) {
        return !one.token().quoted() && one.token().text().equals("|");
    }

    private static boolean arrow(final CliTokenizer.Placed one) {
        final String text = one.token().text();
        return !one.token().quoted() && ShWord.isOperator(text) && (text.startsWith(">") || text.startsWith("<"));
    }

    /* How many characters the arrow a word begins with takes: >, >> or <. */
    private static int arrowLength(final String text) {
        return text.startsWith(">>") ? 2 : 1;
    }
}

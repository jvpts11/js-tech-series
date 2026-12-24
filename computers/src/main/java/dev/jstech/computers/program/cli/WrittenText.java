/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;

/**
 * A text as one run of characters, with no tab and no line break in it: how the machine hands the words of a
 * full-screen program to the terminal that draws it, inside the lines of a file. A sentence goes as its key, its
 * English and what is put into it, so the terminal reads it in its player's language.
 *
 * <p>Pure: no part of the game.
 */
public final class WrittenText {

    /* What opens a sentence, what stands before each of its parts, and what closes it. */
    private static final char SENTENCE = '\u0001';
    private static final char PART = '\u0002';
    private static final char END = '\u0003';

    /** How deeply sentences sit inside each other before one is written as the English it reads as. */
    private static final int MOST_DEPTH = 8;

    private WrittenText() {
    }

    /** That text, written. */
    public static String write(final Text text) {
        final StringBuilder out = new StringBuilder();
        write(out, text, 0);
        return out.toString();
    }

    /** The text those characters are; words that are no sentence are the words themselves. */
    public static Text read(final String written) {
        return new Reader(written).text(0);
    }

    private static void write(final StringBuilder out, final Text text, final int depth) {
        if (!(text instanceof Text.Translated sentence) || depth >= MOST_DEPTH) {
            words(out, text.english());
            return;
        }
        out.append(SENTENCE);
        words(out, sentence.key().key());
        out.append(PART);
        words(out, sentence.key().english());
        for (final Text arg : sentence.args()) {
            out.append(PART);
            write(out, arg, depth + 1);
        }
        out.append(END);
    }

    /* Words with a space in place of every character that is not one of a line's own. */
    private static void words(final StringBuilder out, final String words) {
        for (int i = 0; i < words.length(); i++) {
            final char c = words.charAt(i);
            out.append(c < ' ' ? ' ' : c);
        }
    }

    /** Reads a written text from its first character to its last. */
    private static final class Reader {

        private final String written;
        private int at;

        Reader(final String written) {
            this.written = written;
        }

        Text text(final int depth) {
            if (!taken(SENTENCE) || depth >= MOST_DEPTH) {
                return Text.literal(words());
            }
            final String key = words();
            final String english = taken(PART) ? words() : key;
            final List<Text> args = new ArrayList<>();
            while (taken(PART)) {
                args.add(text(depth + 1));
            }
            taken(END);
            try {
                return new Text.Translated(new TextKey(key, english), args);
            } catch (final IllegalArgumentException notASentence) {
                return Text.literal(english);
            }
        }

        /* Whether that mark stands here, which is passed over when it does. */
        private boolean taken(final char mark) {
            if (this.at >= this.written.length() || this.written.charAt(this.at) != mark) {
                return false;
            }
            this.at++;
            return true;
        }

        /* The words from here to the next mark. */
        private String words() {
            final int from = this.at;
            while (this.at < this.written.length() && this.written.charAt(this.at) > END) {
                this.at++;
            }
            return this.written.substring(from, this.at);
        }
    }
}

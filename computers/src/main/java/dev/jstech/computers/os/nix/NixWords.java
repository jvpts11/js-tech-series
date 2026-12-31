/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;

/**
 * The words and marks of a .nix file, one after the other, with where each stands. Comments are passed over: {@code #}
 * to the end of its line, and between {@code /*} and its end.
 */
@TextHolder
final class NixWords {

    private final String file;
    private final String text;
    private final List<Word> out = new ArrayList<>();
    private int at;
    private int line = 1;
    private int lineStart;
    private final List<NixSpot> comments = new ArrayList<>();
    private NixFault fault;

    /* A text left open runs to the end of the file, which is where the real reader notices. */
    private static final TextKey UNTERMINATED =
            TextKey.of("jsc.nix.unterminated", "syntax error, unexpected end of file, expecting '\"'");
    private static final TextKey UNKNOWN_LETTER = TextKey.of("jsc.nix.unknown_letter", "syntax error, unexpected '%s'");

    private NixWords(final String file, final String text) {
        this.file = file;
        this.text = text;
    }

    /** What a word is. */
    enum Kind {
        NAME, TEXT, NUMBER, PATH, MARK, END
    }

    /** One word or mark: what it is, what it says (a text without its quotes), and where. */
    record Word(Kind kind, String says, NixSpot at) {

        boolean is(final String mark) {
            return kind == Kind.MARK && says.equals(mark);
        }

        boolean names(final String name) {
            return kind == Kind.NAME && says.equals(name);
        }
    }

    /** What was read of a file: its words, the last of them its end, where its comments are, and what could not be read. */
    record Read(List<Word> words, List<NixSpot> comments, NixFault fault) {
    }

    static Read of(final String file, final String text) {
        final NixWords words = new NixWords(file, text);
        words.read();
        return new Read(List.copyOf(words.out), List.copyOf(words.comments), words.fault);
    }

    private void read() {
        while (this.fault == null && this.at < this.text.length()) {
            final char c = this.text.charAt(this.at);
            if (c == '\n') {
                this.at++;
                this.newLine();
            } else if (Character.isWhitespace(c)) {
                this.at++;
            } else if (c == '#') {
                this.toLineEnd();
            } else if (this.starts("/*")) {
                this.pastComment();
            } else if (c == '"') {
                this.quoted();
            } else if (this.starts("''")) {
                this.indented();
            } else if (this.starts("./") || this.starts("../") || c == '/' && this.at + 1 < this.text.length()
                    && Character.isLetterOrDigit(this.text.charAt(this.at + 1))) {
                this.word(Kind.PATH, "/._-+");
            } else if (Character.isDigit(c)) {
                this.word(Kind.NUMBER, "");
            } else if (Character.isLetter(c) || c == '_') {
                this.word(Kind.NAME, "_-'");
            } else {
                this.mark(c);
            }
        }
        this.out.add(new Word(Kind.END, "", this.spot(this.at, 1)));
    }

    private void mark(final char c) {
        for (final String two : List.of("...", "++", "//")) {
            if (this.starts(two)) {
                this.out.add(new Word(Kind.MARK, two, this.spot(this.at, two.length())));
                this.at += two.length();
                return;
            }
        }
        if ("{}[]();:=,.?@".indexOf(c) < 0) {
            this.fault = new NixFault(UNKNOWN_LETTER.with(String.valueOf(c)), this.spot(this.at, 1));
            return;
        }
        this.out.add(new Word(Kind.MARK, String.valueOf(c), this.spot(this.at, 1)));
        this.at++;
    }

    private void word(final Kind kind, final String besides) {
        final int from = this.at;
        while (this.at < this.text.length() && (Character.isLetterOrDigit(this.text.charAt(this.at))
                || besides.indexOf(this.text.charAt(this.at)) >= 0)) {
            this.at++;
        }
        this.out.add(new Word(kind, this.text.substring(from, this.at), this.spot(from, this.at - from)));
    }

    /* "..." with its escapes; what it says may run over several lines. */
    private void quoted() {
        final int from = this.at;
        final NixSpot opened = this.spot(from, 1);
        final StringBuilder says = new StringBuilder();
        this.at++;
        while (this.at < this.text.length() && this.text.charAt(this.at) != '"') {
            char c = this.text.charAt(this.at);
            if (c == '\\' && this.at + 1 < this.text.length()) {
                this.at++;
                final char escaped = this.text.charAt(this.at);
                c = escaped == 'n' ? '\n' : escaped == 't' ? '\t' : escaped;
            } else if (c == '\n') {
                says.append(c);
                this.at++;
                this.newLine();
                continue;
            }
            says.append(c);
            this.at++;
        }
        this.closeText(opened, says.toString(), 1, from);
    }

    /* ''...'', whose lines keep only the indentation they have beyond the least. */
    private void indented() {
        final int from = this.at;
        final NixSpot opened = this.spot(from, 2);
        this.at += 2;
        final int first = this.at;
        while (this.at < this.text.length() && !this.starts("''")) {
            final boolean breaks = this.text.charAt(this.at) == '\n';
            this.at++;
            if (breaks) {
                this.newLine();
            }
        }
        final String inside = this.text.substring(first, Math.min(this.at, this.text.length()));
        this.closeText(opened, inside.stripIndent().strip(), 2, from);
    }

    private void closeText(final NixSpot opened, final String says, final int quotes, final int from) {
        if (this.at >= this.text.length()) {
            this.fault = new NixFault(UNTERMINATED.text(), opened);
            return;
        }
        this.at += quotes;
        this.out.add(new Word(Kind.TEXT, says,
                opened.line() == this.line ? opened.first(this.at - from) : opened));
    }

    private void toLineEnd() {
        final int from = this.at;
        while (this.at < this.text.length() && this.text.charAt(this.at) != '\n') {
            this.at++;
        }
        this.comments.add(this.spot(from, this.at - from));
    }

    private void pastComment() {
        int from = this.at;
        while (this.at < this.text.length() && !this.starts("*/")) {
            final boolean breaks = this.text.charAt(this.at) == '\n';
            if (breaks) {
                this.comments.add(this.spot(from, this.at - from));
                from = this.at + 1;
            }
            this.at++;
            if (breaks) {
                this.newLine();
            }
        }
        this.at = Math.min(this.text.length(), this.at + 2);
        this.comments.add(this.spot(from, this.at - from));
    }

    private void newLine() {
        this.line++;
        this.lineStart = this.at;
    }

    private boolean starts(final String with) {
        return this.text.startsWith(with, this.at);
    }

    private NixSpot spot(final int from, final int length) {
        return new NixSpot(this.file, this.line, from - this.lineStart + 1, Math.max(1, length));
    }
}

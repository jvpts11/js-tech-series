/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Cuts a script of the network's language into its statements, as {@link IqlScript#split} says: at each semicolon that
 * is outside quotes, comments, braces and a BEGIN ... END block, and at the ends of lines where the statements stand
 * one a line with no semicolon between them.
 *
 * <p>Pure: no part of the game.
 */
final class ScriptSplitter {

    private final String script;
    private final Predicate<String> reads;
    /* Where each BEGIN that opens a block stands, with the place past the END that closes it. */
    private final Map<Integer, Integer> blocks;
    private final List<IqlScript.Statement> out = new ArrayList<>();
    /* The stretch being read, its comments blanked, so its first character stands at {@code from} in the script. */
    private final StringBuilder stretch = new StringBuilder();
    /* The ends of lines in the stretch that a statement may end at: those outside quotes, brackets and blocks. */
    private final List<Integer> lineEnds = new ArrayList<>();
    private int from;

    /* What stands before a BEGIN that opens a block: a procedure's IS or AS, another BEGIN, or a statement's end. */
    private static final Set<String> BEFORE_A_BLOCK = Set.of("AS", "IS", "BEGIN", "THEN", "ELSE", "GO", ";", "{", "/");
    /* The words after a BEGIN that begins a transaction, which no END closes. */
    private static final Set<String> TRANSACTION = Set.of("TRANSACTION", "TRAN", "WORK");
    /* A CASE among the BEGINs still open: its END closes no block. */
    private static final int NO_BLOCK = -1;

    /** The script {@code script}, whose lines are statements of their own where {@code reads} takes every one. */
    ScriptSplitter(final String script, final Predicate<String> reads) {
        this.script = script;
        this.reads = reads;
        this.blocks = blocks(script);
    }

    /** The script's statements, in order; one that is empty or only a comment is left out. */
    List<IqlScript.Statement> split() {
        int braces = 0;
        int brackets = 0;
        int blockEnd = 0;
        char quote = 0;
        boolean comment = false;
        final int n = script.length();
        for (int i = 0; i < n; i++) {
            final char c = script.charAt(i);
            if (comment && c != '\n') {
                stretch.append(' ');
                continue;
            }
            comment = false;
            if (quote != 0) {
                stretch.append(c);
                quote = c == quote ? 0 : quote;
                continue;
            }
            if (c == '-' && i + 1 < n && script.charAt(i + 1) == '-') {
                comment = true;
                stretch.append(' ');
                continue;
            }
            blockEnd = Math.max(blockEnd, blocks.getOrDefault(i, 0));
            final boolean outside = braces == 0 && i >= blockEnd;
            if (c == ';' && outside) {
                finish(i);
                continue;
            }
            // A slash alone on its line runs the block before it at Prophet's own prompt: here it ends nothing more.
            if (c == '/' && stretch.toString().isBlank() && aloneOnItsLine(i)) {
                stretch.append(' ');
                continue;
            }
            switch (c) {
                case '"', '\'' -> quote = c;
                case '{' -> braces++;
                case '}' -> braces = Math.max(0, braces - 1);
                case '(' -> brackets++;
                case ')' -> brackets = Math.max(0, brackets - 1);
                case '\n' -> {
                    if (outside && brackets == 0) {
                        lineEnds.add(stretch.length());
                    }
                }
                default -> {
                    // Any other character is a statement's own.
                }
            }
            stretch.append(c);
        }
        finish(n);
        return out;
    }

    /*
     * The stretch up to {@code end} is over: a statement a line where every line of it reads as one by itself, as a
     * file with no semicolons is written, and one statement, however many its lines, otherwise.
     */
    private void finish(final int end) {
        final List<int[]> lines = new ArrayList<>();
        int before = 0;
        for (final int lineEnd : lineEnds) {
            addLine(lines, before, lineEnd);
            before = lineEnd;
        }
        addLine(lines, before, stretch.length());
        if (lines.size() > 1 && lines.stream().allMatch(line -> reads.test(textOf(line[0], line[1])))) {
            for (int i = 0; i < lines.size(); i++) {
                final int[] line = lines.get(i);
                add(line[0], line[1], i + 1 < lines.size() ? from + line[1] : end);
            }
        } else {
            add(0, stretch.length(), end);
        }
        stretch.setLength(0);
        lineEnds.clear();
        from = end + 1;
    }

    private void addLine(final List<int[]> lines, final int start, final int end) {
        if (!textOf(start, end).isEmpty()) {
            lines.add(new int[] {start, end});
        }
    }

    private void add(final int start, final int end, final int endsAt) {
        final String text = textOf(start, end);
        if (text.isEmpty()) {
            return;
        }
        int first = start;
        while (Character.isWhitespace(stretch.charAt(first))) {
            first++;
        }
        out.add(new IqlScript.Statement(text, from + first, endsAt));
    }

    private String textOf(final int start, final int end) {
        return stretch.substring(start, end).strip();
    }

    private boolean aloneOnItsLine(final int at) {
        final int next = script.indexOf('\n', at);
        return firstOnItsLine(script, at) && script.substring(at + 1, next < 0 ? script.length() : next).isBlank();
    }

    /*
     * Where each block of {@code script} begins and the place past its END. Only a BEGIN that an END closes opens one,
     * so a transaction begun with the word alone is no block; a CASE inside one is closed by an END of its own.
     */
    private static Map<Integer, Integer> blocks(final String script) {
        final Map<Integer, Integer> found = new HashMap<>();
        final Deque<Integer> open = new ArrayDeque<>();
        final int n = script.length();
        String before = ";";
        int i = 0;
        while (i < n) {
            final char c = script.charAt(i);
            if (c == '-' && i + 1 < n && script.charAt(i + 1) == '-') {
                final int next = script.indexOf('\n', i);
                i = next < 0 ? n : next;
            } else if (c == '"' || c == '\'') {
                final int close = script.indexOf(c, i + 1);
                before = "";
                i = close < 0 ? n : close + 1;
            } else if (wordStart(c)) {
                final int end = wordEnd(script, i);
                final String word = script.substring(i, end).toUpperCase(Locale.ROOT);
                if (word.equals("BEGIN") && !beginsTransaction(script, end)
                        && (BEFORE_A_BLOCK.contains(before) || firstOnItsLine(script, i))) {
                    open.push(i);
                } else if (word.equals("CASE") && !open.isEmpty()) {
                    open.push(NO_BLOCK);
                } else if (word.equals("END") && !open.isEmpty()) {
                    final int begun = open.pop();
                    if (begun != NO_BLOCK) {
                        found.put(begun, end);
                    }
                }
                before = word;
                i = end;
            } else {
                before = Character.isWhitespace(c) ? before : String.valueOf(c);
                i++;
            }
        }
        return found;
    }

    /* Whether a BEGIN that ends at {@code at} begins a transaction: it says so, or its statement ends there. */
    private static boolean beginsTransaction(final String script, final int at) {
        int i = at;
        while (i < script.length() && Character.isWhitespace(script.charAt(i))) {
            i++;
        }
        return i >= script.length() || script.charAt(i) == ';'
                || wordStart(script.charAt(i))
                        && TRANSACTION.contains(script.substring(i, wordEnd(script, i)).toUpperCase(Locale.ROOT));
    }

    private static boolean firstOnItsLine(final String script, final int at) {
        int i = at - 1;
        while (i >= 0 && script.charAt(i) != '\n') {
            if (!Character.isWhitespace(script.charAt(i))) {
                return false;
            }
            i--;
        }
        return true;
    }

    private static boolean wordStart(final char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    private static int wordEnd(final String script, final int start) {
        int i = start;
        while (i < script.length() && (wordStart(script.charAt(i)) || script.charAt(i) == '$'
                || script.charAt(i) == '#' || script.charAt(i) == ':')) {
            i++;
        }
        return i;
    }
}

/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Splits a QUERY into its words, numbers, quoted texts, parameters and signs, as SQL's are: a word may hold a colon
 * (an item's id, {@code minecraft:diamond}) and is matched without regard to case; a text is in single or double
 * quotes, a quote doubled inside standing for one; a parameter is {@code @name}.
 *
 * <p>Pure: no part of the game.
 */
final class QueryLexer {

    private QueryLexer() {
    }

    /** What a token is. */
    enum Kind { WORD, NUMBER, TEXT, PARAMETER, SIGN, END }

    /** One token: what it is, its text, and where it starts in the statement. */
    record Token(Kind kind, String text, int at) {

        /** Whether it is the word {@code word}, whatever its case. */
        boolean is(final String word) {
            return kind == Kind.WORD && text.equalsIgnoreCase(word);
        }

        /** Whether it is the sign {@code sign}. */
        boolean sign(final String sign) {
            return kind == Kind.SIGN && text.equals(sign);
        }

        /** Its text in capitals, as keywords compare. */
        String upper() {
            return text.toUpperCase(Locale.ROOT);
        }
    }

    /** The most letters a statement has, however it is run: longer than a file holds. */
    static final int MOST_LETTERS = 65_535;

    /** The tokens of {@code statement}, ending with one END; a quote left open or too long a statement is an error. */
    static List<Token> lex(final String statement) {
        if (statement.length() > MOST_LETTERS) {
            throw new QueryError(QueryTexts.STATEMENT_TOO_LONG.with(MOST_LETTERS));
        }
        final List<Token> out = new ArrayList<>();
        int i = 0;
        final int n = statement.length();
        while (i < n) {
            final char c = statement.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
            } else if (c == '\'' || c == '"') {
                i = text(statement, i, c, out);
            } else if (c == '@' && i + 1 < n && wordChar(statement.charAt(i + 1))) {
                final int end = wordEnd(statement, i + 1);
                out.add(new Token(Kind.PARAMETER, statement.substring(i + 1, end), i));
                i = end;
            } else if (Character.isDigit(c) || c == '.' && i + 1 < n && Character.isDigit(statement.charAt(i + 1))) {
                final int end = numberEnd(statement, i);
                out.add(new Token(Kind.NUMBER, statement.substring(i, end), i));
                i = end;
            } else if (wordChar(c)) {
                final int end = wordEnd(statement, i);
                out.add(new Token(Kind.WORD, statement.substring(i, end), i));
                i = end;
            } else {
                final String two = i + 1 < n ? statement.substring(i, i + 2) : "";
                final String sign = switch (two) {
                    case "<=", ">=", "<>", "!=", "||" -> two;
                    default -> String.valueOf(c);
                };
                out.add(new Token(Kind.SIGN, sign, i));
                i += sign.length();
            }
        }
        out.add(new Token(Kind.END, "", n));
        return out;
    }

    private static int text(final String statement, final int start, final char quote, final List<Token> out) {
        final StringBuilder text = new StringBuilder();
        int i = start + 1;
        while (i < statement.length()) {
            final char c = statement.charAt(i);
            if (c == quote) {
                if (i + 1 < statement.length() && statement.charAt(i + 1) == quote) {
                    text.append(quote);
                    i += 2;
                    continue;
                }
                out.add(new Token(Kind.TEXT, text.toString(), start));
                return i + 1;
            }
            text.append(c);
            i++;
        }
        throw new QueryError(QueryTexts.UNCLOSED_QUOTE.text(), start);
    }

    private static boolean wordChar(final char c) {
        return Character.isLetterOrDigit(c) || c == '_' || c == ':' || c == '$' || c == '#';
    }

    private static int wordEnd(final String statement, final int start) {
        int i = start;
        while (i < statement.length() && wordChar(statement.charAt(i))) {
            i++;
        }
        return i;
    }

    private static int numberEnd(final String statement, final int start) {
        int i = start;
        boolean dot = false;
        while (i < statement.length()) {
            final char c = statement.charAt(i);
            if (c == '.' && !dot) {
                dot = true;
            } else if (!Character.isDigit(c)) {
                break;
            }
            i++;
        }
        return i;
    }
}

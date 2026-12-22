/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import dev.jstech.computers.program.iql.IqlLexer.Token;
import dev.jstech.computers.program.iql.IqlLexer.Type;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.TextKey;
import java.util.List;

/**
 * A reader over a statement's tokens for the requests that are worded their own way ({@link IIqlRequest}): a word at a
 * place, a word expected, a name, a count, a time, a priority, and the end. Pure: no part of the game.
 */
final class IqlCursor {

    private final List<Token> tokens;
    private int pos;

    IqlCursor(final List<Token> tokens) {
        this.tokens = tokens;
    }

    /** Whether the token {@code at} from the start is the word {@code word}, in any case. */
    boolean isWord(final int at, final String word) {
        return at < tokens.size() && tokens.get(at).type() == Type.WORD && tokens.get(at).text().equalsIgnoreCase(word);
    }

    /** Whether the next token is the word {@code word}, in any case. */
    boolean peek(final String word) {
        return isWord(pos, word);
    }

    /** Whether there is a next token at all. */
    boolean more() {
        return pos < tokens.size();
    }

    /** Steps past the next token, which must be the word {@code word}. */
    void expect(final String word) {
        if (!peek(word)) {
            throw IqlError.of(IqlError.EXPECTED, word);
        }
        pos++;
    }

    /** Steps past the next token if it is the word {@code word}; whether it was. */
    boolean take(final String word) {
        if (peek(word)) {
            pos++;
            return true;
        }
        return false;
    }

    /** A name: a word, a number, or written in quotes; refused when there is none, as {@code what} says. */
    String name(final TextKey what) {
        if (!more() || tokens.get(pos).type() == Type.OPERATOR || tokens.get(pos).text().isBlank()) {
            throw IqlError.of(IqlError.EXPECTED, what);
        }
        return tokens.get(pos++).text();
    }

    /** A count: a number, or ALL ({@link IqlOperation#ALL}); none ({@link IqlOperation#NONE}) when neither follows. */
    long count() {
        if (more() && tokens.get(pos).type() == Type.NUMBER) {
            try {
                return Math.max(0L, Long.parseLong(tokens.get(pos++).text()));
            } catch (final NumberFormatException e) {
                throw IqlError.of(IqlError.EXPECTED_GOT, IqlError.A_QUANTITY, tokens.get(pos - 1).text());
            }
        }
        return take("ALL") ? IqlOperation.ALL : IqlOperation.NONE;
    }

    /** A time, as 30s, 10m or 2h, or a bare number of seconds, in ticks. */
    long duration() {
        if (!more()) {
            throw IqlError.of(IqlError.EXPECTED, IqlError.A_DURATION);
        }
        return IqlDuration.toTicks(tokens.get(pos++).text());
    }

    /** A priority after the word PRIORITY when it follows; the default when it does not. */
    OperationPriority priority() {
        if (!take("PRIORITY")) {
            return OperationPriority.DEFAULT;
        }
        final String word = name(IqlError.A_LEVEL);
        return OperationPriority.fromKeyword(word).orElseThrow(() -> IqlError.of(IqlError.UNKNOWN_PRIORITY, word));
    }

    /** A comparison operator, as {@code >=}; refused when the next token is none. */
    String operator() {
        if (!more() || tokens.get(pos).type() != Type.OPERATOR) {
            throw IqlError.of(IqlError.EXPECTED, IqlError.A_COMPARISON);
        }
        return tokens.get(pos++).text();
    }

    /** Refuses whatever is left: the request ended at the token before it. */
    void end() {
        if (more()) {
            throw IqlError.of(IqlError.UNEXPECTED_TOKEN, tokens.get(pos).text());
        }
    }
}

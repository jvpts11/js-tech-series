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
import java.util.List;

/**
 * One {@code MOVE} to another network: what this network keeps, sent across to a network it is federated with, as the
 * Network Interactor's Federated tab sends what is on the cursor. It names the thing and how many of it, or everything
 * the network keeps, and the network by the name its players gave it or by its id. Pure, so it is tested without the
 * game; the Mainframe that runs it finds the network and sets an Operation going for each thing.
 *
 * <pre>
 * MOVE ALL TO NETWORK 'MainNetwork'
 * MOVE ALL minecraft:iron_ingot TO NETWORK 'MainNetwork'
 * MOVE 64 minecraft:iron_ingot TO NETWORK 'MainNetwork' PRIORITY HIGH
 * </pre>
 *
 * @param quantity how many of the thing, {@link IqlOperation#ALL} for all of it
 * @param item     the thing, by its id; empty for everything the network keeps
 * @param network  the network it goes to
 * @param priority the level its Operations are queued at
 */
public record IqlFederatedMove(long quantity, String item, String network, OperationPriority priority) {

    /** Whether {@code input} is a MOVE to another network, which this reads rather than the action parser. */
    public static boolean isFederatedMove(final String input) {
        final List<Token> tokens = IqlLexer.lex(input == null ? "" : input);
        if (tokens.isEmpty() || !word(tokens.getFirst(), "MOVE")) {
            return false;
        }
        for (int at = 1; at + 2 < tokens.size(); at++) {
            if (word(tokens.get(at), "TO") && word(tokens.get(at + 1), "NETWORK")) {
                return true;
            }
        }
        return false;
    }

    /** Reads a MOVE to another network. */
    public static IqlFederatedMove parse(final String input) {
        final List<Token> tokens = IqlLexer.lex(input == null ? "" : input);
        int at = 1;
        long quantity = IqlOperation.ALL;
        final boolean all = at < tokens.size() && word(tokens.get(at), "ALL");
        if (all) {
            at++;
        } else if (at < tokens.size() && tokens.get(at).type() == Type.NUMBER) {
            quantity = count(tokens.get(at++).text());
        }
        String item = "";
        if (at < tokens.size() && !word(tokens.get(at), "TO")) {
            item = tokens.get(at++).text();
        }
        // Everything the network keeps is asked for with ALL, never by leaving the thing out.
        if (item.isEmpty() && !all) {
            throw IqlError.of(IqlError.EXPECTED_GOT, IqlError.AN_ITEM, "TO");
        }
        if (at + 1 >= tokens.size() || !word(tokens.get(at), "TO") || !word(tokens.get(at + 1), "NETWORK")) {
            throw IqlError.of(IqlError.UNEXPECTED_TOKEN, at < tokens.size() ? tokens.get(at).text() : "");
        }
        at += 2;
        if (at >= tokens.size() || tokens.get(at).type() != Type.WORD && tokens.get(at).type() != Type.STRING) {
            throw IqlError.of(IqlError.EXPECTED, IqlError.A_NETWORK);
        }
        final String network = tokens.get(at++).text();
        OperationPriority priority = OperationPriority.DEFAULT;
        if (at < tokens.size() && word(tokens.get(at), "PRIORITY")) {
            if (++at >= tokens.size()) {
                throw IqlError.of(IqlError.EXPECTED, IqlError.A_LEVEL);
            }
            final Token level = tokens.get(at++);
            priority = OperationPriority.fromKeyword(level.text())
                    .orElseThrow(() -> IqlError.of(IqlError.UNKNOWN_PRIORITY, level.text()));
        }
        if (at < tokens.size()) {
            throw IqlError.of(IqlError.UNEXPECTED_TOKEN, tokens.get(at).text());
        }
        return new IqlFederatedMove(quantity, item, network, priority);
    }

    /** Whether it sends everything the network keeps, rather than one thing. */
    public boolean everything() {
        return item.isEmpty();
    }

    /* A count of things: a whole number of at least one. */
    private static long count(final String token) {
        try {
            final long count = Long.parseLong(token);
            if (count > 0L) {
                return count;
            }
        } catch (final NumberFormatException e) {
            // Falls through to the refusal below, which says what was expected.
        }
        throw IqlError.of(IqlError.EXPECTED_GOT, IqlError.A_QUANTITY, token);
    }

    private static boolean word(final Token token, final String keyword) {
        return token.type() == Type.WORD && token.text().equalsIgnoreCase(keyword);
    }
}

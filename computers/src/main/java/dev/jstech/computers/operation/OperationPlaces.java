/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import java.util.Locale;

/**
 * Where an Operation took its items from and where it put them, by database and table, read from the statement that
 * made it (computers/docs/design/operations.md): what the Operations list's Database column shows, as
 * {@code master.items -> shop.ores}, {@code -> shop.ores} for an INSERT, {@code master.items -> this computer} for a
 * SELECT.
 *
 * <p>Pure: no part of the game.
 */
public final class OperationPlaces {

    /** Where the items go between: from, then to. */
    public static final String ARROW = " -> ";

    private OperationPlaces() {
    }

    /**
     * The places {@code statement} names, as the Database column shows them; {@code here} is what a SELECT's items
     * come to ("this computer", in the player's words). Empty for a statement that names none.
     */
    public static String of(final String statement, final String here) {
        if (statement == null || statement.isBlank()) {
            return "";
        }
        final String[] words = statement.strip().replace(";", "").split("\\s+");
        final String verb = words[0].toUpperCase(Locale.ROOT);
        final String from = after(words, "FROM");
        final String to = after(words, "TO");
        final String into = after(words, "INTO");
        return switch (verb) {
            case "SELECT" -> (from.isEmpty() ? "master.items" : from) + ARROW + here;
            case "INSERT" -> ARROW + (into.isEmpty() ? "master.items" : into);
            case "MOVE", "DELETE" -> (from.isEmpty() ? "master.items" : from) + (to.isEmpty() ? "" : ARROW + to);
            case "CRAFT", "DROP", "UPDATE" -> from.isEmpty() ? "master.items" : from;
            default -> "";
        };
    }

    /* The word after {@code keyword} in {@code words}, or none. */
    private static String after(final String[] words, final String keyword) {
        for (int i = 0; i + 1 < words.length; i++) {
            if (words[i].equalsIgnoreCase(keyword)) {
                return words[i + 1];
            }
        }
        return "";
    }
}

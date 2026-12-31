/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.TextKey;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** What the YourIQL Workbench says of the word the caret is on: what it does and how it is written. */
final class YourIqlHelp {

    private static final Map<String, Entry> ALL = new LinkedHashMap<>();

    /**
     * What is said of a word.
     *
     * @param syntax how it is written, a line each: the language's own words, the same to everyone
     */
    record Entry(String word, TextKey does, List<String> syntax) {

        Entry {
            syntax = List.copyOf(syntax);
        }
    }

    static {
        put("QUERY", YourIqlTexts.HELP_QUERY, "QUERY columns", "FROM table", "WHERE test", "ORDER BY column", "LIMIT n");
        put("SELECT", YourIqlTexts.HELP_SELECT, "SELECT n item", "FROM server", "TO place");
        put("INSERT", YourIqlTexts.HELP_INSERT, "INSERT INTO table", "(columns)", "VALUES (values)");
        put("UPDATE", YourIqlTexts.HELP_UPDATE, "UPDATE table", "SET column = value", "WHERE test");
        put("DELETE", YourIqlTexts.HELP_DELETE, "DELETE FROM table", "WHERE test");
        put("CRAFT", YourIqlTexts.HELP_CRAFT, "CRAFT n item", "TO this");
        put("CREATE", YourIqlTexts.HELP_CREATE, "CREATE TABLE name", "(column TYPE,", " column TYPE)");
        put("ALTER", YourIqlTexts.HELP_ALTER, "ALTER TABLE name", "ADD column TYPE", "DROP column");
        put("DROP", YourIqlTexts.HELP_DROP, "DROP TABLE name", "DROP VIEW name", "DROP JOB name");
        put("USE", YourIqlTexts.HELP_USE, "USE database");
        put("JOIN", YourIqlTexts.HELP_JOIN, "FROM table a", "JOIN table b", "ON a.x = b.x");
        put("LOCK", YourIqlTexts.HELP_LOCK, "LOCK n item", "UNLOCK item");
    }

    private YourIqlHelp() {
    }

    private static void put(final String word, final TextKey does, final String... syntax) {
        ALL.put(word, new Entry(word, does, List.of(syntax)));
    }

    /** What is known of the word the caret touches, or else of the statement it is in; null with neither. */
    static Entry of(final String line, final int column, final String statement) {
        int from = Math.min(column, line.length());
        int to = from;
        while (from > 0 && Character.isLetter(line.charAt(from - 1))) {
            from--;
        }
        while (to < line.length() && Character.isLetter(line.charAt(to))) {
            to++;
        }
        final Entry touched = ALL.get(line.substring(from, to).toUpperCase(Locale.ROOT));
        return touched != null ? touched : ALL.get(statement.strip().split("[^A-Za-z]", 2)[0].toUpperCase(Locale.ROOT));
    }
}

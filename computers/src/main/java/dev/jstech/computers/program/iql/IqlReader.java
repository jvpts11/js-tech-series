/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import dev.jstech.computers.program.iql.query.IqlDialect;
import dev.jstech.computers.program.iql.query.QueryError;
import dev.jstech.computers.program.iql.query.QueryParser;
import dev.jstech.computers.program.iql.query.RowParser;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;
import org.jetbrains.annotations.Nullable;

/**
 * Reads a statement of the language's core without running it, by the reader its shape calls for: a QUERY in full or a
 * statement on databases and rows by the query reader, the rest by the item verbs'. A script is looked over with it
 * before any of it runs, and a studio's Parse button uses it. What an engine adds of its own is that engine's to read.
 *
 * <p>Pure: no part of the game.
 */
public final class IqlReader {

    /* The words that begin a line of a statement begun on a line before it, where they begin no statement. */
    private static final Set<String> CLAUSES = Set.of("FROM", "TO", "WHERE", "IF", "AND", "OR", "ORDER", "LIMIT",
            "GROUP", "HAVING", "JOIN", "ON", "WITH", "AS", "VALUES");
    /* The most lines of one statement looked through for the one that is wrong. */
    private static final int MOST_LINES = 256;

    private IqlReader() {
    }

    /**
     * What a statement cannot be read for.
     *
     * @param said why, in words a player reads
     * @param at   where the reading stopped, as the reader that stopped tells it: below zero for nowhere in particular
     */
    public record Unreadable(Text said, int at) {
    }

    /**
     * What is wrong with a script.
     *
     * @param where the line, or the whole statement, that cannot be read
     * @param why   why, in words a player reads
     */
    public record Misread(String where, Text why) {
    }

    /**
     * Why {@code statement} cannot be read in {@code dialect}'s words, or null when it can. A WAIT, which only a body
     * may hold, reads as any other: whether it may stand where it is written is for whoever runs it to say.
     */
    @Nullable
    public static Unreadable unreadable(final String statement, final IqlDialect dialect) {
        // GO ends a batch in a script, as Midsoft's studio reads it: nothing to read.
        if (statement.strip().equalsIgnoreCase("GO")) {
            return null;
        }
        try {
            if (IqlWait.isWait(statement)) {
                IqlWait.read(statement);
                return null;
            }
            if (QueryParser.isFull(statement)) {
                QueryParser.parse(statement, dialect);
                return null;
            }
            if (RowParser.isRow(statement)) {
                RowParser.parse(statement, dialect);
                return null;
            }
        } catch (final QueryError wrong) {
            return new Unreadable(wrong.said(), Math.max(0, wrong.at()));
        } catch (final IqlError wrong) {
            return new Unreadable(wrong.text(), IqlParseResult.NO_POSITION);
        }
        final IqlParseResult parsed = IqlParser.tryParse(statement);
        return parsed.ok() ? null : new Unreadable(parsed.error(), parsed.position());
    }

    /**
     * Which line of {@code statement}, which cannot be read, the reading stops at, and why: a script written one
     * statement a line is one long statement once a line of it is wrong, and it is that line whoever wrote it needs
     * named. It is the whole statement where no one line is to blame, as when its first line is only its beginning.
     *
     * @param unreadable why a statement cannot be read, null when it can: the reader the script is written for
     */
    public static Misread misread(final String statement, final Function<String, Text> unreadable) {
        final List<String> lines = statement.lines().map(String::strip).filter(line -> !line.isEmpty()).toList();
        if (lines.size() > 1 && lines.size() <= MOST_LINES) {
            String before = "";
            for (final String line : lines) {
                final String joined = before.isEmpty() ? line : before + "\n" + line;
                final Text together = unreadable.apply(joined);
                final Text alone = together == null ? null : unreadable.apply(line);
                if (alone != null && !before.isEmpty()) {
                    return new Misread(line, CLAUSES.contains(firstWord(line)) ? together : alone);
                }
                if (alone != null) {
                    break;
                }
                before = together == null ? joined : line;
            }
        }
        final Text why = unreadable.apply(statement);
        return new Misread(statement, why == null ? Text.EMPTY : why);
    }

    private static String firstWord(final String line) {
        return line.split("\\s", 2)[0].toUpperCase(Locale.ROOT);
    }
}

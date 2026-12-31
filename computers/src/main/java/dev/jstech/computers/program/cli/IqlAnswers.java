/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.program.iql.IqlRowCount;
import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.text.TextLists;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * How a prompt shows what the network answered to the statements of a text, one after another, whether they were typed
 * after {@code iql} or read from a file by {@code run}: a refusal in red, the rows of a read as a list or a table, and
 * a line for anything else.
 */
@TextHolder
final class IqlAnswers {

    /** The column a read's own table names its rows by, where they have a number to be named by. */
    private static final String ID_COLUMN = "id";
    /* The most letters of a cell a query's column shows, but for its last. */
    private static final int WIDEST_COLUMN = 24;
    /* The spaces between one column and the next. */
    private static final int COLUMN_GAP = 2;
    private static final Pattern LINE_BREAKS = Pattern.compile("\\s*\\R\\s*");
    private static final TextKey NO_ROWS = TextKey.of("jsc.cli.network.iql.no_rows", "no rows");

    private IqlAnswers() {
    }

    /**
     * Prints {@code answers} in order. A big query holds the prompt for its time, then answers: what comes from it on
     * is laid out now and shown then.
     */
    static void print(final CliOutput out, final List<ICliComputer.StatementResult> answers) {
        int at = 0;
        while (at < answers.size() && answers.get(at).waitTicks() <= 0) {
            print(out, answers.get(at));
            at++;
        }
        if (at == answers.size()) {
            return;
        }
        final ICliComputer.StatementResult first = answers.get(at);
        final CliOutput held = new CliOutput(out.width());
        int ticks = 0;
        for (final ICliComputer.StatementResult answer : answers.subList(at, answers.size())) {
            print(held, answer);
            ticks += answer.waitTicks();
        }
        out.start(new WaitedAnswer(first.running(), first.said(), held.lines(), ticks));
    }

    private static void print(final CliOutput out, final ICliComputer.StatementResult answer) {
        if (!answer.ok()) {
            out.error(answer.said());
            return;
        }
        final boolean read = !answer.rows().isEmpty() || !answer.table().isNone();
        if (read) {
            rows(out, answer);
        }
        // A list says how many rows it has by itself; a plan's line, or an engine's own word, says more than they do.
        if (!answer.said().isEmpty() && !(read && IqlRowCount.is(answer.said()))) {
            out.styled(answer.said(), CliStyle.OK);
        }
    }

    /* The rows of a read as the prompt lists them, or that there were none. */
    private static void rows(final CliOutput out, final ICliComputer.StatementResult answer) {
        if (answer.rows().isEmpty() && !answer.table().rows().isEmpty()) {
            table(out, answer.table());
            return;
        }
        if (answer.rows().isEmpty()) {
            out.dim(NO_ROWS);
            return;
        }
        // What a statement about one of them takes goes first: an Operation is paused or cancelled by its id.
        final boolean named = answer.table().columns().contains(ID_COLUMN);
        for (final ICliComputer.StoredItem item : answer.rows()) {
            final List<Text> cells = new ArrayList<>(3);
            if (named && !item.id().isEmpty()) {
                cells.add(Text.literal(item.id()));
            }
            cells.add(item.name());
            if (!item.detail().isEmpty()) {
                cells.add(item.detail());
            }
            out.row(TextLists.join(" · ", cells), Text.literal(CliText.group(item.quantity())));
        }
    }

    /*
     * A query's own columns, as a database's prompt lists them: each as wide as what is in it, up to a limit. The last
     * one has none, since nothing is lined up after it: a statement or a body read by itself is read whole.
     */
    private static void table(final CliOutput out, final IqlTable table) {
        final int last = table.columns().size() - 1;
        final int[] widths = new int[last + 1];
        int whole = 0;
        for (int at = 0; at <= last; at++) {
            widths[at] = table.columns().get(at).length();
            for (final List<Text> row : table.rows()) {
                widths[at] = Math.max(widths[at], at < row.size() ? cell(row.get(at)).length() : 0);
            }
            // The last column is never cut, so it is not what decides whether the others are.
            whole += at == last ? 0 : widths[at] + COLUMN_GAP;
        }
        /*
         * Cut only when the columns before the last are wider together than the console: a job's schedule or a name a
         * few letters past the limit was cut on a line that had room for all of it.
         */
        if (whole > out.width()) {
            int cut = 0;
            for (int at = 0; at < last; at++) {
                widths[at] = Math.min(WIDEST_COLUMN, widths[at]);
                cut += widths[at] + COLUMN_GAP;
            }
            if (cut > out.width()) {
                rowByRow(out, table);
                return;
            }
        }
        out.header(lineOf(table.columns(), widths));
        for (final List<Text> row : table.rows()) {
            out.line(lineOf(row.stream().map(IqlAnswers::cell).toList(), widths));
        }
    }

    /*
     * A table with more columns than the console has room for however they are cut: a row at a time, each column on a
     * line of its own, as a database's prompt turns a wide table on its side. Broken over the console's lines, its
     * headings stood in three rows and no cell under its own.
     */
    private static void rowByRow(final CliOutput out, final IqlTable table) {
        final List<String> columns = table.columns();
        int widest = 0;
        for (final String column : columns) {
            widest = Math.max(widest, column.length());
        }
        int number = 0;
        for (final List<Text> row : table.rows()) {
            number++;
            out.header("[" + number + "]");
            for (int at = 0; at < columns.size() && at < row.size(); at++) {
                final String column = columns.get(at);
                out.line((column + " ".repeat(widest - column.length() + COLUMN_GAP) + cell(row.get(at)))
                        .stripTrailing());
            }
        }
    }

    /* A cell on the one line its row has, whatever lines were written in it. */
    private static String cell(final Text value) {
        return LINE_BREAKS.matcher(value.english()).replaceAll(" ");
    }

    private static String lineOf(final List<String> cells, final int[] widths) {
        final StringBuilder line = new StringBuilder();
        for (int at = 0; at < widths.length && at < cells.size(); at++) {
            final String cell = cells.get(at);
            final String shown = cell.length() > widths[at] ? cell.substring(0, widths[at]) : cell;
            line.append(shown).append(" ".repeat(widths[at] - shown.length() + COLUMN_GAP));
        }
        return line.toString().stripTrailing();
    }
}

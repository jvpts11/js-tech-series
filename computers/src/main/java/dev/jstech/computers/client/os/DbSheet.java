/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.os.KeptFields;
import dev.jstech.computers.os.edit.CodeRuns;
import dev.jstech.computers.program.iql.IqlColouring;
import dev.jstech.computers.program.iql.IqlScript;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * A query open in a database program: its text, what its last run answered, what was said of it, and the run going on.
 * A script goes a statement at a time, the next only when the last has come back, so every answer lands beside the
 * statement that asked.
 */
final class DbSheet {

    /** Its number in its window, which an answer from the network carries back. */
    final int id;
    final CodeArea code = new CodeArea();
    final List<Answer> answers = new ArrayList<>();
    final List<Said> said = new ArrayList<>();
    /** The statements run in it, the newest first, with how each went. */
    final List<Done> log = new ArrayList<>();
    /** The file it was opened from or saved to; empty until it has one. */
    String path = "";
    String name;
    boolean dirty;
    /** The most rows a query without a limit of its own brings, or 0 for all of them. */
    int limit = 1_000;
    @Nullable
    Run run;
    private static final int MOST_SAID = 200;
    private static final int MOST_LOG = 100;
    static final String EXTENSION = "iql";

    DbSheet(final int id, final String name) {
        this.id = id;
        this.name = name;
        this.code.setColouring(lines -> CodeRuns.byLine(lines, IqlColouring.spans(lines)));
        this.code.setOnEdit(() -> {
            this.dirty = true;
            this.code.setMarks(List.of());
        });
    }

    /** Writes down what is in it under its place {@code n} among the sheets of its window. */
    void keep(final KeptFields kept, final int n) {
        kept.put("path" + n, this.path).put("changed" + n, this.dirty).put("text" + n, this.code.text());
    }

    /** Stands as {@link #keep} wrote the sheet at {@code n}, the caret beside the letters it was beside. */
    void follow(final KeptFields kept, final int n) {
        if (kept.has("text" + n) && !kept.get("text" + n).equals(this.code.text())) {
            this.code.document().follow(kept.get("text" + n));
        }
        this.path = kept.get("path" + n);
        this.dirty = kept.on("changed" + n);
    }

    /** What its tab says: the file's name, or what it is called, with a star while it has changes not saved. */
    String title() {
        final String base = this.path.isEmpty() ? this.name
                : this.path.substring(Math.max(this.path.lastIndexOf('/'), this.path.lastIndexOf('\\')) + 1);
        return this.dirty && !this.path.isEmpty() ? base + " *" : base;
    }

    /** The name a file dialog offers for it. */
    String suggested() {
        return this.path.isEmpty() ? this.name.replaceAll("[^A-Za-z0-9]+", "_").toLowerCase(Locale.ROOT) + "."
                + EXTENSION : this.path.substring(Math.max(this.path.lastIndexOf('/'), this.path.lastIndexOf('\\')) + 1);
    }

    /** What the last run answered last, or null for a run that read no table. */
    @Nullable
    Answer answer() {
        return this.answers.isEmpty() ? null : this.answers.getLast();
    }

    void say(final Text words, final boolean ok) {
        this.said.add(new Said(GameText.resolve(words), ok));
        while (this.said.size() > MOST_SAID) {
            this.said.removeFirst();
        }
    }

    void note(final String statement, final boolean ok, final String why, final long millis, final long at) {
        this.log.addFirst(new Done(statement.strip().replaceAll("\\s+", " "), ok, why, millis, at));
        while (this.log.size() > MOST_LOG) {
            this.log.removeLast();
        }
    }

    /** The statement the caret stands on, or the one selected, or an empty one. */
    String here() {
        if (this.code.document().hasSelection()) {
            return this.code.document().selectedText().strip();
        }
        final String whole = this.code.text();
        final IqlScript.Statement at = IqlScript.at(whole, offset(whole, this.code.document().cursorLine(),
                this.code.document().cursorCol()));
        return at == null ? "" : at.text().strip();
    }

    static int offset(final String text, final int line, final int col) {
        int at = 0;
        for (int i = 0; i < line; i++) {
            final int next = text.indexOf('\n', at);
            if (next < 0) {
                return text.length();
            }
            at = next + 1;
        }
        return Math.min(text.length(), at + col);
    }

    static int lineOf(final String text, final int offset) {
        return 1 + (int) text.substring(0, Math.min(offset, text.length())).chars().filter(c -> c == '\n').count();
    }

    /** A table a statement read, its cells in the player's language. */
    record Answer(List<String> columns, List<List<String>> rows, long millis) {

        Answer {
            columns = List.copyOf(columns);
            rows = List.copyOf(rows);
        }
    }

    /** A line said of a run. */
    record Said(String words, boolean ok) {
    }

    /** A statement that was run: how it went, how long its answer took and the world's time it was asked at. */
    record Done(String statement, boolean ok, String why, long millis, long at) {
    }

    /** A run under way. */
    static final class Run {

        final List<IqlScript.Statement> statements;
        final String script;
        final int base;
        int next;
        boolean failed;
        long sentAt;

        Run(final List<IqlScript.Statement> statements, final String script, final int base) {
            this.statements = List.copyOf(statements);
            this.script = script;
            this.base = base;
        }

        @Nullable
        IqlScript.Statement current() {
            return this.next < this.statements.size() ? this.statements.get(this.next) : null;
        }
    }
}

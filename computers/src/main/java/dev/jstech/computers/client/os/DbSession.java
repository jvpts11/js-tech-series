/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.IqlResultPayload;
import dev.jstech.computers.operation.payload.IsmsActionPayload;
import dev.jstech.computers.operation.payload.IsmsSchemaPayload;
import dev.jstech.computers.operation.payload.RequestIsmsSchemaPayload;
import dev.jstech.computers.operation.payload.RunIqlPayload;
import dev.jstech.computers.program.iql.IqlReader;
import dev.jstech.computers.program.iql.IqlScript;
import dev.jstech.computers.program.iql.query.IqlDialect;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What a window of a database program has going with its network: the network's databases as it last heard of them, its
 * queries, and the statements it sends, one at a time, with what they answer. The Nextgre Planner Studio and the
 * YourIQL Workbench each have one; they differ in the dialect they read and in everything a player sees.
 */
final class DbSession {

    private final IHostAddress host;
    private final IHostAddress monitor;
    private final IqlDialect dialect;
    private final int window = IsmsApp.nextWindowNumber();
    private final List<DbSheet> sheets = new ArrayList<>();
    private final Runnable changed;
    private IsmsSchemaPayload schema;
    /** The database the window's statements run in, as its last USE chose. */
    private String database = MASTER;
    private int sheetsMade;
    /** Who waits for the answer of each statement run beside the sheets, by its number. */
    private final Map<Integer, Consumer<Reply>> asked = new HashMap<>();
    private int asides;
    private final List<DbSheet.Done> log = new ArrayList<>();
    static final String MASTER = "master";
    private static final int MOST_LOG = 200;
    /** The number of a statement no sheet asked, whose answer goes to whoever asked it. */
    private static final int ASIDE = 0;
    private static final Set<DbSession> OPEN = Collections.newSetFromMap(new WeakHashMap<>());

    /** @param changed what is done when the network's databases may be others: a run that ended, a new schema */
    DbSession(final IHostAddress host, final IHostAddress monitor, final IqlDialect dialect, final Runnable changed) {
        this.host = host;
        this.monitor = monitor;
        this.dialect = dialect;
        this.changed = changed;
        this.open();
    }

    /** Takes an answer into the window that asked. */
    static void accept(final IqlResultPayload payload) {
        List.copyOf(OPEN).stream().filter(one -> one.window == payload.window()).forEach(one -> one.answer(payload));
    }

    /** Takes a network's databases into the window that asked. */
    static void acceptSchema(final IsmsSchemaPayload payload) {
        List.copyOf(OPEN).stream().filter(one -> one.window == payload.window()).forEach(one -> {
            one.schema = payload;
            one.changed.run();
        });
    }

    void open() {
        OPEN.add(this);
    }

    void close() {
        OPEN.remove(this);
    }

    int window() {
        return this.window;
    }

    IHostAddress host() {
        return this.host;
    }

    IHostAddress monitor() {
        return this.monitor;
    }

    @Nullable
    IsmsSchemaPayload schema() {
        return this.schema;
    }

    String database() {
        return this.database;
    }

    // sheets

    /** Opens a query called as {@code name} says of its number, holding {@code text}. */
    DbSheet sheet(final BiNamer name, final String text) {
        this.sheetsMade++;
        final DbSheet made = new DbSheet(this.sheetsMade, name.of(this.database, this.sheetsMade));
        made.code.setText(text);
        made.dirty = false;
        this.sheets.add(made);
        return made;
    }

    List<DbSheet> sheets() {
        return List.copyOf(this.sheets);
    }

    void drop(final DbSheet sheet) {
        this.sheets.remove(sheet);
    }

    /** What was run in the window, whichever sheet it was in, the newest first. */
    List<DbSheet.Done> log() {
        return List.copyOf(this.log);
    }

    void keep(final DbSheet.Done done) {
        this.log.addFirst(done);
        while (this.log.size() > MOST_LOG) {
            this.log.removeLast();
        }
    }

    // asking

    void send(final CustomPacketPayload payload) {
        if (!OffscreenDesktop.drawingFace()) {
            PacketDistributor.sendToServer(payload);
        }
    }

    void askSchema() {
        this.send(new RequestIsmsSchemaPayload(this.host, this.window));
    }

    void act(final int action, final String target) {
        this.send(new IsmsActionPayload(this.monitor, this.host, this.window, action, target, 0));
    }

    /**
     * Runs one statement beside the sheets; {@code then} hears what came of it. It may be written as a script writes
     * it, with the semicolon that ends it: the engine is handed the statement alone.
     */
    void aside(final String statement, final Consumer<Reply> then) {
        this.asides++;
        this.asked.put(this.asides, then);
        final String whole = statement.strip();
        this.send(new RunIqlPayload(this.host, this.monitor, this.window, ASIDE, this.asides,
                whole.endsWith(";") ? whole.substring(0, whole.length() - 1) : whole));
    }

    /** What came of a statement run beside the sheets: whether it went, what was said, and what it read. */
    record Reply(boolean ok, Text said, DbSheet.Answer answer) {
    }

    /** Runs a sheet's script, or only what is selected in it; false for one with nothing in it. */
    boolean run(final DbSheet sheet) {
        if (sheet.run != null) {
            return false;
        }
        final boolean part = sheet.code.document().hasSelection();
        final String whole = sheet.code.text();
        final int base = !part ? 0 : DbSheet.offset(whole, sheet.code.document().selectionStart().line(),
                sheet.code.document().selectionStart().col());
        return this.begin(sheet, this.statements(part ? sheet.code.document().selectedText() : whole), whole, base);
    }

    /** The statements a script has, as the engine's dialect reads them. */
    List<IqlScript.Statement> statements(final String script) {
        return IqlScript.split(script, line -> IqlReader.unreadable(line, this.dialect) == null);
    }

    /** Runs the one statement the caret is in; false for a caret in none. */
    boolean runHere(final DbSheet sheet) {
        final String whole = sheet.code.text();
        final IqlScript.Statement here = IqlScript.at(whole, DbSheet.offset(whole,
                sheet.code.document().cursorLine(), sheet.code.document().cursorCol()));
        return sheet.run == null && this.begin(sheet, here == null || here.text().isBlank() ? List.of()
                : List.of(here), whole, 0);
    }

    private boolean begin(final DbSheet sheet, final List<IqlScript.Statement> statements, final String whole,
                          final int base) {
        sheet.answers.clear();
        sheet.said.clear();
        sheet.code.setMarks(List.of());
        if (statements.isEmpty()) {
            return false;
        }
        sheet.run = new DbSheet.Run(statements, whole, base);
        this.next(sheet);
        return true;
    }

    /** Sends nothing more of a run; what it set going goes on. */
    void stop(final DbSheet sheet) {
        sheet.run = null;
    }

    private void next(final DbSheet sheet) {
        final IqlScript.Statement statement = sheet.run == null ? null : sheet.run.current();
        if (statement != null) {
            sheet.run.sentAt = System.currentTimeMillis();
            this.send(new RunIqlPayload(this.host, this.monitor, this.window, sheet.id, sheet.run.next,
                    limited(statement.text(), sheet.limit)));
        }
    }

    /* A query with no limit of its own takes the sheet's, as these programs do. */
    private static String limited(final String statement, final int limit) {
        final String bare = statement.strip();
        final String upper = bare.toUpperCase(Locale.ROOT);
        return limit <= 0 || !upper.startsWith("QUERY") || upper.matches("(?s).*\\bLIMIT\\s+\\d+.*")
                ? statement : bare.replaceAll(";\\s*$", "") + " LIMIT " + limit;
    }

    private void answer(final IqlResultPayload payload) {
        if (payload.tab() == IsmsActionPayload.NO_TAB) {
            this.askSchema();
            return;
        }
        if (payload.tab() == ASIDE) {
            final Consumer<Reply> then = this.asked.remove(payload.seq());
            if (then != null) {
                then.accept(new Reply(payload.ok(), payload.message(), read(payload, 0L)));
            }
            return;
        }
        final DbSheet sheet = this.sheets.stream().filter(one -> one.id == payload.tab()).findFirst().orElse(null);
        if (sheet == null || sheet.run == null || payload.seq() != sheet.run.next) {
            return;
        }
        final DbSheet.Run run = sheet.run;
        final IqlScript.Statement statement = run.current();
        final long took = System.currentTimeMillis() - run.sentAt;
        if (!payload.columns().isEmpty()) {
            sheet.answers.add(read(payload, took));
        }
        if (!payload.message().isEmpty()) {
            sheet.say(payload.message(), payload.ok());
        }
        final Minecraft mc = Minecraft.getInstance();
        sheet.note(statement.text(), payload.ok(), GameText.resolve(payload.message()), took,
                mc.level == null ? 0L : mc.level.getDayTime());
        this.keep(sheet.log.getFirst());
        if (payload.ok()) {
            this.used(statement.text());
        } else {
            run.failed = true;
            this.mark(sheet, run, statement, GameText.resolve(payload.message()));
        }
        run.next++;
        if (run.current() != null && !run.failed) {
            this.next(sheet);
            return;
        }
        sheet.run = null;
        // A run may have made, dropped or changed what the window shows of the network.
        this.askSchema();
    }

    private static DbSheet.Answer read(final IqlResultPayload payload, final long took) {
        return new DbSheet.Answer(payload.columns(), payload.rows().stream()
                .map(row -> row.stream().map(GameText::resolve).toList()).toList(), took);
    }

    private void used(final String statement) {
        final String[] words = statement.strip().replaceAll(";\\s*$", "").split("\\s+");
        if (words.length == 2 && words[0].equalsIgnoreCase("USE")) {
            this.database = words[1].toLowerCase(Locale.ROOT);
        }
    }

    /* Points at the word a statement stopped at, or at its first line when the language read it all. */
    private void mark(final DbSheet sheet, final DbSheet.Run run, final IqlScript.Statement statement,
                      final String why) {
        final IqlReader.Unreadable wrong = IqlReader.unreadable(statement.text(), this.dialect);
        final int[] span = wrong == null ? null : IqlScript.tokenSpan(statement.text(), wrong.at());
        final int from = run.base + statement.start() + (span == null ? 0 : span[0]);
        final int line = DbSheet.lineOf(run.script, from);
        final int column = from - run.script.lastIndexOf('\n', Math.max(0, from - 1));
        sheet.code.setMarks(List.of(new CodeArea.Mark(line, span == null ? 0 : column,
                span == null ? 0 : span[1] - span[0], true, why)));
    }

    /** What a new sheet is called, by the database in use and its number. */
    interface BiNamer {

        String of(String database, int number);
    }
}

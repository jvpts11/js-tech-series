/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.database.RowEdit;
import dev.jstech.computers.diagram.DataModel;
import dev.jstech.computers.diagram.DataModel.Column;
import dev.jstech.computers.diagram.DataModel.Table;
import dev.jstech.computers.operation.payload.IsmsSchemaPayload;
import dev.jstech.computers.program.iql.query.IqlType;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/** The pages of the YourIQL Workbench that look after the server: how it stands, who is on it, and its data's ways. */
final class YourIqlAdminPage {

    private final YourIqlWorkbenchApp app;
    private final Kind kind;
    private final DbGrid grid = new DbGrid();
    private final DbGrid second = new DbGrid();
    private DbSheet.Answer sessions;
    private DbSheet.Answer networks;
    private boolean asked;
    private String chosen = "";
    /** The table being read for an export, counted from 0, or -1 while none is. */
    private int reading = -1;
    private int scroll;
    private static final DbGrid.Face FACE = new DbGrid.Face(13, 13, false, true, false);
    private static final int BARS = 24;
    private static final String ENGINE = "youriql";

    /** The pages there are, by the name each has at the left. */
    enum Kind {
        STATUS(YourIqlTexts.STATUS),
        USERS(YourIqlTexts.USERS),
        VARIABLES(YourIqlTexts.VARIABLES),
        EXPORT(YourIqlTexts.EXPORT),
        IMPORT(YourIqlTexts.IMPORT),
        DASHBOARD(YourIqlTexts.DASHBOARD),
        SLOW(YourIqlTexts.SLOW);

        private final TextKey title;

        Kind(final TextKey title) {
            this.title = title;
        }

        TextKey title() {
            return this.title;
        }
    }

    YourIqlAdminPage(final YourIqlWorkbenchApp app, final Kind kind) {
        this.app = app;
        this.kind = kind;
    }

    Kind kind() {
        return this.kind;
    }

    void draw(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w, final int h) {
        pen.fill(x, y, w, h, c.page());
        final IsmsSchemaPayload schema = this.app.session().schema();
        pen.title(PagePen.say(this.kind.title), x + 10, y + 9, c.accent());
        if (schema == null || !connected(schema)) {
            pen.wrap(PagePen.say(YourIqlTexts.NOT_CONNECTED), x + 10, y + 26, w - 20, c.dim());
            return;
        }
        this.ask();
        final int top = y + 24;
        final int room = h - 24;
        switch (this.kind) {
            case STATUS -> this.status(pen, c, schema, x + 10, top, w - 20, room);
            case USERS -> this.users(pen, c, x, top, w, room);
            case VARIABLES -> this.grid.draw(pen, c, FACE, this.variables(schema), all(this.variables(schema)), x, top,
                    w, room);
            case EXPORT -> this.export(pen, c, schema, x + 10, top, w - 20, room);
            case IMPORT -> this.bringIn(pen, c, x + 10, top, w - 20);
            case DASHBOARD -> this.dashboard(pen, c, schema, x + 10, top, w - 20, room);
            case SLOW -> this.slow(pen, c, x, top, w, room);
        }
    }

    private static List<Integer> all(final DbSheet.Answer answer) {
        return DbGrid.found(answer, "");
    }

    private void ask() {
        if (this.asked || OffscreenDesktop.drawingFace()) {
            return;
        }
        this.asked = true;
        this.app.session().aside("QUERY * FROM master.sessions", reply -> this.sessions = reply.answer());
        this.app.session().aside("QUERY * FROM master.networks", reply -> this.networks = reply.answer());
    }

    // how it stands

    /** Whether the network runs YourIQL, the only engine this program looks after. */
    static boolean connected(final IsmsSchemaPayload schema) {
        return schema.engine().running().startsWith(ProgramClient.nameOf(ENGINE));
    }

    private void status(final PagePen pen, final DbLook.Colours c, final IsmsSchemaPayload schema, final int x,
                        final int y, final int w, final int h) {
        pen.fill(x, y + 2, 6, 6, c.good());
        pen.strong(schema.engine().running(), x + 11, y + 1, c.ink());
        pen.small(pen.cut(PagePen.say(YourIqlTexts.RUNNING_FOR.with(schema.network())), w - 11), x + 11, y + 12,
                c.dim());
        this.tiles(pen, c, schema, x, y + 26, w);
        pen.strong(PagePen.say(YourIqlTexts.SCHEMAS), x, y + 66, c.ink());
        pen.fill(x, y + 76, w, 1, c.line());
        int at = y + 80;
        final long most = Math.max(1L, schema.databases().stream().mapToLong(IsmsSchemaPayload.Db::sizeMb).max()
                .orElse(1L));
        for (final IsmsSchemaPayload.Db one : schema.databases()) {
            if (at + 12 > y + h) {
                break;
            }
            pen.small(pen.cut(one.name(), 84), x, at + 2, c.ink());
            final int room = w - 150;
            pen.fill(x + 90, at + 3, Math.max(0, room), 5, c.strip());
            pen.fill(x + 90, at + 3, (int) Math.max(1L, room * one.sizeMb() / most), 5, c.accent());
            pen.smallTo(PagePen.say(YourIqlTexts.SIZE_MB.with(one.sizeMb())), x + w, at + 2, c.dim());
            at += 12;
        }
    }

    private void tiles(final PagePen pen, final DbLook.Colours c, final IsmsSchemaPayload schema, final int x,
                       final int y, final int w) {
        final int[] values = {schema.databases().size(), schema.databases().stream().mapToInt(one -> one.tables()
                .size()).sum(), rows(schema), this.sessions == null ? 0 : this.sessions.rows().size(),
            schema.jobs().size()};
        final TextKey[] names = {YourIqlTexts.TILE_DATABASES, YourIqlTexts.TILE_TABLES, YourIqlTexts.TILE_ROWS,
            YourIqlTexts.TILE_SESSIONS, YourIqlTexts.TILE_JOBS};
        final int wide = (w - (values.length - 1) * 5) / values.length;
        for (int i = 0; i < values.length; i++) {
            final int at = x + i * (wide + 5);
            pen.fill(at, y, wide, 32, c.strip());
            pen.fill(at, y, wide, 2, i % 2 == 0 ? c.accent() : c.folder());
            pen.title(Integer.toString(values[i]), at + 6, y + 8, c.ink());
            DbGrid.Tiny.draw(pen, pen.cut(PagePen.say(names[i]), Math.round((wide - 10) * 1.25F)), at + 6, y + 22,
                    c.dim());
        }
    }

    private static int rows(final IsmsSchemaPayload schema) {
        return schema.databases().stream().flatMap(one -> one.tables().stream())
                .mapToInt(IsmsSchemaPayload.DbTable::rows).sum();
    }

    private void users(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w, final int h) {
        final int half = (h - 28) / 2;
        pen.small(PagePen.say(YourIqlTexts.WHO_IS_ON), x + 10, y + 2, c.dim());
        if (this.sessions != null) {
            this.grid.draw(pen, c, FACE, this.sessions, all(this.sessions), x, y + 12, w, half);
        }
        pen.small(PagePen.say(YourIqlTexts.OTHER_NETWORKS), x + 10, y + 16 + half, c.dim());
        if (this.networks != null) {
            this.second.draw(pen, c, FACE, this.networks, all(this.networks), x, y + 26 + half, w, half);
        }
    }

    /* What the server is and holds, a name and a value a row. */
    private DbSheet.Answer variables(final IsmsSchemaPayload schema) {
        final List<List<String>> out = new ArrayList<>();
        out.add(List.of("version", schema.engine().running()));
        out.add(List.of("network", GameText.resolve(schema.network())));
        out.add(List.of("databases", Integer.toString(schema.databases().size())));
        out.add(List.of("tables", Long.toString(schema.databases().stream().mapToLong(one -> one.tables().size())
                .sum())));
        out.add(List.of("rows", Integer.toString(rows(schema))));
        out.add(List.of("views", Integer.toString(schema.views().size())));
        out.add(List.of("procedures", Integer.toString(schema.procedures().size())));
        out.add(List.of("jobs", Integer.toString(schema.jobs().size())));
        out.add(List.of("servers", Integer.toString(schema.servers().size())));
        out.add(List.of("sessions", Integer.toString(this.sessions == null ? 0 : this.sessions.rows().size())));
        out.add(List.of("statements_here", Integer.toString(this.app.session().log().size())));
        return new DbSheet.Answer(List.of(PagePen.say(YourIqlTexts.VARIABLE), PagePen.say(YourIqlTexts.VALUE)), out,
                0L);
    }

    // its data, out and in

    private void export(final PagePen pen, final DbLook.Colours c, final IsmsSchemaPayload schema, final int x,
                        final int y, final int w, final int h) {
        int at = pen.wrap(PagePen.say(YourIqlTexts.EXPORT_LINE), x, y, w, c.dim()) + 6;
        for (final IsmsSchemaPayload.Db one : schema.databases()) {
            if (at + 13 > y + h - 24) {
                break;
            }
            final boolean on = one.name().equals(this.chosen);
            if (on || pen.over(x, at, w, 13)) {
                pen.fill(x, at, w, 13, on ? c.pick() : c.strip());
            }
            pen.glyph(DbTree.sign(DbTree.Kind.DATABASE), x + 5, at + 4, c.database());
            pen.small(one.name(), x + 16, at + 4, on ? c.onPick() : c.ink());
            pen.smallTo(PagePen.say(YourIqlTexts.MODEL_TABLES.with(one.tables().size())), x + w - 6, at + 4, c.dim());
            pen.spot("export." + one.name(), x, at, w, 13, () -> this.chosen = one.name());
            at += 13;
        }
        final IsmsSchemaPayload.Db database = database(schema, this.chosen);
        if (this.reading >= 0 && database != null) {
            pen.small(PagePen.say(YourIqlTexts.EXPORTING.with(this.chosen, this.reading + 1, database.tables().size())),
                    x, at + 8, c.dim());
        } else if (database != null) {
            YourIqlModelPage.button(pen, c, "export.go", PagePen.say(YourIqlTexts.EXPORT_IT), true, x, at + 6, 80,
                    () -> this.read(database, model(schema, database.name()), 0));
        }
    }

    @Nullable
    private static IsmsSchemaPayload.Db database(final IsmsSchemaPayload schema, final String name) {
        return schema.databases().stream().filter(one -> one.name().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    /** A schema of the server as a model has it, or null for one the server has not. */
    @Nullable
    static DataModel model(final IsmsSchemaPayload schema, final String name) {
        final IsmsSchemaPayload.Db database = database(schema, name);
        if (database == null) {
            return null;
        }
        final DataModel out = new DataModel(database.name());
        for (final IsmsSchemaPayload.DbTable table : database.tables()) {
            final int[] at = out.free();
            final Table made = out.add(new Table(table.name(), at[0], at[1], out.tables().size()));
            for (int i = 0; i < table.columns().size(); i++) {
                final boolean key = table.is(i, IsmsSchemaPayload.DbTable.KEY)
                        || table.items() && i == 0;
                made.columns().add(new Column(table.columns().get(i), IqlType.named(i < table.types().size()
                        ? table.types().get(i) : "TEXT").orElse(IqlType.TEXT), key, key
                        || table.is(i, IsmsSchemaPayload.DbTable.NOT_NULL), table.is(i,
                        IsmsSchemaPayload.DbTable.UNIQUE), table.defaultOf(i), table.referenceOf(i)));
            }
        }
        return out;
    }

    /* Reads the tables' rows one after another, then has the whole written; a table of items goes without its items. */
    private void read(final IsmsSchemaPayload.Db database, final DataModel made, final int from) {
        this.reading = from;
        if (from >= database.tables().size()) {
            this.reading = -1;
            this.app.files().saveAs(YourIqlTexts.EXPORT, YourIqlTexts.EXPORT, DbSheet.EXTENSION, database.name() + "."
                    + DbSheet.EXTENSION, String.join("\n\n", made.statements(null)) + "\n", path -> { });
            return;
        }
        final IsmsSchemaPayload.DbTable table = database.tables().get(from);
        if (table.items() || table.rows() == 0) {
            this.read(database, made, from + 1);
            return;
        }
        this.app.session().aside("QUERY * FROM " + database.name() + "." + table.name(), reply -> {
            for (final List<String> row : reply.answer().rows()) {
                final List<String> values = new ArrayList<>();
                for (int i = 0; i < row.size(); i++) {
                    final String type = i < table.types().size() ? table.types().get(i) : "TEXT";
                    values.add(RowEdit.literal(type, YourIqlQueryPage.asId(type, row.get(i))));
                }
                made.table(table.name()).rows().add(String.join(", ", values));
            }
            this.read(database, made, from + 1);
        });
    }

    private void bringIn(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w) {
        final int at = pen.wrap(PagePen.say(YourIqlTexts.IMPORT_LINE), x, y, w, c.dim()) + 6;
        YourIqlModelPage.button(pen, c, "import.go", PagePen.say(YourIqlTexts.PICK_FILE), true, x, at, 110,
                this.app::importScript);
    }

    // how fast it is

    private void dashboard(final PagePen pen, final DbLook.Colours c, final IsmsSchemaPayload schema, final int x,
                           final int y, final int w, final int h) {
        this.tiles(pen, c, schema, x, y, w);
        pen.strong(PagePen.say(YourIqlTexts.LAST_TIMES), x, y + 42, c.ink());
        final List<DbSheet.Done> log = this.app.session().log();
        final int foot = y + h - 14;
        final int tall = foot - y - 58;
        pen.fill(x, foot, w, 1, c.line());
        if (log.isEmpty()) {
            pen.small(PagePen.say(YourIqlTexts.NOTHING_RAN), x, y + 56, c.dim());
            return;
        }
        final List<DbSheet.Done> last = log.subList(0, Math.min(BARS, log.size())).reversed();
        final long most = Math.max(1L, last.stream().mapToLong(DbSheet.Done::millis).max().orElse(1L));
        final int wide = w / BARS;
        for (int i = 0; i < last.size(); i++) {
            final DbSheet.Done one = last.get(i);
            final int height = (int) Math.max(1L, tall * one.millis() / most);
            pen.fill(x + i * wide, foot - height, Math.max(1, wide - 2), height, one.ok() ? c.accent() : c.bad());
            if (pen.over(x + i * wide, y + 54, wide, tall + 4)) {
                this.app.hint(PagePen.say(YourIqlTexts.MILLIS.with(one.millis())) + "  " + one.statement());
            }
        }
        pen.smallTo(PagePen.say(YourIqlTexts.MILLIS.with(most)), x + w, y + 46, c.dim());
    }

    private void slow(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w, final int h) {
        final List<DbSheet.Done> all = this.app.session().log().stream().sorted(Comparator.comparingLong(
                DbSheet.Done::millis).reversed()).toList();
        if (all.isEmpty()) {
            pen.small(PagePen.say(YourIqlTexts.NOTHING_RAN), x + 10, y + 4, c.dim());
        }
        final int seen = Math.max(1, h / 13);
        this.scroll = Math.max(0, Math.min(this.scroll, all.size() - seen));
        for (int i = this.scroll; i < all.size() && i - this.scroll < seen; i++) {
            final DbSheet.Done one = all.get(i);
            final int at = y + (i - this.scroll) * 13;
            if (pen.over(x, at, w, 13)) {
                pen.fill(x, at, w, 13, c.strip());
            }
            final String took = PagePen.say(YourIqlTexts.MILLIS.with(one.millis()));
            pen.smallTo(took, x + 50, at + 4, c.accent());
            pen.small(pen.cut(one.statement(), w - 66), x + 58, at + 4, one.ok() ? c.ink() : c.bad());
            pen.spot("slow." + i, x, at, w, 13, () -> this.app.newQuery(one.statement() + ";"));
        }
        pen.scrolled(x + w - 4, y + 1, h - 2, this.scroll, all.size(), seen, to -> this.scroll = to);
    }

    void scrolled(final double delta, final boolean sideways) {
        this.grid.scroll(delta, sideways);
        this.scroll -= (int) Math.signum(delta);
    }

    /** What a tab says of it. */
    String title() {
        return PagePen.say(this.kind.title);
    }

    String id() {
        return this.kind.name().toLowerCase(Locale.ROOT);
    }
}

/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.diagram.DataModel;
import dev.jstech.computers.diagram.DataModel.Column;
import dev.jstech.computers.diagram.DataModel.Table;
import dev.jstech.computers.operation.payload.IsmsSchemaPayload;
import dev.jstech.computers.program.iql.query.IqlType;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * A model of the YourIQL Workbench: a database's tables drawn with what each references, moved and changed by hand,
 * sent to the server or read from it.
 */
final class YourIqlModelPage {

    private final YourIqlWorkbenchApp app;
    private DataModel model;
    /** The file it was opened from or saved to; empty until it has one. */
    private String path = "";
    private boolean dirty;
    private Tool tool = Tool.POINT;
    private Below below = Below.COLUMNS;
    private boolean keysOnly;
    private String picked = "";
    private int pickedColumn = -1;
    /* Whether the column just added is about to have its name typed. */
    private boolean naming;
    /** The table whose name is being typed, or empty. */
    private String renaming = "";
    /** The column a relation being drawn begins at, as {@code table(column)}, or empty. */
    private String from = "";
    private int across;
    private int down;
    private int scroll;
    private Drag drag = Drag.NOTHING;
    private double dragX;
    private double dragY;
    private int[] board = {0, 0, 1, 1};
    private int[] map = {0, 0, 1, 1};
    private double mapScale = 1.0;
    private String told = "";
    private static final int TOOLS_W = 21;
    private static final int SIDE_W = 96;
    private static final int BELOW_H = 60;
    private static final int BOX_W = 104;
    private static final int HEAD_H = 13;
    private static final int ROW_H = 11;
    private static final int FOOT_H = 11;
    private static final int GRID = 10;
    private static final String[] POINT = {"X....", "XX...", "XXX..", "XXXX.", "XXX..", "X....."};
    private static final String[] RELATION = {"XXXXX", "X....", "X.XXX", "X.X..", "..X.."};
    private static final String[] DIAMOND = {"..X..", ".X.X.", "X...X", ".X.X.", "..X.."};
    private static final String[] FULL = {"..X..", ".XXX.", "XXXXX", ".XXX.", "..X.."};

    private enum Drag {
        NOTHING,
        TABLE,
        BOARD,
        MAP
    }

    /** The tools down the left. */
    enum Tool {
        POINT(YourIqlTexts.TOOL_POINT),
        TABLE(YourIqlTexts.TOOL_TABLE),
        KEYS(YourIqlTexts.TOOL_KEYS),
        ERASE(YourIqlTexts.TOOL_ERASE),
        RELATION(YourIqlTexts.TOOL_RELATION),
        KEY(YourIqlTexts.TOOL_KEY);

        private final TextKey tells;

        Tool(final TextKey tells) {
            this.tells = tells;
        }
    }

    /** What of the picked table is under the drawing. */
    private enum Below {
        COLUMNS(YourIqlTexts.COLUMNS),
        INDEXES(YourIqlTexts.INDEXES),
        FOREIGN_KEYS(YourIqlTexts.FOREIGN_KEYS),
        TRIGGERS(YourIqlTexts.TRIGGERS),
        INSERTS(YourIqlTexts.INSERTS);

        private final TextKey title;

        Below(final TextKey title) {
            this.title = title;
        }
    }

    YourIqlModelPage(final YourIqlWorkbenchApp app, final DataModel model, final String path) {
        this.app = app;
        this.model = model;
        this.path = path;
        if (!model.tables().isEmpty()) {
            this.picked = model.tables().getFirst().name();
        }
    }

    DataModel model() {
        return this.model;
    }

    String path() {
        return this.path;
    }

    void path(final String now) {
        this.path = now;
        this.dirty = false;
    }

    /** Shows the model as somebody else at the machine has it now, {@code words}, saved or opened at {@code at}. */
    void follow(final String at, final String words) {
        this.path = at;
        if (!words.equals(this.model.write())) {
            final DataModel theirs = DataModel.read(words);
            this.model = theirs == null ? this.model : theirs;
        }
    }

    boolean dirty() {
        return this.dirty;
    }

    String title() {
        final String name = this.path.isEmpty() ? this.model.database() + "." + YourIqlWorkbenchApp.MODEL
                : this.path.substring(Math.max(this.path.lastIndexOf('/'), this.path.lastIndexOf('\\')) + 1);
        return this.dirty && !this.path.isEmpty() ? name + " *" : name;
    }

    private void changed() {
        this.dirty = true;
        this.told = "";
    }

    @Nullable
    private Table pickedTable() {
        return this.model.table(this.picked);
    }

    // drawing

    void draw(final PagePen pen, final UiContext ctx, final DbLook.Colours c, final int x, final int y, final int w,
              final int h) {
        final int side = w - TOOLS_W - SIDE_W >= 180 ? SIDE_W : 0;
        final int below = h >= 170 ? Math.max(BELOW_H, h / 4) : 0;
        this.tools(pen, c, x, y, h);
        final int bx = x + TOOLS_W;
        final int bw = w - TOOLS_W - side;
        this.board(pen, c, bx, y, bw, h - below);
        if (below > 0) {
            this.below(pen, ctx, c, bx, y + h - below, bw, below);
        }
        if (side > 0) {
            this.side(pen, c, x + w - side, y, side, h);
        }
    }

    private void tools(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int h) {
        pen.fill(x, y, TOOLS_W, h, c.side());
        pen.fill(x + TOOLS_W - 1, y, 1, h, c.line());
        int at = y + 6;
        for (final Tool one : Tool.values()) {
            final boolean on = one == Tool.KEYS ? this.keysOnly : one == this.tool;
            if (on || pen.over(x + 2, at, 16, 16)) {
                pen.fill(x + 2, at, 16, 16, on ? c.pick() : PagePen.mix(c.side(), c.pick(), 0.5));
            }
            final String[] sign = switch (one) {
                case POINT -> POINT;
                case TABLE -> DbTree.sign(DbTree.Kind.TABLE);
                case KEYS -> DbTree.sign(DbTree.Kind.VIEW);
                case ERASE -> KnotPaint.CLOSE;
                case RELATION -> RELATION;
                case KEY -> DbTree.sign(DbTree.Kind.KEY);
            };
            pen.glyph(sign, x + 10 - sign[0].length() / 2, at + 8 - sign.length / 2, c.ink());
            if (pen.over(x + 2, at, 16, 16)) {
                this.app.hint(PagePen.say(one.tells));
            }
            pen.spot("tool." + one.name().toLowerCase(Locale.ROOT), x + 2, at, 16, 16, () -> {
                if (one == Tool.KEYS) {
                    this.keysOnly = !this.keysOnly;
                } else {
                    this.tool = one;
                    this.from = "";
                }
            });
            at += 20;
        }
    }

    private int tall(final Table table) {
        return HEAD_H + 2 + this.shown(table).size() * ROW_H + 4 + FOOT_H;
    }

    /* The columns a box shows, by their places: all of them, or the keys and what references others. */
    private List<Integer> shown(final Table table) {
        final List<Integer> out = new ArrayList<>();
        for (int i = 0; i < table.columns().size(); i++) {
            if (!this.keysOnly || table.columns().get(i).key() || !table.columns().get(i).references().isEmpty()) {
                out.add(i);
            }
        }
        return out;
    }

    private void board(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w,
                       final int h) {
        this.board = new int[] {x, y, w, h};
        pen.fill(x, y, w, h, PagePen.mix(c.page(), c.side(), 0.4));
        final int[] size = this.size();
        this.across = Math.max(0, Math.min(this.across, Math.max(0, size[0] + 40 - w)));
        this.down = Math.max(0, Math.min(this.down, Math.max(0, size[1] + 40 - h)));
        Draw.pushScissor(pen.graphics(), x, y, x + w, y + h);
        final int lines = PagePen.mix(c.page(), c.line(), 0.45);
        for (int i = x - this.across % GRID; i < x + w; i += GRID) {
            pen.fill(i, y, 1, h, lines);
        }
        for (int j = y - this.down % GRID; j < y + h; j += GRID) {
            pen.fill(x, j, w, 1, lines);
        }
        // A press on the drawing itself, under every box: a new table, or the drawing taken by the hand.
        pen.spot("board", x, y, w, h, () -> this.pressBoard(pen.pointerX() - x + this.across,
                pen.pointerY() - y + this.down));
        final int left = x - this.across;
        final int top = y - this.down;
        for (final Table table : this.model.tables()) {
            for (int i = 0; i < table.columns().size(); i++) {
                this.relation(pen, c, table, i, left, top);
            }
        }
        for (final Table table : this.model.tables()) {
            this.box(pen, c, table, left + table.x(), top + table.y());
        }
        Draw.popScissor(pen.graphics());
        if (!this.told.isEmpty()) {
            pen.fill(x, y + h - 14, w, 14, c.note());
            pen.fill(x, y + h - 15, w, 1, c.noteLine());
            pen.small(pen.cut(this.told, w - 12), x + 6, y + h - 10, c.noteInk());
        }
    }

    private int[] size() {
        int w = 0;
        int h = 0;
        for (final Table table : this.model.tables()) {
            w = Math.max(w, table.x() + BOX_W);
            h = Math.max(h, table.y() + this.tall(table));
        }
        return new int[] {w, h};
    }

    static int hue(final DbLook.Colours c, final int hue) {
        return switch (Math.floorMod(hue, 4)) {
            case 1 -> PagePen.mix(c.warn(), c.ink(), 0.12);
            case 2 -> PagePen.mix(c.good(), c.ink(), 0.15);
            case 3 -> PagePen.mix(c.bad(), c.view(), 0.45);
            default -> c.pull();
        };
    }

    /* A reference, from the side of its column to the side of the key: one at the key, many at the column. */
    private void relation(final PagePen pen, final DbLook.Colours c, final Table table, final int index,
                          final int left, final int top) {
        final Column column = table.columns().get(index);
        final Table to = column.to().isEmpty() ? null : this.model.table(column.to());
        if (to == null || to == table) {
            return;
        }
        final int fromY = top + table.y() + this.rowY(table, index);
        final int toY = top + to.y() + this.rowY(to, Math.max(0, indexOf(to, column.toColumn())));
        final boolean rightward = table.x() >= to.x() + BOX_W;
        final boolean leftward = to.x() >= table.x() + BOX_W;
        final int many = rightward ? left + table.x() : left + table.x() + BOX_W;
        final int one = leftward ? left + to.x() : left + to.x() + BOX_W;
        final int side = rightward ? -1 : 1;
        final int bend = rightward || leftward ? (many + one) / 2 : Math.max(many, one) + 18;
        final int colour = c.link();
        pen.fill(Math.min(many, bend), fromY, Math.abs(bend - many) + 1, 1, colour);
        pen.fill(bend, Math.min(fromY, toY), 1, Math.abs(toY - fromY) + 1, colour);
        pen.fill(Math.min(one, bend), toY, Math.abs(bend - one) + 1, 1, colour);
        for (int i = 0; i <= 6; i++) {
            final int spread = 4 - i * 4 / 6;
            pen.fill(many + side * i, fromY - spread, 1, 1, colour);
            pen.fill(many + side * i, fromY + spread, 1, 1, colour);
        }
        pen.fill(one + (leftward ? -5 : 4), toY - 4, 1, 9, colour);
    }

    private static int indexOf(final Table table, final String column) {
        for (int i = 0; i < table.columns().size(); i++) {
            if (table.columns().get(i).name().equalsIgnoreCase(column)) {
                return i;
            }
        }
        return -1;
    }

    private int rowY(final Table table, final int index) {
        final int at = this.shown(table).indexOf(index);
        return at < 0 ? HEAD_H / 2 : HEAD_H + 2 + at * ROW_H + ROW_H / 2;
    }

    private void box(final PagePen pen, final DbLook.Colours c, final Table table, final int x, final int y) {
        final int tall = this.tall(table);
        final int hue = hue(c, table.hue());
        final boolean chosen = table.name().equalsIgnoreCase(this.picked);
        pen.fill(x + 2, y + 2, BOX_W, tall, PagePen.mix(c.page(), c.ink(), 0.18));
        pen.fill(x, y, BOX_W, tall, c.page());
        pen.fill(x, y, BOX_W, HEAD_H, hue);
        pen.outline(x, y, BOX_W, tall, chosen ? c.ink() : hue);
        pen.glyph(DbTree.sign(DbTree.Kind.TABLE), x + 5, y + 4, c.onAccent());
        pen.strong(pen.cut(table.name(), BOX_W - 24), x + 16, y + 4, c.onAccent());
        pen.spot("table." + table.name(), x, y, BOX_W, tall, () -> this.pressTable(table), () -> this.app.drop(
                this.tableItems(table), pen.pointerX(), pen.pointerY()));
        final List<Integer> shown = this.shown(table);
        for (int i = 0; i < shown.size(); i++) {
            final int index = shown.get(i);
            final Column column = table.columns().get(index);
            final int ry = y + HEAD_H + 2 + i * ROW_H;
            final boolean lit = chosen && index == this.pickedColumn
                    || this.from.equalsIgnoreCase(table.name() + "(" + column.name() + ")");
            if (lit || pen.over(x + 1, ry, BOX_W - 2, ROW_H)) {
                pen.fill(x + 1, ry, BOX_W - 2, ROW_H, lit ? c.pick() : c.strip());
            }
            pen.glyph(column.key() ? DbTree.sign(DbTree.Kind.KEY) : column.references().isEmpty() ? DIAMOND : FULL,
                    x + 4, ry + (column.key() ? 4 : 3), column.key() ? c.folder() : column.references().isEmpty()
                    ? c.pull() : c.bad());
            final String type = PagePen.say(type(column.type()));
            pen.small(pen.cut(column.name(), BOX_W - 22 - DbGrid.Tiny.width(pen, type)), x + 14, ry + 3, c.ink());
            DbGrid.Tiny.draw(pen, type, x + BOX_W - 5 - DbGrid.Tiny.width(pen, type), ry + 3, c.dim());
            pen.spot("column." + table.name() + "." + column.name(), x + 1, ry, BOX_W - 2, ROW_H,
                    () -> this.pressColumn(table, index));
        }
        final int foot = y + tall - FOOT_H;
        pen.fill(x + 1, foot, BOX_W - 2, FOOT_H - 1, c.strip());
        DbGrid.Tiny.draw(pen, PagePen.say(YourIqlTexts.INDEXES), x + 5, foot + 3, c.dim());
        pen.glyph(DbTree.CLOSED, x + BOX_W - 9, foot + 3, c.dim());
        pen.spot("indexes." + table.name(), x + 1, foot, BOX_W - 2, FOOT_H, () -> {
            this.picked = table.name();
            this.below = Below.INDEXES;
        });
    }

    static TextKey type(final IqlType type) {
        return switch (type) {
            case INT -> YourIqlTexts.TYPE_NUMBER;
            case REAL -> YourIqlTexts.TYPE_REAL;
            case BOOL -> YourIqlTexts.TYPE_BOOL;
            case TIME -> YourIqlTexts.TYPE_TIME;
            case ITEM -> YourIqlTexts.TYPE_ITEM;
            case TEXT -> YourIqlTexts.TYPE_TEXT;
            default -> YourIqlTexts.TYPE_FILE;
        };
    }

    // what the tools do

    private void pressBoard(final int atX, final int atY) {
        if (this.tool == Tool.TABLE) {
            final Table made = this.model.add(new Table(this.model.freeName(), atX / GRID * GRID, atY / GRID * GRID,
                    this.model.tables().size())).with(new Column("id", IqlType.INT).keyed(true));
            this.picked = made.name();
            this.pickedColumn = -1;
            this.tool = Tool.POINT;
            // One put at the edge is brought whole into sight.
            this.across = Math.max(this.across, made.x() + BOX_W + GRID - this.board[2]);
            this.down = Math.max(this.down, made.y() + this.tall(made) + GRID - this.board[3]);
            this.changed();
        } else {
            this.drag = Drag.BOARD;
            this.picked = "";
            this.pickedColumn = -1;
        }
    }

    private void pressTable(final Table table) {
        this.picked = table.name();
        this.pickedColumn = -1;
        if (this.tool == Tool.ERASE) {
            this.model.remove(table);
            this.picked = "";
            this.changed();
        } else if (this.tool == Tool.POINT || this.tool == Tool.TABLE) {
            this.drag = Drag.TABLE;
        }
    }

    private void pressColumn(final Table table, final int index) {
        final Column column = table.columns().get(index);
        switch (this.tool) {
            case ERASE -> this.pressTable(table);
            case KEY -> {
                table.columns().set(index, column.keyed(!column.key()));
                this.changed();
            }
            case RELATION -> this.relate(table, index);
            default -> {
                this.pressTable(table);
                this.pickedColumn = index;
                this.below = Below.COLUMNS;
            }
        }
    }

    /* The first press says which column, the second the key it takes its values from. */
    private void relate(final Table table, final int index) {
        final Column column = table.columns().get(index);
        if (this.from.isEmpty()) {
            this.from = table.name() + "(" + column.name() + ")";
            return;
        }
        final Column begun = new Column("", IqlType.TEXT).from(this.from);
        final Table source = this.model.table(begun.to());
        final int at = source == null ? -1 : indexOf(source, begun.toColumn());
        this.from = "";
        if (at < 0 || source == table && at == index) {
            return;
        }
        final Column was = source.columns().get(at);
        // A key another column takes its values from is of the same type, and no two rows share it.
        source.columns().set(at, was.typed(column.type()).from(table.name() + "(" + column.name() + ")"));
        if (!column.key()) {
            table.columns().set(index, column.alone(true));
        }
        this.tool = Tool.POINT;
        this.changed();
    }

    private List<ContextMenu.Item> tableItems(final Table table) {
        final List<ContextMenu.Item> out = new ArrayList<>();
        out.add(new ContextMenu.Item(PagePen.say(YourIqlTexts.ADD_COLUMN), true, () -> this.addColumn(table)));
        out.add(new ContextMenu.Item(PagePen.say(YourIqlTexts.TOOL_ERASE), true, () -> {
            this.model.remove(table);
            this.changed();
        }));
        return out;
    }

    private void addColumn(final Table table) {
        int n = table.columns().size() + 1;
        while (table.column(PagePen.say(YourIqlTexts.NEW_COLUMN.with(n))) != null) {
            n++;
        }
        table.columns().add(new Column(PagePen.say(YourIqlTexts.NEW_COLUMN.with(n)).replaceAll("[^A-Za-z0-9_]", "_"),
                IqlType.TEXT));
        this.picked = table.name();
        this.pickedColumn = table.columns().size() - 1;
        this.below = Below.COLUMNS;
        // Brought into sight at the end of the list, with its name ready to be typed over.
        this.scroll = table.columns().size();
        this.naming = true;
        this.changed();
    }

    // under the drawing

    private void below(final PagePen pen, final UiContext ctx, final DbLook.Colours c, final int x, final int y,
                       final int w, final int h) {
        pen.fill(x, y, w, h, c.page());
        pen.fill(x, y, w, 1, c.line());
        pen.fill(x, y + 1, w, 12, c.strip());
        final Table table = this.pickedTable();
        if (table == null) {
            // Nothing picked: what the whole model is of, which is the schema it goes to on the server.
            final String schema = PagePen.say(YourIqlTexts.RENAME_DATABASE);
            pen.small(schema, x + 6, y + 19, c.dim());
            this.app.field(pen, ctx, "model.schema", this.model.database(), x + 12 + pen.smallW(schema), y + 16, 110,
                    typed -> {
                        if (!clean(typed).isEmpty()) {
                            this.model.database(clean(typed));
                            this.changed();
                        }
                    });
            pen.wrap(PagePen.say(YourIqlTexts.PICK_A_TABLE), x + 6, y + 34, w - 12, c.dim());
            return;
        }
        final int named = Math.max(46, pen.strongW(pen.cut(table.name(), 80)) + 10);
        if (this.renaming.equals(table.name())) {
            this.app.field(pen, ctx, "table.name", table.name(), x + 3, y + 1, named, typed -> this.renameTable(table,
                    typed));
        } else {
            pen.strong(pen.cut(table.name(), 80), x + 6, y + 4, c.ink());
            pen.spot("table.rename", x + 3, y, named - 4, 13, () -> this.renaming = table.name());
        }
        int at = x + 6 + named;
        for (final Below one : Below.values()) {
            final String title = PagePen.say(one.title);
            pen.small(title, at, y + 4, one == this.below ? c.accent() : c.dim());
            pen.spot("below." + one.name().toLowerCase(Locale.ROOT), at - 3, y, pen.smallW(title) + 6, 13, () -> {
                this.below = one;
                this.scroll = 0;
            });
            at += pen.smallW(title) + 9;
        }
        final int top = y + 13;
        final int room = h - 13;
        switch (this.below) {
            case COLUMNS -> this.columns(pen, ctx, c, table, x, top, w, room);
            case INDEXES -> this.listed(pen, c, this.onServer(table, true), x, top, w, room);
            case TRIGGERS -> this.listed(pen, c, this.onServer(table, false), x, top, w, room);
            case FOREIGN_KEYS -> this.references(pen, c, table, x, top, w, room);
            case INSERTS -> this.inserts(pen, ctx, c, table, x, top, w, room);
        }
    }

    private void columns(final PagePen pen, final UiContext ctx, final DbLook.Colours c, final Table table, final int x,
                         final int y, final int w, final int h) {
        final int[] at = {x + 6, x + 6 + w * 19 / 100, x + 6 + w * 35 / 100, x + 6 + w * 51 / 100, x + 6 + w * 62 / 100};
        final TextKey[] heads = {YourIqlTexts.COLUMN, YourIqlTexts.TYPE, YourIqlTexts.KEY, YourIqlTexts.NULL,
            YourIqlTexts.DEFAULT};
        for (int i = 0; i < heads.length; i++) {
            DbGrid.Tiny.draw(pen, PagePen.say(heads[i]), at[i], y + 3, c.dim());
        }
        final String add = PagePen.say(YourIqlTexts.ADD_COLUMN);
        pen.smallTo(add, x + w - 8, y + 2, c.accent());
        pen.spot("add.column", x + w - 12 - pen.smallW(add), y, pen.smallW(add) + 8, 11, () -> this.addColumn(table));
        final int seen = Math.max(1, (h - 11) / 12);
        this.scroll = Math.max(0, Math.min(this.scroll, table.columns().size() - seen));
        for (int i = this.scroll; i < table.columns().size() && i - this.scroll < seen; i++) {
            this.columnRow(pen, ctx, c, table, i, at, x, y + 11 + (i - this.scroll) * 12, w);
        }
        pen.scrolled(x + w - 4, y + 11, h - 12, this.scroll, table.columns().size(), seen, to -> this.scroll = to);
    }

    private void columnRow(final PagePen pen, final UiContext ctx, final DbLook.Colours c, final Table table,
                           final int index, final int[] at, final int x, final int y, final int w) {
        final Column column = table.columns().get(index);
        final boolean chosen = index == this.pickedColumn;
        if (chosen || pen.over(x, y, w, 12)) {
            pen.fill(x, y, w, 12, chosen ? PagePen.mix(c.page(), c.pick(), 0.55) : c.strip());
        }
        pen.spot("row." + index, x, y, w, 12, () -> this.pickedColumn = index, () -> this.app.drop(List.of(
                new ContextMenu.Item(PagePen.say(YourIqlTexts.DROP_COLUMN), true, () -> {
                    table.columns().remove(index);
                    this.pickedColumn = -1;
                    this.changed();
                })), pen.pointerX(), pen.pointerY()));
        if (chosen) {
            this.app.field(pen, ctx, "column.name", column.name(), at[0] - 3, y, at[1] - at[0] - 4,
                    typed -> this.renameColumn(table, index, typed));
            if (this.naming) {
                this.naming = false;
                this.app.fields().enter("column.name");
            }
            this.app.field(pen, ctx, "column.default", column.fallback(), at[4] - 3, y, Math.min(110,
                    x + w - at[4] - 16), typed -> {
                        table.columns().set(index, table.columns().get(index).or(typed));
                        this.changed();
                    });
        } else {
            pen.small(pen.cut(column.name(), at[1] - at[0] - 6), at[0], y + 3, c.ink());
            pen.small(pen.cut(column.fallback(), x + w - at[4] - 12), at[4], y + 3, c.ink());
        }
        final int[] drop = pen.inWindow(at[1], y + 12);
        pen.small(PagePen.say(type(column.type())), at[1], y + 3, c.ink());
        pen.spot("type." + index, at[1] - 3, y, at[2] - at[1] - 2, 12, () -> {
            this.pickedColumn = index;
            this.app.drop(types().stream().map(type -> ContextMenu.Item.ticked(PagePen.say(type(type)), "",
                    type == column.type(), true, () -> {
                        table.columns().set(index, table.columns().get(index).typed(type));
                        this.changed();
                    })).toList(), drop[0], drop[1]);
        });
        pen.small(pen.cut(column.key() ? PagePen.say(YourIqlTexts.YES) : !column.references().isEmpty() ? column.to()
                : column.unique() ? PagePen.say(YourIqlTexts.UNIQUE) : "", at[3] - at[2] - 6), at[2], y + 3, c.ink());
        pen.spot("key." + index, at[2] - 3, y, at[3] - at[2] - 2, 12, () -> {
            // A column goes from nobody's own to unique, to the key, and back.
            table.columns().set(index, column.key() ? column.keyed(false).needed(false) : column.unique()
                    ? column.alone(false).keyed(true) : column.alone(true));
            this.pickedColumn = index;
            this.changed();
        });
        pen.small(PagePen.say(column.notNull() ? YourIqlTexts.NO : YourIqlTexts.YES), at[3], y + 3, c.ink());
        pen.spot("null." + index, at[3] - 3, y, at[4] - at[3] - 2, 12, () -> {
            table.columns().set(index, column.needed(!column.notNull()));
            this.pickedColumn = index;
            this.changed();
        });
    }

    private static List<IqlType> types() {
        return List.of(IqlType.INT, IqlType.REAL, IqlType.TEXT, IqlType.BOOL, IqlType.TIME, IqlType.ITEM);
    }

    private void renameTable(final Table table, final String typed) {
        final String name = clean(typed);
        this.renaming = "";
        if (!name.isEmpty() && this.model.table(name) == null) {
            this.model.rename(table, name);
            this.picked = name;
            this.changed();
        }
    }

    private void renameColumn(final Table table, final int index, final String typed) {
        final String name = clean(typed);
        if (!name.isEmpty() && table.column(name) == null) {
            this.model.rename(table, index, name);
            this.changed();
        }
    }

    /** What was typed, as a name in IQL can be. */
    static String clean(final String typed) {
        return typed.strip().replaceAll("[^A-Za-z0-9_]+", "_").replaceAll("^[0-9_]+", "");
    }

    /* The names of a table's indexes on the server, or of its triggers. */
    private List<String> onServer(final Table table, final boolean indexes) {
        final IsmsSchemaPayload schema = this.app.session().schema();
        final IsmsSchemaPayload.DbTable there = schema == null ? null : DbScripts.table(schema, this.model.database()
                + "." + table.name());
        return there == null ? List.of() : indexes ? there.indexes() : there.triggers();
    }

    private void listed(final PagePen pen, final DbLook.Colours c, final List<String> names, final int x, final int y,
                        final int w, final int h) {
        if (names.isEmpty()) {
            pen.wrap(PagePen.say(YourIqlTexts.ON_SERVER), x + 6, y + 6, w - 12, c.dim());
        }
        for (int i = 0; i < names.size() && 4 + (i + 1) * 11 <= h; i++) {
            pen.small(names.get(i), x + 6, y + 4 + i * 11, c.ink());
        }
    }

    private void references(final PagePen pen, final DbLook.Colours c, final Table table, final int x, final int y,
                            final int w, final int h) {
        int at = y + 4;
        for (int i = 0; i < table.columns().size(); i++) {
            final Column column = table.columns().get(i);
            if (column.references().isEmpty() || at + 11 > y + h) {
                continue;
            }
            final int index = i;
            pen.small(pen.cut(PagePen.say(YourIqlTexts.REFERENCES.with(column.name(), column.references())), w - 30),
                    x + 6, at, c.ink());
            pen.glyph(KnotPaint.CLOSE, x + w - 14, at + 1, pen.over(x + w - 18, at - 2, 14, 11) ? c.bad() : c.dim());
            pen.spot("unlink." + column.name(), x + w - 18, at - 2, 14, 11, () -> {
                table.columns().set(index, column.from(""));
                this.changed();
            });
            at += 11;
        }
        if (at == y + 4) {
            pen.wrap(PagePen.say(YourIqlTexts.NO_REFERENCES), x + 6, y + 6, w - 12, c.dim());
        }
    }

    private void inserts(final PagePen pen, final UiContext ctx, final DbLook.Colours c, final Table table, final int x,
                         final int y, final int w, final int h) {
        final int seen = Math.max(1, (h - 16) / 11);
        this.scroll = Math.max(0, Math.min(this.scroll, table.rows().size() - seen));
        for (int i = this.scroll; i < table.rows().size() && i - this.scroll < seen; i++) {
            final int at = y + 3 + (i - this.scroll) * 11;
            final int index = i;
            pen.small(pen.cut(table.rows().get(i), w - 30), x + 6, at, c.ink());
            pen.glyph(KnotPaint.CLOSE, x + w - 14, at + 1, c.dim());
            pen.spot("unrow." + i, x + w - 18, at - 2, 14, 11, () -> {
                table.rows().remove(index);
                this.changed();
            });
        }
        final String add = PagePen.say(YourIqlTexts.ADD_ROW);
        pen.small(add, x + 6, y + h - 11, c.accent());
        this.app.field(pen, ctx, "insert", "", x + 12 + pen.smallW(add), y + h - 14, Math.min(240, w - 24
                - pen.smallW(add)), typed -> {
                    if (!typed.isBlank()) {
                        table.rows().add(typed.strip());
                        this.changed();
                    }
                });
        if (table.rows().isEmpty()) {
            pen.small(pen.cut(PagePen.say(YourIqlTexts.ROW_HINT), w - 12), x + 6, y + 4, c.dim());
        }
    }

    // beside the drawing

    private void side(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w, final int h) {
        pen.fill(x, y, w, h, c.page());
        pen.fill(x, y, 1, h, c.line());
        DbGrid.Tiny.draw(pen, PagePen.say(YourIqlTexts.BIRDS_EYE), x + 6, y + 6, c.dim());
        this.map = new int[] {x + 6, y + 15, w - 12, 56};
        pen.fill(this.map[0], this.map[1], this.map[2], this.map[3], c.page());
        pen.outline(this.map[0], this.map[1], this.map[2], this.map[3], c.line());
        final int[] size = this.size();
        this.mapScale = Math.min((this.map[2] - 6) / (double) Math.max(this.board[2], size[0] + 20),
                (this.map[3] - 6) / (double) Math.max(this.board[3], size[1] + 20));
        for (final Table table : this.model.tables()) {
            final int hue = hue(c, table.hue());
            final int bx = this.map[0] + 3 + (int) (table.x() * this.mapScale);
            final int by = this.map[1] + 3 + (int) (table.y() * this.mapScale);
            pen.fill(bx, by, Math.max(4, (int) (BOX_W * this.mapScale)), Math.max(3, (int) (this.tall(table)
                    * this.mapScale)), PagePen.mix(hue, c.page(), 0.6));
            pen.fill(bx, by, Math.max(4, (int) (BOX_W * this.mapScale)), 2, hue);
        }
        pen.outline(this.map[0] + 2 + (int) (this.across * this.mapScale),
                this.map[1] + 2 + (int) (this.down * this.mapScale), (int) (this.board[2] * this.mapScale) + 2,
                (int) (this.board[3] * this.mapScale) + 2, c.bad());
        pen.spot("map", this.map[0], this.map[1], this.map[2], this.map[3], () -> {
            this.drag = Drag.MAP;
            this.toMap(pen.pointerX(), pen.pointerY());
        });
        DbGrid.Tiny.draw(pen, PagePen.say(YourIqlTexts.TABLES), x + 6, y + 78, c.dim());
        final int buttons = Math.max(y + 148, y + h - 90);
        int at = y + 86;
        for (final Table table : this.model.tables()) {
            if (at + 13 > buttons - 4) {
                break;
            }
            final boolean chosen = table.name().equalsIgnoreCase(this.picked);
            if (chosen || pen.over(x + 3, at - 1, w - 6, 12)) {
                pen.fill(x + 3, at - 1, w - 6, 12, chosen ? c.pick() : c.strip());
            }
            pen.fill(x + 8, at + 2, 6, 6, hue(c, table.hue()));
            pen.small(pen.cut(table.name(), w - 26), x + 19, at + 2, c.ink());
            pen.spot("list." + table.name(), x + 3, at - 1, w - 6, 12, () -> {
                this.picked = table.name();
                this.pickedColumn = -1;
                this.across = Math.max(0, table.x() - this.board[2] / 2 + BOX_W / 2);
                this.down = Math.max(0, table.y() - this.board[3] / 3);
            });
            at += 13;
        }
        button(pen, c, "forward", PagePen.say(YourIqlTexts.FORWARD), true, x + 6, buttons, w - 12,
                () -> this.app.forward(this));
        button(pen, c, "backward", PagePen.say(YourIqlTexts.BACKWARD), false, x + 6, buttons + 20, w - 12,
                () -> this.app.backward(this));
    }

    static void button(final PagePen pen, final DbLook.Colours c, final String id, final String words,
                       final boolean main, final int x, final int y, final int w, final Runnable pressed) {
        final boolean over = pen.over(x, y, w, 16);
        final int ground = main ? c.accent() : c.strip();
        pen.fill(x, y, w, 16, over ? PagePen.mix(ground, main ? c.page() : c.ink(), 0.12) : ground);
        if (!main) {
            pen.outline(x, y, w, 16, c.line());
        }
        final int ink = main ? c.onAccent() : c.ink();
        if (pen.smallW(words) <= w - 6) {
            pen.smallMid(words, x + w / 2, y + 5, ink);
        } else {
            DbGrid.Tiny.draw(pen, words, x + (w - DbGrid.Tiny.width(pen, words)) / 2, y + 6, ink);
        }
        pen.spot(id, x, y, w, 16, pressed);
    }

    /** Says something over the foot of the drawing until it changes. */
    void tell(final String words) {
        this.told = words;
    }

    /** The server's tables taken in: what is drawn is the server's again. */
    void took() {
        this.dirty = true;
        this.told = "";
        if (this.pickedTable() == null && !this.model.tables().isEmpty()) {
            this.picked = this.model.tables().getFirst().name();
        }
    }

    /** Where a place of the drawing is on the desktop, as it is scrolled now. */
    int[] onDesktop(final int x, final int y) {
        return new int[] {this.board[0] + x - this.across, this.board[1] + y - this.down};
    }

    // hands

    void press(final double mx, final double my) {
        this.dragX = mx;
        this.dragY = my;
    }

    void drag(final double mx, final double my) {
        final int dx = (int) Math.round(mx - this.dragX);
        final int dy = (int) Math.round(my - this.dragY);
        final Table table = this.pickedTable();
        if (this.drag == Drag.TABLE && table != null && (dx != 0 || dy != 0)) {
            table.move(table.x() + dx, table.y() + dy);
            this.changed();
        } else if (this.drag == Drag.BOARD) {
            this.across -= dx;
            this.down -= dy;
        } else if (this.drag == Drag.MAP) {
            this.toMap(mx, my);
        }
        this.dragX = mx;
        this.dragY = my;
    }

    void release() {
        this.drag = Drag.NOTHING;
    }

    private void toMap(final double mx, final double my) {
        this.across = (int) Math.max(0, (mx - this.map[0]) / this.mapScale - this.board[2] / 2.0);
        this.down = (int) Math.max(0, (my - this.map[1]) / this.mapScale - this.board[3] / 2.0);
    }

    void scrolled(final double my, final double delta, final boolean sideways) {
        if (my >= this.board[1] + this.board[3]) {
            this.scroll -= (int) Math.signum(delta);
        } else if (sideways) {
            this.across -= (int) Math.round(delta * 20);
        } else {
            this.down -= (int) Math.round(delta * 20);
        }
    }
}

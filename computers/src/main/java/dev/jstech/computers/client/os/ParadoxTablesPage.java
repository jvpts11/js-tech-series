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
import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Line;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.tables.TableDrawing;
import dev.jstech.computers.diagram.tables.TableDrawing.State;
import dev.jstech.computers.operation.payload.IsmsSchemaPayload;
import dev.jstech.computers.program.iql.query.IqlType;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/** A drawing of a database: its tables and their links, against what the network's server has of it. */
final class ParadoxTablesPage extends ParadoxPage {

    /** The column picked of the picked table, by its place, or -1. */
    private int column = -1;
    private boolean asked;
    /** What a picture's server has, or null. */
    @Nullable
    private DataModel shown;
    private static final int BOX_W = 108;
    private static final int HEAD_H = 13;
    private static final int ROW_H = 12;
    /* How far down a table its first column is drawn, under its name. */
    private static final float COLUMNS_Y = 14.67F;
    private static final int EDGE = 7;
    private static final String RULE = "rule";

    ParadoxTablesPage(final ParadoxApp app, final Drawing drawing, final String path) {
        super(app, drawing, path);
        this.changed();
    }

    // the server's

    String database() {
        final String kept = this.drawing().choice(TableDrawing.DATABASE, "");
        return kept.isEmpty() ? this.drawing().title().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]+", "_") : kept;
    }

    /** What the server has of this drawing's database, or null for a server that is not known, or has none. */
    @Nullable
    DataModel there() {
        final IsmsSchemaPayload schema = this.app().session().schema();
        return this.shown != null ? this.shown : schema == null ? null
                : YourIqlAdminPage.model(schema, this.database());
    }

    boolean serverKnown() {
        return this.shown != null || this.app().session().schema() != null;
    }

    @Override
    void example(final String part) {
        this.shown = ParadoxExamples.server();
        if (part.startsWith("column.")) {
            this.column = Integer.parseInt(part.substring(part.indexOf('.') + 1));
        }
    }

    /** Has a database of the network's read: the one there is, or the one picked among several. */
    void read() {
        final IsmsSchemaPayload schema = this.app().session().schema();
        if (schema == null) {
            this.asked = true;
            this.app().session().askSchema();
            this.app().tell(PagePen.say(ParadoxTableTexts.NO_SERVER));
            return;
        }
        final List<IsmsSchemaPayload.Db> all = schema.databases().stream()
                .filter(one -> !one.tables().isEmpty()).toList();
        if (all.size() == 1) {
            this.read(schema, all.getFirst());
        } else if (all.isEmpty()) {
            this.app().tell(PagePen.say(ParadoxTableTexts.NO_SERVER));
        } else {
            this.app().dropAt("tool.read", this.readItems());
            this.app().tell(PagePen.say(ParadoxTableTexts.WHICH_DATABASE));
        }
    }

    private List<ContextMenu.Item> readItems() {
        final IsmsSchemaPayload schema = this.app().session().schema();
        return schema == null ? List.of() : schema.databases().stream().map(one -> new ContextMenu.Item(one.name(),
                !one.tables().isEmpty(), () -> this.read(schema, one))).toList();
    }

    private void read(final IsmsSchemaPayload schema, final IsmsSchemaPayload.Db database) {
        final DataModel there = YourIqlAdminPage.model(schema, database.name());
        if (there == null) {
            return;
        }
        this.change(() -> {
            final boolean empty = this.drawing().of(TableDrawing.TABLE).isEmpty();
            TableDrawing.take(this.drawing(), there, database.tables().stream()
                    .filter(IsmsSchemaPayload.DbTable::items).map(IsmsSchemaPayload.DbTable::name).toList());
            this.drawing().choose(TableDrawing.DATABASE, database.name());
            if (this.drawing().title().isBlank()) {
                this.drawing().title(database.name());
            }
            this.drawing().about(PagePen.say(ParadoxTableTexts.ON.with(schema.network())));
            this.measure();
            if (empty) {
                TableDrawing.arrange(this.drawing());
            }
        });
        this.app().tell(PagePen.say(ParadoxTableTexts.READ_FROM.with(schema.network())));
    }

    @Override
    void looked() {
        if (this.asked && this.serverKnown()) {
            this.asked = false;
            this.read();
        }
    }

    @Override
    void changed() {
        this.measure();
    }

    private void measure() {
        for (final Shape shape : this.drawing().shapes()) {
            if (shape.type().equals(TableDrawing.TABLE)) {
                float wide = 60;
                for (final Column one : TableDrawing.columns(shape)) {
                    wide = Math.max(wide, this.app().wide(one.name()) + this.app().wide(one.type().serializedName()
                            .toUpperCase(Locale.ROOT)) + 28);
                }
                shape.size(Math.min(150, Math.max(BOX_W - 12, Math.round(wide))),
                        HEAD_H + 4 + Math.max(1, TableDrawing.columns(shape).size()) * ROW_H);
            } else if (shape.type().equals(TableDrawing.VIEW)) {
                shape.size(BOX_W, 38);
            }
        }
    }

    // drawing it

    @Override
    void shapes(final ParadoxPen pen) {
        final ParadoxPalette.Colours c = pen.colours();
        final ParadoxPalette.Kinds k = ParadoxPalette.kinds();
        for (final Shape area : this.drawing().of(TableDrawing.AREA)) {
            pen.rect(area.x(), area.y(), area.w(), area.h(), k.area());
            pen.frame(area.x(), area.y(), area.w(), area.h(), k.areaLine(), ShellPen.THIN);
            pen.text(area.says(TableDrawing.NAME), area.x() + 5, area.y() + 5, k.areaInk(), ShellPen.SMALL);
        }
        final float name = pen.bold(this.title(), 8, 7, c.ink(), ShellPen.WORDS);
        pen.text(this.drawing().about(), 12 + name, 8, c.dim(), ShellPen.SMALL);
        for (final Shape table : this.drawing().of(TableDrawing.TABLE)) {
            final List<Column> columns = TableDrawing.columns(table);
            for (int i = 0; i < columns.size(); i++) {
                final Shape to = columns.get(i).to().isEmpty() ? null
                        : TableDrawing.named(this.drawing(), columns.get(i).to());
                if (to != null && to != table) {
                    this.rule(pen, table, i, to, columns.get(i).toColumn());
                }
            }
        }
        for (final Line line : this.drawing().lines()) {
            final Shape from = this.drawing().shape(line.from());
            final Shape to = this.drawing().shape(line.to());
            if (from != null && to != null) {
                pen.path(between(from, to), c.flow(), 1, 4, 3);
            }
        }
        final DataModel there = this.there();
        for (final Shape shape : this.drawing().shapes()) {
            switch (shape.type()) {
                case TableDrawing.TABLE -> this.table(pen, shape, there);
                case TableDrawing.VIEW -> this.view(pen, shape);
                case TableDrawing.NOTE -> pen.note(shape);
                default -> {
                }
            }
            if (this.isPicked(shape)) {
                pen.picked(shape.x(), shape.y(), shape.w(), shape.h());
            }
        }
        if (this.drawing().shapes().isEmpty()) {
            pen.text(PagePen.say(ParadoxTexts.NOTHING_HERE), 8, 40, c.dim(), ShellPen.SMALL);
        }
    }

    private int hueOf(final Shape table) {
        final ParadoxPalette.Kinds k = ParadoxPalette.kinds();
        return TableDrawing.holdsItems(table) ? k.green() : switch ((int) table.number(TableDrawing.HUE, 0) % 4) {
            case 1 -> k.data();
            case 2 -> k.violet();
            case 3 -> k.network();
            default -> k.blue();
        };
    }

    private void table(final ParadoxPen pen, final Shape table, @Nullable final DataModel there) {
        final ParadoxPalette.Colours c = pen.colours();
        final ParadoxPalette.Kinds k = ParadoxPalette.kinds();
        final float x = table.x();
        final float y = table.y();
        final float w = table.w();
        final int colour = this.hueOf(table);
        final boolean items = TableDrawing.holdsItems(table);
        pen.box(x, y, w, table.h(), c.paper());
        pen.rect(x, y, w, 13.33F, colour);
        pen.glyph(items ? ParadoxSigns.STORE : ParadoxSigns.TABLE, x + 4, y + 4.4F, c.paper());
        pen.bold(pen.cutBold(table.says(TableDrawing.NAME), w - 18, ShellPen.SMALL), x + 15, y + 3.8F, c.paper(),
                ShellPen.SMALL);
        final List<Column> columns = TableDrawing.columns(table);
        for (int i = 0; i < columns.size(); i++) {
            final Column one = columns.get(i);
            final float at = y + 14.67F + i * ROW_H;
            if (this.isPicked(table) && i == this.column) {
                pen.rect(x + ShellPen.THIN, at, w - 2 * ShellPen.THIN, ROW_H, c.area());
            } else if (there != null && there.table(table.says(TableDrawing.NAME)) != null
                    && !TableDrawing.known(table, one, there)) {
                pen.rect(x + ShellPen.THIN, at, w - 2 * ShellPen.THIN, ROW_H, k.added());
            }
            if (one.key()) {
                pen.glyph(ParadoxSigns.KEY, x + 4, at + 4.6F, c.bolt());
            } else if (!one.references().isEmpty()) {
                pen.glyph(ParadoxSigns.LINK, x + 3.6F, at + 4.6F, k.blue());
            }
            final String type = one.type().serializedName().toUpperCase(Locale.ROOT);
            pen.text(pen.cut(one.name(), w - 22 - pen.wide(type, ShellPen.SMALL), ShellPen.SMALL), x + 15, at + 2.8F,
                    c.ink(), ShellPen.SMALL);
            pen.textTo(type, x + w - 4, at + 2.8F, c.dim(), ShellPen.SMALL);
        }
        pen.frame(x, y, w, table.h(), colour, ShellPen.THIN);
        if (items) {
            pen.text(PagePen.say(ParadoxTableTexts.HOLDS_ITEMS), x + 2, y + table.h() + 4, c.dim(), ShellPen.SMALL);
        }
        final State state = this.serverKnown() ? TableDrawing.state(table, there) : State.SAME;
        if (state != State.SAME) {
            final String mark = PagePen.say(state == State.NEW ? ParadoxTableTexts.NEW : state == State.CHANGED
                    ? ParadoxTableTexts.CHANGED : ParadoxTableTexts.DIFFERS);
            final float wide = pen.wide(mark, ShellPen.TINY) + 6;
            pen.rect(x + w - wide + 2, y - 5, wide, 9, state == State.NEW ? c.good() : state == State.CHANGED
                    ? c.warn() : c.bad());
            pen.text(mark, x + w - wide + 5, y - 3, c.paper(), ShellPen.TINY);
        }
    }

    private void view(final ParadoxPen pen, final Shape view) {
        final ParadoxPalette.Colours c = pen.colours();
        final int colour = ParadoxPalette.kinds().there();
        pen.box(view.x(), view.y(), view.w(), view.h(), c.paper());
        pen.rect(view.x(), view.y(), view.w(), 13.33F, colour);
        pen.glyph(ParadoxSigns.EYE, view.x() + 4, view.y() + 5.4F, c.paper());
        pen.bold(pen.cutBold(view.says(TableDrawing.NAME), view.w() - 18, ShellPen.SMALL), view.x() + 15,
                view.y() + 3.8F, c.paper(), ShellPen.SMALL);
        final List<String> lines = pen.lines(view.says(TableDrawing.BODY), view.w() - 8);
        for (int i = 0; i < Math.min(2, lines.size()); i++) {
            pen.text(lines.get(i), view.x() + 4, view.y() + 17 + i * 10, c.dim(), ShellPen.SMALL);
        }
        pen.frame(view.x(), view.y(), view.w(), view.h(), colour, ShellPen.THIN);
    }

    /* A rule between two tables: many of the one at its end, one of the other at its. */
    private void rule(final ParadoxPen pen, final Shape from, final int row, final Shape to, final String toColumn) {
        final int colour = pen.colours().flow();
        final List<Column> theirs = TableDrawing.columns(to);
        int there = 0;
        for (int i = 0; i < theirs.size(); i++) {
            there = theirs.get(i).name().equalsIgnoreCase(toColumn) ? i : there;
        }
        final float fromY = from.y() + 14.67F + row * ROW_H + 6;
        final float toY = to.y() + 14.67F + there * ROW_H + 6;
        final boolean over = from.x() < to.x() + to.w() && to.x() < from.x() + from.w();
        if (over) {
            final boolean above = from.y() < to.y();
            final float x = (Math.max(from.x(), to.x()) + Math.min(from.x() + from.w(), to.x() + to.w())) / 2.0F;
            final float start = above ? from.y() + from.h() : from.y();
            final float end = above ? to.y() : to.y() + to.h();
            final int way = above ? 1 : -1;
            pen.path(new float[] {x, start, x, end}, colour, 1, 0, 0);
            pen.rect(x - 4, end - way * 4 - 0.5F, 8, 1, colour);
            for (final int side : new int[] {-4, 4}) {
                pen.slant(x + side, start, x, start + way * 7, colour, 1);
            }
            return;
        }
        final boolean left = from.x() > to.x();
        final float start = left ? from.x() : from.x() + from.w();
        final float end = left ? to.x() + to.w() : to.x();
        final int way = left ? -1 : 1;
        final float middle = (start + end) / 2;
        pen.path(new float[] {start, fromY, middle, fromY, middle, toY, end, toY}, colour, 1, 0, 0);
        pen.rect(end - way * 4 - 0.5F, toY - 4, 1, 8, colour);
        for (final int side : new int[] {-4, 4}) {
            pen.slant(start, fromY + side, start + way * 7, fromY, colour, 1);
        }
    }

    /* From the middle of one shape's side to the middle of another's, one turn at the most. */
    static float[] between(final Shape from, final Shape to) {
        final float fromX = from.x() + from.w() / 2.0F;
        final float fromY = from.y() + from.h() / 2.0F;
        final float toX = to.x() + to.w() / 2.0F;
        final float toY = to.y() + to.h() / 2.0F;
        final boolean over = from.x() < to.x() + to.w() && to.x() < from.x() + from.w();
        if (over) {
            final float x = (Math.max(from.x(), to.x()) + Math.min(from.x() + from.w(), to.x() + to.w())) / 2.0F;
            return fromY < toY ? new float[] {x, from.y() + from.h(), x, to.y()}
                    : new float[] {x, from.y(), x, to.y() + to.h()};
        }
        final float start = fromX < toX ? from.x() + from.w() : from.x();
        if (Math.abs(fromY - toY) < 2) {
            return new float[] {start, fromY, fromX < toX ? to.x() : to.x() + to.w(), fromY};
        }
        if (fromY > to.y() && fromY < to.y() + to.h()) {
            return new float[] {start, fromY, fromX < toX ? to.x() : to.x() + to.w(), fromY};
        }
        return new float[] {start, fromY, toX, fromY, toX, fromY < toY ? to.y() : to.y() + to.h()};
    }

    // picking

    @Override
    @Nullable
    Shape at(final double x, final double y) {
        final Shape found = super.at(x, y);
        if (found != null && found.type().equals(TableDrawing.TABLE)) {
            final int row = (int) Math.floor((y - found.y() - 14.67) / ROW_H);
            this.column = row >= 0 && row < TableDrawing.columns(found).size() ? row : -1;
        }
        return found;
    }

    @Override
    List<ContextMenu.Item> itemsOf(final Shape shape) {
        if (!shape.type().equals(TableDrawing.TABLE)) {
            return List.of();
        }
        return List.of(ParadoxApp.item(ParadoxTableTexts.ADD_COLUMN, "", true, () -> this.addColumn(shape)),
                ParadoxApp.item(ParadoxTableTexts.REMOVE_COLUMN, "", this.column >= 0, () -> this.removeColumn(shape)),
                ParadoxApp.item(ParadoxTableTexts.COLOUR, "", !TableDrawing.holdsItems(shape), () -> this.change(() ->
                        shape.say(TableDrawing.HUE, Integer.toString((int) shape.number(TableDrawing.HUE, 0) + 1)))));
    }

    @Override
    void opened(final Shape shape) {
        if (shape.type().equals(TableDrawing.TABLE) && this.column < 0) {
            this.addColumn(shape);
        }
    }

    private void addColumn(final Shape table) {
        this.change(() -> {
            final List<Column> all = new ArrayList<>(TableDrawing.columns(table));
            String name = "column";
            for (int n = 2; hasColumn(all, name); n++) {
                name = "column" + n;
            }
            all.add(new Column(name, IqlType.TEXT));
            TableDrawing.columns(table, all);
            this.column = all.size() - 1;
        });
        this.app().fields().enter("column.name");
    }

    private static boolean hasColumn(final List<Column> all, final String name) {
        return all.stream().anyMatch(one -> one.name().equalsIgnoreCase(name));
    }

    private void removeColumn(final Shape table) {
        this.change(() -> {
            final List<Column> all = new ArrayList<>(TableDrawing.columns(table));
            if (this.column >= 0 && this.column < all.size()) {
                all.remove(this.column);
                TableDrawing.columns(table, all);
            }
            this.column = -1;
        });
    }

    // the panel

    @Override
    void side(final ParadoxPen pen, final UiContext ctx, final int x, final int y, final int w, final int h) {
        final Shape picked = this.picked();
        final int left = x + EDGE;
        final int wide = w - 2 * EDGE;
        if (picked != null && picked.type().equals(TableDrawing.NOTE)) {
            this.noteSide(pen, ctx, picked, left, y, wide);
            return;
        }
        if (picked != null && picked.type().equals(TableDrawing.TABLE)) {
            this.tableSide(pen, ctx, picked, left, y, wide);
        } else if (picked != null) {
            this.namedSide(pen, ctx, picked, left, y, wide);
        } else {
            pen.bold(PagePen.say(ParadoxTableTexts.THIS_DATABASE), left, y + 6, pen.page().ink(), ShellPen.WORDS);
            pen.section(left, y + 20, wide, PagePen.say(ParadoxTexts.NAME), null);
            this.app().field(pen, ctx, "database", this.database(), left, y + 28, wide, words -> this.change(() ->
                    this.drawing().choose(TableDrawing.DATABASE, name(words))));
        }
        this.serverSide(pen, left, y + h - 81, wide);
        pen.page().button("save.iql", left, y + h - 37, wide, PagePen.say(ParadoxTableTexts.SAVE_AS_IQL), false,
                this::saveScript);
        pen.page().button("send.server", left, y + h - 20, wide, PagePen.say(ParadoxTableTexts.SEND_TO_SERVER), true,
                this::send);
    }

    private static String name(final String words) {
        final String out = words.strip().replaceAll("[^A-Za-z0-9_]+", "_");
        return out.isEmpty() ? "unnamed" : out;
    }

    private void namedSide(final ParadoxPen pen, final UiContext ctx, final Shape shape, final int x, final int y,
                           final int w) {
        pen.bold(shape.says(TableDrawing.NAME), x, y + 6, pen.page().ink(), ShellPen.WORDS);
        pen.section(x, y + 20, w, PagePen.say(ParadoxTexts.NAME), null);
        this.app().field(pen, ctx, "shape.name", shape.says(TableDrawing.NAME), x, y + 28, w, words ->
                this.change(() -> shape.say(TableDrawing.NAME, shape.type().equals(TableDrawing.VIEW) ? name(words)
                        : words)));
        if (shape.type().equals(TableDrawing.VIEW)) {
            pen.section(x, y + 46, w, PagePen.say(ParadoxTableTexts.READS), null);
            this.app().field(pen, ctx, "view.body", shape.says(TableDrawing.BODY), x, y + 54, w, words ->
                    this.change(() -> shape.say(TableDrawing.BODY, words)));
        }
    }

    private void tableSide(final ParadoxPen pen, final UiContext ctx, final Shape table, final int x, final int y,
                           final int w) {
        final List<Column> all = TableDrawing.columns(table);
        final PagePen page = pen.page();
        pen.bold(pen.cutBold(table.says(TableDrawing.NAME), w, ShellPen.WORDS), x, y + 6, page.ink(), ShellPen.WORDS);
        if (this.column < 0 || this.column >= all.size()) {
            pen.section(x, y + 20, w, PagePen.say(ParadoxTexts.NAME), null);
            this.app().field(pen, ctx, "table.name", table.says(TableDrawing.NAME), x, y + 28, w, words ->
                    this.change(() -> TableDrawing.rename(this.drawing(), table, name(words))));
            page.button("column.add", x, y + 46, w, PagePen.say(ParadoxTableTexts.ADD_COLUMN), false,
                    () -> this.addColumn(table));
            this.links(pen, table, x, y + 68, w);
            return;
        }
        final int place = this.column;
        final Column one = all.get(place);
        pen.section(x, y + 20, w, PagePen.say(ParadoxTableTexts.COLUMN), null);
        this.app().field(pen, ctx, "column.name", one.name(), x, y + 28, w, words -> this.change(() ->
                TableDrawing.change(table, place, one.named(name(words)))));
        pen.text(PagePen.say(ParadoxTableTexts.KIND), x, y + 47, page.ink(), ShellPen.SMALL);
        this.app().dropDown(pen, "column.kind", one.type().serializedName().toUpperCase(Locale.ROOT), x + 34, y + 44,
                w - 34, kinds().stream().map(type -> new ContextMenu.Item(type.serializedName().toUpperCase(
                        Locale.ROOT), true, () -> this.change(() -> TableDrawing.change(table, place,
                                one.typed(type))))).toList());
        pen.text(PagePen.say(ParadoxTableTexts.STARTS_AS), x, y + 63, page.ink(), ShellPen.SMALL);
        this.app().field(pen, ctx, "column.default", one.fallback(), x + 41, y + 60, w - 41, words -> this.change(() ->
                TableDrawing.change(table, place, one.or(words.strip()))));
        this.tick(pen, "key", x, y + 80, w, ParadoxTableTexts.KEY, one.key(), table, place, one.keyed(!one.key()));
        this.tick(pen, "needed", x, y + 92, w, ParadoxTableTexts.NEVER_EMPTY, one.notNull(), table, place,
                one.needed(!one.notNull()));
        this.tick(pen, "alone", x, y + 104, w, ParadoxTableTexts.NEVER_TWICE, one.unique() || one.key(), table, place,
                one.alone(!one.unique()));
        this.links(pen, table, x, y + 120, w);
    }

    private static List<IqlType> kinds() {
        return List.of(IqlType.TEXT, IqlType.INT, IqlType.REAL, IqlType.BOOL, IqlType.TIME, IqlType.ITEM);
    }

    private void tick(final ParadoxPen pen, final String id, final int x, final int y, final int w, final TextKey name,
                      final boolean on, final Shape table, final int place, final Column then) {
        pen.tick("column." + id, x, y, PagePen.say(name), on, w, () -> this.change(() ->
                TableDrawing.change(table, place, then)));
    }

    /* What the table is linked with: the rules, then the lines only drawn. */
    private void links(final ParadoxPen pen, final Shape table, final int x, final int y, final int w) {
        final List<String[]> all = new ArrayList<>();
        for (final Column one : TableDrawing.columns(table)) {
            if (!one.references().isEmpty()) {
                all.add(new String[] {one.to() + "." + one.toColumn(), RULE});
            }
        }
        for (final Shape other : this.drawing().of(TableDrawing.TABLE)) {
            TableDrawing.columns(other).stream().filter(one -> one.to().equalsIgnoreCase(table.says(
                    TableDrawing.NAME))).forEach(one -> all.add(new String[] {other.says(TableDrawing.NAME) + "."
                    + one.name(), RULE}));
        }
        for (final Line line : this.drawing().lines()) {
            final Shape other = this.drawing().shape(line.from() == table.id() ? line.to() : line.from());
            if ((line.from() == table.id() || line.to() == table.id()) && other != null) {
                all.add(new String[] {other.says(TableDrawing.NAME), ""});
            }
        }
        if (all.isEmpty()) {
            return;
        }
        pen.section(x, y, w, PagePen.say(ParadoxTableTexts.LINKS), null);
        for (int i = 0; i < Math.min(2, all.size()); i++) {
            final boolean rule = all.get(i)[1].equals(RULE);
            final int at = y + 9 + i * 12;
            if (rule) {
                pen.glyph(ParadoxSigns.LINK, x + 1, at + 2, ParadoxPalette.kinds().blue());
            } else {
                pen.path(new float[] {x + 1, at + 3.5F, x + 8, at + 3.5F}, pen.colours().quiet(), 2, 2, 1);
            }
            final String how = PagePen.say(rule ? ParadoxTableTexts.A_RULE : ParadoxTableTexts.DRAWN);
            pen.text(pen.cut(all.get(i)[0], w - 16 - pen.wide(how, ShellPen.SMALL), ShellPen.SMALL), x + 13, at,
                    pen.page().ink(), ShellPen.SMALL);
            pen.textTo(how, x + w, at, pen.page().dim(), ShellPen.SMALL);
        }
    }

    private void serverSide(final ParadoxPen pen, final int x, final int y, final int w) {
        pen.section(x, y, w, PagePen.say(ParadoxTableTexts.ON_SERVER), null);
        if (!this.serverKnown()) {
            pen.text(pen.cut(PagePen.say(ParadoxTableTexts.NOT_COMPARED), w, ShellPen.SMALL), x, y + 9,
                    pen.page().dim(), ShellPen.SMALL);
            return;
        }
        final int[] counts = this.counts();
        final TextKey[] names = {ParadoxTableTexts.AS_DRAWN, ParadoxTableTexts.NEW_ONES,
            ParadoxTableTexts.CHANGED_ONES};
        final int[] colours = {pen.colours().good(), pen.colours().good(), pen.colours().warn()};
        for (int i = 0; i < names.length; i++) {
            pen.rect(x + 1, y + 10 + i * 11, 5, 5, colours[i]);
            pen.text(PagePen.say(names[i]), x + 11, y + 9 + i * 11, pen.page().ink(), ShellPen.SMALL);
            pen.textTo(Integer.toString(counts[i]), x + w, y + 9 + i * 11, pen.page().ink(), ShellPen.SMALL);
        }
    }

    /* How many tables stand as they are drawn, are new, and are changed. */
    private int[] counts() {
        final DataModel there = this.there();
        final int[] out = new int[3];
        for (final Shape table : this.drawing().of(TableDrawing.TABLE)) {
            switch (TableDrawing.state(table, there)) {
                case SAME -> out[0]++;
                case NEW -> out[1]++;
                default -> out[2]++;
            }
        }
        return out;
    }

    // what its tools do

    @Override
    String[] sign() {
        return ParadoxSigns.TABLE;
    }

    @Override
    List<Tool> tools() {
        return List.of(
                new Tool("table", ParadoxSigns.TABLE, ParadoxTableTexts.TABLE, false, false, () -> this.add(false)),
                new Tool("items", ParadoxSigns.STORE, ParadoxTableTexts.ITEM_TABLE, false, false,
                        () -> this.add(true)),
                new Tool("link", ParadoxSigns.LINK, ParadoxTexts.LINK, false, !this.linking().isEmpty(), () ->
                        this.app().dropAt("tool.link", List.of(
                                ParadoxApp.item(ParadoxTableTexts.RULE_LINK, "", true, () -> this.linkPlaces(RULE)),
                                ParadoxApp.item(ParadoxTableTexts.DRAWN_LINK, "", true, () ->
                                        this.link(TableDrawing.DRAWN))))),
                new Tool("view", ParadoxSigns.EYE, ParadoxTableTexts.VIEW, false, false, () -> this.change(() ->
                        this.draw(TableDrawing.VIEW, BOX_W, 38).say(TableDrawing.NAME, "view_1")
                                .say(TableDrawing.BODY, "QUERY item, qty FROM items"))),
                new Tool("note", ParadoxSigns.NOTE, ParadoxTexts.NOTE, false, false, this::addNote),
                Tool.APART,
                new Tool("read", ParadoxSigns.READ, ParadoxTableTexts.READ_SERVER, false, false, this::read),
                new Tool("send", ParadoxSigns.SEND, ParadoxTableTexts.SEND_TO_SERVER, true, false, this::send));
    }

    private void add(final boolean items) {
        this.change(() -> {
            String name = items ? "goods" : "table_1";
            for (int n = 2; TableDrawing.named(this.drawing(), name) != null; n++) {
                name = (items ? "goods_" : "table_") + n;
            }
            final Shape made = this.draw(TableDrawing.TABLE, BOX_W, 42).say(TableDrawing.NAME, name)
                    .say(TableDrawing.ITEMS, items ? "1" : "")
                    .say(TableDrawing.HUE, Integer.toString(this.drawing().of(TableDrawing.TABLE).size() - 1));
            TableDrawing.columns(made, items ? List.of(new Column("item", IqlType.ITEM).keyed(true),
                    new Column("qty", IqlType.INT)) : List.of(new Column("id", IqlType.INT).keyed(true)));
            this.column = -1;
        });
        this.app().fields().enter("table.name");
    }

    @Override
    void linked(final String kind, final Shape from, final Shape to) {
        if (!kind.equals(RULE)) {
            this.change(() -> this.drawing().join(new Line(from.id(), to.id(), kind, "")));
            return;
        }
        final int begins = columnAt(from, this.linkBegins());
        final int ends = columnAt(to, this.linkEnds());
        if (begins >= 0 && ends >= 0) {
            // Of the two columns pressed the key is the one referred to, whichever was pressed first.
            final boolean turned = TableDrawing.columns(from).get(begins).key()
                    && !TableDrawing.columns(to).get(ends).key();
            this.refer(turned ? to : from, turned ? ends : begins, turned ? from : to, turned ? begins : ends);
            return;
        }
        final Column key = TableDrawing.columns(to).stream().filter(Column::key).findFirst().orElse(null);
        if (!from.type().equals(TableDrawing.TABLE) || key == null) {
            return;
        }
        this.change(() -> {
            final List<Column> all = new ArrayList<>(TableDrawing.columns(from));
            final String references = to.says(TableDrawing.NAME) + "(" + key.name() + ")";
            final String wanted = key.name().equals("id") ? to.says(TableDrawing.NAME) + "_id" : key.name();
            int place = -1;
            for (int i = 0; i < all.size(); i++) {
                place = all.get(i).name().equalsIgnoreCase(wanted) && all.get(i).type() == key.type() ? i : place;
            }
            if (place < 0) {
                all.add(new Column(wanted, key.type()).from(references));
            } else {
                all.set(place, all.get(place).from(references));
            }
            TableDrawing.columns(from, all);
        });
    }

    /* The column drawn that far down a table, or -1 on its name and on what is no table. */
    private static int columnAt(final Shape shape, final double y) {
        final int row = (int) Math.floor((y - COLUMNS_Y) / ROW_H);
        return shape.type().equals(TableDrawing.TABLE) && y >= COLUMNS_Y && row < TableDrawing.columns(shape).size()
                ? row : -1;
    }

    /* Has a column take its values from another table's; one of another type cannot. */
    private void refer(final Shape table, final int column, final Shape other, final int its) {
        final List<Column> all = new ArrayList<>(TableDrawing.columns(table));
        final Column target = TableDrawing.columns(other).get(its);
        if (all.get(column).type() != target.type()) {
            this.app().refuse(ParadoxTableTexts.OTHER_TYPE.with(all.get(column).name(),
                    other.says(TableDrawing.NAME) + "." + target.name()));
            return;
        }
        this.change(() -> {
            all.set(column, all.get(column).from(other.says(TableDrawing.NAME) + "(" + target.name() + ")"));
            TableDrawing.columns(table, all);
        });
    }

    private void send() {
        this.app().show(new ParadoxServerDialog(this));
    }

    /** The whole of it as a script, for a server that has none of it. */
    void saveScript() {
        this.app().files().saveAs(ParadoxTableTexts.SCRIPT_TITLE, ParadoxTableTexts.SCRIPTS, DbSheet.EXTENSION,
                this.database() + "." + DbSheet.EXTENSION, String.join("\n", TableDrawing.script(this.drawing(),
                        this.database(), null)) + "\n", path -> { });
    }

    @Override
    void arranged() {
        this.change(() -> TableDrawing.arrange(this.drawing()));
    }

    @Override
    String says() {
        final IsmsSchemaPayload schema = this.app().session().schema();
        if (this.shown != null) {
            return PagePen.say(ParadoxTableTexts.READ_FROM.with(ParadoxExamples.NETWORK));
        }
        if (schema == null) {
            return PagePen.say(ParadoxTableTexts.NOT_COMPARED);
        }
        final int[] counts = this.counts();
        return counts[1] + counts[2] == 0 && counts[0] > 0 ? PagePen.say(ParadoxTableTexts.SAME_AS)
                : PagePen.say(ParadoxTableTexts.READ_FROM.with(GameText.resolve(schema.network())));
    }

    @Override
    boolean troubled() {
        return false;
    }

    @Override
    String unit() {
        final int[] counts = this.serverKnown() ? this.counts() : new int[3];
        return counts[1] + counts[2] == 0 ? "" : PagePen.say(ParadoxTableTexts.COUNTS.with(counts[1], counts[2]));
    }

    @Override
    List<ContextMenu.Item> planItems() {
        return List.of(ParadoxApp.item(ParadoxTableTexts.AREA, "", true, () -> this.change(() ->
                this.draw(TableDrawing.AREA, 180, 120).say(TableDrawing.NAME, PagePen.say(ParadoxTableTexts.AREA)))));
    }

    @Override
    List<ContextMenu.Item> serverItems() {
        final List<ContextMenu.Item> out = new ArrayList<>();
        out.add(new ContextMenu.Item(PagePen.say(ParadoxTableTexts.READ_SERVER), true, this::read, this.readItems()));
        out.add(ParadoxApp.item(ParadoxTableTexts.SAVE_AS_IQL, "", true, this::saveScript));
        out.add(ParadoxApp.item(ParadoxTableTexts.SEND_TO_SERVER, "", true, this::send));
        return out;
    }

    @Override
    String listed() {
        return String.join("\n", TableDrawing.script(this.drawing(), this.database(), null)) + "\n";
    }
}

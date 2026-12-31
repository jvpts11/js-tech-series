/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.database.RowEdit;
import dev.jstech.computers.operation.payload.IsmsSchemaPayload;
import dev.jstech.computers.program.iql.IqlScript;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.UiContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** A query of the YourIQL Workbench: its script, the grid its rows come to, and what was run, line by line. */
final class YourIqlQueryPage {

    private final YourIqlWorkbenchApp app;
    private final DbSheet sheet;
    private final DbGrid grid = new DbGrid();
    private boolean editing;
    private boolean wrapped;
    private String told = "";
    private int outputScroll;
    private int outputTop = Integer.MAX_VALUE;
    static final int BAR_H = 15;
    static final int GRID_BAR_H = 14;
    private static final int OUTPUT_H = 50;
    private static final int ROW_H = 14;
    private static final float SCALE = 0.85F;
    private static final int LIMIT_GAP = 6;
    private static final List<Integer> LIMITS = List.of(50, 100, 500, 1_000, 5_000, 0);
    private static final DbGrid.Face FACE = new DbGrid.Face(13, 13, false, false, false);
    private static final DbGrid.Face WRAPPED = new DbGrid.Face(22, 13, false, false, false);
    static final String[] TICK = {"......X", ".....XX", "X...XX.", "XX.XX..", ".XXX...", "..X...."};

    YourIqlQueryPage(final YourIqlWorkbenchApp app, final DbSheet sheet) {
        this.app = app;
        this.sheet = sheet;
        sheet.code.setPalette(DbLook.YOURIQL_INK).setScale(SCALE).setRowHeight(ROW_H);
    }

    DbSheet sheet() {
        return this.sheet;
    }

    /** A run began: its rows are looked at from the first, and nothing of the ones before is being changed. */
    void ran() {
        this.grid.clear();
        this.told = "";
        this.outputScroll = 0;
    }

    void draw(final PagePen pen, final UiContext ctx, final DbLook.Colours c, final int x, final int y, final int w,
              final int h) {
        this.bar(pen, c, x, y, w);
        final int output = this.app.showsOutput() && h >= 170 ? OUTPUT_H : 0;
        final int top = y + BAR_H + 1;
        final int script = Math.max(60, (h - BAR_H - output) * 46 / 100);
        this.sheet.code.setVisible(true);
        this.sheet.code.setBounds(x, top, w, script);
        this.sheet.code.render(pen.graphics(), ctx);
        this.dots(pen, c, x, top, script);
        this.rows(pen, ctx, c, x, top + script, w, y + h - output - top - script);
        this.outputTop = output > 0 ? y + h - output : Integer.MAX_VALUE;
        if (output > 0) {
            this.output(pen, c, x, y + h - output, w, output);
        }
    }

    private void bar(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w) {
        pen.fill(x, y, w, BAR_H, c.page());
        pen.fill(x, y + BAR_H, w, 1, c.line());
        final boolean running = this.sheet.run != null;
        int at = x + 3;
        at = this.tool(pen, c, "open", KnotHubLook.FOLDER, c.folder(), at, y, this.app::openScript);
        at = this.tool(pen, c, "save", NextgreQueryPage.DISK, c.table(), at, y, () -> this.app.save(false));
        at = this.tool(pen, c, "run", NextgreQueryPage.BOLT, running ? c.faint() : c.folder(), at, y,
                () -> this.app.run(this, false));
        at = this.tool(pen, c, "run.this", NextgreQueryPage.BOLT, running ? c.faint() : c.good(), at, y,
                () -> this.app.run(this, true));
        at = this.tool(pen, c, "find", NextgreQueryPage.LENS, c.dim(), at, y, () -> this.app.find(this.sheet));
        at = this.tool(pen, c, "stop", NextgreQueryPage.STOP, running ? c.bad() : c.faint(), at, y,
                () -> this.app.session().stop(this.sheet));
        final String limit = limitWord(this.sheet.limit);
        final int wide = pen.smallW(limit) + 8;
        if (at + LIMIT_GAP + wide <= x + w) {
            if (pen.over(at + LIMIT_GAP - 4, y + 1, wide, 13)) {
                pen.fill(at + LIMIT_GAP - 4, y + 1, wide, 13, c.strip());
            }
            pen.small(limit, at + LIMIT_GAP, y + 5, c.dim());
            final int[] from = pen.inWindow(at + LIMIT_GAP - 4, y + BAR_H);
            pen.spot("limit", at + LIMIT_GAP - 4, y + 1, wide, 13, () -> this.app.drop(LIMITS.stream().map(most ->
                    ContextMenu.Item.ticked(limitWord(most), "", most == this.sheet.limit, true,
                            () -> this.sheet.limit = most)).toList(), from[0], from[1]));
        }
    }

    private static String limitWord(final int most) {
        return most == 0 ? PagePen.say(YourIqlTexts.NO_LIMIT) : PagePen.say(YourIqlTexts.LIMIT_TO.with(most));
    }

    private int tool(final PagePen pen, final DbLook.Colours c, final String id, final String[] sign, final int colour,
                     final int x, final int y, final Runnable pressed) {
        if (pen.over(x, y + 1, 14, 13)) {
            pen.fill(x, y + 1, 14, 13, c.pick());
        }
        pen.glyph(sign, x + 7 - sign[0].length() / 2, y + 8 - sign.length / 2, colour);
        pen.spot(id, x, y + 1, 14, 13, pressed);
        return x + 15;
    }

    /* A dot in the margin where each statement begins. */
    private void dots(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int h) {
        final String whole = this.sheet.code.text();
        for (final IqlScript.Statement one : this.app.session().statements(whole)) {
            final int line = DbSheet.lineOf(whole, one.start()) - 1 - this.sheet.code.scroll();
            final int at = y + 1 + Math.round((line * ROW_H + ROW_H / 2F) * SCALE) - 1;
            if (line >= 0 && at + 3 < y + h) {
                pen.fill(x + 1, at, 3, 3, c.view());
            }
        }
    }

    // the grid

    private void rows(final PagePen pen, final UiContext ctx, final DbLook.Colours c, final int x, final int y,
                      final int w, final int h) {
        final DbSheet.Answer answer = this.sheet.answer();
        pen.fill(x, y, w, GRID_BAR_H, c.strip());
        pen.fill(x, y, w, 1, c.line());
        final String head = PagePen.say(YourIqlTexts.RESULT_GRID);
        pen.small(head, x + 6, y + 4, c.ink());
        int at = x + 14 + pen.smallW(head);
        final String filter = PagePen.say(YourIqlTexts.FILTER_ROWS);
        final int links = this.linksWide(pen);
        String sought = "";
        if (answer != null && at + pen.smallW(filter) + 50 + links < x + w) {
            pen.small(filter, at, y + 4, c.dim());
            at += pen.smallW(filter) + 5;
            sought = this.app.fields().drawLive(pen, ctx, "rows.filter", "", at, y + 1, Math.min(72, x + w - links - at
                    - 8));
            at += Math.min(72, x + w - links - at - 8) + 8;
        }
        if (answer != null) {
            at = this.link(pen, c, "rows.edit", PagePen.say(YourIqlTexts.EDIT_CELLS), this.editing, at, y, this::edit);
            at = this.link(pen, c, "rows.export", PagePen.say(YourIqlTexts.EXPORT_ROWS), false, at, y,
                    () -> this.app.files().export(answer, this.sheet.name.replaceAll("[^A-Za-z0-9]+", "_")));
            this.link(pen, c, "rows.wrap", PagePen.say(YourIqlTexts.WRAP), this.wrapped, at, y,
                    () -> this.wrapped = !this.wrapped);
        }
        final int body = y + GRID_BAR_H;
        final int note = this.told.isEmpty() ? 0 : 12;
        final int room = h - GRID_BAR_H - note;
        pen.fill(x, body, w, room, c.page());
        if (answer == null) {
            final DbSheet.Done last = this.sheet.log.isEmpty() ? null : this.sheet.log.getFirst();
            final boolean wrong = last != null && !last.ok();
            pen.wrap(wrong ? last.why() : PagePen.say(YourIqlTexts.NO_ROWS_YET), x + 8, body + 8, w - 16,
                    wrong ? c.bad() : c.dim());
        } else {
            this.grid.wrapped(this.wrapped);
            this.grid.cells(this.editing);
            this.grid.draw(pen, c, this.wrapped ? WRAPPED : FACE, answer, DbGrid.found(answer, sought), x, body, w,
                    room);
            this.cell(pen, ctx, answer);
        }
        if (note > 0) {
            pen.fill(x, y + h - note, w, note, c.note());
            pen.small(pen.cut(this.told, w - 12), x + 6, y + h - note + 3, c.noteInk());
        }
    }

    private int linksWide(final PagePen pen) {
        return pen.smallW(PagePen.say(YourIqlTexts.EDIT_CELLS)) + pen.smallW(PagePen.say(YourIqlTexts.EXPORT_ROWS))
                + pen.smallW(PagePen.say(YourIqlTexts.WRAP)) + 24;
    }

    private int link(final PagePen pen, final DbLook.Colours c, final String id, final String words, final boolean on,
                     final int x, final int y, final Runnable pressed) {
        final int wide = pen.smallW(words);
        if (on) {
            pen.fill(x - 3, y + 1, wide + 6, GRID_BAR_H - 2, c.pick());
        }
        pen.small(words, x, y + 4, on ? c.onPick() : c.accent());
        pen.spot(id, x - 3, y, wide + 6, GRID_BAR_H, pressed);
        return x + wide + 10;
    }

    // changing a cell

    /* The table the rows shown came from, by its full name, when each can be told by its key; null otherwise. */
    @Nullable
    private IsmsSchemaPayload.DbTable source() {
        final DbSheet.Answer answer = this.sheet.answer();
        final String table = this.sourceName();
        final IsmsSchemaPayload schema = this.app.session().schema();
        final IsmsSchemaPayload.DbTable found = table == null || schema == null || answer == null ? null
                : DbScripts.table(schema, table);
        return found == null || found.items() || keys(found).isEmpty()
                || keys(found).stream().anyMatch(key -> RowEdit.place(answer.columns(), key) < 0) ? null : found;
    }

    @Nullable
    private String sourceName() {
        final String statement = this.sheet.log.stream().filter(one -> one.ok() && one.statement().toUpperCase(
                Locale.ROOT).startsWith("QUERY")).findFirst().map(DbSheet.Done::statement).orElse("");
        final String table = RowEdit.table(statement);
        return table == null || table.contains(".") ? table : this.app.session().database() + "." + table;
    }

    private static List<String> keys(final IsmsSchemaPayload.DbTable table) {
        final List<String> out = new ArrayList<>();
        for (int i = 0; i < table.columns().size(); i++) {
            if (table.is(i, IsmsSchemaPayload.DbTable.KEY)) {
                out.add(table.columns().get(i));
            }
        }
        return out;
    }

    private void edit() {
        this.editing = !this.editing && this.source() != null;
        this.told = this.editing ? PagePen.say(YourIqlTexts.EDITING) : this.source() == null
                ? PagePen.say(YourIqlTexts.NO_EDIT) : "";
        this.grid.leaveCell();
    }

    /* The cell being changed, as a field over it. */
    private void cell(final PagePen pen, final UiContext ctx, final DbSheet.Answer answer) {
        final int[] box = this.grid.cellBox();
        if (!this.editing || box == null) {
            return;
        }
        final int row = this.grid.row();
        final int column = this.grid.cell();
        this.app.fields().draw(pen, ctx, "cell." + row + "." + column, answer.rows().get(row).get(column), box[0],
                box[1], box[2], typed -> this.change(answer, row, column, typed));
        if (this.grid.cellIsNew()) {
            this.app.fields().enter("cell." + row + "." + column);
        }
    }

    private void change(final DbSheet.Answer answer, final int row, final int column, final String typed) {
        final IsmsSchemaPayload.DbTable table = this.source();
        final List<String> cells = answer.rows().get(row);
        if (table == null || typed.equals(cells.get(column))) {
            return;
        }
        final List<String> types = answer.columns().stream().map(name -> {
            final int at = RowEdit.place(table.columns(), name);
            return at < 0 || at >= table.types().size() ? "TEXT" : table.types().get(at);
        }).toList();
        final List<String> bare = new ArrayList<>();
        for (int i = 0; i < cells.size(); i++) {
            bare.add(asId(types.get(i), cells.get(i)));
        }
        final String statement = RowEdit.update(this.sourceName(), answer.columns(), types, bare, keys(table), column,
                asId(types.get(column), typed));
        this.app.change(this, statement, () -> {
            final List<String> now = new ArrayList<>(cells);
            now.set(column, typed);
            final List<List<String>> rows = new ArrayList<>(answer.rows());
            rows.set(row, now);
            this.sheet.answers.remove(answer);
            this.sheet.answers.add(new DbSheet.Answer(answer.columns(), rows, answer.millis()));
        });
    }

    /** An item's id for the name a player reads it by; any other value as it is. */
    static String asId(final String type, final String cell) {
        final ItemStack stack = type.equalsIgnoreCase("ITEM") ? DbGrid.itemOf(cell) : ItemStack.EMPTY;
        return stack.isEmpty() ? cell : BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    void tell(final String words) {
        this.told = words;
    }

    // what was run

    private void output(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w,
                        final int h) {
        pen.fill(x, y, w, h, c.page());
        pen.fill(x, y, w, 13, c.strip());
        pen.fill(x, y, w, 1, c.line());
        pen.small(PagePen.say(YourIqlTexts.ACTION_OUTPUT), x + 6, y + 4, c.ink());
        final List<DbSheet.Done> log = this.app.session().log();
        final int seen = Math.max(1, (h - 13) / 12);
        this.outputScroll = Math.max(0, Math.min(this.outputScroll, log.size() - seen));
        for (int i = this.outputScroll; i < log.size() && i - this.outputScroll < seen; i++) {
            final DbSheet.Done one = log.get(i);
            final int at = y + 13 + (i - this.outputScroll) * 12;
            if (pen.over(x, at, w, 12)) {
                pen.fill(x, at, w, 12, c.strip());
            }
            pen.fill(x + 5, at + 2, 8, 8, one.ok() ? c.good() : c.bad());
            pen.glyph(one.ok() ? TICK : KnotPaint.CLOSE, x + (one.ok() ? 5 : 6), at + (one.ok() ? 3 : 4), c.page());
            final String when = KnotPaint.when(one.at());
            pen.small(when, x + 18, at + 3, c.dim());
            final int left = x + 26 + pen.smallW(when);
            final String took = PagePen.say(YourIqlTexts.MILLIS.with(one.millis()));
            pen.smallTo(took, x + w - 6, at + 3, c.dim());
            pen.small(pen.cut(one.ok() ? one.statement() : one.why(), x + w - 12 - pen.smallW(took) - left), left,
                    at + 3, one.ok() ? c.ink() : c.bad());
            pen.spot("output." + i, x, at, w, 12, () -> this.app.write(this.sheet, one.statement() + ";"));
        }
        pen.scrolled(x + w - 4, y + 14, h - 15, this.outputScroll, log.size(), seen, to -> this.outputScroll = to);
    }

    void scrolled(final double mx, final double my, final double delta, final boolean sideways) {
        if (this.sheet.code.contains(mx, my)) {
            this.sheet.code.mouseScrolled(mx, my, delta);
        } else if (my >= this.outputTop) {
            this.outputScroll -= (int) Math.signum(delta);
        } else if (this.sheet.answer() != null) {
            this.grid.scroll(delta, sideways);
        }
    }
}

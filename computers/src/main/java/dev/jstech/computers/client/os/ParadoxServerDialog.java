/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.diagram.DataModel;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.tables.TableDrawing;
import dev.jstech.computers.diagram.tables.TableDrawing.State;
import dev.jstech.computers.operation.payload.IsmsSchemaPayload;
import dev.jstech.computers.program.iql.IqlColouring;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/** Shows what a server would run to have all a drawing of tables has, and has it run. */
final class ParadoxServerDialog extends ParadoxDialog {

    private final ParadoxTablesPage page;
    private boolean copyFirst;
    private int scroll;
    private int tables;
    private boolean sending;
    private static final int W = 388;
    private static final int H = 250;
    private static final int LIST_W = 140;
    private static final int ROW_H = 25;
    private static final int ROWS = 4;
    private static final int CODE_H = 142;
    private static final int LINE_H = 12;

    ParadoxServerDialog(final ParadoxTablesPage page) {
        super(page.app(), PagePen.say(ParadoxTableTexts.SEND_TO_SERVER), W, H);
        this.page = page;
        page.app().session().askSchema();
    }

    private List<String> script() {
        return TableDrawing.script(this.page.drawing(), this.page.database(), this.page.there());
    }

    @Override
    void ask(final ParadoxPen pen, final UiContext ctx, final int x, final int y, final int w, final int h) {
        final PagePen page = pen.page();
        final IsmsSchemaPayload schema = this.app().session().schema();
        pen.text(PagePen.say(ParadoxTableTexts.SERVER), x + EDGE, y + 11, page.dim(), ShellPen.SMALL);
        final String network = schema == null ? PagePen.say(ParadoxTableTexts.NO_SERVER)
                : GameText.resolve(schema.network());
        this.dropDown(pen, "server", network, x + 42, y + 8, 120, List.of(new ContextMenu.Item(network, true,
                this.app().session()::askSchema)));
        pen.text(PagePen.say(ParadoxTableTexts.DATABASE), x + 176, y + 11, page.dim(), ShellPen.SMALL);
        this.dropDown(pen, "database", this.page.database(), x + 218, y + 8, 84, schema == null ? List.of()
                : schema.databases().stream().map(one -> new ContextMenu.Item(one.name(), true, () ->
                        this.page.change(() -> this.page.drawing().choose(TableDrawing.DATABASE, one.name()))))
                        .toList());
        pen.section(x + EDGE, y + 31, LIST_W, PagePen.say(ParadoxTableTexts.WHAT_CHANGES), null);
        this.changes(pen, x + EDGE, y + 40);
        final int codeX = x + 160;
        final int codeW = w - 170;
        final List<String> script = this.script();
        pen.section(codeX, y + 31, codeW, PagePen.say(ParadoxTableTexts.AS_IQL), null);
        pen.rect(codeX, y + 40, codeW, CODE_H, page.page());
        pen.rect(codeX, y + 40, 15, CODE_H, page.soft());
        pen.frame(codeX, y + 40, codeW, CODE_H, page.line(), ShellPen.THIN);
        final int rows = (CODE_H - 8) / LINE_H;
        this.scroll = Math.max(0, Math.min(this.scroll, script.size() - rows));
        for (int i = 0; i < Math.min(rows, script.size() - this.scroll); i++) {
            pen.textTo(Integer.toString(i + this.scroll + 1), codeX + 12, y + 45 + i * LINE_H, page.dim(),
                    ShellPen.SMALL);
        }
        ParadoxCode.draw(pen, script, IqlColouring.spans(script), this.scroll, rows, codeX + 20, y + 45, codeW - 24,
                LINE_H);
        page.scrolled(codeX + codeW - 4, y + 41, CODE_H - 2, this.scroll, script.size(), rows,
                to -> this.scroll = to);
        final List<String> said = pen.lines(PagePen.say(script.isEmpty() ? ParadoxTableTexts.NOTHING_TO_SEND
                : ParadoxTableTexts.NO_ROW_LOST), LIST_W - 10);
        pen.rect(x + EDGE, y + 144, LIST_W, 38, pen.colours().goodSoft());
        pen.rect(x + EDGE, y + 144, ShellPen.EDGE, 38, pen.colours().good());
        for (int i = 0; i < Math.min(3, said.size()); i++) {
            pen.text(said.get(i), x + EDGE + 6, y + 149 + i * 10, pen.colours().ink(), ShellPen.SMALL);
        }
        if (this.page.there() != null) {
            pen.tick("copy", x + EDGE, y + 193, PagePen.say(ParadoxTableTexts.COPY_FIRST), this.copyFirst, w - 20,
                    () -> this.copyFirst = !this.copyFirst);
        }
    }

    private void changes(final ParadoxPen pen, final int x, final int y) {
        final PagePen page = pen.page();
        final DataModel there = this.page.there();
        final List<Shape> all = this.page.drawing().of(TableDrawing.TABLE).stream().sorted((one, other) ->
                Integer.compare(rank(one, there), rank(other, there))).toList();
        this.tables = Math.max(0, Math.min(this.tables, all.size() - ROWS));
        for (int i = 0; i < Math.min(ROWS, all.size()); i++) {
            final Shape table = all.get(i + this.tables);
            final State state = TableDrawing.state(table, there);
            final int at = y + i * ROW_H;
            final int colour = state == State.NEW ? pen.colours().good() : state == State.SAME ? page.dim()
                    : pen.colours().warn();
            pen.rect(x, at, LIST_W, 23, page.page());
            pen.frame(x, at, LIST_W, 23, page.line(), ShellPen.THIN);
            pen.rect(x + 5, at + 6, 11, 11, colour);
            pen.glyph(state == State.NEW ? ParadoxSigns.PLUS : state == State.SAME ? ParadoxSigns.SAME
                    : ParadoxSigns.WAVE, x + 8, at + (state == State.NEW ? 9 : 10), pen.colours().paper());
            pen.text(pen.cut(table.says(TableDrawing.NAME), LIST_W - 26, ShellPen.SMALL), x + 22, at + 3.6F,
                    page.ink(), ShellPen.SMALL);
            final int more = TableDrawing.added(table, there).size();
            pen.text(pen.cut(PagePen.say(switch (state) {
                case NEW -> ParadoxTableTexts.NEW_TABLE.text();
                case CHANGED -> more > 0 ? ParadoxTableTexts.MORE_COLUMNS.of(more)
                        : ParadoxTableTexts.MORE_REFERENCES.of(TableDrawing.ruled(table, there).size());
                case SAME -> ParadoxTableTexts.AS_IT_IS.text();
                case DIFFERS -> ParadoxTableTexts.STAYS.text();
            }), LIST_W - 26, ShellPen.SMALL), x + 22, at + 13.2F, page.dim(), ShellPen.SMALL);
        }
        page.scrolled(x + LIST_W + 2, y, ROWS * ROW_H - 2, this.tables, all.size(), ROWS, to -> this.tables = to);
    }

    private static int rank(final Shape table, @Nullable final DataModel there) {
        return switch (TableDrawing.state(table, there)) {
            case NEW -> 0;
            case CHANGED -> 1;
            case DIFFERS -> 2;
            case SAME -> 3;
        };
    }

    @Override
    void scrolled(final int mx, final int my, final double delta) {
        this.scroll -= (int) Math.signum(delta) * 2;
        this.tables -= (int) Math.signum(delta);
    }

    private void send() {
        if (this.sending) {
            return;
        }
        final List<String> all = new ArrayList<>();
        final DataModel there = this.page.there();
        if (this.copyFirst && there != null) {
            all.addAll(copy(there));
        }
        all.addAll(TableDrawing.statements(this.page.drawing(), this.page.database(), there));
        this.sending = true;
        this.run(all, 0);
    }

    /* Everything the database has, in another beside it, called after it and the day. */
    private static List<String> copy(final DataModel there) {
        final String name = there.database() + "_before";
        final List<String> out = new ArrayList<>();
        final DataModel copy = new DataModel(name);
        there.tables().forEach(table -> copy.add(table));
        out.addAll(copy.statements(null));
        there.tables().forEach(table -> out.add("INSERT INTO " + name + "." + table.name() + " QUERY * FROM "
                + there.database() + "." + table.name() + ";"));
        return out;
    }

    /* One after the other, stopping at the first the server refuses. */
    private void run(final List<String> all, final int next) {
        if (next >= all.size()) {
            this.sending = false;
            this.app().tell(PagePen.say(ParadoxTableTexts.SENT));
            this.app().session().askSchema();
            this.close();
            return;
        }
        this.app().session().aside(all.get(next), reply -> {
            if (reply.ok()) {
                this.run(all, next + 1);
            } else {
                this.sending = false;
                this.app().refuse(reply.said());
                this.app().session().askSchema();
                this.close();
            }
        });
    }

    @Override
    void foot(final ParadoxPen pen, final int x, final int y, final int w) {
        pen.page().button("save", x + 8, y + 5, 66, PagePen.say(ParadoxTableTexts.SAVE_AS_IQL), false,
                this.page::saveScript);
        if (this.script().isEmpty()) {
            this.footButton(pen, "ok", x + w - 8, y, PagePen.say(ParadoxTexts.OK), true, this::close);
            return;
        }
        final int left = this.footButton(pen, "send", x + w - 8, y, PagePen.say(ParadoxTexts.SEND), true, this::send);
        this.footButton(pen, "cancel", left, y, PagePen.say(ParadoxTexts.CANCEL), false, this::close);
    }
}

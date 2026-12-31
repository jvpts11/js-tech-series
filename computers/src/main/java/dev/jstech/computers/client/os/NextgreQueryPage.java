/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * A query of the Nextgre Planner Studio: the script with its buttons over it and its snippets beside it, and under it
 * the rows it read with the chosen column of numbers drawn, what was said, and what was run before.
 */
final class NextgreQueryPage {

    private final NextgreStudioApp app;
    private final DbSheet sheet;
    private final DbGrid grid = new DbGrid();
    private Shown shown = Shown.ROWS;
    private int scroll;
    private static final int BAR_H = 17;
    private static final int SCRIPT_H = 104;
    private static final int SNIPPETS_W = 104;
    private static final int LEAST_SCRIPT = 190;
    private static final int TABS_H = 15;
    private static final int CHART_W = 60;
    private static final int CHART_H = 62;
    private static final int CHART_BARS = 5;
    private static final int LINE = 11;
    private static final List<Integer> LIMITS = List.of(100, 500, 1_000, 0);
    private static final DbGrid.Face FACE = new DbGrid.Face(15, 21, true, true, true);
    static final String[] DISK = {"XXXXXX", "X.XX.X", "X....X", "XXXXXX"};
    static final String[] LENS = {".XX....", "X..X...", "X..X...", ".XXX...", "....XX.", ".....XX"};
    static final String[] PLAY = {"X...", "XXX.", "XXXX", "XXX.", "X..."};
    static final String[] STOP = {"XXXXX", "XXXXX", "XXXXX", "XXXXX", "XXXXX"};
    static final String[] BOLT = {"..XX.", ".XX..", "XXXX.", "..X..", ".X..."};

    /** What stands under the script. */
    private enum Shown {
        ROWS(NextgreStudioTexts.DATA_OUTPUT),
        MESSAGES(NextgreStudioTexts.MESSAGES),
        NOTICES(NextgreStudioTexts.NOTICES),
        HISTORY(NextgreStudioTexts.HISTORY_TAB);

        private final TextKey title;

        Shown(final TextKey title) {
            this.title = title;
        }
    }

    NextgreQueryPage(final NextgreStudioApp app, final DbSheet sheet) {
        this.app = app;
        this.sheet = sheet;
        sheet.code.setPalette(DbLook.NEXTGRE_INK).setScale(0.85F).setRowHeight(14);
    }

    DbSheet sheet() {
        return this.sheet;
    }

    /** A run began: its rows are what is looked at. */
    void ran() {
        this.shown = Shown.ROWS;
        this.grid.clear();
        this.scroll = 0;
    }

    void draw(final PagePen pen, final UiContext ctx, final DbLook.Colours c, final int x, final int y, final int w,
              final int h) {
        this.bar(pen, c, x, y, w);
        final int top = y + BAR_H + 1;
        final int script = Math.min(SCRIPT_H, Math.max(50, (h - BAR_H) / 2));
        final int beside = w - SNIPPETS_W >= LEAST_SCRIPT ? SNIPPETS_W : 0;
        this.sheet.code.setVisible(true);
        this.sheet.code.setBounds(x, top, w - beside, script);
        this.sheet.code.render(pen.graphics(), ctx);
        if (beside > 0) {
            this.snippets(pen, c, x + w - beside, top, beside, script);
        }
        final int under = top + script;
        pen.fill(x, under, w, TABS_H, c.strip());
        pen.fill(x, under, w, 1, c.line());
        int at = x + 4;
        for (final Shown one : Shown.values()) {
            final String title = PagePen.say(one.title);
            final int wide = pen.smallW(title) + 8;
            pen.small(title, at + 4, under + 5, one == this.shown ? c.ink() : c.dim());
            if (one == this.shown) {
                pen.fill(at, under + TABS_H - 2, wide, 2, c.accent());
            }
            pen.spot("shown." + one.name().toLowerCase(Locale.ROOT), at, under, wide, TABS_H, () -> {
                this.shown = one;
                this.scroll = 0;
            });
            at += wide + 4;
        }
        final DbSheet.Answer answer = this.sheet.answer();
        if (answer != null && this.shown == Shown.ROWS) {
            final String csv = PagePen.say(NextgreStudioTexts.AS_CSV);
            pen.smallTo(csv, x + w - 8, under + 5, c.accent());
            pen.spot("csv", x + w - 12 - pen.smallW(csv), under, pen.smallW(csv) + 8, TABS_H,
                    () -> this.app.files().export(answer, this.sheet.name.replaceAll("[^A-Za-z0-9]+", "_")));
        }
        final int body = under + TABS_H;
        switch (this.shown) {
            case ROWS -> this.rows(pen, c, answer, x, body, w, y + h - body);
            case MESSAGES -> this.lines(pen, c, this.sheet.said, x, body, w, y + h - body);
            case NOTICES -> this.lines(pen, c, this.notices(), x, body, w, y + h - body);
            case HISTORY -> this.history(pen, c, x, body, w, y + h - body);
        }
    }

    private void bar(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w) {
        pen.fill(x, y, w, BAR_H, c.page());
        pen.fill(x, y + BAR_H, w, 1, c.line());
        int at = x + 5;
        at = this.tool(pen, c, "open", KnotHubLook.FOLDER, c.dim(), at, y, this.app::openScript);
        at = this.tool(pen, c, "save", DISK, c.dim(), at, y, () -> this.app.files().save(this.sheet, false));
        at = gap(pen, c, at, y);
        at = this.tool(pen, c, "find", LENS, c.dim(), at, y, () -> this.app.find(this.sheet));
        at = gap(pen, c, at, y);
        final boolean running = this.sheet.run != null;
        at = this.tool(pen, c, "run", PLAY, running ? c.faint() : c.good(), at, y, () -> this.app.run(this));
        at = this.tool(pen, c, "stop", STOP, running ? c.bad() : c.faint(), at, y,
                () -> this.app.session().stop(this.sheet));
        at = gap(pen, c, at, y);
        at = this.tool(pen, c, "plan", BOLT, c.accent(), at, y, () -> this.app.explain(this.sheet, false));
        at += this.worded(pen, c, "explain", PagePen.say(NextgreStudioTexts.EXPLAIN), at + 2, y,
                () -> this.app.explain(this.sheet, false)) + 5;
        at += this.worded(pen, c, "analyze", PagePen.say(NextgreStudioTexts.EXPLAIN_ANALYZE), at + 1, y,
                () -> this.app.explain(this.sheet, true)) + 5;
        final String limit = limitWord(this.sheet.limit);
        final int wide = pen.smallW(limit) + 18;
        if (x + w - wide - 4 > at) {
            final int lx = x + w - wide - 4;
            if (pen.over(lx, y + 2, wide, 13)) {
                pen.fill(lx, y + 2, wide, 13, c.strip());
            }
            pen.small(limit, lx + 4, y + 5, c.dim());
            pen.glyph(KnotPaint.OPENS, lx + wide - 9, y + 7, c.dim());
            final int[] from = pen.inWindow(lx, y + BAR_H);
            pen.spot("limit", lx, y + 2, wide, 13, () -> this.app.drop(LIMITS.stream().map(most ->
                    ContextMenu.Item.ticked(limitWord(most), "", most == this.sheet.limit, true,
                            () -> this.sheet.limit = most)).toList(), from[0], from[1]));
        }
    }

    private static String limitWord(final int most) {
        return most == 0 ? PagePen.say(NextgreStudioTexts.NO_LIMIT) : PagePen.say(NextgreStudioTexts.LIMIT.with(most));
    }

    private int tool(final PagePen pen, final DbLook.Colours c, final String id, final String[] sign, final int colour,
                     final int x, final int y, final Runnable pressed) {
        pen.fill(x, y + 2, 15, 13, pen.over(x, y + 2, 15, 13) ? c.pick() : c.side());
        pen.outline(x, y + 2, 15, 13, c.line());
        pen.glyph(sign, x + (15 - sign[0].length()) / 2, y + 2 + (13 - sign.length) / 2, colour);
        pen.spot(id, x, y + 2, 15, 13, pressed);
        return x + 17;
    }

    private int worded(final PagePen pen, final DbLook.Colours c, final String id, final String words, final int x,
                       final int y, final Runnable pressed) {
        final int wide = pen.smallW(words) + 10;
        pen.fill(x, y + 2, wide, 13, pen.over(x, y + 2, wide, 13) ? c.pick() : c.side());
        pen.outline(x, y + 2, wide, 13, c.line());
        pen.smallMid(words, x + wide / 2, y + 5, c.ink());
        pen.spot(id, x, y + 2, wide, 13, pressed);
        return wide;
    }

    private static int gap(final PagePen pen, final DbLook.Colours c, final int x, final int y) {
        pen.fill(x + 1, y + 3, 1, 11, c.line());
        return x + 6;
    }

    private void snippets(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w,
                          final int h) {
        pen.fill(x, y, w, h, c.side());
        pen.fill(x, y, 1, h, c.line());
        DbGrid.Tiny.draw(pen, PagePen.say(NextgreStudioTexts.SNIPPETS), x + 6, y + 6, c.dim());
        int at = y + 16;
        for (final NextgreStudioApp.Snippet one : this.app.snippets()) {
            if (at + 13 > y + h - 13) {
                break;
            }
            if (pen.over(x + 1, at, w - 1, 13)) {
                pen.fill(x + 1, at, w - 1, 13, c.pick());
            }
            pen.small(pen.cut(one.name(), w - 12), x + 6, at + 3, c.ink());
            pen.spot("snippet." + one.name(), x, at, w, 13, () -> this.app.insert(this.sheet, one));
            at += 13;
        }
        pen.small(PagePen.say(NextgreStudioTexts.NEW_SNIPPET), x + 6, at + 3, c.accent());
        pen.spot("snippet.new", x, at, w, 13, this.app::newSnippet);
    }

    private void rows(final PagePen pen, final DbLook.Colours c, @Nullable final DbSheet.Answer answer, final int x,
                      final int y, final int w, final int h) {
        pen.fill(x, y, w, h, c.page());
        if (answer == null) {
            final boolean failed = this.sheet.said.stream().anyMatch(one -> !one.ok());
            if (failed) {
                this.lines(pen, c, this.sheet.said, x, y, w, h);
            } else if (this.sheet.run == null) {
                pen.wrap(PagePen.say(NextgreStudioTexts.NOTHING_YET), x + 10, y + 10, w - 20, c.dim());
            }
            return;
        }
        final int used = this.grid.draw(pen, c, FACE, answer, DbGrid.found(answer, ""), x, y, w, h);
        if (answer.rows().isEmpty()) {
            pen.small(PagePen.say(NextgreStudioTexts.NO_ROWS), x + 28, y + 28, c.dim());
        }
        final int column = this.grid.chart(answer);
        if (column >= 0 && w - used >= CHART_W + 12 && h >= CHART_H + 24 && answer.rows().size() > 1) {
            this.chart(pen, c, answer, column, x + Math.max(used + 6, w - CHART_W - 14), y + 23);
        }
    }

    /* The chosen column's first numbers, drawn as bars beside the rows. */
    private void chart(final PagePen pen, final DbLook.Colours c, final DbSheet.Answer answer, final int column,
                       final int x, final int y) {
        pen.fill(x, y, CHART_W, CHART_H, PagePen.mix(c.page(), c.accent(), 0.06));
        final String name = answer.columns().get(column);
        DbGrid.Tiny.draw(pen, name, x + CHART_W - 4 - DbGrid.Tiny.width(pen, name), y + 3, c.dim());
        final List<Double> values = answer.rows().stream().limit(CHART_BARS).map(row -> Math.abs(DbGrid.number(
                column < row.size() ? row.get(column) : ""))).toList();
        final double most = Math.max(1.0, values.stream().mapToDouble(Double::doubleValue).max().orElse(1.0));
        for (int i = 0; i < values.size(); i++) {
            final int tall = 1 + (int) Math.round(values.get(i) / most * 48);
            pen.fill(x + 4 + i * 11, y + 59 - tall, 8, tall, c.accent());
        }
    }

    /* What the network said it set going, apart from how each statement went. */
    private List<DbSheet.Said> notices() {
        return this.sheet.said.stream().filter(DbSheet.Said::ok).toList();
    }

    private void lines(final PagePen pen, final DbLook.Colours c, final List<DbSheet.Said> said, final int x,
                       final int y, final int w, final int h) {
        pen.fill(x, y, w, h, c.page());
        if (said.isEmpty()) {
            pen.small(PagePen.say(NextgreStudioTexts.NO_NOTICES), x + 10, y + 10, c.dim());
            return;
        }
        final List<Object[]> all = new ArrayList<>();
        said.forEach(one -> one.words().lines().forEach(line -> pen.lines(line, w - 20).forEach(part ->
                all.add(new Object[] {part, one.ok()}))));
        final int seen = Math.max(1, (h - 8) / LINE);
        this.scroll = Math.max(0, Math.min(this.scroll, all.size() - seen));
        for (int i = this.scroll; i < all.size() && i - this.scroll < seen; i++) {
            pen.small((String) all.get(i)[0], x + 10, y + 6 + (i - this.scroll) * LINE,
                    (Boolean) all.get(i)[1] ? c.ink() : c.bad());
        }
        pen.scrolled(x + w - 4, y + 1, h - 2, this.scroll, all.size(), seen, to -> this.scroll = to);
    }

    private void history(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w,
                         final int h) {
        pen.fill(x, y, w, h, c.page());
        final List<DbSheet.Done> log = this.sheet.log;
        final int seen = Math.max(1, h / 14);
        this.scroll = Math.max(0, Math.min(this.scroll, log.size() - seen));
        for (int i = this.scroll; i < log.size() && i - this.scroll < seen; i++) {
            final DbSheet.Done one = log.get(i);
            final int at = y + (i - this.scroll) * 14;
            if (pen.over(x, at, w, 14)) {
                pen.fill(x, at, w, 14, c.side());
            }
            pen.fill(x + 6, at + 5, 4, 4, one.ok() ? c.good() : c.bad());
            final String when = PagePen.say(NextgreStudioTexts.WENT.with(KnotPaint.when(one.at()), one.millis()));
            pen.small(pen.cut(one.statement(), w - 34 - pen.smallW(when)), x + 16, at + 4, c.ink());
            pen.smallTo(when, x + w - 8, at + 4, c.dim());
            pen.spot("again." + i, x, at, w, 14, () -> this.app.insert(this.sheet, new NextgreStudioApp.Snippet(
                    "", one.statement() + ";", "")));
        }
        pen.scrolled(x + w - 4, y + 1, h - 2, this.scroll, log.size(), seen, to -> this.scroll = to);
    }

    void scrolled(final double mx, final double my, final double delta, final boolean sideways) {
        if (this.sheet.code.contains(mx, my)) {
            this.sheet.code.mouseScrolled(mx, my, delta);
        } else if (this.shown == Shown.ROWS && this.sheet.answer() != null) {
            this.grid.scroll(delta, sideways);
        } else {
            this.scroll = Math.max(0, this.scroll - (int) Math.signum(delta) * 3);
        }
    }
}

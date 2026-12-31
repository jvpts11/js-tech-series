/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.engine.nextgre.NextgrePlanView;
import dev.jstech.computers.operation.payload.IsmsSchemaPayload;
import dev.jstech.computers.operation.payload.NextgreStudioPayload;
import dev.jstech.core.text.TextKey;
import java.util.List;

/** The Planner Studio's first tab: what the engine holds in a few numbers, and how its last plans went. */
final class NextgreDashboard {

    private final NextgreStudioApp app;
    private static final int TILE_H = 34;
    private static final int TILES = 5;
    private static final int PLANS = 9;
    private static final int ROW_H = 13;

    NextgreDashboard(final NextgreStudioApp app) {
        this.app = app;
    }

    void draw(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w, final int h) {
        pen.fill(x, y, w, h, c.page());
        final IsmsSchemaPayload schema = this.app.session().schema();
        final NextgreStudioPayload data = this.app.data();
        final int databases = schema == null ? 0 : (int) (schema.databases().stream().filter(one -> !one.name()
                .equalsIgnoreCase(DbSession.MASTER)).count() + 1);
        final int tables = schema == null ? 0 : schema.databases().stream().mapToInt(one -> one.tables().size()).sum();
        final int each = (w - 8 - (TILES - 1) * 5 - 8) / TILES;
        int at = x + 8;
        at = tile(pen, c, NextgreStudioTexts.TILE_DATABASES, databases, c.database(), at, y + 8, each);
        at = tile(pen, c, NextgreStudioTexts.TILE_TABLES, tables, c.table(), at, y + 8, each);
        at = tile(pen, c, NextgreStudioTexts.TILE_SESSIONS, this.app.roles().size(), c.role(), at, y + 8, each);
        at = tile(pen, c, NextgreStudioTexts.TILE_JOBS, schema == null ? 0 : schema.jobs().size(), c.job(), at, y + 8,
                each);
        tile(pen, c, NextgreStudioTexts.TILE_PLANS, data == null ? 0 : data.history().size(), c.engine(), at, y + 8,
                each);
        final int top = y + TILE_H + 18;
        final int half = Math.max(150, w * 3 / 5);
        this.plans(pen, c, data == null ? List.of() : data.history(), x + 8, top, half - 12);
        final int beside = x + half + 4;
        pen.fill(beside - 6, top, 1, y + h - top - 8, c.line());
        pen.strong(PagePen.say(NextgreStudioTexts.WHO_IS_ON), beside, top, c.ink());
        int line = top + 13;
        for (final String one : this.app.roles()) {
            if (line + 10 > y + h) {
                break;
            }
            pen.glyph(DbTree.sign(DbTree.Kind.ROLE), beside, line + 1, c.role());
            pen.small(pen.cut(one, x + w - beside - 20), beside + 11, line, c.ink());
            line += 11;
        }
    }

    private static int tile(final PagePen pen, final DbLook.Colours c, final TextKey name, final int many,
                            final int colour, final int x, final int y, final int w) {
        pen.fill(x, y, w, TILE_H, c.side());
        pen.fill(x, y, w, 2, colour);
        pen.outline(x, y, w, TILE_H, c.line());
        pen.headline(Integer.toString(many), x + 7, y + 8, c.ink());
        DbGrid.Tiny.draw(pen, pen.cut(PagePen.say(name), Math.round((w - 10) * 1.25F)), x + 7, y + 24, c.dim());
        return x + w + 5;
    }

    /* Each of the last plans: its statement, and two bars, what it was reckoned to take and what it took. */
    private void plans(final PagePen pen, final DbLook.Colours c, final List<NextgreStudioPayload.HistoryRow> history,
                       final int x, final int y, final int w) {
        pen.strong(PagePen.say(NextgreStudioTexts.LAST_PLANS), x, y, c.ink());
        final String told = PagePen.say(NextgreStudioTexts.EST_AND_TOOK);
        if (DbGrid.Tiny.width(pen, told) + pen.strongW(PagePen.say(NextgreStudioTexts.LAST_PLANS)) + 8 <= w) {
            DbGrid.Tiny.draw(pen, told, x + w - DbGrid.Tiny.width(pen, told), y + 1, c.dim());
        }
        if (history.isEmpty()) {
            pen.wrap(PagePen.say(NextgreStudioTexts.NO_HISTORY), x, y + 14, w, c.dim());
            return;
        }
        final List<NextgreStudioPayload.HistoryRow> last = history.stream().limit(PLANS).toList();
        final long most = Math.max(1L, last.stream().mapToLong(row -> Math.max(row.cost(), row.executionTicks())).max()
                .orElse(1L));
        final int bars = w / 2;
        int at = y + 13;
        for (final NextgreStudioPayload.HistoryRow row : last) {
            if (pen.over(x - 4, at - 2, w + 8, ROW_H)) {
                pen.fill(x - 4, at - 2, w + 8, ROW_H, c.strip());
            }
            pen.small(pen.cut(NextgrePlanPage.bare(row.statement()), w - bars - 8), x, at, c.ink());
            final int left = x + w - bars;
            pen.fill(left, at, (int) (bars * Math.max(0L, row.cost()) / most), 3, c.link());
            pen.fill(left, at + 4, (int) (bars * Math.max(0L, row.executionTicks()) / most), 3,
                    row.state() == NextgrePlanView.FAILED ? c.bad() : c.good());
            pen.spot("last." + row.id(), x - 4, at - 2, w + 8, ROW_H, () -> this.app.openPlan(row.id()));
            at += ROW_H;
        }
    }
}

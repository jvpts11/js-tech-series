/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.knot.KnotPath;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Entry;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Head;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Matter;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Said;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import java.util.List;

/** What is asked of a repository on a KnotHub: its issues, the branches asked to come in, and what is said of each. */
final class KnotHubMatters {

    private final KnotHubPage page;
    private static final String NEW = "new.matter";
    private static final String BRANCH = "branch";
    private static final int ROW_H = 25;

    KnotHubMatters(final KnotHubPage page) {
        this.page = page;
    }

    int draw(final PagePen pen, final UiContext ctx, final KnotPath path, final int x, final int y, final int w) {
        final Head head = this.page.page().head().orElse(null);
        if (head == null) {
            return y;
        }
        final int top = KnotHubHead.draw(this.page, pen, head, path.page(), x, y, w) + 8;
        final boolean merges = path.page() == KnotPath.Page.MERGES || path.page() == KnotPath.Page.MERGE;
        return path.number() > 0 ? this.one(pen, ctx, head, x + 12, top, w - 24)
                : this.all(pen, ctx, head, merges, x + 12, top, w - 24);
    }

    private int all(final PagePen pen, final UiContext ctx, final Head head, final boolean merges, final int x,
                    final int y, final int w) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        final List<Matter> matters = this.page.page().matters();
        final boolean canAsk = !merges || !this.page.page().entries().isEmpty();
        if (canAsk) {
            final String words = GameText.resolve(merges ? KnotHubTexts.NEW_MERGE : KnotHubTexts.NEW_ISSUE);
            KnotHubLook.button(pen, NEW, x + w - pen.smallW(words) - 16, y, 0, words, true,
                    () -> this.page.toggle(NEW));
        }
        pen.title(GameText.resolve(merges ? KnotHubTexts.MERGES : KnotHubTexts.ISSUES), x, y + 3, c.ink());
        int at = y + 20;
        if (canAsk && this.page.opened(NEW)) {
            at = (merges ? this.newMerge(pen, ctx, head, x, at, w) : this.newIssue(pen, ctx, x, at, w)) + 8;
        }
        if (matters.isEmpty()) {
            return pen.wrap(GameText.resolve(merges ? KnotHubTexts.NO_MERGES : KnotHubTexts.NO_ISSUES), x, at + 2, w,
                    c.dim());
        }
        for (final Matter one : matters) {
            at = row(this.page, pen, one, head.path(), merges, false, x, at, w);
        }
        return at;
    }

    /** An issue or a merge in a list, which leads to its page; where the next goes. */
    static int row(final KnotHubPage page, final PagePen pen, final Matter one, final String path, final boolean merge,
                   final boolean whose, final int x, final int y, final int w) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        if (pen.over(x, y, w, ROW_H)) {
            pen.fill(x, y, w, ROW_H, c.head());
        }
        pen.fill(x, y, w, 1, c.line());
        pen.glyph(merge ? KnotPaint.BRANCH : KnotHubLook.RING, x + 4, y + (merge ? 5 : 7), state(c, one.state()));
        final String said = one.said() == 0 ? "" : Integer.toString(one.said());
        pen.strong(pen.cut(whose ? path + "  " + one.title() : one.title(), w - 40), x + 16, y + 5, c.ink());
        pen.small(pen.cut(GameText.resolve(KnotHubTexts.OPENED.with(one.number(), one.author(),
                KnotPaint.when(one.at()))), w - 40), x + 16, y + 15, c.dim());
        pen.smallTo(said, x + w - 6, y + 9, c.dim());
        pen.spot("matter." + one.number(), x, y, w, ROW_H, () -> page.go(KnotHubPage.to(path,
                merge ? "merges" : "issues", Integer.toString(one.number()))));
        return y + ROW_H;
    }

    private static int state(final KnotHubLook.Colours c, final int state) {
        return state == Matter.OPEN ? c.green() : state == Matter.MERGED ? c.violet() : c.red();
    }

    private int newIssue(final PagePen pen, final UiContext ctx, final int x, final int y, final int w) {
        KnotHubLook.box(pen, x, y, w, 96, 0);
        this.page.field(pen, ctx, "title", KnotHubTexts.TITLE, "", x + 8, y + 7, w - 16, 80);
        this.page.words(pen, ctx, KnotHubTexts.WORDS, x + 8, y + 25, w - 16, 48);
        KnotHubLook.button(pen, "issue.make", x + w - 78, y + 77, 70, GameText.resolve(KnotHubTexts.NEW_ISSUE), true,
                () -> this.page.ask(KnotHubPayload.Action.ISSUE, this.page.typed("title"), this.page.written()));
        return y + 96;
    }

    private int newMerge(final PagePen pen, final UiContext ctx, final Head head, final int x, final int y,
                         final int w) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        final List<Entry> branches = this.page.page().entries();
        final int tall = 58 + branches.size() * 13;
        KnotHubLook.box(pen, x, y, w, tall, 0);
        this.page.field(pen, ctx, "title", KnotHubTexts.TITLE, "", x + 8, y + 7, w - 16, 80);
        pen.small(GameText.resolve(KnotHubTexts.WHICH), x + 8, y + 27, c.dim());
        int at = y + 38;
        final Entry picked = this.picked(branches);
        for (final Entry one : branches) {
            final String words = GameText.resolve(KnotHubTexts.OF.with(one.name(), one.title()));
            KnotHubLook.tick(pen, BRANCH + "." + one.title() + ":" + one.name(), x + 9, at, words, one == picked,
                    () -> branches.forEach(other -> this.page.tick(mark(other), other == one)));
            at += 13;
        }
        KnotHubLook.button(pen, "merge.ask", x + w - 58, y + tall - 18, 50, GameText.resolve(KnotHubTexts.ASK_IT), true,
                () -> this.page.ask(KnotHubPayload.Action.ASK, this.page.typed("title"), picked.title(), picked.name(),
                        head.branches().contains("main") ? "main" : head.branches().getFirst()));
        return y + tall;
    }

    private Entry picked(final List<Entry> branches) {
        return branches.stream().filter(one -> this.page.ticked(mark(one), false)).findFirst()
                .orElse(branches.getFirst());
    }

    private static String mark(final Entry branch) {
        return BRANCH + "." + branch.title() + ":" + branch.name();
    }

    private int one(final PagePen pen, final UiContext ctx, final Head head, final int x, final int y, final int w) {
        final List<Matter> matters = this.page.page().matters();
        if (matters.isEmpty()) {
            return y;
        }
        final KnotHubLook.Colours c = KnotHubLook.c();
        final Matter one = matters.getFirst();
        final boolean merge = !one.branch().isEmpty();
        pen.title(pen.cut(one.title(), w - 20), x, y, c.ink());
        final String state = GameText.resolve(one.state() == Matter.OPEN ? KnotHubTexts.OPEN
                : one.state() == Matter.MERGED ? KnotHubTexts.MERGED : KnotHubTexts.CLOSED);
        final int wide = pen.smallW(state) + 10;
        pen.fill(x, y + 13, wide, 12, state(c, one.state()));
        pen.small(state, x + 5, y + 16, c.page());
        pen.small(pen.cut(GameText.resolve(KnotHubTexts.OPENED.with(one.number(), one.author(),
                KnotPaint.when(one.at()))), w - wide - 8), x + wide + 7, y + 16, c.dim());
        int at = y + 31;
        if (merge) {
            pen.glyph(KnotPaint.BRANCH, x + 1, at, c.dim());
            pen.small(pen.cut(GameText.resolve(KnotHubTexts.INTO.with(one.branch().get(1), one.branch().get(0),
                    one.branch().get(2))), w - 14), x + 13, at + 1, c.ink());
            at += 14;
        }
        for (final Said said : this.page.page().said()) {
            at = this.said(pen, said, x, at, w) + 6;
        }
        if (merge) {
            at = this.brings(pen, one, x, at, w);
        }
        this.page.words(pen, ctx, KnotHubTexts.ANSWER, x, at, w, 34);
        at += 38;
        KnotHubLook.button(pen, "say", x + w - 50, at, 50, GameText.resolve(KnotHubTexts.SAY), true, () -> {
            this.page.ask(KnotHubPayload.Action.SAY, Integer.toString(one.number()), this.page.written());
            this.page.forget();
        });
        final boolean mine = head.may(Head.WRITES) || one.author().equalsIgnoreCase(this.page.me());
        if (mine && one.state() != Matter.MERGED) {
            final boolean open = one.state() == Matter.OPEN;
            final String words = GameText.resolve(open ? KnotHubTexts.CLOSE : KnotHubTexts.REOPEN);
            KnotHubLook.button(pen, "close", x + w - 56 - pen.smallW(words) - 16, at, 0, words, false,
                    () -> this.page.ask(open ? KnotHubPayload.Action.CLOSE : KnotHubPayload.Action.REOPEN,
                            Integer.toString(one.number())));
        }
        return merge ? KnotHubCode.compared(pen, this.page.page().compared(), x, at + 22, w) : at + 18;
    }

    private int said(final PagePen pen, final Said said, final int x, final int y, final int w) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        final int lines = said.text().lines().mapToInt(line -> Math.max(1, pen.lines(line, w - 36).size())).sum();
        final int tall = 14 + lines * PagePen.LINE_H + 7;
        this.page.face(pen, said.author(), x, y + 1, 12);
        KnotHubLook.box(pen, x + 18, y, w - 18, tall, 13);
        final int named = pen.strong(said.author(), x + 24, y + 4, c.ink());
        pen.small(KnotPaint.when(said.at()), x + 30 + named, y + 4, c.dim());
        int at = y + 18;
        for (final String line : said.text().lines().toList()) {
            at = line.isEmpty() ? at + PagePen.LINE_H : pen.wrap(line, x + 24, at, w - 36, c.ink());
        }
        return y + tall;
    }

    /* Whether the branch comes in as it is, and the button that brings it. */
    private int brings(final PagePen pen, final Matter one, final int x, final int y, final int w) {
        if (one.state() != Matter.OPEN) {
            return y;
        }
        final KnotHubLook.Colours c = KnotHubLook.c();
        final boolean able = this.page.page().able();
        final boolean may = this.page.page().head().map(head -> head.may(Head.WRITES)).orElse(false);
        final int room = w - 24 - (able && may ? 64 : 0);
        final String words = GameText.resolve(able ? KnotHubTexts.BRINGS : KnotHubTexts.BRINGS_NOT);
        final int tall = Math.max(22, pen.lines(words, room).size() * PagePen.LINE_H + 12);
        pen.fill(x, y, w, tall, able ? c.greenGround() : c.head());
        pen.outline(x, y, w, tall, able ? c.green() : c.line());
        pen.glyph(able ? KnotHubLook.TICK : KnotPaint.CLOSE, x + 7, y + tall / 2 - 3, able ? c.green() : c.red());
        pen.wrap(words, x + 19, y + 7, room, c.ink());
        if (able && may) {
            KnotHubLook.button(pen, "bring", x + w - 62, y + (tall - 14) / 2, 56, GameText.resolve(KnotHubTexts.BRING),
                    true, () -> this.page.ask(KnotHubPayload.Action.BRING, Integer.toString(one.number())));
        }
        return y + tall + 7;
    }
}

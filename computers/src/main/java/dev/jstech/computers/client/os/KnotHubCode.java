/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.knot.KnotPath;
import dev.jstech.computers.operation.payload.KnotStatePayload;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Compared;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Entry;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Head;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Share;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.List;
import net.minecraft.client.Minecraft;

/** A repository's own pages on a KnotHub: its files with what stands beside them, one file, and its commits. */
final class KnotHubCode {

    private final KnotHubPage page;
    private static final String CLONE = "clone";
    private static final String BRANCHES = "branches";
    private static final int SIDE_W = 126;
    private static final int LEAST_FILES = 200;
    private static final int ROW_H = 14;
    private static final int CLONE_W = 160;

    KnotHubCode(final KnotHubPage page) {
        this.page = page;
    }

    int draw(final PagePen pen, final UiContext ctx, final KnotPath path, final int x, final int y, final int w) {
        final Head head = this.page.page().head().orElse(null);
        if (head == null) {
            return y;
        }
        final int top = KnotHubHead.draw(this.page, pen, head, path.page(), x, y, w);
        return switch (path.page()) {
            case FILE -> this.file(pen, head, path, x + 12, top + 8, w - 24);
            case COMMITS -> this.commits(pen, head, x + 12, top + 8, w - 24);
            case COMMIT -> this.commit(pen, x + 12, top + 8, w - 24);
            default -> this.files(pen, head, path, x, top + 8, w);
        };
    }

    private int files(final PagePen pen, final Head head, final KnotPath path, final int x, final int y, final int w) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        final boolean beside = w - 24 - 12 - SIDE_W >= LEAST_FILES;
        final int wide = beside ? w - 24 - 12 - SIDE_W : w - 24;
        final int left = x + 12;
        final int side = beside ? this.beside(pen, head, x + w - 12 - SIDE_W, y) : 0;
        if (head.branch().isEmpty()) {
            return Math.max(side, this.empty(pen, head, left, y, wide));
        }
        final int chooser = this.branch(pen, head, left, y);
        int at = left + chooser + 8;
        at += pen.smallW(this.counted(pen, head.branches().size(), at, y + 4)) + 10;
        final int releases = head.count(Head.RELEASES);
        if (releases > 0 && at + 60 < left + wide - 52) {
            pen.small(GameText.resolve(releases == 1 ? KnotHubTexts.RELEASES_ONE.text()
                    : KnotHubTexts.RELEASES_MANY.with(releases)), at, y + 4, c.dim());
        }
        KnotHubLook.button(pen, CLONE, left + wide - 50, y, 50, "", true, () -> this.page.toggle(CLONE));
        pen.small(GameText.resolve(KnotHubTexts.CODE), left + wide - 40, y + 4, c.page());
        pen.glyph(KnotPaint.OPENS, left + wide - 12, y + 6, c.page());
        int row = y + 19;
        final int boxTop = row;
        pen.fill(left, row, wide, 15, c.head());
        if (head.last().size() == 3) {
            final String who = head.last().getFirst();
            final String many = GameText.resolve(head.count(Head.COMMITS) == 1 ? KnotHubTexts.COMMITS_ONE.text()
                    : KnotHubTexts.COMMITS.with(head.count(Head.COMMITS)));
            this.page.face(pen, who, left + 5, row + 4, 8);
            final int said = left + 23 + pen.strong(who, left + 17, row + 4, c.ink());
            pen.small(pen.cut(head.last().get(1), left + wide - pen.smallW(many) - 14 - said), said, row + 4, c.dim());
            pen.spot("last", said, row, 100, 15, () -> this.page.go(KnotHubPage.to(head.path(), "commit",
                    head.last().get(2))));
            pen.smallTo(many, left + wide - 5, row + 4, c.ink());
            pen.spot("commits", left + wide - pen.smallW(many) - 8, row, pen.smallW(many) + 8, 15,
                    () -> this.page.go(KnotHubPage.to(head.path(), "commits", head.branch())));
        }
        row += 15;
        if (!path.inside().isEmpty()) {
            final int slash = path.inside().lastIndexOf('/');
            row = this.listed(pen, "up", new Entry("..", true, GameText.resolve(KnotHubTexts.UP), -1L), left, row, wide,
                    slash < 0 ? KnotHubPage.to(head.path(), "tree", head.branch())
                            : KnotHubPage.to(head.path(), "tree", head.branch(), path.inside().substring(0, slash)));
        }
        for (final Entry one : this.page.page().entries()) {
            row = this.listed(pen, one.name(), one, left, row, wide, KnotHubPage.to(head.path(),
                    one.folder() ? "tree" : "file", head.branch(), path.inside(), one.name()));
        }
        pen.outline(left, boxTop, wide, row - boxTop, c.line());
        final String text = this.page.page().text();
        if (!text.isEmpty()) {
            final int from = row + 6;
            pen.fill(left, from, wide, 15, c.head());
            pen.fill(left, from + 15, wide, 1, c.line());
            pen.glyph(KnotHubLook.LIST, left + 6, from + 5, c.dim());
            pen.strong("README.md", left + 18, from + 4, c.ink());
            row = from + 23 + KnotHubLook.readme(pen, text.lines().toList(), left + 10, from + 23, wide - 20) + 5;
            pen.outline(left, from, wide, row - from, c.line());
        }
        if (this.page.opened(BRANCHES)) {
            row = Math.max(row, this.pick(pen, head, left, y + 16));
        }
        if (this.page.opened(CLONE)) {
            row = Math.max(row, this.clone(pen, head, left + wide - CLONE_W, y + 16));
        }
        return Math.max(row, side);
    }

    private String counted(final PagePen pen, final int branches, final int x, final int y) {
        final String words = GameText.resolve(branches == 1 ? KnotHubTexts.BRANCHES_ONE.text()
                : KnotHubTexts.BRANCHES.with(branches));
        pen.small(words, x, y, KnotHubLook.c().dim());
        return words;
    }

    private int branch(final PagePen pen, final Head head, final int x, final int y) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        final String name = pen.cut(head.branch(), 90);
        final int wide = Math.max(62, pen.smallW(name) + 32);
        pen.fill(x, y, wide, 14, pen.over(x, y, wide, 14) ? c.count() : c.head());
        pen.outline(x, y, wide, 14, c.line());
        pen.glyph(KnotPaint.BRANCH, x + 5, y + 3, c.dim());
        pen.small(name, x + 17, y + 4, c.ink());
        pen.glyph(KnotPaint.OPENS, x + wide - 10, y + 6, c.dim());
        pen.spot(BRANCHES, x, y, wide, 14, () -> this.page.toggle(BRANCHES));
        return wide;
    }

    private int pick(final PagePen pen, final Head head, final int x, final int y) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        final int h = head.branches().size() * 13 + 4;
        pen.fill(x + 2, y + 2, 120, h, PagePen.mix(c.page(), c.ink(), 0.2));
        KnotHubLook.box(pen, x, y, 120, h, 0);
        int at = y + 2;
        for (final String one : head.branches()) {
            if (pen.over(x, at, 120, 13)) {
                pen.fill(x + 1, at, 118, 13, c.head());
            }
            if (one.equals(head.branch())) {
                pen.glyph(KnotHubLook.TICK, x + 4, at + 4, c.green());
            }
            pen.small(pen.cut(one, 100), x + 15, at + 4, c.ink());
            pen.spot("branch." + one, x, at, 120, 13, () -> this.page.go(KnotHubPage.to(head.path(), "tree", one)));
            at += 13;
        }
        return y + h;
    }

    private int listed(final PagePen pen, final String id, final Entry one, final int x, final int y, final int w,
                       final String to) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        if (pen.over(x, y, w, ROW_H)) {
            pen.fill(x, y, w, ROW_H, c.head());
        }
        pen.fill(x, y, w, 1, c.line());
        pen.glyph(one.folder() ? KnotHubLook.FOLDER : KnotHubLook.FILE, x + 6, y + 5,
                one.folder() ? c.link() : c.dim());
        pen.small(pen.cut(one.name(), 92), x + 19, y + 4, c.ink());
        final String when = one.at() < 0 ? "" : KnotPaint.when(one.at());
        pen.small(pen.cut(one.title(), w - 128 - pen.smallW(when)), x + 118, y + 4, c.dim());
        pen.smallTo(when, x + w - 5, y + 4, c.dim());
        pen.spot("entry." + id, x, y, w, ROW_H, () -> this.page.go(to));
        return y + ROW_H;
    }

    /* The address to clone it by, and the two ways to have it without typing. */
    private int clone(final PagePen pen, final Head head, final int x, final int y) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        pen.fill(x + 2, y + 3, CLONE_W, 62, PagePen.mix(c.page(), c.ink(), 0.2));
        KnotHubLook.box(pen, x, y, CLONE_W, 62, 0);
        pen.spot("clone.box", x, y, CLONE_W, 62, () -> { });
        pen.strong(GameText.resolve(KnotHubTexts.CLONE), x + 8, y + 7, c.ink());
        pen.fill(x + 8, y + 18, CLONE_W - 16, 13, c.head());
        pen.outline(x + 8, y + 18, CLONE_W - 16, 13, c.line());
        pen.small(pen.cut(head.address(), CLONE_W - 34), x + 12, y + 22, c.ink());
        pen.glyph(KnotHubLook.COPY, x + CLONE_W - 17, y + 22, c.link());
        pen.spot("copy", x + 8, y + 18, CLONE_W - 16, 13,
                () -> Minecraft.getInstance().keyboardHandler.setClipboard(head.address()));
        final DesktopState desktop = DesktopScreen.current();
        final boolean knot = desktop != null && desktop.catalogue().byKey(WindowKeys.of(Programs.KNOT)) != null;
        if (knot) {
            KnotHubLook.link(pen, "open.knot", x + 8, y + 37, GameText.resolve(KnotHubTexts.OPEN_WITH_KNOT), false,
                    () -> KnotApp.clone(desktop, head.address()));
        }
        KnotHubLook.link(pen, "download", x + 8, y + (knot ? 49 : 37), GameText.resolve(KnotHubTexts.DOWNLOAD), false,
                () -> this.page.ask(KnotHubPayload.Action.DOWNLOAD, head.branch()));
        return y + 66;
    }

    private int empty(final PagePen pen, final Head head, final int x, final int y, final int w) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        KnotHubLook.box(pen, x, y, w, 82, 0);
        pen.title(GameText.resolve(KnotHubTexts.EMPTY), x + 12, y + 10, c.ink());
        pen.small(pen.cut(GameText.resolve(KnotHubTexts.EMPTY_LINE), w - 24), x + 12, y + 25, c.dim());
        int at = y + 38;
        for (final String line : List.of("knot remote add origin " + head.address(), "knot push origin main")) {
            pen.fill(x + 12, at, w - 24, 13, c.head());
            pen.small(pen.cut(line, w - 34), x + 17, at + 3, c.ink());
            at += 15;
        }
        return y + 88;
    }

    // what stands beside the files

    private int beside(final PagePen pen, final Head head, final int x, final int y) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        pen.strong(GameText.resolve(KnotHubTexts.ABOUT), x, y + 3, c.ink());
        int at = pen.wrap(head.about().isEmpty() ? GameText.resolve(KnotHubTexts.NO_ABOUT) : head.about(), x, y + 14,
                SIDE_W, head.about().isEmpty() ? c.dim() : c.ink()) + 4;
        int across = x;
        for (final String topic : head.topics()) {
            if (across > x && across + pen.smallW(topic) > x + SIDE_W) {
                across = x;
                at += 10;
            }
            across += KnotHubLook.link(pen, "topic." + topic, across, at, topic, false,
                    () -> this.page.go("/?q=" + topic)) + 8;
        }
        at += head.topics().isEmpty() ? 0 : 12;
        if (!this.page.page().said().isEmpty()) {
            final KnotHubPayload.Said latest = this.page.page().said().getFirst();
            at = section(pen, KnotHubTexts.LATEST.text(), x, at);
            pen.fill(x, at, 12, 12, c.greenGround());
            pen.glyph(KnotHubLook.STAR, x + 4, at + 4, c.green());
            KnotHubLook.link(pen, "latest", x + 17, at - 1, latest.tag(), false,
                    () -> this.page.go(KnotHubPage.to(head.path(), "releases")));
            final String when = KnotPaint.when(latest.at());
            pen.small(latest.mirrored() ? GameText.resolve(KnotHubTexts.ON_THE_MIRROR.with(when)) : when, x + 17,
                    at + 8, c.dim());
            at += 20;
        }
        at = section(pen, KnotHubTexts.PEOPLE.text(), x, at);
        if (head.people().isEmpty()) {
            at = pen.wrap(GameText.resolve(KnotHubTexts.EVERYBODY), x, at, SIDE_W, c.dim()) + 4;
        }
        for (final Share one : head.people()) {
            this.page.face(pen, one.name(), x, at, 12);
            KnotHubLook.link(pen, "person." + one.name(), x + 17, at + 3, pen.cut(one.name(), 60), false,
                    () -> this.page.go(KnotHubPage.to(one.name())));
            pen.smallTo(GameText.resolve(one.much() == Share.OWNS ? KnotHubTexts.OWNS : KnotHubTexts.WRITES),
                    x + SIDE_W, at + 3, c.dim());
            at += 15;
        }
        return head.languages().isEmpty() ? at : this.languages(pen, head.languages(), x, at + 2);
    }

    private int languages(final PagePen pen, final List<Share> languages, final int x, final int y) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        int at = section(pen, KnotHubTexts.WRITTEN_IN.text(), x, y);
        int across = 0;
        int said = 0;
        for (final Share one : languages) {
            final int to = Math.min(SIDE_W, said + one.much() * SIDE_W / 100);
            pen.fill(x + said, at, languages.getLast() == one ? SIDE_W - said : to - said, 4, c.language(one.name()));
            said = to;
        }
        at += 8;
        for (final Share one : languages) {
            final String words = GameText.resolve(KnotHubTexts.SHARE.with(one.name(), one.much()));
            final int wide = pen.smallW(words) + 9;
            if (across > 0 && across + wide > SIDE_W) {
                across = 0;
                at += 10;
            }
            pen.fill(x + across, at + 1, 5, 5, c.language(one.name()));
            pen.small(words, x + across + 8, at, c.dim());
            across += wide + 8;
        }
        return at + 12;
    }

    private static int section(final PagePen pen, final Text name, final int x, final int y) {
        pen.fill(x, y, SIDE_W, 1, KnotHubLook.c().line());
        pen.strong(GameText.resolve(name), x, y + 6, KnotHubLook.c().ink());
        return y + 17;
    }

    // one file, and the commits

    private int file(final PagePen pen, final Head head, final KnotPath path, final int x, final int y, final int w) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        int at = x;
        at += KnotHubLook.link(pen, "root", at, y + 4, head.name(), true,
                () -> this.page.go(KnotHubPage.to(head.path(), "tree", head.branch())));
        final String[] parts = path.inside().split("/");
        final StringBuilder inside = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            pen.small("/", at + 2, y + 4, c.dim());
            at += 8;
            inside.append(i == 0 ? "" : "/").append(parts[i]);
            if (i == parts.length - 1) {
                at += pen.strong(parts[i], at, y + 4, c.ink());
            } else {
                final String to = KnotHubPage.to(head.path(), "tree", head.branch(), inside.toString());
                at += KnotHubLook.link(pen, "folder." + i, at, y + 4, parts[i], false, () -> this.page.go(to));
            }
        }
        pen.smallTo(pen.cut(head.branch(), 90), x + w, y + 4, c.dim());
        final List<String> lines = this.page.page().text().lines().map(line -> line.replace("\t", "    ")).toList();
        final int top = y + 16;
        final int tall = 17 + lines.size() * 10 + 6;
        KnotHubLook.box(pen, x, top, w, tall, 15);
        pen.small(GameText.resolve(KnotHubTexts.LINES.with(lines.size(), head.last().isEmpty() ? ""
                : head.last().getFirst())), x + 8, top + 4, c.ink());
        for (int i = 0; i < lines.size(); i++) {
            KnotPaint.number(pen, i + 1, x + 22, top + 16 + i * 10);
            pen.small(pen.cut(lines.get(i), w - 36), x + 30, top + 19 + i * 10, c.ink());
        }
        return top + tall;
    }

    private int commits(final PagePen pen, final Head head, final int x, final int y, final int w) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        final List<KnotStatePayload.Row> rows = this.page.page().commits();
        this.branch(pen, head, x, y);
        final int top = y + 20;
        final int marks = KnotPaint.wide(rows);
        int at = top;
        for (final KnotStatePayload.Row row : rows) {
            if (pen.over(x, at, w, KnotPaint.COMMIT_H)) {
                pen.fill(x, at, w, KnotPaint.COMMIT_H, c.head());
            }
            KnotPaint.branches(pen, row, x, at);
            pen.small(pen.cut(row.title(), w - marks - 60), x + marks, at + 5, c.ink());
            final String by = GameText.resolve(KnotTexts.BY_AT.with(row.author(), KnotPaint.when(row.at())));
            pen.small(by, x + marks, at + 16, c.dim());
            int across = x + marks + pen.smallW(by) + 6;
            for (final KnotStatePayload.Label label : row.labels()) {
                across += KnotPaint.label(pen, label, across, at + 14) + 3;
            }
            pen.smallTo(row.id().substring(0, 7), x + w - 7, at + 10, c.link());
            pen.spot("commit." + row.id(), x, at, w, KnotPaint.COMMIT_H,
                    () -> this.page.go(KnotHubPage.to(head.path(), "commit", row.id())));
            at += KnotPaint.COMMIT_H;
        }
        pen.outline(x, top, w, at - top, c.line());
        return this.page.opened(BRANCHES) ? Math.max(at, this.pick(pen, head, x, y + 16)) : at;
    }

    private int commit(final PagePen pen, final int x, final int y, final int w) {
        final List<KnotStatePayload.Row> rows = this.page.page().commits();
        if (rows.isEmpty()) {
            return y;
        }
        final KnotHubLook.Colours c = KnotHubLook.c();
        final KnotStatePayload.Row row = rows.getFirst();
        int at = y;
        for (final String line : this.page.page().text().lines().toList()) {
            if (at == y) {
                pen.title(pen.cut(line, w - 80), x, at, c.ink());
                at += 12;
            } else {
                at = pen.wrap(line, x, at, w, c.ink());
            }
        }
        this.page.face(pen, row.author(), x, at + 2, 8);
        pen.small(GameText.resolve(KnotTexts.BY_AT.with(row.author(), KnotPaint.when(row.at()))), x + 12, at + 3,
                c.dim());
        pen.smallTo(row.id(), x + w, at + 3, c.dim());
        return compared(pen, this.page.page().compared(), x, at + 16, w);
    }

    /** What changed in some files, each in a box with its lines. */
    static int compared(final PagePen pen, final List<Compared> files, final int x, final int y, final int w) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        int at = y;
        for (final Compared one : files) {
            final int tall = 16 + one.lines().size() * KnotPaint.LINE_H;
            KnotHubLook.box(pen, x, at, w, tall, 15);
            KnotPaint.mark(pen, one.file().kind(), x + 6, at + 4);
            final String much = KnotPaint.counts(one.file().added(), one.file().removed());
            pen.strong(pen.cut(one.file().path(), w - 40 - pen.smallW(much)), x + 19, at + 5, c.ink());
            pen.smallTo(much, x + w - 8, at + 5, c.dim());
            for (int i = 0; i < one.lines().size(); i++) {
                KnotPaint.line(pen, one.lines().get(i), x + 1, at + 16 + i * KnotPaint.LINE_H, w - 2);
            }
            at += tall + 6;
        }
        return at;
    }
}

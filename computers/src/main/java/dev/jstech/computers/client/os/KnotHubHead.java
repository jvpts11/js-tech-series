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
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Head;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.List;

/** The top of every page of a repository on a KnotHub: whose it is, its star and its forks, and its tabs. */
final class KnotHubHead {

    private static final int COUNT_W = 10;

    private KnotHubHead() {
    }

    /** Draws it with the tab of {@code shown} lit; where the page under it begins. */
    static int draw(final KnotHubPage page, final PagePen pen, final Head head, final KnotPath.Page shown, final int x,
                    final int y, final int w) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        final int top = y + 7;
        pen.glyph(KnotPaint.REPOSITORY, x + 12, top, c.dim());
        final int right = x + w - 12;
        final String stars = Integer.toString(head.count(Head.STARS));
        final String forks = Integer.toString(head.count(Head.FORKS));
        final int forkX = right - 54;
        counted(pen, "fork", KnotPaint.BRANCH, forkX, top - 3, GameText.resolve(KnotHubTexts.FORK), forks, c.dim(),
                () -> page.ask(KnotHubPayload.Action.FORK));
        final boolean starred = head.may(Head.STARRED);
        final int starX = forkX - 66;
        counted(pen, "star", KnotHubLook.STAR, starX, top - 3,
                GameText.resolve(starred ? KnotHubTexts.STARRED : KnotHubTexts.STAR), stars,
                starred ? c.orange() : c.dim(), () -> page.ask(KnotHubPayload.Action.STAR));
        int at = x + 23;
        final int room = starX - 60 - at;
        final String owner = head.owner() + " / ";
        final int before = pen.font().width(owner);
        Draw.text(pen.graphics(), pen.font(), owner, at, top - 1, c.link());
        pen.spot("owner", at, top - 3, before, 12, () -> page.go(KnotHubPage.to(head.owner())));
        at += before;
        final String name = pen.cut(head.name(), Math.max(30, room - before));
        final int named = pen.title(name, at, top - 1, c.link());
        pen.spot("repository", at, top - 3, named, 12, () -> page.go(KnotHubPage.to(head.path())));
        at += named + 7;
        KnotHubLook.tag(pen, at, top - 1, GameText.resolve(head.may(Head.OPEN) ? KnotHubTexts.PUBLIC
                : KnotHubTexts.PRIVATE), c.dim());
        if (!head.from().isEmpty()) {
            KnotHubLook.link(pen, "from", x + 23, top + 9, GameText.resolve(KnotHubTexts.FORKED_FROM.with(head.from())),
                    false, () -> page.go(KnotHubPage.to(head.from())));
        }
        // A fork's line about where it came from stands between its name and its tabs.
        final int under = head.from().isEmpty() ? top + 19 : top + 28;
        tabs(page, pen, head, shown, x, under);
        pen.fill(x, under + 12, w, 1, c.line());
        return under + 13;
    }

    private static void tabs(final KnotHubPage page, final PagePen pen, final Head head, final KnotPath.Page shown,
                             final int x, final int y) {
        final KnotPath.Page lit = switch (shown) {
            case ISSUE -> KnotPath.Page.ISSUES;
            case MERGE -> KnotPath.Page.MERGES;
            case ISSUES, MERGES, RELEASES, SETTINGS -> shown;
            default -> KnotPath.Page.CODE;
        };
        int at = x + 12;
        for (final Tab tab : List.of(new Tab(KnotPath.Page.CODE, KnotHubTexts.CODE, "", 0),
                new Tab(KnotPath.Page.ISSUES, KnotHubTexts.ISSUES, "issues", head.count(Head.ISSUES)),
                new Tab(KnotPath.Page.MERGES, KnotHubTexts.MERGES, "merges", head.count(Head.MERGES)),
                new Tab(KnotPath.Page.RELEASES, KnotHubTexts.RELEASES, "releases", head.count(Head.RELEASES)),
                new Tab(KnotPath.Page.SETTINGS, KnotHubTexts.SETTINGS, "settings", 0))) {
            if (tab.page() == KnotPath.Page.SETTINGS && !head.may(Head.OWNS)
                    || tab.page() == KnotPath.Page.ISSUES && !head.may(Head.KEEPS_ISSUES)) {
                continue;
            }
            at = tab(page, pen, head, tab, tab.page() == lit, at, y);
        }
    }

    private static int tab(final KnotHubPage page, final PagePen pen, final Head head, final Tab tab,
                           final boolean lit, final int x, final int y) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        final String words = GameText.resolve(tab.name());
        int wide = pen.smallW(words);
        if (pen.over(x - 4, y - 6, wide + 8, 20)) {
            pen.fill(x - 4, y - 4, wide + 8, 15, c.head());
        }
        pen.small(words, x, y, c.ink());
        if (tab.many() > 0) {
            final String many = Integer.toString(tab.many());
            final int box = Math.max(COUNT_W, pen.smallW(many) + 5);
            pen.fill(x + wide + 4, y - 2, box, 10, c.count());
            pen.smallMid(many, x + wide + 4 + box / 2, y, c.ink());
            wide += box + 4;
        }
        if (lit) {
            pen.fill(x - 4, y + 11, wide + 8, 2, c.tab());
        }
        pen.spot("tab." + (tab.path().isEmpty() ? "code" : tab.path()), x - 4, y - 6, wide + 8, 18,
                () -> page.go(KnotHubPage.to(head.path(), tab.path())));
        return x + wide + 18;
    }

    private static void counted(final PagePen pen, final String id, final String[] sign, final int x, final int y,
                                final String words, final String many, final int colour, final Runnable pressed) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        final int wide = id.equals("star") ? 62 : 54;
        pen.fill(x, y, wide, 13, pen.over(x, y, wide, 13) ? c.count() : c.head());
        pen.outline(x, y, wide, 13, c.line());
        pen.glyph(sign, x + 5, y + (sign == KnotPaint.BRANCH ? 3 : 5), colour);
        pen.small(pen.cut(words, wide - 28), x + 15, y + 4, c.ink());
        pen.smallTo(many, x + wide - 4, y + 4, c.ink());
        pen.spot(id, x, y, wide, 13, pressed);
    }

    private record Tab(KnotPath.Page page, TextKey name, String path, int many) {
    }
}

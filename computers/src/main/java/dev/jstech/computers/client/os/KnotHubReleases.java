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
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Said;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Share;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;

/** A repository's versions given out, and what its owner sets of it, on a KnotHub. */
final class KnotHubReleases {

    private final KnotHubPage page;
    private static final String NEW = "new.release";
    private static final String DROP = "drop";

    KnotHubReleases(final KnotHubPage page) {
        this.page = page;
    }

    int draw(final PagePen pen, final UiContext ctx, final KnotPath path, final int x, final int y, final int w) {
        final Head head = this.page.page().head().orElse(null);
        if (head == null) {
            return y;
        }
        final int top = KnotHubHead.draw(this.page, pen, head, path.page(), x, y, w) + 8;
        return path.page() == KnotPath.Page.SETTINGS ? this.settings(pen, ctx, head, x + 12, top, w - 24)
                : this.releases(pen, ctx, head, x + 12, top, w - 24);
    }

    private int releases(final PagePen pen, final UiContext ctx, final Head head, final int x, final int y,
                         final int w) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        pen.title(GameText.resolve(KnotHubTexts.RELEASES), x, y + 3, c.ink());
        final boolean may = head.may(Head.WRITES) && !head.branches().isEmpty();
        if (may) {
            final String words = GameText.resolve(KnotHubTexts.NEW_RELEASE);
            KnotHubLook.button(pen, NEW, x + w - pen.smallW(words) - 16, y, 0, words, true,
                    () -> this.page.toggle(NEW));
        }
        int at = y + 20;
        if (may && this.page.opened(NEW)) {
            at = this.form(pen, ctx, head, x, at, w) + 8;
        }
        if (this.page.page().said().isEmpty()) {
            pen.small(GameText.resolve(KnotHubTexts.NO_RELEASES), x, at + 2, c.dim());
            return at + 14;
        }
        for (final Said one : this.page.page().said()) {
            pen.fill(x, at, w, 1, c.line());
            pen.fill(x, at + 7, 12, 12, c.greenGround());
            pen.glyph(KnotHubLook.STAR, x + 4, at + 11, c.green());
            final int named = pen.title(one.tag(), x + 18, at + 6, c.ink());
            if (one.mirrored()) {
                KnotHubLook.tag(pen, x + 25 + named, at + 6, GameText.resolve(KnotHubTexts.MIRRORED), c.green());
            }
            pen.small(GameText.resolve(KnotHubTexts.GIVEN.with(one.author(), KnotPaint.when(one.at()))), x + 18,
                    at + 17, c.dim());
            at += 28;
            for (final String line : one.text().lines().toList()) {
                at = line.isEmpty() ? at + PagePen.LINE_H : pen.wrap(line, x + 18, at, w - 24, c.ink());
            }
            at += 8;
        }
        return at;
    }

    private int form(final PagePen pen, final UiContext ctx, final Head head, final int x, final int y, final int w) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        KnotHubLook.box(pen, x, y, w, 118, 0);
        pen.small(GameText.resolve(KnotHubTexts.VERSION), x + 8, y + 11, c.ink());
        this.page.field(pen, ctx, "tag", null, "", x + 60, y + 7, 90, 24);
        this.page.words(pen, ctx, KnotHubTexts.NOTES, x + 8, y + 26, w - 16, 42);
        final boolean mirror = this.page.ticked("mirror", true);
        KnotHubLook.tick(pen, "mirror", x + 8, y + 75, GameText.resolve(KnotHubTexts.TO_THE_MIRROR), mirror,
                () -> this.page.tick("mirror", !mirror));
        pen.small(pen.cut(GameText.resolve(KnotHubTexts.TO_THE_MIRROR_LINE), w - 32), x + 23, y + 87, c.dim());
        KnotHubLook.button(pen, "release", x + w - 68, y + 99, 60, GameText.resolve(KnotHubTexts.RELEASE_IT), true,
                () -> {
                    this.page.ask(KnotHubPayload.Action.RELEASE, this.page.typed("tag"), this.page.written(),
                            head.branch(), KnotHubPeople.said(mirror));
                    this.page.toggle(NEW);
                });
        return y + 118;
    }

    private int settings(final PagePen pen, final UiContext ctx, final Head head, final int x, final int y,
                         final int w) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        pen.strong(GameText.resolve(KnotHubTexts.WHAT_FOR), x, y, c.ink());
        this.page.field(pen, ctx, "for", null, head.about(), x, y + 11, w, 120);
        pen.strong(GameText.resolve(KnotHubTexts.TOPICS), x, y + 32, c.ink());
        this.page.field(pen, ctx, "topics", null, String.join(" ", head.topics()), x, y + 43, w, 120);
        final boolean open = this.page.ticked("public", head.may(Head.OPEN));
        final boolean issues = this.page.ticked("issues", head.may(Head.KEEPS_ISSUES));
        final boolean forks = this.page.ticked("forks", head.may(Head.LETS_FORK));
        KnotHubLook.tick(pen, "public", x, y + 65, GameText.resolve(KnotHubTexts.PUBLIC_LINE), open,
                () -> this.page.tick("public", !open));
        KnotHubLook.tick(pen, "issues", x, y + 79, GameText.resolve(KnotHubTexts.WITH_ISSUES), issues,
                () -> this.page.tick("issues", !issues));
        KnotHubLook.tick(pen, "forks", x, y + 93, GameText.resolve(KnotHubTexts.WITH_FORKS), forks,
                () -> this.page.tick("forks", !forks));
        KnotHubLook.button(pen, "set", x + w - 50, y + 90, 50, GameText.resolve(KnotHubTexts.SAVE), true,
                () -> this.page.ask(KnotHubPayload.Action.SET, this.page.typed("for"), this.page.typed("topics"),
                        KnotHubPeople.said(open), KnotHubPeople.said(issues), KnotHubPeople.said(forks)));
        int at = y + 112;
        pen.fill(x, at, w, 1, c.line());
        pen.strong(GameText.resolve(KnotHubTexts.WHO_WRITES), x, at + 8, c.ink());
        at += 20;
        for (final Share one : head.people()) {
            this.page.face(pen, one.name(), x, at, 12);
            pen.small(one.name(), x + 17, at + 3, c.ink());
            if (one.much() == Share.OWNS) {
                pen.smallTo(GameText.resolve(KnotHubTexts.OWNS), x + w, at + 3, c.dim());
            } else {
                final String words = GameText.resolve(KnotHubTexts.LET_NOT);
                KnotHubLook.link(pen, "let.not." + one.name(), x + w - pen.smallW(words), at + 3, words, false,
                        () -> this.page.ask(KnotHubPayload.Action.LET, one.name(), "0"));
            }
            at += 15;
        }
        this.page.field(pen, ctx, "player", KnotHubTexts.PLAYER, "", x, at + 2, 110, 16);
        KnotHubLook.button(pen, "let", x + 116, at + 2, 0, GameText.resolve(KnotHubTexts.LET), false, () -> {
            this.page.ask(KnotHubPayload.Action.LET, this.page.typed("player"), "1");
            this.page.type("player", "");
        });
        at += 26;
        pen.fill(x, at, w, 1, c.line());
        if (!this.page.opened(DROP)) {
            KnotHubLook.button(pen, DROP, x, at + 8, 0, GameText.resolve(KnotHubTexts.DROP), false,
                    () -> this.page.toggle(DROP));
            return at + 26;
        }
        final int under = pen.wrap(GameText.resolve(KnotHubTexts.DROP_ASKS), x, at + 8, w, c.red());
        final int yes = KnotHubLook.button(pen, "drop.yes", x, under + 4, 0, GameText.resolve(KnotHubTexts.DROP_IT),
                false, () -> this.page.ask(KnotHubPayload.Action.DROP));
        KnotHubLook.button(pen, "drop.no", x + yes + 6, under + 4, 0, GameText.resolve(KnotHubTexts.CANCEL), false,
                () -> this.page.toggle(DROP));
        return under + 22;
    }
}

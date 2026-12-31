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
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Card;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Someone;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import java.util.List;
import net.minecraft.client.Minecraft;

/** A KnotHub's lists of repositories: its first page and what a search finds, somebody's own, and a new one's form. */
final class KnotHubPeople {

    private final KnotHubPage page;
    private static final String NEW = "new";
    private static final String ABOUT = "about";
    private static final int CARD_H = 37;
    private static final int FORM_W = 174;
    private static final int FORM_H = 234;
    private static final int LEFT = 102;
    private static final int GRID_W = 184;
    private static final int GRID_ROWS = 4;
    private static final long DAY = 24_000L;

    KnotHubPeople(final KnotHubPage page) {
        this.page = page;
    }

    int draw(final PagePen pen, final UiContext ctx, final KnotPath path, final int x, final int y, final int w) {
        return switch (path.page()) {
            case WAITING -> this.waiting(pen, x, y, w);
            case PERSON -> this.person(pen, ctx, x, y, w);
            default -> this.home(pen, path, x, y, w);
        };
    }

    private int home(final PagePen pen, final KnotPath path, final int x, final int y, final int w) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        final List<Card> cards = this.page.page().cards();
        pen.title(GameText.resolve(KnotHubTexts.REPOSITORIES), x + 14, y + 10, c.ink());
        if (!path.words().isEmpty()) {
            pen.small(GameText.resolve(KnotHubTexts.FOUND.with(path.words())), x + 14, y + 22, c.dim());
        }
        final int top = y + (path.words().isEmpty() ? 25 : 34);
        if (cards.isEmpty()) {
            return pen.wrap(GameText.resolve(path.words().isEmpty() ? KnotHubTexts.NONE_YET : KnotHubTexts.NONE_FOUND),
                    x + 14, top + 4, w - 28, c.dim());
        }
        return this.cards(pen, cards, true, x + 14, top, w - 28);
    }

    private int person(final PagePen pen, final UiContext ctx, final int x, final int y, final int w) {
        final Someone someone = this.page.page().person().orElse(null);
        if (someone == null) {
            return y;
        }
        final KnotHubLook.Colours c = KnotHubLook.c();
        final boolean me = someone.name().equalsIgnoreCase(this.page.me());
        this.page.face(pen, someone.name(), x + 14, y + 10, 64);
        pen.title(pen.cut(someone.name(), 80), x + 14, y + 80, c.ink());
        int at = y + 92;
        if (!someone.mail().isEmpty()) {
            pen.small(pen.cut(someone.mail(), LEFT - 20), x + 14, at, c.dim());
            at += 14;
        }
        if (me && this.page.opened(ABOUT)) {
            this.page.field(pen, ctx, ABOUT, KnotHubTexts.EDIT, someone.about(), x + 14, at, LEFT - 24, 120);
            final String save = GameText.resolve(KnotHubTexts.SAVE);
            KnotHubLook.button(pen, "about.save", x + 14, at + 18, 36, save, true, () -> {
                this.page.ask(KnotHubPayload.Action.ABOUT, this.page.typed(ABOUT));
                this.page.toggle(ABOUT);
            });
            KnotHubLook.button(pen, "about.cancel", x + 53, at + 18, 39, GameText.resolve(KnotHubTexts.CANCEL), false,
                    () -> this.page.toggle(ABOUT));
            at += 38;
        } else if (!someone.about().isEmpty() || me) {
            final boolean says = !someone.about().isEmpty();
            final int end = pen.wrap(says ? someone.about() : GameText.resolve(KnotHubTexts.EDIT), x + 14, at,
                    LEFT - 24, says ? c.ink() : c.link());
            if (me) {
                pen.spot("about.edit", x + 14, at - 2, LEFT - 24, end - at + 2, () -> this.page.toggle(ABOUT));
            }
            at = end + 6;
        }
        final int many = this.page.page().cards().size();
        pen.small(GameText.resolve(many == 1 ? KnotHubTexts.COUNT_ONE.text() : KnotHubTexts.COUNT.with(many)), x + 14,
                at, c.dim());
        pen.small(GameText.resolve(KnotHubTexts.SINCE.with(KnotPaint.day(someone.since()))), x + 14, at + 11, c.dim());
        final int listed = this.commits(pen, someone, x + LEFT, y + 10);
        pen.strong(GameText.resolve(KnotHubTexts.REPOSITORIES), x + LEFT, listed + 8, c.ink());
        final boolean form = me && (this.page.opened(NEW) || w >= LEFT + GRID_W + FORM_W + 24);
        final int beside = w - LEFT - 14 - (form ? FORM_W + 12 : 0);
        // On a narrow page the form lies over the list; on a wide one it stands beside it.
        final boolean over = beside < GRID_W;
        final int bottom = Math.max(at + 24, this.cards(pen, this.page.page().cards(), false, x + LEFT, listed + 19,
                over ? w - LEFT - 14 : Math.max(GRID_W, beside)));
        if (!form) {
            return bottom;
        }
        this.form(pen, ctx, someone.name(), x + w - FORM_W - 10, y + 8);
        return Math.max(bottom, y + 8 + FORM_H);
    }

    /* A square for each of the last days, four to a column, the darker the more was committed. */
    private int commits(final PagePen pen, final Someone someone, final int x, final int y) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        final List<Integer> days = someone.days();
        final Minecraft mc = Minecraft.getInstance();
        final long today = mc.level == null ? 0L : mc.level.getDayTime();
        pen.small(GameText.resolve(KnotHubTexts.COMMITS_OVER.with(KnotPaint.day(Math.max(0L,
                today - (days.size() - 1) * DAY)), KnotPaint.day(today))), x, y, c.ink());
        pen.outline(x, y + 10, GRID_W, 54, c.line());
        for (int i = 0; i < days.size(); i++) {
            pen.fill(x + 8 + i / GRID_ROWS * 12, y + 16 + i % GRID_ROWS * 11, 9, 8, c.day(days.get(i)));
        }
        return y + 64;
    }

    private int cards(final PagePen pen, final List<Card> cards, final boolean whose, final int x, final int y,
                      final int w) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        int at = y;
        for (final Card card : cards) {
            final String path = card.owner() + "/" + card.name();
            pen.fill(x, at, w, 1, c.line());
            final String tag = GameText.resolve(card.open() ? KnotHubTexts.PUBLIC : KnotHubTexts.PRIVATE);
            final int named = KnotHubLook.link(pen, "card." + path, x, at + 6,
                    pen.cut(whose ? path : card.name(), w - pen.smallW(tag) - 24), true,
                    () -> this.page.go(KnotHubPage.to(path)));
            KnotHubLook.tag(pen, x + named + 6, at + 5, tag, c.dim());
            pen.small(pen.cut(card.about().isEmpty() && !card.from().isEmpty()
                    ? GameText.resolve(KnotHubTexts.FORKED_FROM.with(card.from())) : card.about(), w - 4), x, at + 17,
                    c.dim());
            int foot = x;
            if (!card.language().isEmpty()) {
                pen.fill(foot, at + 27, 5, 5, c.language(card.language()));
                pen.small(card.language(), foot + 9, at + 26, c.dim());
                foot += Math.max(50, pen.smallW(card.language()) + 18);
            }
            pen.glyph(KnotHubLook.STAR, foot, at + 27, c.dim());
            pen.small(Integer.toString(card.stars()), foot + 8, at + 26, c.dim());
            pen.smallTo(KnotPaint.when(card.at()), x + w, at + 26, c.dim());
            at += CARD_H;
        }
        return at;
    }

    private void form(final PagePen pen, final UiContext ctx, final String owner, final int x, final int y) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        KnotHubLook.box(pen, x, y, FORM_W, FORM_H, 17);
        pen.spot("form", x, y, FORM_W, FORM_H, () -> { });
        pen.strong(GameText.resolve(KnotHubTexts.NEW_REPOSITORY), x + 9, y + 6, c.ink());
        pen.small(GameText.resolve(KnotHubTexts.OWNER), x + 9, y + 25, c.ink());
        pen.small(GameText.resolve(KnotHubTexts.NAME), x + 64, y + 25, c.ink());
        pen.outline(x + 9, y + 34, 46, 14, c.line());
        pen.small(pen.cut(owner, 40), x + 13, y + 38, c.dim());
        pen.small("/", x + 57, y + 38, c.dim());
        this.page.field(pen, ctx, "name", null, "", x + 64, y + 34, FORM_W - 73, 40);
        pen.small(GameText.resolve(KnotHubTexts.WHAT_FOR), x + 9, y + 55, c.ink());
        this.page.field(pen, ctx, "for", null, "", x + 9, y + 64, FORM_W - 18, 120);
        final boolean open = this.page.ticked("public", true);
        KnotHubLook.choice(pen, "public", x + 10, y + 87, GameText.resolve(KnotHubTexts.PUBLIC),
                GameText.resolve(KnotHubTexts.PUBLIC_LINE), open, () -> this.page.tick("public", true));
        KnotHubLook.choice(pen, "private", x + 10, y + 112, GameText.resolve(KnotHubTexts.PRIVATE),
                GameText.resolve(KnotHubTexts.PRIVATE_LINE), !open, () -> this.page.tick("public", false));
        pen.fill(x + 9, y + 138, FORM_W - 18, 1, c.line());
        final boolean readme = this.page.ticked("readme", true);
        final boolean issues = this.page.ticked("issues", true);
        final boolean forks = this.page.ticked("forks", true);
        KnotHubLook.tick(pen, "readme", x + 9, y + 146, GameText.resolve(KnotHubTexts.WITH_README), readme,
                () -> this.page.tick("readme", !readme));
        KnotHubLook.tick(pen, "issues", x + 9, y + 160, GameText.resolve(KnotHubTexts.WITH_ISSUES), issues,
                () -> this.page.tick("issues", !issues));
        KnotHubLook.tick(pen, "forks", x + 9, y + 174, GameText.resolve(KnotHubTexts.WITH_FORKS), forks,
                () -> this.page.tick("forks", !forks));
        pen.fill(x + 9, y + 194, FORM_W - 18, 1, c.line());
        KnotHubLook.button(pen, "create", x + 9, y + 205, FORM_W - 18, GameText.resolve(KnotHubTexts.CREATE), true,
                () -> this.page.ask(KnotHubPayload.Action.CREATE, this.page.typed("name"), this.page.typed("for"),
                        said(open), said(readme), said(issues), said(forks)));
    }

    /** A box ticked or not, as the hub is told. */
    static String said(final boolean on) {
        return on ? "1" : "0";
    }

    /* The issues and merges open in the repositories whoever reads may write to. */
    private int waiting(final PagePen pen, final int x, final int y, final int w) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        pen.title(GameText.resolve(KnotHubTexts.WAITING), x + 14, y + 10, c.ink());
        if (this.page.page().matters().isEmpty()) {
            return pen.wrap(GameText.resolve(KnotHubTexts.NOTHING_WAITS), x + 14, y + 26, w - 28, c.dim());
        }
        int at = y + 25;
        for (final KnotHubPayload.Matter one : this.page.page().matters()) {
            at = KnotHubMatters.row(this.page, pen, one, one.branch().getLast(), one.branch().size() > 1, true, x + 14,
                    at, w - 28);
        }
        return at;
    }
}

/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.contraption.ContraptionRule;
import dev.jstech.computers.contraption.ContraptionSigma;
import dev.jstech.computers.contraption.ContraptionSight;
import dev.jstech.computers.operation.payload.contraption.ContraptionsPayload.Detail;
import dev.jstech.computers.operation.payload.contraption.ContraptionsPayload.Thing;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntConsumer;

/** What a contraption does by itself: each rule in words, and the one picked taken apart to be changed. */
final class ContraptionRulesPage {

    private final ContraptionManagerApp app;
    private int picked = -1;
    private int scroll;
    private static final int ROW_H = 27;
    private static final int EDIT_H = 84;
    private static final int LINE_H = 16;

    ContraptionRulesPage(final ContraptionManagerApp app) {
        this.app = app;
    }

    void draw(final PagePen pen, final UiContext ctx, final Detail detail, final int x, final int y, final int w,
              final int h) {
        pen.fill(x, y, w, h, pen.page());
        int at = pen.wrap(PagePen.say(ContraptionTexts.RULES_LINE), x + 9, y + 7, w - 18, pen.dim()) + 4;
        final List<ContraptionRule> all = detail.rules();
        this.picked = Math.min(this.picked, all.size() - 1);
        if (all.isEmpty()) {
            pen.wrap(PagePen.say(works(detail).isEmpty() ? ContraptionTexts.NO_WORKS : ContraptionTexts.NO_RULES),
                    x + 9, at + 6, w - 18, pen.dim());
        }
        final int foot = y + h - 18;
        final int seen = Math.max(1, (foot - at - (this.picked >= 0 ? EDIT_H : 0)) / ROW_H);
        this.scroll = Math.max(0, Math.min(this.scroll, all.size() - seen));
        for (int i = this.scroll; i < all.size() && i - this.scroll < seen; i++) {
            final int index = i;
            pen.spot("rule." + i, x + 9, at, w - 18, 23, () -> this.picked = this.picked == index ? -1 : index);
            this.row(pen, detail, all.get(i), i, x + 9, at, w - 18);
            if (i == this.picked) {
                pen.outline(x + 9, at, w - 18, 23, pen.accent());
                this.editor(pen, ctx, detail, all.get(i), i, x + 9, at + 24, w - 18);
                at += EDIT_H;
            }
            at += ROW_H;
        }
        this.links(pen, detail, x + 9, foot, w - 18);
    }

    /** A rule in words, with its switch. */
    void row(final PagePen pen, final Detail detail, final ContraptionRule rule, final int index, final int x,
             final int y, final int w) {
        pen.fill(x, y, w, 23, PagePen.mix(pen.page(), pen.accent(), 0.04));
        DbGrid.Tiny.draw(pen, PagePen.say(ContraptionTexts.WHEN), x + 5, y + 4, pen.dim());
        pen.small(pen.cut(subject(detail, rule), w - 62), x + 26, y + 3, rule.on() ? pen.ink() : pen.dim());
        DbGrid.Tiny.draw(pen, PagePen.say(ContraptionTexts.DO), x + 5, y + 14, pen.dim());
        pen.small(pen.cut(acts(detail, rule), w - 62), x + 26, y + 13, rule.on() ? pen.ink() : pen.dim());
        final int sx = x + w - 26;
        pen.fill(sx, y + 6, 19, 10, rule.on() ? pen.accent() : pen.line());
        pen.fill(sx + (rule.on() ? 11 : 2), y + 8, 6, 6, pen.page());
        pen.spot("rule.on." + index, sx, y + 6, 19, 10, () -> this.app.rule(index, rule.turned(!rule.on())));
    }

    void links(final PagePen pen, final Detail detail, final int x, final int y, final int w) {
        final String made = PagePen.say(ContraptionTexts.NEW_RULE);
        final boolean may = !works(detail).isEmpty();
        pen.small(made, x, y, may ? pen.accent() : pen.dim());
        if (may) {
            pen.spot("rule.new", x - 2, y - 3, pen.smallW(made) + 4, 12, () -> {
                final Thing first = works(detail).getFirst();
                this.app.rule(detail.rules().size(), new ContraptionRule(ContraptionRule.HEIGHT,
                        ContraptionRule.Is.UNDER, detail.height(), List.of(new ContraptionRule.Act(first.id(),
                        first.value())), true));
                this.picked = detail.rules().size();
                this.app.toRules();
            });
        }
        if (!detail.rules().isEmpty()) {
            final String sigma = PagePen.say(ContraptionTexts.AS_SIGMA);
            pen.smallTo(sigma, x + w, y, pen.accent());
            pen.spot("rule.sigma", x + w - pen.smallW(sigma) - 2, y - 3, pen.smallW(sigma) + 4, 12,
                    () -> this.app.saveScript(ContraptionSigma.write(this.app.shownName(), detail.rules(),
                            names(detail))));
        }
    }

    private static Map<String, String> names(final Detail detail) {
        final Map<String, String> out = new HashMap<>();
        detail.things().forEach(one -> out.put(one.id(), one.name()));
        return out;
    }

    // words

    private static String thing(final Detail detail, final String id) {
        return detail.things().stream().filter(one -> one.id().equals(id)).findFirst().map(ContraptionAboardPage::nameOf)
                .orElse(id.substring(id.indexOf('/') + 1));
    }

    private static String reading(final Detail detail, final String subject) {
        return switch (subject) {
            case ContraptionRule.HEIGHT -> PagePen.say(ContraptionTexts.IF_HEIGHT);
            case ContraptionRule.SPEED -> PagePen.say(ContraptionTexts.IF_SPEED);
            case ContraptionRule.STRESS -> PagePen.say(ContraptionTexts.IF_STRESS);
            case ContraptionRule.LOAD -> PagePen.say(ContraptionTexts.IF_LOAD);
            default -> thing(detail, subject);
        };
    }

    private static TextKey test(final ContraptionRule.Is test) {
        return switch (test) {
            case UNDER -> ContraptionTexts.UNDER;
            case OVER -> ContraptionTexts.OVER;
            case EXACTLY -> ContraptionTexts.IS;
        };
    }

    static String subject(final Detail detail, final ContraptionRule rule) {
        return PagePen.say(ContraptionTexts.SUBJECT.with(reading(detail, rule.subject()), test(rule.test()),
                rule.value()));
    }

    static String acts(final Detail detail, final ContraptionRule rule) {
        return String.join(", ", rule.acts().stream().map(act -> PagePen.say(ContraptionTexts.ACT.with(thing(detail,
                act.thing()), act.value()))).toList());
    }

    /* What aboard can be set by a rule. */
    private static List<Thing> works(final Detail detail) {
        return detail.things().stream().filter(one -> one.id().startsWith(ContraptionSight.SIGNAL)
                || one.id().startsWith(ContraptionSight.ROTATION)).toList();
    }

    // the one picked, taken apart

    private void editor(final PagePen pen, final UiContext ctx, final Detail detail, final ContraptionRule rule,
                        final int index, final int x, final int y, final int w) {
        pen.fill(x, y, w, EDIT_H - 2, pen.soft());
        DbGrid.Tiny.draw(pen, PagePen.say(ContraptionTexts.WHEN), x + 6, y + 8, pen.dim());
        int at = this.choice(pen, "when", reading(detail, rule.subject()), x + 30, y + 4, this.subjects(detail, rule,
                index));
        final List<ContextMenu.Item> tests = new ArrayList<>();
        for (final ContraptionRule.Is way : ContraptionRule.Is.values()) {
            tests.add(ContextMenu.Item.ticked(PagePen.say(test(way)), "", way == rule.test(), true, () -> this.app.rule(
                    index, new ContraptionRule(rule.subject(), way, rule.value(), rule.acts(), rule.on()))));
        }
        at = this.choice(pen, "test", PagePen.say(test(rule.test())), at + 4, y + 4, tests);
        this.number(pen, ctx, "rule.value", rule.value(), at + 4, y + 4, value -> this.app.rule(index,
                new ContraptionRule(rule.subject(), rule.test(), value, rule.acts(), rule.on())));
        for (int i = 0; i < rule.acts().size() && i < 3; i++) {
            this.act(pen, ctx, detail, rule, index, i, x, y + 4 + (i + 1) * LINE_H, w);
        }
        final int foot = y + EDIT_H - 14;
        final String also = PagePen.say(ContraptionTexts.AND_DO);
        if (rule.acts().size() < 3) {
            pen.small(also, x + 30, foot, pen.accent());
            pen.spot("rule.also", x + 28, foot - 3, pen.smallW(also) + 4, 12, () -> {
                final List<ContraptionRule.Act> acts = new ArrayList<>(rule.acts());
                acts.add(new ContraptionRule.Act(works(detail).getFirst().id(), 0));
                this.app.rule(index, new ContraptionRule(rule.subject(), rule.test(), rule.value(), acts, rule.on()));
            });
        }
        final String drop = PagePen.say(ContraptionTexts.DROP);
        pen.smallTo(drop, x + w - 6, foot, ContraptionLook.PALETTE.get().stop());
        pen.spot("rule.drop", x + w - 8 - pen.smallW(drop), foot - 3, pen.smallW(drop) + 4, 12, () -> {
            this.picked = -1;
            this.app.dropRule(index);
        });
    }

    private List<ContextMenu.Item> subjects(final Detail detail, final ContraptionRule rule, final int index) {
        final List<String> all = new ArrayList<>(ContraptionRule.READINGS);
        detail.things().forEach(one -> all.add(one.id()));
        return all.stream().map(one -> ContextMenu.Item.ticked(reading(detail, one), "", one.equals(rule.subject()),
                true, () -> this.app.rule(index, new ContraptionRule(one, rule.test(), rule.value(), rule.acts(),
                        rule.on())))).toList();
    }

    private void act(final PagePen pen, final UiContext ctx, final Detail detail, final ContraptionRule rule,
                     final int index, final int which, final int x, final int y, final int w) {
        final ContraptionRule.Act act = rule.acts().get(which);
        DbGrid.Tiny.draw(pen, PagePen.say(ContraptionTexts.DO), x + 6, y + 4, pen.dim());
        final int at = this.choice(pen, "act." + which, thing(detail, act.thing()), x + 30, y, works(detail).stream()
                .map(one -> ContextMenu.Item.ticked(ContraptionAboardPage.nameOf(one), "", one.id().equals(act.thing()),
                        true, () -> this.changed(rule, index, which, new ContraptionRule.Act(one.id(), act.value()))))
                .toList());
        this.number(pen, ctx, "act.value." + which, act.value(), at + 4, y, value -> this.changed(rule, index, which,
                new ContraptionRule.Act(act.thing(), value)));
        if (rule.acts().size() > 1) {
            pen.glyph(KnotPaint.CLOSE, x + w - 14, y + 4, pen.dim());
            pen.spot("act.off." + which, x + w - 18, y, 13, 12, () -> {
                final List<ContraptionRule.Act> acts = new ArrayList<>(rule.acts());
                acts.remove(which);
                this.app.rule(index, new ContraptionRule(rule.subject(), rule.test(), rule.value(), acts, rule.on()));
            });
        }
    }

    private void changed(final ContraptionRule rule, final int index, final int which, final ContraptionRule.Act now) {
        final List<ContraptionRule.Act> acts = new ArrayList<>(rule.acts());
        acts.set(which, now);
        this.app.rule(index, new ContraptionRule(rule.subject(), rule.test(), rule.value(), acts, rule.on()));
    }

    /* A choice out of a list, dropped where it is pressed; where what comes after it begins. */
    private int choice(final PagePen pen, final String id, final String words, final int x, final int y,
                       final List<ContextMenu.Item> items) {
        final String shown = pen.cut(words, 90);
        final int wide = pen.smallW(shown) + 17;
        pen.fill(x, y, wide, 12, pen.page());
        pen.outline(x, y, wide, 12, pen.over(x, y, wide, 12) ? pen.accent() : pen.line());
        pen.small(shown, x + 4, y + 3, pen.ink());
        pen.glyph(KnotPaint.OPENS, x + wide - 9, y + 5, pen.dim());
        final int[] from = pen.inWindow(x, y + 12);
        pen.spot("choice." + id, x, y, wide, 12, () -> this.app.drop(items, from[0], from[1]));
        return x + wide;
    }

    private void number(final PagePen pen, final UiContext ctx, final String id, final int value, final int x,
                        final int y, final IntConsumer kept) {
        this.app.fields().draw(pen, ctx, id, Integer.toString(value), x, y, 40, typed -> {
            try {
                kept.accept(Integer.parseInt(typed.strip()));
            } catch (final NumberFormatException none) {
                // What is no number is not kept, and the field goes back to the one there was.
            }
        });
    }

    void shares(final SharedFields fields) {
        fields.number("rule", () -> this.picked, told -> this.picked = told)
                .number("rules_from", () -> this.scroll, told -> this.scroll = told);
    }

    void scrolled(final double delta) {
        this.scroll -= (int) Math.signum(delta);
    }
}

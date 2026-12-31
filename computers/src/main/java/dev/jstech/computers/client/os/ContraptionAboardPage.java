/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.contraption.ContraptionSight;
import dev.jstech.computers.operation.payload.contraption.ContraptionActPayload;
import dev.jstech.computers.operation.payload.contraption.ContraptionsPayload.Detail;
import dev.jstech.computers.operation.payload.contraption.ContraptionsPayload.Thing;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import java.util.List;
import java.util.Locale;

/** What is aboard a contraption: its blocks to be turned by hand, how it goes, and each thing aboard with its name. */
final class ContraptionAboardPage {

    private final ContraptionManagerApp app;
    private String picked = "";
    private int scroll;
    /** Whether the name of the thing picked is being typed. */
    private boolean renaming;
    /** The thing a press took hold of, to be dropped on the panel's tab; and where the press was. */
    private String held = "";
    private double heldX;
    private double heldY;
    static final int THINGS_W = 145;
    private static final int LEAST_VIEW = 150;
    private static final int GAUGES_H = 88;
    private static final int THING_H = 27;
    private static final int WORK_H = 58;
    private static final int GRAB = 4;
    private static final int SIGNALS = 16;
    private static final int TURN = 45;

    ContraptionAboardPage(final ContraptionManagerApp app) {
        this.app = app;
    }

    void draw(final PagePen pen, final UiContext ctx, final Detail detail, final int x, final int y, final int w,
              final int h) {
        final ContraptionLook.Colours c = ContraptionLook.PALETTE.get();
        final int list = w - THINGS_W >= LEAST_VIEW ? THINGS_W : w;
        final int wide = w - list;
        if (wide > 0) {
            final int tall = Math.max(60, h - GAUGES_H);
            this.view(pen, ctx, c, detail, x, y, wide, tall);
            this.gauges(pen, c, detail, x, y + tall, wide, h - tall);
            pen.fill(x + wide, y, 1, h, pen.line());
        }
        this.things(pen, ctx, c, detail, x + wide + (wide > 0 ? 1 : 0), y, list - (wide > 0 ? 1 : 0), h);
    }

    private void view(final PagePen pen, final UiContext ctx, final ContraptionLook.Colours c, final Detail detail,
                      final int x, final int y, final int w, final int h) {
        final ContraptionView view = this.app.view();
        view.draw(pen.graphics(), ctx, x, y, w, h);
        final String words = PagePen.say(view.filled() ? ContraptionTexts.TURN_IT : ContraptionTexts.READING_IT);
        pen.fill(x + 6, y + h - 19, pen.smallW(words) + 10, 13, c.shade());
        pen.small(words, x + 11, y + h - 15, c.onDark());
        if (!view.filled()) {
            return;
        }
        Draw.pushScissor(pen.graphics(), x, y, x + w, y + h);
        final List<Thing> all = detail.things();
        for (int i = 0; i < all.size(); i++) {
            final Thing one = all.get(i);
            final int[] at = one.part() != this.app.part() ? null : view.at(one.x(), one.y(), one.z());
            if (at != null) {
                this.marker(pen, c, one, i + 1, at[0], at[1]);
                pen.spot("mark." + one.id(), at[0] - 6, at[1] - 6, 12, 12, () -> this.pick(one));
            }
        }
        Draw.popScissor(pen.graphics());
    }

    private void marker(final PagePen pen, final ContraptionLook.Colours c, final Thing one, final int number,
                        final int x, final int y) {
        pen.fill(x - 5, y - 5, 10, 10, colour(c, one));
        pen.outline(x - 6, y - 6, 12, 12, one.id().equals(this.picked) ? pen.accent() : c.onDark());
        pen.smallMid(Integer.toString(number), x, y - 3, c.onDark());
    }

    static int colour(final ContraptionLook.Colours c, final Thing one) {
        return one.id().startsWith(ContraptionSight.SIGNAL) ? c.signal() : one.id().startsWith(
                ContraptionSight.ROTATION) ? c.rotation() : one.id().startsWith(ContraptionSight.HOLD) ? c.hold()
                : c.computer();
    }

    private void gauges(final PagePen pen, final ContraptionLook.Colours c, final Detail detail, final int x,
                        final int y, final int w, final int h) {
        pen.fill(x, y, w, h, pen.page());
        pen.fill(x, y, w, 1, pen.line());
        final int each = (w - 9) / 4;
        this.gauge(pen, PagePen.say(ContraptionTexts.HEIGHT), Integer.toString(detail.height()), PagePen.say(
                ContraptionTexts.BLOCKS), x + 9, y, each);
        // What turns on the spot goes nowhere: its speed is how fast it goes round.
        final int fast = detail.turn() > 0 ? detail.turn() : detail.speed();
        this.gauge(pen, PagePen.say(ContraptionTexts.SPEED), fast / 10 + "." + fast % 10, PagePen.say(
                detail.turn() > 0 ? ContraptionTexts.TURNS_A_MINUTE : ContraptionTexts.BLOCKS_A_SECOND), x + 9 + each,
                y, each);
        this.gauge(pen, PagePen.say(ContraptionTexts.HEADING), PagePen.say(ContraptionTexts.COMPASS[Math.floorMod(
                Math.round(detail.heading() / (float) TURN), ContraptionTexts.COMPASS.length)]), PagePen.say(
                ContraptionTexts.DEGREES.with(detail.heading())), x + 9 + 2 * each, y, each);
        this.gauge(pen, PagePen.say(ContraptionTexts.CARRIES), grouped(detail.items()), PagePen.say(detail.stores()
                == 0 ? ContraptionTexts.NO_ROOM.text() : ContraptionTexts.OF_ITEMS.with(grouped(detail.room()))),
                x + 9 + 3 * each, y, each);
        pen.fill(x + 8, y + 42, w - 16, 1, pen.line());
        DbGrid.Tiny.draw(pen, PagePen.say(ContraptionTexts.KINETIC), x + 9, y + 48, pen.dim());
        if (detail.capacity() <= 0L) {
            pen.small(pen.cut(PagePen.say(ContraptionTexts.NO_KINETICS), w - 18), x + 9, y + 58, pen.dim());
            return;
        }
        final String su = PagePen.say(ContraptionTexts.OF_SU.with(grouped(detail.stress()), grouped(
                detail.capacity())));
        final int bar = w - 26 - pen.smallW(su);
        final int filled = (int) Math.min(bar, bar * detail.stress() / detail.capacity());
        pen.fill(x + 9, y + 58, bar, 4, PagePen.mix(pen.page(), pen.line(), 0.7));
        pen.fill(x + 9, y + 58, filled, 4, detail.stress() > detail.capacity() ? c.stop() : c.waiting());
        pen.smallTo(su, x + w - 8, y + 57, pen.ink());
    }

    private void gauge(final PagePen pen, final String name, final String value, final String unit, final int x,
                       final int y, final int w) {
        DbGrid.Tiny.draw(pen, name, x, y + 7, pen.dim());
        // A word too long for the large letters, a compass point in any language, is said whole in the plain ones.
        if (pen.font().width(value) * 1.5F <= w - 3) {
            pen.headline(value, x, y + 16, pen.ink());
        } else {
            pen.strong(pen.cut(value, w - 3), x, y + 18, pen.ink());
        }
        DbGrid.Tiny.draw(pen, pen.cut(unit, Math.round((w - 3) * 1.25F)), x, y + 31, pen.dim());
    }

    static String grouped(final long value) {
        return String.format(Locale.ROOT, "%,d", value);
    }

    private void things(final PagePen pen, final UiContext ctx, final ContraptionLook.Colours c, final Detail detail,
                        final int x, final int y, final int w, final int h) {
        pen.fill(x, y, w, h, pen.page());
        final List<Thing> all = detail.things();
        pen.strong(PagePen.say(all.size() == 1 ? ContraptionTexts.ONE_THING.text() : ContraptionTexts.THINGS.with(
                all.size())), x + 8, y + 7, pen.ink());
        DbGrid.Tiny.draw(pen, PagePen.say(ContraptionTexts.HULL.with(Math.max(0, detail.blocks() - all.size()))), x + 8,
                y + 17, pen.dim());
        final Thing chosen = this.chosen(detail);
        final int foot = chosen == null ? 0 : WORK_H;
        final int seen = Math.max(1, (h - 28 - foot) / THING_H);
        this.scroll = Math.max(0, Math.min(this.scroll, all.size() - seen));
        for (int i = this.scroll; i < all.size() && i - this.scroll < seen; i++) {
            final Thing one = all.get(i);
            final int at = y + 28 + (i - this.scroll) * THING_H;
            final boolean on = one.id().equals(this.picked);
            pen.fill(x + 4, at, w - 8, 25, on ? PagePen.mix(pen.page(), pen.accent(), 0.14)
                    : pen.over(x + 4, at, w - 8, 25) ? pen.soft() : pen.page());
            pen.outline(x + 4, at, w - 8, 25, on ? pen.accent() : pen.line());
            this.marker(pen, c, one, i + 1, x + 14, at + 12);
            final String stands = stands(one);
            pen.small(pen.cut(nameOf(one), w - 40 - pen.smallW(stands)), x + 24, at + 5, pen.ink());
            DbGrid.Tiny.draw(pen, pen.cut(GameText.resolve(one.detail()), Math.round((w - 34) * 1.25F)), x + 24, at + 15,
                    pen.dim());
            pen.smallTo(stands, x + w - 9, at + 5, on ? pen.accent() : pen.ink());
            pen.spot("thing." + one.id(), x + 4, at, w - 8, 25, () -> {
                this.pick(one);
                this.held = one.id();
                this.heldX = pen.pointerX();
                this.heldY = pen.pointerY();
            });
        }
        pen.scrolled(x + w - 3, y + 28, seen * THING_H, this.scroll, all.size(), seen, to -> this.scroll = to);
        if (chosen != null) {
            this.work(pen, ctx, c, detail, chosen, x + 8, y + h - WORK_H, w - 17);
        }
    }

    private Thing chosen(final Detail detail) {
        return detail.things().stream().filter(one -> one.id().equals(this.picked)).findFirst().orElse(null);
    }

    void pick(final Thing one) {
        this.picked = one.id();
        this.renaming = false;
        this.app.part(one.part());
    }

    static String nameOf(final Thing one) {
        return one.name().isEmpty() ? PagePen.say(ContraptionTexts.HOLD) : one.name();
    }

    /** How a thing stands, in a word or a number. */
    static String stands(final Thing one) {
        if (one.id().startsWith(ContraptionSight.SIGNAL)) {
            return PagePen.say(ContraptionTexts.OF_15.with(one.value()));
        }
        if (one.id().startsWith(ContraptionSight.ROTATION)) {
            return PagePen.say(ContraptionTexts.RPM.with(one.value()));
        }
        return one.id().startsWith(ContraptionSight.HOLD) ? grouped(one.value())
                : PagePen.say(one.value() > 0 ? ContraptionTexts.ON : ContraptionTexts.OFF);
    }

    /* The thing picked, worked right there. */
    private void work(final PagePen pen, final UiContext ctx, final ContraptionLook.Colours c, final Detail detail,
                      final Thing one, final int x, final int y, final int w) {
        final boolean signal = one.id().startsWith(ContraptionSight.SIGNAL);
        final boolean rotation = one.id().startsWith(ContraptionSight.ROTATION);
        if (this.renaming) {
            this.app.fields().draw(pen, ctx, "thing.name", one.name(), x - 2, y - 2, w - 4, typed -> {
                this.renaming = false;
                if (!typed.isBlank() && !typed.strip().equals(one.name())) {
                    this.app.act(ContraptionActPayload.NAME_THING, one.id(), 0, typed.strip());
                    this.picked = "";
                }
            });
        } else {
            final String rename = PagePen.say(ContraptionTexts.RENAME);
            pen.strong(pen.cut(nameOf(one), w - (signal || rotation ? pen.smallW(rename) + 6 : 0)), x, y, pen.ink());
            if (signal || rotation) {
                pen.smallTo(rename, x + w, y, pen.accent());
                pen.spot("thing.rename", x + w - pen.smallW(rename) - 2, y - 3, pen.smallW(rename) + 4, 12, () -> {
                    this.renaming = true;
                    this.app.fields().enter("thing.name");
                });
            }
        }
        DbGrid.Tiny.draw(pen, PagePen.say(signal ? ContraptionTexts.GIVES.with(one.value()) : rotation
                ? ContraptionTexts.TURNS.with(one.value()) : one.id().startsWith(ContraptionSight.HOLD)
                ? ContraptionTexts.STOWED.with(grouped(one.value())) : (one.value() > 0 ? ContraptionTexts.STANDS_ON
                : ContraptionTexts.STANDS_OFF).text()), x, y + 10, pen.dim());
        if (signal) {
            final int each = w / SIGNALS;
            for (int i = 0; i < SIGNALS; i++) {
                final int value = i;
                pen.fill(x + i * each, y + 20, each - 1, 12, i <= one.value() && one.value() > 0 ? PagePen.mix(
                        c.cold(), c.hot(), i / 15.0) : PagePen.mix(pen.page(), pen.line(), 0.6));
                pen.spot("signal." + i, x + i * each, y + 18, each, 16, () -> this.app.set(one.id(), value));
            }
            DbGrid.Tiny.draw(pen, "0", x, y + 35, pen.dim());
            DbGrid.Tiny.draw(pen, "15", x + 15 * each, y + 35, pen.dim());
        } else if (rotation) {
            final int third = (w - 4) / 3;
            this.app.speeds(pen, one, x, y + 20, third);
        }
        if (signal || rotation) {
            final boolean there = detail.panel().stream().anyMatch(item -> PanelItem.of(item).id().equals(one.id()));
            final String words = PagePen.say(there ? ContraptionTexts.TAKE_OFF : ContraptionTexts.ADD);
            pen.small(words, x, y + 45, pen.accent());
            pen.spot("panel.toggle", x - 2, y + 42, pen.smallW(words) + 4, 12, () -> this.app.togglePanel(detail,
                    one.id()));
        }
    }

    // a thing carried to the panel

    /** The name of what is being dragged, or empty while a press has not moved. */
    String dragged(final double mx, final double my) {
        return !this.held.isEmpty() && Math.abs(mx - this.heldX) + Math.abs(my - this.heldY) > GRAB ? this.held : "";
    }

    void letGo() {
        this.held = "";
    }

    void shares(final SharedFields fields) {
        fields.text("thing", () -> this.picked, told -> this.picked = told)
                .number("things_from", () -> this.scroll, told -> this.scroll = told);
    }

    void scrolled(final double delta) {
        this.scroll -= (int) Math.signum(delta);
    }
}

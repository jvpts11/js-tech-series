/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.contraption.ContraptionRule;
import dev.jstech.computers.contraption.ContraptionSight;
import dev.jstech.computers.operation.payload.contraption.ContraptionActPayload;
import dev.jstech.computers.operation.payload.contraption.ContraptionsPayload.Detail;
import dev.jstech.computers.operation.payload.contraption.ContraptionsPayload.Thing;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.text.TextKey;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/** The panel a contraption is worked from: a slider, a dial or a switch for each thing put on it, and its rules. */
final class ContraptionControlsPage {

    private final ContraptionManagerApp app;
    private boolean editing;
    private int scroll;
    private int most;
    /** The slider being dragged, as its thing, with where its bars begin and how tall they are. */
    private String sliding = "";
    private int slideTop;
    private int slideTall = 1;
    private int asked = -1;
    private static final int GAP = 6;
    private static final int CARD_H = 128;
    private static final int HALF_H = 61;
    private static final int SLIDER_W = 90;
    private static final int DIAL_W = 128;
    private static final int SWITCH_W = 104;
    private static final int LOWER_H = 104;
    private static final int HEIGHT_W = 150;
    private static final int SIGNALS = 16;
    private static final int BAR = 6;
    private static final int TICKS = 41;
    private static final int MOST_SPEED = 256;
    private static final int RULE_H = 25;

    ContraptionControlsPage(final ContraptionManagerApp app) {
        this.app = app;
    }

    void draw(final PagePen pen, final Detail detail, final int x, final int y, final int w, final int h) {
        final ContraptionLook.Colours c = ContraptionLook.PALETTE.get();
        pen.fill(x, y, w, h, pen.page());
        final String edit = PagePen.say(this.editing ? ContraptionTexts.DONE : ContraptionTexts.EDIT);
        Draw.pushScissor(pen.graphics(), x, y, x + w, y + h);
        final int top = y - this.scroll;
        pen.small(pen.cut(PagePen.say(ContraptionTexts.PANEL_LINE), w - 26 - pen.smallW(edit)), x + 9, top + 7,
                pen.dim());
        pen.smallTo(edit, x + w - 9, top + 7, pen.accent());
        pen.spot("panel.edit", x + w - 12 - pen.smallW(edit), top + 4, pen.smallW(edit) + 6, 12,
                () -> this.editing = !this.editing);
        int at = this.cards(pen, c, detail, x + 8, top + 20, w - 16);
        final int height = Math.min(HEIGHT_W, (w - 16 - GAP) / 2);
        this.height(pen, detail, x + 8, at, height);
        this.rules(pen, detail, x + 8 + height + GAP, at, w - 16 - GAP - height);
        at += LOWER_H + 8;
        Draw.popScissor(pen.graphics());
        this.most = Math.max(0, at + this.scroll - y - h);
        this.scroll = Math.max(0, Math.min(this.scroll, this.most));
        pen.scrolled(x + w - 3, y, h, this.scroll, h + this.most, h, to -> this.scroll = to);
    }

    /* The things of the panel, a card each, as many beside each other as there is room for; where the next row goes. */
    private int cards(final PagePen pen, final ContraptionLook.Colours c, final Detail detail, final int x, final int y,
                      final int w) {
        if (detail.panel().isEmpty()) {
            pen.outline(x, y, w, HALF_H, pen.line());
            pen.wrap(PagePen.say(ContraptionTexts.PANEL_EMPTY), x + 10, y + 12, w - 20, pen.dim());
            return y + HALF_H + GAP;
        }
        int cx = x;
        int cy = y;
        int half = -1;
        for (int i = 0; i < detail.panel().size(); i++) {
            final PanelItem item = PanelItem.of(detail.panel().get(i));
            final Thing thing = detail.things().stream().filter(one -> one.id().equals(item.id())).findFirst()
                    .orElse(null);
            final boolean dial = item.id().startsWith(ContraptionSight.ROTATION);
            final boolean flips = item.flips() && !dial;
            if (flips && half >= 0) {
                // A second switch goes under the one before it, as each is half as tall as a slider.
                this.flip(pen, c, detail, item, thing, half, cy + HALF_H + GAP, this.wideAt(half, x, w));
                half = -1;
                continue;
            }
            final int wide = flips ? SWITCH_W : dial ? DIAL_W : SLIDER_W;
            if (cx > x && cx + wide > x + w) {
                cx = x;
                cy += CARD_H + GAP;
                half = -1;
            }
            if (flips) {
                half = cx;
                this.flip(pen, c, detail, item, thing, cx, cy, this.wideAt(cx, x, w));
            } else if (dial) {
                this.dial(pen, c, detail, item, thing, cx, cy);
            } else {
                this.slider(pen, c, detail, item, thing, cx, cy);
            }
            cx += (flips ? this.wideAt(cx, x, w) : wide) + GAP;
        }
        return cy + CARD_H + GAP;
    }

    /* A switch that ends its row fills it; one with room for another card beside it keeps its size. */
    private int wideAt(final int at, final int x, final int w) {
        final int left = x + w - at;
        return left < SWITCH_W + GAP + SLIDER_W ? left : SWITCH_W;
    }

    private void card(final PagePen pen, final Detail detail, final PanelItem item, @Nullable final Thing thing,
                      final String unit, final int x, final int y, final int w, final int h) {
        pen.fill(x, y, w, h, pen.page());
        pen.outline(x, y, w, h, pen.line());
        final String name = thing == null ? item.id().substring(item.id().indexOf('/') + 1)
                : ContraptionAboardPage.nameOf(thing);
        pen.strong(pen.cut(name, w - 16 - (this.editing ? 26 : DbGrid.Tiny.width(pen, unit))), x + 7, y + 6,
                thing == null ? pen.dim() : pen.ink());
        if (!this.editing) {
            DbGrid.Tiny.draw(pen, unit, x + w - 7 - DbGrid.Tiny.width(pen, unit), y + 7, pen.dim());
            return;
        }
        pen.glyph(KnotPaint.CLOSE, x + w - 12, y + 7, pen.over(x + w - 15, y + 4, 12, 11) ? pen.accent() : pen.dim());
        pen.spot("card.off." + item.id(), x + w - 15, y + 4, 12, 11, () -> this.app.togglePanel(detail, item.id()));
        if (item.id().startsWith(ContraptionSight.SIGNAL)) {
            pen.glyph(UnixMarks.TURN, x + w - 25, y + 6, pen.over(x + w - 28, y + 4, 12, 11) ? pen.accent()
                    : pen.dim());
            if (pen.over(x + w - 28, y + 4, 12, 11)) {
                this.app.hint(PagePen.say(item.flips() ? ContraptionTexts.AS_SLIDER : ContraptionTexts.AS_SWITCH));
            }
            pen.spot("card.turn." + item.id(), x + w - 28, y + 4, 12, 11, () -> this.app.act(
                    ContraptionActPayload.PANEL, item.kept(), 0, item.turned().kept()));
        }
    }

    private void slider(final PagePen pen, final ContraptionLook.Colours c, final Detail detail, final PanelItem item,
                        @Nullable final Thing thing, final int x, final int y) {
        this.card(pen, detail, item, thing, PagePen.say(ContraptionTexts.SIGNAL), x, y, SLIDER_W, CARD_H);
        if (thing == null) {
            DbGrid.Tiny.draw(pen, PagePen.say(ContraptionTexts.NOT_ABOARD), x + 7, y + 20, pen.dim());
            return;
        }
        final int value = this.sliding.equals(thing.id()) && this.asked >= 0 ? this.asked : thing.value();
        final int top = y + 20;
        for (int i = 0; i < SIGNALS; i++) {
            final int strength = SIGNALS - 1 - i;
            pen.fill(x + 14, top + i * BAR, 24, BAR - 1, strength <= value && value > 0 ? PagePen.mix(c.cold(), c.hot(),
                    strength / 15.0) : PagePen.mix(pen.page(), pen.line(), 0.5));
        }
        final int knob = top + (SIGNALS - 1 - value) * BAR - 1;
        pen.fill(x + 10, knob, 32, 7, pen.page());
        pen.outline(x + 10, knob, 32, 7, pen.accent());
        pen.graphics().pose().pushPose();
        pen.graphics().pose().translate(x + 64F, y + 42F, 0F);
        pen.graphics().pose().scale(2F, 2F, 1F);
        final String number = Integer.toString(value);
        Draw.text(pen.graphics(), pen.font(), number, -pen.font().width(number) / 2, 0, pen.ink());
        pen.graphics().pose().popPose();
        if (this.app.flies()) {
            final TextKey way = detail.climb() > 1 ? ContraptionTexts.CLIMBS : detail.climb() < -1
                    ? ContraptionTexts.SINKS : ContraptionTexts.LEVEL;
            final String words = PagePen.say(way);
            DbGrid.Tiny.draw(pen, words, x + 64 - DbGrid.Tiny.width(pen, words) / 2, y + 66, pen.dim());
        }
        pen.spot("slider." + thing.id(), x + 8, top - 2, 36, SIGNALS * BAR + 4, () -> {
            this.sliding = thing.id();
            this.slideTop = top;
            this.slideTall = SIGNALS * BAR;
            this.slide(pen.pointerY());
        });
    }

    private void slide(final double my) {
        this.asked = Math.max(0, Math.min(SIGNALS - 1, SIGNALS - 1 - (int) ((my - this.slideTop) * SIGNALS
                / this.slideTall)));
    }

    private void dial(final PagePen pen, final ContraptionLook.Colours c, final Detail detail, final PanelItem item,
                      @Nullable final Thing thing, final int x, final int y) {
        this.card(pen, detail, item, thing, PagePen.say(ContraptionTexts.RPM_WORD), x, y, DIAL_W, CARD_H);
        if (thing == null) {
            DbGrid.Tiny.draw(pen, PagePen.say(ContraptionTexts.NOT_ABOARD), x + 7, y + 20, pen.dim());
            return;
        }
        final double share = Math.abs(thing.value()) / (double) MOST_SPEED;
        for (int i = 0; i < TICKS; i++) {
            final double turn = Math.toRadians(-120 + i * 6);
            final boolean on = i / (TICKS - 1.0) <= share && thing.value() != 0;
            for (int r = 31; r <= 34; r++) {
                pen.fill(x + 64 + (int) Math.round(Math.sin(turn) * r), y + 58 - (int) Math.round(Math.cos(turn) * r),
                        1, 1, on ? c.shaft() : PagePen.mix(pen.page(), pen.line(), 0.8));
            }
        }
        final String number = Integer.toString(Math.abs(thing.value()));
        pen.headline(number, x + 64 - pen.headlineW(number) / 2, y + 52, pen.ink());
        final String of = PagePen.say(ContraptionTexts.OF_256);
        DbGrid.Tiny.draw(pen, of, x + 64 - DbGrid.Tiny.width(pen, of) / 2, y + 67, pen.dim());
        // Faster and slower beside the dial, then which way it turns.
        for (final int step : new int[] {-8, 8}) {
            final int bx = step < 0 ? x + 34 : x + 84;
            final boolean over = pen.over(bx, y + 80, 12, 12);
            pen.fill(bx, y + 80, 12, 12, over ? pen.soft() : pen.page());
            pen.outline(bx, y + 80, 12, 12, pen.line());
            pen.smallMid(step < 0 ? "-" : "+", bx + 6, y + 83, pen.ink());
            final int way = thing.value() < 0 ? -1 : 1;
            pen.spot((step < 0 ? "slower." : "faster.") + thing.id(), bx, y + 80, 12, 12, () -> this.app.set(thing.id(),
                    way * Math.max(0, Math.min(MOST_SPEED, Math.abs(thing.value()) + step))));
        }
        this.app.speeds(pen, thing, x + 7, y + 104, 37);
    }

    private void flip(final PagePen pen, final ContraptionLook.Colours c, final Detail detail, final PanelItem item,
                      @Nullable final Thing thing, final int x, final int y, final int w) {
        this.card(pen, detail, item, thing, "", x, y, w, HALF_H);
        final boolean on = thing != null && thing.value() > 0;
        final int sx = x + w / 2 - 22;
        pen.fill(sx, y + 21, 44, 22, on ? c.going() : pen.line());
        pen.fill(sx + (on ? 23 : 2), y + 23, 19, 18, pen.page());
        pen.smallMid(PagePen.say(thing == null ? ContraptionTexts.NOT_ABOARD : on ? ContraptionTexts.SWITCH_ON
                : ContraptionTexts.SWITCH_OFF), sx + 22, y + 48, pen.dim());
        if (thing != null) {
            pen.spot("switch." + thing.id(), sx, y + 21, 44, 22, () -> this.app.set(thing.id(), on ? 0
                    : ContraptionSight.MOST_SIGNAL));
        }
    }

    private void height(final PagePen pen, final Detail detail, final int x, final int y, final int w) {
        pen.fill(x, y, w, LOWER_H, pen.page());
        pen.outline(x, y, w, LOWER_H, pen.line());
        pen.strong(PagePen.say(ContraptionTexts.HEIGHT), x + 7, y + 6, pen.ink());
        final String when = PagePen.say(ContraptionTexts.TEN_MINUTES);
        DbGrid.Tiny.draw(pen, when, x + w - 7 - DbGrid.Tiny.width(pen, when), y + 7, pen.dim());
        final int[] all = detail.heights().stream().mapToInt(Integer::intValue).toArray();
        int low = Integer.MAX_VALUE;
        int high = Integer.MIN_VALUE;
        for (final int one : all) {
            low = Math.min(low, one);
            high = Math.max(high, one);
        }
        // From a little under the lowest it was, so a climb of a few blocks is seen for what it is.
        final int foot = all.length == 0 ? 0 : low - Math.max(4, (high - low) / 3);
        for (int i = 0; i < all.length; i++) {
            all[i] -= foot;
        }
        pen.area(x + 7, y + 20, w - 14, 58, all, Math.max(8, (high - foot) * 9 / 8), pen.accent());
        pen.small(PagePen.say(ContraptionTexts.BLOCKS_HIGH.with(detail.height())), x + 7, y + 85, pen.ink());
    }

    private void rules(final PagePen pen, final Detail detail, final int x, final int y, final int w) {
        pen.fill(x, y, w, LOWER_H, pen.page());
        pen.outline(x, y, w, LOWER_H, pen.line());
        pen.strong(PagePen.say(ContraptionTexts.RULES), x + 7, y + 6, pen.ink());
        final String on = PagePen.say(ContraptionTexts.RULES_ON.with(detail.rules().stream().filter(
                ContraptionRule::on).count()));
        DbGrid.Tiny.draw(pen, on, x + w - 7 - DbGrid.Tiny.width(pen, on), y + 7, pen.dim());
        final List<ContraptionRule> all = detail.rules();
        for (int i = 0; i < all.size() && i < 3; i++) {
            this.app.rules().row(pen, detail, all.get(i), i, x + 6, y + 18 + i * RULE_H, w - 12);
        }
        this.app.rules().links(pen, detail, x + 7, y + 94, w - 14);
    }

    // hands

    void drag(final double my) {
        if (!this.sliding.isEmpty()) {
            this.slide(my);
        }
    }

    void release() {
        if (!this.sliding.isEmpty() && this.asked >= 0) {
            this.app.set(this.sliding, this.asked);
        }
        this.sliding = "";
        this.asked = -1;
    }

    void shares(final SharedFields fields) {
        fields.on("arranging", () -> this.editing, told -> this.editing = told)
                .number("controls_from", () -> this.scroll, told -> this.scroll = Math.max(0, told));
    }

    void scrolled(final double delta) {
        this.scroll = Math.max(0, Math.min(this.most, this.scroll - (int) Math.round(delta * 14)));
    }
}

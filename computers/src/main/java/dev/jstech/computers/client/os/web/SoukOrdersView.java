/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.operation.payload.souk.SoukActions;
import dev.jstech.computers.operation.payload.souk.SoukPayload;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.text.GameText;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** OpenSouk's pages of orders: the account's own, and the admin's, with the site's fee and its disputes. */
final class SoukOrdersView {

    private static final int ROW_H = 33;
    private static final int ROW_STEP = 39;
    private static final int DISPUTE_H = 23;
    private static final int DISPUTE_STEP = 28;
    /* The states of an order, by the ids {@code SoukSite.OrderState} declares. */
    private static final int PAID = 0;
    private static final int AT_TERMINAL = 1;
    private static final int DELIVERED = 2;
    private static final int CONFIRMED = 3;
    private static final int DISPUTED = 4;
    private static final int REFUNDED = 5;
    private static final long DAY_TICKS = 24_000L;

    private SoukOrdersView() {
    }

    /** My orders: each with how it stands and what can be done with it, and a dispute to open. */
    static int orders(final SoukPage page, final GuiGraphics g, final Font font, final int x, final int y,
                      final int w) {
        final SoukLook.Colours c = SoukLook.c();
        Draw.textScaled(g, font, GameText.resolve(SoukTexts.MY_ORDERS), x + 12, y + 8, c.ink(), SoukLook.BIG);
        if (!page.signedIn()) {
            Draw.text(g, font, GameText.resolve(SoukTexts.SIGN_IN_FIRST), x + 12, y + 32, c.ink());
            return 50;
        }
        final List<SoukPayload.OrderRow> orders = page.view().orders();
        int oy = y + 32;
        if (orders.isEmpty()) {
            Draw.text(g, font, GameText.resolve(SoukTexts.NO_ORDERS), x + 12, oy, c.dim());
            oy += 16;
        }
        final int rw = w - 2 * SoukLook.MARGIN;
        final int stateX = x + Math.max(233, (int) (w * 0.455));
        final int right = x + w - SoukLook.MARGIN;
        for (final SoukPayload.OrderRow order : orders) {
            SoukLook.card(g, x + 12, oy, rw, ROW_H);
            SoukLook.badge(g, font, order.kind(), x + 19, oy + 5);
            Draw.text(g, font, Texts.clip(font, order.title(), stateX - x - 70), x + 60, oy + 5, c.ink());
            Draw.text(g, font, GameText.resolve(SoukTexts.FROM_PRICE.with(order.seller(), Trc.money(order.price()))),
                    x + 60, oy + 19, c.dim());
            final State state = state(order, true);
            final String id = Integer.toString(order.id());
            final boolean download = order.kind() == 1 && order.state() == DELIVERED;
            final boolean confirm = order.kind() == 2 && order.state() == PAID;
            final boolean rating = !download && !confirm && order.released() && order.state() != REFUNDED;
            // The state has the row to its end when nothing stands at the right of it.
            final int room = download || confirm || rating ? right - 90 - stateX : right - 8 - stateX;
            Draw.text(g, font, Texts.clip(font, state.text(), room), stateX, oy + 12, state.color());
            if (download) {
                SoukLook.button(g, font, GameText.resolve(SoukTexts.DOWNLOAD), right - 73, oy + 9, 67, 16, false);
                page.hit("download:" + order.id(), right - 73, oy + 9, 67, 16,
                        () -> page.ask(SoukActions.DOWNLOAD, List.of(id)));
            } else if (confirm) {
                SoukLook.button(g, font, GameText.resolve(SoukTexts.CONFIRM), right - 73, oy + 9, 67, 16, true);
                page.hit("confirm:" + order.id(), right - 73, oy + 9, 67, 16,
                        () -> page.ask(SoukActions.CONFIRM, List.of(id)));
            } else if (rating) {
                rate(page, g, font, order, right - 73, oy + 12);
            }
            if (!order.released() && order.state() != DISPUTED) {
                final String dispute = GameText.resolve(SoukTexts.DISPUTE);
                Draw.textScaled(g, font, dispute, stateX, oy + 23, c.souk(), SoukLook.SMALL);
                page.hit("dispute:" + order.id(), stateX - 1, oy + 22, (int) (font.width(dispute) * SoukLook.SMALL)
                        + 2, 8, () -> page.disputeOrder = order.id());
            }
            oy += ROW_STEP;
        }
        Draw.text(g, font, Texts.clip(font, GameText.resolve(SoukTexts.DISPUTE_FOOTER), rw), x + 12, oy + 3, c.dim());
        oy += 16;
        if (page.disputeOrder >= 0) {
            Draw.text(g, font, GameText.resolve(SoukTexts.WHY.with(page.disputeOrder)), x + 12, oy + 4, c.ink());
            final SoukField why = page.field("why", 120, false);
            final int fx = x + 12 + font.width(GameText.resolve(SoukTexts.WHY.with(page.disputeOrder))) + 6;
            final int fw = Math.max(60, right - 64 - fx);
            SoukLook.field(g, font, why, fx, oy, fw, "", page.caret());
            page.hit("why", fx, oy, fw, SoukLook.FIELD_H, () -> {
            });
            final String order = Integer.toString(page.disputeOrder);
            final Runnable send = () -> page.ask(SoukActions.DISPUTE, List.of(order, why.text()));
            SoukLook.button(g, font, GameText.resolve(SoukTexts.SEND), right - 58, oy - 1, 58, SoukLook.BUTTON_H, true);
            page.hit("send", right - 58, oy - 1, 58, SoukLook.BUTTON_H, send);
            page.onEnter("why", send);
            oy += 24;
        }
        return oy - y + 6;
    }

    /** Site admin: the site's fee on its slider, what the site holds, and the disputes to decide. */
    static int admin(final SoukPage page, final GuiGraphics g, final Font font, final int x, final int y,
                     final int w) {
        final SoukLook.Colours c = SoukLook.c();
        final SoukPayload.View view = page.view();
        Draw.textScaled(g, font, GameText.resolve(SoukTexts.SITE_ADMIN), x + 12, y + 8, c.ink(), SoukLook.BIG);
        if (view.note() == SoukActions.NOTE_ADMIN_ONLY && !view.account().equalsIgnoreCase("admin")) {
            Draw.text(g, font, GameText.resolve(SoukTexts.ADMIN_ONLY), x + 12, y + 31, c.ink());
            return 50;
        }
        final SoukPayload.Site site = view.site();
        Draw.text(g, font, Texts.clip(font, GameText.resolve(SoukTexts.ON_SERVER.with(page.urlHost(), site.server(),
                site.address())), w - 112), x + 100, y + 12, c.dim());
        final int feeW = (int) ((w - 2 * SoukLook.MARGIN) * 0.6);
        SoukLook.card(g, x + 12, y + 31, feeW, 77);
        Draw.text(g, font, GameText.resolve(SoukTexts.FEE_TITLE), x + 20, y + 38, c.ink());
        final int sx = x + 20;
        final int sw = feeW - 26;
        final int sy = y + 56;
        g.fill(sx, sy, sx + sw, sy + 4, c.track());
        final int at = sx + (int) ((long) sw * site.feePermille() / 1000);
        g.fill(sx, sy, at, sy + 4, c.souk());
        g.fill(at - 2, sy - 4, at + 3, sy + 7, c.card());
        Draw.outline(g, at - 2, sy - 4, 5, 11, c.dim());
        for (int i = 0; i <= 4; i++) {
            final String label = i * 25 + "%";
            final int lx = sx + sw * i / 4 - (int) (font.width(label) * SoukLook.SMALL / 2);
            Draw.textScaled(g, font, label, lx, sy + 9, c.dim(), SoukLook.SMALL);
        }
        page.feeTrack(sx, sw);
        page.hit("fee", sx - 3, sy - 5, sw + 6, 14, page::feeAtClick);
        final String feeTo = site.feeAddress().isEmpty() ? "-" : SoukLook.shortAddress(site.feeAddress());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(SoukTexts.FEE_LINE.with(SoukBrowseView.percent(
                site.feePermille()), feeTo)), feeW - 16), x + 20, y + 83, c.ink());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(SoukTexts.FEE_FREE.with("100%")), feeW - 16), x + 20,
                y + 94, c.dim());
        final int hx = x + 12 + feeW + 8;
        final int hw = x + w - SoukLook.MARGIN - hx;
        SoukLook.card(g, hx, y + 31, hw, 77);
        Draw.text(g, font, GameText.resolve(SoukTexts.HELD_TITLE), hx + 8, y + 38, c.ink());
        final SoukPayload.Held held = view.held();
        final String[][] rows = {
            {GameText.resolve(SoukTexts.ITEMS_IN_ESCROW), GameText.resolve(SoukTexts.ITEMS_VALUE.with(
                    group(held.items()), held.itemListings()))},
            {GameText.resolve(SoukTexts.TRC_HELD), GameText.resolve(SoukTexts.TRC_VALUE.with(Trc.money(held.trc()),
                    held.trcOrders()))},
            {GameText.resolve(SoukTexts.SELLERS_LABEL), GameText.resolve(SoukTexts.SELLERS_VALUE.with(site.sellers(),
                    held.newSellers()))}};
        for (int i = 0; i < rows.length; i++) {
            final int ry = y + 53 + i * 15;
            Draw.text(g, font, rows[i][0], hx + 8, ry, c.dim());
            final String value = Texts.clip(font, rows[i][1], hw - 16 - font.width(rows[i][0]));
            Draw.text(g, font, value, hx + hw - 8 - font.width(value), ry, c.ink());
        }
        Draw.textScaled(g, font, GameText.resolve(SoukTexts.DISPUTES), x + 12, y + 119, c.ink(), SoukLook.BIG);
        int dy = y + 139;
        if (view.orders().isEmpty()) {
            Draw.text(g, font, GameText.resolve(SoukTexts.NO_DISPUTES), x + 12, dy, c.dim());
            return dy + 20 - y;
        }
        final int right = x + w - SoukLook.MARGIN;
        for (final SoukPayload.OrderRow order : view.orders()) {
            SoukLook.card(g, x + 12, dy, w - 2 * SoukLook.MARGIN, DISPUTE_H);
            Draw.text(g, font, GameText.resolve(SoukTexts.ORDER_NUMBER.with(order.id())), x + 19, dy + 8, c.ink());
            // The seller, then the buyer the money came from, as the order went.
            Draw.text(g, font, Texts.clip(font, GameText.resolve(SoukTexts.WHO.with(order.seller(), order.buyer())),
                    78), x + 77, dy + 8, c.dim());
            final String pay = GameText.resolve(SoukTexts.PAY_SELLER);
            final String refund = GameText.resolve(SoukTexts.REFUND_BUYER);
            final int refundW = Math.max(69, font.width(refund) + 10);
            final int payW = Math.max(69, font.width(pay) + 10);
            final int refundX = right - 4 - refundW;
            final int payX = refundX - 5 - payW;
            Draw.text(g, font, Texts.clip(font, GameText.resolve(SoukTexts.REASON.with(order.title(),
                    order.reason())), payX - 6 - (x + 159)), x + 159, dy + 8, c.ink());
            final String id = Integer.toString(order.id());
            SoukLook.button(g, font, pay, payX, dy + 4, payW, 15, false);
            page.hit("payseller:" + order.id(), payX, dy + 4, payW, 15,
                    () -> page.ask(SoukActions.DECIDE, List.of(id, "1")));
            SoukLook.button(g, font, refund, refundX, dy + 4, refundW, 15, false);
            page.hit("refund:" + order.id(), refundX, dy + 4, refundW, 15,
                    () -> page.ask(SoukActions.DECIDE, List.of(id, "0")));
            dy += DISPUTE_STEP;
        }
        return dy + 10 - y;
    }

    /** How an order stands, as a row says it and in its colour; {@code buying} for the buyer's own orders. */
    static State state(final SoukPayload.OrderRow order, final boolean buying) {
        final SoukLook.Colours c = SoukLook.c();
        return switch (order.state()) {
            case PAID -> order.kind() == 2 ? held(order, c) : new State(GameText.resolve(SoukTexts.BEING_SENT.with(
                    order.deliveredTo())), c.amber());
            case AT_TERMINAL -> new State(GameText.resolve(SoukTexts.WAITING_TERMINAL.with(order.deliveredTo())),
                    c.item());
            case DELIVERED -> order.kind() == 1 ? new State(GameText.resolve(buying ? SoukTexts.FILE_YOURS
                    : SoukTexts.DONE), c.green()) : new State(GameText.resolve(SoukTexts.DELIVERED_TO.with(
                    order.deliveredTo())), c.green());
            case CONFIRMED -> new State(GameText.resolve(SoukTexts.DONE), c.green());
            case DISPUTED -> new State(GameText.resolve(SoukTexts.IN_DISPUTE), c.red());
            case REFUNDED -> new State(GameText.resolve(SoukTexts.REFUNDED), c.dim());
            default -> new State("", c.dim());
        };
    }

    /* The TRC of an order of anything else, held until confirmed: the days left before the site pays alone. */
    private static State held(final SoukPayload.OrderRow order, final SoukLook.Colours c) {
        final long days = (order.ticksLeft() + DAY_TICKS - 1) / DAY_TICKS;
        return new State(GameText.resolve(days > 1 ? SoukTexts.HELD_DAYS.with(days) : SoukTexts.HELD_LAST_DAY.text()),
                c.amber());
    }

    /* Five stars to rate the seller with, or the rating given. */
    private static void rate(final SoukPage page, final GuiGraphics g, final Font font,
                             final SoukPayload.OrderRow order, final int x, final int y) {
        final SoukLook.Colours c = SoukLook.c();
        if (order.stars() > 0) {
            Draw.textScaled(g, font, GameText.resolve(SoukTexts.RATED.with(order.stars())), x - 20, y + 1, c.dim(),
                    SoukLook.SMALL);
            return;
        }
        final String rate = GameText.resolve(SoukTexts.RATE);
        Draw.textScaled(g, font, rate, x - 20, y + 1, c.dim(), SoukLook.SMALL);
        final int sx = x - 20 + (int) (font.width(rate) * SoukLook.SMALL) + 4;
        SoukLook.stars(g, sx, y, 0);
        for (int i = 0; i < 5; i++) {
            final String stars = Integer.toString(i + 1);
            final String id = Integer.toString(order.id());
            page.hit("rate:" + order.id() + ":" + (i + 1), sx + i * 6, y - 1, 6, 7,
                    () -> page.ask(SoukActions.RATE, List.of(id, stars)));
        }
    }

    private static String group(final long count) {
        return String.format(Locale.ROOT, "%,d", count);
    }

    /** How an order stands: the words and their colour. */
    record State(String text, int color) {
    }
}

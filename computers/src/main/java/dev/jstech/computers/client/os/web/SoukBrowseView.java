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
import dev.jstech.computers.souk.SoukPath;
import dev.jstech.computers.teracoin.Coin;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.guide.TextTable;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** OpenSouk's pages of listings: the home page and its kinds and searches, a listing, its check-out. */
final class SoukBrowseView {

    private static final int GRID_X = 113;
    private static final int GAP = 7;
    private static final int CARD_H = 88;
    /** A wallet to pay with: its name and what it holds, and under them where it is and what is on its way to it. */
    private static final int WALLET_ROW = 21;
    private static final int MENU_ROW = 15;
    private static final SoukPath.Page[] MENU = {SoukPath.Page.HOME, SoukPath.Page.ITEMS, SoukPath.Page.FILES,
        SoukPath.Page.OTHER};
    private static final TextKey[] MENU_LABELS = {SoukTexts.EVERYTHING, SoukTexts.ITEMS, SoukTexts.FILES,
        SoukTexts.ANYTHING};

    private SoukBrowseView() {
    }

    /** The home page: the kinds to browse on the left, the listings in cards on the right. */
    static int home(final SoukPage page, final GuiGraphics g, final Font font, final int x, final int y,
                    final int w) {
        final SoukLook.Colours c = SoukLook.c();
        final SoukPayload.View view = page.view();
        final SoukPath path = page.path();
        Draw.textScaled(g, font, GameText.resolve(SoukTexts.BROWSE), x + 12, y + 8, c.ink(), SoukLook.BIG);
        for (int i = 0; i < MENU.length; i++) {
            final int my = y + 28 + i * MENU_ROW;
            final boolean open = path.page() == MENU[i] && path.query().isEmpty();
            final String label = GameText.resolve(MENU_LABELS[i]);
            Draw.text(g, font, label, x + 12, my, open ? c.souk() : c.ink());
            final String to = MENU[i] == SoukPath.Page.HOME ? "/" : SoukPath.of(MENU[i]).target();
            page.hit("browse:" + i, x + 10, my - 3, font.width(label) + 6, 13, () -> page.go(to));
        }
        Draw.text(g, font, GameText.resolve(SoukTexts.SELLERS.of(view.site().sellers())), x + 12, y + 95, c.dim());
        Draw.text(g, font, GameText.resolve(SoukTexts.LISTINGS.of(view.site().listings())), x + 12, y + 106,
                c.dim());
        final int gx = x + GRID_X;
        final int gw = w - GRID_X - SoukLook.MARGIN;
        int gy = y + 8;
        if (!path.query().isEmpty()) {
            Draw.text(g, font, GameText.resolve(SoukTexts.RESULTS.with(path.query())), gx, gy, c.dim());
            gy += 14;
        }
        final List<SoukPayload.Card> cards = view.cards();
        if (cards.isEmpty()) {
            Draw.text(g, font, GameText.resolve(path.query().isEmpty() ? SoukTexts.NOTHING_LISTED.text()
                    : SoukTexts.NOTHING_MATCHES.with(path.query())), gx, gy, c.dim());
            return 120;
        }
        final int cols = Math.max(1, Math.min(4, (gw + GAP) / (80 + GAP)));
        final int cw = (gw - (cols - 1) * GAP) / cols;
        for (int i = 0; i < cards.size(); i++) {
            final int cx = gx + i % cols * (cw + GAP);
            final int cy = gy + i / cols * (CARD_H + GAP);
            card(g, font, cards.get(i), cx, cy, cw);
            final int id = cards.get(i).id();
            page.hit("card:" + id, cx, cy, cw, CARD_H, () -> page.go(SoukPath.listing(id).target()));
        }
        final int rows = (cards.size() + cols - 1) / cols;
        return Math.max(120, gy - y + rows * (CARD_H + GAP));
    }

    /** A listing's own page: its picture, its words, how the site holds it, where its items go, and its seller. */
    static int listing(final SoukPage page, final GuiGraphics g, final Font font, final int x, final int y,
                       final int w) {
        final SoukLook.Colours c = SoukLook.c();
        final SoukPayload.Card card = page.card();
        if (card == null) {
            Draw.text(g, font, GameText.resolve(SoukTexts.NO_LISTING), x + 12, y + 10, c.ink());
            return 30;
        }
        final SoukPayload.View view = page.view();
        SoukLook.card(g, x + 12, y + 10, 133, 133);
        SoukLook.picture(g, card.kind(), card.item(), x + 78, y + 76, 64);
        SoukLook.badge(g, font, card.kind(), x + 17, y + 15);
        final int tx = x + 157;
        final int rw = w - 157 - SoukLook.MARGIN;
        Draw.textScaled(g, font, Texts.clip(font, card.title(), (int) (rw / SoukLook.BIG)), tx, y + 10, c.ink(),
                SoukLook.BIG);
        Draw.textScaled(g, font, GameText.resolve(SoukTexts.PRICE.with(Trc.money(card.price()))), tx, y + 30,
                c.souk(), SoukLook.BIG);
        final int words = card.text().isEmpty() ? 0 : SoukLook.paragraph(g, font, card.text(), tx, y + 51, rw, 10,
                c.ink());
        final int by = y + 56 + Math.max(10, words);
        final String held = switch (card.kind()) {
            case 0 -> GameText.resolve(SoukTexts.HELD_ITEMS.with(card.count(), view.site().network(),
                    view.site().network()));
            case 1 -> GameText.resolve(SoukTexts.HELD_FILE);
            default -> GameText.resolve(SoukTexts.HELD_OTHER);
        };
        final int boxH = Math.max(44, font.split(Component.literal(held), rw - 14).size() * 11 + 10);
        g.fill(tx, by, tx + rw, by + boxH, c.noteGround());
        Draw.outline(g, tx, by, rw, boxH, c.noteEdge());
        SoukLook.paragraph(g, font, held, tx + 7, by + 6, rw - 14, 11, c.ink());
        int ny = by + boxH + 9;
        if (card.kind() == 0) {
            ny = ways(page, g, font, view, tx, ny, rw);
        }
        final int buyY = ny + 6;
        buy(page, g, font, card, tx, buyY, rw);
        seller(page, g, font, card, x + 12, y + 153);
        return Math.max(216, buyY + SoukLook.BUTTON_H + 24 - y);
    }

    /** The check-out: what is bought, and which of the account's wallets on this computer pays. */
    static int checkout(final SoukPage page, final GuiGraphics g, final Font font, final int x, final int y,
                        final int w) {
        final SoukLook.Colours c = SoukLook.c();
        final SoukPayload.Card card = page.card();
        final SoukPayload.View view = page.view();
        Draw.textScaled(g, font, GameText.resolve(SoukTexts.CHECK_OUT), x + 12, y + 8, c.ink(), SoukLook.BIG);
        if (card == null) {
            Draw.text(g, font, GameText.resolve(SoukTexts.NO_LISTING), x + 12, y + 30, c.ink());
            return 40;
        }
        if (!page.signedIn()) {
            Draw.text(g, font, GameText.resolve(SoukTexts.SIGN_IN_FIRST), x + 12, y + 30, c.ink());
            return 40;
        }
        final int cardW = 207;
        SoukLook.card(g, x + 12, y + 33, cardW, 70);
        SoukLook.picture(g, card.kind(), card.item(), x + 33, y + 52, card.kind() == 0 ? 24 : 16);
        Draw.text(g, font, Texts.clip(font, card.title(), cardW - 50), x + 54, y + 41, c.ink());
        final String from = card.place().isEmpty() ? GameText.resolve(SoukTexts.FROM_SELLER_ALONE.with(card.seller()))
                : GameText.resolve(SoukTexts.FROM_SELLER.with(card.seller(), card.place()));
        Draw.text(g, font, Texts.clip(font, from, cardW - 50), x + 54, y + 52, c.dim());
        Draw.text(g, font, GameText.resolve(SoukTexts.PRICE_LABEL), x + 20, y + 74, c.dim());
        final String price = GameText.resolve(SoukTexts.PRICE.with(Trc.money(card.price())));
        Draw.text(g, font, price, x + 12 + cardW - 8 - font.width(price), y + 74, c.ink());
        Draw.text(g, font, GameText.resolve(SoukTexts.SITE_FEE.with(percent(view.site().feePermille()))), x + 20,
                y + 86, c.dim());
        final String included = GameText.resolve(SoukTexts.INCLUDED);
        Draw.text(g, font, included, x + 12 + cardW - 8 - font.width(included), y + 86, c.dim());
        final int px = x + Math.max(233, (int) (w * 0.455));
        final int right = x + w - SoukLook.MARGIN;
        Draw.text(g, font, GameText.resolve(SoukTexts.PAY_WITH), px, y + 36, c.ink());
        int row = 0;
        String chosen = page.payWallet;
        for (final SoukPayload.WalletRow wallet : view.wallets()) {
            if (!wallet.added()) {
                continue;
            }
            final int ry = y + 49 + row * WALLET_ROW;
            final boolean ethera = Coin.of(wallet.address()) == Coin.ETA;
            final boolean usable = !ethera && !wallet.path().isEmpty();
            if (chosen.isEmpty() && usable) {
                chosen = wallet.path();
                page.payWallet = chosen;
            }
            final boolean picked = usable && wallet.path().equals(chosen);
            SoukLook.tick(g, px, ry, picked);
            final int ink = usable ? c.ink() : c.dim();
            final String balance = GameText.resolve(SoukTexts.AMOUNT.with(Trc.money(wallet.balance()),
                    ethera ? "ETA" : "TRC"));
            Draw.text(g, font, balance, right - font.width(balance), ry, ink);
            Draw.text(g, font, Texts.clip(font, wallet.label(), right - px - 19 - font.width(balance)), px + 13, ry,
                    ink);
            // Under its name where it is, and under what it holds what is on its way to it.
            final String waits = wallet.pending() > 0L ? SoukAccountView.waiting(wallet) : "";
            final int waitsW = Math.round(font.width(waits) * SoukLook.SMALL);
            Draw.textScaled(g, font, waits, right - waitsW, ry + 10, c.dim(), SoukLook.SMALL);
            final String where = ethera ? GameText.resolve(SoukTexts.ETHERA_ONLY) : wallet.path().isEmpty()
                    ? GameText.resolve(SoukTexts.NOT_HERE) : SoukAccountView.where(wallet.where());
            Draw.textScaled(g, font, Texts.clip(font, where, (int) ((right - px - 19 - waitsW) / SoukLook.SMALL)),
                    px + 13, ry + 10, c.dim(), SoukLook.SMALL);
            if (usable) {
                final String path = wallet.path();
                page.hit("wallet:" + row, px, ry - 2, right - px, WALLET_ROW - 2, () -> page.payWallet = path);
            }
            row++;
        }
        final int by = y + 49 + Math.max(2, row) * WALLET_ROW + 4;
        SoukLook.button(g, font, GameText.resolve(SoukTexts.PAY_BUTTON), px, by, 140, SoukLook.BUTTON_H, true);
        final String wallet = chosen;
        page.hit("pay", px, by, 140, SoukLook.BUTTON_H, () -> page.ask(SoukActions.PAY,
                List.of(Integer.toString(card.id()), wallet, Integer.toString(page.way))));
        Draw.text(g, font, GameText.resolve(SoukTexts.WALLET_OPENS), px, by + 28, c.dim());
        Draw.text(g, font, GameText.resolve(SoukTexts.NEVER_KEYS), px, by + 38, c.dim());
        if (row == 0 || chosen.isEmpty()) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(SoukTexts.NO_WALLET_HERE), right - px), px,
                    by + 50, c.amber());
        }
        return Math.max(140, by + 60 - y);
    }

    /** A listing's card, as the home page shows it. */
    static void card(final GuiGraphics g, final Font font, final SoukPayload.Card card, final int cx, final int cy,
                     final int cw) {
        final SoukLook.Colours c = SoukLook.c();
        SoukLook.card(g, cx, cy, cw, CARD_H);
        SoukLook.picture(g, card.kind(), card.item(), cx + cw / 2, cy + 23, card.kind() == 0 ? 32 : 24);
        SoukLook.badge(g, font, card.kind(), cx + 4, cy + 4);
        title(g, font, card.title(), cx + 5, cy + 44, cw - 8, c.ink());
        Draw.text(g, font, GameText.resolve(SoukTexts.PRICE.with(Trc.money(card.price()))), cx + 5, cy + 56,
                c.souk());
        SoukLook.stars(g, cx + 5, cy + 69, card.ratingTenths());
        Draw.textScaled(g, font, Texts.clip(font, card.seller(), (int) ((cw - 43) / SoukLook.SMALL)), cx + 38,
                cy + 69, c.dim(), SoukLook.SMALL);
        Draw.textScaled(g, font, note(card), cx + 5, cy + 78, c.dim(), SoukLook.SMALL);
    }

    /* A listing's name on its card: on one line where it fits, else small on two, cut only past those. */
    private static void title(final GuiGraphics g, final Font font, final String title, final int x, final int y,
                              final int w, final int ink) {
        if (font.width(title) <= w) {
            Draw.text(g, font, title, x, y, ink);
            return;
        }
        final int room = (int) (w / SoukLook.SMALL);
        final List<String> lines = TextTable.wrap(title, room, font::width);
        Draw.textScaled(g, font, lines.getFirst(), x, y - 2, ink, SoukLook.SMALL);
        if (lines.size() > 1) {
            Draw.textScaled(g, font, Texts.clip(font, String.join(" ", lines.subList(1, lines.size())), room), x,
                    y + 5, ink, SoukLook.SMALL);
        }
    }

    /** {@code permille} as a percentage, a tenth shown only when there is one. */
    static String percent(final int permille) {
        return permille % 10 == 0 ? permille / 10 + "%" : String.format(Locale.ROOT, "%.1f%%", permille / 10.0);
    }

    /* Where the listing's items may go: the computer's network, and each terminal of the site's. */
    private static int ways(final SoukPage page, final GuiGraphics g, final Font font, final SoukPayload.View view,
                            final int tx, final int y, final int rw) {
        final SoukLook.Colours c = SoukLook.c();
        Draw.text(g, font, GameText.resolve(SoukTexts.DELIVER_TO), tx, y, c.dim());
        final List<SoukPayload.Deliver> ways = view.deliver();
        boolean any = false;
        for (int i = 0; i < ways.size(); i++) {
            final SoukPayload.Deliver way = ways.get(i);
            final int oy = y + 12 + i * 13;
            if (page.way == i && !way.allowed()) {
                page.way = firstAllowed(ways);
            }
            SoukLook.tick(g, tx, oy, page.way == i && way.allowed());
            final TextKey label = way.terminal() ? SoukTexts.A_TERMINAL
                    : way.name().equals(view.site().network()) ? SoukTexts.MY_NETWORK_OWN
                    : way.allowed() ? SoukTexts.MY_NETWORK_FEDERATED : SoukTexts.MY_NETWORK_CLOSED;
            Draw.text(g, font, Texts.clip(font, GameText.resolve(label.with(way.name())), rw - 13), tx + 13, oy,
                    way.allowed() ? c.ink() : c.dim());
            if (way.allowed()) {
                any = true;
                final int index = i;
                page.hit("way:" + i, tx, oy - 2, rw, 12, () -> page.way = index);
            }
        }
        if (!any) {
            final int oy = y + 12 + ways.size() * 13;
            Draw.text(g, font, Texts.clip(font, GameText.resolve(SoukTexts.NO_WAY), rw), tx, oy, c.amber());
            return oy + 13;
        }
        return y + 12 + ways.size() * 13;
    }

    private static int firstAllowed(final List<SoukPayload.Deliver> ways) {
        for (int i = 0; i < ways.size(); i++) {
            if (ways.get(i).allowed()) {
                return i;
            }
        }
        return 0;
    }

    /* The buy button and what pays, or why it cannot be bought. */
    private static void buy(final SoukPage page, final GuiGraphics g, final Font font, final SoukPayload.Card card,
                            final int tx, final int y, final int rw) {
        final SoukLook.Colours c = SoukLook.c();
        final SoukPayload.View view = page.view();
        if (!card.open()) {
            Draw.text(g, font, GameText.resolve(card.arriving() ? SoukTexts.ARRIVING : SoukTexts.SOLD_OUT), tx, y + 5,
                    c.dim());
            return;
        }
        if (!page.signedIn()) {
            final String label = GameText.resolve(SoukTexts.SIGN_IN_TO_BUY);
            SoukLook.button(g, font, label, tx, y, 107, SoukLook.BUTTON_H, true);
            page.hit("buy", tx, y, 107, SoukLook.BUTTON_H, () -> page.go("/signin"));
            return;
        }
        if (card.seller().equalsIgnoreCase(view.account())) {
            Draw.text(g, font, GameText.resolve(SoukTexts.YOUR_LISTING), tx, y + 5, c.dim());
            final int bx = tx + font.width(GameText.resolve(SoukTexts.YOUR_LISTING)) + 10;
            SoukLook.button(g, font, GameText.resolve(SoukTexts.TAKE_DOWN), bx, y, 80, SoukLook.BUTTON_H, false);
            page.hit("takedown", bx, y, 80, SoukLook.BUTTON_H, () -> page.ask(SoukActions.TAKE_DOWN,
                    List.of(Integer.toString(card.id()))));
            return;
        }
        SoukLook.button(g, font, GameText.resolve(SoukTexts.BUY_FOR.with(Trc.money(card.price()))), tx, y, 107,
                SoukLook.BUTTON_H, true);
        page.hit("buy", tx, y, 107, SoukLook.BUTTON_H, () -> page.go(SoukPath.checkout(card.id()).target()));
        final SoukPayload.WalletRow wallet = payingWallet(view);
        final String text = wallet == null ? GameText.resolve(SoukTexts.NO_WALLET_HERE)
                : GameText.resolve((card.kind() == 0 ? SoukTexts.PAID_FROM_ITEMS : card.kind() == 1
                ? SoukTexts.PAID_FROM_FILE : SoukTexts.PAID_FROM_OTHER).with(SoukAccountView.fileName(wallet)));
        // Beside the button where it fits, else under it: the last words are the ones that say when the money goes.
        final int ink = wallet == null ? c.amber() : c.dim();
        if (font.width(text) <= rw - 115) {
            Draw.text(g, font, text, tx + 115, y + 5, ink);
        } else {
            Draw.text(g, font, Texts.clip(font, text, rw), tx, y + SoukLook.BUTTON_H + 4, ink);
        }
    }

    /* The account's first wallet on this computer that pays in TRC, or null. */
    @Nullable
    private static SoukPayload.WalletRow payingWallet(final SoukPayload.View view) {
        for (final SoukPayload.WalletRow wallet : view.wallets()) {
            if (wallet.added() && !wallet.path().isEmpty() && Coin.of(wallet.address()) != Coin.ETA) {
                return wallet;
            }
        }
        return null;
    }

    /* The seller's card: name, stars and rating, first day, and a way to write to them. */
    private static void seller(final SoukPage page, final GuiGraphics g, final Font font, final SoukPayload.Card card,
                               final int x, final int y) {
        final SoukLook.Colours c = SoukLook.c();
        SoukLook.card(g, x, y, 133, 54);
        Draw.text(g, font, Texts.clip(font, card.seller(), 120), x + 5, y + 5, c.ink());
        SoukLook.stars(g, x + 5, y + 19, card.ratingTenths());
        final String stars = card.ratingTenths() / 10 + "." + card.ratingTenths() % 10;
        final String rating = card.ratingTenths() == 0
                ? GameText.resolve(SoukTexts.NO_RATINGS.with(card.sellerSales()))
                : card.sellerSales() == 1 ? GameText.resolve(SoukTexts.RATING_ONE.with(stars))
                : GameText.resolve(SoukTexts.RATING.with(stars, card.sellerSales()));
        Draw.textScaled(g, font, rating, x + 37, y + 19, c.dim(), SoukLook.SMALL);
        Draw.textScaled(g, font, GameText.resolve(SoukTexts.SINCE.with(card.sellerSince())), x + 5, y + 31, c.dim(),
                SoukLook.SMALL);
        final String message = GameText.resolve(SoukTexts.MESSAGE_SELLER);
        Draw.textScaled(g, font, message, x + 5, y + 41, c.souk(), SoukLook.SMALL);
        page.hit("message", x + 3, y + 39, (int) (font.width(message) * SoukLook.SMALL) + 4, 9,
                () -> page.go("/messages?to=" + card.seller()));
    }

    /* What a card says under its seller: the seller's sales, a file's copies, or that the TRC are held. */
    private static String note(final SoukPayload.Card card) {
        if (!card.open()) {
            return GameText.resolve(card.arriving() ? SoukTexts.ARRIVING : SoukTexts.SOLD);
        }
        return switch (card.kind()) {
            case 0 -> card.sellerSales() == 1 ? GameText.resolve(SoukTexts.ONE_SALE)
                    : GameText.resolve(SoukTexts.SALES.with(card.sellerSales()));
            case 1 -> card.sold() > 0 ? GameText.resolve(SoukTexts.COPIES.with(card.sold()))
                    : GameText.resolve(SoukTexts.COPY_EACH);
            default -> GameText.resolve(SoukTexts.HELD_UNTIL_DONE);
        };
    }
}

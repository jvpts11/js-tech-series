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
import dev.jstech.computers.souk.SoukSite;
import dev.jstech.computers.teracoin.Coin;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * OpenSouk's pages of an account: making one and signing in, and, signed in, its profile, its wallets, what it sells,
 * its password, and its messages.
 */
final class SoukAccountView {

    private static final int CARD_HALF = 147;
    private static final int MENU_ROW = 15;
    private static final int MAIN_X = 107;
    private static final int ROW = 23;
    private static final SoukPath.Page[] MENU = {SoukPath.Page.PROFILE, SoukPath.Page.WALLETS, SoukPath.Page.SELLING,
        SoukPath.Page.ORDERS, SoukPath.Page.SECURITY, SoukPath.Page.MESSAGES};
    private static final TextKey[] MENU_LABELS = {SoukTexts.PROFILE, SoukTexts.WALLETS, SoukTexts.SELLING,
        SoukTexts.BUYING, SoukTexts.SECURITY, SoukTexts.MESSAGES};

    private SoukAccountView() {
    }

    /** Make your seller account: a name, a password, and this computer's wallet its sales are paid into. */
    static int join(final SoukPage page, final GuiGraphics g, final Font font, final int x, final int y,
                    final int w) {
        final SoukLook.Colours c = SoukLook.c();
        final int cx = x + w / 2;
        SoukLook.card(g, cx - CARD_HALF, y + 14, 2 * CARD_HALF, 177);
        final String title = GameText.resolve(SoukTexts.MAKE_ACCOUNT);
        Draw.textScaled(g, font, title, cx - (int) (font.width(title) * SoukLook.BIG / 2), y + 23, c.ink(),
                SoukLook.BIG);
        final int fx = cx - 60;
        final int fw = 196;
        int fy = y + 46;
        formField(page, g, font, "name", SoukTexts.FIELD_NAME, cx, fx, fy, fw, false);
        fy += 21;
        formField(page, g, font, "password", SoukTexts.FIELD_PASSWORD, cx, fx, fy, fw, true);
        fy += 21;
        Draw.text(g, font, GameText.resolve(SoukTexts.FIELD_PAID_TO), cx - 136, fy + 4, c.dim());
        final List<SoukPayload.WalletRow> wallets = trcWallets(page.view().wallets());
        if (page.joinWallet.isEmpty() && !wallets.isEmpty()) {
            page.joinWallet = wallets.getFirst().path();
        }
        final SoukPayload.WalletRow chosen = byPath(wallets, page.joinWallet);
        g.fill(fx, fy, fx + fw, fy + SoukLook.FIELD_H, c.card());
        Draw.outline(g, fx, fy, fw, SoukLook.FIELD_H, c.edge());
        final String shown = chosen == null ? GameText.resolve(SoukTexts.NO_WALLETS)
                : GameText.resolve(SoukTexts.PAID_TO_LINE.with(SoukLook.shortAddress(chosen.address()),
                fileName(chosen)));
        Draw.text(g, font, Texts.clip(font, shown, fw - 10), fx + 5, fy + 4, chosen == null ? c.amber() : c.ink());
        page.hit("paidto", fx, fy, fw, SoukLook.FIELD_H, () -> page.joinWallet = next(wallets, page.joinWallet));
        fy += 21;
        Draw.text(g, font, GameText.resolve(SoukTexts.JOIN_NOTE_PAID), cx - 136, fy + 3, c.dim());
        Draw.text(g, font, GameText.resolve(SoukTexts.JOIN_NOTE_SITE), cx - 136, fy + 14, c.dim());
        final int by = fy + 31;
        SoukLook.button(g, font, GameText.resolve(SoukTexts.MAKE_BUTTON), cx - 136, by, 272, SoukLook.BUTTON_H, true);
        final Runnable make = () -> page.ask(SoukActions.JOIN, List.of(page.field("name", 24, false).text(),
                page.field("password", 32, true).text(), page.joinWallet));
        page.hit("join", cx - 136, by, 272, SoukLook.BUTTON_H, make);
        page.onEnter("password", make);
        link(page, g, font, "tosignin", SoukTexts.HAVE_ACCOUNT, cx, y + 196, "/signin");
        return 220;
    }

    /** Sign in to OpenSouk: a name and a password. */
    static int signIn(final SoukPage page, final GuiGraphics g, final Font font, final int x, final int y,
                      final int w) {
        final SoukLook.Colours c = SoukLook.c();
        final int cx = x + w / 2;
        SoukLook.card(g, cx - CARD_HALF, y + 14, 2 * CARD_HALF, 120);
        final String title = GameText.resolve(SoukTexts.SIGN_IN_TITLE);
        Draw.textScaled(g, font, title, cx - (int) (font.width(title) * SoukLook.BIG / 2), y + 23, c.ink(),
                SoukLook.BIG);
        final int fx = cx - 60;
        formField(page, g, font, "name", SoukTexts.FIELD_NAME, cx, fx, y + 46, 196, false);
        formField(page, g, font, "password", SoukTexts.FIELD_PASSWORD, cx, fx, y + 67, 196, true);
        final Runnable signIn = () -> page.ask(SoukActions.SIGN_IN, List.of(page.field("name", 24, false).text(),
                page.field("password", 32, true).text()));
        SoukLook.button(g, font, GameText.resolve(SoukTexts.SIGN_IN), cx - 136, y + 92, 272, SoukLook.BUTTON_H, true);
        page.hit("signin-button", cx - 136, y + 92, 272, SoukLook.BUTTON_H, signIn);
        page.onEnter("password", signIn);
        link(page, g, font, "tojoin", SoukTexts.NO_ACCOUNT, cx, y + 116, "/join");
        return 150;
    }

    /** The account's own pages, its menu on the left. */
    static int account(final SoukPage page, final GuiGraphics g, final Font font, final int x, final int y,
                       final int w) {
        final SoukLook.Colours c = SoukLook.c();
        if (!page.signedIn()) {
            Draw.text(g, font, GameText.resolve(SoukTexts.SIGN_IN_FIRST), x + 12, y + 10, c.ink());
            return 30;
        }
        final SoukPath.Page open = page.path().page();
        for (int i = 0; i < MENU.length; i++) {
            final int my = y + 13 + i * MENU_ROW;
            final String label = GameText.resolve(MENU_LABELS[i]);
            Draw.text(g, font, label, x + 12, my, MENU[i] == open ? c.souk() : c.ink());
            final String to = SoukPath.of(MENU[i]).target();
            page.hit("menu:" + i, x + 10, my - 3, font.width(label) + 6, 13, () -> page.go(to));
        }
        if (SoukSite.isAdmin(page.view().account())) {
            final int my = y + 13 + MENU.length * MENU_ROW;
            final String label = GameText.resolve(SoukTexts.SITE_ADMIN);
            Draw.text(g, font, label, x + 12, my, c.ink());
            page.hit("menu:admin", x + 10, my - 3, font.width(label) + 6, 13,
                    () -> page.go(SoukPath.of(SoukPath.Page.ADMIN).target()));
        }
        final int mx = x + MAIN_X;
        final int mw = w - MAIN_X - SoukLook.MARGIN;
        return switch (open) {
            case WALLETS -> wallets(page, g, font, mx, y, mw);
            case SELLING -> selling(page, g, font, mx, y, mw);
            case SECURITY -> security(page, g, font, mx, y, mw);
            default -> profile(page, g, font, mx, y, mw);
        };
    }

    /** The messages to and from the account, and one to write to the account the address names. */
    static int messages(final SoukPage page, final GuiGraphics g, final Font font, final int x, final int y,
                        final int w) {
        final SoukLook.Colours c = SoukLook.c();
        Draw.textScaled(g, font, GameText.resolve(SoukTexts.MESSAGES), x + 12, y + 8, c.ink(), SoukLook.BIG);
        if (!page.signedIn()) {
            Draw.text(g, font, GameText.resolve(SoukTexts.SIGN_IN_FIRST), x + 12, y + 31, c.ink());
            return 50;
        }
        int my = y + 31;
        final String to = page.path().query();
        if (!to.isEmpty()) {
            Draw.text(g, font, GameText.resolve(SoukTexts.WRITE_TO.with(to)), x + 12, my + 4, c.dim());
            final SoukField field = page.field("message", 200, false);
            final int fw = w - 2 * SoukLook.MARGIN - 70;
            SoukLook.field(g, font, field, x + 12, my + 15, fw, "", page.caret());
            page.hit("message", x + 12, my + 15, fw, SoukLook.FIELD_H, () -> {
            });
            final Runnable send = () -> page.ask(SoukActions.MESSAGE, List.of(to, "0", field.text()));
            SoukLook.button(g, font, GameText.resolve(SoukTexts.SEND), x + 18 + fw, my + 14, 58, SoukLook.BUTTON_H,
                    true);
            page.hit("send", x + 18 + fw, my + 14, 58, SoukLook.BUTTON_H, send);
            page.onEnter("message", send);
            my += 42;
        }
        final List<SoukPayload.MessageRow> messages = page.view().messages();
        if (messages.isEmpty()) {
            Draw.text(g, font, GameText.resolve(SoukTexts.NO_MESSAGES), x + 12, my, c.dim());
            return my + 20 - y;
        }
        for (final SoukPayload.MessageRow message : messages) {
            SoukLook.card(g, x + 12, my, w - 2 * SoukLook.MARGIN, 26);
            Draw.textScaled(g, font, GameText.resolve(SoukTexts.MESSAGE_LINE.with(message.from(), message.to(),
                    message.day())), x + 18, my + 4, c.dim(), SoukLook.SMALL);
            Draw.text(g, font, Texts.clip(font, message.text(), w - 2 * SoukLook.MARGIN - 12), x + 18, my + 14,
                    c.ink());
            final String other = message.from().equalsIgnoreCase(page.view().account()) ? message.to()
                    : message.from();
            page.hit("reply:" + messages.indexOf(message), x + 12, my, w - 2 * SoukLook.MARGIN, 26,
                    () -> page.go("/messages?to=" + other));
            my += 30;
        }
        return my - y + 10;
    }

    /** What a wallet has been sent and waits for a block. */
    static String waiting(final SoukPayload.WalletRow wallet) {
        final Coin coin = Coin.of(wallet.address()) == Coin.ETA ? Coin.ETA : Coin.TRC;
        return GameText.resolve(SoukTexts.TO_CONFIRM.with(SoukTexts.AMOUNT.with(Trc.money(wallet.pending()),
                coin.symbol())));
    }

    /** Where a wallet is, as a line says it: a computer's Crypto Wallet, or a hardware wallet. */
    static String where(final String where) {
        if (where.startsWith(SoukActions.WHERE_COMPUTER)) {
            return GameText.resolve(SoukTexts.WALLET_ON.with(where.substring(SoukActions.WHERE_COMPUTER.length())));
        }
        return GameText.resolve(SoukTexts.HARDWARE);
    }

    /** A wallet's file name as a line shows it: its name and ending, or its name alone for a Coldkey. */
    static String fileName(final SoukPayload.WalletRow wallet) {
        return SoukActions.WHERE_COLDKEY.equals(wallet.where()) ? wallet.label() : wallet.label() + ".wallet";
    }

    /* Your wallets: each with its coin, balance and use, then those of this computer to add, and the payout. */
    private static int wallets(final SoukPage page, final GuiGraphics g, final Font font, final int x, final int y,
                               final int w) {
        final SoukLook.Colours c = SoukLook.c();
        Draw.textScaled(g, font, GameText.resolve(SoukTexts.YOUR_WALLETS), x, y + 15, c.ink(), SoukLook.BIG);
        // The page's margin is room enough for a line the table's width just misses, as the approved page lets it.
        Draw.text(g, font, Texts.clip(font, GameText.resolve(SoukTexts.ONE_ACCOUNT), w + SoukLook.MARGIN - 2), x,
                y + 32, c.dim());
        final int coinX = x + (int) (w * 0.61);
        final int balanceX = x + (int) (w * 0.68);
        final int useX = x + (int) (w * 0.83);
        g.fill(x, y + 43, x + w, y + 55, c.search());
        Draw.text(g, font, GameText.resolve(SoukTexts.COLUMN_WALLET), x + 4, y + 46, c.dim());
        Draw.text(g, font, GameText.resolve(SoukTexts.COLUMN_COIN), coinX, y + 46, c.dim());
        Draw.text(g, font, GameText.resolve(SoukTexts.COLUMN_BALANCE), balanceX, y + 46, c.dim());
        Draw.text(g, font, GameText.resolve(SoukTexts.COLUMN_USE), useX, y + 46, c.dim());
        final List<SoukPayload.WalletRow> mine = new ArrayList<>();
        final List<SoukPayload.WalletRow> here = new ArrayList<>();
        for (final SoukPayload.WalletRow wallet : page.view().wallets()) {
            (wallet.added() ? mine : here).add(wallet);
        }
        int ry = y + 58;
        for (final SoukPayload.WalletRow wallet : mine) {
            final boolean ethera = Coin.of(wallet.address()) == Coin.ETA;
            if (wallet.receives()) {
                g.fill(x, ry - 3, x + w, ry + ROW - 5, c.picked());
            }
            Draw.text(g, font, Texts.clip(font, wallet.label(), coinX - x - 8), x + 4, ry + 2, c.ink());
            Draw.textScaled(g, font, GameText.resolve(SoukTexts.WHERE_LINE.with(where(wallet.where()),
                    SoukLook.shortAddress(wallet.address()))), x + 4, ry + 12, c.dim(), SoukLook.SMALL);
            final String symbol = (ethera ? Coin.ETA : Coin.TRC).symbol();
            Draw.text(g, font, symbol, coinX, ry + 2, c.ink());
            Draw.text(g, font, GameText.resolve(SoukTexts.AMOUNT.with(Trc.money(wallet.balance()), symbol)), balanceX,
                    ry + 2, c.souk());
            if (wallet.pending() > 0L) {
                Draw.textScaled(g, font, waiting(wallet), balanceX, ry + 12, c.dim(), SoukLook.SMALL);
            }
            final TextKey use = ethera ? SoukTexts.USE_PAYS : wallet.receives()
                    ? (SoukActions.WHERE_COLDKEY.equals(wallet.where()) ? SoukTexts.USE_PAID : SoukTexts.USE_BOTH)
                    : SoukActions.WHERE_COLDKEY.equals(wallet.where()) ? SoukTexts.USE_HAND : SoukTexts.USE_PAYS;
            final int useRoom = x + w + SoukLook.MARGIN - 2 - useX;
            Draw.text(g, font, Texts.clip(font, GameText.resolve(use), useRoom), useX, ry + 2, c.ink());
            if (!wallet.receives()) {
                final String remove = GameText.resolve(SoukTexts.REMOVE);
                Draw.textScaled(g, font, remove, useX, ry + 12, c.souk(), SoukLook.SMALL);
                final String address = wallet.address();
                page.hit("remove:" + mine.indexOf(wallet), useX, ry + 11, (int) (font.width(remove) * SoukLook.SMALL)
                        + 2, 8, () -> page.ask(SoukActions.REMOVE_WALLET, List.of(address)));
            }
            ry += ROW;
        }
        final int ay = ry + 6;
        SoukLook.button(g, font, GameText.resolve(SoukTexts.ADD_WALLET), x, ay, 93, 16, true);
        page.hit("addwallet", x, ay, 93, 16, () -> page.adding = !page.adding);
        Draw.text(g, font, Texts.clip(font, GameText.resolve(SoukTexts.ADD_NOTE), w - 100), x + 100, ay + 4, c.dim());
        int fy = ay + 27;
        if (page.adding) {
            Draw.text(g, font, GameText.resolve(here.isEmpty() ? SoukTexts.NO_WALLETS : SoukTexts.ON_THIS_COMPUTER),
                    x, fy, c.dim());
            fy += 12;
            for (final SoukPayload.WalletRow wallet : here) {
                Draw.text(g, font, Texts.clip(font, GameText.resolve(SoukTexts.PAID_TO_LINE.with(
                        SoukLook.shortAddress(wallet.address()), fileName(wallet))), w - 60), x + 4, fy + 3, c.ink());
                SoukLook.button(g, font, GameText.resolve(SoukTexts.ADD), x + w - 50, fy, 50, 14, false);
                final String path = wallet.path();
                page.hit("add:" + here.indexOf(wallet), x + w - 50, fy, 50, 14,
                        () -> page.ask(SoukActions.ADD_WALLET, List.of(path)));
                fy += 17;
            }
            fy += 6;
        }
        final int fieldX = x + (int) (w * 0.37);
        final int fieldW = Math.min(160, w - (fieldX - x));
        Draw.text(g, font, GameText.resolve(SoukTexts.PAYOUTS_GO), x, fy + 4, c.ink());
        final SoukPayload.WalletRow paid = mine.stream().filter(SoukPayload.WalletRow::receives).findFirst()
                .orElse(null);
        box(g, font, paid == null ? "" : GameText.resolve(SoukTexts.PAYOUT_LINE.with(paid.label(), "TRC")), fieldX,
                fy, fieldW);
        final List<SoukPayload.WalletRow> payable = mine.stream().filter(one -> Coin.of(one.address()) != Coin.ETA)
                .toList();
        page.hit("payout", fieldX, fy, fieldW, SoukLook.FIELD_H, () -> {
            final String now = paid == null ? "" : paid.address();
            for (int i = 0; i < payable.size(); i++) {
                if (payable.get(i).address().equals(now)) {
                    page.ask(SoukActions.SET_PAYOUT, List.of(payable.get((i + 1) % payable.size()).address()));
                    return;
                }
            }
        });
        fy += 20;
        Draw.text(g, font, GameText.resolve(SoukTexts.YOU_PAY_WITH), x, fy + 4, c.ink());
        box(g, font, GameText.resolve(SoukTexts.ASK_EACH), fieldX, fy, fieldW);
        return fy + 30 - y;
    }

    /* The profile: the account's name, its rating and record, and Sign out. */
    private static int profile(final SoukPage page, final GuiGraphics g, final Font font, final int x, final int y,
                               final int w) {
        final SoukLook.Colours c = SoukLook.c();
        final SoukPayload.View view = page.view();
        Draw.textScaled(g, font, view.account(), x, y + 15, c.ink(), SoukLook.BIG);
        int ly = y + 36;
        int sales = 0;
        for (final SoukPayload.OrderRow order : view.orders()) {
            if (order.released()) {
                sales++;
            }
        }
        Draw.text(g, font, GameText.resolve(SoukTexts.SALES.with(sales)), x, ly, c.dim());
        ly += 18;
        Draw.text(g, font, GameText.resolve(SoukTexts.YOUR_LISTINGS), x, ly, c.ink());
        ly += 13;
        ly = listingRows(page, g, font, x, ly, w, false);
        final String out = GameText.resolve(SoukTexts.SIGN_OUT);
        SoukLook.button(g, font, out, x, ly + 8, 80, SoukLook.BUTTON_H, false);
        page.hit("signout", x, ly + 8, 80, SoukLook.BUTTON_H, () -> page.ask(SoukActions.SIGN_OUT, List.of()));
        return ly + 34 - y;
    }

    /* Selling: the account's listings, each to take down while open, and its sales. */
    private static int selling(final SoukPage page, final GuiGraphics g, final Font font, final int x, final int y,
                               final int w) {
        final SoukLook.Colours c = SoukLook.c();
        Draw.textScaled(g, font, GameText.resolve(SoukTexts.YOUR_LISTINGS), x, y + 15, c.ink(), SoukLook.BIG);
        int ly = listingRows(page, g, font, x, y + 34, w, true);
        ly += 10;
        Draw.textScaled(g, font, GameText.resolve(SoukTexts.YOUR_SALES), x, ly, c.ink(), SoukLook.BIG);
        ly += 18;
        for (final SoukPayload.OrderRow order : page.view().orders()) {
            SoukLook.card(g, x, ly, w, 24);
            SoukLook.badge(g, font, order.kind(), x + 5, ly + 4);
            Draw.text(g, font, Texts.clip(font, order.title(), w / 2), x + 45, ly + 4, c.ink());
            Draw.textScaled(g, font, GameText.resolve(SoukTexts.SOLD_TO.with(order.buyer(),
                    Trc.money(order.price()))), x + 45, ly + 14, c.dim(), SoukLook.SMALL);
            final SoukOrdersView.State state = SoukOrdersView.state(order, false);
            Draw.text(g, font, Texts.clip(font, state.text(), w / 2 - 50), x + w / 2 + 40, ly + 8, state.color());
            ly += 28;
        }
        return ly + 10 - y;
    }

    /* Security: the password changed, the old one given. */
    private static int security(final SoukPage page, final GuiGraphics g, final Font font, final int x, final int y,
                                final int w) {
        final SoukLook.Colours c = SoukLook.c();
        Draw.textScaled(g, font, GameText.resolve(SoukTexts.CHANGE_PASSWORD), x, y + 15, c.ink(), SoukLook.BIG);
        final int fw = Math.min(200, w - 60);
        int fy = y + 36;
        for (final String name : List.of("old", "new")) {
            final TextKey caption = name.equals("old") ? SoukTexts.FIELD_OLD : SoukTexts.FIELD_NEW;
            Draw.text(g, font, GameText.resolve(caption), x, fy + 4, c.dim());
            final SoukField field = page.field(name, 32, true);
            SoukLook.field(g, font, field, x + 50, fy, fw, "", page.caret());
            page.hit(name, x + 50, fy, fw, SoukLook.FIELD_H, () -> {
            });
            fy += 21;
        }
        final Runnable save = () -> page.ask(SoukActions.SET_PASSWORD, List.of(page.field("old", 32, true).text(),
                page.field("new", 32, true).text()));
        SoukLook.button(g, font, GameText.resolve(SoukTexts.SAVE), x + 50, fy + 2, 80, SoukLook.BUTTON_H, true);
        page.hit("save", x + 50, fy + 2, 80, SoukLook.BUTTON_H, save);
        page.onEnter("new", save);
        Draw.text(g, font, Texts.clip(font, GameText.resolve(SoukTexts.SECURITY_NOTE), w), x, fy + 28, c.dim());
        return fy + 50 - y;
    }

    /* The account's listings, one row each, open or closed, Take it down beside an open one when asked. */
    private static int listingRows(final SoukPage page, final GuiGraphics g, final Font font, final int x,
                                   final int y, final int w, final boolean takeDown) {
        final SoukLook.Colours c = SoukLook.c();
        final List<SoukPayload.Card> cards = page.view().cards();
        if (cards.isEmpty()) {
            Draw.text(g, font, GameText.resolve(SoukTexts.NO_LISTINGS_YET), x, y, c.dim());
            return y + 14;
        }
        int ly = y;
        for (final SoukPayload.Card card : cards) {
            SoukLook.card(g, x, ly, w, 20);
            SoukLook.badge(g, font, card.kind(), x + 5, ly + 5);
            Draw.text(g, font, Texts.clip(font, card.title(), w / 2), x + 45, ly + 6, c.ink());
            final String price = GameText.resolve(SoukTexts.PRICE.with(Trc.money(card.price())));
            Draw.text(g, font, price, x + w / 2 + 50, ly + 6, c.souk());
            final String state = GameText.resolve(card.open() ? SoukTexts.OPEN : card.arriving() ? SoukTexts.ARRIVING
                    : SoukTexts.CLOSED);
            Draw.text(g, font, state, x + w - 100, ly + 6, card.open() ? c.green() : c.dim());
            final int id = card.id();
            page.hit("listing:" + id, x, ly, w - 60, 20, () -> page.go(SoukPath.listing(id).target()));
            if (takeDown && (card.open() || card.arriving())) {
                SoukLook.button(g, font, GameText.resolve(SoukTexts.TAKE_DOWN), x + w - 56, ly + 3, 52, 14, false);
                page.hit("takedown:" + id, x + w - 56, ly + 3, 52, 14, () -> page.ask(SoukActions.TAKE_DOWN,
                        List.of(Integer.toString(id))));
            }
            ly += 24;
        }
        return ly;
    }

    private static void formField(final SoukPage page, final GuiGraphics g, final Font font, final String name,
                                  final TextKey label, final int cx, final int fx, final int fy, final int fw,
                                  final boolean masked) {
        Draw.text(g, font, GameText.resolve(label), cx - 136, fy + 4, SoukLook.c().dim());
        final SoukField field = page.field(name, masked ? 32 : 24, masked);
        SoukLook.field(g, font, field, fx, fy, fw, "", page.caret());
        page.hit(name, fx, fy, fw, SoukLook.FIELD_H, () -> {
        });
    }

    private static void link(final SoukPage page, final GuiGraphics g, final Font font, final String name,
                             final TextKey label, final int cx, final int y, final String to) {
        final String text = GameText.resolve(label);
        final int w = font.width(text);
        Draw.text(g, font, text, cx - w / 2, y, SoukLook.c().souk());
        page.hit(name, cx - w / 2 - 2, y - 2, w + 4, 12, () -> page.go(to));
    }

    private static void box(final GuiGraphics g, final Font font, final String text, final int x, final int y,
                            final int w) {
        final SoukLook.Colours c = SoukLook.c();
        g.fill(x, y, x + w, y + SoukLook.FIELD_H, c.card());
        Draw.outline(g, x, y, w, SoukLook.FIELD_H, c.edge());
        Draw.text(g, font, Texts.clip(font, text, w - 10), x + 5, y + 4, c.ink());
    }

    /* The wallets of this computer that pay in TRC, for an account's payout. */
    private static List<SoukPayload.WalletRow> trcWallets(final List<SoukPayload.WalletRow> wallets) {
        return wallets.stream().filter(one -> !one.path().isEmpty() && Coin.of(one.address()) != Coin.ETA).toList();
    }

    private static SoukPayload.WalletRow byPath(final List<SoukPayload.WalletRow> wallets, final String path) {
        for (final SoukPayload.WalletRow wallet : wallets) {
            if (wallet.path().equals(path)) {
                return wallet;
            }
        }
        return null;
    }

    private static String next(final List<SoukPayload.WalletRow> wallets, final String path) {
        for (int i = 0; i < wallets.size(); i++) {
            if (wallets.get(i).path().equals(path)) {
                return wallets.get((i + 1) % wallets.size()).path();
            }
        }
        return wallets.isEmpty() ? "" : wallets.getFirst().path();
    }
}

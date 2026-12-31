/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.os.web.SoukLook;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.souk.SoukPayload;
import dev.jstech.computers.operation.payload.teracoin.WalletRequestPayload;
import dev.jstech.computers.operation.payload.teracoin.WalletStatePayload;
import dev.jstech.computers.teracoin.Coldkeys;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

import static dev.jstech.computers.client.os.TabbedWindowLook.FIELD_H;

/**
 * The Crypto Wallet's Pay window (computers/docs/design/teracoin.md, "OpenSouk"): what a website asks to be paid,
 * opened on the wallet that pays. Who asks and the certificate vouching for its name, what for, the amount, the
 * wallet and its balance after, the network's fee (none: Teracoin has none), the site's escrow, how long it holds the
 * TRC and where a refund goes; confirmed with the wallet's PIN, chosen at its first payment, or on a Coldkey's button.
 */
final class CryptoWalletPay {

    private final IHostAddress host;
    private final Consumer<WalletRequestPayload> ask;
    private final Popup popup;
    private final Button pay;
    private final Button reject;
    private final TextField pin;
    @Nullable
    private SoukPayload.PayOpen asked;
    private long doneUntil;
    /* Why the payment was not made, said in the window itself; empty while there is nothing to say. */
    private String refusal = "";
    /* How the payment ended, said in the window the moment it stays before it closes. */
    private String ended = "";

    private static final int POPUP_W = 330;
    private static final int POPUP_H = 218;
    private static final int COLDKEY_H = 236;
    private static final int KEY_W = 74;
    private static final int ROW = 11;
    private static final long DONE_MILLIS = 1500L;
    /** The answer of a Coldkey's right button: sign; of its left: reject. */
    private static final int SIGNED = 1;
    private static final int REJECTED = 2;
    /* The lines a refusal has between the PIN's field and the buttons. */
    private static final int REFUSAL_LINES = 2;

    /** The window of the wallet at {@code host}, which asks the computer for what is pressed through {@code ask}. */
    CryptoWalletPay(final IHostAddress host, final Consumer<WalletRequestPayload> ask) {
        this.host = host;
        this.ask = ask;
        popup = new Popup(() -> GameText.resolve(CryptoWalletPayTexts.TITLE), POPUP_W, POPUP_H)
                .setLayouter(this::layout);
        // On Enter alone: a PIN typed and then turned down, or the window closed on it, pays nothing.
        pin = popup.add(new TextField(16)).setMasked(() -> true).setOnEnter(text -> confirm());
        pay = popup.add(new Button(this::payLabel, this::confirm).setPrimary(true));
        reject = popup.add(new Button(this::rejectLabel, this::refuse));
    }

    Popup popup() {
        return popup;
    }

    /** The payment the window asks to confirm, or null while it asks none. */
    @Nullable
    SoukPayload.PayOpen asked() {
        return popup.isOpen() ? asked : null;
    }

    /** Opens on what {@code payment} asks. */
    void open(final SoukPayload.PayOpen payment) {
        asked = payment;
        doneUntil = 0L;
        pin.set("");
        final boolean coldkey = Coldkeys.names(payment.wallet());
        // A wallet that holds less than is asked cannot pay: said at once, with nothing to press.
        final boolean enough = coldkey || !shortOf(payment);
        refusal = enough ? "" : GameText.resolve(CryptoWalletTexts.NOTE_TOO_MUCH);
        pin.setVisible(!coldkey);
        pay.setEnabled(!coldkey && enough);
        popup.setPreferredSize(POPUP_W, coldkey ? COLDKEY_H : POPUP_H);
        popup.open();
    }

    /**
     * What the wallet answered, {@code words} being how the wallet says it: the window closes once paid or gone, and
     * stays open on anything else, saying why in its own words rather than under the veil behind it.
     */
    void answered(final int note, final String words) {
        if (asked == null || !popup.isOpen()) {
            return;
        }
        if (note == WalletStatePayload.NOTE_PAID || note == WalletStatePayload.NOTE_PAY_GONE
                || note == WalletStatePayload.NOTE_REJECTED) {
            doneUntil = Util.getMillis() + DONE_MILLIS;
            refusal = "";
            // Nothing more to fill in or press: the window says how it ended until it closes by itself.
            ended = words;
            pin.setVisible(false);
            pay.setEnabled(false);
        } else if (note != WalletStatePayload.NOTE_SIGN_ON_COLDKEY) {
            refusal = words;
        }
        if (note == WalletStatePayload.NOTE_WRONG_PIN) {
            pin.set("");
        }
    }

    /** Draws the window's words, and the Coldkey when it pays. */
    void render(final GuiGraphics g, final Font font, final OsSkin skin) {
        if (doneUntil > 0L && Util.getMillis() > doneUntil) {
            popup.close();
            doneUntil = 0L;
            return;
        }
        final SoukPayload.PayOpen p = asked;
        if (p == null) {
            return;
        }
        final int left = popup.x() + 10;
        final int width = popup.width() - 20;
        int y = popup.contentTop() + 6;
        SoukLook.logo(g, left, y);
        Draw.textScaled(g, font, GameText.resolve(CryptoWalletPayTexts.ASKS), left + 22, y, skin.text(), 4f / 3f);
        final String vouched = p.certificate().isEmpty()
                ? GameText.resolve(CryptoWalletPayTexts.NO_CERTIFICATE.with(p.site()))
                : GameText.resolve(CryptoWalletPayTexts.CERTIFICATE.with(p.site(), p.certificate()));
        // Whether anybody vouches for the site is never cut off.
        TextWrap.whole(g, font, vouched, left + 22, y + 15, width - 22,
                p.certificate().isEmpty() ? SoukLook.amber() : SoukLook.green());
        y += 32;
        final boolean coldkey = Coldkeys.names(p.wallet());
        final String amount = Trc.money(p.amount());
        row(g, font, skin, CryptoWalletPayTexts.FOR, p.place().isEmpty()
                ? GameText.resolve(CryptoWalletPayTexts.FOR_ALONE.with(p.title(), p.seller()))
                : GameText.resolve(CryptoWalletPayTexts.FOR_LINE.with(p.title(), p.seller(), p.place())), left, y,
                width, skin.text());
        y += ROW;
        row(g, font, skin, CryptoWalletPayTexts.AMOUNT, GameText.resolve(CryptoWalletPayTexts.TRC.with(amount)), left,
                y, width, SoukLook.amber());
        y += ROW;
        row(g, font, skin, CryptoWalletPayTexts.FROM, coldkey
                ? GameText.resolve(CryptoWalletPayTexts.FROM_COLDKEY.with(p.from(), Coldkeys.portOf(p.wallet())))
                : GameText.resolve(CryptoWalletPayTexts.FROM_LINE.with(p.from(), Trc.money(p.balance()),
                Trc.money(Math.max(0L, p.balance() - p.amount())))), left, y, width, skin.text());
        y += ROW;
        row(g, font, skin, CryptoWalletPayTexts.FEE, GameText.resolve(CryptoWalletPayTexts.FEE_NONE), left, y, width,
                skin.text());
        y += ROW;
        row(g, font, skin, CryptoWalletPayTexts.TO, GameText.resolve(CryptoWalletPayTexts.TO_LINE.with(
                shortAddress(p.escrow()))), left, y, width, skin.text());
        y += ROW;
        if (!coldkey) {
            final TextKey held = p.held() == SoukPayload.PayOpen.HELD_ITEMS ? CryptoWalletPayTexts.HELD_ITEMS
                    : p.held() == SoukPayload.PayOpen.HELD_NONE ? CryptoWalletPayTexts.HELD_NONE
                    : CryptoWalletPayTexts.HELD_CONFIRM;
            row(g, font, skin, CryptoWalletPayTexts.HELD, GameText.resolve(held), left, y, width, skin.text());
            y += ROW;
            row(g, font, skin, CryptoWalletPayTexts.REFUND, GameText.resolve(CryptoWalletPayTexts.REFUND_LINE.with(
                    p.from())), left, y, width, skin.text());
            y += ROW;
        }
        g.fill(left, y + 3, left + width, y + 4, skin.dim());
        y += 9;
        if (coldkey) {
            Draw.text(g, font, GameText.resolve(CryptoWalletColdkeyTexts.CONFIRM), left, y, skin.text());
            TabbedWindowLook.paragraph(g, font, GameText.resolve(CryptoWalletPayTexts.COLDKEY_STEPS), left, y + 12,
                    width - CryptoWalletColdkey.DEVICE_W - 16, TabbedWindowLook.LINE_H, skin.dim());
            CryptoWalletColdkey.drawDevice(g, font, skin, deviceX(), deviceY(), doneUntil > 0L,
                    CryptoWalletColdkey.amountOf(p.amount()), p.escrow());
        } else if (doneUntil > 0L) {
            TabbedWindowLook.paragraph(g, font, ended, left, y, width, ROW, SoukLook.green());
        } else {
            Draw.text(g, font, GameText.resolve(p.hasPin() ? CryptoWalletPayTexts.CONFIRM_PIN
                    : CryptoWalletPayTexts.CHOOSE_PIN), left, y, skin.text());
            if (!refusal.isEmpty()) {
                final List<FormattedCharSequence> lines = TabbedWindowLook.lines(font, refusal, width);
                for (int i = 0; i < lines.size() && i < REFUSAL_LINES; i++) {
                    Draw.text(g, font, lines.get(i), left, pin.y() + FIELD_H + 4 + i * ROW, SoukLook.red());
                }
            }
        }
    }

    /** A click on the window: on a Coldkey's buttons when it pays. Whether it took it. */
    boolean mouseClicked(final double mouseX, final double mouseY) {
        final SoukPayload.PayOpen p = asked;
        if (p == null || !popup.isOpen() || !Coldkeys.names(p.wallet()) || doneUntil > 0L) {
            return false;
        }
        final int pressed = CryptoWalletColdkey.buttonAt(deviceX(), deviceY(), mouseX, mouseY);
        if (pressed == CryptoWalletColdkey.SIGN) {
            send(SIGNED);
        } else if (pressed == CryptoWalletColdkey.REJECT) {
            send(REJECTED);
        }
        return pressed != 0;
    }

    /** Presses the Coldkey's right button, or Pay with {@code typed} as the PIN: for the client tests. */
    void confirmWith(final String typed) {
        if (asked != null && Coldkeys.names(asked.wallet())) {
            send(SIGNED);
            return;
        }
        pin.set(typed);
        confirm();
    }

    private void confirm() {
        // Enter in the PIN's field goes no further than the button would: a wallet short of the amount pays nothing.
        if (asked == null || doneUntil > 0L || Coldkeys.names(asked.wallet()) || shortOf(asked)) {
            return;
        }
        send(0);
    }

    /* Whether the wallet holds less than {@code payment} asks. */
    private static boolean shortOf(final SoukPayload.PayOpen payment) {
        return payment.balance() < payment.amount();
    }

    private void refuse() {
        if (asked != null && doneUntil <= 0L && Coldkeys.names(asked.wallet())) {
            send(REJECTED);
        }
        popup.close();
    }

    private void send(final int answer) {
        final SoukPayload.PayOpen p = asked;
        if (p == null) {
            return;
        }
        ask.accept(new WalletRequestPayload(host, WalletRequestPayload.PAY, p.wallet(), pin.edit(), "", p.request(),
                0L, answer, 0));
    }

    private String payLabel() {
        final SoukPayload.PayOpen p = asked;
        if (p != null && Coldkeys.names(p.wallet())) {
            return GameText.resolve(CryptoWalletColdkeyTexts.WAITING);
        }
        return GameText.resolve(CryptoWalletPayTexts.PAY.with(p == null ? "" : Trc.money(p.amount())));
    }

    /* While a Coldkey is asked, its own left button rejects; the window's button only stops waiting for it. */
    private String rejectLabel() {
        final SoukPayload.PayOpen p = asked;
        if (doneUntil > 0L) {
            return GameText.resolve(CryptoWalletColdkeyTexts.CLOSE);
        }
        return GameText.resolve(p != null && Coldkeys.names(p.wallet()) ? CryptoWalletTexts.CANCEL
                : CryptoWalletPayTexts.REJECT);
    }

    private void row(final GuiGraphics g, final Font font, final OsSkin skin, final TextKey label, final String value,
                     final int x, final int y, final int width, final int ink) {
        Draw.text(g, font, GameText.resolve(label), x, y, skin.dim());
        Draw.text(g, font, Texts.clip(font, value, width - KEY_W), x + KEY_W, y, ink);
    }

    private int deviceX() {
        return popup.right() - CryptoWalletColdkey.DEVICE_W - 14;
    }

    private int deviceY() {
        return popup.bottom() - FIELD_H - 16 - CryptoWalletColdkey.DEVICE_H - 14;
    }

    private void layout(final Popup p) {
        reject.setBounds(p.right() - 78, p.bottom() - FIELD_H - 8, 70, FIELD_H);
        pay.setBounds(reject.x() - 8 - 120, p.bottom() - FIELD_H - 8, 120, FIELD_H);
        // Just under the line asking for it, under the seven rows a payment from a wallet file shows.
        pin.setBounds(p.x() + 10, p.contentTop() + 6 + 32 + 7 * ROW + 9 + 12, 120, FIELD_H);
    }

    private static String shortAddress(final String address) {
        return address.length() > 14 ? address.substring(0, 8) + "..." + address.substring(address.length() - 4)
                : address;
    }
}

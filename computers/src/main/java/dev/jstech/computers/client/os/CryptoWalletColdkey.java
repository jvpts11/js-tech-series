/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.ColdkeyItemRenderer;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

import static dev.jstech.computers.client.os.TabbedWindowLook.FIELD_H;
import static dev.jstech.computers.client.os.TabbedWindowLook.LINE_H;

/**
 * Signing on a Vaultis Coldkey (computers/docs/design/teracoin.md, "The cold wallet"): the Crypto Wallet's dialog
 * that shows the Coldkey as it is plugged in, what its own screen says it signs, and its two buttons to press: the
 * left rejects, the right signs. Its key never leaves it, so nothing is sent until its button is pressed.
 */
final class CryptoWalletColdkey {

    private final IntConsumer answer;
    private final Popup popup;
    private final Button waiting;
    private final Button cancel;
    private String amount = "";
    private String to = "";
    private long signedUntil;

    private static final ResourceLocation DEVICE = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "textures/model/coldkey/vaultis_coldkey_held.png");
    /* The device drawn at 8 pixels a texel: 16 texels by 9, its buttons at texels 2.5 and 7.5 of its top edge. */
    private static final int UNIT = 8;
    /** The device's size as the dialogs draw it. */
    static final int DEVICE_W = 16 * UNIT;
    static final int DEVICE_H = 9 * UNIT;
    private static final int POPUP_W = 400;
    private static final int POPUP_H = 170;
    /* Its screen's text, smaller than the window's, as the device's own small font. */
    private static final float SCREEN_TEXT = 0.7f;
    /* How wide a line of it may be: the screen's 9.5 texels less a margin, in the text's own units. */
    private static final int SCREEN_ROOM = (int) ((9.5f * UNIT - 4) / SCREEN_TEXT);
    private static final long SIGNED_MILLIS = 1500L;
    /** The answer of the right button: sign. */
    static final int SIGN = 1;
    /** The answer of the left button: reject. */
    static final int REJECT = 2;

    /** The dialog, which tells {@code answer} which button was pressed. */
    CryptoWalletColdkey(final IntConsumer answer) {
        this.answer = answer;
        popup = new Popup(() -> GameText.resolve(CryptoWalletColdkeyTexts.TITLE), POPUP_W, POPUP_H)
                .setLayouter(this::layout);
        // Signed, there is nothing left to wait for: the button closes the dialog the little while it is still up.
        waiting = popup.add(new Button(() -> GameText.resolve(signedUntil > 0L ? CryptoWalletColdkeyTexts.CLOSE
                : CryptoWalletColdkeyTexts.WAITING), this::closeSigned).setPrimary(true));
        cancel = popup.add(new Button(GameText.resolve(CryptoWalletTexts.CANCEL), this::reject));
    }

    Popup popup() {
        return popup;
    }

    /** Asks the Coldkey to sign a send of {@code units} to {@code address}. */
    void ask(final long units, final String address) {
        amount = amountOf(units);
        to = address;
        signedUntil = 0L;
        popup.open();
    }

    /** The send went: the device says so a moment, then the dialog closes. */
    void signed() {
        signedUntil = Util.getMillis() + SIGNED_MILLIS;
    }

    /** Draws the dialog's words and the device over it. */
    void render(final GuiGraphics g, final Font font, final OsSkin skin) {
        if (signedUntil > 0L && Util.getMillis() > signedUntil) {
            popup.close();
            signedUntil = 0L;
            return;
        }
        final int left = popup.x() + 8;
        final int top = popup.contentTop() + 7;
        Draw.text(g, font, GameText.resolve(CryptoWalletColdkeyTexts.CONFIRM), left, top, skin.text());
        TabbedWindowLook.paragraph(g, font, GameText.resolve(CryptoWalletColdkeyTexts.NEVER_LEAVES), left,
                top + 14, popup.width() - DEVICE_W - 32, LINE_H, skin.dim());
        drawDevice(g, font, skin, deviceX(), deviceY(), signedUntil > 0L, amount, to);
    }

    /** A click on the dialog: on the device's left button it rejects, on its right it signs. Whether it took it. */
    boolean mouseClicked(final double mouseX, final double mouseY) {
        if (!popup.isOpen() || signedUntil > 0L) {
            return false;
        }
        final int pressed = buttonAt(deviceX(), deviceY(), mouseX, mouseY);
        if (pressed == REJECT) {
            reject();
        } else if (pressed == SIGN) {
            answer.accept(SIGN);
        }
        return pressed != 0;
    }

    /**
     * The Coldkey as it is plugged in, its top-left corner at {@code (dx, dy)}: its screen asking to send
     * {@code amount} TRC to {@code to}, or saying it signed; the hint of its buttons under it.
     */
    static void drawDevice(final GuiGraphics g, final Font font, final OsSkin skin, final int dx, final int dy,
                           final boolean signed, final String amount, final String to) {
        g.blit(DEVICE, dx, dy, DEVICE_W, DEVICE_H, 0, 0, 64, 36, 64, 36);
        final List<String> said = signed
                ? List.of(GameText.resolve(CryptoWalletColdkeyTexts.SIGNED),
                GameText.resolve(CryptoWalletColdkeyTexts.UNPLUG))
                : List.of(GameText.resolve(CryptoWalletColdkeyTexts.SEND_LINE.with(amount)),
                GameText.resolve(CryptoWalletColdkeyTexts.TO_LINE.with(head(to))), tail(to) + "?",
                GameText.resolve(CryptoWalletColdkeyTexts.BUTTONS));
        // A line longer than its little screen folds, rather than running over the device's edge.
        final List<FormattedCharSequence> lines = new ArrayList<>();
        for (final String line : said) {
            lines.addAll(TabbedWindowLook.lines(font, line, SCREEN_ROOM));
        }
        g.pose().pushPose();
        g.pose().translate(dx + 1.8f * UNIT + 2, dy + 2.5f * UNIT + 2, 0);
        g.pose().scale(SCREEN_TEXT, SCREEN_TEXT, 1f);
        for (int i = 0; i < lines.size(); i++) {
            Draw.text(g, font, lines.get(i), 0, i * 10, ColdkeyItemRenderer.lit());
        }
        g.pose().popPose();
        final String hint = GameText.resolve(CryptoWalletColdkeyTexts.HINT);
        Draw.text(g, font, hint, dx + (DEVICE_W - font.width(hint)) / 2, dy + DEVICE_H + 3, skin.dim());
    }

    /**
     * Which of the device's buttons a click at {@code (mouseX, mouseY)} presses, the device's corner at
     * {@code (dx, dy)}: {@link #REJECT}, {@link #SIGN}, or 0 for neither.
     */
    static int buttonAt(final int dx, final int dy, final double mouseX, final double mouseY) {
        // Each button a little larger than drawn, its whole half of the device's top edge.
        if (mouseY < dy - 4 || mouseY > dy + 2 * UNIT) {
            return 0;
        }
        if (mouseX >= dx && mouseX < dx + 6 * UNIT) {
            return REJECT;
        }
        return mouseX >= dx + 6 * UNIT && mouseX < dx + 13 * UNIT ? SIGN : 0;
    }

    /** {@code units} of TRC as the device's screen writes them. */
    static String amountOf(final long units) {
        return Trc.format(units, units % Trc.UNITS == 0L ? 0 : Trc.DECIMALS);
    }

    /** Presses the device's right button, as a player does. */
    void pressRight() {
        answer.accept(SIGN);
    }

    private void reject() {
        // A send already signed is on its way: closing the dialog is all that is left to do.
        if (signedUntil <= 0L) {
            answer.accept(REJECT);
        }
        signedUntil = 0L;
        popup.close();
    }

    private void closeSigned() {
        if (signedUntil > 0L) {
            signedUntil = 0L;
            popup.close();
        }
    }

    private int deviceX() {
        return popup.right() - DEVICE_W - 14;
    }

    private int deviceY() {
        return popup.contentTop() + 14;
    }

    private void layout(final Popup p) {
        cancel.setBounds(p.right() - 68, p.bottom() - FIELD_H - 8, 60, FIELD_H);
        waiting.setBounds(cancel.x() - 8 - 120, p.bottom() - FIELD_H - 8, 120, FIELD_H);
    }

    /* An address as the device's narrow screen splits it: its first eleven letters, then its last six. */
    private static String head(final String address) {
        return address.length() > 11 ? address.substring(0, 11) : address;
    }

    private static String tail(final String address) {
        return address.length() > 17 ? "..." + address.substring(address.length() - 6) : "";
    }
}

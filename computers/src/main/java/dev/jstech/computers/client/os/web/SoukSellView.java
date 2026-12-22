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
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * OpenSouk's Sell something: what kind of listing it is, then its title, price and what it sells, items picked from
 * the network's storage or a file from the computer's documents, and Put it up.
 */
final class SoukSellView {

    private static final int FIELD_X = 80;
    private static final int FIELD_STEP = 20;
    private static final int KIND_W = 107;
    private static final int KIND_STEP = 113;
    private static final int PICK_ROW = 13;
    private static final int PICK_ROWS = 8;
    private static final TextKey[] KINDS = {SoukTexts.KIND_ITEMS, SoukTexts.KIND_FILE, SoukTexts.KIND_OTHER};

    private SoukSellView() {
    }

    static int sell(final SoukPage page, final GuiGraphics g, final Font font, final int x, final int y,
                    final int w) {
        final SoukLook.Colours c = SoukLook.c();
        final SoukPayload.View view = page.view();
        Draw.textScaled(g, font, GameText.resolve(SoukTexts.SELL), x + 12, y + 8, c.ink(), SoukLook.BIG);
        if (!page.signedIn()) {
            Draw.text(g, font, GameText.resolve(SoukTexts.SIGN_IN_FIRST), x + 12, y + 31, c.ink());
            return 50;
        }
        Draw.text(g, font, GameText.resolve(SoukTexts.WHAT_IS_IT), x + 12, y + 31, c.dim());
        for (int i = 0; i < KINDS.length; i++) {
            final int bx = x + 12 + i * KIND_STEP;
            final boolean on = page.sellKind == i;
            SoukLook.card(g, bx, y + 43, KIND_W, 32);
            if (on) {
                Draw.outline(g, bx, y + 43, KIND_W, 32, c.souk());
                Draw.outline(g, bx + 1, y + 44, KIND_W - 2, 30, c.souk());
            }
            SoukLook.badge(g, font, i, bx + 5, y + 48);
            Draw.text(g, font, GameText.resolve(KINDS[i]), bx + 5, y + 61, c.ink());
            final int kind = i;
            page.hit("kind:" + i, bx, y + 43, KIND_W, 32, () -> {
                page.sellKind = kind;
                page.picking = "";
            });
        }
        final int fw = w - FIELD_X - SoukLook.MARGIN;
        int fy = y + 85;
        field(page, g, font, "title", SoukTexts.FIELD_TITLE, "", x, fy, fw, 64);
        fy += FIELD_STEP;
        final SoukField price = page.field("price", 16, false);
        label(g, font, SoukTexts.FIELD_PRICE, x, fy);
        final String priceShown = price.text().isEmpty() ? "" : GameText.resolve(page.sellKind == 1
                ? SoukTexts.A_COPY.with(price.text()) : SoukTexts.PRICE.with(price.text()));
        shown(page, g, font, "price", price, priceShown, x + FIELD_X, fy, fw);
        fy += FIELD_STEP;
        int pickY = -1;
        switch (page.sellKind) {
            case 0 -> {
                label(g, font, SoukTexts.FIELD_ITEMS, x, fy);
                final SoukPayload.Stock picked = picked(view, page);
                chooser(page, g, font, "items", picked == null ? "" : GameText.resolve(SoukTexts.IN_STORAGE.with(
                        picked.key().displayName().getString(), picked.count())), SoukTexts.PICK_ITEM,
                        x + FIELD_X, fy, fw);
                pickY = fy + SoukLook.FIELD_H;
                fy += FIELD_STEP;
                field(page, g, font, "count", SoukTexts.FIELD_COUNT, "", x, fy, fw, 6);
            }
            case 1 -> {
                label(g, font, SoukTexts.FIELD_FILE, x, fy);
                final SoukPayload.FileRow file = pickedFile(view, page);
                chooser(page, g, font, "file", file == null ? "" : GameText.resolve(SoukTexts.FILE_LINE.with(
                        file.name(), Math.max(1, (file.bytes() + 1023) / 1024), file.folder())), SoukTexts.PICK_FILE,
                        x + FIELD_X, fy, fw);
                pickY = fy + SoukLook.FIELD_H;
                fy += FIELD_STEP;
                field(page, g, font, "copies", SoukTexts.FIELD_COPIES, GameText.resolve(SoukTexts.NO_LIMIT), x, fy,
                        fw, 6);
            }
            default -> field(page, g, font, "words", SoukTexts.FIELD_WHAT, "", x, fy, fw, 200);
        }
        fy += FIELD_STEP;
        final int para = SoukLook.paragraph(g, font, GameText.resolve(SoukTexts.SELL_NOTE), x + 12, fy + 3,
                w - 2 * SoukLook.MARGIN, 11, c.dim());
        final int by = fy + Math.max(26, para + 7);
        SoukLook.button(g, font, GameText.resolve(SoukTexts.PUT_IT_UP), x + 12, by, 93, SoukLook.BUTTON_H, true);
        page.hit("put", x + 12, by, 93, SoukLook.BUTTON_H, () -> putUp(page));
        Draw.text(g, font, Texts.clip(font, GameText.resolve(SoukTexts.FEE_NOTE.with(SoukBrowseView.percent(
                view.site().feePermille()))), w - 130), x + 114, by + 5, c.dim());
        if (pickY >= 0 && !page.picking.isEmpty()) {
            pickList(page, g, font, view, x + FIELD_X, pickY, fw);
        }
        return by + SoukLook.BUTTON_H + 10 - y;
    }

    /* Sends the form: the kind, title, words, price, then the count or the file, and the copies. */
    private static void putUp(final SoukPage page) {
        final String title = page.field("title", 64, false).text();
        final String price = page.field("price", 16, false).text();
        switch (page.sellKind) {
            case 0 -> page.ask(SoukActions.SELL, List.of("0", title, "", price,
                    page.field("count", 6, false).text(), "0"), Optional.ofNullable(page.pickedItem));
            case 1 -> page.ask(SoukActions.SELL, List.of("1", title, "", price, page.pickedFile,
                    page.field("copies", 6, false).text()));
            default -> page.ask(SoukActions.SELL, List.of("2", title, page.field("words", 200, false).text(), price,
                    "", "0"));
        }
    }

    private static void label(final GuiGraphics g, final Font font, final TextKey label, final int x, final int fy) {
        Draw.text(g, font, GameText.resolve(label), x + 12, fy + 4, SoukLook.c().dim());
    }

    private static void field(final SoukPage page, final GuiGraphics g, final Font font, final String name,
                              final TextKey label, final String hint, final int x, final int fy, final int fw,
                              final int most) {
        label(g, font, label, x, fy);
        final SoukField field = page.field(name, most, false);
        SoukLook.field(g, font, field, x + FIELD_X, fy, fw, hint, page.caret());
        page.hit(name, x + FIELD_X, fy, fw, SoukLook.FIELD_H, () -> page.picking = "");
    }

    /* The price's field, its words shown with their unit when it is not typed in. */
    private static void shown(final SoukPage page, final GuiGraphics g, final Font font, final String name,
                              final SoukField field, final String shown, final int fx, final int fy, final int fw) {
        if (field.focused() || shown.isEmpty()) {
            SoukLook.field(g, font, field, fx, fy, fw, "", page.caret());
        } else {
            final SoukLook.Colours c = SoukLook.c();
            g.fill(fx, fy, fx + fw, fy + SoukLook.FIELD_H, c.card());
            Draw.outline(g, fx, fy, fw, SoukLook.FIELD_H, c.edge());
            Draw.text(g, font, Texts.clip(font, shown, fw - 10), fx + 5, fy + 4, c.ink());
        }
        page.hit(name, fx, fy, fw, SoukLook.FIELD_H, () -> page.picking = "");
    }

    /* A field that opens a list to pick from when clicked. */
    private static void chooser(final SoukPage page, final GuiGraphics g, final Font font, final String name,
                                final String shown, final TextKey hint, final int fx, final int fy, final int fw) {
        final SoukLook.Colours c = SoukLook.c();
        g.fill(fx, fy, fx + fw, fy + SoukLook.FIELD_H, c.card());
        Draw.outline(g, fx, fy, fw, SoukLook.FIELD_H, page.picking.equals(name) ? c.souk() : c.edge());
        Draw.text(g, font, Texts.clip(font, shown.isEmpty() ? GameText.resolve(hint) : shown, fw - 16), fx + 5,
                fy + 4, shown.isEmpty() ? c.dim() : c.ink());
        Draw.text(g, font, "v", fx + fw - 9, fy + 3, c.dim());
        page.hit(name, fx, fy, fw, SoukLook.FIELD_H, () -> page.picking = page.picking.equals(name) ? "" : name);
    }

    /* The list a chooser opened: the network's items, most first, or the documents' files. */
    private static void pickList(final SoukPage page, final GuiGraphics g, final Font font,
                                 final SoukPayload.View view, final int fx, final int fy, final int fw) {
        final SoukLook.Colours c = SoukLook.c();
        final boolean items = "items".equals(page.picking);
        final int count = Math.min(PICK_ROWS, items ? view.stock().size() : view.files().size());
        final int h = Math.max(1, count) * PICK_ROW + 4;
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        g.fill(fx, fy, fx + fw, fy + h, c.card());
        Draw.outline(g, fx, fy, fw, h, c.souk());
        if (count == 0) {
            Draw.text(g, font, GameText.resolve(items ? SoukTexts.NOTHING_STORED : SoukTexts.NO_DOCUMENTS), fx + 5,
                    fy + 4, c.dim());
        }
        for (int i = 0; i < count; i++) {
            final int ry = fy + 2 + i * PICK_ROW;
            final String line;
            if (items) {
                final SoukPayload.Stock held = view.stock().get(i);
                line = GameText.resolve(SoukTexts.IN_STORAGE.with(held.key().displayName().getString(),
                        held.count()));
                page.hit("pick:" + i, fx, ry, fw, PICK_ROW, () -> {
                    page.pickedItem = held.key();
                    page.picking = "";
                    final SoukField title = page.field("title", 64, false);
                    if (title.text().isEmpty()) {
                        title.set(held.key().displayName().getString());
                    }
                });
            } else {
                final SoukPayload.FileRow file = view.files().get(i);
                line = GameText.resolve(SoukTexts.FILE_LINE.with(file.name(), Math.max(1, (file.bytes() + 1023)
                        / 1024), file.folder()));
                page.hit("pick:" + i, fx, ry, fw, PICK_ROW, () -> {
                    page.pickedFile = file.path();
                    page.picking = "";
                });
            }
            Draw.text(g, font, Texts.clip(font, line, fw - 10), fx + 5, ry + 2, c.ink());
        }
        g.pose().popPose();
    }

    @Nullable
    private static SoukPayload.Stock picked(final SoukPayload.View view, final SoukPage page) {
        if (page.pickedItem == null) {
            return null;
        }
        for (final SoukPayload.Stock held : view.stock()) {
            if (held.key().equals(page.pickedItem)) {
                return held;
            }
        }
        return new SoukPayload.Stock(page.pickedItem, 0L);
    }

    @Nullable
    private static SoukPayload.FileRow pickedFile(final SoukPayload.View view, final SoukPage page) {
        for (final SoukPayload.FileRow file : view.files()) {
            if (file.path().equals(page.pickedFile)) {
                return file;
            }
        }
        return null;
    }
}

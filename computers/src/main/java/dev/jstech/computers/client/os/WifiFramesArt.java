/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.WifiPopupLayout;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Dialog;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Geometry;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Part;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Rect;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Row;
import dev.jstech.computers.wireless.WifiInReach;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The Frames editions' Wi-Fi pickers (computers/docs/design/wireless.md), each as its real one was: XP's Wireless
 * Network Connection window and its network key asked twice, 7's list over the tray and its Connect to a Network, 10's
 * dark flyout and 11's Wi-Fi list, both asking the key in the network's own row.
 */
@PaletteHolder
final class WifiFramesArt {

    private static final int TITLE_H = WifiPopupLayout.TITLE_H;
    private static final int LINE = 10;
    /** XP's five green bars, the most a signal lights. */
    private static final int XP_BARS = 5;
    /**
     * The colours the editions had of their own, beside the skin's: XP's task pane and its bars and lock, 7's glass
     * list, 10's dark flyout and its tiles, 11's opened row, and the red of a refused key.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "panel/wifi_frames",
            new Colours(0xFF3ACB3A, 0xFFC8D0DC, 0xFFE8B400, 0xFF7BA2E7, 0xFF6375D6, 0xFFFFFFFF, 0xFFD6DFF7, 0xFF215DC6,
                    0xFF7F9DB9, 0xFFFFFFFF, 0xFFE8EEF6, 0xFF283C5A, 0xFFC8D2DE, 0xFF1E3287, 0xFFE5F3FB, 0xFF7DA2CE,
                    0xFFE3EAF3, 0xFF3AA63A, 0xFFC49A00, 0xF21F1F1F, 0xFF2B2B2B, 0xFF3A3A3A, 0xFF4A4A4A, 0xFFFFFFFF,
                    0xFFA6A6A6, 0xFF76B9ED, 0xFF5A5A5A, 0xFFF0F1F7, 0xFFE2E5EE, 0xFFC0C4D2, 0xFFFFFFFF, 0xFFD13438,
                    0xFF5A6B85, 0xFF000000));

    private WifiFramesArt() {
    }

    static void list(final GuiGraphics g, final Font f, final WifiView v, final Geometry geo, final int mx,
                     final int my) {
        switch (v.look()) {
            case XP -> xp(g, f, v, geo, mx, my);
            case SEVEN -> seven(g, f, v, geo, mx, my);
            case TEN -> ten(g, f, v, geo, mx, my);
            default -> eleven(g, f, v, geo, mx, my);
        }
    }

    static void dialog(final GuiGraphics g, final Font f, final WifiView v, final Dialog d, final int mx,
                       final int my) {
        if (v.look() == WifiPopupLayout.Look.XP) {
            xpKey(g, f, v, d, mx, my);
        } else {
            sevenKey(g, f, v, d, mx, my);
        }
    }

    /** A desktop window of the skin's own: its shadow, frame, title bar, title and close box. */
    static void window(final GuiGraphics g, final Font f, final OsSkin s, final int w, final int h,
                       final String title) {
        s.windowShadow(g, 0, 0, w, h);
        s.windowFrame(g, 0, 0, w, h, TITLE_H, DesktopWindow.CONTENT_INSET);
        s.titleBar(g, 0, 0, w, TITLE_H, true, 0, 15);
        final int tx = s.titleCentered() ? (w - f.width(title)) / 2 : 4;
        Draw.text(g, f, Texts.clip(f, title, w - 22), tx, 3, s.titleText());
        s.windowControl(g, f, w - 14, 2, 11, 10, OsSkin.Control.CLOSE, false, false);
    }

    private static void xp(final GuiGraphics g, final Font f, final WifiView v, final Geometry geo, final int mx,
                           final int my) {
        final OsSkin s = v.skin();
        final Colours c = PALETTE.get();
        final int w = geo.width();
        final int h = geo.height();
        window(g, f, s, w, h, say(WifiTexts.XP_TITLE));
        g.fillGradient(2, TITLE_H, 126, h - 2, c.xpPaneTop(), c.xpPaneBottom());
        task(g, f, c, TITLE_H + 6, WifiTexts.XP_TASKS, geo.part(Part.REFRESH), WifiTexts.XP_REFRESH,
                geo.part(Part.SET_UP), WifiTexts.XP_SET_UP);
        task(g, f, c, TITLE_H + 87, WifiTexts.XP_RELATED, geo.part(Part.SETTINGS), WifiTexts.XP_ADVANCED, Rect.NONE,
                WifiTexts.XP_ADVANCED);
        WifiArt.big(g, f, say(WifiTexts.XP_CHOOSE), 136, TITLE_H + 7, s.text());
        Draw.text(g, f, Texts.clip(f, say(WifiTexts.XP_CLICK), w - 146), 136, TITLE_H + 24, c.xpDim());
        final int listY = TITLE_H + 40;
        final int listBottom = h - 28;
        g.fill(134, listY, w - 8, listBottom, s.fieldBg());
        Draw.outline(g, 134, listY, w - 142, listBottom - listY, c.xpListEdge());
        if (!empty(g, f, v, 134, listY + 20, w - 142, s.dim())) {
            for (int i = 0; i < geo.rows().size(); i++) {
                xpRow(g, f, v, c, v.networks().get(i), geo.rows().get(i).bounds(), i == v.opened());
            }
        }
        final Rect connect = geo.part(Part.CONNECT);
        s.button(g, f, connect.x(), connect.y(), connect.w(), connect.h(), say(WifiTexts.CONNECT),
                connect.contains(mx, my), false, true);
    }

    private static void task(final GuiGraphics g, final Font f, final Colours c, final int y, final TextKey head,
                             final Rect first, final TextKey firstWords, final Rect second, final TextKey secondWords) {
        g.fill(6, y, 120, y + 12, c.xpTaskHead());
        Draw.text(g, f, say(head), 10, y + 2, c.xpTaskInk());
        final int bottom = second.present() ? second.bottom() + 3 : first.bottom() + 3;
        g.fill(6, y + 12, 120, bottom, c.xpTaskBody());
        Draw.text(g, f, Texts.clip(f, say(firstWords), first.w()), first.x() + 2, first.y() + 1, c.xpTaskInk());
        if (second.present()) {
            Draw.text(g, f, Texts.clip(f, say(secondWords), second.w()), second.x() + 2, second.y() + 1,
                    c.xpDim());
        }
    }

    private static void xpRow(final GuiGraphics g, final Font f, final WifiView v, final Colours c,
                              final WifiInReach network, final Rect r, final boolean picked) {
        final OsSkin s = v.skin();
        if (picked) {
            g.fill(r.x(), r.y(), r.right(), r.bottom(), s.listSelect());
        }
        final int ink = s.listRowText(picked);
        WifiArt.antenna(g, r.x() + 5, r.y() + 5, picked ? ink : s.accent());
        WifiArt.big(g, f, Texts.clip(f, network.name(), r.w() - 90), r.x() + 20, r.y() + 3, ink);
        if (network.secured()) {
            WifiArt.lock(g, r.x() + 20, r.y() + 17, c.lock());
        }
        final String kind = say(network.connected() ? WifiTexts.CONNECTED
                : network.secured() ? WifiTexts.XP_SECURED : WifiTexts.XP_OPEN);
        Draw.text(g, f, Texts.clip(f, kind, r.w() - 40), r.x() + 28, r.y() + 16, picked ? ink : c.xpDim());
        WifiArt.bars(g, r.right() - 20, r.y() + 3, network.bars() + 1, XP_BARS, c.signal(), c.signalOff());
        if (picked && network.secured() && !network.known() && !network.connected()) {
            WifiArt.wrapped(g, f, say(WifiTexts.XP_NEEDS_KEY), r.x() + 20, r.y() + 30, r.w() - 30, LINE, ink);
        }
    }

    private static void xpKey(final GuiGraphics g, final Font f, final WifiView v, final Dialog d, final int mx,
                              final int my) {
        final OsSkin s = v.skin();
        window(g, f, s, d.width(), d.height(), say(WifiTexts.XP_TITLE));
        final int lines = WifiArt.wrapped(g, f, GameText.resolve(WifiTexts.XP_KEY_SAID.with(v.askedName())), 10,
                d.textY(), d.width() - 20, LINE, s.text());
        Draw.text(g, f, say(WifiTexts.XP_KEY_TYPE), 10, d.textY() + lines * LINE + 4, s.text());
        keyField(g, f, s, d.field(), WifiTexts.XP_NETWORK_KEY, v.password(), v.visible(), !v.onConfirm());
        keyField(g, f, s, d.confirm(), WifiTexts.XP_CONFIRM_KEY, v.confirm(), v.visible(), v.onConfirm());
        refusal(g, f, v, 10, d.confirm().bottom() + 4);
        buttons(g, f, s, d, WifiTexts.CONNECT, mx, my);
    }

    private static void seven(final GuiGraphics g, final Font f, final WifiView v, final Geometry geo, final int mx,
                              final int my) {
        final Colours c = PALETTE.get();
        final OsSkin s = v.skin();
        final int w = geo.width();
        final int h = geo.height();
        s.windowShadow(g, 0, 0, w, h);
        g.fillGradient(0, 0, w, h, c.sevenTop(), c.sevenBottom());
        Draw.outline(g, 0, 0, w, h, c.sevenEdge());
        Draw.text(g, f, say(WifiTexts.SEVEN_CURRENTLY), 8, 6, s.dim());
        WifiArt.big(g, f, Texts.clip(f, v.on() == null ? say(WifiTexts.SEVEN_NOT_CONNECTED) : v.on().name(), w - 30),
                8, 16, s.text());
        Draw.text(g, f, status(v, WifiTexts.SEVEN_AVAILABLE), 8, 30, s.dim());
        for (final int rule : geo.rules()) {
            g.fill(6, rule, w - 6, rule + 1, c.sevenRule());
        }
        Draw.text(g, f, say(WifiTexts.SEVEN_SECTION), 8, 49, c.sevenSection());
        for (int i = 0; i < geo.rows().size(); i++) {
            final Row row = geo.rows().get(i);
            final Rect r = row.bounds();
            final WifiInReach network = v.networks().get(i);
            final boolean opened = i == v.opened();
            if (opened || r.contains(mx, my)) {
                g.fill(r.x(), r.y(), r.right(), r.bottom(), c.sevenRow());
                Draw.outline(g, r.x(), r.y(), r.w(), r.h(), c.sevenRowEdge());
            }
            Draw.text(g, f, Texts.clip(f, network.name(), r.w() - 50), r.x() + 5, r.y() + 5, s.text());
            WifiArt.bars(g, r.right() - 18, r.y() + 4, network.bars() + 1, XP_BARS, c.sevenSignal(), c.signalOff());
            if (network.secured()) {
                WifiArt.lock(g, r.right() - 26, r.y() + 6, c.sevenLock());
            }
            if (opened) {
                openedRow(g, f, s, row, network, v.remember(), s.text(), mx, my);
            }
        }
        final Rect band = geo.part(Part.SETTINGS);
        g.fill(band.x() + 1, band.y(), band.right() - 1, band.bottom() - 1, c.sevenBand());
        Draw.textCentered(g, f, say(WifiTexts.SEVEN_CENTER), w / 2, band.y() + 6, c.sevenSection());
    }

    private static void sevenKey(final GuiGraphics g, final Font f, final WifiView v, final Dialog d, final int mx,
                                 final int my) {
        final OsSkin s = v.skin();
        final Colours c = PALETTE.get();
        window(g, f, s, d.width(), d.height(), say(WifiTexts.SEVEN_DIALOG));
        WifiArt.big(g, f, say(WifiTexts.SEVEN_TYPE_KEY), 10, d.textY(), c.sevenSection());
        keyField(g, f, s, d.field(), WifiTexts.SEVEN_SECURITY_KEY, v.password(), v.visible(), true);
        // Frames 7 says the opposite of the others: its box hides the characters while it is ticked.
        WifiArt.box(g, d.show().x(), d.show().y(), !v.visible(), s.edge(), s.fieldBg(), s.text());
        Draw.text(g, f, say(WifiTexts.SEVEN_HIDE), d.show().x() + 13, d.show().y() + 1, s.text());
        refusal(g, f, v, 10, d.show().bottom() + 3);
        buttons(g, f, s, d, WifiTexts.OK, mx, my);
    }

    private static void ten(final GuiGraphics g, final Font f, final WifiView v, final Geometry geo, final int mx,
                            final int my) {
        final Colours c = PALETTE.get();
        final int accent = v.skin().accent();
        final int w = geo.width();
        final int h = geo.height();
        g.fill(0, 0, w, h, c.tenFill());
        Draw.outline(g, 0, 0, w, h, c.tenEdge());
        empty(g, f, v, 0, 12, w, c.tenDim());
        for (int i = 0; i < geo.rows().size(); i++) {
            final Row row = geo.rows().get(i);
            final Rect r = row.bounds();
            final WifiInReach network = v.networks().get(i);
            final boolean opened = i == v.opened();
            if (opened) {
                g.fill(r.x(), r.y(), r.right(), r.bottom(), c.tenRow());
            } else if (r.contains(mx, my)) {
                g.fill(r.x(), r.y(), r.right(), r.bottom(), c.tenHover());
            }
            darkRow(g, f, c, r, network, c.tenInk(), c.tenDim(), c.tenOff());
            if (opened && row.field().present()) {
                inlineKey(g, f, v, row, c.tenInk(), accent, c.tenOff(), c.tenInk(), mx, my);
            } else if (opened && !network.connected()) {
                WifiArt.box(g, row.auto().x(), row.auto().y(), v.remember(), c.tenInk(), accent, c.tenInk());
                Draw.text(g, f, say(WifiTexts.AUTOMATICALLY), row.auto().x() + 13, row.auto().y() + 1, c.tenInk());
                flat(g, f, row.connect(), say(WifiTexts.CONNECT), accent, c.tenInk());
            }
        }
        final Rect link = geo.part(Part.SETTINGS);
        Draw.text(g, f, say(WifiTexts.TEN_SETTINGS), link.x(), link.y(), c.tenLink());
        WifiArt.wrapped(g, f, say(WifiTexts.TEN_SETTINGS_SAID), link.x(), link.y() + 10, w - 16, 9, c.tenDim());
        tile(g, f, geo.part(Part.TILE_WIFI), WifiTexts.TEN_WIFI, v.radio(), accent, c, true);
        tile(g, f, geo.part(Part.TILE_AIRPLANE), WifiTexts.TEN_AIRPLANE, !v.radio(), accent, c, true);
        // A computer's card here only joins: it shares no hotspot, and the tile stays grey.
        tile(g, f, geo.part(Part.TILE_HOTSPOT), WifiTexts.TEN_HOTSPOT, false, accent, c, false);
    }

    private static void eleven(final GuiGraphics g, final Font f, final WifiView v, final Geometry geo,
                               final int mx, final int my) {
        final Colours c = PALETTE.get();
        final OsSkin s = v.skin();
        final int w = geo.width();
        final int h = geo.height();
        s.windowShadow(g, 0, 0, w, h);
        g.fill(0, 0, w, h, s.windowBg());
        Draw.outline(g, 0, 0, w, h, s.windowBorder());
        Draw.text(g, f, "<", 8, 9, s.text());
        WifiArt.big(g, f, say(WifiTexts.ELEVEN_TITLE), 20, 7, s.text());
        WifiArt.toggle(g, geo.part(Part.RADIO), v.radio(), s.accent(), c.elevenOff(), c.knob());
        empty(g, f, v, 0, 36, w, s.dim());
        for (int i = 0; i < geo.rows().size(); i++) {
            final Row row = geo.rows().get(i);
            final Rect r = row.bounds();
            final WifiInReach network = v.networks().get(i);
            final boolean opened = i == v.opened();
            if (opened || r.contains(mx, my)) {
                g.fill(r.x(), r.y(), r.right(), r.bottom(), c.elevenRow());
                Draw.outline(g, r.x(), r.y(), r.w(), r.h(), c.elevenRowEdge());
            }
            darkRow(g, f, c, r, network, s.text(), s.dim(), c.elevenOff());
            if (opened && row.field().present()) {
                inlineKey(g, f, v, row, s.text(), s.accent(), s.fieldBg(), s.text(), mx, my);
            } else if (opened && !network.connected()) {
                WifiArt.box(g, row.auto().x(), row.auto().y(), v.remember(), s.accent(), s.accent(), c.knob());
                Draw.text(g, f, say(WifiTexts.AUTOMATICALLY), row.auto().x() + 13, row.auto().y() + 1, s.text());
                flat(g, f, row.connect(), say(WifiTexts.CONNECT), s.accent(), c.knob());
            }
        }
        for (final int rule : geo.rules()) {
            g.fill(0, rule, w, h, c.elevenRow());
            g.fill(0, rule, w, rule + 1, c.elevenRowEdge());
        }
        final Rect link = geo.part(Part.SETTINGS);
        Draw.text(g, f, say(WifiTexts.ELEVEN_MORE), link.x(), link.y(), s.accent());
        final Rect done = geo.part(Part.CLOSE);
        s.button(g, f, done.x(), done.y(), done.w(), done.h(), say(WifiTexts.DONE), done.contains(mx, my), false,
                false);
    }

    /* A network's row on 10's flyout or 11's list: the fan, its lock, its name and what it is. */
    private static void darkRow(final GuiGraphics g, final Font f, final Colours c, final Rect r,
                                final WifiInReach network, final int ink, final int dim, final int off) {
        WifiArt.fan(g, r.x() + 6, r.y() + 8, network.bars(), ink, off);
        if (network.secured()) {
            WifiArt.lock(g, r.x() + 12, r.y() + 13, ink);
        }
        Draw.text(g, f, Texts.clip(f, network.name(), r.w() - 30), r.x() + 25, r.y() + 5, ink);
        Draw.text(g, f, say(network.connected() ? WifiTexts.CONNECTED
                : network.secured() ? WifiTexts.SECURED : WifiTexts.OPEN), r.x() + 25, r.y() + 15, dim);
    }

    /* The key typed in the network's own row, with Next and Cancel under it, as 10 and 11 ask it. */
    private static void inlineKey(final GuiGraphics g, final Font f, final WifiView v, final Row row, final int ink,
                                  final int accent, final int cancelFill, final int buttonInk, final int mx,
                                  final int my) {
        final Rect field = row.field();
        final Colours c = PALETTE.get();
        Draw.text(g, f, v.wrong() ? say(WifiTexts.WRONG) : say(WifiTexts.TEN_ENTER_KEY), field.x(), field.y() - 10,
                v.wrong() ? c.error() : ink);
        g.fill(field.x(), field.y(), field.right(), field.bottom(), c.knob());
        Draw.outline(g, field.x(), field.y(), field.w(), field.h(), accent);
        WifiArt.fieldText(g, f, field, v.password(), v.visible(), c.fieldInk(), true);
        flat(g, f, row.next(), say(WifiTexts.NEXT), accent, c.knob());
        flat(g, f, row.cancel(), say(WifiTexts.CANCEL), cancelFill, buttonInk);
    }

    /* A flat button of the newer editions: a filled rectangle and its word in the middle. */
    private static void flat(final GuiGraphics g, final Font f, final Rect r, final String label, final int fill,
                             final int ink) {
        g.fill(r.x(), r.y(), r.right(), r.bottom(), fill);
        Draw.textCentered(g, f, label, r.x() + r.w() / 2, r.y() + (r.h() - 7) / 2, ink);
    }

    /* One of 10's quick tiles: lit in the accent while what it stands for is on, grey and dim when it cannot be. */
    private static void tile(final GuiGraphics g, final Font f, final Rect r, final TextKey words, final boolean lit,
                             final int accent, final Colours c, final boolean enabled) {
        g.fill(r.x(), r.y(), r.right(), r.bottom(), lit ? accent : c.tenRow());
        final int ink = enabled ? c.tenInk() : c.tenOff();
        WifiArt.fan(g, r.x() + 5, r.y() + 5, 4, ink, ink);
        Draw.text(g, f, Texts.clip(f, say(words), r.w() - 8), r.x() + 4, r.bottom() - 11, ink);
    }

    /* The opened row of 7's list: Connect automatically and Connect, or that it is the one the computer is on. */
    private static void openedRow(final GuiGraphics g, final Font f, final OsSkin s, final Row row,
                                  final WifiInReach network, final boolean remember, final int ink, final int mx,
                                  final int my) {
        if (network.connected()) {
            Draw.text(g, f, say(WifiTexts.CONNECTED), row.auto().x(), row.auto().y() + 1, s.dim());
            return;
        }
        WifiArt.box(g, row.auto().x(), row.auto().y(), remember, s.edge(), s.fieldBg(), ink);
        Draw.text(g, f, say(WifiTexts.AUTOMATICALLY), row.auto().x() + 13, row.auto().y() + 1, ink);
        final Rect b = row.connect();
        s.button(g, f, b.x(), b.y(), b.w(), b.h(), say(WifiTexts.CONNECT), b.contains(mx, my), false, true);
    }

    /* A labelled key field of the skin's own, the label left of it. */
    private static void keyField(final GuiGraphics g, final Font f, final OsSkin s, final Rect r,
                                 final TextKey label, final TypedText typed, final boolean visible,
                                 final boolean typing) {
        Draw.text(g, f, say(label), 10, r.y() + 2, s.text());
        s.field(g, r.x(), r.y(), r.w(), r.h(), typing);
        WifiArt.fieldText(g, f, r, typed, visible, s.text(), typing);
    }

    /* What a dialog says when the key given was not the network's, or the two keys were not the same. */
    private static void refusal(final GuiGraphics g, final Font f, final WifiView v, final int x, final int y) {
        if (v.wrong() || v.keysDiffer()) {
            Draw.text(g, f, say(v.keysDiffer() ? WifiTexts.XP_KEYS_DIFFER : WifiTexts.WRONG), x, y,
                    PALETTE.get().error());
        }
    }

    private static void buttons(final GuiGraphics g, final Font f, final OsSkin s, final Dialog d,
                                final TextKey ok, final int mx, final int my) {
        final Rect a = d.ok();
        final Rect b = d.cancel();
        s.button(g, f, a.x(), a.y(), a.w(), a.h(), say(ok), a.contains(mx, my), false, true);
        s.button(g, f, b.x(), b.y(), b.w(), b.h(), say(WifiTexts.CANCEL), b.contains(mx, my), false, false);
    }

    /* Says, across the list, that nothing is in reach or that the radio is off; true when it did. */
    private static boolean empty(final GuiGraphics g, final Font f, final WifiView v, final int x, final int y,
                                 final int w, final int ink) {
        if (!v.networks().isEmpty()) {
            return false;
        }
        Draw.textCentered(g, f, say(v.radio() ? WifiTexts.NONE_IN_REACH : WifiTexts.RADIO_OFF), x + w / 2, y, ink);
        return true;
    }

    /* The line under 7's status: networks there are, none, or the radio off. */
    private static String status(final WifiView v, final TextKey some) {
        return say(!v.radio() ? WifiTexts.RADIO_OFF : v.networks().isEmpty() ? WifiTexts.NONE_IN_REACH : some);
    }

    private static String say(final TextKey key) {
        return GameText.resolve(key);
    }

    /**
     * The editions' own colours: XP's signal bars lit and dark, the lock, its task pane's gradient, heads, bodies and
     * ink, its list's rim and dim words; 7's list's gradient, rim, rules, section words, opened row and its rim, its
     * foot, its bars and lock; 10's flyout, rim, opened and hovered rows, ink, dim words, link, tiles and grey; 11's
     * opened row and its rim, a switch's dark track and its knob; the red of a refused key; XP's dim words; and the ink
     * typed in a white field.
     */
    private record Colours(int signal, int signalOff, int lock, int xpPaneTop, int xpPaneBottom, int xpTaskHead,
                           int xpTaskBody, int xpTaskInk, int xpListEdge, int sevenTop, int sevenBottom, int sevenEdge,
                           int sevenRule, int sevenSection, int sevenRow, int sevenRowEdge, int sevenBand,
                           int sevenSignal, int sevenLock, int tenFill, int tenEdge, int tenRow, int tenHover,
                           int tenInk, int tenDim, int tenLink, int tenOff, int elevenRow, int elevenRowEdge,
                           int elevenOff, int knob, int error, int xpDim, int fieldInk) {
    }
}

/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Dialog;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Geometry;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Look;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Part;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Rect;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Row;
import dev.jstech.computers.wireless.WifiInReach;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The Linux desktops' Wi-Fi pickers (computers/docs/design/wireless.md), each as its real one was: GNOME 2's nm-applet
 * menu and its authentication dialog, GNOME 3's system menu and its two dark dialogs over the dimmed screen, KDE 4's
 * Network Management popup, Plasma's Networks applet asking the password in the network's row, and Cinnamon's network
 * applet with nm-applet's dialog in its colours.
 */
@PaletteHolder
final class WifiLinuxArt {

    private static final int LINE = 10;
    /**
     * The colours the Linux pickers had beside their desktops' skins: GNOME 3's dimmed screen and dark dialogs, KDE 4's
     * popup, Plasma's and Cinnamon's dark applets, a switch's knob, the red of a refused password, the gold of
     * nm-applet's key and the dark bars of a weak signal.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "panel/wifi_linux",
            new Colours(0x6E000000, 0xFF353539, 0xFF1E1E22, 0xFF2A2A2E, 0xFF45454B, 0xFFFFFFFF, 0xFFB0B0B8,
                    0xFF6A6A70, 0xFFF4F4F3, 0xFFB8B6B4, 0xF2232629, 0xFF3B4045, 0xFF31363B, 0xFFEFF0F1, 0xFFA1A9B1,
                    0xFF1B1E20, 0xFF5A6066, 0xF23A3A3A, 0xFF505050, 0xFF505050, 0xFFFFFFFF, 0xFFB6B6B6, 0xFF707070,
                    0xFFFFFFFF, 0xFFD13438, 0xFFC49A00, 0xFFA8A6A2));

    private WifiLinuxArt() {
    }

    static void list(final GuiGraphics g, final Font f, final WifiView v, final Geometry geo, final int mx,
                     final int my) {
        switch (v.look()) {
            case GNOME2 -> gnome2(g, f, v, geo, mx, my);
            case GNOME3 -> {
                if (v.stage() == WifiPopup.Stage.MENU) {
                    systemMenu(g, f, v, geo, mx, my);
                } else {
                    gnome3(g, f, v, geo, mx, my);
                }
            }
            case KDE4 -> kde4(g, f, v, geo, mx, my);
            case PLASMA -> plasma(g, f, v, geo, mx, my);
            default -> cinnamon(g, f, v, geo, mx, my);
        }
    }

    static void dialog(final GuiGraphics g, final Font f, final WifiView v, final Dialog d, final int mx,
                       final int my) {
        switch (v.look()) {
            case GNOME3 -> gnome3Key(g, f, v, d, mx, my);
            case KDE4 -> kde4Key(g, f, v, d, mx, my);
            case CINNAMON -> gtkKey(g, f, v, d, mx, my, WifiTexts.CINNAMON_DIALOG, WifiTexts.GNOME3_AUTH,
                    WifiTexts.GNOME3_SAID);
            default -> gtkKey(g, f, v, d, mx, my, WifiTexts.GNOME2_DIALOG, WifiTexts.GNOME2_HEAD,
                    WifiTexts.GNOME2_SAID);
        }
    }

    /** GNOME 3's dimming of the whole screen behind its dialogs. */
    static void dim(final GuiGraphics g, final int sw, final int sh) {
        g.fill(0, 0, sw, sh, PALETTE.get().gnome3Dim());
    }

    private static void gnome2(final GuiGraphics g, final Font f, final WifiView v, final Geometry geo, final int mx,
                               final int my) {
        final OsSkin s = v.skin();
        final Colours c = PALETTE.get();
        final int w = geo.width();
        s.windowShadow(g, 0, 0, w, geo.height());
        g.fill(0, 0, w, geo.height(), s.windowBg());
        Draw.outline(g, 0, 0, w, geo.height(), s.windowBorder());
        Draw.text(g, f, say(WifiTexts.GNOME2_HEADING), 8, 3, s.dim());
        empty(g, f, v, 17, 17, s.dim());
        for (int i = 0; i < geo.rows().size(); i++) {
            final Rect r = geo.rows().get(i).bounds();
            final WifiInReach network = v.networks().get(i);
            final boolean hot = r.contains(mx, my);
            if (hot) {
                g.fill(r.x(), r.y(), r.right(), r.bottom(), s.listSelect());
            }
            final int ink = s.listRowText(hot);
            if (network.connected()) {
                g.fill(r.x() + 6, r.y() + 6, r.x() + 10, r.y() + 10, ink);
            }
            Draw.text(g, f, Texts.clip(f, network.name(), r.w() - 60), r.x() + 16, r.y() + 4, ink);
            if (network.secured()) {
                WifiArt.lock(g, r.right() - 35, r.y() + 5, ink);
            }
            WifiArt.bars(g, r.right() - 24, r.y() + 3, network.bars(), 4, ink, c.barOff());
        }
        rules(g, geo, s.edge());
        greyed(g, f, geo.part(Part.HIDDEN), WifiTexts.GNOME2_HIDDEN, s.dim());
        greyed(g, f, geo.part(Part.CREATE), WifiTexts.GNOME2_CREATE, s.dim());
        greyed(g, f, geo.part(Part.VPN), WifiTexts.GNOME2_VPN, s.dim());
    }

    /* nm-applet's password dialog, in the skin's own window: the key, what it asks, the security, the password. */
    private static void gtkKey(final GuiGraphics g, final Font f, final WifiView v, final Dialog d, final int mx,
                               final int my, final TextKey title, final TextKey head, final TextKey said) {
        final OsSkin s = v.skin();
        final Colours c = PALETTE.get();
        WifiFramesArt.window(g, f, s, d.width(), d.height(), say(title));
        WifiArt.key(g, 12, d.textY() + 4, c.keyGold());
        WifiArt.big(g, f, say(head), 40, d.textY(), s.text());
        WifiArt.wrapped(g, f, GameText.resolve(said.with(v.askedName())), 40, d.textY() + 15, d.width() - 50, 9,
                s.dim());
        final Rect sec = d.security();
        Draw.text(g, f, say(WifiTexts.SECURITY), 40, sec.y() + 2, s.text());
        s.field(g, sec.x(), sec.y(), sec.w(), sec.h(), false);
        Draw.text(g, f, say(WifiTexts.WPA_PERSONAL), sec.x() + 3, sec.y() + 2, s.text());
        WifiArt.caret(g, sec.right() - 7, sec.y() + 5, s.text());
        password(g, f, v, d.field(), WifiTexts.PASSWORD_LABEL, 40);
        checkbox(g, f, s, d.show(), v.visible(), WifiTexts.SHOW_PASSWORD);
        refusal(g, f, v, 40, d.show().bottom() + 3);
        buttons(g, f, s, d, WifiTexts.CONNECT, mx, my);
    }

    private static void systemMenu(final GuiGraphics g, final Font f, final WifiView v, final Geometry geo,
                                   final int mx, final int my) {
        final Colours c = PALETTE.get();
        final int w = geo.width();
        g.fill(0, 0, w, geo.height(), c.gnome3Fill());
        Draw.outline(g, 0, 0, w, geo.height(), c.gnome3Edge());
        final Rect head = geo.part(Part.WIFI_ROW);
        WifiArt.fan(g, head.x() + 6, head.y() + 6, v.on() == null ? 1 : v.on().bars(), c.gnome3Ink(), c.gnome3Off());
        final String state = !v.radio() ? say(WifiTexts.GNOME3_OFF)
                : v.on() == null ? say(WifiTexts.GNOME3_NOT_CONNECTED) : v.on().name();
        Draw.text(g, f, Texts.clip(f, state, w - 34), head.x() + 20, head.y() + 4, c.gnome3Ink());
        WifiArt.caret(g, head.right() - 9, head.y() + 6, c.gnome3Ink());
        rules(g, geo, c.gnome3Edge());
        item(g, f, geo.part(Part.SELECT), WifiTexts.GNOME3_SELECT, c, mx, my);
        item(g, f, geo.part(Part.RADIO), v.radio() ? WifiTexts.GNOME3_TURN_OFF : WifiTexts.GNOME3_TURN_ON, c, mx, my);
        item(g, f, geo.part(Part.SETTINGS), WifiTexts.GNOME3_SETTINGS, c, mx, my);
    }

    private static void gnome3(final GuiGraphics g, final Font f, final WifiView v, final Geometry geo, final int mx,
                               final int my) {
        final Colours c = PALETTE.get();
        final int w = geo.width();
        final int h = geo.height();
        g.fill(0, 0, w, h, c.gnome3Fill());
        Draw.outline(g, 0, 0, w, h, c.gnome3Edge());
        final String title = say(WifiTexts.GNOME3_TITLE);
        WifiArt.big(g, f, title, (w - WifiArt.bigWidth(f, title)) / 2, 10, c.gnome3Ink());
        Draw.textCentered(g, f, say(WifiTexts.GNOME3_SELECT_A), w / 2, 26, c.gnome3DimInk());
        g.fill(11, 39, w - 11, h - 37, c.gnome3Well());
        empty(g, f, v, 24, 50, c.gnome3DimInk());
        for (int i = 0; i < geo.rows().size(); i++) {
            final Rect r = geo.rows().get(i).bounds();
            final WifiInReach network = v.networks().get(i);
            if (i == v.opened() || r.contains(mx, my)) {
                g.fill(r.x(), r.y(), r.right(), r.bottom(), c.gnome3Row());
            }
            WifiArt.fan(g, r.x() + 7, r.y() + 11, network.bars(), c.gnome3Ink(), c.gnome3Off());
            Draw.text(g, f, Texts.clip(f, network.name(), r.w() - 60), r.x() + 28, r.y() + 10, c.gnome3Ink());
            if (network.connected()) {
                Draw.text(g, f, say(WifiTexts.CONNECTED), r.right() - 60, r.y() + 10, c.gnome3DimInk());
            } else if (network.secured()) {
                WifiArt.lock(g, r.right() - 17, r.y() + 11, c.gnome3Ink());
            }
        }
        halves(g, f, geo.part(Part.CLOSE), geo.part(Part.CONNECT), v.opened() >= 0, v.skin().accent(), c, mx, my);
    }

    private static void gnome3Key(final GuiGraphics g, final Font f, final WifiView v, final Dialog d, final int mx,
                                  final int my) {
        final Colours c = PALETTE.get();
        final int w = d.width();
        g.fill(0, 0, w, d.height(), c.gnome3Fill());
        Draw.outline(g, 0, 0, w, d.height(), c.gnome3Edge());
        Draw.textCentered(g, f, say(WifiTexts.GNOME3_AUTH), w / 2, d.textY(), c.gnome3Ink());
        WifiArt.wrapped(g, f, GameText.resolve(WifiTexts.GNOME3_SAID.with(v.askedName())), 20, d.textY() + 16,
                w - 40, 9, c.gnome3DimInk());
        final Rect field = d.field();
        Draw.text(g, f, say(WifiTexts.PASSWORD), 20, field.y() + 4, c.gnome3Ink());
        g.fill(field.x(), field.y(), field.right(), field.bottom(), c.gnome3Well());
        Draw.outline(g, field.x(), field.y(), field.w(), field.h(), v.skin().accent());
        WifiArt.fieldText(g, f, field, WifiArt.shown(v.password(), v.visible()), c.gnome3Ink(), true);
        final Rect show = d.show();
        WifiArt.box(g, show.x(), show.y(), v.visible(), c.gnome3Off(), c.gnome3Well(), c.gnome3Ink());
        Draw.text(g, f, say(WifiTexts.SHOW_PASSWORD), show.x() + 13, show.y() + 1, c.gnome3Ink());
        refusal(g, f, v, 20, show.bottom() + 6);
        g.fill(0, d.cancel().y() - 1, w, d.cancel().y(), c.gnome3Edge());
        halves(g, f, d.cancel(), d.ok(), true, v.skin().accent(), c, mx, my);
    }

    private static void kde4(final GuiGraphics g, final Font f, final WifiView v, final Geometry geo, final int mx,
                             final int my) {
        final OsSkin s = v.skin();
        final Colours c = PALETTE.get();
        final int w = geo.width();
        final int h = geo.height();
        s.windowShadow(g, 0, 0, w, h);
        g.fillGradient(0, 0, w, h, c.kdeTop(), s.windowBg());
        Draw.outline(g, 0, 0, w, h, s.windowBorder());
        WifiArt.big(g, f, say(WifiTexts.KDE_INTERFACES), 8, 5, s.text());
        g.fill(7, 21, 117, 55, s.fieldBg());
        Draw.outline(g, 7, 21, 110, 34, s.edge());
        WifiArt.fan(g, 12, 27, v.on() == null ? 1 : v.on().bars(), v.on() == null ? c.kdeOff() : s.text(), c.kdeOff());
        Draw.text(g, f, say(WifiTexts.KDE_WIRELESS), 26, 25, s.text());
        final String state = v.on() == null ? say(WifiTexts.KDE_NOT_CONNECTED)
                : GameText.resolve(WifiTexts.KDE_CONNECTED_TO.with(v.on().name()));
        Draw.text(g, f, Texts.clip(f, state, 88), 26, 37, s.dim());
        WifiArt.big(g, f, say(WifiTexts.KDE_CONNECTIONS), 127, 5, s.text());
        empty(g, f, v, 130, 30, s.dim());
        for (int i = 0; i < geo.rows().size(); i++) {
            final Row row = geo.rows().get(i);
            final Rect r = row.bounds();
            final WifiInReach network = v.networks().get(i);
            if (i == v.opened() || r.contains(mx, my)) {
                g.fill(r.x(), r.y(), r.right(), r.bottom(), s.listHover());
                Draw.outline(g, r.x(), r.y(), r.w(), r.h(), s.accent());
            }
            WifiArt.fan(g, r.x() + 5, r.y() + 8, network.bars(), s.text(), c.kdeOff());
            Draw.text(g, f, Texts.clip(f, network.name(), r.w() - 80), r.x() + 24, r.y() + 7, s.text());
            if (network.secured()) {
                WifiArt.lock(g, r.right() - 13, r.y() + 8, s.text());
            }
            final Rect b = row.connect();
            if (b.present() && !network.connected()) {
                s.button(g, f, b.x(), b.y(), b.w(), b.h(), say(WifiTexts.CONNECT), b.contains(mx, my), false, false);
            }
        }
        checkbox(g, f, s, geo.part(Part.RADIO), v.radio(), WifiTexts.KDE_ENABLE);
        final Rect manage = geo.part(Part.SETTINGS);
        final String words = say(WifiTexts.KDE_MANAGE);
        Draw.text(g, f, words, manage.right() - f.width(words), manage.y() + 1, s.accent());
    }

    private static void kde4Key(final GuiGraphics g, final Font f, final WifiView v, final Dialog d, final int mx,
                                final int my) {
        final OsSkin s = v.skin();
        WifiFramesArt.window(g, f, s, d.width(), d.height(),
                GameText.resolve(WifiTexts.KDE_DIALOG.with(v.askedName())));
        Draw.text(g, f, say(WifiTexts.KDE_SECURITY), 11, d.textY(), s.text());
        Draw.text(g, f, Texts.clip(f, GameText.resolve(WifiTexts.KDE_NEEDS.with(v.askedName())), d.width() - 22),
                11, d.textY() + 12, s.dim());
        password(g, f, v, d.field(), WifiTexts.PASSWORD_LABEL, 11);
        checkbox(g, f, s, d.show(), v.visible(), WifiTexts.SHOW_PASSWORD);
        refusal(g, f, v, 11, d.show().bottom() + 3);
        buttons(g, f, s, d, WifiTexts.OK, mx, my);
    }

    private static void plasma(final GuiGraphics g, final Font f, final WifiView v, final Geometry geo, final int mx,
                               final int my) {
        final Colours c = PALETTE.get();
        final int accent = v.skin().accent();
        final int w = geo.width();
        final int h = geo.height();
        g.fill(0, 0, w, h, c.plasmaFill());
        Draw.outline(g, 0, 0, w, h, c.plasmaEdge());
        final Rect search = geo.part(Part.SEARCH);
        g.fill(search.x(), search.y(), search.right(), search.bottom(), c.plasmaField());
        Draw.outline(g, search.x(), search.y(), search.w(), search.h(), v.searching() ? accent : c.plasmaEdge());
        if (v.search().isEmpty() && !v.searching()) {
            Draw.text(g, f, say(WifiTexts.PLASMA_SEARCH), search.x() + 3, search.y() + 3, c.plasmaDim());
        } else {
            WifiArt.fieldText(g, f, search, v.search(), c.plasmaInk(), v.searching());
        }
        WifiArt.toggle(g, geo.part(Part.RADIO), v.radio(), accent, c.plasmaOff(), c.knob());
        empty(g, f, v, 12, 36, c.plasmaDim());
        for (int i = 0; i < geo.rows().size(); i++) {
            final Row row = geo.rows().get(i);
            final Rect r = row.bounds();
            final WifiInReach network = v.networks().get(i);
            final boolean opened = i == v.opened();
            final boolean hot = r.contains(mx, my);
            if (opened || hot) {
                g.fill(r.x(), r.y(), r.right(), r.bottom(), c.plasmaRow());
            }
            if (opened) {
                Draw.outline(g, r.x(), r.y(), r.w(), r.h(), accent);
            }
            WifiArt.fan(g, r.x() + 7, r.y() + 9, network.bars(), c.plasmaInk(), c.plasmaOff());
            Draw.text(g, f, Texts.clip(f, network.name(), r.w() - 95), r.x() + 28, r.y() + 5, c.plasmaInk());
            final boolean refused = opened && v.wrong();
            Draw.text(g, f, refused ? say(WifiTexts.WRONG) : say(network.connected() ? WifiTexts.CONNECTED
                    : network.secured() ? WifiTexts.SECURED : WifiTexts.OPEN), r.x() + 28, r.y() + 16,
                    refused ? c.error() : c.plasmaDim());
            final Rect b = row.connect();
            if ((opened || hot) && !network.connected()) {
                final Rect at = b.present() ? b : new Rect(r.right() - 57, r.y() + 7, 52, 16);
                g.fill(at.x(), at.y(), at.right(), at.bottom(), c.plasmaRow());
                Draw.outline(g, at.x(), at.y(), at.w(), at.h(), c.plasmaOff());
                Draw.textCentered(g, f, say(WifiTexts.CONNECT), at.x() + at.w() / 2, at.y() + 4, c.plasmaInk());
            }
            if (row.field().present()) {
                final Rect field = row.field();
                g.fill(field.x(), field.y(), field.right(), field.bottom(), c.plasmaField());
                Draw.outline(g, field.x(), field.y(), field.w(), field.h(), accent);
                WifiArt.fieldText(g, f, field, WifiArt.shown(v.password(), v.visible()), c.plasmaInk(), true);
                final Rect eye = row.eye();
                Draw.outline(g, eye.x(), eye.y() + 2, eye.w(), eye.h() - 4, v.visible() ? accent : c.plasmaInk());
                g.fill(eye.x() + 4, eye.y() + 4, eye.x() + 6, eye.y() + 6, v.visible() ? accent : c.plasmaInk());
            }
        }
        rules(g, geo, c.plasmaEdge());
        final Rect configure = geo.part(Part.SETTINGS);
        Draw.text(g, f, say(WifiTexts.PLASMA_CONFIGURE), configure.x(), configure.y(), c.plasmaInk());
    }

    private static void cinnamon(final GuiGraphics g, final Font f, final WifiView v, final Geometry geo,
                                 final int mx, final int my) {
        final Colours c = PALETTE.get();
        final int w = geo.width();
        final int h = geo.height();
        v.skin().windowShadow(g, 0, 0, w, h);
        g.fill(0, 0, w, h, c.cinnamonFill());
        Draw.outline(g, 0, 0, w, h, c.cinnamonEdge());
        WifiArt.big(g, f, say(WifiTexts.CINNAMON_TITLE), 8, 8, c.cinnamonInk());
        WifiArt.toggle(g, geo.part(Part.RADIO), v.radio(), v.skin().accent(), c.cinnamonOff(), c.knob());
        Draw.text(g, f, say(WifiTexts.CINNAMON_NETWORKS), 8, 27, c.cinnamonDim());
        empty(g, f, v, 12, 42, c.cinnamonDim());
        for (int i = 0; i < geo.rows().size(); i++) {
            final Rect r = geo.rows().get(i).bounds();
            final WifiInReach network = v.networks().get(i);
            if (r.contains(mx, my)) {
                g.fill(r.x(), r.y(), r.right(), r.bottom(), c.cinnamonRow());
            }
            WifiArt.fan(g, r.x() + 8, r.y() + 7, network.bars(), c.cinnamonInk(), c.cinnamonOff());
            Draw.text(g, f, Texts.clip(f, network.name(), r.w() - 50), r.x() + 29, r.y() + 5, c.cinnamonInk());
            if (network.connected()) {
                g.fill(r.x() + 22, r.y() + 8, r.x() + 25, r.y() + 11, c.cinnamonInk());
            }
            if (network.secured()) {
                WifiArt.lock(g, r.right() - 17, r.y() + 7, c.cinnamonInk());
            }
        }
        rules(g, geo, c.cinnamonEdge());
        Draw.text(g, f, say(WifiTexts.CINNAMON_SETTINGS), geo.part(Part.SETTINGS).x(), geo.part(Part.SETTINGS).y(),
                c.cinnamonInk());
        Draw.text(g, f, say(WifiTexts.CINNAMON_CONNECTIONS), geo.part(Part.SETTINGS_ALSO).x(),
                geo.part(Part.SETTINGS_ALSO).y(), c.cinnamonInk());
    }

    /* A labelled password field of the skin's own, the label from {@code labelX}. */
    private static void password(final GuiGraphics g, final Font f, final WifiView v, final Rect r,
                                 final TextKey label, final int labelX) {
        final OsSkin s = v.skin();
        Draw.text(g, f, say(label), labelX, r.y() + 2, s.text());
        s.field(g, r.x(), r.y(), r.w(), r.h(), true);
        WifiArt.fieldText(g, f, r, WifiArt.shown(v.password(), v.visible()), s.text(), true);
    }

    private static void checkbox(final GuiGraphics g, final Font f, final OsSkin s, final Rect r,
                                 final boolean ticked, final TextKey words) {
        WifiArt.box(g, r.x(), r.y(), ticked, s.edge(), s.fieldBg(), s.text());
        Draw.text(g, f, say(words), r.x() + 13, r.y() + 1, s.text());
    }

    private static void buttons(final GuiGraphics g, final Font f, final OsSkin s, final Dialog d, final TextKey ok,
                                final int mx, final int my) {
        final Rect a = d.ok();
        final Rect b = d.cancel();
        s.button(g, f, a.x(), a.y(), a.w(), a.h(), say(ok), a.contains(mx, my), false, true);
        s.button(g, f, b.x(), b.y(), b.w(), b.h(), say(WifiTexts.CANCEL), b.contains(mx, my), false, false);
    }

    /* GNOME 3's dialog foot: Cancel and the button that acts, side by side across the whole width. */
    private static void halves(final GuiGraphics g, final Font f, final Rect cancel, final Rect act,
                               final boolean enabled, final int accent, final Colours c, final int mx, final int my) {
        if (cancel.contains(mx, my)) {
            g.fill(cancel.x(), cancel.y(), cancel.right(), cancel.bottom(), c.gnome3Row());
        }
        Draw.textCentered(g, f, say(WifiTexts.CANCEL), cancel.x() + cancel.w() / 2, cancel.y() + 11, c.gnome3Ink());
        g.fill(act.x(), act.y(), act.right() - 1, act.bottom() - 1, enabled ? accent : c.gnome3Row());
        Draw.textCentered(g, f, say(WifiTexts.CONNECT), act.x() + act.w() / 2, act.y() + 11,
                enabled ? c.gnome3Ink() : c.gnome3DimInk());
    }

    private static void item(final GuiGraphics g, final Font f, final Rect r, final TextKey words, final Colours c,
                             final int mx, final int my) {
        if (r.contains(mx, my)) {
            g.fill(r.x() + 1, r.y(), r.right() - 1, r.bottom(), c.gnome3Row());
        }
        Draw.text(g, f, say(words), r.x() + 20, r.y() + 4, c.gnome3Ink());
    }

    private static void greyed(final GuiGraphics g, final Font f, final Rect r, final TextKey words, final int dim) {
        if (r.present()) {
            Draw.text(g, f, say(words), r.x() + 16, r.y() + 4, dim);
        }
    }

    private static void rules(final GuiGraphics g, final Geometry geo, final int colour) {
        for (final int rule : geo.rules()) {
            g.fill(4, rule, geo.width() - 4, rule + 1, colour);
        }
    }

    private static void refusal(final GuiGraphics g, final Font f, final WifiView v, final int x, final int y) {
        if (v.wrong()) {
            Draw.text(g, f, say(WifiTexts.WRONG), x, y, PALETTE.get().error());
        }
    }

    /* Says, where the first row would stand, that nothing is in reach or that the radio is off. */
    private static void empty(final GuiGraphics g, final Font f, final WifiView v, final int x, final int y,
                              final int ink) {
        if (v.networks().isEmpty()) {
            Draw.text(g, f, say(v.radio() ? WifiTexts.NONE_IN_REACH : WifiTexts.RADIO_OFF), x, y, ink);
        }
    }

    private static String say(final TextKey key) {
        return GameText.resolve(key);
    }

    /** The Linux pickers' own colours, in the order the palette lists them. */
    private record Colours(int gnome3Dim, int gnome3Fill, int gnome3Edge, int gnome3Well, int gnome3Row,
                           int gnome3Ink, int gnome3DimInk, int gnome3Off, int kdeTop, int kdeOff, int plasmaFill,
                           int plasmaEdge, int plasmaRow, int plasmaInk, int plasmaDim, int plasmaField,
                           int plasmaOff, int cinnamonFill, int cinnamonEdge, int cinnamonRow, int cinnamonInk,
                           int cinnamonDim, int cinnamonOff, int knob, int error, int keyGold, int barOff) {
    }
}

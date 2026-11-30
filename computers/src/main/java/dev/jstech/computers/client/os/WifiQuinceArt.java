/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.WifiPopupLayout;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Dialog;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Geometry;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Look;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Part;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Rect;
import dev.jstech.computers.wireless.WifiInReach;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Quince's Wi-Fi pickers (computers/docs/design/wireless.md), in Quince's own colours and shapes: OS 9's AirPort with
 * its switch, its Choose network pop-up and its signal meter; Quince OS X's AirPort menu, called Wi-Fi on the flat
 * face, down from the fan in the menu bar; quinceOS's Wi-Fi menu; and the dialog each asks a password in.
 */
final class WifiQuinceArt {

    /** How much larger the fan that heads AirPort and its dialogs is drawn. */
    private static final int BIG_FAN = 3;
    /** The cells of OS 9's signal meter. */
    private static final int METER = 8;
    private static final int ROW = 12;

    private WifiQuinceArt() {
    }

    static void list(final GuiGraphics g, final Font f, final WifiView v, final Geometry geo, final int mx,
                     final int my) {
        switch (v.look()) {
            case AIRPORT_CLASSIC -> airport(g, f, v, geo, mx, my);
            case QUINCEOS -> quinceOs(g, f, v, geo, mx, my);
            default -> menuExtra(g, f, v, geo, mx, my);
        }
    }

    static void dialog(final GuiGraphics g, final Font f, final WifiView v, final Dialog d, final int mx,
                       final int my) {
        final QuinceLook look = v.quince();
        final QuinceLook.Colours c = look.colours();
        QuinceArt.dialog(g, look, 0, 0, d.width(), d.height());
        final boolean classic = v.look() == Look.AIRPORT_CLASSIC;
        bigFan(g, classic ? 10 : 12, 11, classic ? c.ink() : c.select());
        final String said = classic ? GameText.resolve(WifiTexts.AIRPORT_NEEDS.with(v.askedName()))
                : GameText.resolve(WifiTexts.OSX_REQUIRES.with(word(v), v.askedName()));
        WifiArt.wrapped(g, f, said, classic ? 40 : 43, d.textY(), d.width() - (classic ? 50 : 55), 10, c.ink());
        final Rect field = d.field();
        Draw.text(g, f, say(WifiTexts.PASSWORD_LABEL), field.x() - 3 - f.width(say(WifiTexts.PASSWORD_LABEL)),
                field.y() + 3, c.ink());
        g.fill(field.x(), field.y(), field.right(), field.bottom(), c.menu());
        Draw.outline(g, field.x(), field.y(), field.w(), field.h(), classic ? c.frame() : c.select());
        WifiArt.fieldText(g, f, field, WifiArt.shown(v.password(), v.visible()), c.ink(), true);
        checkbox(g, f, c, d.show(), v.visible(), WifiTexts.SHOW_PASSWORD);
        checkbox(g, f, c, d.remember(), v.remember(), WifiTexts.REMEMBER);
        if (v.wrong()) {
            final int y = d.remember().present() ? d.remember().bottom() + 3 : field.bottom() + 4;
            Draw.text(g, f, say(WifiTexts.WRONG), d.show().present() ? d.show().x() : field.x(), y, c.ink());
        }
        button(g, f, look, d.cancel(), say(WifiTexts.CANCEL), false, mx, my);
        button(g, f, look, d.ok(), say(classic ? WifiTexts.OK : WifiTexts.JOIN), true, mx, my);
    }

    /* OS 9's AirPort: its window, the fan, the switch, the Choose network pop-up and the signal meter. */
    private static void airport(final GuiGraphics g, final Font f, final WifiView v, final Geometry geo,
                                final int mx, final int my) {
        final QuinceLook look = v.quince();
        final QuinceLook.Colours c = look.colours();
        final int w = geo.width();
        final int h = geo.height();
        QuinceArt.window(g, f, look, 0, 0, w, h, say(WifiTexts.AIRPORT), true);
        bigFan(g, 9, 20, c.ink());
        final String airport = say(WifiTexts.AIRPORT);
        Draw.text(g, f, GameText.resolve((v.radio() ? WifiTexts.AIRPORT_STATE_ON : WifiTexts.AIRPORT_STATE_OFF)
                .with(airport)), 40, 19, c.ink());
        button(g, f, look, geo.part(Part.RADIO), GameText.resolve((v.radio() ? WifiTexts.AIRPORT_TURN_OFF
                : WifiTexts.AIRPORT_TURN_ON).with(airport)), false, mx, my);
        Draw.text(g, f, say(WifiTexts.AIRPORT_CHOOSE), 40, 40, c.ink());
        final Rect chooser = geo.part(Part.CHOOSER);
        QuinceArt.bevel(g, chooser.x(), chooser.y(), chooser.right(), chooser.bottom(), c.button(), c.light(),
                c.shade());
        Draw.outline(g, chooser.x(), chooser.y(), chooser.w(), chooser.h(), c.frame());
        final String chosen = v.on() == null ? say(WifiTexts.AIRPORT_NONE) : v.on().name();
        Draw.text(g, f, Texts.clip(f, chosen, chooser.w() - 16), chooser.x() + 4, chooser.y() + 3, c.ink());
        WifiArt.caret(g, chooser.right() - 7, chooser.y() + 5, c.ink());
        Draw.text(g, f, say(WifiTexts.AIRPORT_SIGNAL), 40, 71, c.ink());
        final int lit = v.on() == null ? 0 : (v.on().signal() * METER + 99) / 100;
        for (int i = 0; i < METER; i++) {
            g.fill(112 + i * 7, 71, 117 + i * 7, 79, i < lit ? c.select() : c.shade());
        }
        if (v.choosing()) {
            final List<Rect> rows = WifiPopupLayout.chooserRows(geo, v.networks().size());
            if (!rows.isEmpty()) {
                final Rect first = rows.getFirst();
                final int bottom = rows.getLast().bottom();
                g.fill(first.x() + 2, first.y() + 2, first.right() + 2, bottom + 2, c.shadow());
                g.fill(first.x(), first.y(), first.right(), bottom, c.menu());
                Draw.outline(g, first.x(), first.y(), first.w(), bottom - first.y(), c.menuEdge());
            }
            for (int i = 0; i < rows.size(); i++) {
                menuRow(g, f, c, rows.get(i), v.networks().get(i), mx, my, false);
            }
        }
    }

    /* Quince OS X's AirPort menu, Wi-Fi on the flat face, down from the fan in the menu bar. */
    private static void menuExtra(final GuiGraphics g, final Font f, final WifiView v, final Geometry geo,
                                  final int mx, final int my) {
        final QuinceLook look = v.quince();
        final QuinceLook.Colours c = look.colours();
        menuFrame(g, look, geo.width(), geo.height());
        final String word = word(v);
        Draw.text(g, f, GameText.resolve((v.radio() ? WifiTexts.AIRPORT_STATE_ON : WifiTexts.AIRPORT_STATE_OFF)
                .with(word)), 13, 4, c.dim());
        item(g, f, c, geo.part(Part.RADIO), GameText.resolve((v.radio() ? WifiTexts.AIRPORT_TURN_OFF
                : WifiTexts.AIRPORT_TURN_ON).with(word)), true, mx, my);
        rules(g, geo, c.shade());
        for (int i = 0; i < geo.rows().size(); i++) {
            menuRow(g, f, c, geo.rows().get(i).bounds(), v.networks().get(i), mx, my, true);
        }
        item(g, f, c, geo.part(Part.HIDDEN), say(WifiTexts.OSX_JOIN_OTHER), false, mx, my);
        item(g, f, c, geo.part(Part.CREATE), say(WifiTexts.OSX_CREATE), false, mx, my);
        item(g, f, c, geo.part(Part.SETTINGS), say(WifiTexts.OSX_PREFERENCES), true, mx, my);
    }

    /* quinceOS's Wi-Fi menu: Wi-Fi and its switch at its head, Other Networks under it. */
    private static void quinceOs(final GuiGraphics g, final Font f, final WifiView v, final Geometry geo,
                                 final int mx, final int my) {
        final QuinceLook look = v.quince();
        final QuinceLook.Colours c = look.colours();
        menuFrame(g, look, geo.width(), geo.height());
        Draw.text(g, f, say(WifiTexts.WIFI_WORD), 7, 4, c.ink());
        WifiArt.toggle(g, geo.part(Part.RADIO), v.radio(), c.select(), c.shade(), c.menu());
        rules(g, geo, c.shade());
        Draw.text(g, f, say(WifiTexts.QOS_OTHER_NETWORKS), 7, 18, c.dim());
        for (int i = 0; i < geo.rows().size(); i++) {
            menuRow(g, f, c, geo.rows().get(i).bounds(), v.networks().get(i), mx, my, true);
        }
        item(g, f, c, geo.part(Part.HIDDEN), say(WifiTexts.QOS_OTHER), false, mx, my);
        item(g, f, c, geo.part(Part.SETTINGS), say(WifiTexts.QOS_SETTINGS), true, mx, my);
    }

    /* A menu's frame in the look's own shape, as Quince's menus are drawn. */
    private static void menuFrame(final GuiGraphics g, final QuinceLook look, final int w, final int h) {
        final QuinceLook.Colours c = look.colours();
        g.fill(2, 2, w + 2, h + 2, c.shadow());
        QuinceArt.roundRect(g, 0, 0, w, h, Math.max(2, look.round()), c.menuEdge());
        QuinceArt.roundRect(g, 1, 1, w - 1, h - 1, Math.max(1, look.round() - 1), c.menu());
    }

    /* A network in a menu: lit under the cursor, ticked when the computer is on it, its lock and its fan. */
    private static void menuRow(final GuiGraphics g, final Font f, final QuinceLook.Colours c, final Rect r,
                                final WifiInReach network, final int mx, final int my, final boolean signal) {
        final boolean hot = r.contains(mx, my);
        if (hot) {
            g.fill(r.x() + 1, r.y(), r.right() - 1, r.bottom(), c.hot());
        }
        final int ink = hot ? c.hotInk() : c.ink();
        if (network.connected()) {
            WifiArt.tick(g, r.x() + 3, r.y() + 2, ink);
        }
        Draw.text(g, f, Texts.clip(f, network.name(), r.w() - 44), r.x() + 12, r.y() + 2, ink);
        if (signal) {
            if (network.secured()) {
                WifiArt.lock(g, r.right() - 28, r.y() + 3, ink);
            }
            WifiArt.fan(g, r.right() - 18, r.y() + 3, network.bars(), ink, hot ? ink : c.shade());
        }
    }

    private static void item(final GuiGraphics g, final Font f, final QuinceLook.Colours c, final Rect r,
                             final String words, final boolean enabled, final int mx, final int my) {
        if (!r.present()) {
            return;
        }
        final boolean hot = enabled && r.contains(mx, my);
        if (hot) {
            g.fill(r.x() + 1, r.y(), r.right() - 1, r.bottom(), c.hot());
        }
        Draw.text(g, f, words, r.x() + 12, r.y() + 2, hot ? c.hotInk() : enabled ? c.ink() : c.dim());
    }

    private static void button(final GuiGraphics g, final Font f, final QuinceLook look, final Rect r,
                               final String label, final boolean primary, final int mx, final int my) {
        QuinceArt.button(g, look, r.x(), r.y(), r.w(), r.h(), primary, r.contains(mx, my));
        Draw.textCentered(g, f, label, r.x() + r.w() / 2, r.y() + (r.h() - 7) / 2,
                QuinceArt.buttonInk(look, primary));
    }

    private static void checkbox(final GuiGraphics g, final Font f, final QuinceLook.Colours c, final Rect r,
                                 final boolean ticked, final TextKey words) {
        if (!r.present()) {
            return;
        }
        WifiArt.box(g, r.x(), r.y(), ticked, c.frame(), c.menu(), c.ink());
        Draw.text(g, f, say(words), r.x() + 13, r.y() + 1, c.ink());
    }

    private static void rules(final GuiGraphics g, final Geometry geo, final int colour) {
        for (final int rule : geo.rules()) {
            g.fill(4, rule, geo.width() - 4, rule + 1, colour);
        }
    }

    /* The fan that heads AirPort and its dialogs, three times the size of a menu's. */
    private static void bigFan(final GuiGraphics g, final int x, final int y, final int colour) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(BIG_FAN, BIG_FAN, 1.0F);
        WifiArt.fan(g, 0, 0, 4, colour, colour);
        g.pose().popPose();
    }

    /* What Quince called its Wi-Fi: AirPort on the Pulp face, Wi-Fi from the flat one on. */
    private static String word(final WifiView v) {
        return say(v.quince() == QuinceLook.PULP || v.quince() == QuinceLook.PLATINUM ? WifiTexts.AIRPORT
                : WifiTexts.WIFI_WORD);
    }

    private static String say(final TextKey key) {
        return GameText.resolve(key);
    }
}

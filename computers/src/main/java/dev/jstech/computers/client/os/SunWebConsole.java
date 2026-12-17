/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The Sun Java Web Console as the Solarix administration tools showed it, in the browser of the day: the browser's
 * menus, Back, Forward and Reload and the address, then the console's purple banner with the tool's name, who is
 * signed in and Sun's diamond mark, and the tool's tabs. Shared by ZFS Administration, the Container Manager and the
 * Sun Ray administration.
 */
@PaletteHolder
@TextHolder
public final class SunWebConsole {

    /** How tall the browser's menus, its bar, the banner and the tabs stand together. */
    static final int HEAD_H = 11 + 15 + 26 + 13;
    private static final int MENU_H = 11;
    private static final int BAR_H = 15;
    private static final int BANNER_H = 26;
    private static final int TAB_H = 13;
    /** The console's colours: the banner, its words, the tab strip, the chosen tab, the page. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/sun_web_console",
            new Colours(0xFF3A3060, 0xFFFFFFFF, 0xFFC8C8DC, 0xFFDCDCEC, 0xFFFFFFFF, 0xFFF0F0F8, 0xFF8C8CB0,
                    0xFF2E9A3A, 0xFFE0A030));

    private static final TextKey FILE = TextKey.of("jsc.sun_web_console.file", "File");
    private static final TextKey EDIT = TextKey.of("jsc.sun_web_console.edit", "Edit");
    private static final TextKey VIEW = TextKey.of("jsc.sun_web_console.view", "View");
    private static final TextKey GO = TextKey.of("jsc.sun_web_console.go", "Go");
    private static final TextKey BOOKMARKS = TextKey.of("jsc.sun_web_console.bookmarks", "Bookmarks");
    private static final TextKey TOOLS = TextKey.of("jsc.sun_web_console.tools", "Tools");
    private static final TextKey HELP = TextKey.of("jsc.sun_web_console.help", "Help");
    private static final TextKey BACK = TextKey.of("jsc.sun_web_console.back", "Back");
    private static final TextKey FORWARD = TextKey.of("jsc.sun_web_console.forward", "Forward");
    private static final TextKey RELOAD = TextKey.of("jsc.sun_web_console.reload", "Reload");
    private static final TextKey CONSOLE = TextKey.of("jsc.sun_web_console.console", "Sun Java Web Console");
    private static final TextKey SIGNED_IN = TextKey.of("jsc.sun_web_console.signed_in", "root @ %s");

    private SunWebConsole() {
    }

    /** The console's colours. */
    static Colours colours() {
        return PALETTE.get();
    }

    /**
     * Draws the browser and the console's head at {@code x}, {@code y}, {@code w} wide: the address {@code path}
     * on {@code host}, the tool's {@code name}, its {@code tabs} with {@code tab} in front.
     */
    static void head(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y, final int w,
                     final String host, final String path, final String name, final List<String> tabs,
                     final int tab) {
        final Colours c = PALETTE.get();
        int mx = x + 4;
        for (final TextKey menu : List.of(FILE, EDIT, VIEW, GO, BOOKMARKS, TOOLS, HELP)) {
            final String words = GameText.resolve(menu);
            Draw.text(g, font, words, mx, y + 2, skin.text());
            mx += font.width(words) + 9;
        }
        final int barY = y + MENU_H;
        int bx = x + 4;
        for (final TextKey label : List.of(BACK, FORWARD, RELOAD)) {
            final String words = GameText.resolve(label);
            final int bw = font.width(words) + 10;
            skin.button(g, font, bx, barY + 1, bw, BAR_H - 3, words, false, false, false);
            bx += bw + 3;
        }
        skin.field(g, bx + 4, barY + 1, x + w - bx - 8, BAR_H - 3, false);
        Draw.text(g, font, Texts.clip(font, "https://" + host + ":6789/" + path, x + w - bx - 14), bx + 7, barY + 3,
                skin.text());
        final int bannerY = barY + BAR_H;
        g.fill(x + 2, bannerY, x + w - 2, bannerY + BANNER_H, c.banner());
        Texts.small(g, font, GameText.resolve(CONSOLE), x + 7, bannerY + 3, c.bannerInk());
        g.pose().pushPose();
        g.pose().translate(x + 7, bannerY + 12, 0);
        g.pose().scale(1.25F, 1.25F, 1F);
        Draw.text(g, font, name, 0, 0, c.bannerInk());
        g.pose().popPose();
        final String who = GameText.resolve(SIGNED_IN.with(host));
        Texts.small(g, font, who, x + w - 8 - Texts.smallWidth(font, who), bannerY + 4, c.bannerInk());
        diamond(g, x + w - 16, bannerY + 13, c.bannerInk());
        final int tabY = bannerY + BANNER_H;
        g.fill(x + 2, tabY, x + w - 2, tabY + TAB_H, c.strip());
        int tx = x + 6;
        for (int i = 0; i < tabs.size(); i++) {
            final int tw = font.width(tabs.get(i)) + 14;
            if (i == tab) {
                g.fill(tx, tabY + 1, tx + tw, tabY + TAB_H, c.chosenTab());
                Draw.outline(g, tx, tabY + 1, tw, TAB_H, c.edge());
            }
            Draw.text(g, font, tabs.get(i), tx + 7, tabY + 3, skin.text());
            tx += tw + 2;
        }
        g.fill(x + 2, tabY + TAB_H, x + w - 2, tabY + TAB_H + 1, c.edge());
    }

    /** Which of {@code tabs} lies under {@code mouseX} on the tab strip drawn at {@code x}, or -1. */
    static int tabAt(final Font font, final int x, final List<String> tabs, final double mouseX) {
        int tx = x + 6;
        for (int i = 0; i < tabs.size(); i++) {
            final int tw = font.width(tabs.get(i)) + 14;
            if (mouseX >= tx && mouseX < tx + tw) {
                return i;
            }
            tx += tw + 2;
        }
        return -1;
    }

    /** The row of the tab strip, from the head's top. */
    static int tabRowY(final int y) {
        return y + MENU_H + BAR_H + BANNER_H;
    }

    /** A button of the console's own: a filled one for the page's main action, an outlined one for the rest. */
    static void button(final GuiGraphics g, final Font font, final int x, final int y, final String label,
                       final boolean main) {
        final Colours c = PALETTE.get();
        final int w = font.width(label) + 12;
        g.fill(x, y, x + w, y + 12, main ? c.banner() : c.page());
        Draw.outline(g, x, y, w, 12, c.edge());
        Draw.text(g, font, label, x + 6, y + 2, main ? c.bannerInk() : c.banner());
    }

    /** How wide one of the console's buttons with {@code label} stands. */
    static int buttonWidth(final Font font, final String label) {
        return font.width(label) + 12;
    }

    /* Sun's mark, small: a diamond of four diamonds. */
    private static void diamond(final GuiGraphics g, final int cx, final int cy, final int ink) {
        for (final int[] d : new int[][] {{0, -4}, {4, 0}, {0, 4}, {-4, 0}}) {
            g.fill(cx + d[0] - 1, cy + d[1] - 2, cx + d[0] + 2, cy + d[1] + 3, ink);
            g.fill(cx + d[0] - 2, cy + d[1] - 1, cx + d[0] + 3, cy + d[1] + 2, ink);
        }
    }

    /** The console's colours. */
    public record Colours(int banner, int bannerInk, int strip, int chosenTab, int page, int rowAlt, int edge,
                          int good, int warn) {
    }
}

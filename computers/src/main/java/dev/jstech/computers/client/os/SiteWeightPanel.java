/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload.SiteUse;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * A Blazar site's row in the task managers, opened (computers/docs/design/internet.md): what its memory is made of,
 * its program's base, its cached pages and its browsers' sessions, in a bar against its limit and a line each.
 */
@TextHolder
@PaletteHolder
final class SiteWeightPanel {

    static final TextKey ROW = TextKey.of("jsc.task_manager.site.row", "%s (Blazar site)");
    static final TextKey SESSIONS = TextKey.of("jsc.task_manager.site.sessions", "%s of %s");
    static final TextKey MB = TextKey.of("jsc.task_manager.site.mb", "%s MB");
    static final TextKey OF = TextKey.of("jsc.task_manager.site.of", "%s of %s MB");
    static final TextKey BASE = TextKey.of("jsc.task_manager.site.base", "base: the site's program");
    static final TextKey PAGES = TextKey.of("jsc.task_manager.site.pages", "cached pages (%s)");
    static final TextKey SESSION_LINE = TextKey.of("jsc.task_manager.site.session_line", "sessions (%s, %s MB each)");

    /** How tall the panel stands under the list. */
    static final int HEIGHT = 40;
    /* The bar's three parts, as the C6 picture drew them. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "task_manager/site",
            new Colours(0xFF7A5CC8, 0xFF26A0DA, 0xFF2D7C31, 0xFFE6E6E6));
    private static final int BAR_H = 6;
    private static final int LINE_H = 9;

    private SiteWeightPanel() {
    }

    /** Draws what {@code site} weighs from {@code (x, y)}, {@code w} wide, in the window's two inks. */
    static void draw(final GuiGraphics g, final Font font, final int x, final int y, final int w, final SiteUse site,
                     final int ink, final int dim) {
        final Colours c = COLOURS.get();
        final String total = GameText.resolve(OF.with(site.usedMb(), site.limitMb()));
        final int barW = Math.max(10, w - Texts.smallWidth(font, total) - 8);
        g.fill(x, y, x + barW, y + BAR_H, c.trough());
        int at = x;
        final int[] parts = {site.baseMb(), site.pagesMb(), site.sessionsMb()};
        final int[] colours = {c.base(), c.pages(), c.sessions()};
        for (int i = 0; i < parts.length; i++) {
            final int pw = (int) ((long) barW * parts[i] / Math.max(1, site.limitMb()));
            g.fill(at, y, Math.min(x + barW, at + pw), y + BAR_H, colours[i]);
            at += pw;
        }
        Texts.small(g, font, total, x + barW + 6, y, ink);
        final String each = String.format(Locale.ROOT, "%.1f", site.sessionTenths() / 10.0);
        line(g, font, x, y + BAR_H + 3, w, c.base(), GameText.resolve(BASE), site.baseMb(), dim);
        line(g, font, x, y + BAR_H + 3 + LINE_H, w, c.pages(), GameText.resolve(PAGES.with(site.pages())),
                site.pagesMb(), dim);
        line(g, font, x, y + BAR_H + 3 + 2 * LINE_H, w, c.sessions(),
                GameText.resolve(SESSION_LINE.with(site.sessions(), each)), site.sessionsMb(), dim);
    }

    /** What a site's memory column reads: all it holds. */
    static String memory(final SiteUse site) {
        return GameText.resolve(MB.with(site.usedMb()));
    }

    /** What a site's kind column reads: its sessions against what its limit holds. */
    static String sessions(final SiteUse site) {
        return GameText.resolve(SESSIONS.with(site.sessions(), site.capacity()));
    }

    /* The bar's colours, as the palette above names them. */
    private record Colours(int base, int pages, int sessions, int trough) {
    }

    private static void line(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                             final int swatch, final String label, final int mb, final int dim) {
        g.fill(x, y + 1, x + 5, y + 6, swatch);
        Texts.small(g, font, Texts.clip(font, label, w - 60), x + 8, y, dim);
        final String size = GameText.resolve(MB.with(mb));
        Texts.small(g, font, size, x + w - Texts.smallWidth(font, size) - 2, y, dim);
    }
}

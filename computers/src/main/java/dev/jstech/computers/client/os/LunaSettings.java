/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.SettingsOutline;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

/**
 * Frames XP's Control Panel: a pale blue column with where else to go, and beside it the categories to pick from, or
 * every icon there is in its Classic View. Each opens a sheet of tabs in a window of its own.
 */
@PaletteHolder
final class LunaSettings extends SettingsFace {

    /** Whether the icons are shown one by one rather than by category. */
    private boolean classic;

    private static final int SIDE_W = 104;
    private static final int LINKS_H = 12;
    private static final int ROAD_H = 17;
    private static final float TINY = 0.67F;
    private static final ResourceLocation GEAR = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "settings");
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/luna_settings",
            new Colours(0xFF7A9AE8, 0xFF5F78D8, 0xFF8AA4EA, 0xFF6A80DA, 0xFFFFFFFF, 0xFFC4D2F8, 0xFFD8E2FA, 0xFF21409A,
                    0xFF8CA0EA, 0xFFFFFFFF));

    LunaSettings(final SettingsApp window) {
        super(window);
    }

    @Override
    int[] size() {
        return new int[] {404, 268};
    }

    @Override
    boolean hasHome() {
        return true;
    }

    @Override
    boolean opensSheets() {
        return true;
    }

    @Override
    void draw(final PagePen pen, final int x, final int windowY, final int w, final int windowH) {
        final Colours c = PALETTE.get();
        SettingsMenus.draw(pen, this.window.hands(), x, windowY, w, SettingsMenus.xp(this.window, this.classic,
                () -> this.classic = !this.classic));
        this.road(pen, x, windowY + SettingsMenus.HEIGHT, w);
        final int y = windowY + SettingsMenus.HEIGHT + ROAD_H;
        final int h = windowH - SettingsMenus.HEIGHT - ROAD_H;
        pen.graphics().fillGradient(x, y, x + SIDE_W, y + h, c.side(), c.sideFoot());
        int at = this.group(pen, c, x + 8, y + 9, SettingsTexts.CONTROL_PANEL_TITLE, List.of(new Link("view",
                this.classic ? SettingsTexts.CATEGORY_VIEW : SettingsTexts.CLASSIC_VIEW,
                () -> this.classic = !this.classic)));
        this.group(pen, c, x + 8, at, SettingsTexts.SEE_ALSO, List.of(
                new Link("updates", SettingsTexts.FRAMES_UPDATE, () -> this.window.open(
                        this.entry("programs"), 0)),
                new Link("help", SettingsTexts.HELP, () -> DesktopScreen.requestOpen("jsc:help")),
                new Link("other", SettingsTexts.OTHER_OPTIONS, () -> this.window.open(this.entry("upkeep"), 0))));
        final int px = x + SIDE_W;
        final int pw = w - SIDE_W;
        pen.fill(px, y, pw, h, c.page());
        pen.graphics().fillGradient(px, y, x + w, y + 60, c.pageTop(), c.page());
        if (this.classic) {
            this.icons(pen, c, px, y, pw, h);
            return;
        }
        Texts.scaled(pen.graphics(), pen.font(), PagePen.say(SettingsTexts.PICK_CATEGORY), px + 14, y + 12, 1.67F,
                c.words());
        final List<SettingsOutline.Entry> entries = this.entries().stream()
                .filter(one -> !one.id().equals("system")).toList();
        final int cell = (pw - 20) / 2;
        for (int i = 0; i < entries.size(); i++) {
            final SettingsOutline.Entry entry = entries.get(i);
            final int cx = px + 14 + i % 2 * cell;
            final int cy = y + 42 + i / 2 * 44;
            if (cy + 30 > y + h) {
                break;
            }
            if (pen.over(cx - 5, cy - 5, cell - 4, 34)) {
                pen.fill(cx - 5, cy - 5, cell - 4, 34, c.over());
            }
            icon(pen, entry.icon(), cx, cy, 21.33F);
            final String name = PagePen.say(entry.name());
            pen.wrap(name, cx + 28, cy + (pen.smallW(name) > cell - 40 ? 3 : 8), cell - 38, c.words());
            pen.spot("entry." + entry.id(), cx - 5, cy - 5, cell - 4, 34, () -> this.window.open(entry, 0));
        }
    }

    /** The address bar: where one is, as every folder of the system says it. */
    private void road(final PagePen pen, final int x, final int y, final int w) {
        pen.fill(x, y, w, ROAD_H, pen.skin().windowBg());
        pen.fill(x, y, w, 1, pen.line());
        final String label = PagePen.say(SettingsTexts.ADDRESS_LABEL);
        pen.small(label, x + 6, y + 6, pen.dim());
        final int from = x + 12 + pen.smallW(label);
        pen.skin().field(pen.graphics(), from, y + 2, x + w - 6 - from, ROAD_H - 4, false);
        ProgramIcons.draw(pen.graphics(), from + 3, y + 4, 10, 10, GEAR, pen.skin().iconSet());
        pen.small(PagePen.say(SettingsTexts.CONTROL_PANEL_TITLE), from + 17, y + 6, pen.skin().fieldText());
    }

    /** Every icon there is, in rows, their names under them. */
    private void icons(final PagePen pen, final Colours c, final int x, final int y, final int w, final int h) {
        final List<SettingsOutline.Entry> entries = this.entries();
        final int cell = 72;
        final int columns = Math.max(1, (w - 8) / cell);
        for (int i = 0; i < entries.size(); i++) {
            final SettingsOutline.Entry entry = entries.get(i);
            final int cx = x + 6 + i % columns * cell;
            final int cy = y + 10 + i / columns * 56;
            if (cy + 50 > y + h) {
                break;
            }
            if (pen.over(cx, cy - 3, cell - 4, 52)) {
                pen.fill(cx, cy - 3, cell - 4, 52, c.over());
            }
            icon(pen, entry.icon(), cx + (cell - 4 - 21.33F) / 2, cy, 21.33F);
            int line = cy + 25;
            for (final String part : pen.lines(PagePen.say(entry.name()), cell - 8)) {
                pen.smallMid(part, cx + (cell - 4) / 2, line, c.words());
                line += 9;
            }
            pen.spot("entry." + entry.id(), cx, cy - 3, cell - 4, 52, () -> this.window.open(entry, 0));
        }
    }

    /** A box of links down the side; gives where the next goes. */
    private int group(final PagePen pen, final Colours c, final int x, final int y, final TextKey name,
                      final List<Link> links) {
        final int wide = SIDE_W - 16;
        pen.graphics().fillGradient(x, y, x + wide, y + 14, c.head(), c.headFoot());
        pen.strong(pen.cut(PagePen.say(name), wide - 8), x + 5, y + 4, c.link());
        final int tall = 12 + links.size() * LINKS_H;
        pen.fill(x, y + 14, wide, tall, c.box());
        for (int i = 0; i < links.size(); i++) {
            final Link link = links.get(i);
            final int at = y + 20 + i * LINKS_H;
            final String whole = PagePen.say(link.name());
            // A longer one is written smaller rather than cut, as Switch to Classic View is.
            final float size = pen.smallW(whole) <= wide - 10 ? Texts.SMALL : TINY;
            final String words = Texts.clip(pen.font(), whole, Math.round((wide - 10) / size));
            Texts.scaled(pen.graphics(), pen.font(), words, x + 6, at, size, c.link());
            if (pen.over(x + 4, at - 2, wide - 8, LINKS_H)) {
                pen.fill(x + 6, at + 7, Math.round(pen.font().width(words) * size), 1, c.link());
            }
            pen.spot("link." + link.id(), x + 4, at - 2, wide - 8, LINKS_H, link.pressed());
        }
        return y + 14 + tall + 10;
    }

    private SettingsOutline.Entry entry(final String id) {
        return this.window.outline().entries().stream().filter(one -> one.id().equals(id)).findFirst().orElseThrow();
    }

    /** A link down the side. */
    private record Link(String id, TextKey name, Runnable pressed) {
    }

    /**
     * The column's blues from its top to its foot and the page's, the head of a box of links with its shaded end, the
     * box, the links, what is under the pointer, and the words on the page.
     */
    private record Colours(int side, int sideFoot, int pageTop, int page, int head, int headFoot, int box, int link,
                           int over, int words) {
    }
}

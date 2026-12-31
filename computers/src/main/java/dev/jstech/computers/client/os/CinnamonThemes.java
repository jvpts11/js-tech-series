/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.UnixStyle;
import dev.jstech.computers.gui.UnixTheme;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;

/**
 * Cinnamon's Themes: whose style in a field, that style mixed, dark and light as three little desks, the colours it
 * comes in, and under them its four parts, each of which may be another's. A press changes the desk at once.
 */
final class CinnamonThemes {

    private final MachineSettings machine;

    private static final int PAD = 6;
    private static final int GAP = 6;
    private static final int STYLE_H = 20;
    private static final int COLOUR = 9;
    private static final int COLOUR_STEP = 22;
    private static final int PART_H = 72;
    private static final int NAMES_X = 42;
    private static final int NAMES_W = 96;
    private static final List<String> PICTURED = List.of("files", "editor", "settings", "messenger");
    private static final String[] ARROW = {"X.......", "XX......", "XXX.....", "XXXX....", "XXXXX...", "XXXXXX..",
            "XXXXXXX.", "XXXXXXXX", "XXXXXX..", "XX.XXX..", "X...XXX.", "....XXX."};

    CinnamonThemes(final MachineSettings machine) {
        this.machine = machine;
    }

    /** One of a theme's parts: its name, whose it is now, how one is picked, and its picture. */
    private record Part(String id, TextKey name, UnixTheme now, Function<UnixTheme, UnixStyle> picked,
                        IPartPicture picture) {
    }

    /** Draws a part in the middle of its card. */
    @FunctionalInterface
    private interface IPartPicture {

        void draw(PagePen pen, int middle, int y);
    }

    /**
     * Fills the page.
     *
     * @param themes the themes this desktop may wear, its system's own first
     * @param names  what each is called
     */
    void draw(final SettingsPage page, final DesktopState desktop, final UnixInk ink, final List<UnixTheme> themes,
              final List<String> names) {
        final PagePen pen = page.pen();
        final UnixStyle style = this.machine.unixStyle();
        final float times = Math.min(1.0F, (page.wide() - 2 * PAD - 2 * GAP) / 3.0F / DeskThumb.W);
        final int thumbW = Math.round(DeskThumb.W * times);
        final int thumbH = Math.round(DeskThumb.H * times);
        final int tall = PAD + STYLE_H + thumbH + 14 + COLOUR + PAD;
        final int x = page.left();
        final int y = page.take(tall + 8);
        pen.card(x, y, page.wide(), tall);
        pen.small(PagePen.say(SettingsTexts.STYLE), x + PAD + 2, y + PAD + 4, pen.ink());
        page.dropField("theme", x + NAMES_X, y + PAD, NAMES_W, names.get(themes.indexOf(style.theme())), names,
                themes.indexOf(style.theme()), to -> this.machine.setUnixStyle(style.withTheme(themes.get(to))));
        this.tones(page, desktop, style, y + PAD + STYLE_H, thumbW, thumbH, times);
        this.colours(page, ink, style, y + PAD + STYLE_H + thumbH + 14);
        page.head(PagePen.say(SettingsTexts.PART_AT_A_TIME));
        this.parts(page, desktop, themes, names, style);
        final int foot = page.take(PagePen.BUTTON_H + 4);
        final String back = PagePen.say(SettingsTexts.AS_IT_CAME);
        final int wide = pen.smallW(back) + 18;
        pen.small(pen.cut(PagePen.say(SettingsTexts.CHANGES_AT_ONCE), page.wide() - wide - 8), x + 2, foot + 4,
                pen.dim());
        pen.button("theme.reset", x + page.wide() - wide, foot, wide, back, false,
                () -> this.machine.setUnixStyle(UnixStyle.DEFAULT));
    }

    private void tones(final SettingsPage page, final DesktopState desktop, final UnixStyle style, final int y,
                       final int w, final int h, final float times) {
        final PagePen pen = page.pen();
        final List<UnixStyle.Tone> tones = List.of(UnixStyle.Tone.THEME, UnixStyle.Tone.DARK, UnixStyle.Tone.LIGHT);
        final List<TextKey> names = List.of(SettingsTexts.MIXED, SettingsTexts.DARK, SettingsTexts.LIGHT);
        for (int i = 0; i < tones.size(); i++) {
            final UnixStyle.Tone tone = tones.get(i);
            final int x = page.left() + PAD + i * (w + GAP);
            final boolean on = tone == style.tone();
            if (on) {
                pen.fill(x - 2, y - 2, w + 4, h + 4, pen.accent());
            }
            DeskThumb.draw(pen, x, y, times, desktop, style.withTone(tone));
            final String name = PagePen.say(names.get(i));
            if (on) {
                pen.strong(name, x + (w - pen.strongW(name)) / 2, y + h + 4, pen.ink());
            } else {
                pen.smallMid(name, x + w / 2, y + h + 4, pen.ink());
            }
            pen.spot("tone." + i, x, y, w, h + 12, () -> this.machine.setUnixStyle(style.withTone(tone)));
        }
    }

    private void colours(final SettingsPage page, final UnixInk ink, final UnixStyle style, final int y) {
        final PagePen pen = page.pen();
        final List<Integer> all = SettingsContents.accentsOf(ink, style);
        final int chosen = style.accent() == UnixStyle.NO_ACCENT ? 0 : all.indexOf(style.accent());
        pen.small(PagePen.say(SettingsTexts.COLOUR), page.left() + PAD + 2, y + 2, pen.ink());
        final int step = Math.min(COLOUR_STEP, (page.wide() - NAMES_X - PAD) / all.size());
        for (int i = 0; i < all.size(); i++) {
            final int nth = i;
            final int x = page.left() + NAMES_X + i * step;
            pen.fill(x, y, COLOUR, COLOUR, 0xFF << 24 | all.get(i));
            if (i == chosen) {
                pen.outline(x - 2, y - 2, COLOUR + 4, COLOUR + 4, pen.ink());
            }
            pen.spot("accent." + i, x - 1, y - 1, COLOUR + 2, COLOUR + 2, () -> this.machine.setUnixStyle(
                    style.withAccent(nth == 0 ? UnixStyle.NO_ACCENT : all.get(nth))));
        }
    }

    /** The four parts side by side; a press on one drops whose it may be. */
    private void parts(final SettingsPage page, final DesktopState desktop, final List<UnixTheme> themes,
                       final List<String> names, final UnixStyle style) {
        final UnixInk.Colours worn = desktop.prefs().inkFor(style).colours();
        final List<Part> parts = List.of(
                new Part("windows", SettingsTexts.PART_WINDOWS, style.theme(), style::withTheme,
                        (pen, middle, y) -> window(pen, worn, middle, y)),
                new Part("icons", SettingsTexts.ICONS_TOLD, style.icons(), style::withIcons, CinnamonThemes::icons),
                new Part("panel", SettingsTexts.PART_PANEL, style.panel(), style::withPanel,
                        (pen, middle, y) -> panel(pen, worn, middle, y)),
                new Part("pointer", SettingsTexts.POINTER_TOLD, style.pointer(), style::withPointer,
                        (pen, middle, y) -> {
                            pen.glyph(ARROW, middle - 12, y + 8, 0xFF << 24);
                            pen.glyph(ARROW, middle + 4, y + 8, pen.line());
                        }));
        final PagePen pen = page.pen();
        final int wide = (page.wide() - 3 * GAP) / parts.size();
        final int y = page.take(PART_H + 8);
        for (int i = 0; i < parts.size(); i++) {
            final Part part = parts.get(i);
            final int x = page.left() + i * (wide + GAP);
            final int middle = x + wide / 2;
            pen.card(x, y, wide, PART_H);
            part.picture().draw(pen, middle, y);
            pen.smallMid(pen.cut(PagePen.say(part.name()), wide - 6), middle, y + PART_H - 25, pen.ink());
            final boolean whole = part.id().equals("windows");
            final List<String> listed = new ArrayList<>(names);
            if (!whole) {
                listed.set(0, PagePen.say(SettingsTexts.WITH_THE_THEME));
            }
            final int now = Math.max(0, themes.indexOf(part.now()));
            pen.smallMid(pen.cut(listed.get(now), wide - 6), middle, y + PART_H - 13, pen.dim());
            final int[] from = pen.inWindow(x, y + PART_H);
            pen.spot("part." + part.id(), x, y, wide, PART_H, () -> page.drop(listed, now,
                    to -> this.machine.setUnixStyle(part.picked().apply(themes.get(to))), from));
        }
    }

    private static void window(final PagePen pen, final UnixInk.Colours c, final int middle, final int y) {
        final int x = middle - 27;
        pen.fill(x, y + 7, 54, 34, solid(c.solid()));
        pen.fill(x, y + 7, 54, 7, solid(c.head()));
        pen.fill(x + 48, y + 9, 3, 3, solid(c.accent()));
        pen.fill(x + 5, y + 19, 26, 6, solid(c.accent()));
        pen.fill(x + 5, y + 30, 36, 2, PagePen.mix(solid(c.solid()), solid(c.ink()), 0.3));
        pen.outline(x, y + 7, 54, 34, pen.line());
    }

    private static void icons(final PagePen pen, final int middle, final int y) {
        for (int i = 0; i < PICTURED.size(); i++) {
            ProgramIcons.draw(pen.graphics(), middle - 40 + i * 21, y + 15, 16, 16,
                    ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, PICTURED.get(i)), pen.skin().iconSet());
        }
    }

    private static void panel(final PagePen pen, final UnixInk.Colours c, final int middle, final int y) {
        final int bar = solid(c.bar());
        final int quiet = PagePen.mix(solid(c.barInk()), bar, 0.5);
        pen.fill(middle - 37, y + 6, 42, 22, bar);
        pen.fill(middle - 33, y + 10, 12, 4, solid(c.accent()));
        pen.fill(middle - 18, y + 10, 16, 2, quiet);
        pen.fill(middle - 18, y + 16, 12, 2, quiet);
        pen.fill(middle - 37, y + 30, 74, 10, bar);
        pen.fill(middle - 35, y + 32, 6, 6, solid(c.accent()));
    }

    private static int solid(final int colour) {
        return 0xFF << 24 | colour;
    }
}

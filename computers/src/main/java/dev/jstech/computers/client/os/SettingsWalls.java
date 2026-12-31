/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.SettingsOutline;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * Where the oldest systems pick what hangs on the desktop: a little monitor with the desk as it will be, and lists of
 * names to pick from, Frames' patterns and wallpapers side by side, Quince OS 9's patterns beside the picture.
 */
final class SettingsWalls {

    private static final int SCREEN_W = 102;
    private static final int SCREEN_H = 68;
    private static final int ROW_H = 11;

    private SettingsWalls() {
    }

    static void draw(final PagePen pen, final SettingsWindow window, final int x, final int y, final int w,
                     final int h) {
        final MachineSettings machine = window.machine();
        final DesktopState desktop = DesktopScreen.current();
        if (desktop == null) {
            return;
        }
        final boolean quince = window.outline() == SettingsOutline.QUINCE_9;
        final List<String> patterns = new ArrayList<>();
        patterns.add("");
        for (final WallpaperPattern pattern : WallpaperPattern.of(quince)) {
            patterns.add(pattern.id());
        }
        final List<String> pictures = new ArrayList<>();
        pictures.add("");
        WallpaperShelf.offered(desktop.panelStyle(), machine.wallpaper()).forEach(one -> pictures.add(one.id()));
        final IntConsumer pattern = at -> machine.set(MachineSettings.WALLPAPER, patterns.get(at));
        final IntConsumer picture = at -> machine.set(MachineSettings.WALLPAPER, pictures.get(at));
        final int chosenPattern = Math.max(0, patterns.indexOf(machine.wallpaper()));
        final int chosenPicture = Math.max(0, pictures.indexOf(machine.wallpaper()));
        if (quince) {
            final int half = (w - 10) / 2;
            pen.small(PagePen.say(SettingsTexts.BACKGROUND_PICTURE), x, y, pen.ink());
            pen.outline(x, y + 11, half, half * 2 / 3, pen.line());
            SettingsBackground.swatch(pen, desktop, machine.wallpaper(), x + 1, y + 12, half - 2, half * 2 / 3 - 2);
            final int top = y + half * 2 / 3 + 17;
            final int foot = y + h - PagePen.BUTTON_H;
            list(pen, window, "pictures", PagePen.say(SettingsTexts.PICTURES), pictures, chosenPicture, x, top, half,
                    foot - 5 - top, picture);
            list(pen, window, "patterns", PagePen.say(SettingsTexts.PATTERNS), patterns, chosenPattern, x + half + 10,
                    y, half, foot - 5 - y, pattern);
            final int wide = pen.button("wallpaper.add", x, foot, 0, PagePen.say(SettingsTexts.PLACE_PICTURE), false,
                    window::choosePicture);
            pen.button("wallpaper.none", x + wide + 6, foot, 0, PagePen.say(SettingsTexts.REMOVE_PICTURE), false,
                    () -> machine.set(MachineSettings.WALLPAPER, ""));
            return;
        }
        final int middle = x + w / 2;
        monitor(pen, desktop, machine.wallpaper(), middle, y);
        final int top = y + 98;
        final int half = (w - 8) / 2;
        final int foot = y + h - PagePen.BUTTON_H;
        list(pen, window, "patterns", PagePen.say(SettingsTexts.PATTERN), patterns, chosenPattern, x, top, half,
                foot - 5 - top, pattern);
        list(pen, window, "pictures", PagePen.say(SettingsTexts.WALLPAPER), pictures, chosenPicture, x + half + 8, top,
                half, foot - 5 - top, picture);
        final int wide = Math.max(60, pen.smallW(PagePen.say(SettingsTexts.BROWSE)) + 14);
        pen.button("wallpaper.add", x + w - wide, foot, wide, PagePen.say(SettingsTexts.BROWSE), false,
                window::choosePicture);
    }

    /** A monitor on its stand, the desk on its screen. */
    private static void monitor(final PagePen pen, final DesktopState desktop, final String choice, final int middle,
                                final int y) {
        final OsSkin skin = pen.skin();
        final int left = middle - SCREEN_W / 2;
        skin.panel(pen.graphics(), left - 7, y, SCREEN_W + 14, SCREEN_H + 14);
        skin.field(pen.graphics(), left - 1, y + 5, SCREEN_W + 2, SCREEN_H + 2, false);
        SettingsBackground.swatch(pen, desktop, choice, left, y + 6, SCREEN_W, SCREEN_H);
        pen.fill(left, y + SCREEN_H, SCREEN_W, 6, pen.soft());
        pen.fill(left + 5, y + 10, 4, 4, pen.page());
        pen.fill(left + 5, y + 18, 4, 4, pen.page());
        pen.fill(left + SCREEN_W - 6, y + SCREEN_H + 9, 4, 2, pen.skin().accent());
        skin.panel(pen.graphics(), middle - 24, y + SCREEN_H + 13, 48, 6);
        skin.panel(pen.graphics(), middle - 36, y + SCREEN_H + 18, 72, 5);
    }

    /** Names in a well that scrolls, the chosen one lit. */
    private static void list(final PagePen pen, final SettingsWindow window, final String id, final String head,
                             final List<String> walls, final int chosen, final int x, final int y, final int w,
                             final int h, final IntConsumer picked) {
        pen.small(head, x + 2, y, pen.ink());
        final int top = y + 10;
        final int tall = h - 10;
        pen.skin().field(pen.graphics(), x, top, w, tall, false);
        final int scrolled = window.hands().scrolled(id);
        window.cut(pen, x + 1, top + 1, w - 2, tall - 2);
        for (int i = 0; i < walls.size(); i++) {
            final int nth = i;
            final int at = top + 2 + i * ROW_H - scrolled;
            if (i == chosen) {
                pen.fill(x + 1, at, w - 2, ROW_H, pen.skin().listSelect());
            }
            pen.small(pen.cut(walls.get(i).isEmpty() ? PagePen.say(SettingsTexts.NO_WALL)
                    : WallpaperNames.of(walls.get(i)), w - 14), x + 5, at + 2,
                    i == chosen ? pen.skin().listRowText(true) : pen.skin().fieldText());
            pen.spot(id + "." + i, x + 1, at, w - 6, ROW_H, () -> picked.accept(nth));
        }
        window.uncut(pen);
        window.scrolls(pen, id, x + 1, top + 1, w - 2, tall - 2, walls.size() * ROW_H + 2);
    }
}

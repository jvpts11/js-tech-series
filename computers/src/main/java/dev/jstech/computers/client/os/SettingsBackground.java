/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.DroidixStyle;
import dev.jstech.computers.gui.SettingsOutline;
import dev.jstech.computers.os.PanelStyle;
import java.util.ArrayList;
import java.util.List;

/**
 * The page the wallpaper is picked on: the desktop's own first, then every other there is, and the way to a picture
 * the player drew. GNOME shows a row of them and Droidix its own two, each with the rest a press away.
 */
final class SettingsBackground {

    private final MachineSettings machine;
    private final SettingsOutline outline;
    /** Opens the system's file window on the player's drawings. */
    private final Runnable choose;
    /** Whether every wallpaper is shown where the page comes with a few. */
    private boolean all;

    private static final int THUMB_W = 48;
    private static final int THUMB_H = 32;
    private static final int MOST_W = 74;
    private static final int ROW = 6;
    private static final int LARGE_W = 94;
    private static final int LARGE_H = 57;
    private static final int LARGE_GAP = 4;
    private static final String[] MORE = {"..X..", "..X..", "XXXXX", "..X..", "..X.."};

    SettingsBackground(final MachineSettings machine, final SettingsOutline outline, final Runnable choose) {
        this.machine = machine;
        this.outline = outline;
        this.choose = choose;
    }

    void draw(final SettingsPage page) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null && this.outline == SettingsOutline.DROIDIX && !this.all) {
            this.droidix(page, desktop);
            return;
        }
        final List<String> ids = new ArrayList<>();
        ids.add("");
        final PanelStyle style = desktop == null ? PanelStyle.PLAYER : desktop.panelStyle();
        for (final IWallpaper offered : WallpaperShelf.offered(style, this.machine.wallpaper())) {
            ids.add(offered.id());
        }
        final boolean few = this.outline == SettingsOutline.GNOME && !this.all && ids.size() > ROW;
        final int columns = few ? ROW : Math.max(3, Math.min(ROW, page.wide() / (THUMB_W + 5)));
        final int w = Math.min(MOST_W, (page.wide() + 5) / columns - 6);
        final int shown = few ? ROW : ids.size();
        page.pictures("wallpaper", shown, w, w * THUMB_H / THUMB_W, List.of(), ids.indexOf(this.machine.wallpaper()),
                (at, x, y, ww, hh) -> swatch(page.pen(), desktop, ids.get(at), x, y, ww, hh),
                to -> this.machine.set(MachineSettings.WALLPAPER, ids.get(to)));
        final List<SettingsPage.Key> keys = new ArrayList<>();
        keys.add(new SettingsPage.Key("wallpaper.add", PagePen.say(SettingsTexts.ADD_PICTURE), this.choose));
        if (few) {
            keys.add(new SettingsPage.Key("wallpaper.all", PagePen.say(SettingsTexts.ALL_WALLPAPERS),
                    () -> this.all = true));
        }
        page.buttons(keys);
        page.note(PagePen.say(SettingsTexts.OWN_PICTURES));
    }

    /** Droidix's own two, one for the dark and one for the light, and the player's drawings beside them. */
    private void droidix(final SettingsPage page, final DesktopState desktop) {
        final PagePen pen = page.pen();
        final int wide = Math.min(LARGE_W, (page.wide() - 2 * LARGE_GAP) / 3);
        final int tall = wide * LARGE_H / LARGE_W;
        final int y = page.take(tall + 16);
        final IWallpaper own = WallpaperPainter.of(desktop, "");
        final boolean hangs = this.machine.wallpaper().isEmpty();
        for (int i = 0; i < 2; i++) {
            final boolean dark = i == 0;
            final int x = page.left() + i * (wide + LARGE_GAP);
            if (hangs && desktop.prefs().droidixDark() == dark) {
                pen.fill(x - 1, y - 1, wide + 2, tall + 2, pen.accent());
            }
            pen.graphics().blit(own.picture(dark), x, y, wide, tall, 0.0F, 0.0F, IWallpaper.PICTURE_W,
                    IWallpaper.PICTURE_H, IWallpaper.PICTURE_W, IWallpaper.PICTURE_H);
            pen.smallMid(PagePen.say(dark ? SettingsTexts.FIRST_LIGHT : SettingsTexts.MIDDAY), x + wide / 2,
                    y + tall + 4, pen.ink());
            pen.spot("wallpaper." + i, x, y, wide, tall, () -> {
                this.machine.set(MachineSettings.WALLPAPER, "");
                desktop.prefs().keepDroidixStyle(desktop.prefs().droidixStyle().withTheme(
                        dark ? DroidixStyle.Theme.DARK : DroidixStyle.Theme.LIGHT));
            });
        }
        final int x = page.left() + 2 * (wide + LARGE_GAP);
        pen.card(x, y, wide, tall);
        pen.glyph(MORE, x + wide / 2 - 2, y + tall / 2 - 10, pen.accent());
        pen.smallMid(PagePen.say(SettingsTexts.YOUR_PICTURES), x + wide / 2, y + tall / 2 + 2, pen.ink());
        pen.spot("wallpaper.add", x, y, wide, tall, this.choose);
        page.buttons(List.of(new SettingsPage.Key("wallpaper.all", PagePen.say(SettingsTexts.ALL_WALLPAPERS),
                () -> this.all = true)));
    }

    /**
     * A wallpaper as a machine that keeps {@code choice} hangs it, small: the desktop's own for none, a drawing of the
     * player's once the machine told it.
     */
    static void swatch(final PagePen pen, final DesktopState desktop, final String choice, final int x, final int y,
                       final int w, final int h) {
        if (desktop != null && !PixWallpaper.pathOf(choice).isEmpty()) {
            PixWallpaper.want(desktop.host(), choice);
            pen.graphics().pose().pushPose();
            pen.graphics().pose().translate(x, y, 0);
            final boolean drawn = PixWallpaper.paint(pen.graphics(), desktop.host(), choice, w, h);
            pen.graphics().pose().popPose();
            if (drawn) {
                return;
            }
        }
        if (desktop != null && WallpaperShelf.byId(choice) == null) {
            WallpaperPainter.of(desktop, "").swatch(pen.graphics(), x, y, w, h);
        } else {
            WallpaperShelf.swatch(pen.graphics(), x, y, w, h, choice);
        }
    }
}

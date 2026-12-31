/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.TaskbarGroups;
import dev.jstech.core.client.gui.component.TypedText;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import org.jetbrains.annotations.Nullable;

/**
 * What one of GNOME, KDE Plasma and Cinnamon has of its own on the glass: the panel that is always there, the menu that
 * opens from it, and how much of the screen it keeps from the windows. {@link UnixShell} holds what the three share.
 */
abstract class UnixFace {

    protected final DesktopState desktop;
    protected final UnixShell shell;

    protected static final int SIGN_STEP = 13;

    protected UnixFace(final DesktopState desktop, final UnixShell shell) {
        this.desktop = desktop;
        this.shell = shell;
    }

    /** What it keeps from the windows along the top, down the left side and along the foot. */
    abstract int top();

    int left() {
        return 0;
    }

    abstract int band();

    /** What stands on the wallpaper, under the windows. */
    void desk(final UnixPen pen, final int sw, final int sh) {
    }

    /** The panel and whatever else is always on the glass. */
    abstract void bar(UnixPen pen, int sw, int sh);

    /** The menu, where {@link #menuAt} says. */
    abstract void menu(UnixPen pen, int sw, int sh);

    /** Where the menu stands: its left, its top, its width and its height. */
    abstract int[] menuAt(int sw, int sh);

    /** Where each of {@code entries} has its button on the panel; none has one where the panel lists no programs. */
    TaskStrip strip(final List<TaskbarGroups.Entry> entries, final int sw) {
        return new TaskStrip(entries, new int[entries.size()], new int[entries.size()], 0, 0, sw);
    }

    /** Where the program of {@code key} is shown, for a window on its way there; null leaves it to the strip. */
    @Nullable
    int[] placeOf(final String key) {
        return null;
    }

    /** The menu was opened: whatever was chosen in it last time is forgotten. */
    void opened() {
    }

    /** How many rows the menu's list has, and how many of them it shows. */
    abstract int[] rows();

    /** What the menu lists now, in its order: what Enter starts the first of. */
    abstract List<Launcher> listed();

    /** A field to type a search into, its sign first, with what was typed or {@code hint}. */
    protected void search(final UnixPen pen, final float x, final float y, final float w, final float h,
                          final int ground, final int edge, final int ink, final int dim, final String hint) {
        pen.rect(x, y, w, h, ground);
        if (edge != 0) {
            pen.frame(x, y, w, h, edge, ShellPen.THIN);
        }
        final float mid = y + h / 2;
        pen.glyph(UnixMarks.FIND, x + 5, mid - 3.5F, dim);
        final TypedText typed = this.desktop.start().search();
        if (typed.isEmpty()) {
            pen.text(hint, x + 17, mid - 3, dim, ShellPen.SMALL);
        } else {
            typed.draw(pen.graphics(), pen.font(), x + 17, mid - 3, w - 24, ShellPen.SMALL, ink, TypedText.blinks());
        }
    }

    /** The face of whoever is at the machine, {@code side} across. */
    protected static void who(final UnixPen pen, final int x, final int y, final int side) {
        final Minecraft game = Minecraft.getInstance();
        if (game.player != null) {
            PlayerFaceRenderer.draw(pen.graphics(), game.player.getSkin(), x, y, side);
        }
    }

    protected static String player() {
        return Minecraft.getInstance().getUser().getName();
    }

    /** The thumb of a list that is longer than what it shows, in a strip two wide. */
    protected void thumb(final UnixPen pen, final float x, final float y, final float h) {
        final int[] rows = this.rows();
        if (rows[1] >= rows[0]) {
            return;
        }
        final float tall = Math.max(8, h * rows[1] / rows[0]);
        final float at = y + (h - tall) * this.desktop.start().firstRow(rows[0], rows[1]) / (rows[0] - rows[1]);
        pen.rect(x, at, 2, tall, pen.colours().line());
        this.desktop.start().gripped(pen.graphics(), x, y, h, at, tall, rows[0], rows[1]);
    }

    /**
     * The signs of the panel's end, right to left from {@code right}: the programs' own pictures and the battery of
     * the machine's UPS, where there are any, stand before them.
     */
    protected int before(final UnixPen pen, final int right, final int panelY, final int ink) {
        return this.desktop.tray().drawGuests(pen.graphics(), right, panelY, ink);
    }

    protected static String[] network(final DesktopState desktop) {
        return desktop.wifiSignal() >= 0 ? DroidixMarks.WIFI : DroidixMarks.CABLE;
    }

    protected static String[] sound(final DesktopState desktop) {
        return desktop.soundMuted() ? DroidixMarks.MUTED : DroidixMarks.SPEAK;
    }

    /** One program's button on a panel pressed: what each button of the mouse does is the taskbar's to say. */
    protected void press(final TaskbarGroups.Entry entry, final int x, final int panelY) {
        this.desktop.taskbar().click(entry, x, this.shell.button(), panelY);
    }
}

/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Grounds;
import dev.jstech.core.client.gui.component.IMenuLook;
import dev.jstech.core.client.gui.component.IMenuPicture;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Frames 12's menus, one of Autopilot's panes with a picture before each thing it does and, on what Autopilot can be
 * asked about, the asking first of all behind its plane. A menu with no pictures is a pane with shorter rows.
 */
final class AutopilotMenu implements IMenuLook {

    private final boolean dark;

    private static final float PLANE_TALL = 9;
    static final AutopilotMenu DAY = new AutopilotMenu(false);
    static final AutopilotMenu NIGHT = new AutopilotMenu(true);
    /** What stands before the entry that asks Autopilot: its plane. */
    static final IMenuPicture ASK = (g, x, y, side) -> new AutopilotPen(g, null, false, null, 0, 0)
            .plane(x, y + (side - PLANE_TALL) / 2);

    private static final int INSET = 6;
    private static final int PICTURED = 16;
    private static final int PLAIN = 13;
    private static final int LINE = 5;
    private static final float ICON = 12;
    private static final float WORDS_X = 24;
    private static final float PLAIN_X = 9;
    private static final float TICK_ROOM = 10;
    private static final float KEYS_GAP = 14;
    private static final float RIGHT = 9;
    private static final float WORDS_TALL = 6.4F;

    private AutopilotMenu(final boolean dark) {
        this.dark = dark;
    }

    @Override
    public int inset() {
        return INSET;
    }

    @Override
    public int rowHeight(final ContextMenu.Item item, final boolean pictured) {
        return item.isSeparator() ? LINE : pictured ? PICTURED : PLAIN;
    }

    @Override
    public int width(final Font font, final List<ContextMenu.Item> items, final int least) {
        final AutopilotPen pen = new AutopilotPen(null, font, this.dark, null, 0, 0);
        final boolean ticks = items.stream().anyMatch(ContextMenu.Item::takesTick);
        final boolean pictured = !ticks && items.stream().anyMatch(item -> item.picture() != null);
        float widest = least;
        for (final ContextMenu.Item item : items) {
            if (!item.isSeparator()) {
                final float keys = item.keys().isEmpty() ? 0 : KEYS_GAP + pen.wide(item.keys(), ShellPen.SMALL);
                widest = Math.max(widest, words(new Room(pictured, ticks)) + pen.wide(item.words(), ShellPen.SMALL)
                        + keys + (item.hasChildren() ? RIGHT : 0) + RIGHT);
            }
        }
        return (int) Math.ceil(widest);
    }

    @Override
    public void ground(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h) {
        final AutopilotPen pen = this.pen(g, font);
        pen.pane(x, y, w, h);
        Grounds.declare(g, x, y, x + w, y + h, pen.colours().pane());
    }

    @Override
    public void row(final GuiGraphics g, final Font font, final ContextMenu.Item item, final int x, final int y,
                    final int w, final int h, final boolean lit, final Room room) {
        final AutopilotPen pen = this.pen(g, font);
        if (item.isSeparator()) {
            pen.rule(x + INSET, y + 2, w - 2 * INSET);
            return;
        }
        if (lit) {
            pen.picked(x + 3, y, w - 6, h - 1);
        }
        final boolean asks = item.picture() == ASK;
        final int ink = !item.enabled() ? pen.dim() : asks ? pen.link() : pen.ink();
        final float mid = y + (h - 1) / 2.0F;
        if (room.pictures() && item.picture() != null) {
            final ResourceLocation program = MenuPictures.programOf(item.picture());
            if (program != null) {
                pen.icon(program, OsSkin.FRAMES_12.iconSet(), x + 7, mid - ICON / 2, ICON);
            } else {
                item.picture().draw(g, x + 8, mid - ICON / 2, ICON);
            }
        }
        final float at = words(room);
        if (item.isTicked()) {
            pen.glyphMid(DroidixMarks.TICK, x + at - TICK_ROOM / 2 - 1, mid, pen.link());
        }
        pen.text(item.words(), x + at, mid - WORDS_TALL / 2, ink, ShellPen.SMALL);
        if (!item.keys().isEmpty()) {
            pen.textTo(item.keys(), x + w - RIGHT, mid - WORDS_TALL / 2, pen.dim(), ShellPen.SMALL);
        }
        if (item.hasChildren()) {
            pen.glyphMid(UnixMarks.RIGHT, x + w - 8, mid, pen.dim());
        }
    }

    /* Where the words of its entries begin, past the pictures and the ticks there are. */
    private static float words(final Room room) {
        return (room.pictures() ? WORDS_X : PLAIN_X) + (room.ticks() ? TICK_ROOM : 0);
    }

    private AutopilotPen pen(final GuiGraphics g, final Font font) {
        return new AutopilotPen(g, font, this.dark, null, 0, 0);
    }
}

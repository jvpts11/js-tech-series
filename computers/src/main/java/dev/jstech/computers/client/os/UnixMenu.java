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
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * The menus of GNOME, KDE Plasma and Cinnamon from the Standard on, in each one's hand: GNOME's roomy, its rows gone
 * grey under the pointer; Plasma's closer together, the row in hand framed in the colour of what is marked; Cinnamon's
 * filled with that colour from edge to edge.
 */
final class UnixMenu implements IMenuLook {

    private final UnixInk ink;
    private final String icons;

    private static final int LEAST = 96;
    private static final int LINE = 5;
    private static final float ICON = 11;
    private static final float ICON_ROOM = 15;
    private static final float TICK_ROOM = 10;
    private static final float KEYS_GAP = 14;
    private static final float ARROW_ROOM = 8;
    private static final float WORDS_TALL = 6.4F;

    /**
     * @param ink   what the desktop is drawn in
     * @param icons whose icons its programs have
     */
    UnixMenu(final UnixInk ink, final String icons) {
        this.ink = ink;
        this.icons = icons;
    }

    @Override
    public boolean pictured(final List<ContextMenu.Item> items) {
        return items.stream().noneMatch(ContextMenu.Item::takesTick)
                && items.stream().anyMatch(item -> MenuPictures.programOf(item.picture()) != null);
    }

    @Override
    public int inset() {
        return this.gnome() ? 4 : 3;
    }

    @Override
    public int rowHeight(final ContextMenu.Item item, final boolean pictured) {
        return item.isSeparator() ? LINE : this.gnome() ? 15 : 13;
    }

    @Override
    public int width(final Font font, final List<ContextMenu.Item> items, final int least) {
        final ShellPen pen = new ShellPen(null, font, null, -1, -1);
        final Room room = new Room(this.pictured(items), items.stream().anyMatch(ContextMenu.Item::takesTick));
        float widest = Math.max(least, LEAST);
        for (final ContextMenu.Item item : items) {
            if (!item.isSeparator()) {
                final float keys = item.keys().isEmpty() ? 0 : KEYS_GAP + pen.wide(item.keys(), ShellPen.SMALL);
                widest = Math.max(widest, this.wordsAt(room) + pen.wide(item.words(), ShellPen.SMALL) + keys
                        + (item.hasChildren() ? ARROW_ROOM : 0) + this.pad());
            }
        }
        return (int) Math.ceil(widest);
    }

    @Override
    public void ground(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h) {
        final ShellPen pen = new ShellPen(g, font, null, -1, -1);
        final UnixInk.Colours c = this.ink.colours();
        pen.rect(x, y, w, h, c.solid());
        pen.frame(x, y, w, h, c.line(), ShellPen.THIN);
        Grounds.declare(g, x, y, x + w, y + h, c.solid());
    }

    @Override
    public void row(final GuiGraphics g, final Font font, final ContextMenu.Item item, final int x, final int y,
                    final int w, final int h, final boolean lit, final Room room) {
        final ShellPen pen = new ShellPen(g, font, null, -1, -1);
        final UnixInk.Colours c = this.ink.colours();
        if (item.isSeparator()) {
            pen.rect(x + 5, y + LINE / 2F, w - 10, ShellPen.THIN, c.line());
            return;
        }
        int words = item.enabled() ? c.ink() : c.dim();
        int quiet = c.dim();
        if (lit) {
            switch (this.ink.desk()) {
                case GNOME -> pen.rect(x + 4, y, w - 8, h, this.under(c));
                case PLASMA -> {
                    pen.rect(x + 3, y, w - 6, h, c.picked());
                    pen.frame(x + 3, y, w - 6, h, c.accent(), ShellPen.THIN);
                }
                case CINNAMON -> {
                    pen.rect(x + 1, y, w - 2, h, c.chosen());
                    words = c.onChosen();
                    quiet = c.onChosen();
                }
            }
        }
        final float mid = y + h / 2.0F;
        final ResourceLocation program = MenuPictures.programOf(item.picture());
        if (room.pictures() && program != null) {
            pen.icon(program, this.icons, x + this.pad() - 1, mid - ICON / 2, ICON);
        }
        final float at = this.wordsAt(room);
        if (item.isTicked()) {
            pen.glyphMid(DroidixMarks.TICK, x + at - TICK_ROOM / 2 - 1, mid, words);
        }
        pen.text(item.words(), x + at, mid - WORDS_TALL / 2, words, ShellPen.SMALL);
        final float right = x + w - this.pad() - (item.hasChildren() ? ARROW_ROOM : 0);
        if (!item.keys().isEmpty()) {
            pen.textTo(item.keys(), right, mid - WORDS_TALL / 2, quiet, ShellPen.SMALL);
        }
        if (item.hasChildren()) {
            pen.glyphMid(UnixMarks.RIGHT, x + w - this.pad(), mid, quiet);
        }
    }

    /* GNOME's row under the pointer: its words' own colour, a breath of it over the ground. */
    private int under(final UnixInk.Colours c) {
        return PagePen.mix(c.solid(), c.ink(), 0.1);
    }

    private boolean gnome() {
        return this.ink.desk() == UnixInk.Desk.GNOME;
    }

    private float pad() {
        return this.gnome() ? 12 : 9;
    }

    private float wordsAt(final Room room) {
        return this.pad() + (room.pictures() ? ICON_ROOM : 0) + (room.ticks() ? TICK_ROOM : 0);
    }
}

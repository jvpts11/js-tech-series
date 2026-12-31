/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Grounds;
import dev.jstech.core.client.gui.component.IMenuLook;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Frames 11's menus: a wide pale pane with roomy rows, at whose head stand beside one another, each behind a small
 * drawing in line, the things done most to a file (cutting, copying, pasting, renaming and deleting). Two of them have
 * room for their words; more are their drawings alone. A menu of programs shows their icons.
 */
@PaletteHolder
final class ElevenMenu implements IMenuLook {

    private final boolean dark;

    static final ElevenMenu DAY = new ElevenMenu(false);
    static final ElevenMenu NIGHT = new ElevenMenu(true);

    private static final int INSET = 3;
    private static final int ROW = 15;
    private static final int HEAD_ROW = 17;
    private static final int LINE = 4;
    private static final int LEAST = 118;
    private static final int WORDED = 2;
    private static final float WORDS_X = 11;
    private static final float ICON = 11;
    private static final float ICONED_X = 22;
    private static final float TICK_ROOM = 10;
    private static final float KEYS_GAP = 14;
    private static final float RIGHT = 12;
    private static final float WORDS_TALL = 6.4F;
    private static final float MARK = 9;
    private static final float MARK_GAP = 4;

    private static final String[] SCISSORS = {
        "X.....X",
        "X.....X",
        ".X...X.",
        "..X.X..",
        "...X...",
        ".XX.XX.",
        "X..X..X",
        ".XX.XX."};
    private static final String[] SHEETS = {
        "..XXXXX",
        "..X...X",
        "XXX...X",
        "X.X...X",
        "X.XXXXX",
        "X...X..",
        "XXXXX.."};
    private static final String[] BOARD = {
        "..XXX..",
        "XXX.XXX",
        "X.XXX.X",
        "X.....X",
        "X.....X",
        "X.....X",
        "X.....X",
        "XXXXXXX"};
    private static final String[] PENCIL = {
        ".....X.",
        "....X.X",
        "...X..X",
        "..X..X.",
        ".X..X..",
        "X..X...",
        "X.X....",
        "XX....."};
    private static final String[] BIN = {
        "..XXX..",
        "XXXXXXX",
        ".X...X.",
        ".X.X.X.",
        ".X.X.X.",
        ".X.X.X.",
        ".X...X.",
        ".XXXXX."};
    /* The drawing of each of what may stand at the head, by the picture its entry came with. */
    private static final Map<String, String[]> MARKS = Map.of("cut", SCISSORS, "copy", SHEETS, "paste", BOARD,
            "rename", PENCIL, "delete", BIN);

    private static final Palette<Colours> LIGHT = Palettes.declare(JsComputers.MODID, "desktop/frames_11_menu",
            new Colours(0xFFFAFAFE, 0xFFC4C6D4, 0xFFDCDEE8, 0xFFE6EEFC, 0xFF1C2030, 0xFF767C8E, 0x40000000));
    private static final Palette<Colours> DARK = Palettes.declare(JsComputers.MODID, "desktop/frames_11_menu_dark",
            new Colours(0xFF2A2D35, 0xFF4A4F5C, 0xFF41454F, 0xFF3A4254, 0xFFF0F1F5, 0xFFA4A9B6, 0x60000000));

    private ElevenMenu(final boolean dark) {
        this.dark = dark;
    }

    /** What is done most to a file goes to the head of its menu, in the order it had. */
    @Override
    public List<ContextMenu.Item> arranged(final List<ContextMenu.Item> items) {
        final List<ContextMenu.Item> head = items.stream().filter(ElevenMenu::atHead).toList();
        if (head.size() < WORDED) {
            return items;
        }
        final List<ContextMenu.Item> out = new ArrayList<>(head);
        out.add(ContextMenu.Item.separator());
        for (final ContextMenu.Item item : items) {
            // Taking them away may leave a line with nothing over it, or two lines together.
            if (!head.contains(item) && !(item.isSeparator() && out.getLast().isSeparator())) {
                out.add(item);
            }
        }
        if (out.getLast().isSeparator()) {
            out.removeLast();
        }
        return out;
    }

    @Override
    public int strip(final List<ContextMenu.Item> items) {
        int count = 0;
        while (count < items.size() && atHead(items.get(count))) {
            count++;
        }
        return count < WORDED ? 0 : count;
    }

    /** Only a menu of programs has their icons before its words: a file's has its drawings at its head. */
    @Override
    public boolean pictured(final List<ContextMenu.Item> items) {
        return this.strip(items) == 0 && items.stream().noneMatch(ContextMenu.Item::takesTick)
                && items.stream().anyMatch(item -> MenuPictures.programOf(item.picture()) != null);
    }

    @Override
    public int inset() {
        return INSET;
    }

    @Override
    public int rowHeight(final ContextMenu.Item item, final boolean pictured) {
        return item.isSeparator() ? LINE : atHead(item) ? HEAD_ROW : ROW;
    }

    @Override
    public int width(final Font font, final List<ContextMenu.Item> items, final int least) {
        final ShellPen pen = new ShellPen(null, font, null, -1, -1);
        final int head = this.strip(items);
        final boolean iconed = this.pictured(items);
        final boolean ticks = items.stream().anyMatch(ContextMenu.Item::takesTick);
        float widest = Math.max(least, LEAST);
        float across = 0;
        for (int i = 0; i < items.size(); i++) {
            final ContextMenu.Item item = items.get(i);
            final float words = pen.wide(item.words(), ShellPen.SMALL);
            if (i < head) {
                across = Math.max(across, MARK + 2 * WORDS_X + (head == WORDED ? MARK_GAP + words : 0));
            } else if (!item.isSeparator()) {
                final float keys = item.keys().isEmpty() ? 0 : KEYS_GAP + pen.wide(item.keys(), ShellPen.SMALL);
                widest = Math.max(widest, wordsAt(iconed, ticks) + words + keys + RIGHT);
            }
        }
        return (int) Math.ceil(Math.max(widest, across * head));
    }

    @Override
    public void ground(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h) {
        final ShellPen pen = new ShellPen(g, font, null, -1, -1);
        final Colours c = this.colours();
        pen.rect(x + 1.33F, y + 2.67F, w, h, c.shadow());
        pen.rect(x, y, w, h, c.ground());
        pen.frame(x, y, w, h, c.edge(), ShellPen.THIN);
        Grounds.declare(g, x, y, x + w, y + h, c.ground());
    }

    @Override
    public void row(final GuiGraphics g, final Font font, final ContextMenu.Item item, final int x, final int y,
                    final int w, final int h, final boolean lit, final Room room) {
        final ShellPen pen = new ShellPen(g, font, null, -1, -1);
        final Colours c = this.colours();
        if (item.isSeparator()) {
            pen.rect(x + 6, y + LINE / 2F, w - 12, ShellPen.THIN, c.rule());
            return;
        }
        if (lit) {
            pen.rect(x + 3, y, w - 6, h - 1, c.lit());
        }
        final int ink = item.enabled() ? c.ink() : c.dim();
        final float mid = y + (h - 1) / 2.0F;
        final String[] mark = atHead(item) ? MARKS.get(MenuPictures.actionOf(item.picture())) : null;
        if (mark != null) {
            final float words = pen.wide(item.words(), ShellPen.SMALL);
            final boolean worded = MARK + MARK_GAP + words + 4 <= w;
            final float left = x + (w - MARK - (worded ? MARK_GAP + words : 0)) / 2;
            pen.glyphMid(mark, left + MARK / 2, mid, item.enabled() ? c.dim() : c.rule());
            if (worded) {
                pen.text(item.words(), left + MARK + MARK_GAP, mid - WORDS_TALL / 2, ink, ShellPen.SMALL);
            }
            return;
        }
        final ResourceLocation program = MenuPictures.programOf(item.picture());
        if (room.pictures() && program != null) {
            pen.icon(program, OsSkin.FRAMES_11.iconSet(), x + 7, mid - ICON / 2, ICON);
        }
        final float at = wordsAt(room.pictures(), room.ticks());
        if (item.isTicked()) {
            pen.glyphMid(DroidixMarks.TICK, x + at - TICK_ROOM / 2 - 1, mid, c.ink());
        }
        pen.text(item.words(), x + at, mid - WORDS_TALL / 2, ink, ShellPen.SMALL);
        if (!item.keys().isEmpty()) {
            pen.textTo(item.keys(), x + w - RIGHT, mid - WORDS_TALL / 2, c.dim(), ShellPen.SMALL);
        }
        if (item.hasChildren()) {
            pen.glyphMid(UnixMarks.RIGHT, x + w - 9, mid, c.dim());
        }
    }

    private Colours colours() {
        return this.dark ? DARK.get() : LIGHT.get();
    }

    /* Whether that is one of what stands at the head of a file's menu. */
    private static boolean atHead(final ContextMenu.Item item) {
        return !item.hasChildren() && MARKS.containsKey(MenuPictures.actionOf(item.picture()));
    }

    private static float wordsAt(final boolean iconed, final boolean ticks) {
        return (iconed ? ICONED_X : WORDS_X) + (ticks ? TICK_ROOM : 0);
    }

    /** The pane and its edge, a rule, the ground of the row in hand, the words and the faded ones, and the shadow. */
    private record Colours(int ground, int edge, int rule, int lit, int ink, int dim, int shadow) {
    }
}

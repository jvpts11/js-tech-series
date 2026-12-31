/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.MmcLayout;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * How a Frames management console draws its panes (computers/docs/design/internet.md), shared by the Firewall and
 * Services windows: the menus on the window with a rule under them, the tree of its pages with the one shown picked,
 * and the Actions pane, whose first line names the page and whose links are blue, with what is picked under its own
 * heading. Where each part stands is {@link MmcLayout}'s.
 */
@PaletteHolder
final class MmcPanes {

    /** The Actions pane's links: blue, as Frames draws them; a rule that blocks and a service stopped in their own. */
    static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/frames_console",
            new Colours(0xFF1A5FB4, 0xFFC42B1C, 0xFF2E8B3E));

    private MmcPanes() {
    }

    /**
     * The menus of the console {@code app}, the same in each: Action holds what the Actions pane does, {@code lines}
     * with the pane's own heading first, each done by {@code follow} with its place; View asks again.
     */
    static ProgramMenus menus(final IDesktopApp app, final String program, final Supplier<List<String>> lines,
                              final IntConsumer follow, final Runnable refresh) {
        return new ProgramMenus(app, program).file(FramesFirewallTexts.FILE, List::of)
                .add(FramesFirewallTexts.ACTION, () -> {
                    final List<String> all = lines.get();
                    final List<ContextMenu.Item> out = new ArrayList<>();
                    for (int i = 1; i < all.size(); i++) {
                        final int line = i;
                        out.add(new ContextMenu.Item(all.get(i), true, () -> follow.accept(line)));
                    }
                    return out;
                })
                .add(FramesFirewallTexts.VIEW, () -> List.of(ProgramMenus.refresh(refresh)))
                .help(FramesFirewallTexts.HELP);
    }

    /** The rule under the menus of a console {@code width} wide. */
    static void rule(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int width) {
        g.fill(x + 2, y + MmcLayout.MENU_H, x + width - 2, y + MmcLayout.MENU_H + 1, skin.edge());
    }

    /**
     * The tree on the left, {@code treeW} wide: its first row the computer, the rest its pages a step in, the one at
     * {@code picked} (counted among all rows) shown picked.
     */
    static void tree(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                     final int height, final int treeW, final List<String> rows, final int picked) {
        tree(g, font, skin, x, y, height, treeW, rows, List.of(), picked);
    }

    /**
     * The same, each row with its picture before its name ({@link MmcLayout#ICON} square, null for none), as the
     * console's tree draws a node's icon.
     */
    static void tree(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                     final int height, final int treeW, final List<String> rows, final List<ResourceLocation> icons,
                     final int picked) {
        g.fill(x + treeW, y + MmcLayout.BODY_Y, x + treeW + 1, y + height, skin.edge());
        for (int i = 0; i < rows.size(); i++) {
            final int rowY = y + MmcLayout.treeRowY(i);
            int textX = x + MmcLayout.PAD + (i == 0 ? 0 : 8);
            if (i == picked) {
                g.fill(x + 1, rowY - 1, x + treeW - 1, rowY + MmcLayout.ROW_H - 1, skin.listSelect());
            }
            final ResourceLocation icon = i < icons.size() ? icons.get(i) : null;
            if (icon != null) {
                SkinSprites.draw(g, icon, textX, rowY, MmcLayout.ICON, MmcLayout.ICON, MmcLayout.ICON);
                textX += MmcLayout.ICON + 2;
            }
            Draw.text(g, font, Texts.clip(font, rows.get(i), x + treeW - 4 - textX), textX, rowY + 1, skin.text());
        }
    }

    /**
     * The Actions pane at {@code x}, {@code actionsW} wide and {@code height} tall: its heading, the page's
     * {@code pageLines} lines (the first naming the page, the rest links), then, when there is one, the heading of what
     * is picked and its links.
     */
    static void actions(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                        final int height, final int actionsW, final List<String> lines, final int pageLines,
                        final String picked) {
        g.fill(x - 1, y + MmcLayout.BODY_Y, x, y + height, skin.edge());
        g.fill(x, y + MmcLayout.BODY_Y, x + actionsW, y + MmcLayout.BODY_Y + MmcLayout.HEADER_H, skin.listHover());
        Draw.text(g, font, GameText.resolve(FramesFirewallTexts.ACTIONS), x + MmcLayout.PAD,
                y + MmcLayout.BODY_Y + 2, skin.text());
        for (int i = 0; i < lines.size(); i++) {
            if (i == pageLines) {
                final int headY = y + MmcLayout.pickedHeadingY(pageLines);
                g.fill(x, headY, x + actionsW, headY + MmcLayout.HEADER_H, skin.listHover());
                Draw.text(g, font, Texts.clip(font, picked, actionsW - 8), x + MmcLayout.PAD, headY + 2,
                        skin.text());
            }
            // The first line names the page; the rest are links, in the blue Frames draws them in.
            Draw.text(g, font, Texts.clip(font, lines.get(i), actionsW - 8), x + MmcLayout.PAD,
                    y + MmcLayout.linkY(i, pageLines) + 1, i == 0 ? skin.text() : PALETTE.get().link());
        }
    }

    /** The Actions pane's line under {@code localY}, counted as {@link #actions} lays them, or -1 for none. */
    static int lineAt(final int localY, final int lines, final int pageLines) {
        for (int i = 0; i < lines; i++) {
            final int top = MmcLayout.linkY(i, pageLines);
            if (localY >= top && localY < top + MmcLayout.LINK_H) {
                return i;
            }
        }
        return -1;
    }

    /** One cell of a table, from {@code left} inside it, clipped short of the next column's start at {@code nextX}. */
    static void cell(final GuiGraphics g, final Font font, final int x, final int left, final int nextX, final int y,
                     final String text, final int colour) {
        Draw.text(g, font, Texts.clip(font, text, nextX - left - 3), x + left, y, colour);
    }

    /** The same, its text after {@code icon}, as a console's list draws a row's picture before its name. */
    static void cell(final GuiGraphics g, final Font font, final int x, final int left, final int nextX, final int y,
                     final ResourceLocation icon, final String text, final int colour) {
        SkinSprites.draw(g, icon, x + left, y - 1, MmcLayout.ICON, MmcLayout.ICON, MmcLayout.ICON);
        final int shift = MmcLayout.ICON + 2;
        Draw.text(g, font, Texts.clip(font, text, nextX - left - shift - 3), x + left + shift, y, colour);
    }

    /** The consoles' colours: their links, a rule that blocks, and a service that runs. */
    record Colours(int link, int block, int running) {
    }
}

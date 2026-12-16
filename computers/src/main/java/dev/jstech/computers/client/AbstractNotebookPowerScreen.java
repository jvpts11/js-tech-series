/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.client.assembly.AssemblyPainter;
import dev.jstech.computers.gui.layout.AssemblyGeometry.Box;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The small windows of a notebook's power, the charger's and the dock's (computers/docs/design/power.md), in the
 * series' small windows' parts: the notebook it serves in its seat with its name, then a row for each thing it gives
 * or joins, with its lamp, and under them a switch where it has one.
 */
public abstract class AbstractNotebookPowerScreen<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> {

    /* The window's width, a row's height, where the rows and the notebook's seat start, a small text's scale. */
    private static final int WIDTH = 196;
    private static final int ROW_H = 22;
    private static final int ROWS_TOP = 48;
    private static final int SEAT_X = 8;
    private static final int SEAT_Y = 26;
    private static final int NAME_X = 30;
    private static final int SWITCH_H = 13;
    private static final int SWITCH_ROOM = 22;
    private static final int FOOT = 8;
    private static final float SMALL = 0.75F;

    /**
     * One row: what it is, what it says, a word at its right, its lamp's colour (dark when null) and an item drawn at
     * its right, or none.
     */
    protected record Row(String label, String value, String detail, @Nullable Integer lamp, ItemStack icon) {
    }

    /** The switch under the rows: its caption, whether it is on, and the menu button it presses. */
    protected record Switch(String caption, boolean on, int button) {
    }

    protected AbstractNotebookPowerScreen(final M menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
        this.imageWidth = WIDTH;
    }

    @Override
    public void render(final GuiGraphics g, final int mouseX, final int mouseY, final float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        final Switch toggle = switchRow();
        if (toggle != null && switchBox().contains((int) mouseX - leftPos, (int) mouseY - topPos)
                && minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, toggle.button());
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /* Its height is its rows' and its switch's, which a window keeps while it is open. */
    @Override
    protected void init() {
        this.imageHeight = ROWS_TOP + rows().size() * ROW_H + (switchRow() != null ? SWITCH_ROOM : 0) + FOOT;
        super.init();
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final int x = leftPos;
        final int y = topPos;
        JsTechTheme.window(g, x, y, imageWidth, imageHeight);
        JsTechTheme.headerBar(g, x + 6, y + 6, imageWidth - 12);
        JsTechTheme.text(g, font, heading(), x + 12, y + 10, JsTechTheme.accent());
        final NotebookBlockEntity host = host();
        AssemblyPainter.drawLamp(g, x + imageWidth - 18, y + 11, JsTechTheme.green(), host != null);
        // The notebook it serves, in its own seat, with its name and its state.
        JsTechTheme.slot(g, x + SEAT_X, y + SEAT_Y);
        if (host != null) {
            g.renderItem(new ItemStack(host.getBlockState().getBlock()), x + SEAT_X + 1, y + SEAT_Y + 1);
        }
        JsTechTheme.text(g, font, hostName(), x + NAME_X, y + SEAT_Y + 1, JsTechTheme.text());
        JsTechTheme.textS(g, font, hostState(), x + NAME_X, y + SEAT_Y + 11, JsTechTheme.dim());
        int top = y + ROWS_TOP;
        for (final Row row : rows()) {
            final int left = x + SEAT_X;
            final int right = x + imageWidth - SEAT_X;
            g.fill(left, top, right, top + ROW_H - 2, JsTechTheme.panel());
            AssemblyPainter.frame(g, left, top, right, top + ROW_H - 2, JsTechTheme.line());
            AssemblyPainter.drawLamp(g, x + 13, top + 8, row.lamp() == null ? JsTechTheme.dim() : row.lamp(),
                    row.lamp() != null);
            JsTechTheme.textS(g, font, row.label(), x + 22, top + 3, JsTechTheme.dim());
            JsTechTheme.text(g, font, row.value(), x + 22, top + 10, row.lamp() != null ? JsTechTheme.text()
                    : JsTechTheme.dim());
            if (!row.detail().isEmpty()) {
                JsTechTheme.textS(g, font, row.detail(), right - 4 - Math.round(font.width(row.detail()) * SMALL),
                        top + 3, JsTechTheme.dim());
            }
            if (!row.icon().isEmpty()) {
                g.renderItem(row.icon(), right - 20, top + 2);
            }
            top += ROW_H;
        }
        final Switch toggle = switchRow();
        if (toggle != null) {
            AssemblyPainter.drawSwitch(g, font, x, y, switchBox(), toggle.caption(), toggle.on());
        }
    }

    /* Every word is drawn with the window in renderBg; the game's own title and inventory caption are not shown. */
    @Override
    protected void renderLabels(final GuiGraphics g, final int mouseX, final int mouseY) {
    }

    /** The window's heading: what it is, in capitals. */
    protected abstract String heading();

    /** The notebook it serves, or null for none. */
    @Nullable
    protected abstract NotebookBlockEntity host();

    /** The name beside the notebook's seat. */
    protected abstract String hostName();

    /** The state under the name. */
    protected abstract String hostState();

    /** Its rows, top to bottom. */
    protected abstract List<Row> rows();

    /** Its switch under the rows, or null for none. */
    @Nullable
    protected Switch switchRow() {
        return null;
    }

    /** The name a notebook goes by: the one it was given, or its model's. */
    protected static String nameOf(final NotebookBlockEntity notebook) {
        final String given = notebook.customName();
        return given == null || given.isBlank() ? notebook.model().name() : given;
    }

    /* The switch's box under the rows, window-relative. */
    private Box switchBox() {
        return new Box(SEAT_X, ROWS_TOP + rows().size() * ROW_H, imageWidth - 2 * SEAT_X, SWITCH_H);
    }
}

/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.Notebooks;
import dev.jstech.computers.item.NotebookBatteryItem;
import dev.jstech.core.content.ItemEntry;
import dev.jstech.core.gui.layout.ToolHudLayout;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;

/**
 * The second bar on a notebook battery's icon (computers/docs/design/power.md): its charge, in the energy's colour,
 * over the game's own bar, which is its wear; alone where it is new and shows no wear. Drawn as J's Core draws the bars
 * of what an item holds, so it reads as theirs do.
 */
@PaletteHolder
public final class NotebookBatteryBars implements IItemDecorator {

    private static final NotebookBatteryBars INSTANCE = new NotebookBatteryBars();
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "notebook/battery_bars",
            new Colours(0xFF000000, 0xFFE64632));
    /* Above the item, as the game draws its own bar. */
    private static final float ABOVE_ITEM = 200.0F;

    private NotebookBatteryBars() {
    }

    /** Gives every era's notebook battery its charge's bar. */
    public static void onRegister(final RegisterItemDecorationsEvent event) {
        for (final ItemEntry<NotebookBatteryItem> battery : Notebooks.BATTERIES) {
            event.register(battery.get(), INSTANCE);
        }
    }

    @Override
    public boolean render(final GuiGraphics g, final Font font, final ItemStack stack, final int x, final int y) {
        if (!(stack.getItem() instanceof NotebookBatteryItem)) {
            return false;
        }
        final Colours k = COLOURS.get();
        g.pose().pushPose();
        g.pose().translate(0.0F, 0.0F, ABOVE_ITEM);
        // Over the wear's bar when the game draws one, in its place when it does not.
        final int row = y + ToolHudLayout.iconBarRow(stack.isBarVisible() ? 1 : 0);
        final int left = x + ToolHudLayout.ICON_BAR_LEFT;
        g.fill(left, row, left + ToolHudLayout.ICON_BAR_WIDTH, row + 2, k.ground());
        final double charge = NotebookBatteryItem.charge(stack);
        if (charge > 0.0) {
            g.fill(left, row, left + ToolHudLayout.iconFill(charge), row + 1, k.energy());
        }
        g.pose().popPose();
        return false;
    }

    /**
     * The bar's colours.
     *
     * @param ground behind the bar
     * @param energy the charge it holds
     */
    private record Colours(int ground, int energy) {
    }
}

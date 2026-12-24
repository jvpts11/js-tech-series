/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.client.gui.component.Draw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;

/**
 * The pictures of what a machine starts from, on the graphic firmwares: a disk, a disc, a stick and the network. Each
 * is two masks side by side, its lines and what they enclose, so a firmware draws them in its own two colours.
 */
enum DevicePicture {
    DISK(0), DISC(1), STICK(2), NETWORK(3);

    /* Which row of the sheet it is on. */
    private final int row;

    /** How wide and how tall each picture is. */
    static final int SIZE = 10;
    private static final ResourceLocation SHEET = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "textures/gui/firmware/devices.png");
    private static final int SHEET_WIDTH = 2 * SIZE;
    private static final int SHEET_HEIGHT = 4 * SIZE;

    DevicePicture(final int row) {
        this.row = row;
    }

    /** Draws the picture {@code scale} times its size, its lines in {@code line} and the rest in {@code inside}. */
    void draw(final GuiGraphics g, final int x, final int y, final float scale, final int line, final int inside) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1);
        Draw.blended(() -> {
            mask(g, 0, line);
            mask(g, SIZE, inside);
        });
        g.pose().popPose();
    }

    private void mask(final GuiGraphics g, final int u, final int color) {
        g.setColor(FastColor.ARGB32.red(color) / 255f, FastColor.ARGB32.green(color) / 255f,
                FastColor.ARGB32.blue(color) / 255f, FastColor.ARGB32.alpha(color) / 255f);
        g.blit(SHEET, 0, 0, u, this.row * SIZE, SIZE, SIZE, SHEET_WIDTH, SHEET_HEIGHT);
        g.setColor(1f, 1f, 1f, 1f);
    }
}

/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.desktop.SunRayWaitingPayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * What a Sun Ray unit shows with no card in it (computers/docs/design/operating-systems.md): the slate ground, a box
 * with a card going into its slot, "Insert your card", the unit's name and its server's, and the unit's status code in
 * the corner, 26 D, as the real units showed it.
 */
@PaletteHolder
public final class SunRayWaitingScreen extends Screen {

    private final String unit;
    private final String server;

    private static final int BOX_W = 160;
    private static final int BOX_H = 92;
    /** The waiting screen's colours, as the approved picture draws it. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "screen/sun_ray_waiting",
            new Colours(0xFF5C6A82, 0xFFDADDE8, 0xFF2A2E38, 0xFF3A6EB0, 0xFFE8B030, 0xFF5C6070));

    private SunRayWaitingScreen(final String unit, final String server) {
        super(Component.empty());
        this.unit = unit;
        this.server = server;
    }

    /** A unit's waiting screen, as its server answered it. */
    public static void open(final SunRayWaitingPayload payload) {
        Minecraft.getInstance().setScreen(new SunRayWaitingScreen(payload.unit(), payload.server()));
    }

    @Override
    public void render(final GuiGraphics g, final int mouseX, final int mouseY, final float partialTick) {
        final Colours c = PALETTE.get();
        g.fill(0, 0, width, height, c.ground());
        final int x = (width - BOX_W) / 2;
        final int y = (height - BOX_H) / 2;
        g.fill(x - 1, y - 1, x + BOX_W + 1, y + BOX_H + 1, c.ink());
        g.fill(x, y, x + BOX_W, y + BOX_H, c.box());
        // The card, and the arrow into its slot.
        final int cx = x + BOX_W / 2 - 36;
        g.fill(cx, y + 16, cx + 30, y + 34, c.box());
        g.fill(cx + 2, y + 18, cx + 28, y + 32, c.card());
        g.fill(cx + 5, y + 21, cx + 10, y + 26, c.chip());
        final int ax = x + BOX_W / 2 + 14;
        g.fill(ax + 7, y + 12, ax + 13, y + 26, c.ink());
        g.fill(ax + 3, y + 22, ax + 17, y + 26, c.ink());
        g.fill(ax + 6, y + 26, ax + 14, y + 29, c.ink());
        g.fill(ax, y + 31, ax + 20, y + 33, c.ink());
        final String insert = GameText.resolve(SunRayTexts.INSERT);
        Draw.text(g, font, insert, x + (BOX_W - font.width(insert)) / 2, y + 48, c.ink());
        final String where = unit + "   " + server;
        Draw.text(g, font, where, x + (BOX_W - font.width(where)) / 2, y + 61, c.dim());
        final String status = GameText.resolve(SunRayTexts.STATUS);
        Draw.text(g, font, status, x + BOX_W - 6 - font.width(status), y + BOX_H - 12, c.dim());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** The waiting screen's colours. */
    public record Colours(int ground, int box, int ink, int card, int chip, int dim) {
    }
}

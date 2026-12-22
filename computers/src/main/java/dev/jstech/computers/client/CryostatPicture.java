/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.assembly.AssemblyPainter;
import dev.jstech.computers.gui.layout.QuantumComputerLayout;
import dev.jstech.computers.quantum.Cryostat;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * The cryostat of the quantum computer's console with its can off (computers/docs/design/quantum.md): the gold
 * chandelier as the machine's own has it, its plates narrowing down, their posts, the lines round the core, the
 * processor in its copper can at the foot, and beside each gold plate its temperature, green once it is at its own and
 * amber until then.
 */
@PaletteHolder
final class CryostatPicture {

    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "screen/quantum_computer",
            new Colours(0x28FF8C28, 0xFF000000));
    private static final ResourceLocation CHANDELIER = picture("chandelier");
    private static final ResourceLocation CAN = picture("can");
    private static final ResourceLocation CAN_LIT = picture("can_lit");
    /* The plates' temperatures as the console writes them, from the top. */
    private static final List<Cryostat.Stage> STAGES = List.of(Cryostat.Stage.FIRST, Cryostat.Stage.SECOND,
            Cryostat.Stage.STILL, Cryostat.Stage.COLD_PLATE, Cryostat.Stage.MIXING);
    /* A plate this near its own temperature reads as at it. */
    private static final double AT_IT = 1.05;
    private static final float DARKER = 0.15F;

    private CryostatPicture() {
    }

    /**
     * Draws it on the console whose top left is ({@code left}, {@code top}).
     *
     * @param cold    how far down it is, from 0 to 1
     * @param warm    whether it is short of its base, which tints the whole amber
     * @param fitted  whether there is a processor at its foot
     * @param solving whether that processor is on a problem
     */
    static void draw(final GuiGraphics g, final Font font, final int left, final int top, final double cold,
                     final boolean warm, final boolean fitted, final boolean solving) {
        final Colours c = COLOURS.get();
        final int x0 = left + QuantumComputerLayout.CRYOSTAT_X;
        final int y0 = top + QuantumComputerLayout.CRYOSTAT_Y;
        final int x1 = x0 + QuantumComputerLayout.CRYOSTAT_W;
        final int y1 = y0 + QuantumComputerLayout.CRYOSTAT_H;
        g.fill(x0, y0, x1, y1, AssemblyPainter.mix(JsTechTheme.screen(), c.night(), DARKER));
        AssemblyPainter.frame(g, x0, y0, x1, y1, JsTechTheme.line());
        final int cx = left + QuantumComputerLayout.MIDDLE_X;
        whole(g, CHANDELIER, cx, top + QuantumComputerLayout.CHANDELIER_Y, QuantumComputerLayout.CHANDELIER_W,
                QuantumComputerLayout.CHANDELIER_H);
        if (fitted) {
            whole(g, solving ? CAN_LIT : CAN, cx, top + QuantumComputerLayout.CAN_Y, QuantumComputerLayout.CAN_W,
                    QuantumComputerLayout.CAN_H);
        }
        if (warm) {
            g.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, c.warm());
        }
        for (int n = 0; n < QuantumComputerLayout.PLATES; n++) {
            final Cryostat.Stage stage = STAGES.get(n);
            final double kelvin = stage.kelvin(cold);
            JsTechTheme.text(g, font, Cryostat.written(kelvin), cx + QuantumComputerLayout.plateHalf(n) + 6,
                    top + QuantumComputerLayout.plateY(n) - 2,
                    !warm && kelvin <= stage.base() * AT_IT ? JsTechTheme.green() : JsTechTheme.amber());
        }
    }

    /* One of its pictures, a pixel of it to a pixel of the screen, its middle at {@code cx}. */
    private static void whole(final GuiGraphics g, final ResourceLocation picture, final int cx, final int y,
                              final int w, final int h) {
        g.blit(picture, cx - w / 2, y, 0.0F, 0.0F, w, h, w, h);
    }

    private static ResourceLocation picture(final String name) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/quantum/" + name + ".png");
    }

    /** The tint of a cryostat that is not cold, and the dark its glass is seen against. */
    private record Colours(int warm, int night) {
    }
}

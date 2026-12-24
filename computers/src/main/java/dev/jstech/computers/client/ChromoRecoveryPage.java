/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.ChromoPagesLayout;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The page a machine stops at when its ChromoOS cannot start (computers/docs/design/operating-systems.md): the warning,
 * the system's own words, and the way back, which is a medium of it. It takes the whole glass, in place of the
 * firmware's words about a disk with nothing to start.
 */
@PaletteHolder
@TextHolder
final class ChromoRecoveryPage {

    /** The page's, {@code jsc:boot/chromo_recovery}: the ground, the warning, the heading, the words and the foot. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "boot/chromo_recovery",
            new Colours(0xFFFFFFFF, 0xFFF9AB00, 0xFF202124, 0xFF5F6368, 0xFF9AA0A6));
    private static final TextKey NOT_BY_ITSELF = TextKey.of("jsc.boot.chromo_recovery.not_by_itself",
            "Verified Boot could not put the system right by itself.");
    private static final TextKey PUT_IN = TextKey.of("jsc.boot.chromo_recovery.put_in",
            "Put in a ChromoOS stick to recover it. What is in My files stays,");
    private static final TextKey WRITTEN_AGAIN = TextKey.of("jsc.boot.chromo_recovery.written_again",
            "and everything else is written again.");
    private static final TextKey MACHINE = TextKey.of("jsc.boot.chromo_recovery.machine", "Machine %s    0x5a");
    private static final String SYSTEM = "jsc:chromo_os";
    /* The warning: a triangle with its mark cut out of it, a cell of it a square of the glass. */
    private static final String[] WARNING = {"....##....", "....##....", "...####...", "...#..#...", "..##..##..",
        "..##..##..", ".###..###.", ".########.", "####..####", "##########"};

    private ChromoRecoveryPage() {
    }

    /** Whether a machine stopped by that system's damage shows this page: ChromoOS's, by its id. */
    static boolean draws(final String damaged) {
        return SYSTEM.equals(damaged);
    }

    /** Draws it over the glass at {@code (x, y)}: {@code words} is what the system says is wrong with it. */
    static void draw(final GuiGraphics g, final Font font, final int x, final int y, final String words,
                     final String machine) {
        final Colours c = PALETTE.get();
        final int cx = x + ChromoPagesLayout.WIDTH / 2;
        g.fill(x, y, x + ChromoPagesLayout.WIDTH, y + ChromoPagesLayout.HEIGHT, c.ground());
        final int cell = ChromoPagesLayout.WARNING_CELL;
        final int left = cx - ChromoPagesLayout.WARNING / 2;
        final int top = y + ChromoPagesLayout.WARNING_Y;
        for (int row = 0; row < WARNING.length; row++) {
            for (int col = 0; col < WARNING[row].length(); col++) {
                if (WARNING[row].charAt(col) == '#') {
                    g.fill(left + col * cell, top + row * cell, left + (col + 1) * cell, top + (row + 1) * cell,
                            c.warning());
                }
            }
        }
        Draw.textCentered(g, font, words, cx, y + ChromoPagesLayout.WORDS_Y, c.heading());
        final int room = ChromoPagesLayout.WIDTH - 12;
        int ty = y + ChromoPagesLayout.WAY_BACK_Y;
        for (final TextKey line : List.of(NOT_BY_ITSELF, PUT_IN, WRITTEN_AGAIN)) {
            TextWall.centered(g, font, TextWall.clip(font, GameText.resolve(line), room), cx, ty, c.words());
            ty += ChromoPagesLayout.WAY_BACK_STEP;
        }
        TextWall.centered(g, font, TextWall.clip(font, GameText.resolve(MACHINE.with(machine)), room), cx,
                y + ChromoPagesLayout.FOOT_Y, c.foot());
    }

    /** The page's colours, as the palette above names them. */
    private record Colours(int ground, int warning, int heading, int words, int foot) {
    }
}

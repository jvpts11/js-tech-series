/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;

/** 3DMarc 2001's own colours: a night blue with orange figures, and a sky for each of its games. */
@PaletteHolder
final class MarcLook {

    static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/threedmarc",
            new Colours(0xFF0C1420, 0xFF2A4A7A, 0xFFFFFFFF, 0xFFFFB02A, 0xFF8AB0E0, 0xFF4A6A9A, 0xFF16243A, 0xFF1C2C46,
                    0xFFD4E2F4, 0xFFFFE04A, 0xA0000000, 0xFFD07A0A, 0xFFFFE0A0, 0xFF1A1000, 0xFF3A5A8A, 0xFF1C3458,
                    0xFF6A8ABA, 0xFF5682BE, 0xFFD6C4AA, 0xFF1A1420, 0xFF4A3420, 0xFF7AB0E8, 0xFFE8F0D8, 0xFF2A5A9A,
                    0xFFF0B878));

    /**
     * @param ground  the window, fading from {@code head} at its top
     * @param figure  the scores, and {@code word} what each is of
     * @param edge    a panel's edge, {@code panel} its ground and {@code row} every other row's
     * @param frames  the frames a second over the picture, on {@code shade}
     * @param goFoot  the foot of the orange button, whose top is {@code figure}, edged in {@code goEdge} and written
     *                in {@code goInk}; {@code top}, {@code foot} and {@code topEdge} are the other buttons'
     * @param airTop  each game's sky, from its top to its foot: the airship's, the mine's, the village's, the sea's
     */
    record Colours(int ground, int head, int ink, int figure, int word, int edge, int panel, int row, int name,
                   int frames, int shade, int goFoot, int goEdge, int goInk, int top, int foot, int topEdge, int airTop,
                   int airFoot, int mineTop, int mineFoot, int villageTop, int villageFoot, int seaTop, int seaFoot) {
    }

    private MarcLook() {
    }
}

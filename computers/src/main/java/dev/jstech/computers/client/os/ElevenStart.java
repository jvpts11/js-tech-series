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
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Frames 11's Start, a wide flat pane over its button: a search box, three rows of the programs kept there with every
 * other a press away, the last files, and a foot of its own shade with the account and the power button. In the
 * system's dark mode it is dark as its windows are.
 */
@PaletteHolder
final class ElevenStart extends PaneStart<ShellPen> {

    private static final int W = 365;
    private static final int LATELY_Y = 195;
    private static final Form FORM = new Form(W, 268, 6, 57, 48, 44, 3, 4, 18, List.of("network", "this_pc",
            "disk_management", "settings", "files", "command_prompt", "megashell", "calculator", "device_manager",
            "media_player", "ledge", "editor", "virtual_studio", "task_manager", "paint", "messenger", "soundfoundry",
            "knot"));

    private static final Palette<Colours> LIGHT = Palettes.declare(JsComputers.MODID, "launcher/frames_11_pane",
            new Colours(0xFFFAFAFE, 0xFFC4C6D4, 0xFFF0F1F6, 0xFFFFFFFF, 0xFFC4C6D4, 0xFF1C2030, 0xFF767C8E, 0xFF3A6AE0,
                    0xFFE6EEFC, 0xFFB4BCD0, 0x40000000));
    private static final Palette<Colours> DARK = Palettes.declare(JsComputers.MODID, "launcher/frames_11_pane_dark",
            new Colours(0xFF24262C, 0xFF454852, 0xFF1D1F24, 0xFF2E3138, 0xFF50545E, 0xFFF0F1F5, 0xFFA4A9B6, 0xFF7FA6FF,
                    0xFF343B4C, 0xFF5A6070, 0x60000000));

    ElevenStart(final DesktopState desktop) {
        super(desktop, FORM);
    }

    @Override
    protected ShellPen pen(final GuiGraphics g, final List<ShellPen.Hit> hits) {
        return new ShellPen(g, this.desktop().textFont(), hits, this.desktop().hoverX(), this.desktop().hoverY());
    }

    @Override
    protected Tones tones(final ShellPen pen) {
        final Colours c = this.colours();
        return new Tones(c.ink(), c.dim(), c.link(), c.pale(), c.thumb());
    }

    @Override
    protected void pane(final ShellPen pen, final int x, final int y, final int h) {
        final Colours c = this.colours();
        pen.rect(x + 1.33F, y + 3.33F, W, h, c.shadow());
        pen.rect(x, y, W, h, c.ground());
        pen.rect(x, y + h - FOOT_H, W, FOOT_H, c.foot());
        pen.frame(x, y, W, h, c.edge(), ShellPen.THIN);
    }

    @Override
    protected void box(final ShellPen pen, final int x, final int y) {
        final Colours c = this.colours();
        pen.rect(x + BOX_X, y + BOX_Y, W - 2 * BOX_X, BOX_H, c.field());
        pen.frame(x + BOX_X, y + BOX_Y, W - 2 * BOX_X, BOX_H, c.fieldEdge(), ShellPen.THIN);
        pen.glyph(UnixMarks.FIND, x + 17, y + 15, c.dim());
        this.typed(pen, x, y, ShellPen.say(DesktopTexts.SEARCH_HINT));
    }

    @Override
    protected int between(final ShellPen pen, final int x, final int y) {
        return LATELY_Y;
    }

    @Override
    protected void after(final ShellPen pen, final int x, final float top, final boolean none) {
        // Its search finds programs and nothing else.
    }

    private Colours colours() {
        return this.desktop().prefs().darkMode() ? DARK.get() : LIGHT.get();
    }

    /**
     * Its colours: the pane, its edge and its foot; the box and its edge; the words, the faded ones and the way to
     * somewhere; the ground in hand, the mark of how far a list is, and the shadow.
     */
    private record Colours(int ground, int edge, int foot, int field, int fieldEdge, int ink, int dim, int link,
                           int pale, int thumb, int shadow) {
    }
}

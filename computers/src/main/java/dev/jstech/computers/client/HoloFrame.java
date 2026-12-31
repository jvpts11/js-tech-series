/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.client.theme.MonitorFrameStyle;
import dev.jstech.computers.gui.HoloMotion;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.Random;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

/**
 * What an open screen stands in on a Holographic Monitor (computers/docs/design/peripherals.md): no plastic, since it
 * has none, but the light its picture is made of. A bright rule runs along the top and the foot with a glint going
 * down each, the corners are marked and the sides fade towards their middle, and under it is its plinth, sending the
 * sheet of light up with the motes that rise in it ({@link HoloMotion}).
 */
@PaletteHolder
final class HoloFrame {

    /* How far outside the glass the rules stand, and how far down the plinth reaches, in pixels. */
    private static final int OUT = 4;
    private static final int PLINTH_TOP = 15;
    private static final int PLINTH_FOOT = 31;
    private static final int PLINTH_HALF = 62;
    private static final int EMITTER_HALF = 34;
    private static final int RING_HALF = 28;
    /* The corners' marks: how long along the rule and down the side, and how thick. */
    private static final int MARK_LONG = 15;
    private static final int MARK_TALL = 11;
    private static final int MARK = 2;
    /* How far down a side its light fades from each end, and how far the light spills past the frame. */
    private static final int SIDE_FADE = 46;
    private static final int SPILL = 4;
    private static final int GLINT = 14;
    private static final int MOTES = 26;
    private static final float[][] MOTE = motes();
    private static final int ALPHA = 24;
    private static final int FULL = 0xFF;
    /** The name on its plinth. */
    private static final Text NAME = Text.literal("JSC Holo");
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "monitor/hologram_frame",
            new Colours(0xFF3FD6F0, 0xFF82E4F5, 0xFFE4FBFF, 0xFF969AA2, 0xFFC4C8CE, 0xFF62666E, 0xFFA8ACB4,
                    0xFF787C84, 0xFF12282E, 0xFF2FA0B4, 0xFFCED2D8, 0xFF7FE2F5));

    private HoloFrame() {
    }

    /** Whether the screen shown at {@code screen} is a hologram's. */
    static boolean at(@Nullable final BlockPos screen) {
        final Minecraft minecraft = Minecraft.getInstance();
        return screen != null && minecraft.level != null
                && minecraft.level.getBlockState(screen).getBlock() instanceof MonitorBlock monitor
                && monitor.kind().hologram();
    }

    /** What the frame round that glass covers, its plinth taken in. */
    static MonitorFrameStyle.Geometry bounds(final int sx, final int sy, final int sw, final int sh) {
        final int out = OUT + MARK;
        return new MonitorFrameStyle.Geometry(sx - out, sy - out, sw + 2 * out, sh + out + PLINTH_FOOT, sy + sh + OUT);
    }

    /** Draws the light round the glass {@code (sx, sy)} sized {@code sw x sh}, and the plinth under it. */
    static void renderBody(final GuiGraphics g, final int sx, final int sy, final int sw, final int sh,
                           final Font font) {
        final Colours c = COLOURS.get();
        final HoloMotion now = HoloMotion.at(Util.getMillis(), 0);
        final int left = sx - OUT;
        final int top = sy - OUT;
        final int right = sx + sw + OUT;
        final int foot = sy + sh + OUT;
        final int middle = sx + sw / 2;
        final int plinth = sy + sh + PLINTH_TOP;
        sheet(g, c, now, middle, foot, plinth, sw / 2 + OUT);
        spill(g, c, now, left, top, right, foot);
        rules(g, c, now, left, top, right, foot);
        plinth(g, font, c, now, middle, plinth);
    }

    /* The sheet of light from the emitter up to the picture's foot, and what rises in it. */
    private static void sheet(final GuiGraphics g, final Colours c, final HoloMotion now, final int middle,
                              final int foot, final int plinth, final int wide) {
        final int tall = plinth - foot;
        for (int y = 0; y <= tall; y++) {
            final float down = (float) y / tall;
            final int half = Math.round(wide + (EMITTER_HALF - wide) * down);
            g.fill(middle - half, foot + y, middle + half, foot + y + 1, faded(c.light(), 0.10 + 0.34 * down));
        }
        for (final float[] mote : MOTE) {
            final float up = (float) now.rise(mote[1], 1);
            final int x = Math.round(middle + mote[0] * (EMITTER_HALF + (wide - EMITTER_HALF) * up));
            final int y = Math.round(plinth - tall * up);
            g.fill(x, y, x + 1, y + 1, faded(c.rule(), mote[2] * Math.sin(Math.PI * up)));
        }
    }

    /* The light that spills out of the frame, weaker the further it is. */
    private static void spill(final GuiGraphics g, final Colours c, final HoloMotion now, final int left,
                              final int top, final int right, final int foot) {
        for (int i = 1; i <= SPILL; i++) {
            final double share = 0.30 * now.pulse() * (SPILL + 1 - i) / (SPILL + 1);
            final int colour = faded(c.light(), share);
            g.fill(left, top - i, right, top - i + 1, colour);
            g.fill(left, foot + i - 1, right, foot + i, colour);
            final int side = faded(c.light(), share * 0.6);
            g.fill(left - i, top, left - i + 1, foot, side);
            g.fill(right + i - 1, top, right + i, foot, side);
        }
    }

    /* The two rules with the glint that runs on them, the sides and the corners' marks. */
    private static void rules(final GuiGraphics g, final Colours c, final HoloMotion now, final int left,
                              final int top, final int right, final int foot) {
        final int strong = faded(c.light(), 0.86);
        final int weak = faded(c.light(), 0.16);
        for (final int x : new int[] {left, right - 1}) {
            g.fillGradient(x, top, x + 1, top + SIDE_FADE, strong, weak);
            g.fill(x, top + SIDE_FADE, x + 1, foot - SIDE_FADE, weak);
            g.fillGradient(x, foot - SIDE_FADE, x + 1, foot, weak, strong);
        }
        final int rule = faded(c.rule(), now.pulse());
        final int under = faded(c.light(), 0.42);
        g.fill(left, top, right, top + 1, rule);
        g.fill(left, top + 1, right, top + 2, under);
        g.fill(left, foot - 1, right, foot, rule);
        g.fill(left, foot - 2, right, foot - 1, under);
        corner(g, rule, left, top, 1, 1);
        corner(g, rule, right, top, -1, 1);
        corner(g, rule, left, foot, 1, -1);
        corner(g, rule, right, foot, -1, -1);
        final int run = left - 20 + (int) Math.round((right - left + 40) * now.glint());
        for (int dx = -GLINT; dx <= GLINT; dx++) {
            final int x = run + dx;
            if (x > left && x < right) {
                final int bright = faded(c.glint(), 1.0 - Math.abs(dx) / (double) GLINT);
                g.fill(x, top, x + 1, top + 1, bright);
                g.fill(x, foot - 1, x + 1, foot, bright);
            }
        }
    }

    /* The mark at a corner, outside it, {@code along} and {@code down} saying which way the frame goes from there. */
    private static void corner(final GuiGraphics g, final int colour, final int x, final int y, final int along,
                               final int down) {
        box(g, colour, x - along * MARK, y - down * MARK, x + along * MARK_LONG, y);
        box(g, colour, x - along * MARK, y, x, y + down * MARK_TALL);
    }

    private static void box(final GuiGraphics g, final int colour, final int x0, final int y0, final int x1,
                            final int y1) {
        g.fill(Math.min(x0, x1), Math.min(y0, y1), Math.max(x0, x1), Math.max(y0, y1), colour);
    }

    /* The plinth as its block is: titanium, the ring of light on top, its name and its lamp on the front. */
    private static void plinth(final GuiGraphics g, final Font font, final Colours c, final HoloMotion now,
                               final int middle, final int top) {
        final int left = middle - PLINTH_HALF;
        final int right = middle + PLINTH_HALF;
        g.fill(left + 6, top - 4, right - 6, top, c.plate());
        g.fill(left + 6, top - 4, right - 6, top - 3, c.plateLight());
        g.fill(left, top, right, top + PLINTH_FOOT - PLINTH_TOP, c.body());
        g.fill(left, top, right, top + 1, c.bodyLight());
        g.fill(left, top + 1, right, top + 2, c.bodyEdge());
        g.fill(middle - EMITTER_HALF, top - 3, middle + EMITTER_HALF, top - 1, faded(c.rule(), 0.55 + 0.45
                * now.pulse()));
        g.fill(middle - RING_HALF, top - 3, middle + RING_HALF, top - 2, c.emitter());
        g.fill(left + 3, top + 4, right - 3, top + 6, c.stripe());
        Draw.text(g, font, GameText.resolve(NAME), left + 5, top + 8, c.name());
        g.fill(right - 9, top + 9, right - 5, top + 13, c.lamp());
    }

    /* A colour with that much of its own strength left. */
    private static int faded(final int colour, final double share) {
        final int alpha = (int) Math.round((colour >>> ALPHA) * Math.clamp(share, 0.0, 1.0));
        return alpha << ALPHA | colour & ~(FULL << ALPHA);
    }

    /* Where across the emitter each mote rises, where in its rise it began and how bright it is. */
    private static float[][] motes() {
        final Random random = new Random(9);
        final float[][] out = new float[MOTES][];
        for (int i = 0; i < MOTES; i++) {
            out[i] = new float[] {random.nextFloat() * 2 - 1, random.nextFloat(), 0.5F + random.nextFloat() / 2};
        }
        return out;
    }

    /**
     * The frame's colours.
     *
     * @param light      the light the picture is made of
     * @param rule       the rules and the corners' marks
     * @param glint      what runs along the rules
     * @param plate      the plate on the plinth
     * @param plateLight its lit edge
     * @param body       the plinth's front
     * @param bodyLight  its lit edge
     * @param bodyEdge   the line under that
     * @param emitter    the dark of the emitter, inside its ring
     * @param stripe     the line of light along the front
     * @param name       its name
     * @param lamp       its lamp
     */
    private record Colours(int light, int rule, int glint, int plate, int plateLight, int body, int bodyLight,
                           int bodyEdge, int emitter, int stripe, int name, int lamp) {
    }
}

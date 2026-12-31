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
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * The hand Frames 12 is drawn with, Autopilot's own: panes white at their head that fall to a pale blue, a line along
 * the one in hand that goes from blue through violet to rose, buttons in the fade of blue to violet, and white cards
 * with a thin edge. In the system's dark mode the panes are dark and the line and the buttons stay.
 */
@PaletteHolder
final class AutopilotPen extends ShellPen {

    private final boolean dark;

    /** The room between a card's edge and the words in it. */
    static final float CARD_PAD = 5;

    /* How far a pane's shadow lies past it, across and down, and how dark it is. */
    private static final float SHADOW_X = 1.33F;
    private static final float SHADOW_Y = 3.33F;
    /* How far a button's fade goes to white under the pointer and to black pressed. */
    private static final double LIT = 0.14;
    private static final Palette<Marks> MARKS = Palettes.declare(JsComputers.MODID, "desktop/frames_12",
            new Marks(0xFF38D4FF, 0xFF2EB6F9, 0xFF346AE9, 0xFF305CE0, 0xFF34C7FC, 0xFF2490D8, 0xFF315FE2, 0xFF5A48D8,
                    0x44061028, 0xFFFFFFFF, 0xFF000000));

    AutopilotPen(final GuiGraphics g, final Font font, final boolean dark, @Nullable final List<Hit> hits,
                 final int mouseX, final int mouseY) {
        super(g, font, hits, mouseX, mouseY);
        this.dark = dark;
    }

    /** The colours it draws in, the system's dark mode in them. */
    AutopilotArt.Colours colours() {
        return AutopilotArt.colours(this.dark);
    }

    boolean dark() {
        return this.dark;
    }

    int ink() {
        return this.colours().ink();
    }

    int dim() {
        return this.colours().dim();
    }

    /** What is picked or pressed to go somewhere is written in. */
    int link() {
        return this.colours().later();
    }

    /** The ground of a row in hand. */
    int pale() {
        return this.colours().laterTile();
    }

    /** The line from blue through violet to rose. */
    void line(final float x, final float y, final float w, final float h) {
        final AutopilotArt.Colours c = this.colours();
        this.run(x, y, w / 2, h, c.fadeFrom(), c.fadeMid());
        this.run(x + w / 2, y, w / 2, h, c.fadeMid(), c.fadeTo());
    }

    /** A pane over the desktop: its shadow, its ground, its edge and the line along its head. */
    void pane(final float x, final float y, final float w, final float h) {
        this.rect(x + SHADOW_X, y + SHADOW_Y, w, h, MARKS.get().shadow());
        this.ground(x, y, w, h);
        this.frame(x, y, w, h, this.colours().paneEdge(), THIN);
        this.line(x, y, w, EDGE);
    }

    /** A pane's ground alone. */
    void ground(final float x, final float y, final float w, final float h) {
        this.fall(x, y, w, h, this.colours().pane(), this.colours().paneLow());
    }

    /** A thin rule across. */
    void rule(final float x, final float y, final float w) {
        this.rect(x, y, w, THIN, this.colours().line());
    }

    /** A white card, its edge bright where it is the one chosen. */
    void card(final float x, final float y, final float w, final float h, final boolean chosen) {
        this.rect(x, y, w, h, this.colours().card());
        this.frame(x, y, w, h, chosen ? this.chosen() : this.colours().paneEdge(), THIN);
    }

    /** The edge of what is chosen. */
    int chosen() {
        return PagePen.mix(this.link(), this.colours().card(), 0.45);
    }

    /** A row in hand: its pale ground and the bar down its left side. */
    void picked(final float x, final float y, final float w, final float h) {
        this.rect(x, y, w, h, this.pale());
        this.rect(x, y, EDGE, h, this.link());
    }

    /** A button and what it says: the one that is meant in the fade, any other white. */
    void button(final String id, final String label, final float x, final float y, final float w, final float h,
                final boolean meant, final Runnable pressed) {
        final boolean hot = this.over(x, y, w, h);
        this.buttonFace(x, y, w, h, meant, hot, false);
        this.textMid(this.cut(label, w - 4, SMALL), x + w / 2, y + h / 2 - 3.2F, meant ? this.colours().mineText()
                : this.ink(), SMALL);
        this.hit(id, x, y, w, h, pressed);
    }

    /** A button's face with nothing on it. */
    void buttonFace(final float x, final float y, final float w, final float h, final boolean meant,
                    final boolean hot, final boolean down) {
        final AutopilotArt.Colours c = this.colours();
        if (meant) {
            this.run(x, y, w, h, this.lit(c.mineFrom(), hot, down), this.lit(c.mineTo(), hot, down));
            return;
        }
        this.rect(x, y, w, h, hot || down ? c.laterTile() : c.card());
        this.frame(x, y, w, h, hot ? this.chosen() : c.paneEdge(), THIN);
    }

    /** How wide a button is that says {@code label}. */
    float buttonWide(final String label) {
        return this.wide(label, SMALL) + 14;
    }

    /** Autopilot's plane at a place that need not be whole. */
    void plane(final float x, final float y) {
        final GuiGraphics g = this.graphics();
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0F);
        AutopilotArt.plane(g, 0, 0);
        g.pose().popPose();
    }

    /** The system's mark, its four panes {@code side} across and {@code gap} apart. */
    void mark(final float x, final float y, final float side, final float gap) {
        final Marks c = MARKS.get();
        this.fall(x, y, side, side, c.first(), c.firstFoot());
        this.fall(x + side + gap, y, side, side, c.second(), c.secondFoot());
        this.fall(x, y + side + gap, side, side, c.third(), c.thirdFoot());
        this.fall(x + side + gap, y + side + gap, side, side, c.fourth(), c.fourthFoot());
    }

    /** A switch, on in the fade. */
    void flip(final float x, final float y, final float w, final float h, final boolean on) {
        final AutopilotArt.Colours c = this.colours();
        if (on) {
            this.run(x, y, w, h, c.mineFrom(), c.mineTo());
        } else {
            this.rect(x, y, w, h, c.paneEdge());
        }
        final float knob = h - 2 * EDGE;
        this.rect(on ? x + w - knob - EDGE : x + EDGE, y + EDGE, knob, knob, MARKS.get().handle());
    }

    /** A slider at {@code share} of its way, what is behind its handle in the line's colours. */
    void slider(final float x, final float y, final float w, final double share) {
        final float at = (float) (w * Math.clamp(share, 0.0, 1.0));
        this.rect(x, y, w, 2 * EDGE, this.colours().paneEdge());
        if (at > 0) {
            this.line(x, y, at, 2 * EDGE);
        }
        this.rect(x + at - 2, y - 3, 4, 8.67F, MARKS.get().handle());
        this.frame(x + at - 2, y - 3, 4, 8.67F, this.link(), THIN);
    }

    private int lit(final int colour, final boolean hot, final boolean down) {
        return down ? PagePen.mix(colour, MARKS.get().black(), LIT) : hot ? PagePen.mix(colour, MARKS.get().handle(),
                LIT) : colour;
    }

    /**
     * The system's mark and what is the same by day and by night.
     *
     * @param first      the mark's first pane at its head, and so each of the four
     * @param firstFoot  and at its foot
     * @param second     the one beside it
     * @param secondFoot its foot
     * @param third      the one under the first
     * @param thirdFoot  its foot
     * @param fourth     the last
     * @param fourthFoot its foot
     * @param shadow     a pane's shadow over the desktop
     * @param handle     the handle of a slider and of a switch
     * @param black      what a pressed button goes towards
     */
    record Marks(int first, int firstFoot, int second, int secondFoot, int third, int thirdFoot, int fourth,
                 int fourthFoot, int shadow, int handle, int black) {
    }
}

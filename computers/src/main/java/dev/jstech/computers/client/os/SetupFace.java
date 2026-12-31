/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

/** One system's way of drawing a setup that asks: its pages, its size and what a press on it does. */
abstract class SetupFace {

    private final SetupWizard wizard;
    private final IWindow window;
    private final TaskHits hits = new TaskHits();
    private OsSkin skin = OsSkin.fallback();
    private Font font;
    private int mouseX;
    private int mouseY;

    static final float SMALL = 0.85F;

    SetupFace(final SetupWizard wizard, final IWindow window) {
        this.wizard = wizard;
        this.window = window;
    }

    /** What the window does for the setup drawn in it. */
    interface IWindow {

        /** Asks for another folder. */
        void browse();

        /** Stops the copy under way, or puts the window away when there is none. */
        void cancel();

        void close();

        /** Opens the program, once it is there. */
        void launch();

        /** How much of the desktop a window may take, wide and tall. */
        int[] room();
    }

    abstract int width();

    abstract int height();

    abstract void draw(GuiGraphics g, int x, int y, int w, int h);

    /** What its window is called. */
    String title() {
        return GameText.resolve(SetupTexts.SETUP_OF.with(this.wizard.offer().name()));
    }

    /** Whether it takes the whole screen, as the setups of Frames 95 did, rather than a window of the system's. */
    boolean ownFrame() {
        return false;
    }

    /** A press that no button took, and the mouse moving and let go after it, for a face with something to drag. */
    void pressed(final double mx, final double my) {
    }

    void released(final double mx, final double my) {
    }

    void scrolled(final int rows) {
    }

    final void render(final GuiGraphics g, final Font with, final OsSkin wearing, final int x, final int y,
                      final int w, final int h, final int mx, final int my) {
        this.font = with;
        this.skin = wearing;
        this.mouseX = mx;
        this.mouseY = my;
        this.hits.clear();
        this.draw(g, x, y, w, h);
    }

    final SetupWizard wizard() {
        return this.wizard;
    }

    final IWindow window() {
        return this.window;
    }

    final TaskHits hits() {
        return this.hits;
    }

    final OsSkin skin() {
        return this.skin;
    }

    final Font font() {
        return this.font;
    }

    final int mouseX() {
        return this.mouseX;
    }

    final int mouseY() {
        return this.mouseY;
    }

    final boolean over(final int x, final int y, final int w, final int h) {
        return this.mouseX >= x && this.mouseX < x + w && this.mouseY >= y && this.mouseY < y + h;
    }

    final String words(final TextKey key) {
        return GameText.resolve(key);
    }

    final int smallW(final String text) {
        return (int) Math.ceil(this.font.width(text) * SMALL);
    }

    final void small(final GuiGraphics g, final String text, final int x, final int y, final int colour) {
        Draw.textScaled(g, this.font, text, x, y, colour, SMALL);
    }

    final void smallTo(final GuiGraphics g, final String text, final int right, final int y, final int colour) {
        this.small(g, text, right - this.smallW(text), y, colour);
    }

    final void middle(final GuiGraphics g, final String text, final int cx, final int y, final int colour,
                      final float scale) {
        Draw.textScaled(g, this.font, text, cx - (int) (this.font.width(text) * scale / 2), y, colour, scale);
    }

    final String cut(final String text, final int room) {
        return StartCascade.cut(this.font, text, room, SMALL);
    }

    /** Words in the lesser size, folded to {@code room}; answers how far down they went. */
    final int paragraph(final GuiGraphics g, final String text, final int x, final int y, final int room,
                        final int colour, final int pitch) {
        int ry = y;
        for (final String line : text.split("\n", -1)) {
            for (final FormattedText folded : this.font.getSplitter().splitLines(line,
                    Math.max(1, (int) (room / SMALL)), Style.EMPTY)) {
                this.small(g, folded.getString().strip(), x, ry, colour);
                ry += pitch;
            }
            if (line.isEmpty()) {
                ry += pitch;
            }
        }
        return ry;
    }

    /** A button of the system's own; one that is off takes no press. */
    final void button(final GuiGraphics g, final String id, final int x, final int y, final int w, final int h,
                      final TextKey word, final boolean enabled, final boolean primary, final Runnable run) {
        if (enabled) {
            this.skin.button(g, this.font, x, y, w, h, "", this.over(x, y, w, h), false, primary);
        } else {
            this.skin.deadButton(g, x, y, w, h);
        }
        final String said = StartCascade.cut(this.font, this.words(word), w - 4, 1.0F);
        Draw.text(g, this.font, said, x + (w - this.font.width(said)) / 2, y + (h - 7) / 2,
                enabled ? this.skin.buttonText(primary) : this.skin.dim());
        this.hits.add(id, x, y, w, h, enabled ? run : () -> { });
    }

    /** A program's picture {@code size} wide and tall, larger than it is drawn anywhere else on the desktop. */
    final void picture(final GuiGraphics g, final ResourceLocation program, final int x, final int y,
                       final int size) {
        larger(g, x, y, size, () -> ProgramIcons.draw(g, 0, 0, ProgramIcons.SIZE, ProgramIcons.SIZE, program,
                this.skin.iconSet()));
    }

    /** What {@code drawing} draws in a box the size of an icon at the origin, brought to {@code size} at that point. */
    static void larger(final GuiGraphics g, final int x, final int y, final int size, final Runnable drawing) {
        final float scale = size / (float) ProgramIcons.SIZE;
        g.pose().pushPose();
        g.pose().translate(x, y, 0F);
        g.pose().scale(scale, scale, 1F);
        drawing.run();
        g.pose().popPose();
    }

    /** The tick of a box or of a line that is done. */
    static void tick(final GuiGraphics g, final int x, final int y, final int colour) {
        g.fill(x, y + 2, x + 1, y + 4, colour);
        g.fill(x + 1, y + 3, x + 2, y + 5, colour);
        g.fill(x + 2, y + 2, x + 3, y + 4, colour);
        g.fill(x + 3, y + 1, x + 4, y + 3, colour);
        g.fill(x + 4, y, x + 5, y + 2, colour);
    }
}

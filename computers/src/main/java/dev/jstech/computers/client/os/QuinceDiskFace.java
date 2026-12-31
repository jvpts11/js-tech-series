/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.hardware.MemorySize;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * The window a program's disc opens on Quince OS X and what came after it: no setup at all, but the program, an arrow
 * and the Applications folder, and the program goes in when it is dragged onto the folder.
 */
@PaletteHolder
final class QuinceDiskFace extends SetupFace {

    private boolean carried;
    /* Where the window was drawn last, for the press and the let go that come between two frames. */
    private int left;
    private int top;

    private static final int W = 296;
    private static final int H = 165;
    private static final int PICTURE = 48;
    private static final int PROGRAM_X = 73;
    private static final int PICTURE_Y = 45;
    private static final int FOLDER_X = W - 73;
    private static final float HEADING = 1.33F;

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/setup_quince",
            new Colours(0xFFFDFDFD, 0xFFE4E9F0, 0xFF3A3A3A, 0xFF202020, 0xFF5A5A5A, 0xFF8AA4C4, 0xFFC02A2A, 0xFFD0D6DE,
                    0xFF3A7BD5, 0x553A7BD5));

    QuinceDiskFace(final SetupWizard wizard, final IWindow window) {
        super(wizard, window);
    }

    @Override
    int width() {
        return W;
    }

    @Override
    int height() {
        return H;
    }

    @Override
    void pressed(final double mx, final double my) {
        this.carried = this.ready() && within(mx, my, this.left + PROGRAM_X, this.top + PICTURE_Y);
    }

    @Override
    void released(final double mx, final double my) {
        if (this.carried && within(mx, my, this.left + FOLDER_X, this.top + PICTURE_Y)) {
            this.wizard().begin();
        }
        this.carried = false;
    }

    /** The middle of the program's picture and of the folder's, for a test to drag one onto the other. */
    int[] pictureAt(final boolean folder) {
        return new int[] {this.left + (folder ? FOLDER_X : PROGRAM_X), this.top + PICTURE_Y + PICTURE / 2};
    }

    @Override
    void draw(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        this.left = x;
        this.top = y;
        final Colours c = PALETTE.get();
        final String name = this.wizard().offer().name();
        g.fillGradient(x, y, x + w, y + h, c.paper(), c.paperFoot());
        this.middle(g, GameText.resolve(SetupWizardTexts.DRAG.with(name)), x + w / 2, y + 13, c.heading(), HEADING);
        final ResourceLocation id = ResourceLocation.parse(this.wizard().offer().programId());
        final boolean onFolder = this.carried && within(this.mouseX(), this.mouseY(), x + FOLDER_X, y + PICTURE_Y);
        if (onFolder) {
            Draw.blended(() -> g.fill(x + FOLDER_X - 30, y + PICTURE_Y - 4, x + FOLDER_X + 30, y + PICTURE_Y + 66,
                    c.under()));
        }
        this.picture(g, id, x + PROGRAM_X - PICTURE / 2, y + PICTURE_Y, PICTURE);
        larger(g, x + FOLDER_X - PICTURE / 2, y + PICTURE_Y, PICTURE, () -> FileIcons.draw(g, 0, 0,
                FileIcons.Kind.FOLDER, this.skin().iconSet()));
        this.middle(g, name, x + PROGRAM_X, y + 101, c.ink(), 1.0F);
        this.middle(g, this.words(SetupWizardTexts.APPLICATIONS), x + FOLDER_X, y + 101, c.ink(), 1.0F);
        this.drawArrow(g, x + w / 2 - 27, y + 63, c);
        this.drawWords(g, x, y, w, h, name, c);
        if (this.carried) {
            g.setColor(1F, 1F, 1F, 0.6F);
            Draw.blended(() -> this.picture(g, id, this.mouseX() - 16, this.mouseY() - 16, 32));
            g.setColor(1F, 1F, 1F, 1F);
        }
    }

    private void drawArrow(final GuiGraphics g, final int x, final int y, final Colours c) {
        g.fill(x, y + 8, x + 40, y + 16, c.arrow());
        for (int i = 0; i < 12; i++) {
            g.fill(x + 40 + i, y + i, x + 41 + i, y + 24 - i, c.arrow());
        }
    }

    /* The line at the foot: what it weighs, how far the copy is, or why it cannot go in. */
    private void drawWords(final GuiGraphics g, final int x, final int y, final int w, final int h, final String name,
                           final Colours c) {
        final String refusal = GameText.resolve(this.wizard().offer().refusal());
        final ProgramSpec spec = OsRegistry.getProgram(ResourceLocation.parse(this.wizard().offer().programId()));
        final String said = switch (this.wizard().page()) {
            case COPYING -> GameText.resolve(SetupWizardTexts.COPYING_TO.with(name, this.wizard().permille() / 10));
            case DONE -> GameText.resolve(SetupWizardTexts.IS_IN.with(name));
            case STOPPED -> CopyWords.end(this.wizard());
            default -> this.wizard().offer().installed() ? GameText.resolve(SetupWizardTexts.THERE_ALREADY.with(name))
                    : refusal.isEmpty() ? GameText.resolve(SetupWizardTexts.ONE_ITEM.with(MemorySize.ofMegabytes(
                    spec == null ? 0 : spec.minDiskMb()))) : refusal;
        };
        final boolean bad = this.wizard().page() == SetupWizard.Page.STOPPED
                || !refusal.isEmpty() && !this.wizard().offer().installed();
        this.paragraph(g, said, x + 9, y + h - (this.smallW(said) > w - 18 ? 20 : 12), w - 18, bad ? c.no() : c.dim(),
                9);
        if (this.wizard().page() == SetupWizard.Page.COPYING) {
            g.fill(x + 9, y + h - 21, x + w - 9, y + h - 16, c.slide());
            g.fill(x + 9, y + h - 21, x + 9 + (w - 18) * this.wizard().permille() / 1_000, y + h - 16, c.bar());
        }
    }

    private boolean ready() {
        return this.wizard().page() == SetupWizard.Page.WELCOME && this.wizard().offer().refusal().isEmpty()
                && !this.wizard().offer().installed();
    }

    private static boolean within(final double mx, final double my, final int cx, final int y) {
        return mx >= cx - 30 && mx < cx + 30 && my >= y - 4 && my < y + 66;
    }

    /**
     * Its colours: the paper from top to foot, the heading, the names, the line at the foot, the arrow, a refusal, the
     * copy's bar and what it slides in, and what lights under a folder about to take the program.
     */
    private record Colours(int paper, int paperFoot, int heading, int ink, int dim, int arrow, int no, int slide,
                           int bar, int under) {
    }
}

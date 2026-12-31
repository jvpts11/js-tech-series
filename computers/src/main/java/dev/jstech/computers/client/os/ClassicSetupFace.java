/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.TextWall;
import dev.jstech.computers.hardware.MemorySize;
import dev.jstech.computers.os.install.PartSetup;
import dev.jstech.computers.os.parts.ProgramPart;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * A setup of Frames 95's day: the screen goes blue, darker downwards, with the program's name across its top, and a
 * dialog in the middle asks its way through, a picture of the box and its floppies at its side.
 */
@PaletteHolder
final class ClassicSetupFace extends SetupFace {

    private int scroll;

    private static final int W = 368;
    private static final int H = 235;
    private static final int BUTTON_W = 61;
    private static final int BUTTON_H = 17;
    private static final int ROW_H = 13;
    private static final int LIST_ROWS = 4;
    private static final int PITCH = 10;
    private static final float NAME = 3.0F;

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/setup_classic",
            new Colours(0xFF0000FF, 0xFF0000A0, 0xFF000010, 0xFFFFFFFF, 0xFF000000, 0xFF000080, 0xFFFFFFFF, 0xFF0A8A8A,
                    0xFF004A5A, 0xFF1C1C24, 0xFFC0C0C8, 0xFFF4F4EC, 0xFF8A8AC0, 0xFF000080, 0xFFFFFFFF, 0xFF808080,
                    0xFFFFFFFF, 0xFF808080));

    ClassicSetupFace(final SetupWizard wizard, final IWindow window) {
        super(wizard, window);
    }

    @Override
    int width() {
        return this.window().room()[0];
    }

    @Override
    int height() {
        return this.window().room()[1];
    }

    @Override
    boolean ownFrame() {
        return true;
    }

    @Override
    void scrolled(final int rows) {
        this.scroll = Math.max(0, Math.min(this.wizard().parts().size() - LIST_ROWS, this.scroll + rows));
    }

    @Override
    void draw(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final Colours c = PALETTE.get();
        final int half = h * 55 / 100;
        g.fillGradient(x, y, x + w, y + half, c.skyTop(), c.skyMiddle());
        g.fillGradient(x, y + half, x + w, y + h, c.skyMiddle(), c.skyFoot());
        final String name = this.wizard().offer().name();
        // The name stood out of the blue by a black copy of itself behind it, as the setups of the day wrote it.
        final float scale = Math.min(NAME, (w - 30) / (float) Math.max(1, this.font().width(name)));
        Draw.textScaled(g, this.font(), name, x + 15, y + 14, c.nameBehind(), scale);
        Draw.textScaled(g, this.font(), name, x + 13, y + 12, c.name(), scale);
        final int dw = Math.min(W, w - 8);
        final int dh = Math.min(H, h - 8);
        final int dx = x + (w - dw) / 2;
        final int dy = y + Math.max(4, Math.min(h - dh - 4, 61));
        this.skin().windowFrame(g, dx, dy, dw, dh);
        g.fill(dx + 2, dy + 2, dx + dw - 2, dy + 16, c.title());
        final TextKey title = switch (this.wizard().page()) {
            case WELCOME -> SetupWizardTexts.WELCOME;
            case PARTS -> SetupWizardTexts.SELECT_COMPONENTS;
            case COPYING -> SetupTexts.SETUP;
            case DONE -> SetupWizardTexts.COMPLETE;
            case STOPPED -> SetupWizardTexts.STOPPED;
        };
        Draw.text(g, this.font(), this.words(title), dx + 6, dy + 5, c.titleInk());
        this.skin().button(g, this.font(), dx + dw - 16, dy + 4, 12, 10, "x", false, false, false);
        this.hits().add("close", dx + dw - 16, dy + 4, 12, 10, () -> this.window().cancel());
        switch (this.wizard().page()) {
            case WELCOME -> this.drawWelcome(g, dx, dy, dw, dh, c);
            case PARTS -> this.drawParts(g, dx, dy, dw, dh, c);
            case COPYING -> this.drawCopying(g, dx, dy, dw, dh, c);
            default -> this.drawEnd(g, dx, dy, dw, dh, c);
        }
    }

    private void drawWelcome(final GuiGraphics g, final int x, final int y, final int w, final int h,
                             final Colours c) {
        this.drawPicture(g, x + 12, y + 28, 100, h - 68, c);
        final String name = this.wizard().offer().name();
        final boolean refused = !this.wizard().offer().refusal().isEmpty();
        this.paragraph(g, refused ? GameText.resolve(this.wizard().offer().refusal())
                : GameText.resolve(this.wizard().offer().installed() ? SetupWizardTexts.CHANGE_95.with(name)
                : SetupWizardTexts.WELCOME_95.with(name, name)), x + 125, y + 32, w - 137, this.skin().text(), PITCH);
        this.foot(g, x, y, w, h, c);
        this.button(g, "next", x + w - 9 - 2 * BUTTON_W - 7, y + h - 24, BUTTON_W, BUTTON_H, SetupWizardTexts.NEXT,
                !refused, true, () -> this.wizard().turnTo(SetupWizard.Page.PARTS));
        this.button(g, "cancel", x + w - 9 - BUTTON_W, y + h - 24, BUTTON_W, BUTTON_H, SetupTexts.CANCEL, true, false,
                () -> this.window().cancel());
    }

    private void drawParts(final GuiGraphics g, final int x, final int y, final int w, final int h, final Colours c) {
        final int ink = this.skin().text();
        this.drawPicture(g, x + 12, y + 28, 73, h - 68, c);
        final int tx = x + 96;
        final int right = x + w - 12;
        this.paragraph(g, this.words(SetupWizardTexts.SELECT_95), tx, y + 27, right - tx, ink, 9);
        this.small(g, this.words(SetupWizardTexts.COMPONENTS), tx, y + 51, ink);
        this.drawList(g, tx, y + 60, right - tx, LIST_ROWS * ROW_H + 6, c);
        this.small(g, this.words(SetupWizardTexts.DESCRIPTION), tx, y + 122, ink);
        this.skin().panel(g, tx, y + 130, right - tx, 28);
        final ProgramPart lit = this.wizard().lit();
        if (lit != null) {
            final String why = GameText.resolve(this.wizard().refusalOf(lit));
            TextWall.paragraph(g, this.font(), why.isEmpty() ? this.words(lit.about()) : why, tx + 5, y + 133,
                    right - tx - 10, ink);
        }
        this.small(g, this.words(SetupWizardTexts.DESTINATION), tx, y + 165, ink);
        final int fx = tx + this.smallW(this.words(SetupWizardTexts.DESTINATION)) + 6;
        this.small(g, this.cut(this.wizard().folder(), right - 66 - fx), fx, y + 165, ink);
        this.button(g, "browse", right - 61, y + 161, 61, 14, SetupWizardTexts.BROWSE,
                !this.wizard().offer().installed(), false, () -> this.window().browse());
        this.small(g, this.words(SetupWizardTexts.SPACE_REQUIRED), tx, y + 180, ink);
        this.small(g, GameText.resolve(SetupWizardTexts.KB.with(this.wizard().addedKb())), tx + 78, y + 180, ink);
        this.small(g, this.words(SetupWizardTexts.SPACE_AVAILABLE), tx, y + 189, ink);
        this.small(g, MemorySize.ofMegabytes(this.wizard().offer().freeMb()), tx + 78, y + 189, ink);
        this.foot(g, x, y, w, h, c);
        final int by = y + h - 24;
        this.button(g, "back", x + w - 16 - 3 * BUTTON_W, by, BUTTON_W, BUTTON_H, SetupWizardTexts.BACK, true, false,
                () -> this.wizard().turnTo(SetupWizard.Page.WELCOME));
        this.button(g, "next", x + w - 16 - 2 * BUTTON_W, by, BUTTON_W, BUTTON_H, SetupWizardTexts.NEXT,
                this.wizard().ready(), true, () -> this.wizard().begin());
        this.button(g, "cancel", x + w - 9 - BUTTON_W, by, BUTTON_W, BUTTON_H, SetupTexts.CANCEL, true, false,
                () -> this.window().cancel());
    }

    private void drawList(final GuiGraphics g, final int x, final int y, final int w, final int h, final Colours c) {
        this.skin().field(g, x, y, w, h, false);
        final List<ProgramPart> parts = this.wizard().parts();
        final boolean more = parts.size() > LIST_ROWS;
        this.scrolled(0);
        final int right = x + w - (more ? 13 : 3);
        for (int i = 0; i < Math.min(LIST_ROWS, parts.size()); i++) {
            final ProgramPart part = parts.get(i + this.scroll);
            final int ry = y + 3 + i * ROW_H;
            final boolean lit = part.equals(this.wizard().lit());
            if (lit) {
                g.fill(x + 2, ry, right, ry + ROW_H - 1, c.picked());
            }
            final int ink = lit ? c.pickedInk() : this.wizard().refusalOf(part).isEmpty() ? this.skin().text()
                    : this.skin().dim();
            final int deep = part.parent().isEmpty() ? 0 : 10;
            g.fill(x + 5 + deep, ry + 2, x + 13 + deep, ry + 10, c.name());
            Draw.outline(g, x + 5 + deep, ry + 2, 8, 8, lit ? c.slide() : c.nameBehind());
            if (this.wizard().has(part)) {
                tick(g, x + 7 + deep, ry + 4, c.nameBehind());
            }
            final int kb = PartSetup.sizeKb(part);
            final String size = kb == 0 ? "" : GameText.resolve(SetupWizardTexts.KB.with(kb));
            this.smallTo(g, size, right - 5, ry + 3, ink);
            this.small(g, this.cut(this.words(part.name()), right - 10 - this.smallW(size) - x - 18 - deep),
                    x + 18 + deep, ry + 3, ink);
            this.hits().add("line:" + part.id(), x + 14 + deep, ry, right - x - 14 - deep, ROW_H - 1,
                    () -> this.wizard().light(part));
            this.hits().add("part:" + part.id(), x + 3 + deep, ry, 12, ROW_H - 1, () -> this.wizard().toggle(part));
        }
        if (more) {
            final int bar = h - 4;
            final int thumb = Math.max(10, bar * LIST_ROWS / parts.size());
            final int at = (bar - thumb) * this.scroll / (parts.size() - LIST_ROWS);
            g.fill(x + w - 12, y + 2, x + w - 2, y + 2 + bar, c.slide());
            this.skin().button(g, this.font(), x + w - 12, y + 2 + at, 10, thumb, "", false, false, false);
            this.hits().add("bar:up", x + w - 12, y + 2, 10, at, () -> this.scrolled(-1));
            this.hits().add("bar:down", x + w - 12, y + 2 + at + thumb, 10, bar - at - thumb, () -> this.scrolled(1));
            ScrollGrips.upright(g, x + w - 12, y + 2, 10, bar, y + 2 + at, thumb, parts.size() - LIST_ROWS,
                    to -> this.scroll = to);
        }
    }

    private void drawCopying(final GuiGraphics g, final int x, final int y, final int w, final int h,
                             final Colours c) {
        this.drawPicture(g, x + 12, y + 28, 73, h - 68, c);
        final int tx = x + 96;
        final int right = x + w - 12;
        this.small(g, GameText.resolve(SetupWizardTexts.INSTALLING.with(this.wizard().offer().name())), tx, y + 32,
                this.skin().text());
        this.small(g, this.cut(CopyWords.now(this.wizard()), right - tx), tx, y + 50, this.skin().text());
        this.skin().field(g, tx, y + 64, right - tx, 15, false);
        final int wide = (right - tx - 4) * this.wizard().permille() / 1_000;
        g.fill(tx + 2, y + 66, tx + 2 + wide, y + 77, c.picked());
        final String percent = this.wizard().permille() / 10 + "%";
        this.middle(g, percent, (tx + right) / 2, y + 69, wide > (right - tx) / 2 + 6 ? c.pickedInk()
                : this.skin().text(), SMALL);
        this.small(g, CopyWords.amount(this.wizard()), tx, y + 86, this.skin().text());
        this.foot(g, x, y, w, h, c);
        this.button(g, "cancel", x + w - 9 - BUTTON_W, y + h - 24, BUTTON_W, BUTTON_H, SetupTexts.CANCEL, true, false,
                () -> this.window().cancel());
    }

    private void drawEnd(final GuiGraphics g, final int x, final int y, final int w, final int h, final Colours c) {
        this.drawPicture(g, x + 12, y + 28, 100, h - 68, c);
        this.paragraph(g, CopyWords.end(this.wizard()), x + 125, y + 32, w - 137, this.skin().text(), PITCH);
        this.foot(g, x, y, w, h, c);
        this.button(g, "finish", x + w - 9 - BUTTON_W, y + h - 24, BUTTON_W, BUTTON_H, SetupWizardTexts.FINISH, true,
                true, () -> this.window().close());
    }

    private void foot(final GuiGraphics g, final int x, final int y, final int w, final int h, final Colours c) {
        g.fill(x + 9, y + h - 32, x + w - 9, y + h - 31, c.rule());
        g.fill(x + 9, y + h - 31, x + w - 9, y + h - 30, c.ruleLight());
    }

    /* The picture every one of these setups had beside its words: the program over its floppies, on teal. */
    private void drawPicture(final GuiGraphics g, final int x, final int y, final int w, final int h,
                             final Colours c) {
        this.skin().field(g, x - 1, y - 1, w + 2, h + 2, false);
        g.fillGradient(x, y, x + w, y + h, c.teal(), c.tealFoot());
        this.picture(g, ResourceLocation.parse(this.wizard().offer().programId()), x + (w - 48) / 2, y + 12, 48);
        for (int i = 0; i < 3; i++) {
            final int fx = x + w / 2 - 24 + i * 9;
            final int fy = y + h - 50 + i * 7;
            g.fill(fx, fy, fx + 30, fy + 30, c.floppy());
            Draw.outline(g, fx, fy, 30, 30, c.nameBehind());
            g.fill(fx + 6, fy + 1, fx + 23, fy + 10, c.shutter());
            g.fill(fx + 17, fy + 2, fx + 21, fy + 9, c.floppy());
            g.fill(fx + 4, fy + 14, fx + 26, fy + 29, c.paper());
            for (int line = 0; line < 3; line++) {
                g.fill(fx + 6, fy + 17 + line * 4, fx + 24, fy + 18 + line * 4, c.lines());
            }
        }
    }

    /**
     * Its colours: the blue behind it from the top, through the middle, to the foot, the program's name and the black
     * behind it, the dialog's title and its words, the teal of the picture from top to foot, a floppy with its shutter,
     * its label and the lines on it, the part picked and its words, the rule over the buttons and the light under it,
     * and the scroll bar's slide.
     */
    private record Colours(int skyTop, int skyMiddle, int skyFoot, int name, int nameBehind, int title, int titleInk,
                           int teal, int tealFoot, int floppy, int shutter, int paper, int lines, int picked,
                           int pickedInk, int rule, int ruleLight, int slide) {
    }
}

/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.MachinePowerPayload;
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
import net.minecraft.resources.ResourceLocation;

/**
 * Frames 95's own Shut Down: the screen greyed with a black checkerboard, and a dialog that asks which of four it is to
 * be, by radio button, answered with Yes, No or Help. Each choice reaches the machine: off, started again, started
 * again in MC-DOS mode (at the prompt until {@code win}), or the programs closed for another user.
 */
@PaletteHolder
@TextHolder
final class Frames95ShutDown {

    private int choice;
    /* How wide the dialog was drawn last, for its longest choice to stand inside it in any language. */
    private int width = W;

    private static final int W = 285;
    private static final int WORDS_X = 45;
    private static final int CHOICE_X = 14;
    private static final int EDGE = 10;
    private static final int H = 112;
    private static final int TITLE_H = 14;
    private static final int ROW = 12;
    private static final int BUTTON_W = 40;
    private static final int BUTTON_H = 13;
    private static final ResourceLocation DITHER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/frames95/shut_down_dither.png");
    private static final int DITHER_TILE = 16;
    private static final float INTO_A_DOT = 0.01F;
    /** The radio buttons' colours, as the approved picture draws them. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "desktop/frames_95_shut_down",
            new Colours(0xFFFFFFFF, 0xFF808080, 0xFF000000));

    private static final TextKey TITLE = TextKey.of("jsc.desktop.frames_95.shut_down.title", "Shut Down Frames");
    private static final TextKey ASK = TextKey.of("jsc.desktop.frames_95.shut_down.ask", "Are you sure you want to:");
    private static final TextKey SHUT_DOWN = TextKey.of("jsc.desktop.frames_95.shut_down.shut_down",
            "Shut down the computer?");
    private static final TextKey RESTART = TextKey.of("jsc.desktop.frames_95.shut_down.restart",
            "Restart the computer?");
    private static final TextKey RESTART_DOS = TextKey.of("jsc.desktop.frames_95.shut_down.restart_dos",
            "Restart the computer in MC-DOS mode?");
    private static final TextKey LOG_ON = TextKey.of("jsc.desktop.frames_95.shut_down.log_on",
            "Close all programs and log on as a different user?");
    private static final TextKey YES = TextKey.of("jsc.desktop.frames_95.shut_down.yes", "Yes");
    private static final TextKey NO = TextKey.of("jsc.desktop.frames_95.shut_down.no", "No");
    private static final TextKey HELP = TextKey.of("jsc.desktop.frames_95.shut_down.help", "Help");
    /* The four choices top to bottom, each with what it asks of the machine. */
    private static final List<Choice> CHOICES = List.of(new Choice(SHUT_DOWN, MachinePowerPayload.ACTION_SHUTDOWN),
            new Choice(RESTART, MachinePowerPayload.ACTION_RESTART),
            new Choice(RESTART_DOS, MachinePowerPayload.ACTION_RESTART_DOS),
            new Choice(LOG_ON, MachinePowerPayload.ACTION_LOG_OFF));

    /** Starts on the first choice, as the dialog always opened. */
    void reset() {
        choice = 0;
    }

    /** Draws the checkerboard over the desktop {@code sw} by {@code sh}, and the dialog centred on it. */
    void render(final GuiGraphics g, final Font font, final OsSkin skin, final int sw, final int sh,
                final int mouseX, final int mouseY) {
        /*
         * A hair into the picture's dots: on their very edges the two triangles of the rectangle did not agree on which
         * dot a pixel falls in, and the checkerboard had a line of missing dots from one corner to the other.
         */
        Draw.blended(() -> g.blit(DITHER, 0, 0, INTO_A_DOT, INTO_A_DOT, sw, sh, DITHER_TILE, DITHER_TILE));
        width = W;
        for (final Choice one : CHOICES) {
            width = Math.max(width, WORDS_X + CHOICE_X + font.width(GameText.resolve(one.words())) + EDGE);
        }
        final int x = (sw - width) / 2;
        final int y = (sh - H) / 2;
        skin.windowFrame(g, x, y, width, H);
        skin.titleBar(g, x, y, width, TITLE_H);
        Draw.text(g, font, GameText.resolve(TITLE), x + 6, y + 4, skin.titleText());
        skin.button(g, font, x + width - 14, y + 3, 10, 9, "x", false, false, false);
        ProgramIcons.draw(g, x + 12, y + TITLE_H + 10, 16, 16, ResourceLocation.fromNamespaceAndPath(
                JsComputers.MODID, "this_pc"), skin.iconSet());
        final int tx = x + WORDS_X;
        final int top = y + TITLE_H + 6;
        Draw.text(g, font, GameText.resolve(ASK), tx, top, skin.text());
        final Colours c = PALETTE.get();
        for (int i = 0; i < CHOICES.size(); i++) {
            final int ry = top + 13 + i * ROW;
            radio(g, c, tx + 2, ry, i == choice);
            Draw.text(g, font, GameText.resolve(CHOICES.get(i).words()), tx + CHOICE_X, ry + 1, skin.text());
        }
        final int by = y + H - BUTTON_H - 5;
        skin.button(g, font, tx + 10, by, BUTTON_W, BUTTON_H, GameText.resolve(YES), hit(mouseX, mouseY, tx + 10, by),
                false, true);
        skin.button(g, font, tx + 54, by, BUTTON_W, BUTTON_H, GameText.resolve(NO), hit(mouseX, mouseY, tx + 54, by),
                false, false);
        skin.button(g, font, tx + 98, by, BUTTON_W, BUTTON_H, GameText.resolve(HELP),
                hit(mouseX, mouseY, tx + 98, by), false, false);
    }

    /**
     * A click on the dialog: a radio picks, Yes answers with it, No and the cross think again, Help opens the help.
     * Returns what the machine is asked to do, {@link Answer#NONE} to keep asking, or {@link Answer#CLOSE}.
     */
    Answer click(final DesktopState desktop, final double mx, final double my, final int sw, final int sh) {
        final int x = (sw - width) / 2;
        final int y = (sh - H) / 2;
        final int tx = x + WORDS_X;
        final int top = y + TITLE_H + 6;
        for (int i = 0; i < CHOICES.size(); i++) {
            final int ry = top + 13 + i * ROW;
            if (mx >= tx && mx < x + width - 6 && my >= ry && my < ry + ROW) {
                choice = i;
                return Answer.NONE;
            }
        }
        final int by = y + H - BUTTON_H - 5;
        if (hit(mx, my, tx + 10, by)) {
            return Answer.YES;
        }
        if (hit(mx, my, tx + 98, by)) {
            desktop.opener().startProgram("help_viewer");
            return Answer.CLOSE;
        }
        if (hit(mx, my, tx + 54, by)
                || mx >= x + width - 14 && mx < x + width - 4 && my >= y + 3 && my < y + 12) {
            return Answer.CLOSE;
        }
        return Answer.NONE;
    }

    /** Moves the choice with the arrow keys, as the radio group took them. */
    void move(final int by) {
        choice = Math.floorMod(choice + by, CHOICES.size());
    }

    /** What the chosen radio asks of the machine. */
    int action() {
        return CHOICES.get(choice).action();
    }

    private static boolean hit(final double mx, final double my, final int bx, final int by) {
        return mx >= bx && mx < bx + BUTTON_W && my >= by && my < by + BUTTON_H;
    }

    /* A radio button, sunk into the face, its dot dark when it is the one chosen. */
    private static void radio(final GuiGraphics g, final Colours c, final int x, final int y, final boolean on) {
        g.fill(x + 2, y, x + 8, y + 10, c.well());
        g.fill(x, y + 2, x + 10, y + 8, c.well());
        g.fill(x + 2, y, x + 8, y + 1, c.rim());
        g.fill(x, y + 2, x + 1, y + 8, c.rim());
        g.fill(x + 1, y + 1, x + 2, y + 2, c.rim());
        if (on) {
            g.fill(x + 3, y + 4, x + 7, y + 6, c.dot());
            g.fill(x + 4, y + 3, x + 6, y + 7, c.dot());
        }
    }

    /** What a click on the dialog came to. */
    enum Answer {
        /** Nothing yet: a radio was picked, or the click fell on the face. */
        NONE,
        /** Yes: the machine does what the chosen radio says. */
        YES,
        /** No, the cross or Help: the dialog goes away and the machine carries on. */
        CLOSE
    }

    /** One of the four, with what it asks of the machine. */
    private record Choice(TextKey words, int action) {
    }

    /** The radio buttons' colours, as the palette names them. */
    private record Colours(int well, int rim, int dot) {
    }
}

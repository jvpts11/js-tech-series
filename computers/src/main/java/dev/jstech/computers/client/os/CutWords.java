/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;

/**
 * Words drawn in the room a table has for them, those that do not fit cut there and kept whole, with their place, for
 * the tooltip that says them under the cursor. Filled again each frame by the window that draws them.
 */
final class CutWords {

    private final List<Cut> cuts = new ArrayList<>();

    /* A line of text's height, and what is taken above and under it so the cursor need not be on the letters. */
    private static final int LINE_H = 8;
    private static final int AROUND = 2;

    /** Forgets the last frame's, as a window starts to draw again. */
    void clear() {
        cuts.clear();
    }

    /** Draws {@code words} at {@code x, y} in the {@code width} they have. */
    void draw(final GuiGraphics g, final Font font, final String words, final int x, final int y, final int width,
              final int color) {
        final String fits = fitted(font, words, width);
        Draw.text(g, font, fits, x, y, color);
        kept(fits, words, x, y, width);
    }

    /** The same at the small scale, in as many pixels. */
    void small(final GuiGraphics g, final Font font, final String words, final int x, final int y, final int width,
               final int color) {
        final String fits = fitted(font, words, Texts.smallFits(width));
        Texts.small(g, font, fits, x, y, color);
        kept(fits, words, x, y, width);
    }

    /** Says the whole of the words cut under the cursor in a tooltip, and whether there were any. */
    boolean tooltip(final GuiGraphics g, final Font font, final int mouseX, final int mouseY) {
        final String words = at(mouseX, mouseY);
        if (words.isEmpty()) {
            return false;
        }
        g.renderTooltip(font, Component.literal(words), mouseX, mouseY);
        return true;
    }

    /** {@code words} over as many lines as they take in {@code width} of the font's pixels, broken between words. */
    static List<String> lines(final Font font, final String words, final int width) {
        return font.getSplitter().splitLines(words, Math.max(1, width), Style.EMPTY).stream()
                .map(FormattedText::getString).toList();
    }

    /** The whole of the words cut under the cursor, or empty where none are. */
    String at(final double mouseX, final double mouseY) {
        for (final Cut cut : cuts) {
            if (mouseX >= cut.x() && mouseX < cut.x() + cut.w() && mouseY >= cut.y()
                    && mouseY < cut.y() + cut.h()) {
                return cut.words();
            }
        }
        return "";
    }

    /* No room at all shows nothing rather than two dots standing over what is beside it. */
    private static String fitted(final Font font, final String words, final int width) {
        final String fits = Texts.clip(font, words, width);
        return font.width(fits) <= Math.max(0, width) ? fits : "";
    }

    private void kept(final String fits, final String words, final int x, final int y, final int width) {
        if (!fits.equals(words)) {
            cuts.add(new Cut(x, y - AROUND, Math.max(1, width), LINE_H + 2 * AROUND, words));
        }
    }

    /* Words cut to fit: where they are on the screen, and the whole of them. */
    private record Cut(int x, int y, int w, int h, String words) {
    }
}

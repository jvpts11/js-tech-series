/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.component;

import dev.jstech.core.client.gui.logic.TextEditState;
import dev.jstech.core.gui.TextScreen;
import java.util.function.IntPredicate;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.ApiStatus;

/**
 * A line typed in a field somebody draws by hand, on a page made to look like a system of its own: the letters, the
 * caret and what is selected, answering to every key a {@link TextField} answers to ({@link TextKeys}). The page draws
 * the field; the line is drawn in it by {@link #draw}, or put among the page's letters by {@link #put} where the page is
 * a screen of letters.
 */
@ApiStatus.Experimental
public final class TypedText {

    private final TextEditState state;
    private final IntPredicate allowed;
    private static final long BLINK_MS = 500L;

    /** A line of at most {@code most} letters. */
    public TypedText(final int most) {
        this(most, letter -> true);
    }

    /** A line of at most {@code most} letters that takes only those {@code allowed} is so for, pasted ones too. */
    public TypedText(final int most, final IntPredicate allowed) {
        this.state = new TextEditState(most);
        this.allowed = allowed;
    }

    /** The line something else keeps, as a browser's engine keeps its address: typed into and drawn here all the same. */
    public TypedText(final TextEditState kept) {
        this.state = kept;
        this.allowed = letter -> true;
    }

    /** What is typed. */
    public String text() {
        return this.state.edit();
    }

    /** Puts {@code words} in it, the caret after them. */
    public void set(final String words) {
        this.state.sync(words);
    }

    /** Puts {@code words} in it as somebody else is typing them, the caret beside the letters it was beside. */
    public void follow(final String words) {
        if (!words.equals(this.state.edit())) {
            this.state.follow(words);
        }
    }

    public void clear() {
        this.set("");
    }

    public boolean isEmpty() {
        return this.state.edit().isEmpty();
    }

    public int length() {
        return this.state.edit().length();
    }

    /** Writes a letter over what is selected, or at the caret; false for one that is no letter or finds no room. */
    public boolean type(final char c) {
        return this.allowed.test(c) && TextKeys.typed(this.state, c);
    }

    /** Does what a key does to a line; false for one that is not a line's, as Enter and Escape are not. */
    public boolean press(final int key, final int modifiers) {
        return this.pressed(key, modifiers, true);
    }

    /** The same for a line whose letters are hidden, which never go to the clipboard. */
    public boolean pressHidden(final int key, final int modifiers) {
        return this.pressed(key, modifiers, false);
    }

    /**
     * Draws it from {@code x} in {@code width}, the stretch with the caret in it when it is longer: what is selected
     * lit, and the caret while {@code caret} is so.
     */
    public void draw(final GuiGraphics g, final Font font, final int x, final int y, final int width, final int ink,
                     final boolean caret) {
        this.draw(new OfFont(g, font), this.state.edit(), x, y, width, ink, caret);
    }

    /** The same in letters {@code size} of the font's own, as {@link Texts#SMALL} are. */
    public void draw(final GuiGraphics g, final Font font, final float x, final float y, final float width,
                     final float size, final int ink, final boolean caret) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0F);
        g.pose().scale(size, size, 1.0F);
        this.draw(new OfFont(g, font), this.state.edit(), 0, 0, (int) (width / size), ink, caret);
        g.pose().popPose();
    }

    /** Whether a caret that comes and goes, as one in a field does, is there now. */
    public static boolean blinks() {
        return Util.getMillis() / BLINK_MS % 2 == 0;
    }

    /** The same with a mark for each letter, as a password is typed. */
    public void drawHidden(final GuiGraphics g, final Font font, final char mark, final int x, final int y,
                           final int width, final int ink, final boolean caret) {
        this.draw(new OfFont(g, font), String.valueOf(mark).repeat(this.length()), x, y, width, ink, caret);
    }

    /**
     * Writes it on a screen of letters from {@code column} of {@code row}, in {@code width} of them, the stretch with
     * the caret in it when it is longer. What is selected and the caret are in reverse, as such a screen shows them.
     */
    public void put(final TextScreen screen, final int column, final int row, final int width, final int ink,
                    final boolean caret) {
        final String words = this.state.edit();
        final int at = this.state.caret();
        final int from = Math.max(0, at - width + 1);
        for (int i = from; i < from + width && i <= words.length(); i++) {
            final boolean lit = caret && i == at || this.state.hasSelection() && i >= this.state.selectionStart()
                    && i < this.state.selectionEnd();
            if (i == words.length() && !lit) {
                return;
            }
            final int ground = screen.ground(column + i - from, row);
            screen.put(column + i - from, row, i == words.length() ? " " : words.substring(i, i + 1),
                    lit ? ground : ink, lit ? ink : ground);
        }
    }

    /** Draws it with letters that are not the game's own, as a console's are. */
    public void draw(final ILetters letters, final int x, final int y, final int width, final int ink,
                     final boolean caret) {
        this.draw(letters, this.state.edit(), x, y, width, ink, caret);
    }

    private boolean pressed(final int key, final int modifiers, final boolean copies) {
        final boolean taken = TextKeys.pressed(this.state, key, modifiers, copies);
        if (taken) {
            final StringBuilder kept = new StringBuilder();
            this.state.edit().chars().filter(this.allowed).forEach(letter -> kept.append((char) letter));
            this.follow(kept.toString());
        }
        return taken;
    }

    private void draw(final ILetters letters, final String words, final int x, final int y, final int width,
                      final int ink, final boolean caret) {
        final int at = this.state.caret();
        final int room = width - 2;
        int from = 0;
        while (from < at && letters.width(words.substring(from, at)) > room) {
            from++;
        }
        int to = words.length();
        while (to > at && letters.width(words.substring(from, to)) > room) {
            to--;
        }
        if (this.state.hasSelection()) {
            final int first = Math.max(from, this.state.selectionStart());
            final int last = Math.min(to, this.state.selectionEnd());
            if (last > first) {
                final int left = letters.width(words.substring(from, first));
                letters.light(x + left, y, letters.width(words.substring(from, last)) - left,
                        ComponentPalette.get().selection());
            }
        }
        letters.write(words.substring(from, to), x, y, ink);
        if (caret) {
            letters.caret(x + letters.width(words.substring(from, at)), y, ink);
        }
    }

    /** Letters a line is drawn with. */
    public interface ILetters {

        /** How wide {@code words} come out. */
        int width(String words);

        void write(String words, int x, int y, int ink);

        /** Fills a stretch as tall as a line, under what is selected. */
        void light(int x, int y, int width, int colour);

        /** Draws the caret at {@code x}: a thin line before the next letter, unless these have one of their own. */
        default void caret(final int x, final int y, final int ink) {
            this.light(x, y, 1, ink);
        }
    }

    /* The game's own letters. */
    private record OfFont(GuiGraphics graphics, Font font) implements ILetters {

        @Override
        public int width(final String words) {
            return this.font.width(words);
        }

        @Override
        public void write(final String words, final int x, final int y, final int ink) {
            Draw.text(this.graphics, this.font, words, x, y, ink);
        }

        @Override
        public void light(final int x, final int y, final int width, final int colour) {
            this.graphics.fill(x, y - 1, x + width, y + 8, colour);
        }
    }
}

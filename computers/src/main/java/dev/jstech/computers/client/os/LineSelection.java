/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The keys every text field answers to, for the fields a program draws itself and types into at their end: Ctrl+A
 * selects the whole text, which what is typed or pasted next takes the place of and Backspace or Delete empties;
 * Ctrl+C copies the text, Ctrl+X cuts it, Ctrl+V types in what was copied.
 *
 * <p>A program keeps one of these for all its fields, since only the field with the typing can be selected. It hands
 * each key and letter over with the text as it stands and gets the text back as it now is, so it works the same over
 * whatever a program keeps its text in.
 */
public final class LineSelection {

    /* The field whose whole text is selected, told apart by whatever its program names it by; null for none. */
    @Nullable
    private Object field;

    /* A selection's wash: the text's own ink, about a third as strong, a line of text tall. */
    private static final int RGB = (1 << 24) - 1;
    private static final int WASH_ALPHA = 80 << 24;
    private static final int LINE_HEIGHT = 9;

    /** Whether the whole text of {@code of} is selected. */
    public boolean covers(final Object of) {
        return of.equals(field);
    }

    /** Lets the selection go: a click anywhere, or the typing moved to another field. */
    public void clear() {
        field = null;
    }

    /**
     * A key pressed in the field {@code of} holding {@code text}, of {@code most} characters at most: the text as the
     * key leaves it, or null for a key that is none of this class's, which then also lets the selection go unless the
     * key is a letter's, whose letter comes to {@link #typed} next. {@code lines} says whether the field takes several
     * lines, so it keeps the breaks of what is pasted and Enter writes one.
     */
    @Nullable
    public String key(final Object of, final String text, final int key, final int modifiers, final int most,
                      final boolean lines) {
        final boolean selected = covers(of);
        if (key >= GLFW.GLFW_KEY_LEFT_SHIFT && key <= GLFW.GLFW_KEY_RIGHT_SUPER) {
            // Control going down on its way to Ctrl+V is no key of its own, and leaves the selection as it is.
            return null;
        }
        if ((modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
            switch (key) {
                case GLFW.GLFW_KEY_A -> {
                    field = text.isEmpty() ? null : of;
                    return text;
                }
                case GLFW.GLFW_KEY_C -> {
                    Minecraft.getInstance().keyboardHandler.setClipboard(text);
                    return text;
                }
                case GLFW.GLFW_KEY_X -> {
                    Minecraft.getInstance().keyboardHandler.setClipboard(text);
                    field = null;
                    return "";
                }
                case GLFW.GLFW_KEY_V -> {
                    field = null;
                    return pasted(selected ? "" : text, most, lines);
                }
                default -> {
                    // Not one of the clipboard's keys: left to the program, below.
                }
            }
        }
        if (writes(key)) {
            /*
             * A letter's key is heard before the letter is. Let go here, the selection was gone by the time the letter
             * came, and it went after the old text instead of taking its place.
             */
            return null;
        }
        field = null;
        if (!selected) {
            return null;
        }
        if (lines && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)) {
            return "\n";
        }
        return key == GLFW.GLFW_KEY_BACKSPACE || key == GLFW.GLFW_KEY_DELETE ? "" : null;
    }

    /** A letter typed in the field {@code of} holding {@code text}: the text with it, in place of a selection. */
    public String typed(final Object of, final String text, final char c, final int most) {
        final String before = covers(of) ? "" : text;
        field = null;
        return before.length() < most ? before + c : before;
    }

    /** The wash under a field's text while it is selected, {@code shown} being the part of it in sight. */
    public void wash(final GuiGraphics g, final Font font, final Object of, final String shown, final int x,
                     final int y, final int ink) {
        wash(g, of, font.width(shown), x, y, ink);
    }

    /** The same for a text that comes out that many pixels wide, whatever letters it is in. */
    public void wash(final GuiGraphics g, final Object of, final int width, final int x, final int y,
                     final int ink) {
        if (covers(of) && width > 0) {
            g.fill(x - 1, y - 1, x + width + 1, y + LINE_HEIGHT, ink & RGB | WASH_ALPHA);
        }
    }

    /* Whether {@code key} is one that writes a letter: every key before Escape, and the number pad's but its Enter. */
    private static boolean writes(final int key) {
        return key < GLFW.GLFW_KEY_ESCAPE || (key >= GLFW.GLFW_KEY_KP_0 && key <= GLFW.GLFW_KEY_KP_ADD);
    }

    /* The text with what the clipboard holds after it, cut at the most the field takes. */
    private static String pasted(final String text, final int most, final boolean lines) {
        final StringBuilder out = new StringBuilder(text);
        final String clip = Minecraft.getInstance().keyboardHandler.getClipboard().replace("\r", "");
        for (final char c : (lines ? clip : clip.replace('\n', ' ')).toCharArray()) {
            if (out.length() >= most) {
                break;
            }
            if ((c >= ' ' && c != 127) || (lines && c == '\n')) {
                out.append(c);
            }
        }
        return out.toString();
    }
}

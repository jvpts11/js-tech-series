/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.component;

import dev.jstech.core.client.gui.logic.TextDocument;
import dev.jstech.core.client.gui.logic.TextEditState;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.ApiStatus;
import org.lwjgl.glfw.GLFW;

/**
 * What the keyboard does to a text being edited, for {@link TextArea} and for any other view of a
 * {@link TextDocument}: the letters, the arrows, Shift with them to select, and Control with A, C, X, V, Z and Y.
 */
@ApiStatus.Experimental
public final class TextKeys {

    private TextKeys() {
    }

    /** Writes a letter at the caret. {@code edited} runs once the text changed. */
    public static void typed(final TextDocument doc, final char c, final Runnable edited) {
        if (c >= 32 && c != 127) {
            doc.insert(c);
            edited.run();
        }
    }

    /** Does what a key does to the text; {@code edited} runs when it changed it. A key that does nothing is let be. */
    public static void pressed(final TextDocument doc, final int key, final int modifiers, final Runnable edited) {
        final boolean select = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
        if ((modifiers & GLFW.GLFW_MOD_CONTROL) != 0 && shortcut(doc, key, select, edited)) {
            return;
        }
        switch (key) {
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> {
                doc.newline();
                edited.run();
            }
            // Told as an edit only when the text changed: a backspace at the very start changes nothing.
            case GLFW.GLFW_KEY_BACKSPACE -> changing(doc, doc::backspace, edited);
            case GLFW.GLFW_KEY_DELETE -> changing(doc, doc::delete, edited);
            case GLFW.GLFW_KEY_LEFT -> doc.left(select);
            case GLFW.GLFW_KEY_RIGHT -> doc.right(select);
            case GLFW.GLFW_KEY_UP -> doc.up(select);
            case GLFW.GLFW_KEY_DOWN -> doc.down(select);
            case GLFW.GLFW_KEY_HOME -> doc.home(select);
            case GLFW.GLFW_KEY_END -> doc.end(select);
            default -> {
                // Every other key is nobody's here.
            }
        }
    }

    /** Writes a letter in a line of one field; false for one that is no letter or finds no room. */
    public static boolean typed(final TextEditState line, final char c) {
        final int chosen = line.selectionEnd() - line.selectionStart();
        if (c < 32 || c == 127 || line.edit().length() - chosen >= line.maxLength()) {
            return false;
        }
        line.type(c);
        return true;
    }

    /**
     * Does what a key does to a line of one field: the arrows, Home and End, with Shift to select and Control to go by
     * words, and Control with A, C, X and V. False for a key that is not a line's.
     *
     * @param copies whether what is typed may go to the clipboard, which a password may not
     */
    public static boolean pressed(final TextEditState line, final int key, final int modifiers,
                                  final boolean copies) {
        final boolean select = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
        final boolean held = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;
        switch (key) {
            case GLFW.GLFW_KEY_BACKSPACE -> line.backspace();
            case GLFW.GLFW_KEY_DELETE -> line.delete();
            case GLFW.GLFW_KEY_LEFT -> {
                if (held) {
                    line.wordLeft(select);
                } else {
                    line.left(select);
                }
            }
            case GLFW.GLFW_KEY_RIGHT -> {
                if (held) {
                    line.wordRight(select);
                } else {
                    line.right(select);
                }
            }
            case GLFW.GLFW_KEY_HOME -> line.home(select);
            case GLFW.GLFW_KEY_END -> line.end(select);
            default -> {
                return held && lineShortcut(line, key, copies);
            }
        }
        return true;
    }

    /* The clipboard's keys and Ctrl+A in one field: without a selection the whole of it is copied and cut. */
    private static boolean lineShortcut(final TextEditState line, final int key, final boolean copies) {
        switch (key) {
            case GLFW.GLFW_KEY_A -> line.selectAll();
            case GLFW.GLFW_KEY_C -> {
                if (copies) {
                    clipboard().setClipboard(line.hasSelection() ? line.selectedText() : line.edit());
                }
            }
            case GLFW.GLFW_KEY_X -> {
                if (copies) {
                    clipboard().setClipboard(line.hasSelection() ? line.selectedText() : line.edit());
                    if (!line.hasSelection()) {
                        line.selectAll();
                    }
                    line.deleteSelection();
                }
            }
            case GLFW.GLFW_KEY_V -> {
                for (final char c : clipboard().getClipboard().replace("\r", "").replace('\n', ' ').toCharArray()) {
                    typed(line, c);
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    /** Copies what is selected, where something is. */
    public static void copy(final TextDocument doc) {
        if (doc.hasSelection()) {
            clipboard().setClipboard(doc.selectedText());
        }
    }

    public static void cut(final TextDocument doc, final Runnable edited) {
        if (doc.hasSelection()) {
            clipboard().setClipboard(doc.selectedText());
            doc.deleteSelection();
            edited.run();
        }
    }

    public static void paste(final TextDocument doc, final Runnable edited) {
        final String pasted = clipboard().getClipboard();
        if (!pasted.isEmpty()) {
            // A tab has no width in the game's font, so it goes in as a space, as the code areas put it.
            doc.insertText(pasted.replace('\t', ' '));
            edited.run();
        }
    }

    /*
     * The keys held with Control that any text on any desktop answers to: the clipboard, choosing it all, and taking a
     * change back or putting it back again. Copying and cutting take the selection, and nothing without one. False for
     * a key that is none of them.
     */
    private static boolean shortcut(final TextDocument doc, final int key, final boolean shifted,
                                    final Runnable edited) {
        switch (key) {
            case GLFW.GLFW_KEY_A -> doc.selectAll();
            case GLFW.GLFW_KEY_C -> copy(doc);
            case GLFW.GLFW_KEY_X -> cut(doc, edited);
            case GLFW.GLFW_KEY_V -> paste(doc, edited);
            case GLFW.GLFW_KEY_Z -> {
                if (shifted ? doc.redo() : doc.undo()) {
                    edited.run();
                }
            }
            case GLFW.GLFW_KEY_Y -> {
                if (doc.redo()) {
                    edited.run();
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private static void changing(final TextDocument doc, final Runnable key, final Runnable edited) {
        final long before = doc.revision();
        final String text = doc.text();
        key.run();
        if (doc.revision() != before && !doc.text().equals(text)) {
            edited.run();
        }
    }

    private static KeyboardHandler clipboard() {
        return Minecraft.getInstance().keyboardHandler;
    }
}

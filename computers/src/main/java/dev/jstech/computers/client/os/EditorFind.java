/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.writing.TextSearch;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.logic.TextDocument;
import dev.jstech.core.text.GameText;
import org.lwjgl.glfw.GLFW;

/**
 * What an editor finds, puts in the place of what it found, and the line it goes to: the words asked for, which way
 * they are sought, and what came of it. Each editor shows it its own way, a window, a panel hung at the top or a strip
 * at the foot, and places the two fields itself.
 */
final class EditorFind {

    private final WritingArea area;
    private final Panel fields;
    private final TextField needle = new TextField(64);
    private final TextField other = new TextField(64);
    private Mode mode = Mode.CLOSED;
    private boolean matchCase;
    private boolean backward;
    private String found = "";

    EditorFind(final WritingArea area, final Panel fields) {
        this.area = area;
        this.fields = fields;
        fields.add(this.needle);
        fields.add(this.other);
        this.needle.setVisible(false);
        this.other.setVisible(false);
        this.needle.setOnEnter(typed -> this.go(this.backward));
        this.other.setOnEnter(typed -> this.replace());
    }

    enum Mode {
        CLOSED,
        FIND,
        REPLACE,
        LINE
    }

    Mode mode() {
        return this.mode;
    }

    boolean open() {
        return this.mode != Mode.CLOSED;
    }

    /** Whether the player is typing in one of its fields. */
    boolean typing() {
        return this.open() && (this.needle.isFocused() || this.other.isFocused());
    }

    /** Whether a point is on one of its fields, which takes the press ahead of the panel it stands on. */
    boolean typedAt(final double mx, final double my) {
        return this.needle.visible() && this.needle.contains(mx, my)
                || this.other.visible() && this.other.contains(mx, my);
    }

    String words() {
        return this.needle.edit();
    }

    /** What came of the last search, in a few words, or nothing before one. */
    String found() {
        return this.found;
    }

    boolean matchCase() {
        return this.matchCase;
    }

    void setMatchCase(final boolean value) {
        this.matchCase = value;
    }

    boolean backward() {
        return this.backward;
    }

    void setBackward(final boolean value) {
        this.backward = value;
    }

    /** Opens it for one of its jobs, what is selected already asked for, or puts it away when it is at that one. */
    void show(final Mode what) {
        if (this.mode == what) {
            this.close();
            return;
        }
        final String chosen = this.area.document().selectedText();
        if (what == Mode.LINE) {
            this.needle.set(Integer.toString(this.area.document().cursorLine() + 1));
        } else if (!chosen.isEmpty() && chosen.indexOf('\n') < 0) {
            this.needle.set(chosen);
        } else if (this.mode == Mode.LINE) {
            this.needle.set("");
        }
        this.mode = what;
        this.found = "";
        this.fields.focus(this.needle);
        this.needle.selectAll();
    }

    void close() {
        this.mode = Mode.CLOSED;
        this.found = "";
        this.needle.setVisible(false);
        this.other.setVisible(false);
        this.fields.focus(this.area);
    }

    /** Puts the field of what is sought where the editor has it. */
    void placeWords(final int x, final int y, final int w, final int h) {
        this.needle.setVisible(true);
        this.needle.setBounds(x, y, w, h);
    }

    /** The same for what goes in its place; an editor that is not at that job does not place it. */
    void placeOther(final int x, final int y, final int w, final int h) {
        this.other.setVisible(true);
        this.other.setBounds(x, y, w, h);
    }

    /** Both fields are away until they are placed again, as each frame begins. */
    void lift() {
        this.needle.setVisible(false);
        this.other.setVisible(false);
    }

    int[] wordsPoint() {
        return this.needle.center();
    }

    int[] otherPoint() {
        return this.other.center();
    }

    /** Does what it is open for: finds the next or the last before, or goes to the line. */
    void go(final boolean back) {
        if (this.mode == Mode.LINE) {
            this.toLine();
            return;
        }
        final String words = this.words();
        if (words.isEmpty()) {
            return;
        }
        final String text = this.area.text();
        final int[] chosen = this.area.selection();
        final int at = back ? TextSearch.previous(text, words, chosen[0], this.matchCase)
                : TextSearch.next(text, words, chosen[1], this.matchCase);
        if (at == TextSearch.NOWHERE) {
            this.found = GameText.resolve(EditorTexts.NONE_FOUND);
            return;
        }
        this.area.select(at, at + words.length());
        final int many = TextSearch.count(text, words, this.matchCase);
        this.found = GameText.resolve((many == 1 ? EditorTexts.ONE_MATCH : EditorTexts.MATCHES).with(many));
    }

    /** Puts the other words in the place of the ones found, and goes on to the next. */
    void replace() {
        final String words = this.words();
        final String chosen = this.area.document().selectedText();
        if (!words.isEmpty() && (this.matchCase ? chosen.equals(words) : chosen.equalsIgnoreCase(words))) {
            this.area.write(this.other.edit());
        }
        this.go(false);
    }

    void replaceAll() {
        final String words = this.words();
        final String before = this.area.text();
        final int many = TextSearch.count(before, words, this.matchCase);
        if (many == 0) {
            this.found = GameText.resolve(EditorTexts.NONE_FOUND);
            return;
        }
        final String after = TextSearch.replaced(before, words, this.other.edit(), this.matchCase);
        final TextDocument doc = this.area.document();
        final int line = doc.cursorLine();
        // As one step, so one undo takes the whole of it back.
        this.area.change(() -> {
            doc.selectAll();
            doc.insertText(after);
        });
        doc.setCursor(Math.min(line, doc.lineCount() - 1), 0);
        this.found = GameText.resolve(EditorTexts.REPLACED.with(many));
    }

    boolean keyPressed(final int key) {
        if (this.open() && key == GLFW.GLFW_KEY_ESCAPE) {
            this.close();
            return true;
        }
        if (this.mode == Mode.REPLACE && key == GLFW.GLFW_KEY_TAB && this.typing()) {
            this.fields.focus(this.needle.isFocused() ? this.other : this.needle);
            return true;
        }
        return false;
    }

    private void toLine() {
        final TextDocument doc = this.area.document();
        final int line;
        try {
            line = Integer.parseInt(this.words().trim());
        } catch (final NumberFormatException notANumber) {
            this.found = "?";
            return;
        }
        final int target = Math.max(1, Math.min(doc.lineCount(), line));
        this.close();
        doc.setCursor(target - 1, 0);
    }
}

/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.core.gui.layout.GuiLayout;

/**
 * The geometry of Virtual Studio's Properties window, in desktop units measured from the window's top left: the
 * pages down its left side, and on the right the page chosen. Application says the kind of program the project
 * makes, what Build writes and where, the memory it asks for and its icon; Build, the platform it is built for and
 * the version of the language it is held to, with the words under each; Memory, the memory alone; Debug, what the
 * Debug build adds; References, the project's lines. The window and its test both read it, so what the test proves
 * clean is what is drawn.
 */
public final class StudioPropertiesLayout {

    public static final int WIDTH = 350;
    public static final int HEIGHT = 170;
    public static final int PAD = 4;
    /** Where the window's content starts, under its title. */
    public static final int CONTENT_Y = 14;
    public static final int LINE_H = 9;
    /** The small lines under the version buttons, written at three quarters of the font. */
    public static final int SMALL_LINE_H = 8;
    public static final float SMALL = 0.75f;
    /** The pages down the left side, one button each. */
    public static final int PAGES = 5;
    public static final int PAGE_W = 58;
    public static final int PAGE_H = 11;
    /** Where a page's content starts, right of the pages. */
    public static final int BODY_X = PAD + PAGE_W + PAD * 2;
    public static final int BODY_W = WIDTH - BODY_X - PAD;
    public static final int LINES = 5;
    public static final int LINES_Y = CONTENT_Y + 2;
    public static final int BUTTON_H = 11;
    public static final int PLATFORM_LABEL_Y = LINES_Y;
    public static final int PLATFORM_BUTTONS_Y = PLATFORM_LABEL_Y + 10;
    public static final int PLATFORM_BUTTON_W = 30;
    public static final int BUTTON_GAP = 2;
    public static final int PLATFORM_HINT_Y = PLATFORM_BUTTONS_Y + BUTTON_H + 2;
    public static final int VERSION_LABEL_Y = PLATFORM_HINT_Y + LINE_H + 3;
    public static final int VERSION_BUTTONS_Y = VERSION_LABEL_Y + 10;
    /** Wide enough for "Default (Σ# 2)" in the small font, with its margins. */
    public static final int DEFAULT_BUTTON_W = 64;
    /** Wide enough for "Σ# 2" in the small font, with its margins. */
    public static final int VERSION_BUTTON_W = 26;
    /** The lines under the version buttons: what Default follows, the error a lower version gives, and the line. */
    public static final int VERSION_HINTS = 4;
    public static final int VERSION_HINT_Y = VERSION_BUTTONS_Y + BUTTON_H + 2;
    /** Application: each field's label, then its box, the notes under two of them in the small font. */
    public static final int KIND_LABEL_Y = LINES_Y;
    public static final int KIND_Y = KIND_LABEL_Y + LINE_H;
    public static final int OUTPUT_LABEL_Y = KIND_Y + BUTTON_H + 2;
    public static final int OUTPUT_Y = OUTPUT_LABEL_Y + LINE_H;
    public static final int OUTPUT_NOTE_Y = OUTPUT_Y + BUTTON_H + 1;
    public static final int FOLDER_LABEL_Y = OUTPUT_NOTE_Y + SMALL_LINE_H + 1;
    public static final int FOLDER_Y = FOLDER_LABEL_Y + LINE_H;
    public static final int HEAP_LABEL_Y = FOLDER_Y + BUTTON_H + 2;
    public static final int HEAP_Y = HEAP_LABEL_Y + LINE_H;
    public static final int HEAP_NOTE_Y = HEAP_Y + BUTTON_H + 1;
    public static final int ICON_LABEL_Y = HEAP_NOTE_Y + SMALL_LINE_H + 1;
    public static final int ICON_Y = ICON_LABEL_Y + LINE_H;
    /** The memory page: the same field, at the page's top. */
    public static final int MEMORY_LABEL_Y = LINES_Y;
    public static final int MEMORY_Y = MEMORY_LABEL_Y + LINE_H;
    public static final int MEMORY_NOTE_Y = MEMORY_Y + BUTTON_H + 1;
    public static final int CLOSE_W = 34;
    public static final int CLOSE_Y = HEIGHT - 14;
    /**
     * The longest line under the version buttons, in full glyph widths, which the width is chosen to hold: the
     * example error for a project with a ten-letter name, 73 characters that come to about five pixels each in the
     * font because so many are spaces, quotes and commas. A longer name is cut short by the label, not spilled.
     */
    public static final int LONGEST_HINT = 61;

    private StudioPropertiesLayout() {
    }

    /** Where a page's button starts, down the left side. */
    public static int pageY(final int index) {
        return LINES_Y + index * (PAGE_H + 1);
    }

    public static int platformButtonX(final int index) {
        return BODY_X + index * (PLATFORM_BUTTON_W + BUTTON_GAP);
    }

    /** Where a version's button starts: Default first, then one for each version. */
    public static int versionButtonX(final int index) {
        return index == 0 ? BODY_X
                : BODY_X + DEFAULT_BUTTON_W + BUTTON_GAP + (index - 1) * (VERSION_BUTTON_W + BUTTON_GAP);
    }

    public static int versionButtonW(final int index) {
        return index == 0 ? DEFAULT_BUTTON_W : VERSION_BUTTON_W;
    }

    public static int versionHintY(final int line) {
        return VERSION_HINT_Y + line * SMALL_LINE_H;
    }

    public static int closeX() {
        return WIDTH - CLOSE_W - PAD;
    }

    /**
     * Every piece of the window, each page laid over the same body as it is drawn alone: the buttons as solid boxes
     * and the words as text, for {@code platforms} instruction sets and {@code versions} versions of the language
     * beside Default.
     */
    public static GuiLayout layout(final int platforms, final int versions) {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        for (int i = 0; i < PAGES; i++) {
            l.box("page-" + i, PAD, pageY(i), PAGE_W, PAGE_H);
        }
        l.box("close", closeX(), CLOSE_Y, CLOSE_W, BUTTON_H);
        return l;
    }

    /** The Application page alone: kind, output, folder, memory and icon. */
    public static GuiLayout applicationPage() {
        final GuiLayout l = layout(0, -1);
        l.text("kind-label", BODY_X, KIND_LABEL_Y, 10, 1.0f);
        l.box("kind", BODY_X, KIND_Y, BODY_W, BUTTON_H);
        l.text("output-label", BODY_X, OUTPUT_LABEL_Y, 10, 1.0f);
        l.box("output", BODY_X, OUTPUT_Y, BODY_W, BUTTON_H);
        l.text("output-note", BODY_X, OUTPUT_NOTE_Y, 44, SMALL);
        l.text("folder-label", BODY_X, FOLDER_LABEL_Y, 14, 1.0f);
        l.box("folder", BODY_X, FOLDER_Y, BODY_W, BUTTON_H);
        l.text("heap-label", BODY_X, HEAP_LABEL_Y, 30, 1.0f);
        l.box("heap", BODY_X, HEAP_Y, BODY_W, BUTTON_H);
        l.text("heap-note", BODY_X, HEAP_NOTE_Y, 44, SMALL);
        l.text("icon-label", BODY_X, ICON_LABEL_Y, 8, 1.0f);
        l.box("icon", BODY_X, ICON_Y, BODY_W - CLOSE_W - PAD, BUTTON_H);
        return l;
    }

    /** The Build page alone: the platform, and the version of the language. */
    public static GuiLayout buildPage(final int platforms, final int versions) {
        final GuiLayout l = layout(platforms, versions);
        l.text("platform-label", BODY_X, PLATFORM_LABEL_Y, 15, 1.0f);
        for (int i = 0; i < platforms; i++) {
            l.box("platform-" + i, platformButtonX(i), PLATFORM_BUTTONS_Y, PLATFORM_BUTTON_W, BUTTON_H);
        }
        l.text("platform-hint", BODY_X, PLATFORM_HINT_Y, 36, 1.0f);
        l.text("version-label", BODY_X, VERSION_LABEL_Y, 16, 1.0f);
        for (int i = 0; i <= versions; i++) {
            l.box("version-" + i, versionButtonX(i), VERSION_BUTTONS_Y, versionButtonW(i), BUTTON_H);
        }
        for (int i = 0; i < VERSION_HINTS; i++) {
            l.text("version-hint-" + i, BODY_X, versionHintY(i), LONGEST_HINT, SMALL);
        }
        return l;
    }

    /** The Debug and References pages alone: lines of words. */
    public static GuiLayout linesPage() {
        final GuiLayout l = layout(0, -1);
        for (int i = 0; i < LINES; i++) {
            l.text("line-" + i, BODY_X, LINES_Y + i * LINE_H, 44, 1.0f);
        }
        return l;
    }
}

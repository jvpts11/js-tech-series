/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.core.gui.layout.GuiLayout;

/**
 * Pure layout of the pages ChromoOS draws over the whole glass: ChromoOS Flex's installer, in two parts side by side,
 * with the question it asks before it erases a disk, and the page a machine stops at when the system cannot start.
 * Every place is in the glass's own pixels, and the dialog's insides are from its top left corner.
 */
public final class ChromoPagesLayout {

    public static final int WIDTH = MonitorGlass.WIDTH;
    public static final int HEIGHT = MonitorGlass.HEIGHT;

    /** The band down the left: the mark, the system's name under it and the two lines under that. */
    public static final int BAND_W = 150;
    public static final int BAND_MARK = 28;
    public static final int BAND_MARK_Y = 52;
    public static final int BAND_NAME_Y = 88;
    public static final int BAND_LINE_Y = 102;
    public static final int BAND_TEXT_W = BAND_W - 16;

    /** The page at its right: the heading, half as large again as the font, and the line under it. */
    public static final int PAGE_X = 170;
    public static final int PAGE_W = 196;
    public static final int HEADING_Y = 24;
    public static final float HEADING_SCALE = 1.5F;
    public static final int LINE_Y = 43;

    /** The choices of the first page, one under another, the most it ever shows, and a choice's insides. */
    public static final int CHOICES_Y = 56;
    public static final int CHOICE_H = 33;
    public static final int CHOICE_STEP = 38;
    public static final int MOST_CHOICES = 3;
    public static final int RADIO_X = 8;
    public static final int RADIO = 9;
    public static final int CHOICE_TEXT_X = 23;
    public static final int CHOICE_NAME_Y = 7;
    public static final int CHOICE_LINE_Y = 18;

    /** The computer's name under the last choice there can be: its caption and its field. */
    public static final int NAME_Y = CHOICES_Y + MOST_CHOICES * CHOICE_STEP + 2;
    public static final int FIELD_Y = NAME_Y + 9;
    public static final int FIELD_W = 124;
    public static final int FIELD_H = 14;

    /** The foot: Back at the left, and the page's own button at the right. */
    public static final int BUTTONS_Y = 226;
    public static final int BUTTON_H = 15;
    public static final int BUTTON_W = 46;

    /** The copy: the bar under the step it is on, and how far it has got. */
    public static final int STEP_Y = 70;
    public static final int BAR_Y = 82;
    public static final int BAR_H = 4;
    public static final int PERCENT_Y = 92;

    /** The question before a disk is erased: a card over the page, its words and its two buttons. */
    public static final int ASK_W = 220;
    public static final int ASK_H = 84;
    public static final int ASK_PAD = 12;
    public static final int ASK_WORDS_Y = 28;
    public static final int ASK_BUTTONS_Y = ASK_H - BUTTON_H - 10;

    /** The recovery page: the warning, ten cells across, the system's words and the way back, and the foot. */
    public static final int WARNING_CELL = 3;
    public static final int WARNING = 10 * WARNING_CELL;
    public static final int WARNING_Y = 50;
    public static final int WORDS_Y = 98;
    public static final int WAY_BACK_Y = 118;
    public static final int WAY_BACK_STEP = 10;
    public static final int FOOT_Y = HEIGHT - 16;

    private ChromoPagesLayout() {
    }

    /** The first page with every choice it can show. */
    public static GuiLayout firstPage() {
        final GuiLayout l = band();
        l.text("heading", PAGE_X, HEADING_Y, 16, HEADING_SCALE);
        l.textBox("line", PAGE_X, LINE_Y, PAGE_W, 7);
        for (int i = 0; i < MOST_CHOICES; i++) {
            l.box("choice " + i, PAGE_X, CHOICES_Y + i * CHOICE_STEP, PAGE_W, CHOICE_H);
        }
        l.textBox("name", PAGE_X, NAME_Y, PAGE_W, 7);
        l.box("field", PAGE_X, FIELD_Y, FIELD_W, FIELD_H);
        return foot(l);
    }

    /** The insides of one choice: the box that is filled when it is taken, its name and the line under it. */
    public static GuiLayout choice() {
        final GuiLayout l = new GuiLayout(PAGE_W, CHOICE_H);
        l.box("radio", RADIO_X, (CHOICE_H - RADIO) / 2, RADIO, RADIO);
        l.box("name", CHOICE_TEXT_X, CHOICE_NAME_Y, PAGE_W - CHOICE_TEXT_X - 4, 8);
        l.box("line", CHOICE_TEXT_X, CHOICE_LINE_Y, PAGE_W - CHOICE_TEXT_X - 4, 8);
        return l;
    }

    /** The copy's page, and the last one's, which has the same places. */
    public static GuiLayout copyPage() {
        final GuiLayout l = band();
        l.text("heading", PAGE_X, HEADING_Y, 16, HEADING_SCALE);
        l.textBox("line", PAGE_X, LINE_Y, PAGE_W, 16);
        l.textBox("step", PAGE_X, STEP_Y, PAGE_W, 7);
        l.box("bar", PAGE_X, BAR_Y, PAGE_W, BAR_H);
        l.textBox("percent", PAGE_X, PERCENT_Y, PAGE_W, 7);
        return foot(l);
    }

    /** The insides of the question before a disk is erased. */
    public static GuiLayout ask() {
        final GuiLayout l = new GuiLayout(ASK_W, ASK_H);
        l.textBox("title", ASK_PAD, ASK_PAD, ASK_W - 2 * ASK_PAD, 9);
        l.box("words", ASK_PAD, ASK_WORDS_Y, ASK_W - 2 * ASK_PAD, 24);
        l.box("buttons", ASK_PAD, ASK_BUTTONS_Y, ASK_W - 2 * ASK_PAD, BUTTON_H);
        return l;
    }

    /** The page a machine stops at when the system cannot start. */
    public static GuiLayout recovery() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("warning", (WIDTH - WARNING) / 2, WARNING_Y, WARNING, WARNING);
        l.box("words", 20, WORDS_Y, WIDTH - 40, 9);
        l.box("steps", 6, WAY_BACK_Y, WIDTH - 12, 3 * WAY_BACK_STEP);
        l.box("foot", 6, FOOT_Y, WIDTH - 12, 8);
        return l;
    }

    private static GuiLayout band() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("mark", (BAND_W - BAND_MARK) / 2, BAND_MARK_Y, BAND_MARK, BAND_MARK);
        l.textBox("system", 8, BAND_NAME_Y, BAND_TEXT_W, 9);
        l.textBox("system's line", 8, BAND_LINE_Y, BAND_TEXT_W, 24);
        return l;
    }

    private static GuiLayout foot(final GuiLayout l) {
        l.box("back", PAGE_X, BUTTONS_Y, BUTTON_W, BUTTON_H);
        l.box("next", PAGE_X + PAGE_W - BUTTON_W, BUTTONS_Y, BUTTON_W, BUTTON_H);
        return l;
    }
}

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
 * Where the Cluster Manager's tabs put things in its window: the tab strip on top, a title and its hint, each tab's
 * table with its header band, the tab's own parts under it, buttons along the bottom and a status line. The places
 * come from the window as drawn at one and a half screen pixels a desktop pixel, so they are written as those screen
 * pixels ({@link #x}, {@link #y}, {@link #len}) and read the same as the drawing they follow. Pure: the program draws
 * from these and the layout test checks them.
 */
public final class ClusterSectionsLayout {

    /** The window's content size it is drawn for, and opens at, inside its frame. */
    public static final int WIDTH = 501;
    public static final int HEIGHT = 297;
    public static final int STRIP_H = y(110);
    public static final int TAB_X = Math.max(0, x(101));
    public static final int TAB_PAD = len(10);
    public static final int TAB_TEXT_Y = y(96);
    public static final int TAB_GAP = len(2);
    public static final int LEFT = x(106);
    public static final int TITLE_Y = y(118);
    public static final int HINT_Y = y(124);
    public static final float TITLE_SCALE = 4f / 3f;
    public static final int HEADER_H = len(18);
    public static final int HEADER_TEXT = len(4);
    public static final int ROW_PITCH = 22;
    public static final int STATUS_H = len(22);
    public static final int STATUS_TEXT = len(5);
    public static final int BUTTON_H = len(22);
    public static final int BUTTON_TEXT = len(5);
    public static final int FIELD_H = len(20);
    public static final int BAR_H = len(8);
    /** The bottom buttons' top, up from the window's bottom edge. */
    public static final int BOTTOM_BUTTONS = len(538 - 484);
    // Jobs
    public static final int JOBS_HINT_X = x(330);
    public static final int JOBS_HEADER = 142;
    public static final int JOBS_ROW0 = 166;
    public static final int[] JOBS_COLUMNS = {x(110), x(160), x(260), x(520), x(590), x(690), x(760)};
    public static final int JOBS_BAR_W = len(88);
    public static final int JOBS_ROWS = 6;
    public static final int FACT_VALUE_X = x(200);
    public static final int FACTS = 4;
    public static final int BUTTON_W = len(110);
    public static final int BUTTON_STEP = len(120);
    // Inventory
    public static final int GROUPS_W = x(268);
    public static final int GROUP_BAND_X = Math.max(0, x(101));
    public static final int GROUP_BAND_RIGHT = x(266);
    public static final int GROUP_ROW0 = 136;
    public static final int GROUP_PITCH = 24;
    public static final int GROUP_NAME_X = x(108);
    public static final int GROUP_COUNT_RIGHT = x(262);
    public static final int GROUP_BUTTON_W = len(154);
    public static final int GROUPS_SHOWN = 10;
    public static final int SERVERS_X = x(278);
    public static final int SERVERS_HINT_X = x(500);
    public static final int SERVERS_BAND_X = x(276);
    public static final int SERVERS_HEADER = 144;
    public static final int SERVERS_ROW0 = 168;
    public static final int[] SERVERS_COLUMNS = {x(282), x(400), x(520), x(650), x(760)};
    public static final int SERVERS_ROWS = 6;
    public static final int FORM_FIELD_X = x(450);
    public static final int ADD_W = len(120);
    // Images
    public static final int IMAGES_HINT_X = x(380);
    public static final int IMAGES_PITCH = 21;
    public static final int[] IMAGES_COLUMNS = {x(110), x(350), x(430), x(520), x(700)};
    public static final int IMAGES_ROWS = 6;
    public static final int INSTALL_W = len(190);
    public static final int UPDATE_X = x(304);
    public static final int REMOVE_X = x(432);
    public static final int SMALL_BUTTON_W = len(120);
    public static final int MACHINE_STEP = len(252);
    public static final int MACHINE_BAR_X = len(70);
    public static final int MACHINE_BAR_W = len(150);
    public static final int MACHINES = 6;
    // Monitoring
    public static final int CARD_W = len(184);
    public static final int CARD_H = len(150);
    public static final int CARD_STEP_X = len(188);
    public static final int CARD_STEP_Y = len(158);
    public static final int CARD_TOP = y(144);
    public static final int CARD_COLUMNS = 4;
    public static final int CARDS = 8;
    public static final int CARD_PAD = len(8);
    public static final int CARD_NAME_Y = len(6);
    public static final int CARD_BAR_X = len(70);
    public static final int CARD_BAR_W = len(184 - 80);
    public static final int CARD_HEAT_Y = len(112);
    public static final int CARD_HOT_Y = len(128);
    // Alerts
    public static final int[] ALERTS_COLUMNS = {x(110), x(190), x(300), x(780)};
    public static final int ALERTS_ROWS = 10;
    public static final int ALERT_ON_X = x(234);
    public static final int ALERT_ON_W = len(160);
    // Research
    public static final int[] RESEARCH_COLUMNS = {x(110), x(230), x(440), x(530), x(680), x(760)};
    public static final int RESEARCH_ROWS = 8;

    private ClusterSectionsLayout() {
    }

    /** A screen x of the drawing as a desktop x in the window's content, which starts in from the frame. */
    public static int x(final int screen) {
        return Math.round((screen - 104) / 1.5f);
    }

    /** A screen y of the drawing as a desktop y in the window's content. */
    public static int y(final int screen) {
        return Math.round((screen - 92) / 1.5f);
    }

    /** A length in screen pixels of the drawing as desktop pixels. */
    public static int len(final int screen) {
        return Math.round(screen / 1.5f);
    }

    /** The right edge of the tables and bands in a window {@code width} wide. */
    public static int right(final int width) {
        return width - (WIDTH - x(856));
    }

    /** The status line's top in a window {@code height} tall. */
    public static int statusTop(final int height) {
        return height - STATUS_H;
    }

    /** The bottom buttons' top in a window {@code height} tall. */
    public static int bottomButtons(final int height) {
        return height - BOTTOM_BUTTONS;
    }

    /** Row {@code index} of a table whose first row is at screen y {@code row0}, {@code pitch} screen px apart. */
    public static int row(final int row0, final int pitch, final int index) {
        return y(row0 + index * pitch);
    }

    /** The y of something {@code after} screen px under a table of {@code rows} rows. */
    public static int under(final int row0, final int pitch, final int rows, final int after) {
        return y(row0 + rows * pitch + after);
    }

    /** The group list's row {@code index}. */
    public static int groupRow(final int index) {
        return y(GROUP_ROW0 + index * GROUP_PITCH);
    }

    /** The "New group..." button's top under {@code groups} rows. */
    public static int newGroupButton(final int groups) {
        return y(GROUP_ROW0 + groups * GROUP_PITCH + 6);
    }

    /** The Add-a-server form's field {@code index} top, under {@code rows} server rows. */
    public static int formField(final int rows, final int index) {
        return under(SERVERS_ROW0, ROW_PITCH, rows, 46 + index * 28);
    }

    /** Machine {@code index} of an install's grid, under {@code rows} package rows: its x and y. */
    public static int[] machine(final int rows, final int index) {
        return new int[] {LEFT + (index % 3) * MACHINE_STEP,
            under(SERVERS_ROW0, IMAGES_PITCH, rows, 44 + 80 + (index / 3) * 24)};
    }

    /** Monitoring card {@code index}: its x and y. */
    public static int[] card(final int index) {
        return new int[] {LEFT + (index % CARD_COLUMNS) * CARD_STEP_X, CARD_TOP + (index / CARD_COLUMNS) * CARD_STEP_Y};
    }

    /** The Jobs tab at its fullest: every row it shows, the chosen job's facts and the bottom buttons. */
    public static GuiLayout jobs(final int width, final int height) {
        final GuiLayout l = frame(width, height);
        final int r = right(width);
        l.box("table", LEFT, y(JOBS_HEADER), r - LEFT, under(JOBS_ROW0, ROW_PITCH, JOBS_ROWS, 0) - y(JOBS_HEADER));
        final int facts = under(JOBS_ROW0, ROW_PITCH, JOBS_ROWS, 14);
        l.textBox("facts", LEFT, facts, r - LEFT, under(JOBS_ROW0, ROW_PITCH, JOBS_ROWS, 14 + 30 + FACTS * 20)
                - facts);
        for (int i = 0; i < 3; i++) {
            l.box("button_" + i, LEFT + i * BUTTON_STEP, bottomButtons(height), BUTTON_W, BUTTON_H);
        }
        return l;
    }

    /** The Inventory tab at its fullest: the groups, every server row it shows, the form and the Add button. */
    public static GuiLayout inventory(final int width, final int height) {
        final GuiLayout l = frame(width, height);
        final int r = right(width);
        l.box("groups", 0, STRIP_H, GROUPS_W, statusTop(height) - STRIP_H);
        l.box("servers", SERVERS_BAND_X, y(SERVERS_HEADER), r - SERVERS_BAND_X,
                under(SERVERS_ROW0, ROW_PITCH, SERVERS_ROWS, 0) - y(SERVERS_HEADER));
        for (int i = 0; i < 3; i++) {
            l.box("field_" + i, FORM_FIELD_X, formField(SERVERS_ROWS, i), r - FORM_FIELD_X, FIELD_H);
        }
        l.textBox("notes", SERVERS_X, under(SERVERS_ROW0, ROW_PITCH, SERVERS_ROWS, 134), r - SERVERS_X, len(32));
        l.box("add", r - ADD_W, bottomButtons(height), ADD_W, BUTTON_H);
        return l;
    }

    /** The Images tab at its fullest: every package row, its buttons and an install's grid of machines. */
    public static GuiLayout images(final int width, final int height) {
        final GuiLayout l = frame(width, height);
        final int r = right(width);
        l.box("table", LEFT, y(SERVERS_HEADER), r - LEFT,
                under(SERVERS_ROW0, IMAGES_PITCH, IMAGES_ROWS, 0) - y(SERVERS_HEADER));
        final int buttons = under(SERVERS_ROW0, IMAGES_PITCH, IMAGES_ROWS, 6);
        l.box("install", LEFT, buttons, INSTALL_W, BUTTON_H);
        l.box("update", UPDATE_X, buttons, SMALL_BUTTON_W, BUTTON_H);
        l.box("remove", REMOVE_X, buttons, SMALL_BUTTON_W, BUTTON_H);
        for (int i = 0; i < MACHINES; i++) {
            final int[] at = machine(IMAGES_ROWS, i);
            l.box("machine_" + i, at[0], at[1], MACHINE_BAR_X + MACHINE_BAR_W, len(16));
        }
        return l;
    }

    /** The Monitoring tab at its fullest: both rows of cards. */
    public static GuiLayout monitoring(final int width, final int height) {
        final GuiLayout l = frame(width, height);
        for (int i = 0; i < CARDS; i++) {
            final int[] at = card(i);
            l.box("card_" + i, at[0], at[1], CARD_W, CARD_H);
        }
        return l;
    }

    /* The strip and the status line every tab has. */
    private static GuiLayout frame(final int width, final int height) {
        final GuiLayout l = new GuiLayout(width, height);
        l.box("strip", 0, 0, width, STRIP_H);
        l.box("status", 0, statusTop(height), width, STATUS_H);
        return l;
    }
}

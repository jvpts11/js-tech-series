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
    /** The least it is ever given: the room every desktop has for a window, its frame taken off. */
    public static final int LEAST_WIDTH = 472;
    public static final int LEAST_HEIGHT = 208;
    public static final int STRIP_H = y(110);
    public static final int TAB_X = Math.max(0, x(101));
    public static final int TAB_PAD = len(10);
    public static final int TAB_GAP = len(2);
    public static final int LEFT = x(112);
    public static final int TITLE_Y = y(118);
    public static final int HINT_Y = y(124);
    public static final float TITLE_SCALE = 4f / 3f;
    public static final int HEADER_H = len(18);
    public static final int HEADER_TEXT = len(4);
    public static final int ROW_PITCH = 22;
    public static final int STATUS_H = len(22);
    public static final int STATUS_TEXT = len(5);
    /** A button's height; it is as wide as its words with the pad at either side, and never less than the least. */
    public static final int BUTTON_H = 14;
    public static final int BUTTON_PAD = 7;
    public static final int BUTTON_LEAST = 40;
    public static final int BUTTON_GAP = 4;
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
    public static final int FACT_VALUE_X = x(200);
    public static final int FACTS = 4;
    /* What stands under the jobs: the chosen one's title and facts, in screen px. */
    private static final int FACTS_ROOM = 14 + 30 + FACTS * 20;
    // Inventory
    public static final int GROUPS_W = x(268);
    public static final int GROUP_BAND_X = Math.max(0, x(101));
    public static final int GROUP_BAND_RIGHT = x(266);
    public static final int GROUP_ROW0 = 136;
    public static final int GROUP_PITCH = 24;
    public static final int GROUP_NAME_X = x(108);
    public static final int GROUP_COUNT_RIGHT = x(262);
    /** The hint under "New group...": from the button's top, its line pitch and the lines it may break into. */
    public static final int GROUP_HINT_DY = len(32);
    public static final int GROUP_HINT_PITCH = len(16);
    public static final int GROUP_HINT_LINES = 3;
    public static final int SERVERS_X = x(278);
    public static final int SERVERS_HINT_X = x(500);
    public static final int SERVERS_BAND_X = x(276);
    public static final int SERVERS_HEADER = 144;
    public static final int SERVERS_ROW0 = 168;
    public static final int[] SERVERS_COLUMNS = {x(282), x(400), x(520), x(650), x(760)};
    public static final int FORM_FIELD_X = x(450);
    public static final int FORM_FIELDS = 3;
    /** The notes' line pitch under the form. */
    public static final int NOTE_PITCH = len(18);
    /* From under the servers' rows to the form's foot, and to the notes under it, in screen px. */
    private static final int FORM_ROOM = 46 + (FORM_FIELDS - 1) * 28 + 24;
    private static final int NOTES_AT = 134;
    /* The lines the two notes break into at the least width, for the check. */
    private static final int NOTES_SHOWN = 3;
    // Images
    public static final int IMAGES_HINT_X = x(380);
    public static final int IMAGES_PITCH = 21;
    public static final int[] IMAGES_COLUMNS = {x(110), x(350), x(430), x(520), x(700)};
    public static final int MACHINE_STEP = len(252);
    public static final int MACHINE_BAR_X = len(70);
    public static final int MACHINE_BAR_W = len(150);
    public static final int MACHINES = 6;
    private static final int MACHINES_ACROSS = 3;
    /* Under the packages: the buttons and the line; and, with a run under way, its words and its machines. */
    private static final int IMAGES_ROOM = 44;
    private static final int RUN_ROOM = IMAGES_ROOM + 80 + 24 + 14;
    // Monitoring
    public static final int CARD_W = len(184);
    public static final int CARD_H = len(150);
    public static final int CARD_STEP_X = len(188);
    public static final int CARD_STEP_Y = len(158);
    public static final int CARD_TOP = y(144);
    public static final int CARD_PAD = len(8);
    public static final int CARD_NAME_Y = len(6);
    public static final int CARD_BAR_X = len(70);
    public static final int CARD_BAR_W = len(184 - 80);
    public static final int CARD_HEAT_Y = len(112);
    public static final int CARD_HOT_Y = len(128);
    // Alerts
    public static final int[] ALERTS_COLUMNS = {x(110), x(190), x(300), x(780)};
    /* Under the alerts: the two buttons and what the network alerts on. */
    private static final int ALERTS_ROOM = 46 + 14;
    // Research
    public static final int[] RESEARCH_COLUMNS = {x(110), x(230), x(440), x(530), x(680), x(760)};
    private static final int RESEARCH_ROOM = 16 + 8 * 18;
    /* A list never shows fewer than this, and has no most: a taller window shows more of it. */
    private static final int LEAST_ROWS = 2;
    private static final int GAP = len(2);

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

    /**
     * A table's columns in a window {@code width} wide, the table starting at {@code left}: as drawn, or, in one
     * narrower than the drawing, each as much closer to the next, so the last keeps its room.
     */
    public static int[] columns(final int[] drawn, final int left, final int width) {
        if (width >= WIDTH) {
            return drawn;
        }
        final int[] closer = new int[drawn.length];
        for (int i = 0; i < drawn.length; i++) {
            closer[i] = left + (drawn[i] - left) * (width - left) / (WIDTH - left);
        }
        return closer;
    }

    /** How many jobs show at once over the chosen one's facts and the buttons. */
    public static int jobsRows(final int height) {
        return rowsOver(JOBS_ROW0, ROW_PITCH, FACTS_ROOM, bottomButtons(height));
    }

    /** How many groups show at once over "New group..." and its hint. */
    public static int groupsShown(final int height) {
        int groups = LEAST_ROWS;
        while (newGroupButton(groups + 1) + GROUP_HINT_DY + GROUP_HINT_LINES * GROUP_HINT_PITCH
                <= statusTop(height)) {
            groups++;
        }
        return groups;
    }

    /**
     * How many servers show at once over the form that adds one, {@code notes} lines of notes under it, and the
     * buttons; pass none for a window with no room for the notes ({@link #notesFit}).
     */
    public static int serversRows(final int height, final int notes) {
        return rowsOver(SERVERS_ROW0, ROW_PITCH, notes <= 0 ? FORM_ROOM : NOTES_AT + notes * 18,
                bottomButtons(height));
    }

    /** Whether {@code notes} lines fit between the form and the buttons with the fewest servers over it. */
    public static boolean notesFit(final int height, final int notes) {
        return notesY(LEAST_ROWS) + notes * NOTE_PITCH + GAP <= bottomButtons(height);
    }

    /** Where the notes start, under the form under {@code rows} servers. */
    public static int notesY(final int rows) {
        return under(SERVERS_ROW0, ROW_PITCH, rows, NOTES_AT);
    }

    /** How many packages show at once over the buttons and, with one under way, a run. */
    public static int imagesRows(final int height, final boolean running) {
        return rowsOver(SERVERS_ROW0, IMAGES_PITCH, running ? RUN_ROOM : IMAGES_ROOM, statusTop(height));
    }

    /** How many alerts show at once over the buttons and what the network alerts on. */
    public static int alertsRows(final int height) {
        return rowsOver(SERVERS_ROW0, ROW_PITCH, ALERTS_ROOM, statusTop(height));
    }

    /** How many research groups show at once over the two paragraphs. */
    public static int researchRows(final int height) {
        return rowsOver(JOBS_ROW0, ROW_PITCH, RESEARCH_ROOM, statusTop(height));
    }

    /** Machine {@code index} of an install's grid, under {@code rows} package rows: its x and y. */
    public static int[] machine(final int rows, final int index, final int width) {
        final int step = Math.min(MACHINE_STEP, (right(width) - LEFT - MACHINE_BAR_X - MACHINE_BAR_W)
                / (MACHINES_ACROSS - 1));
        return new int[] {LEFT + (index % MACHINES_ACROSS) * step,
            under(SERVERS_ROW0, IMAGES_PITCH, rows, IMAGES_ROOM + 80 + (index / MACHINES_ACROSS) * 24)};
    }

    /** How many of Monitoring's cards stand side by side. */
    public static int cardColumns(final int width) {
        return Math.max(1, (right(width) - LEFT - CARD_W) / CARD_STEP_X + 1);
    }

    /** How many rows of Monitoring's cards show at once. */
    public static int cardRows(final int height) {
        return Math.max(1, (statusTop(height) - GAP - CARD_TOP - CARD_H) / CARD_STEP_Y + 1);
    }

    /** Monitoring card {@code index} of the ones shown, {@code across} side by side: its x and y. */
    public static int[] card(final int index, final int across) {
        return new int[] {LEFT + (index % across) * CARD_STEP_X, CARD_TOP + (index / across) * CARD_STEP_Y};
    }

    /** The Jobs tab at its fullest: every row it shows, the chosen job's facts and the bottom buttons. */
    public static GuiLayout jobs(final int width, final int height) {
        final GuiLayout l = frame(width, height);
        final int r = right(width);
        final int rows = jobsRows(height);
        l.box("table", LEFT, y(JOBS_HEADER), r - LEFT, under(JOBS_ROW0, ROW_PITCH, rows, 0) - y(JOBS_HEADER));
        final int facts = under(JOBS_ROW0, ROW_PITCH, rows, 14);
        l.box("facts", LEFT, facts, r - LEFT, under(JOBS_ROW0, ROW_PITCH, rows, FACTS_ROOM) - facts);
        l.box("buttons", LEFT, bottomButtons(height), r - LEFT, BUTTON_H);
        return l;
    }

    /**
     * The Inventory tab at its fullest: the groups with "New group..." and its hint, every server row it shows, the
     * form, its notes where they fit, and the buttons at the foot.
     */
    public static GuiLayout inventory(final int width, final int height) {
        final GuiLayout l = new GuiLayout(width, height);
        final int r = right(width);
        l.box("strip", 0, 0, width, STRIP_H);
        l.box("status", 0, statusTop(height), width, STATUS_H);
        final int groups = groupsShown(height);
        l.box("groups", 0, groupRow(0), GROUPS_W, newGroupButton(groups) - groupRow(0));
        l.box("new_group", LEFT, newGroupButton(groups), GROUPS_W - LEFT, BUTTON_H);
        l.box("group_hint", LEFT, newGroupButton(groups) + GROUP_HINT_DY, GROUPS_W - LEFT,
                GROUP_HINT_LINES * GROUP_HINT_PITCH);
        final int notes = notesFit(height, NOTES_SHOWN) ? NOTES_SHOWN : 0;
        final int rows = serversRows(height, notes);
        l.box("servers", SERVERS_BAND_X, y(SERVERS_HEADER), r - SERVERS_BAND_X,
                under(SERVERS_ROW0, ROW_PITCH, rows, 0) - y(SERVERS_HEADER));
        for (int i = 0; i < FORM_FIELDS; i++) {
            l.box("field_" + i, FORM_FIELD_X, formField(rows, i), r - FORM_FIELD_X, FIELD_H);
        }
        if (notes > 0) {
            l.box("notes", SERVERS_X, notesY(rows), r - SERVERS_X, notes * NOTE_PITCH);
        }
        l.box("buttons", SERVERS_X, bottomButtons(height), r - SERVERS_X, BUTTON_H);
        return l;
    }

    /** The Images tab at its fullest: every package row, its buttons and an install's grid of machines. */
    public static GuiLayout images(final int width, final int height) {
        final GuiLayout l = frame(width, height);
        final int r = right(width);
        final int rows = imagesRows(height, true);
        l.box("table", LEFT, y(SERVERS_HEADER), r - LEFT,
                under(SERVERS_ROW0, IMAGES_PITCH, rows, 0) - y(SERVERS_HEADER));
        final int buttons = under(SERVERS_ROW0, IMAGES_PITCH, rows, 6);
        l.box("buttons", LEFT, buttons, r - LEFT, BUTTON_H);
        for (int i = 0; i < MACHINES; i++) {
            final int[] at = machine(rows, i, width);
            l.box("machine_" + i, at[0], at[1], MACHINE_BAR_X + MACHINE_BAR_W, len(12));
        }
        return l;
    }

    /** The Alerts tab at its fullest: every alert it shows, the buttons and what the network alerts on. */
    public static GuiLayout alerts(final int width, final int height) {
        final GuiLayout l = frame(width, height);
        final int r = right(width);
        final int rows = alertsRows(height);
        l.box("table", LEFT, y(SERVERS_HEADER), r - LEFT,
                under(SERVERS_ROW0, ROW_PITCH, rows, 0) - y(SERVERS_HEADER));
        final int buttons = under(SERVERS_ROW0, ROW_PITCH, rows, 10);
        l.box("buttons", LEFT, buttons, r - LEFT, BUTTON_H);
        l.box("line", LEFT, under(SERVERS_ROW0, ROW_PITCH, rows, 46), r - LEFT, len(14));
        return l;
    }

    /** The Monitoring tab at its fullest: every row of cards. */
    public static GuiLayout monitoring(final int width, final int height) {
        final GuiLayout l = frame(width, height);
        final int across = cardColumns(width);
        for (int i = 0; i < across * cardRows(height); i++) {
            final int[] at = card(i, across);
            l.box("card_" + i, at[0], at[1], CARD_W, CARD_H);
        }
        return l;
    }

    /*
     * As many rows as leave {@code after} screen px under them, and a little more, over {@code bottom}; the least a
     * list shows however little there is.
     */
    private static int rowsOver(final int row0, final int pitch, final int after, final int bottom) {
        int rows = LEAST_ROWS;
        while (under(row0, pitch, rows + 1, after) + GAP <= bottom) {
            rows++;
        }
        return rows;
    }

    /* The strip and the status line every tab has. */
    private static GuiLayout frame(final int width, final int height) {
        final GuiLayout l = new GuiLayout(width, height);
        l.box("strip", 0, 0, width, STRIP_H);
        l.box("status", 0, statusTop(height), width, STATUS_H);
        return l;
    }
}

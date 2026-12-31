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
 * Where everything of Frames' Services window stands (computers/docs/design/internet.md): a management console with
 * one page, "Services (Local)", the services' table with their name, status and startup type, the Actions pane naming
 * the service picked with its links, and the dialog of its properties. The window draws from these numbers and its
 * test checks them.
 */
public final class FramesServicesLayout {

    /** The tree on the left, which has one page. */
    public static final int TREE_W = 100;
    /** The Actions pane on the right. */
    public static final int ACTIONS_W = 100;
    /** The Actions pane's lines: the service picked (or the page), then Start or Stop, Restart, Properties, Help. */
    public static final int MOST_LINES = 5;
    /** The window's default size, its content's. */
    public static final int DEFAULT_W = 480;
    public static final int DEFAULT_H = 280;
    /** The smallest the window is let be. */
    public static final int MIN_W = 420;
    public static final int MIN_H = 160;
    /** The properties dialog: a label beside each of its rows. */
    public static final int DIALOG_W = 300;
    public static final int DIALOG_H = 156;
    public static final int DIALOG_ROW = 15;
    public static final int DIALOG_ROWS = 7;
    /** The Predictive Cache's rows: its forecast model, what it stages, its hits and its reads. */
    public static final int FORECAST_ROWS = 4;
    /** The Predictive Cache's dialog, the forecast rows and a gap taller. */
    public static final int FORECAST_H = DIALOG_H + FORECAST_ROWS * DIALOG_ROW + 4;
    public static final int LABEL_W = 86;
    public static final int BUTTON_H = 14;
    public static final int BUTTONS_W = 50;
    /** The row of the dialog that holds the Start and Stop buttons beside the service's status. */
    public static final int STATUS_ROW = 5;
    /* Where each column of the table starts, in thousandths: name, status, startup type. */
    private static final int[] COLUMNS = {0, 515, 728};

    /* The two panes on a glass too narrow for them whole: the table's words come first. */
    private static final int NARROW_FROM = 440;
    private static final int NARROW_TREE_W = 62;
    private static final int NARROW_ACTIONS_W = 74;

    private FramesServicesLayout() {
    }

    /** How wide the tree is in a window {@code width} wide. */
    public static int treeW(final int width) {
        return width < NARROW_FROM ? NARROW_TREE_W : TREE_W;
    }

    /** How wide the Actions pane is in a window {@code width} wide. */
    public static int actionsW(final int width) {
        return width < NARROW_FROM ? NARROW_ACTIONS_W : ACTIONS_W;
    }

    /** Where column {@code column} of the table starts, inside a table {@code tableW} wide. */
    public static int columnX(final int tableW, final int column) {
        return MmcLayout.columnX(tableW, COLUMNS[column]);
    }

    /** How many columns the table has. */
    public static int columns() {
        return COLUMNS.length;
    }

    /** Where the dialog's row {@code row} stands, under its title bar at {@code top}. */
    public static int dialogRowY(final int top, final int row) {
        return top + MmcLayout.PAD + row * DIALOG_ROW;
    }

    /** The window laid out {@code width} by {@code height}, with every line of the Actions pane; for its test. */
    public static GuiLayout layout(final int width, final int height) {
        return MmcLayout.layout(width, height, treeW(width), actionsW(width), 1, MOST_LINES, 0);
    }

    /**
     * The properties dialog, from its top left corner: "label0" on, "value0" on, "startup", "status", "start", "stop",
     * "recovery", "ok" and "cancel". The window places the dialog's parts from it and its test checks it.
     */
    public static GuiLayout dialog() {
        return dialog(false);
    }

    /**
     * The properties dialog; for the Predictive Cache ({@code forecast}) taller, its forecast model and what the model
     * gives it in four rows between its status and the recovery box (computers/docs/design/ai.md).
     */
    public static GuiLayout dialog(final boolean forecast) {
        final int height = forecast ? FORECAST_H : DIALOG_H;
        final GuiLayout layout = new GuiLayout(DIALOG_W, height);
        final int top = MmcLayout.DIALOG_TOP;
        final int pad = MmcLayout.PAD;
        final int valueX = pad + LABEL_W;
        final int valueW = DIALOG_W - valueX - pad;
        for (int row = 0; row < DIALOG_ROWS - 1; row++) {
            layout.textBox("label" + row, pad, dialogRowY(top, row) + 2, LABEL_W - pad, MmcLayout.LINE_H_TEXT);
        }
        for (int row = 0; row < STATUS_ROW - 1; row++) {
            layout.textBox("value" + row, valueX, dialogRowY(top, row) + 2, valueW, MmcLayout.LINE_H_TEXT);
        }
        layout.box("startup", valueX, dialogRowY(top, STATUS_ROW - 1), valueW, BUTTON_H);
        final int statusW = valueW - 2 * BUTTONS_W - 2 * pad;
        layout.textBox("status", valueX, dialogRowY(top, STATUS_ROW) + 2, statusW, MmcLayout.LINE_H_TEXT);
        layout.box("start", valueX + statusW + pad, dialogRowY(top, STATUS_ROW), BUTTONS_W, BUTTON_H);
        layout.box("stop", valueX + statusW + 2 * pad + BUTTONS_W, dialogRowY(top, STATUS_ROW), BUTTONS_W, BUTTON_H);
        if (forecast) {
            for (int row = 0; row < FORECAST_ROWS; row++) {
                final int y = forecastRowY(top, row);
                layout.textBox("forecastLabel" + row, pad, y + 2, LABEL_W - pad, MmcLayout.LINE_H_TEXT);
                if (row == 0) {
                    layout.box("forecast", valueX, y, valueW, BUTTON_H);
                } else {
                    layout.textBox("forecastValue" + row, valueX, y + 2, valueW, MmcLayout.LINE_H_TEXT);
                }
            }
        }
        final int recoveryY = forecast ? forecastRowY(top, FORECAST_ROWS) : dialogRowY(top, DIALOG_ROWS - 1);
        layout.box("recovery", valueX, recoveryY, valueW, MmcLayout.LINE_H_TEXT);
        layout.box("ok", DIALOG_W - 2 * pad - 2 * BUTTONS_W, height - pad - BUTTON_H, BUTTONS_W, BUTTON_H);
        layout.box("cancel", DIALOG_W - pad - BUTTONS_W, height - pad - BUTTON_H, BUTTONS_W, BUTTON_H);
        return layout;
    }

    /** The y of the forecast row {@code row}, below the status, a gap between, in a dialog starting at {@code top}. */
    public static int forecastRowY(final int top, final int row) {
        return dialogRowY(top, DIALOG_ROWS - 1) + 4 + row * DIALOG_ROW;
    }
}

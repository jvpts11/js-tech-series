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
 * The quantum computer's console (computers/docs/design/quantum.md): its header with its name and state; on the left
 * its cryostat, the plates of the chandelier from the top with each one's temperature beside it, and what it is doing
 * at the foot; on the right its power button over four readouts (the qubits, the gates, the mixing chamber and the
 * draw); under them the problems it holds, where a computer keeps its inventory, the CALIBRATE and HELIUM LINE
 * switches and the lamps.
 */
public final class QuantumComputerLayout {

    public static final int WIDTH = 268;
    public static final int HEIGHT = 240;
    /** The header strip. */
    public static final int HEADER_X = 6;
    public static final int HEADER_Y = 6;
    public static final int HEADER_W = 256;
    public static final int HEADER_H = 15;
    /** Where the name well ends, short of the right column. */
    public static final int WELL_RIGHT = 182;
    /** The right column: the power button, then the readouts under it. */
    public static final int RIGHT_X = 188;
    public static final int RIGHT_W = 72;
    public static final int POWER_Y = 26;
    public static final int POWER_H = 16;
    public static final int READOUT_Y = 46;
    public static final int READOUT_PITCH = 20;
    public static final int READOUT_H = 18;
    public static final int READOUTS = 4;
    /** The cryostat's panel, its caption and the maker's stripes along its top. */
    public static final int PANEL_X = 8;
    public static final int PANEL_Y = 30;
    public static final int PANEL_W = 174;
    public static final int PANEL_H = 120;
    public static final int CAPTION_X = PANEL_X + 4;
    public static final int CAPTION_Y = PANEL_Y + 3;
    public static final int STRIPES_X = PANEL_X + PANEL_W - 24;
    public static final int STRIPES_W = 18;
    public static final int STRIPES_H = 7;
    /** The cryostat inside it. */
    public static final int CRYOSTAT_X = PANEL_X + 4;
    public static final int CRYOSTAT_Y = PANEL_Y + 11;
    public static final int CRYOSTAT_W = PANEL_W - 8;
    public static final int CRYOSTAT_H = PANEL_H - 15;
    /** The chandelier's picture, and the middle all of it hangs on, clear of what is written at the foot. */
    public static final int CHANDELIER_Y = CRYOSTAT_Y + 4;
    public static final int CHANDELIER_W = 72;
    public static final int CHANDELIER_H = 82;
    public static final int MIDDLE_X = CRYOSTAT_X + 84;
    /** Its first gold plate, under the steel one, and how far under it the next is. */
    public static final int PLATE_Y = CHANDELIER_Y + 13;
    public static final int PLATE_PITCH = 16;
    public static final int PLATES = 5;
    /** The processor's can, hanging from the last plate. */
    public static final int CAN_Y = CHANDELIER_Y + CHANDELIER_H;
    public static final int CAN_W = 16;
    public static final int CAN_H = 15;
    /** What it is doing, at the cryostat's foot: lines beside the chandelier, the last at this height, and a bar. */
    public static final int DOING_X = PANEL_X + 8;
    public static final int DOING_Y = PANEL_Y + PANEL_H - 22;
    /** The room its lines have before the chandelier's lower plates, how far apart they are, and the most there are. */
    public static final int DOING_W = 58;
    public static final int DOING_PITCH = 8;
    public static final int DOING_LINES = 5;
    public static final int BAR_Y = PANEL_Y + PANEL_H - 14;
    public static final int BAR_W = 70;
    public static final int BAR_H = 4;
    /** The problems it holds. */
    public static final int JOBS_X = 8;
    public static final int JOBS_Y = 156;
    public static final int JOBS_W = 166;
    public static final int JOBS_H = 78;
    public static final int JOB_X = JOBS_X + 3;
    public static final int JOB_Y = JOBS_Y + 12;
    public static final int JOB_W = 160;
    public static final int JOB_H = 19;
    public static final int JOB_PITCH = 21;
    public static final int JOBS = 3;
    /** The service panel beside them: the two switches and the lamps under them. */
    public static final int SERVICE_X = 176;
    public static final int SERVICE_W = 84;
    public static final int CALIBRATE_Y = 155;
    public static final int HELIUM_Y = 171;
    public static final int SWITCH_H = 13;
    public static final int LAMPS_Y = 190;
    public static final int LAMPS_H = 20;
    /* Half of each gold plate's width in the picture, from the top. */
    private static final int[] HALVES = {34, 30, 26, 22, 17};

    private QuantumComputerLayout() {
    }

    /** Readout {@code index} under the power button. */
    public static int readoutY(final int index) {
        return READOUT_Y + index * READOUT_PITCH;
    }

    /** Where plate {@code index} hangs, from the top. */
    public static int plateY(final int index) {
        return PLATE_Y + index * PLATE_PITCH;
    }

    /** Half the width of plate {@code index}. */
    public static int plateHalf(final int index) {
        return HALVES[index];
    }

    /** Where problem {@code index} is written. */
    public static int jobY(final int index) {
        return JOB_Y + index * JOB_PITCH;
    }

    /** The console, its panels, its buttons and its rows as solids, the header's words and the cryostat as bounds. */
    public static GuiLayout layout() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.textBox("header", HEADER_X, HEADER_Y, HEADER_W, HEADER_H);
        l.textBox("panel", PANEL_X, PANEL_Y, PANEL_W, PANEL_H);
        l.box("chandelier", MIDDLE_X - CHANDELIER_W / 2, CHANDELIER_Y, CHANDELIER_W, CHANDELIER_H);
        l.box("can", MIDDLE_X - CAN_W / 2, CAN_Y, CAN_W, CAN_H);
        l.box("bar", DOING_X, BAR_Y, BAR_W, BAR_H);
        l.box("power", RIGHT_X, POWER_Y, RIGHT_W, POWER_H);
        for (int n = 0; n < READOUTS; n++) {
            l.box("readout" + n, RIGHT_X, readoutY(n), RIGHT_W, READOUT_H);
        }
        l.textBox("jobs", JOBS_X, JOBS_Y, JOBS_W, JOBS_H);
        for (int n = 0; n < JOBS; n++) {
            l.box("job" + n, JOB_X, jobY(n), JOB_W, JOB_H);
        }
        l.box("calibrate", SERVICE_X, CALIBRATE_Y, SERVICE_W, SWITCH_H);
        l.box("helium_line", SERVICE_X, HELIUM_Y, SERVICE_W, SWITCH_H);
        l.box("lamps", SERVICE_X, LAMPS_Y, SERVICE_W, LAMPS_H);
        return l;
    }
}

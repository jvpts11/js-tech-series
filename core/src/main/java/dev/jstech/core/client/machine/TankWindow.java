/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.machine;

import static dev.jstech.core.machine.MachineScreenLayout.ARROW_REACH;
import static dev.jstech.core.machine.MachineScreenLayout.ARROW_WIDTH;
import static dev.jstech.core.machine.MachineScreenLayout.PROCESS_RIGHT;
import static dev.jstech.core.machine.MachineScreenLayout.PROCESS_X;
import static dev.jstech.core.machine.MachineScreenLayout.PROCESS_Y;

import dev.jstech.core.machine.MachineBlockEntity;
import dev.jstech.core.machine.MachineScreenLayout;
import dev.jstech.core.machine.ProcessingMachineBlockEntity;

/**
 * What the process window of the standard face shows of a machine that works on liquids alone, with no slot to put
 * there: its tanks in at the left, its tanks out at the right, each a sight glass with the name of what it holds under
 * it, and between them the arrow its work lights.
 */
final class TankWindow {

    /* How far in from the window's edges and from the arrow the glasses stand, and the most each side has room for. */
    private static final int EDGE = 6;
    private static final int MOST_A_SIDE = 3;
    private static final int GLASS_Y = PROCESS_Y + 10;
    private static final int GLASS_HEIGHT = 34;
    private static final int GLASS_WIDTH = 8;
    private static final int LABEL_Y = GLASS_Y + GLASS_HEIGHT + 6;
    private static final int LABEL_GAP = 2;
    private static final int ARROW_X = (PROCESS_X + PROCESS_RIGHT - ARROW_WIDTH) / 2;
    private static final int ARROW_Y = GLASS_Y + GLASS_HEIGHT / 2;
    private static final int LEFT = PROCESS_X + EDGE;
    private static final int RIGHT = ARROW_X + ARROW_WIDTH + EDGE;
    private static final int SIDE_WIDTH = ARROW_X - EDGE - LEFT;

    private TankWindow() {
    }

    /** Whether {@code machine}'s window shows its tanks: it has some, few enough to stand there, and no slot at all. */
    static boolean of(final MachineBlockEntity machine) {
        if (!(machine instanceof ProcessingMachineBlockEntity processing)) {
            return false;
        }
        final ProcessingMachineBlockEntity.Layout layout = processing.layout();
        return layout.inputs() == 0 && layout.outputs() == 0 && layout.inputTanks() + layout.outputTanks() > 0
                && layout.inputTanks() <= MOST_A_SIDE && layout.outputTanks() <= MOST_A_SIDE;
    }

    /** Draws them, the arrow lit for {@code share} of the work done. */
    static void draw(final MachineView v, final ProcessingMachineBlockEntity.Layout layout, final double share) {
        side(v, LEFT, layout.inputTanks(), 0);
        side(v, RIGHT, layout.outputTanks(), layout.inputTanks());
        MachineArt.arrow(v.g(), v.x(ARROW_X), v.y(ARROW_Y), share, MachineArt.PALETTE.get().lampRun());
    }

    /** Whether the arrow is at ({@code x}, {@code y}) of the face. */
    static boolean onArrow(final double x, final double y) {
        return MachineScreenLayout.on(x, y, ARROW_X, ARROW_Y - ARROW_REACH, ARROW_WIDTH, 2 * ARROW_REACH + 2);
    }

    /** Whether one of its glasses, or the name under it, is at ({@code x}, {@code y}) of the face. */
    static boolean onGlasses(final double x, final double y) {
        final int height = LABEL_Y + 6 - (GLASS_Y - 4);
        return MachineScreenLayout.on(x, y, LEFT, GLASS_Y - 4, SIDE_WIDTH, height)
                || MachineScreenLayout.on(x, y, RIGHT, GLASS_Y - 4, SIDE_WIDTH, height);
    }

    /* So many glasses spread over a side of the window that starts at {@code left}, the first of tank {@code first}. */
    private static void side(final MachineView v, final int left, final int count, final int first) {
        for (int i = 0; i < count; i++) {
            final int room = SIDE_WIDTH / count;
            final int middle = left + room * i + room / 2;
            StandardFace.glass(v, middle - GLASS_WIDTH / 2, GLASS_Y, GLASS_HEIGHT, first + i);
            final String held = MachineArt.fitWords(v.font(), StandardFace.symbol(v.machine(), first + i),
                    room - LABEL_GAP);
            MachineArt.text(v.g(), v.font(), held, v.x(middle) - MachineArt.width(v.font(), held) / 2,
                    v.y(LABEL_Y), MachineArt.PALETTE.get().insetInk());
        }
    }
}

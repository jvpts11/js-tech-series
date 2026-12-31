/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.computers.os.media.EjectButton;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * Where a machine's front carries the drives of its 5.25-inch bays and its USB ports, whatever machine it is: a small
 * computer's case or a Mainframe's I/O Module, which is built of the same drives. Every edge is in sixty-fourths of a
 * block, counted from the front's top left as the front is seen, as {@link FrontArea} and {@link EjectButton} measure.
 *
 * <p>The drives are the same parts wherever they are mounted, so where the eject button, the open tray and a stick
 * stand against the bezel or the socket is said here once. Free of Minecraft types, so it is testable without the game.
 */
public interface IFrontLayout {

    /** Sixty-fourths to a texel of a front. */
    int UNIT = 2;
    /** How far a stick in a port stands out of the front, in sixty-fourths: its body, past its plug. */
    int STICK_OUT = 18;
    /** How far an open tray stands out of its bay, in sixty-fourths: all of it but the end still in the drive. */
    int TRAY_OUT = 31;
    /** A bay lower than this has no room for a drive's own bezel, as the pizza boxes' and the slim workstations' do. */
    int LOW_BAY = 8;
    /** Where the key of a low bay's drive begins and ends, from the bay's right end. */
    int KEY_LEFT = 6;
    int KEY_RIGHT = 2;

    /** Each 5.25-inch bay, top first: the bezel of the part in it. */
    List<FrontArea> bays();

    /** Each USB port, first to last: its socket. */
    List<FrontArea> ports();

    /**
     * The eject button of a drive of {@code kind} in bay {@code bay}, where its bezel draws it near the bezel's right
     * end; null for the hot-swap bay, which has none, and for a bay the front does not have.
     */
    @Nullable
    default EjectButton ejectButton(final int bay, final BayDriveSpec.Kind kind) {
        if (bay < 0 || bay >= bays().size()) {
            return null;
        }
        final FrontArea at = bays().get(bay);
        if (at.bottom() - at.top() < LOW_BAY) {
            // A workstation's low bay has a key of its own at its right end, whatever the drive.
            return kind == BayDriveSpec.Kind.HOT_SWAP ? null
                    : new EjectButton(at.right() - KEY_LEFT, at.top() + 1, at.right() - KEY_RIGHT, at.bottom() - 1, 0);
        }
        // The bezels paint their button in from their right end, a texel high: from the end, in texels, and down.
        final int[] button = switch (kind) {
            case CD -> new int[] {5, 2, 3};
            case DVD -> new int[] {4, 2, 4};
            case BLU_RAY -> new int[] {4, 2, 3};
            case HOT_SWAP -> null;
        };
        if (button == null) {
            return null;
        }
        final int top = at.top() + UNIT * button[2];
        return new EjectButton(at.right() - UNIT * button[0], top, at.right() - UNIT * button[1], top + UNIT, 0);
    }

    /** Where a stick in port {@code port} stands out of the front: round its socket, its body a little wider. */
    default FrontArea stick(final int port) {
        final FrontArea socket = ports().get(port);
        return new FrontArea(socket.left() - 1, socket.top() - 1, socket.right() + 1, socket.bottom() + 1);
    }

    /** Where the open tray of the drive in bay {@code bay} stands out of the front, the disc lying on it taken in. */
    default FrontArea tray(final int bay) {
        final FrontArea bezel = bays().get(bay);
        // Four in from each end of its bezel, and as far down it as the drive's mouth.
        return new FrontArea(bezel.left() + 4, bezel.top() + 3, bezel.right() - 4, bezel.top() + 8);
    }
}

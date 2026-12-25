/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.computers.hardware.FrontArea;
import dev.jstech.computers.hardware.IFrontLayout;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Where the front of a Mainframe's I/O Module carries what a click works: its two 5.25-inch bays and the drive in each,
 * its USB ports and the peripheral port the console cable runs from. The module is two blocks tall, and every edge is
 * counted from the top left of the upper one, in sixty-fourths of a block, down through the lower: the ports lie across
 * the seam between the two. Each is where the module's model draws the part, so a click lands on what the player sees.
 *
 * @param bays       each bay, top first: the bezel of the part in it, or of the blank plate over an empty one
 * @param ports      each USB port, first to last: its socket
 * @param peripheral the peripheral port
 */
public record IoModuleLayout(List<FrontArea> bays, List<FrontArea> ports, FrontArea peripheral)
        implements IFrontLayout {

    /** How tall the front is: two blocks. */
    public static final int HEIGHT = 128;
    /* How tall a bay's bezel is, and how far below the first the second lies. */
    private static final int BAY_HEIGHT = 10;
    private static final int BAY_PITCH = 18;
    /* Where the row of ports lies, how far in its first is, how far apart they are and how wide each socket is. */
    private static final int PORT_TOP = 62;
    private static final int PORT_BOTTOM = 68;
    private static final int PORT_LEFT = 12;
    private static final int PORT_PITCH = 12;
    private static final int PORT_WIDTH = 8;
    private static final int NARROW_PORT_WIDTH = 6;
    private static final FrontArea PERIPHERAL = new FrontArea(42, 79, 54, 86);
    /* The bezels of the small computers' cases of each style's era, whose drives the bays hold. */
    private static final Map<MainframeStyle, IoModuleLayout> LAYOUTS = layouts();

    public IoModuleLayout {
        bays = List.copyOf(bays);
        ports = List.copyOf(ports);
    }

    /** The front of the I/O Module of {@code style}. */
    public static IoModuleLayout of(final MainframeStyle style) {
        return LAYOUTS.get(style);
    }

    private static Map<MainframeStyle, IoModuleLayout> layouts() {
        final Map<MainframeStyle, IoModuleLayout> out = new EnumMap<>(MainframeStyle.class);
        out.put(MainframeStyle.VINTAGE, front(10, 24, 0, PORT_WIDTH));
        out.put(MainframeStyle.STARFLARE, front(10, 24, 0, PORT_WIDTH));
        out.put(MainframeStyle.LEGACY, front(10, 24, 2, PORT_WIDTH));
        out.put(MainframeStyle.HYPERDOME, front(10, 24, 2, PORT_WIDTH));
        out.put(MainframeStyle.TRANSITION, front(12, 24, 4, PORT_WIDTH));
        out.put(MainframeStyle.HYPERDOME_2, front(12, 24, 4, PORT_WIDTH));
        out.put(MainframeStyle.STANDARD, front(10, 26, 4, PORT_WIDTH));
        out.put(MainframeStyle.EXA, front(10, 26, 4, PORT_WIDTH));
        out.put(MainframeStyle.ADVANCED, front(10, 26, 4, NARROW_PORT_WIDTH));
        return out;
    }

    /* A front from where its bays begin across, the top of the first, and its ports, how many and how wide. */
    private static IoModuleLayout front(final int bayLeft, final int bayTop, final int ports, final int portWidth) {
        final List<FrontArea> bays = new ArrayList<>(2);
        for (int bay = 0; bay < 2; bay++) {
            final int top = bayTop + bay * BAY_PITCH;
            // The bays stand in the middle of the front.
            bays.add(new FrontArea(bayLeft, top, 64 - bayLeft, top + BAY_HEIGHT));
        }
        final List<FrontArea> sockets = new ArrayList<>(ports);
        for (int port = 0; port < ports; port++) {
            final int left = PORT_LEFT + port * PORT_PITCH;
            sockets.add(new FrontArea(left, PORT_TOP, left + portWidth, PORT_BOTTOM));
        }
        return new IoModuleLayout(bays, sockets, PERIPHERAL);
    }
}

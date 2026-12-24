/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The little pictures inside the Network Manager's Map icons, ten pixels square, one for each kind of thing it draws:
 * the Mainframe's row of modules, a server's drive bays, a computer's screen, a supercomputer's stacked nodes, an
 * access point's aerial, the WAN gateway's globe, a portable, a router's ports, a datacenter section's folder, and the
 * cloud of a federated network.
 */
final class MapGlyphs {

    private MapGlyphs() {
    }

    /** The picture of a node of {@code kind}, as the node list names its kinds. */
    static Kind of(final int kind) {
        return switch (kind) {
            case NetworkNodeInfo.KIND_MAINFRAME, NetworkNodeInfo.KIND_SUBFRAME -> Kind.MAINFRAME;
            case NetworkNodeInfo.KIND_SERVER, NetworkNodeInfo.KIND_SUPERCOMPUTER_NODE -> Kind.SERVER;
            case NetworkNodeInfo.KIND_SUPERCOMPUTER, NetworkNodeInfo.KIND_CLUSTER_MANAGEMENT -> Kind.SUPERCOMPUTER;
            case NetworkNodeInfo.KIND_ACCESS_POINT -> Kind.AERIAL;
            case NetworkNodeInfo.KIND_WAN_GATEWAY -> Kind.GLOBE;
            case NetworkNodeInfo.KIND_PDA, NetworkNodeInfo.KIND_SMARTPHONE, NetworkNodeInfo.KIND_TABLET ->
                    Kind.PORTABLE;
            default -> Kind.SCREEN;
        };
    }

    /** Draws {@code kind}'s picture with its top left at {@code (x, y)}, in {@code ink} on {@code ground}. */
    static void draw(final GuiGraphics g, final Kind kind, final int x, final int y, final int ink, final int ground) {
        switch (kind) {
            case MAINFRAME -> {
                g.fill(x, y + 2, x + 10, y + 8, ink);
                for (int i = 1; i < 10; i += 2) {
                    g.fill(x + i, y + 3, x + i + 1, y + 7, ground);
                }
            }
            case SERVER -> {
                g.fill(x, y + 1, x + 10, y + 9, ink);
                g.fill(x + 1, y + 3, x + 9, y + 4, ground);
                g.fill(x + 1, y + 6, x + 9, y + 7, ground);
            }
            case SCREEN -> {
                g.fill(x, y, x + 10, y + 7, ink);
                g.fill(x + 1, y + 1, x + 9, y + 6, ground);
                g.fill(x + 3, y + 8, x + 7, y + 10, ink);
            }
            case SUPERCOMPUTER -> {
                for (int i = 0; i < 3; i++) {
                    g.fill(x + 1, y + 1 + i * 3, x + 9, y + 3 + i * 3, ink);
                }
            }
            case AERIAL -> {
                g.fill(x + 4, y + 2, x + 6, y + 10, ink);
                g.fill(x + 1, y, x + 3, y + 2, ink);
                g.fill(x + 7, y, x + 9, y + 2, ink);
            }
            case GLOBE -> {
                g.fill(x + 2, y, x + 8, y + 10, ink);
                g.fill(x, y + 2, x + 10, y + 8, ink);
                g.fill(x + 4, y + 1, x + 6, y + 9, ground);
                g.fill(x + 1, y + 4, x + 9, y + 6, ground);
            }
            case PORTABLE -> {
                g.fill(x + 2, y, x + 8, y + 10, ink);
                g.fill(x + 3, y + 1, x + 7, y + 8, ground);
            }
            case ROUTER -> {
                g.fill(x, y + 3, x + 10, y + 8, ink);
                for (int i = 1; i < 10; i += 3) {
                    g.fill(x + i, y + 6, x + i + 2, y + 7, ground);
                }
                g.fill(x + 2, y + 1, x + 3, y + 3, ink);
                g.fill(x + 7, y + 1, x + 8, y + 3, ink);
            }
            case SECTION -> {
                g.fill(x, y + 2, x + 4, y + 3, ink);
                g.fill(x, y + 3, x + 10, y + 9, ink);
                g.fill(x + 1, y + 4, x + 9, y + 5, ground);
            }
            case CLOUD -> {
                g.fill(x + 1, y + 4, x + 9, y + 8, ink);
                g.fill(x + 2, y + 2, x + 6, y + 4, ink);
                g.fill(x + 5, y + 3, x + 8, y + 4, ink);
            }
        }
    }

    /** The pictures. */
    enum Kind {
        MAINFRAME,
        SERVER,
        SCREEN,
        SUPERCOMPUTER,
        AERIAL,
        GLOBE,
        PORTABLE,
        ROUTER,
        SECTION,
        CLOUD
    }
}

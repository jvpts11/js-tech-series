/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;

/** The colours of the Network Manager's pages that mean something, the same on every system: app/net_manager. */
@PaletteHolder
final class NetManagerPalette {

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/net_manager",
            new Colours(0xFF2A9A4A, 0xFFE09A1A, 0xFFD8402C, 0xFF3DAEE9, 0xFFF0A02A, 0xFF8A5AD0, 0xFF2A6FD6,
                    0xFF2A9A5A, 0xFFD08A1A, 0xFFB08AE4, 0xFFD0B8F0, 0xFF1AA89A, 0xFFD0487A,
                    0xFF1AB0C8, 0xFF3A7AE0, 0xFF8A94A4, 0xFFA07AE0, 0xFF1A9AB0,
                    0xFF2A6FD6, 0xFF3A8AE8, 0xFF2A9A5A, 0xFFC88A1A, 0xFFB0683A, 0xFF5A7A9A, 0xFF8A5AD0, 0xFF1A9AB0,
                    0xFF232629, 0xFFFFFFFF, 0xFFA8B0B8, 0xFFC08A5A, 0xFF3A2417));

    private NetManagerPalette() {
    }

    static Colours get() {
        return PALETTE.get();
    }

    /** The colour of a kind of machine, the same on every page. */
    static int kind(final int kind) {
        final Colours c = get();
        return switch (kind) {
            case NetworkNodeInfo.KIND_MAINFRAME -> c.mainframe();
            case NetworkNodeInfo.KIND_SUBFRAME -> c.subframe();
            case NetworkNodeInfo.KIND_SERVER -> c.server();
            case NetworkNodeInfo.KIND_SUPERCOMPUTER, NetworkNodeInfo.KIND_SUPERCOMPUTER_NODE -> c.supercomputer();
            case NetworkNodeInfo.KIND_CRAFTING, NetworkNodeInfo.KIND_CLUSTER_MANAGEMENT -> c.craftingComputer();
            case NetworkNodeInfo.KIND_ACCESS_POINT, NetworkNodeInfo.KIND_PDA, NetworkNodeInfo.KIND_SMARTPHONE,
                    NetworkNodeInfo.KIND_TABLET -> c.wireless();
            case NetworkNodeInfo.KIND_WAN_GATEWAY -> c.gateway();
            default -> c.personalComputer();
        };
    }

    /**
     * What is fine, what wants the eye and what is wrong; the traffic's items, crafts and files; the first page's
     * orchestration, traffic and power, and the two lighter shades of storage; the index memory and the graphics
     * memory; the cables, fibre, HBW, Ethernet, the air and the line to another network; each kind of machine; the card
     * under the pointer with its words, and a player's face with its hair.
     */
    record Colours(int good, int warn, int bad, int items, int crafts, int files, int orchestration, int traffic,
                   int power, int storageSecond, int storageThird, int memory, int graphics, int fibre, int hbw,
                   int ethernet, int air, int wan, int mainframe, int subframe, int server, int supercomputer,
                   int craftingComputer, int personalComputer, int wireless, int gateway, int card, int cardInk,
                   int cardDim, int face, int hair) {
    }
}

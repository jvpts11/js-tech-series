/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import net.minecraft.core.Direction;

import java.util.List;

/**
 * The Server Router's faces (computers/docs/design/servers-and-racks.md): one input face, where the network comes in,
 * turned toward the player who placed it, and the five others each a datacenter section's, numbered as their tags
 * read: DC1 clockwise of the input, DC2 its back, DC3 counter-clockwise of it, DC4 its top and DC5 its bottom.
 */
public final class ServerRouterFaces {

    /** The section number of the input face, which is no section. */
    public static final int INPUT = 0;
    /** How many datacenter faces a router has. */
    public static final int SECTIONS = 5;

    private ServerRouterFaces() {
    }

    /** The input face of a router facing {@code facing}: its front. */
    public static Direction input(final Direction facing) {
        return facing;
    }

    /** The datacenter faces of a router facing {@code facing}, DC1 first. */
    public static List<Direction> sections(final Direction facing) {
        return List.of(facing.getClockWise(), facing.getOpposite(), facing.getCounterClockWise(), Direction.UP,
                Direction.DOWN);
    }

    /** The number of {@code face} on a router facing {@code facing}: 1 to 5 for a section, {@link #INPUT} for input. */
    public static int numberOf(final Direction facing, final Direction face) {
        return sections(facing).indexOf(face) + 1;
    }
}

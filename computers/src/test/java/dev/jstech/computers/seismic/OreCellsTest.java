/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.seismic;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class OreCellsTest {

    @Test
    void pack_keepsEachPartApart() {
        final long cell = OreCells.pack(37, 200, -58, 5);
        assertEquals(37, OreCells.dx(cell));
        assertEquals(200, OreCells.dz(cell));
        assertEquals(-58, OreCells.y(cell));
        assertEquals(5, OreCells.kind(cell));
    }

    @Test
    void bodies_joinsTouchingBlocksOfOneKind() {
        final List<OreCells.Body> bodies = OreCells.bodies(List.of(OreCells.pack(10, 10, 20, 0),
                OreCells.pack(11, 11, 21, 0), OreCells.pack(12, 11, 21, 0)));
        assertEquals(1, bodies.size());
        assertEquals(3, bodies.getFirst().blocks());
    }

    @Test
    void bodies_keepsDistantBlocksAndOtherKindsApart() {
        final List<OreCells.Body> bodies = OreCells.bodies(List.of(OreCells.pack(1, 1, 0, 0),
                OreCells.pack(40, 40, 0, 0), OreCells.pack(2, 1, 0, 1)));
        assertEquals(3, bodies.size());
    }
}

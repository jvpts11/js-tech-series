/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class ItemPieceTest {

    @Test
    void named_readsWhatAModelsBoneSays() {
        assertEquals(ItemPiece.CUT_2, ItemPiece.named("cut2").orElseThrow());
        assertEquals(ItemPiece.WHOLE, ItemPiece.named("").orElseThrow());
        assertTrue(ItemPiece.named("cut4").isEmpty());
    }

    @Test
    void numbered_readsWhatAScreensFileSays() {
        assertEquals(ItemPiece.WHOLE, ItemPiece.numbered(0).orElseThrow());
        assertEquals(ItemPiece.BIT_4, ItemPiece.numbered(7).orElseThrow());
        assertTrue(ItemPiece.numbered(8).isEmpty());
    }

    /** Whatever the picture's size, no dot of it is lost or taken twice. */
    @Test
    void cutsAndQuarters_eachMakeUpTheWhole() {
        for (final int side : new int[] {16, 32, 128}) {
            assertEquals(side * side, dots(side, List.of(ItemPiece.CUT_1, ItemPiece.CUT_2, ItemPiece.CUT_3)));
            assertEquals(side * side, dots(side, List.of(ItemPiece.BIT_1, ItemPiece.BIT_2, ItemPiece.BIT_3,
                    ItemPiece.BIT_4)));
        }
    }

    private static int dots(final int side, final List<ItemPiece> pieces) {
        return pieces.stream().mapToInt(piece -> (piece.right(side) - piece.left(side))
                * (piece.bottom(side) - piece.top(side))).sum();
    }
}

/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.machine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import dev.jstech.core.machine.FaceLayers.Cell;
import dev.jstech.core.machine.FaceLayers.CellAt;
import dev.jstech.core.machine.FaceLayers.ItemAt;
import dev.jstech.core.machine.FaceLayers.Layer;
import dev.jstech.core.model.ItemPiece;
import dev.jstech.core.model.WorkStages.Stage;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class FaceLayersTest {

    /* A gear that turns in the colour of what goes in, a light in one way of working, and a row of things. */
    private static final FaceLayers FACE = FaceLayers.of(JsonParser.parseString("""
            {
              "fps": 2,
              "stages": {"start": 1.0, "working": 2.0, "finish": 1.0},
              "cells": [[0, 0, 8, 9], [8, 0, 10, 11]],
              "layers": [
                {"tint": "feed", "frames": {"start": [[0, 3, 4], [1, 5, 6]], "working": [[1, 200, 111], -1]}},
                {"mode": "powder", "light": true, "once": true, "frames": {"working": [[0, 1, 2]]}},
                {"item": "batch", "frames": {"start": [-1, -1], "working": [0, 1]}}
              ],
              "lays": [[[10, 20, 0, 0]], [[11, 21, 0, 0], [30, 40, 0, 3]]]
            }
            """));
    private static final Layer GEAR = FACE.layers().getFirst();
    private static final Layer THINGS = FACE.layers().getLast();

    @Test
    void of_readsEachLayersKind() {
        final Layer light = FACE.layers().get(1);
        assertEquals("feed", GEAR.channel());
        assertFalse(GEAR.items() || GEAR.light() || GEAR.once(), "the gear is a plain layer: " + GEAR);
        assertTrue(light.light() && light.once() && light.mode().equals("powder"), "the light's: " + light);
        assertTrue(THINGS.items() && THINGS.channel().equals("batch"), "the things': " + THINGS);
    }

    @Test
    void cellAt_isTheFrameOfItsTime() {
        assertEquals(Optional.of(new CellAt(new Cell(0, 0, 8, 9), 3, 4)), FACE.cellAt(GEAR, Stage.START, 0.49));
        assertEquals(Optional.of(new CellAt(new Cell(8, 0, 10, 11), 5, 6)), FACE.cellAt(GEAR, Stage.START, 0.5));
        assertEquals(Optional.of(new CellAt(new Cell(8, 0, 10, 11), 200, 111)),
                FACE.cellAt(GEAR, Stage.WORKING, 0));
        assertTrue(FACE.cellAt(GEAR, Stage.WORKING, 0.5).isEmpty(), "a frame of nothing shows nothing");
    }

    @Test
    void cellAt_pastTheLastFrameStaysOnIt() {
        assertEquals(FACE.cellAt(GEAR, Stage.START, 0.9), FACE.cellAt(GEAR, Stage.START, 60));
    }

    @Test
    void cellAt_atRestIsTheStartsFirstFrame() {
        assertEquals(FACE.cellAt(GEAR, Stage.START, 0), FACE.cellAt(GEAR, Stage.REST, 5));
        assertTrue(FACE.cellAt(FACE.layers().get(1), Stage.REST, 0).isEmpty(), "what only the loop has is not there");
    }

    @Test
    void cellAt_aStageTheLayerHasNoFramesOfShowsNothing() {
        assertTrue(FACE.cellAt(GEAR, Stage.FINISH, 0).isEmpty());
    }

    @Test
    void itemsAt_areTheRowOfItsFrame() {
        assertEquals(List.of(), FACE.itemsAt(THINGS, Stage.START, 0));
        assertEquals(List.of(new ItemAt(10, 20, ItemPiece.WHOLE, 0)), FACE.itemsAt(THINGS, Stage.WORKING, 0));
        assertEquals(List.of(new ItemAt(11, 21, ItemPiece.WHOLE, 0), new ItemAt(30, 40, ItemPiece.WHOLE, 3)),
                FACE.itemsAt(THINGS, Stage.WORKING, 1.4));
    }

    @Test
    void of_refusesAFaceWithNoFrames() {
        assertThrows(IllegalArgumentException.class, () -> new FaceLayers(0, FACE.stages(), List.of(), List.of(),
                List.of(), false));
    }
}

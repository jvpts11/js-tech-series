/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class PlanBoxesTest {

    @Test
    void of_standsABoxInTheMiddleOfWhatItNeeds() {
        final List<PlanBoxes.Box> boxes = PlanBoxes.of(List.of(-1, 0, 0));
        assertEquals((boxes.get(1).x() + boxes.get(2).x()) / 2, boxes.get(0).x());
        assertEquals(0, boxes.get(0).y());
        assertEquals(boxes.get(1).y(), boxes.get(2).y());
    }

    @Test
    void of_goesStraightDownForOneUnderOne() {
        final List<PlanBoxes.Box> boxes = PlanBoxes.of(List.of(-1, 0, 1));
        assertTrue(boxes.stream().allMatch(box -> box.x() == 0));
    }

    @Test
    void of_neverLaysOneOnAnother() {
        final Random random = new Random(7);
        for (int round = 0; round < 200; round++) {
            final List<Integer> parents = new ArrayList<>(List.of(-1));
            for (int i = 1; i < 40; i++) {
                parents.add(random.nextInt(i));
            }
            final List<PlanBoxes.Box> boxes = PlanBoxes.of(parents);
            for (int a = 0; a < boxes.size(); a++) {
                assertTrue(boxes.get(a).x() >= 0, parents.toString());
                for (int b = a + 1; b < boxes.size(); b++) {
                    assertTrue(boxes.get(a).y() != boxes.get(b).y() || Math.abs(boxes.get(a).x() - boxes.get(b).x())
                            >= PlanBoxes.WIDTH, parents.toString());
                }
            }
        }
    }

    @Test
    void size_reachesTheLastBox() {
        final int[] size = PlanBoxes.size(PlanBoxes.of(List.of(-1, 0, 0)));
        assertEquals(PlanBoxes.WIDTH * 2 + PlanBoxes.APART, size[0]);
        assertEquals(PlanBoxes.HEIGHT * 2 + PlanBoxes.ROWS_APART, size[1]);
    }
}

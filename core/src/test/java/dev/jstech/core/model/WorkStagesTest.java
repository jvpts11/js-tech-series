/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.model.WorkStages.Stage;
import java.util.List;
import org.junit.jupiter.api.Test;

class WorkStagesTest {

    private static final double EPSILON = 1.0e-6;
    private static final double FRAME = 1.0 / 64.0;

    @Test
    void advance_playsTheStartOnceThenTheLoop() {
        final WorkStages stages = atRest(List.of());
        run(stages, true, 0, 1);
        assertEquals(Stage.START, stages.stage());
        assertFalse(stages.blends(), "a start is where rest was");
        run(stages, true, 1, 7);
        assertEquals(Stage.WORKING, stages.stage());
        assertFalse(stages.blends(), "the loop begins where the start ended");
    }

    @Test
    void advance_goesRoundItsLoopWhileItWorks() {
        final WorkStages stages = working(List.of());
        final int turn = stages.turn();
        run(stages, true, 0, 9);
        assertEquals(Stage.WORKING, stages.stage());
        assertEquals(1, stages.time(), 2 * FRAME);
        assertEquals(turn + 1, stages.turn(), "a round is counted");
    }

    @Test
    void advance_leavesItsLoopOnlyAtTheSecondsItSays() {
        final WorkStages stages = working(List.of(0.0, 2.0, 4.0, 6.0));
        run(stages, true, 0, 2.5);
        run(stages, false, 2.5, 3.75);
        assertEquals(Stage.WORKING, stages.stage(), "half way through something great it goes on");
        run(stages, false, 3.75, 4.25);
        assertEquals(Stage.FINISH, stages.stage());
        assertTrue(stages.blends(), "left half way, its finish is blended into");
    }

    @Test
    void advance_mayLeaveItsLoopAtItsEndForTheNextRoundsBeginning() {
        final WorkStages stages = working(List.of(0.0));
        run(stages, true, 0, 1);
        run(stages, false, 1, 7.5);
        assertEquals(Stage.WORKING, stages.stage());
        run(stages, false, 7.5, 8.25);
        assertEquals(Stage.FINISH, stages.stage());
    }

    @Test
    void advance_leavesALoopThatSaysNothingOnAnyWholeSecond() {
        final WorkStages stages = working(List.of());
        run(stages, true, 0, 2.5);
        run(stages, false, 2.5, 3.25);
        assertEquals(Stage.FINISH, stages.stage());
        assertEquals(0.25, stages.time(), 2 * FRAME);
    }

    @Test
    void advance_rideshortGapsBetweenRecipesInItsLoop() {
        final WorkStages stages = working(List.of());
        run(stages, true, 0, 2.25);
        run(stages, false, 2.25, 2.5);
        run(stages, true, 2.5, 4);
        assertEquals(Stage.WORKING, stages.stage(), "the next recipe was begun before the loop could be left");
    }

    @Test
    void advance_playsItsStartOutThoughTheWorkIsOver() {
        final WorkStages stages = atRest(List.of());
        run(stages, true, 0, 1);
        run(stages, false, 1, 4.5);
        assertEquals(Stage.START, stages.stage());
        run(stages, false, 4.5, 5.5);
        assertEquals(Stage.FINISH, stages.stage());
        assertFalse(stages.blends(), "its finish begins where its start ended");
        run(stages, false, 5.5, 11);
        assertEquals(Stage.REST, stages.stage());
        assertEquals(0, stages.time(), EPSILON);
    }

    @Test
    void advance_startsAgainOnceItsFinishIsOver() {
        final WorkStages stages = working(List.of());
        run(stages, false, 0, 1.5);
        assertEquals(Stage.FINISH, stages.stage());
        run(stages, true, 1.5, 5.5);
        assertEquals(Stage.FINISH, stages.stage(), "what it is taking away is taken away first");
        run(stages, true, 5.5, 6.5);
        assertEquals(Stage.START, stages.stage());
    }

    @Test
    void advance_findsAMachineAlreadyAtWorkInItsLoop() {
        final WorkStages stages = new WorkStages(lengths(List.of()));
        stages.advance(true, 100);
        assertEquals(Stage.WORKING, stages.stage());
        assertEquals(4, stages.time(), EPSILON);
        final int turn = stages.turn();
        stages.advance(false, 200);
        assertEquals(Stage.REST, stages.stage(), "not looked at for long, it is found as it is");
        assertNotEquals(turn, stages.turn());
    }

    @Test
    void advance_changesNothingAskedTwiceInAMoment() {
        final WorkStages stages = working(List.of());
        run(stages, true, 0, 1);
        final double time = stages.time();
        stages.advance(true, 1);
        assertEquals(time, stages.time(), EPSILON);
    }

    private static WorkStages.Lengths lengths(final List<Double> leaves) {
        return new WorkStages.Lengths(5, 8, 5, leaves);
    }

    private static WorkStages atRest(final List<Double> leaves) {
        final WorkStages stages = new WorkStages(lengths(leaves));
        stages.advance(false, 0);
        return stages;
    }

    /* One in its loop, at the beginning of a round at time 0. */
    private static WorkStages working(final List<Double> leaves) {
        final WorkStages stages = new WorkStages(lengths(leaves));
        stages.advance(true, 0);
        return stages;
    }

    private static void run(final WorkStages stages, final boolean working, final double from, final double to) {
        for (double at = from; at <= to + EPSILON; at += FRAME) {
            stages.advance(working, at);
        }
    }
}

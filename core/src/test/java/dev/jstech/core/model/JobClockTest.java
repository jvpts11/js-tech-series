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

import dev.jstech.core.model.JobClock.Moment;
import dev.jstech.core.model.JobClock.Part;
import dev.jstech.core.model.WorkStages.Lengths;
import dev.jstech.core.model.WorkStages.Stage;
import java.util.List;
import org.junit.jupiter.api.Test;

class JobClockTest {

    private static final double EPSILON = 1.0e-6;
    private static final Lengths LENGTHS = new Lengths(5, 8, 5, List.of());

    @Test
    void at_bringsWorksAndTakesAway() {
        final JobClock job = new JobClock(LENGTHS, 30, List.of());
        assertEquals(Stage.START, job.at(0).stage());
        assertEquals(2.5, job.at(2.5 / 30).time(), EPSILON);
        assertEquals(Stage.WORKING, job.at(0.5).stage());
        assertEquals(Stage.FINISH, job.at(28.0 / 30).stage());
        assertEquals(3, job.at(28.0 / 30).time(), EPSILON);
        assertEquals(5, job.at(1).time(), EPSILON, "its last moment is its finish's last");
    }

    @Test
    void at_goesRoundWholeTimesSoTheFinishBeginsWhereTheLoopEnds() {
        final JobClock job = new JobClock(LENGTHS, 30, List.of());
        // Twenty seconds of work hold two and a half rounds of eight: three are played, a little faster.
        assertEquals(0, job.at(5.0 / 30 + 1.0e-12).time(), 1.0e-3);
        assertEquals(8, job.at(25.0 / 30 - 1.0e-9).time(), 1.0e-3);
        assertEquals(1.2, job.at(6.0 / 30).time(), EPSILON, "three rounds of eight seconds in twenty");
    }

    @Test
    void at_playsTheEndsOfAShortJobFaster() {
        final JobClock job = new JobClock(LENGTHS, 8, List.of());
        assertEquals(2.5, job.at(1.0 / 8).time(), EPSILON, "a quarter of the job brings it in");
        assertEquals(Stage.WORKING, job.at(0.3).stage());
        assertEquals(Stage.FINISH, job.at(0.76).stage());
    }

    @Test
    void at_countsTheWorkOnceOverItAll() {
        final JobClock job = new JobClock(LENGTHS, 30, List.of());
        final Moment half = job.at(0.5);
        assertEquals(4, half.once(), EPSILON);
        assertEquals(0.5, half.worked(), EPSILON);
    }

    @Test
    void at_showsEachPartAsItIsDone() {
        // A firmware done in a tenth of the work, shown over the first two seconds; then a system, over the rest.
        final JobClock job = new JobClock(LENGTHS, 30, List.of(new Part(0, 2, 0, 0.1), new Part(2, 8, 0.1, 1)));
        assertEquals(1, job.at(6.0 / 30).once(), EPSILON, "half its firmware in");
        assertEquals(2, job.at(7.0 / 30).once(), EPSILON, "its firmware done");
        assertEquals(5, job.at(16.0 / 30).once(), EPSILON, "half its system in");
        for (double done = 7.1 / 30; done < 24.9 / 30; done += 0.01) {
            final double within = job.at(done).within();
            assertTrue(within >= 2 && within <= 8, "within the system's own frames: " + within);
        }
    }
}

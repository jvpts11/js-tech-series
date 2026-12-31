/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram.plan;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.diagram.plan.PlanSolver.Amount;
import dev.jstech.computers.diagram.plan.PlanSolver.Answer;
import dev.jstech.computers.diagram.plan.PlanSolver.Step;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PlanSolverTest {

    private static final double NEAR = 1.0E-3;
    private static final Step OVEN = new Step(1, List.of(new Amount("coal", 1)),
            List.of(new Amount("coke", 1), new Amount("tar", 0.25)), 30, 0, 1);
    private static final Step FURNACE = new Step(2, List.of(new Amount("iron", 2), new Amount("coke", 1)),
            List.of(new Amount("steel", 2)), 8, 32_000, 1);
    private static final Step MILL = new Step(3, List.of(new Amount("steel", 1)), List.of(new Amount("plate", 1)), 4,
            6_000, 1);
    private static final Step DRAWER = new Step(4, List.of(new Amount("steel", 1)), List.of(new Amount("rod", 2)), 4,
            4_000, 1);
    private static final List<Step> STEEL = List.of(OVEN, FURNACE, MILL, DRAWER);

    @Test
    void solve_worksEveryStepOutFromTheGoals() {
        final Answer answer = PlanSolver.solve(STEEL, Map.of("plate", 60.0, "rod", 30.0));

        assertTrue(answer.settles());
        assertEquals(37.5, answer.runs(1), NEAR);
        assertEquals(37.5, answer.runs(2), NEAR);
        assertEquals(60.0, answer.runs(3), NEAR);
        assertEquals(15.0, answer.runs(4), NEAR);
        assertEquals(75.0, answer.brought().get("iron"), NEAR);
        assertEquals(37.5, answer.brought().get("coal"), NEAR);
        assertEquals(9.375, answer.left().get("tar"), NEAR);
        assertEquals(19, PlanSolver.whole(OVEN.machines(answer.runs(1))));
        assertEquals(5, PlanSolver.whole(FURNACE.machines(answer.runs(2))));
        assertEquals(4, PlanSolver.whole(MILL.machines(answer.runs(3))));
        assertEquals(1, PlanSolver.whole(DRAWER.machines(answer.runs(4))));
    }

    @Test
    void share_isWhatTheStepFurthestBehindAllows() {
        final Answer answer = PlanSolver.solve(STEEL, Map.of("plate", 60.0, "rod", 30.0));

        final double share = PlanSolver.share(STEEL, answer, Map.of(1, 8, 2, 6, 3, 4, 4, 1));

        assertEquals(25.6, 60 * share, NEAR);
        assertEquals(1.0, PlanSolver.share(STEEL, answer, Map.of()), NEAR);
    }

    /** What a step gives besides is used before another is asked to make it. */
    @Test
    void solve_takesWhatComesBesidesFirst() {
        final Step cracker = new Step(5, List.of(new Amount("tar", 1)), List.of(new Amount("coal", 1)), 5, 0, 1);

        final Answer answer = PlanSolver.solve(List.of(OVEN, cracker), Map.of("coke", 40.0));

        assertTrue(answer.settles());
        assertEquals(40.0, answer.runs(1), NEAR);
        assertEquals(40.0, answer.runs(5), NEAR);
        assertEquals(30.0, answer.brought().get("tar"), NEAR);
    }

    /** A thing given from elsewhere is taken off what the plan has to make of it. */
    @Test
    void solve_withSomethingGiven_makesOnlyTheRest() {
        final Answer answer = PlanSolver.solve(STEEL, Map.of("plate", 60.0, "rod", 30.0), Map.of("coke", 21.5));

        assertEquals(16.0, answer.runs(1), NEAR);
        assertEquals(21.5, answer.brought().get("coke"), NEAR);
    }

    /** A step that takes some of what it gives runs enough for both. */
    @Test
    void solve_aStepThatFeedsItself_comesToRest() {
        final Step breeder = new Step(6, List.of(new Amount("seed", 1), new Amount("water", 1)),
                List.of(new Amount("seed", 3)), 10, 0, 1);

        final Answer answer = PlanSolver.solve(List.of(breeder), Map.of("seed", 20.0));

        assertTrue(answer.settles());
        assertEquals(10.0, answer.runs(6), NEAR);
        assertEquals(10.0, answer.brought().get("water"), NEAR);
    }

    /** One that takes more of a thing than it gives never could. */
    @Test
    void solve_aStepThatEatsWhatItMakes_neverSettles() {
        final Step eater = new Step(7, List.of(new Amount("seed", 3)), List.of(new Amount("seed", 2)), 10, 0, 1);

        assertFalse(PlanSolver.solve(List.of(eater), Map.of("seed", 20.0)).settles());
    }

    /** A step wanted only for what it gives besides runs for that, and leaves the rest over. */
    @Test
    void solve_forAByproduct_leavesTheMainThingOver() {
        final Answer answer = PlanSolver.solve(List.of(OVEN), Map.of("tar", 5.0));

        assertEquals(20.0, answer.runs(1), NEAR);
        assertEquals(20.0, answer.left().get("coke"), NEAR);
    }
}

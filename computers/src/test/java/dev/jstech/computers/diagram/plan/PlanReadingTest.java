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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.plan.PlanReading.Flow;
import dev.jstech.computers.diagram.plan.PlanSolver.Amount;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PlanReadingTest {

    private static final double NEAR = 1.0E-3;

    @Test
    void of_saysWhatEveryStepAndTheWholePlanComeTo() {
        final PlanReading read = PlanReading.of(steel());

        assertTrue(read.settles());
        assertEquals(Map.of("oven", 19, "furnace", 5, "mill", 4, "drawer", 1), read.machines());
        assertEquals(27_000.0, read.watts(), 1.0);
        assertEquals(37.5, read.takes().get("coal"), NEAR);
        assertEquals(9.375, read.left().get("tar"), NEAR);
        assertEquals(0.987, read.parts().get(1).busy(), NEAR);
    }

    @Test
    void share_andLacking_goByTheMachinesThereAre() {
        final PlanReading read = PlanReading.of(steel());
        final Map<String, Integer> have = Map.of("oven", 8, "furnace", 6, "mill", 4, "drawer", 1);

        assertEquals(25.6, 60 * read.share(have), NEAR);
        assertEquals("oven", read.holdsBack(have));
        assertEquals(Map.of("oven", 11), read.lacking(have));
        assertNull(read.holdsBack(Map.of("oven", 19, "furnace", 6, "mill", 4, "drawer", 1)));
    }

    @Test
    void settle_drawsAStoreForWhatIsBroughtAndWhatIsLeft_andTakesThemOffAgain() {
        final Drawing plan = steel();

        assertTrue(PlanStores.settle(plan, PlanReading.of(plan)));

        assertEquals(List.of("iron", "coal", "tar"), plan.of(PlanShapes.STORE).stream()
                .map(one -> one.says(PlanShapes.THING)).sorted((a, b) -> order(a) - order(b)).toList());
        final PlanReading read = PlanReading.of(plan);
        assertFalse(PlanStores.settle(plan, read));
        final int coal = store(plan, "coal").id();
        assertTrue(read.flows().contains(new Flow(coal, 1, "coal")));
        assertTrue(read.flows().contains(new Flow(1, 2, "coke")));

        plan.remove(plan.shape(1));
        PlanStores.settle(plan, PlanReading.of(plan));

        assertEquals(2, plan.of(PlanShapes.STORE).size());
        assertTrue(plan.of(PlanShapes.STORE).stream().anyMatch(one -> one.says(PlanShapes.THING).equals("coke")));
    }

    @Test
    void arrange_putsEveryStepAfterThoseThatFeedIt_withNothingOnAnythingElse() {
        final Drawing plan = steel();
        plan.shapes().forEach(shape -> shape.size(PlanStores.STEP_W, PlanShapes.works(shape) ? 55 : 24));
        PlanStores.settle(plan, PlanReading.of(plan));

        PlanStores.arrange(plan, PlanReading.of(plan));

        assertTrue(plan.shape(1).x() < plan.shape(2).x());
        assertTrue(plan.shape(2).x() < plan.shape(3).x());
        assertEquals(plan.shape(3).x(), plan.shape(4).x());
        for (final Shape one : plan.shapes()) {
            for (final Shape other : plan.shapes()) {
                assertTrue(one == other || one.x() + one.w() <= other.x() || other.x() + other.w() <= one.x()
                        || one.y() + one.h() <= other.y() || other.y() + other.h() <= one.y());
            }
        }
    }

    /** A plan inside another gives only what is asked of it, and its machines are counted with the others. */
    @Test
    void of_withAPlanInside_asksItForItsShare() {
        final Drawing hall = new Drawing(Drawing.Kind.PLAN, "Server hall");
        hall.add(PlanShapes.PLAN, 0, 0).say(PlanShapes.FILE, "steel.vpx");
        step(hall, "bench", List.of(new Amount("plate", 12), new Amount("rod", 4)), List.of(new Amount("rack", 1)),
                20, 30_000);
        goal(hall, "rack", 5);

        final PlanReading read = PlanReading.of(hall, file -> file.equals("steel.vpx") ? steel() : null);

        assertTrue(read.settles());
        assertEquals(List.of(new Amount("plate", 60), new Amount("rod", 20)), rounded(read.parts().get(1).gives())
                .subList(0, 2));
        assertEquals(2, read.machines().get("bench"));
        assertEquals(18, read.machines().get("oven"));
        assertEquals(70.0, read.takes().get("iron"), NEAR);
    }

    /** A plan that holds itself is read as deep as plans go and no further. */
    @Test
    void of_aPlanInsideItself_stops() {
        final Drawing plan = steel();
        plan.add(PlanShapes.PLAN, 0, 0).say(PlanShapes.FILE, "itself");

        assertEquals(60.0, PlanReading.of(plan, file -> plan).makes().get("plate"), NEAR);
    }

    @Test
    void rate_ofAGoalFromATable_isItsSumOverItsMinutes() {
        final Drawing plan = new Drawing(Drawing.Kind.PLAN, "x");
        final Shape goal = plan.add(PlanShapes.GOAL, 0, 0).say(PlanShapes.THING, "rack")
                .say(PlanShapes.TABLE, "shop.orders").say(PlanShapes.SUM, "300").say(PlanShapes.MINUTES, "60");

        assertEquals(5.0, PlanShapes.rate(goal), NEAR);
    }

    private static List<Amount> rounded(final List<Amount> all) {
        return all.stream().map(one -> new Amount(one.thing(), Math.round(one.amount() * 1000) / 1000.0)).toList();
    }

    private static int order(final String thing) {
        return List.of("iron", "coal", "tar").indexOf(thing);
    }

    private static Shape store(final Drawing plan, final String thing) {
        return plan.of(PlanShapes.STORE).stream().filter(one -> one.says(PlanShapes.THING).equals(thing)).findFirst()
                .orElseThrow();
    }

    private static Drawing steel() {
        final Drawing out = new Drawing(Drawing.Kind.PLAN, "Steel works");
        step(out, "oven", List.of(new Amount("coal", 1)), List.of(new Amount("coke", 1), new Amount("tar", 0.25)),
                30, 0);
        step(out, "furnace", List.of(new Amount("iron", 2), new Amount("coke", 1)), List.of(new Amount("steel", 2)),
                8, 32_000);
        step(out, "mill", List.of(new Amount("steel", 1)), List.of(new Amount("plate", 1)), 4, 6_000);
        step(out, "drawer", List.of(new Amount("steel", 1)), List.of(new Amount("rod", 2)), 4, 4_000);
        goal(out, "plate", 60);
        goal(out, "rod", 30);
        return out;
    }

    private static void step(final Drawing plan, final String machine, final List<Amount> takes,
                             final List<Amount> gives, final int seconds, final int joules) {
        final Shape out = plan.add(PlanShapes.STEP, 0, 0).say(PlanShapes.MACHINE, machine)
                .say(PlanShapes.SECONDS, Integer.toString(seconds)).say(PlanShapes.JOULES, Integer.toString(joules));
        PlanShapes.amounts(out, PlanShapes.TAKES, takes);
        PlanShapes.amounts(out, PlanShapes.GIVES, gives);
    }

    private static void goal(final Drawing plan, final String thing, final int rate) {
        plan.add(PlanShapes.GOAL, 0, 0).say(PlanShapes.THING, thing).say(PlanShapes.RATE, Integer.toString(rate));
    }
}

/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.program.iql.query.IqlDialect;
import dev.jstech.computers.program.iql.query.IqlType;
import dev.jstech.computers.program.iql.query.IqlValue;
import dev.jstech.computers.program.iql.query.QueryEvaluator;
import dev.jstech.computers.program.iql.query.QueryParser;
import dev.jstech.computers.program.iql.query.QueryReads;
import dev.jstech.computers.program.iql.query.QueryTable;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class QueryPlanTest {

    private static final String SUMMED = "QUERY item, SUM(qty) FROM sales WHERE qty > 10 GROUP BY item";

    @Test
    void of_nearDataRunsTheScanFilterAndSumsOnTheDrives() {
        final QueryPlan.Plan plan = QueryPlan.of(reads(SUMMED), scan -> true, true, 2, false, "qty > 10", "item",
                null);
        assertTrue(plan.smartScan());
        assertEquals(QueryPlan.Where.DRIVE, step(plan, "SCAN").where());
        assertEquals(QueryPlan.Where.DRIVE, step(plan, "FILTER qty > 10").where());
        assertEquals(QueryPlan.Where.DRIVE, step(plan, "GROUP BY item").where());
        assertEquals(3, plan.onDrive());
        // Only the groups cross the cable: three kinds of item out of the rows the drives scanned.
        assertEquals(3L, plan.crossed());
    }

    @Test
    void of_withoutNearDataEveryScannedRowCrosses() {
        final QueryPlan.Plan plan = QueryPlan.of(reads(SUMMED), scan -> true, false, 2, false, "", "", null);
        assertFalse(plan.smartScan());
        assertEquals(QueryPlan.Where.SERVER, step(plan, "SCAN").where());
        assertEquals(QueryPlan.Where.SERVER, step(plan, "FILTER").where());
        assertEquals(QueryPlan.Where.MEMORY, step(plan, "GROUP BY").where());
        assertEquals(0, plan.onDrive());
        assertEquals(40L, plan.crossed());
    }

    @Test
    void of_noComputationalDrivesMeansNoSmartScan() {
        final QueryPlan.Plan plan = QueryPlan.of(reads(SUMMED), scan -> true, true, 0, false, "", "", null);
        assertFalse(plan.smartScan());
        assertEquals(40L, plan.crossed());
    }

    @Test
    void of_pimMemoryRunsTheStepsInMemoryInTheModules() {
        final QueryPlan.Plan plan = QueryPlan.of(reads("QUERY item FROM sales ORDER BY qty"), scan -> false, false,
                0, true, "", "", null);
        assertEquals(QueryPlan.Where.PIM, step(plan, "SORT").where());
        assertEquals(QueryPlan.Where.PIM, step(plan, "SCAN").where());
    }

    @Test
    void of_aTableInTheMainframesMemoryCrossesNothing() {
        final QueryPlan.Plan plan = QueryPlan.of(reads(SUMMED), scan -> false, true, 2, false, "", "", null);
        assertFalse(plan.smartScan());
        assertEquals(0L, plan.crossed());
        assertEquals(QueryPlan.Where.MEMORY, step(plan, "SCAN").where());
    }

    @Test
    void of_aJoinIsNeverPushedToTheDrives() {
        final QueryPlan.Plan plan = QueryPlan.of(
                reads("QUERY s.item FROM sales s JOIN sales t ON t.item = s.item"), scan -> true, true, 2, false,
                "", "", null);
        assertFalse(plan.smartScan());
        assertEquals("sales, sales", step(plan, "JOIN").object());
    }

    @Test
    void of_aPrunedScanReadsOnlyItsPartition() {
        final QueryPlan.Plan plan = QueryPlan.of(reads(SUMMED), scan -> false, false, 0, false, "", "",
                new QueryPlan.Pruned(5, 12L));
        assertEquals(12L, step(plan, "SCAN").rows());
        assertEquals(12L, step(plan, "PARTITION").rows());
    }

    @Test
    void of_theRootStepAnswersTheRowsAndPlansListRootFirst() {
        final QueryPlan.Plan plan = QueryPlan.of(reads(SUMMED), scan -> true, true, 2, false, "", "", null);
        assertEquals("RETURN", plan.steps().getFirst().step());
        assertEquals(3L, plan.steps().getFirst().rows());
        assertEquals("SCAN", plan.steps().getLast().step());
    }

    private static QueryPlan.Step step(final QueryPlan.Plan plan, final String name) {
        for (final QueryPlan.Step step : plan.steps()) {
            if (step.step().equals(name)) {
                return step;
            }
        }
        throw new AssertionError("no step " + name + " in " + plan.steps());
    }

    @Test
    void where_isToldByItsWordInAnyLanguage() {
        for (final QueryPlan.Where where : QueryPlan.Where.values()) {
            // As a client has it: the word's key came over the network, and its English did not.
            final String key = ((Text.Translated) where.said()).key().key();
            assertEquals(where, QueryPlan.Where.of(TextKey.of(key, key).text()));
        }
        assertNull(QueryPlan.Where.of(Text.literal("in memory")));
        assertNull(QueryPlan.Where.of(Text.EMPTY));
    }

    private static QueryReads reads(final String statement) {
        final QueryReads reads = new QueryReads();
        new QueryEvaluator(QueryPlanTest::sales, Map.of(), 1000).run(QueryParser.parse(statement, IqlDialect.PROPHET),
                reads);
        return reads;
    }

    /* Forty sales: four kinds of item, ten each, of 1 to 40 items; the ones above ten are of three kinds. */
    private static QueryTable sales(final String database, final String name) {
        if (!"sales".equals(name)) {
            return null;
        }
        final String[] kinds = {"minecraft:coal", "minecraft:diamond", "minecraft:iron_ingot", "minecraft:torch"};
        final List<List<IqlValue>> rows = new ArrayList<>();
        for (int i = 1; i <= 40; i++) {
            rows.add(List.of(new IqlValue.Item(kinds[(i - 1) / 10]), IqlValue.of((long) i)));
        }
        return new QueryTable(List.of("item", "qty"), List.of(IqlType.ITEM, IqlType.INT), rows);
    }
}

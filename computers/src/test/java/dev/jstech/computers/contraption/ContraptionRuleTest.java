/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.contraption;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.contraption.ContraptionRule.Act;
import dev.jstech.computers.contraption.ContraptionRule.Is;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ContraptionRuleTest {

    private static final ContraptionRule LOW = new ContraptionRule(ContraptionRule.HEIGHT, Is.UNDER, 60,
            List.of(new Act("redstone/burner", 12)), true);

    @Test
    void holds_comparesTheReading() {
        assertTrue(LOW.holds(Map.of(ContraptionRule.HEIGHT, 59)));
        assertFalse(LOW.holds(Map.of(ContraptionRule.HEIGHT, 60)));
        assertTrue(new ContraptionRule(ContraptionRule.STRESS, Is.OVER, 95, List.of(), true)
                .holds(Map.of(ContraptionRule.STRESS, 96)));
        assertTrue(new ContraptionRule("redstone/door", Is.EXACTLY, 15, List.of(), true)
                .holds(Map.of("redstone/door", 15)));
    }

    @Test
    void holds_isFalseForWhatIsNotAboard() {
        assertFalse(LOW.holds(Map.of()));
    }

    @Test
    void begins_onlyAsAReadingComesToBeSo() {
        final RuleMemory memory = new RuleMemory();
        assertEquals(List.of(new Act("redstone/burner", 12)), memory.due(List.of(LOW),
                Map.of(ContraptionRule.HEIGHT, 50)));
        assertEquals(List.of(), memory.due(List.of(LOW), Map.of(ContraptionRule.HEIGHT, 40)));
        assertEquals(List.of(), memory.due(List.of(LOW), Map.of(ContraptionRule.HEIGHT, 70)));
        assertEquals(1, memory.due(List.of(LOW), Map.of(ContraptionRule.HEIGHT, 59)).size());
    }

    @Test
    void begins_neverWhileARuleIsOff() {
        assertEquals(List.of(), new RuleMemory().due(List.of(LOW.turned(false)), Map.of(ContraptionRule.HEIGHT, 1)));
    }

    @Test
    void renamed_followsAThingToItsNewName() {
        final ContraptionRule rule = LOW.renamed("redstone/burner", "redstone/main burner");
        assertEquals("redstone/main burner", rule.acts().getFirst().thing());
    }
}

/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class IqlComposedTest {

    @Test
    void parse_readsTheVerbsInFrontAndTheActionOfOneStep() {
        final IqlComposed composed = composed("LOCK FETCH CRAFT 64 torch FROM NETWORK 'Base B'");
        assertEquals(1, composed.steps().size());
        final IqlComposed.Step step = composed.steps().getFirst();
        // The last CRAFT is the verb that acts; the words before it are what goes in front.
        assertEquals(List.of(IqlComposed.Prep.LOCK, IqlComposed.Prep.FETCH), step.preps());
        assertEquals(IqlVerb.CRAFT, step.action().verb());
        assertEquals(64L, step.action().quantity());
        assertTrue(step.has(IqlComposed.Prep.FETCH));
    }

    @Test
    void parse_craftInFrontOfAnotherVerbMakesWhatIsMissingFirst() {
        final IqlComposed.Step step = composed("CRAFT SEND 64 torch TO NETWORK 'Base B'").steps().getFirst();
        assertEquals(List.of(IqlComposed.Prep.CRAFT), step.preps());
        assertEquals(IqlVerb.SEND, step.action().verb());
    }

    @Test
    void parse_chainsDifferentItemsWithThen() {
        final IqlComposed composed = composed("LOCK 128 coal THEN CRAFT 64 torch THEN SEND 64 torch TO NETWORK 'B'");
        assertEquals(3, composed.steps().size());
        assertEquals(IqlVerb.LOCK, composed.steps().get(0).action().verb());
        assertEquals(IqlVerb.CRAFT, composed.steps().get(1).action().verb());
        assertEquals(IqlVerb.SEND, composed.steps().get(2).action().verb());
        assertFalse(composed.steps().get(1).has(IqlComposed.Prep.LOCK));
    }

    @Test
    void parse_refusesTheVerbsInFrontOutOfOrder() {
        assertFalse(IqlParser.tryParse("CRAFT LOCK SEND 64 torch TO NETWORK 'B'").ok());
        assertFalse(IqlParser.tryParse("CRAFT CRAFT 64 torch").ok());
    }

    @Test
    void parse_refusesMoreThanTheMostSteps() {
        final StringBuilder chain = new StringBuilder("LOCK 1 coal");
        for (int i = 0; i < IqlComposed.MOST_STEPS; i++) {
            chain.append(" THEN LOCK 1 coal");
        }
        assertFalse(IqlParser.tryParse(chain.toString()).ok());
    }

    @Test
    void parse_aQueryWithThenInItsCaseIsNoComposedOperation() {
        final IqlParseResult parsed = IqlParser.tryParse(
                "QUERY item, CASE WHEN qty > 10 THEN 'many' ELSE 'few' END FROM items");
        assertFalse(parsed.isRequest());
    }

    private static IqlComposed composed(final String statement) {
        final IqlParseResult parsed = IqlParser.tryParse(statement);
        assertTrue(parsed.ok(), () -> String.valueOf(parsed.error()));
        return (IqlComposed) parsed.request();
    }
}

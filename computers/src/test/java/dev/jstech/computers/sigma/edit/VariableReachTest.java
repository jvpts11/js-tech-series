/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.edit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.sigma.SigmaSemantics;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.computers.sigma.sem.BuiltIns;
import java.util.List;
import org.junit.jupiter.api.Test;

/** A name declared in a block that closed is not offered below it. */
class VariableReachTest {

    private static final String FILE = "Farm.sgs";
    private static final String FARM = """
            using System.*; using System.Collections.*; namespace Tests;
            class Gadget {
                public int Power;
            }
            class Farm : IScript {
                private Gadget total = new Gadget();
                public void OnInit() {
                    { int total = 5; }
                    total.
                }

                public void OnTick() {
                    for (int i = 0; i < 3; i++) {
                        int inside = i;
                    }
                    int after = 1;
                }
                public void OnDestroy() { }
            }
            """;

    private static SigmaCompletions.Scope scopeAt(final int line, final SigmaSemantics.Result result) {
        return SigmaCompletions.scopeAt(result.model(), result.unit(FILE), new SourceFile(FILE, FARM), line);
    }

    private static List<String> namesAt(final int line) {
        return scopeAt(line, SigmaSemantics.checkTolerant(List.of(new SourceFile(FILE, FARM)))).variables().stream()
                .map(variable -> variable.name()).toList();
    }

    @Test
    void scopeAt_afterABlockReadsTheFieldItsLocalHid() {
        final SigmaSemantics.Result result = SigmaSemantics.checkTolerant(List.of(new SourceFile(FILE, FARM)));
        final SigmaCompletions.Scope scope = scopeAt(9, result);
        assertFalse(scope.variables().stream().anyMatch(variable -> variable.name().equals("total")));
        final SigmaCompletions.Target target = SigmaCompletions.resolve(new BuiltIns(), result.model(), scope,
                List.of("total"));
        assertEquals("Tests.Gadget", target.type().describe());
    }

    @Test
    void scopeAt_offersALoopsNamesInsideItAndNotAfter() {
        assertTrue(namesAt(14).containsAll(List.of("i", "inside")), () -> namesAt(14).toString());
        final List<String> after = namesAt(16);
        assertTrue(after.contains("after"), after.toString());
        assertFalse(after.contains("i") || after.contains("inside"), after.toString());
    }

    @Test
    void scopeAt_betweenTwoMethodsHasNoLocals() {
        assertEquals(List.of(), namesAt(11));
    }
}

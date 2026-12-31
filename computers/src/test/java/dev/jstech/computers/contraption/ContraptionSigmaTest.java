/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.contraption;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.contraption.ContraptionRule.Act;
import dev.jstech.computers.contraption.ContraptionRule.Is;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The rules written as a script are ones the compiler takes, whatever they look at and set. */
class ContraptionSigmaTest {

    private static final Map<String, String> NAMES = Map.of("redstone/burner", "Burner", "rotation/propeller",
            "Propeller", "redstone/bay door", "Bay \"door\"");

    @Test
    void write_givesAScriptThatCompiles() {
        final String script = ContraptionSigma.write("North Wind", List.of(
                new ContraptionRule(ContraptionRule.HEIGHT, Is.UNDER, 60, List.of(new Act("redstone/burner", 12)),
                        true),
                new ContraptionRule(ContraptionRule.STRESS, Is.OVER, 95, List.of(new Act("rotation/propeller", 48)),
                        true),
                new ContraptionRule("redstone/bay door", Is.EXACTLY, 15, List.of(new Act("redstone/burner", 6),
                        new Act("rotation/propeller", 0)), true),
                new ContraptionRule(ContraptionRule.LOAD, Is.OVER, 90, List.of(new Act("redstone/burner", 15)),
                        true)), NAMES);
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Rules.sgs", script)));
        assertTrue(built.ok(), () -> built.lines() + "\n" + script);
    }

    @Test
    void write_leavesTheKineticPartOutWhenNothingTurns() {
        final String script = ContraptionSigma.write("Crane", List.of(new ContraptionRule(ContraptionRule.SPEED,
                Is.OVER, 4, List.of(new Act("redstone/burner", 0)), true)), NAMES);
        assertFalse(script.contains("Rotation") || script.contains("External.Create"), script);
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Rules.sgs", script)));
        assertTrue(built.ok(), () -> built.lines() + "\n" + script);
    }
}

/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SystemToolsTest {

    @Test
    void source_compilesEveryToolTheModShips() {
        for (final String tool : List.of("curl", "wget")) {
            final Optional<String> source = SystemTools.source(tool);
            assertTrue(source.isPresent(), tool + " ships with the mod");
            final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile(SystemTools.fileOf(tool),
                    source.get())));
            assertTrue(built.ok(), tool + " compiles: " + String.join("\n", built.lines()));
        }
    }

    @Test
    void source_isEmptyForANameTheModShipsNoToolOf() {
        assertTrue(SystemTools.source("nothing-here").isEmpty());
        assertTrue(SystemTools.source("../curl").isEmpty());
    }
}

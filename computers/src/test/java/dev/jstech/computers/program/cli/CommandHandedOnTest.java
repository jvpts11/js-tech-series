/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import dev.jstech.computers.program.cli.interac.InteracWords;
import java.util.List;
import org.junit.jupiter.api.Test;

/** A command that runs the rest of its line hands it on exactly as it was typed. */
class CommandHandedOnTest {

    private static final String STATEMENT = "iql INSERT 64 \"Oak  Planks\"";

    @Test
    void doas_keepsTheQuotesAndTheSpacingOfWhatItRuns() {
        final OpenBsdCommands.Doas doas = new OpenBsdCommands.Doas();
        assertEquals(STATEMENT, doas.lineToRun(STATEMENT));
        assertEquals(STATEMENT, doas.lineToRun("-n   " + STATEMENT));
        assertEquals(STATEMENT, doas.lineToRun("-u root " + STATEMENT));
        assertNull(doas.lineToRun("-C /etc/doas.conf pkg_add"), "a check is doas's own work");
        assertNull(doas.lineToRun("  "));
    }

    @Test
    void sudo_keepsTheQuotesAndTheSpacingOfWhatItRuns() {
        final MachineToolCommands.Sudo sudo = new MachineToolCommands.Sudo();
        assertEquals(STATEMENT, sudo.lineToRun("-u root " + STATEMENT));
        assertEquals("echo root", sudo.lineToRun(" whoami "));
        assertEquals("echo ada", sudo.lineToRun("-u ada whoami"));
        assertNull(sudo.lineToRun("-u ada"));
    }

    @Test
    void typedOption_isTheNameAsItWasTyped() {
        final InteracWords words = InteracWords.of(List.of("lock", "64", "stone", "--as", "Main Hold", "--sort",
                "NAME"));
        assertEquals("Main Hold", words.typedOption("as", ""));
        assertEquals("name", words.option("sort", "count"));
        assertEquals("", words.typedOption("for", ""));
    }
}

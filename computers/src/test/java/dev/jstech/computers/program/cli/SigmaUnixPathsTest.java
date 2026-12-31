/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The paths Σ#'s commands take on a Unix: the home and the other drives, read as every other command reads them. */
class SigmaUnixPathsTest {

    private static final String SUBSET = """
            use standard;

            void on_tick(void) {
                puts("hello");
            }
            """;

    private CliShell shell;
    private Fake computer;

    @BeforeEach
    void setUp() {
        this.shell = new CliShell(BuiltinCommands.all(), 60);
        this.computer = new Fake();
    }

    @Test
    void scc_readsAndWritesInTheHomeATildeNames() {
        this.computer.files.put("C:\\home\\player\\Watch.sg", SUBSET);

        final String said = this.said("scc ~/Watch.sg");

        assertTrue(said.contains("wrote ~/Watch.asm"), said);
        assertTrue(this.computer.files.containsKey("C:\\home\\player\\Watch.asm"), this.computer.files.toString());
    }

    @Test
    void scc_writesToTheDriveMountedUnderMedia() {
        this.computer.files.put("Watch.sg", SUBSET);

        this.said("scc Watch.sg -o /media/d/Watch.asm");

        assertTrue(this.computer.files.containsKey("D:\\Watch.asm"), this.computer.files.toString());
    }

    @Test
    void sigmaRun_startsTheListingOfTheDriveItNames() {
        this.said("sigma run /media/d/Watch.asm");

        assertEquals("D:\\Watch.asm", this.computer.started);
    }

    @Test
    void at_leavesAPathOfTheFolderThePromptIsInAsItWasTyped() {
        assertEquals("src/Watch.sg", SigmaCommands.at(this.computer, "src/Watch.sg"));
    }

    private String said(final String line) {
        final StringBuilder text = new StringBuilder();
        final CliShell.Response printed = this.shell.run(line, this.computer);
        for (final CliLine written : printed.lines()) {
            text.append(written.text()).append('\n');
        }
        // A build says what it came to once it is over.
        if (printed.started() instanceof SigmaBuildRun<?> build) {
            for (final CliLine written : build.doneNow()) {
                text.append(written.text()).append('\n');
            }
        }
        return text.toString();
    }

    /** A Linux computer with Σ's compiler, the runtime and files kept by the paths they are asked for under. */
    private static final class Fake implements ICliComputer {

        private final Map<String, String> files = new LinkedHashMap<>();
        private String started = "";

        @Override
        public Platform platform() {
            return Platform.LINUX;
        }

        @Override
        public ShellFamily shellFamily() {
            return ShellFamily.POSIX;
        }

        @Override
        public Era era() {
            return HardwareEra.STANDARD;
        }

        @Override
        public boolean hasFiles() {
            return true;
        }

        @Override
        public List<ProgramInfo> programs() {
            return List.of(new ProgramInfo("scc", SigmaCommands.SUBSET_COMPILER),
                    new ProgramInfo("sigma", SigmaCommands.RUNTIME));
        }

        @Override
        public FsResult readFile(final String path) {
            final String held = this.files.get(path);
            return held == null ? FsResult.fail("no such file: " + path) : FsResult.content(held);
        }

        @Override
        public FsResult writeFile(final String path, final String content) {
            this.files.put(path, content);
            return FsResult.ok("wrote " + path);
        }

        @Override
        public OpResult startSigma(final String path, final int heapMb, final List<String> arguments) {
            this.started = path;
            return OpResult.ok("");
        }
    }
}

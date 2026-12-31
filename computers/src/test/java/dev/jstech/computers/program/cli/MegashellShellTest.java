/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ShellFamily;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Megashell's pipes of things, its names, its loops and its scripts. */
class MegashellShellTest {

    private CliShell shell;
    private Machine computer;

    @BeforeEach
    void setUp() {
        this.shell = new CliShell(BuiltinCommands.all(), 80);
        this.computer = new Machine();
        this.computer.running.add(new ICliComputer.SigmaProcess(12, "small", "running", 1_000L, 2_000L, "small.exe"));
        this.computer.running.add(new ICliComputer.SigmaProcess(8, "large", "running", 90_000L, 99_000L, "large.exe"));
        this.computer.running.add(new ICliComputer.SigmaProcess(30, "middle", "running", 9_500L, 9_900L, "middle.exe"));
    }

    @Test
    void sortObject_ordersFiguresAsFiguresAndSelectTakesTheFirst() {
        final String shown = said("Get-Process | Sort-Object WS -Descending | Select-Object -First 2");
        assertTrue(shown.indexOf("large") < shown.indexOf("middle"), shown);
        assertFalse(shown.contains("small"), shown);
    }

    @Test
    void whereObject_keepsWhatEveryConditionHolds() {
        final String shown = said("Get-Process | Where-Object { $_.WS -gt 2KB -and $_.ProcessName -like \"m*\" }");
        assertTrue(shown.contains("middle") && !shown.contains("large") && !shown.contains("small"), shown);
        assertTrue(said("Get-Process | where Id -eq 8").contains("large"));
    }

    @Test
    void measureObject_countsWhatThePipeCarries() {
        assertTrue(said("ps | measure").endsWith("3"));
    }

    @Test
    void unknownCmdletInAPipe_isSaidInMegashellsWords() {
        assertTrue(said("Get-Process | Frob-Object").contains("The term 'Frob-Object' is not recognized"));
    }

    @Test
    void echo_saysItsWordsWithoutTheQuotesAroundThem() {
        assertEquals("two words", said("Write-Output \"two words\""));
    }

    @Test
    void names_standForWhatWasGivenThem() {
        said("$who = \"the far store\"");
        assertEquals("hello the far store", said("Write-Host \"hello $who\""));
        assertEquals("$who", said("Write-Host '$who'"), "single quotes keep a dollar a dollar");
        assertEquals("the far store", said("$who"));
    }

    @Test
    void foreach_runsItsBlockOnceForEachValue() {
        assertEquals("n1\nn2\nn3", said("foreach ($n in 1..3) { echo n$n }"));
        assertEquals("a\nb", said("foreach ($n in \"a\",\"b\") { echo $n }"));
        assertTrue(said("foreach ($n in 1..9999) { echo $n }").contains("512"), "a loop has an end");
    }

    @Test
    void script_runsByItsPathWithABlockOverSeveralLines() {
        this.computer.files.put("list.ms1", """
                # what to say
                $name = "iron"
                foreach ($n in 1..2) {
                  echo "$name $n"
                }
                """);
        assertEquals("iron 1\niron 2", said(".\\list.ms1"));
    }

    @Test
    void anotherShellsScript_isToldWhatThisOnesAreCalled() {
        assertTrue(said(".\\list.ps1").contains("list.ms1"));
    }

    @Test
    void arrow_writesWhatThePipeMadeToAFile() {
        said("Get-Process | Select-Object ProcessName | Sort-Object ProcessName > names.txt");
        final String written = this.computer.files.get("names.txt");
        assertTrue(written.contains("ProcessName") && written.indexOf("large") < written.indexOf("small"), written);
    }

    private String said(final String line) {
        return String.join("\n", DosPrompt.textOf(this.shell.run(line, this.computer).lines()));
    }

    /** A Frames machine whose prompt stands in Megashell. */
    private static final class Machine implements ICliComputer {

        private final List<SigmaProcess> running = new ArrayList<>();
        private final Map<String, String> files = new LinkedHashMap<>();
        private final Map<String, String> variables = new LinkedHashMap<>();

        @Override
        public Platform platform() {
            return Platform.FRAMES;
        }

        @Override
        public ShellFamily shellFamily() {
            return ShellFamily.DOS;
        }

        @Override
        public int osEdition() {
            return 4;
        }

        @Override
        public boolean megashell() {
            return true;
        }

        @Override
        public boolean hasFiles() {
            return true;
        }

        @Override
        public List<SigmaProcess> sigmaProcesses() {
            return this.running;
        }

        @Override
        public Map<String, String> shellVariables() {
            return this.variables;
        }

        @Override
        public OpResult setShellVariable(final String name, final String value) {
            this.variables.put(name, value);
            return OpResult.ok("");
        }

        @Override
        public FsResult readFile(final String path) {
            final String content = this.files.get(path);
            return content == null ? FsResult.fail(CliTexts.FILE_NOT_FOUND.text()) : FsResult.content(content);
        }

        @Override
        public FsResult writeFile(final String path, final String content) {
            this.files.put(path, content);
            return FsResult.ok("");
        }
    }
}

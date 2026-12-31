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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The Frames' prompt: its echo, its marks, and what it says of a network that is not there. */
class DosPromptTest {

    private CliShell shell;
    private Frames computer;

    @BeforeEach
    void setUp() {
        this.shell = new CliShell(BuiltinCommands.all(), 80);
        this.computer = new Frames();
    }

    @Test
    void echo_printsTheLineAsTypedQuotesIncluded() {
        assertEquals("printf(\"hi\\n\");", said("echo printf(\"hi\\n\");"));
    }

    @Test
    void echo_writesTheLineAsTypedToTheFileAfterTheArrow() {
        said("echo printf(\"x\"); > a.sg");
        assertEquals("printf(\"x\");", this.computer.files.get("a.sg"));
    }

    @Test
    void echo_addsALineOfItsOwnAfterTwoArrows() {
        said("echo it's one > a.sg");
        said("echo two >> a.sg");
        assertEquals("it's one\ntwo", this.computer.files.get("a.sg"));
    }

    @Test
    void echo_takesTheMeaningOffAMarkAfterACaret() {
        assertEquals("card => \"x\"", said("echo card =^> \"x\""));
        assertTrue(this.computer.files.isEmpty(), "no file was named: " + this.computer.files);
    }

    @Test
    void echo_takesOnlyTheNameOfAVariableOutFromBetweenPerCentSigns() {
        this.computer.variables.put("PLACE", "ores");
        assertEquals("ores %d\", &n); printf(\"twice is %d", said("echo %PLACE% %d\", &n); printf(\"twice is %d"));
        assertEquals("%nothing%", said("echo %nothing%"));
    }

    @Test
    void echo_saysWhatKindOfProcessorTheMachineRuns() {
        this.computer.isa = "ia_64";
        assertEquals("IA64", said("echo %PROCESSOR_ARCHITECTURE%"));
    }

    @Test
    void echo_writtenAgainstADotPrintsAnEmptyLine() {
        final CliShell.Response ran = DosPrompt.run(this.shell, "echo.", this.computer);
        assertEquals(List.of(""), DosPrompt.textOf(ran.lines()));
    }

    @Test
    void run_leavesALineWithNoMarksToTheShell() {
        assertNull(DosPrompt.run(this.shell, "dir C:\\", this.computer));
        assertNull(DosPrompt.run(this.shell, "iql SELECT 1 WHERE a > 3 && b", this.computer));
    }

    @Test
    void run_carriesOnAfterTwoAmpersandsOnlyWhenTheFirstWorked() {
        assertEquals("one\ntwo", marked("echo one && echo two"));
        assertFalse(marked("type nothing.txt && echo two").contains("two"));
        assertTrue(marked("type nothing.txt || echo two").endsWith("two"));
        assertTrue(marked("type nothing.txt & echo two").endsWith("two"));
    }

    @Test
    void run_handsWhatOneCommandPrintsToTheNext() {
        this.computer.files.put("notes.txt", "iron\ncopper\nIron ore");
        assertEquals("iron\nIron ore", marked("type notes.txt | findstr /i \"iron\""));
    }

    @Test
    void run_throwsAwayWhatIsSentToNul() {
        assertEquals("", marked("echo one > nul"));
        assertTrue(this.computer.files.isEmpty(), "nothing was written: " + this.computer.files);
    }

    @Test
    void run_namesTheMarkWithNothingBeforeIt() {
        assertTrue(marked("&& dir").startsWith("&& was unexpected"));
        assertEquals(CliTexts.BAD_SYNTAX.english(), marked("echo one |"));
    }

    @Test
    void ipconfig_saysTheCableIsOutWithoutANetwork() {
        assertTrue(said("ipconfig").contains("Media disconnected"));
        final String ping = said("ping 10.24.0.2");
        assertTrue(ping.contains("General failure") && ping.contains("Lost = 4"), ping);
        assertTrue(said("iql SELECT 1 WHERE a > 3").contains("1231"));
        assertTrue(this.computer.files.isEmpty(), "a statement writes no file: " + this.computer.files);
    }

    @Test
    void unknownWord_isStillNotRecognized() {
        assertTrue(said("frobnicate").contains("'frobnicate' is not recognized"));
    }

    @Test
    void dir_keepsALargeSizeWhole() {
        this.computer.listing.add(new ICliComputer.FsEntry("code.mdl", "mdl", 12_345_605L, false, false, 0L));
        this.computer.listing.add(new ICliComputer.FsEntry("a.txt", "txt", 3L, false, false, 0L));
        final List<String> lines = said("dir").lines().toList();
        final String large = line(lines, "code.mdl");
        assertTrue(large.contains("12,345,605 mB"), large);
        assertEquals(large.indexOf("code.mdl"), line(lines, "a.txt").indexOf("a.txt"), "the names line up");
    }

    @Test
    void copy_asksBeforeItWritesOverAFile() {
        this.computer.files.put("a.txt", "new");
        this.computer.files.put("b.txt", "old");
        this.computer.listing.add(new ICliComputer.FsEntry("b.txt", "txt", 1L, false, false, 0L));
        final CliShell.Response asked = this.shell.run("copy a.txt b.txt", this.computer);
        asked.started().begin(0L);
        assertTrue(asked.started().asking().text().text().contains("Overwrite C:\\b.txt? (Yes/No/All)"));
        asked.started().answer("n", 0L, null);
        assertEquals("old", this.computer.files.get("b.txt"), "a no leaves it");
        assertTrue(asked.started().over());

        assertTrue(said("copy /y a.txt b.txt").contains("1 file(s) copied"));
        assertEquals("new", this.computer.files.get("b.txt"), "and /Y asks nothing");
    }

    @Test
    void start_takesTheTitleAndTheSwitchesOffWhatItStarts() {
        assertEquals("notes.txt", DosStartCommand.lineToStart("\"My title\" /min notes.txt"));
        assertEquals("\"C:\\My Folder\\a.txt\"", DosStartCommand.lineToStart("\"C:\\My Folder\\a.txt\""));
        assertEquals("dir | more", DosStartCommand.lineToStart("/b dir | more"));
        assertEquals("", DosStartCommand.lineToStart("\"\""));
    }

    @Test
    void start_handsAFileToTheDesktopToOpen() {
        this.computer.files.put("video.mp4", "frames");
        final CliShell.HandOver given = this.shell.run("start video.mp4", this.computer).handOver();
        assertEquals(DosStartCommand.OPEN, given.editor());
        assertEquals("video.mp4", given.path());
        assertTrue(said("start missing.mp4").contains("cannot find"));
    }

    private String said(final String line) {
        return String.join("\n", DosPrompt.textOf(this.shell.run(line, this.computer).lines()));
    }

    /* A line with marks on it, given to the reader that knows them. */
    private String marked(final String line) {
        return String.join("\n", DosPrompt.textOf(DosPrompt.run(this.shell, line, this.computer).lines()));
    }

    private static String line(final List<String> lines, final String holding) {
        return lines.stream().filter(line -> line.contains(holding)).findFirst().orElse("");
    }

    /** A Frames 10 with a few files on it and no network under it. */
    private static final class Frames implements ICliComputer {

        private final Map<String, String> files = new LinkedHashMap<>();
        private final Map<String, String> variables = new LinkedHashMap<>();
        private final List<FsEntry> listing = new ArrayList<>();
        private String isa = "x86_64";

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
        public String processorIsa() {
            return this.isa;
        }

        @Override
        public boolean hasFiles() {
            return true;
        }

        @Override
        public Map<String, String> shellVariables() {
            return this.variables;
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

        @Override
        public FsResult appendFile(final String path, final String content) {
            this.files.merge(path, content, String::concat);
            return FsResult.ok("");
        }

        @Override
        public FsResult deleteFile(final String path) {
            return this.files.remove(path) == null ? FsResult.fail("gone") : FsResult.ok("");
        }

        @Override
        public FsResult copyPath(final String src, final String dest) {
            if (this.files.containsKey(dest)) {
                return FsResult.fail("already there");
            }
            this.files.put(dest, this.files.get(src));
            return FsResult.ok("");
        }

        @Override
        public FsResult renamePath(final String src, final String newName) {
            this.files.put(newName, this.files.remove(src));
            return FsResult.ok("");
        }

        /* Only the root is a folder here: a name that is no file is no folder either. */
        @Override
        public FsResult listDisk(final String dir) {
            return dir.isEmpty() || dir.equals("C:\\") ? FsResult.listing(this.listing)
                    : FsResult.fail(CliTexts.PATH_NOT_FOUND.text());
        }
    }
}

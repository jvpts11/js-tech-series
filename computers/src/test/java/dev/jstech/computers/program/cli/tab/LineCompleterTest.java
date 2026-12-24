/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.tab;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.program.cli.BuiltinCommands;
import dev.jstech.computers.program.cli.CliContext;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.program.cli.CommandScope;
import dev.jstech.computers.program.cli.ICliCommand;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class LineCompleterTest {

    private static final int WIDTH = 80;
    /* What is on both disks, by folder; a folder's name ends with a stroke. */
    private static final Map<String, List<String>> TREE = Map.of(
            "", List.of("Documents/", "Downloads/", "My Games/", "notes.txt", "readme.md", ".hidden/", "tool.bat"),
            "Documents", List.of("letters/", "plan.txt"));

    @Test
    void cd_offersTheFoldersAndOnlyThem() {
        assertEquals(List.of("Documents\\", "Downloads\\", "My Games\\"), words(dos("cd ")));
    }

    @Test
    void cd_goesOnInsideAFolder() {
        assertEquals(List.of("Documents\\letters\\"), words(dos("cd Documents\\")));
        assertEquals(List.of("Documents/letters/"), words(unix("cd Documents/")));
    }

    @Test
    void cd_aFolderGoesOnAndAFileDoesNot() {
        assertTrue(dos("cd My").choices().getFirst().goesOn());
        assertFalse(dos("type notes").choices().getFirst().goesOn());
    }

    @Test
    void names_areFoundWhateverTheirLettersOnDosAndNotOnUnix() {
        assertEquals(List.of("Documents\\", "Downloads\\"), words(dos("cd do")));
        assertEquals("Do", dos("cd d").shared());
        assertTrue(unix("cd do").isEmpty());
        assertEquals(List.of("Documents/", "Downloads/"), words(unix("cd Do")));
    }

    @Test
    void names_hiddenOnesOnlyOnceADotIsTyped() {
        assertFalse(words(unix("cd ")).contains(".hidden/"));
        assertEquals(List.of(".hidden/"), words(unix("cd .h")));
    }

    @Test
    void firstWord_isACommandOfThisComputer() {
        assertEquals(List.of("cat", "cd"), words(unix("c")));
        assertTrue(words(unix("")).contains("sudo"));
        assertFalse(words(unix("")).contains("elsewhere"));
    }

    @Test
    void firstWord_afterAPipeIsACommandToo() {
        assertEquals(List.of("cat", "cd"), words(unix("ls | c")));
    }

    @Test
    void arrow_takesAFileWhateverTheCommandIs() {
        assertEquals(List.of("notes.txt"), words(unix("ls > no")));
    }

    @Test
    void sudo_isFollowedByALineOfItsOwn() {
        assertEquals(List.of("cat", "cd"), words(unix("sudo c")));
        assertEquals(List.of("Documents/", "Downloads/"), words(unix("sudo cd Do")));
        assertEquals(8, unix("sudo cd Do").start());
    }

    @Test
    void verbs_andSwitchesAreOfferedAsTheUsageWritesThem() {
        assertEquals(List.of("install", "remove"), words(unix("pkg ")));
        assertEquals(List.of("--quiet"), words(unix("pkg -")));
        assertEquals(List.of("install"), words(unix("pkg i")));
    }

    @Test
    void named_whatNobodyCanListOffersNothing() {
        assertTrue(unix("pkg remove ").isEmpty());
        assertTrue(unix("nosuchcommand ").isEmpty());
    }

    @Test
    void middle_theWordUnderTheCaretIsTheOneFinished() {
        final LineChoices found = at(unixComputer(), "cat no readme.md", 6);
        assertEquals(List.of("notes.txt"), words(found));
        assertEquals(4, found.start());
        assertEquals(6, found.end());
    }

    @Test
    void listed_onAUnixAndNotOnDos() {
        assertTrue(unix("cd ").listed());
        assertFalse(dos("cd ").listed());
    }

    @Test
    void outside_aCaretThatIsNotInTheLineOffersNothing() {
        assertTrue(at(unixComputer(), "cd ", 9).isEmpty());
        assertTrue(at(unixComputer(), "cd ", -1).isEmpty());
    }

    @Test
    void failing_aCommandThatCannotAnswerOffersNothing() {
        assertTrue(unix("broken ").isEmpty());
    }

    @Test
    void many_areCutToWhatIsHandedOutAndCounted() {
        final Fake crowded = unixComputer();
        for (int i = 0; i < LineCompleter.MOST_CHOICES + 40; i++) {
            crowded.more.add("file" + i);
        }
        final LineChoices found = at(crowded, "cat file", 8);
        assertEquals(LineCompleter.MOST_CHOICES, found.choices().size());
        assertEquals(LineCompleter.MOST_CHOICES + 40, found.total());
    }

    @Test
    void among_readsTheNamesATerminalKnowsByItself() {
        final TypedLine line = new TypedLine("run vir", 7);
        assertEquals(List.of("Virtual Studio"), words(LineCompleter.among(List.of("Virtual Studio", "Paint"),
                TypedWord.at(line.text(), 0, line.caret()), false)));
    }

    private static LineChoices dos(final String line) {
        final Fake computer = new Fake(Platform.MC_DOS, ShellFamily.DOS);
        return LineCompleter.at(new CliShell(BuiltinCommands.all(), WIDTH), computer, line, line.length());
    }

    private static LineChoices unix(final String line) {
        return at(unixComputer(), line, line.length());
    }

    private static Fake unixComputer() {
        return new Fake(Platform.LINUX, ShellFamily.POSIX);
    }

    private static LineChoices at(final Fake computer, final String line, final int caret) {
        return LineCompleter.at(new CliShell(List.of(new Verb("cat", "<file>"), new Verb("cd", "[<folder>]"),
                new Verb("ls", "[-l] [<folder>]"), new Verb("pkg", "[--quiet] install|remove <something>"),
                new Verb("elsewhere", ""), new Broken(), new Runner()), WIDTH), computer, line, caret);
    }

    private static List<String> words(final LineChoices found) {
        return found.choices().stream().map(LineChoice::word).toList();
    }

    /** A command that is only its name and its usage; the one called elsewhere is on no Linux. */
    private static class Verb implements ICliCommand {

        private final String name;
        private final String usage;

        Verb(final String name, final String usage) {
            this.name = name;
            this.usage = usage;
        }

        @Override public String name() {
            return this.name;
        }

        @Override public Text summary() {
            return Text.literal(this.name);
        }

        @Override public Text usage() {
            return Text.literal(this.usage);
        }

        @Override public CommandScope scope() {
            return this.name.equals("elsewhere") ? CommandScope.on(Platform.MC_DOS) : CommandScope.everywhere();
        }

        @Override public void run(final CliContext context) {
        }
    }

    private static final class Broken extends Verb {

        Broken() {
            super("broken", "");
        }

        @Override public Offered next(final WordAt at) {
            throw new IllegalStateException("cannot say");
        }
    }

    private static final class Runner extends Verb implements CliShell.IRunsTheRest {

        Runner() {
            super("sudo", "");
        }

        @Override public String lineToRun(final String typedAfter) {
            final String line = typedAfter.strip();
            return line.isEmpty() ? null : line;
        }
    }

    /** A computer with a few files and nothing else. */
    private static final class Fake implements ICliComputer {

        private final Platform platform;
        private final ShellFamily family;
        private final List<String> more = new ArrayList<>();

        Fake(final Platform platform, final ShellFamily family) {
            this.platform = platform;
            this.family = family;
        }

        @Override public Platform platform() {
            return this.platform;
        }

        @Override public ShellFamily shellFamily() {
            return this.family;
        }

        @Override public boolean hasFiles() {
            return true;
        }

        @Override public List<String> fileNames(final String folder) {
            final String bare = folder.replaceAll("[/\\\\]+$", "");
            final List<String> names = new ArrayList<>(TREE.getOrDefault(bare, List.of()));
            if (bare.isEmpty()) {
                names.addAll(this.more);
            }
            return names;
        }
    }
}

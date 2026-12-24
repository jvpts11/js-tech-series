/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.install;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** A line of a live medium's shell told into its commands, and a word opened out into the things it names. */
class LiveLineTest {

    @Test
    void of_tellsTheCommandsApartByWhatStandsBetweenThem() {
        assertEquals(List.of(new LiveLine.Command("cd /mnt", false), new LiveLine.Command("ls", true),
                new LiveLine.Command("exit", false)), LiveLine.of("cd /mnt && ls; exit"));
        assertEquals(List.of(new LiveLine.Command("a", false), new LiveLine.Command("b", true)), LiveLine.of("a&&b;"));
        assertEquals(List.of(new LiveLine.Command("", false)), LiveLine.of("  "));
    }

    @Test
    void of_leavesWhatIsInQuotesWhole() {
        final String line = "echo 'a && b; c' >> /etc/notes";
        assertEquals(List.of(new LiveLine.Command(line, false)), LiveLine.of(line));
        assertFalse(LiveLine.isSeveral(line));
    }

    @Test
    void of_takesNoAndWithNothingOnOneSide() {
        assertNull(LiveLine.of("&& ls"));
        assertNull(LiveLine.of("ls &&"));
        assertNull(LiveLine.of("ls && ; ls"));
        assertTrue(LiveLine.isSeveral("ls &&"), "it is the shell's to refuse, not a verb's to read");
    }

    @Test
    void joined_isReadBackAsTheSameCommands() {
        final List<LiveLine.Command> commands = LiveLine.of("a -x && b 'c; d'; e");
        assertEquals(commands, LiveLine.of(LiveLine.joined(commands)));
        assertEquals("b 'c; d'; e", LiveLine.joined(commands.subList(1, 3)),
                "and what is left of it begins with a command");
    }

    @Test
    void words_openOutWhatIsInBraces() {
        assertArrayEquals(new String[] {"umount", "-l", "/mnt/dev/shm", "/mnt/dev/pts", "/mnt/dev"},
                LiveLine.words("umount -l /mnt/dev{/shm,/pts,}"));
        assertArrayEquals(new String[] {"mkdir", "ac", "ad", "bc", "bd"}, LiveLine.words("mkdir {a,b}{c,d}"));
        assertArrayEquals(new String[] {"echo", "{a}", "'{a,b}'"}, LiveLine.words("echo {a} '{a,b}'"));
    }
}

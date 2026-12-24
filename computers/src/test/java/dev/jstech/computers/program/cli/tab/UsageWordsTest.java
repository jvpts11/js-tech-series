/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.tab;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class UsageWordsTest {

    @Test
    void expected_whatIsInBracketsMayBeLeftOut() {
        assertEquals(Set.of("-l", "<file>"), after("[-l] <file>"));
        assertEquals(Set.of("<file>"), after("[-l] <file>", "-l"));
        assertEquals(Set.of(), after("[-l] <file>", "-l", "notes.txt"));
    }

    @Test
    void expected_aBarWithRoomPartsTwoWaysOfTypingIt() {
        final String usage = "install <package> | list | remove <package>";
        assertEquals(Set.of("install", "list", "remove"), after(usage));
        assertEquals(Set.of("<package>"), after(usage, "remove"));
        assertEquals(Set.of(), after(usage, "list"));
    }

    @Test
    void expected_aBarWithoutRoomPartsTwoWords() {
        assertEquals(Set.of("start", "stop"), after("<service> start|stop", "cron"));
        assertEquals(Set.of("dir=in", "dir=out"), after("dir=in|out"));
    }

    @Test
    void expected_threeDotsSayItMayComeAgain() {
        assertEquals(Set.of("<file>"), after("<file>...", "a", "b"));
        assertEquals(Set.of("<file>"), after("[<file>]...", "a", "b", "c"));
    }

    @Test
    void expected_aSwitchItDoesNotNameIsPassedOver() {
        assertEquals(Set.of("<folder>"), after("[<folder>]", "-la"));
    }

    @Test
    void expected_aVerbIsReadWhateverItsLetters() {
        assertEquals(Set.of("<package>"), after("install <package>", "INSTALL"));
    }

    @Test
    void switches_areThoseInBracketsWhereverTheyStand() {
        assertEquals(Set.of("-r", "--all"), UsageWords.of("<file> [-r] [--all]", word -> false).switches());
        assertTrue(UsageWords.isSwitch("/y"));
        assertTrue(UsageWords.isSwitch("--help"));
        assertTrue(!UsageWords.isSwitch("-5") && !UsageWords.isSwitch("-"));
    }

    private static Set<String> after(final String usage, final String... before) {
        return UsageWords.of(usage, word -> false).expected(List.of(before), true);
    }
}

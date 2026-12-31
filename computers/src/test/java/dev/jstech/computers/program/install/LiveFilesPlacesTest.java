/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.install;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What the live medium's shell refuses of files and folders, in the words a real one uses. */
class LiveFilesPlacesTest {

    private static final LiveInstallState.Env ENV = new LiveInstallState.Env(
            List.of(new LiveInstallState.Device("sda", 20_480)), false, 0L, 4, 2_000, 4, false, 6_000L, false,
            (typed, byCategory) -> null);

    private LiveInstallState live;

    @BeforeEach
    void setUp() {
        this.live = new LiveInstallState(LiveInstallState.Distro.ARCH);
    }

    private LiveTurn type(final String line) {
        return this.live.run(line, ENV);
    }

    @Test
    void echo_underAFileIsNotADirectory() {
        final LiveTurn turn = type("echo x > /root/install.txt/y");
        assertFalse(turn.ok());
        assertTrue(turn.text().contains("Not a directory"), turn.text());
        assertTrue(type("cat /root/install.txt").ok(), "the file is as it was");
        assertFalse(this.live.writeFileAt("/root/install.txt/y", "x"), "an editor is refused there too");
    }

    @Test
    void mkdir_overAFileSaysItExists() {
        final LiveTurn turn = type("mkdir /root/install.txt");
        assertFalse(turn.ok());
        assertTrue(turn.text().contains("File exists"), turn.text());
        assertFalse(type("cd /root/install.txt").ok());
    }

    @Test
    void mkdir_stopsAtTheMostNamesASessionKeeps() {
        for (int i = 0; i < LiveFiles.MOST_NAMES; i++) {
            type("mkdir /root/d" + i);
        }
        assertFalse(type("mkdir /root/one_more").ok());
        assertFalse(type("echo > /root/empty").ok(), "an empty file is a name too");
        assertTrue(type("mkdir /root/d1").ok(), "one there already takes no room");
    }

    @Test
    void run_refusesAPipeAndLeavesOneInQuotesAlone() {
        assertFalse(type("lsblk | grep sda").ok());
        assertTrue(type("echo 'a | b' > /root/notes").ok());
        assertEquals("a | b", this.live.fileAt("/root/notes"));
    }

    @Test
    void fdisk_withListPrintsTheTablesAndOpensNoEditor() {
        final LiveTurn turn = type("fdisk -l");

        assertTrue(turn.ok(), turn.text());
        assertTrue(turn.text().contains("Disk /dev/sda: 20 GiB"), turn.text());
        assertTrue(type("fdisk -l /dev/sda").text().contains("Disk /dev/sda: 20 GiB"));
        assertFalse(type("fdisk -l /dev/sdx").ok(), "a disk that is not there is said not to be");
    }

    @Test
    void hostname_aloneSaysWhatTheMediumIsCalledAndNamesNothing() {
        assertEquals("archiso", type("hostname").text().strip());
        assertFalse(type("hostname works").ok(), "the medium takes no name");
    }
}

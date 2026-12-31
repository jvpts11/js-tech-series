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

import dev.jstech.computers.program.tty.ITtyProcess;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** A second filesystem made while an installation's root is mounted: the root stays the one it was. */
class LiveDisksSecondRootTest {

    private static final LiveInstallState.Env ENV = new LiveInstallState.Env(
            List.of(new LiveInstallState.Device("sda", 20_480)), true, 0L, 4, 2000, 4, false, 6_000L, false,
            (typed, byCategory) -> null);

    private LiveFiles files;
    private boolean laidOut;
    private LiveDisks disks;

    @BeforeEach
    void setUp() {
        this.files = new LiveFiles("/mnt", "");
        this.laidOut = false;
        this.disks = new LiveDisks("/mnt", () -> this.laidOut);
        this.disks.writeTable("sda", List.of(new LiveDisks.Partition(1, 8_192, false),
                new LiveDisks.Partition(2, 0, false)), true);
        this.make("sda1");
        assertTrue(this.mount("sda1").ok(), "the first root is mounted");
    }

    @Test
    void mkfsExt4_onAnotherPartitionLeavesTheRootMounted() {
        this.make("sda2");

        assertEquals("sda1", this.disks.rootDevice());
        assertTrue(this.disks.mounted());
        assertFalse(this.disks.mkfsExt4(List.of("/dev/sda1"), ENV).ok(), "the mounted root is still not formatted");
    }

    @Test
    void mount_anotherFilesystemTakesTheRootWhileNothingIsOnIt() {
        this.make("sda2");

        assertTrue(this.mount("sda2").ok());
        assertEquals("sda2", this.disks.rootDevice());
    }

    @Test
    void mount_anotherFilesystemIsRefusedOverALaidOutBase() {
        this.make("sda2");
        this.laidOut = true;

        final LiveTurn turn = this.mount("sda2");

        assertFalse(turn.ok());
        assertTrue(turn.text().contains("already mounted or mount point busy"), turn.text());
        assertEquals("sda1", this.disks.rootDevice());
    }

    @Test
    void load_keepsEveryFilesystemMade() {
        this.make("sda2");
        final LiveSaved saved = new LiveSaved();
        this.disks.save(saved);

        final LiveDisks again = new LiveDisks("/mnt");
        again.load(saved);

        assertEquals("sda1", again.rootDevice());
        assertTrue(again.mount("mount /dev/sda2 /mnt".split(" "), this.files).ok());
    }

    private LiveTurn mount(final String device) {
        return this.disks.mount(("mount /dev/" + device + " /mnt").split(" "), this.files);
    }

    /* Makes the filesystem and waits for the tool, since nothing is on the disk until it is done. */
    private void make(final String device) {
        final LiveTurn turn = this.disks.mkfsExt4(List.of("/dev/" + device), ENV);
        assertTrue(turn.ok(), turn.text());
        final ITtyProcess tool = turn.tool();
        tool.begin(0L);
        for (int tick = 1; !tool.over() && tick < 100_000; tick++) {
            tool.advance(tick, null);
        }
        assertTrue(tool.over(), "the filesystem was made");
    }
}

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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.disk.DiskReport;
import dev.jstech.computers.os.disk.PartitionRole;
import dev.jstech.computers.os.disk.PartitionScheme;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.tty.IRestOfALine;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.program.tty.ITtySink;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * What the shell of a live medium does beyond the steps themselves: a line of several commands, a place mounted by
 * mistake and let go again, and the disks shown as what is on them already.
 */
class LiveShellTest {

    private static final String UNPACK = "tar xpf /mnt/cdrom/stages/stage3-*.tar.xz";

    /** A disk of another system's: its firmware partition, and the rest of it with that system on it. */
    private static final DiskReport.Disk FRAMES_DISK = new DiskReport.Disk(0, 0, "Disk", 20_480L, PartitionScheme.GPT,
            List.of(new DiskReport.Part(1, 0L, 512L, 1L, "fat32", "", PartitionRole.EFI, false, false, ""),
                    new DiskReport.Part(2, 512L, 19_000L, 4_000L, "ntfs", "System", PartitionRole.DATA, false, false,
                            "Frames XP")));

    /** What the last line printed, at once and by the tools it left running. */
    private final List<String> watched = new ArrayList<>();
    private long clock;

    @Test
    void run_severalCommands_doesEachInOrderAndWaitsForTheLongOnes() {
        final LiveInstallState st = new LiveInstallState(LiveInstallState.Distro.ARCH);
        this.type(st, "mkfs.ext4 /dev/sdb && mount /dev/sdb /mnt && pacstrap -K /mnt base linux; ls /mnt");

        assertTrue(this.seen().contains("Creating filesystem with"), this.seen());
        assertTrue(this.seen().contains("==> Creating install root at /mnt"), this.seen());
        assertTrue(this.watched.getLast().contains("etc"), "and the last one lists what the third laid out");
    }

    @Test
    void run_andAfterOneThatWasRefused_isNotRunWhereASemicolonIs() {
        final LiveInstallState st = new LiveInstallState(LiveInstallState.Distro.ARCH);
        final LiveTurn turn = this.type(st, "mount /dev/sdb /mnt && mkdir /root/after; mkdir /root/anyway");

        assertTrue(turn.text().contains("wrong fs type"), turn.text());
        final String here = this.type(st, "ls").text();
        assertTrue(here.contains("anyway") && !here.contains("after"), here);
    }

    @Test
    void run_andAfterAQuestionAnsweredNo_isNotRun() {
        final LiveInstallState st = this.archWithABase();
        this.type(st, "arch-chroot /mnt");
        this.type(st, "pacman -S grub && mkdir /after", "n");
        assertFalse(this.type(st, "ls /").text().contains("after"), "the install was called off, so nothing follows");
        this.type(st, "pacman -S grub && mkdir /after", "y");
        assertTrue(this.type(st, "ls /").text().contains("after"));
    }

    @Test
    void run_interrupted_letsGoOfTheWholeLine() {
        final LiveInstallState st = new LiveInstallState(LiveInstallState.Distro.ARCH);
        final ITtyProcess tool = st.run("mkfs.ext4 /dev/sdb; mkdir /root/after", this.world(null)).tool();
        assertNotNull(tool);
        tool.begin(0L);
        tool.advance(1L, null);
        tool.interrupt(2L, null);
        assertTrue(tool.over());
        assertFalse(this.type(st, "ls").text().contains("after"));
    }

    /** A tool is found again by its line, so a line whose first commands are done says only what is left of it. */
    @Test
    void run_severalCommands_saysWhatIsLeftOfTheLineAsItGoesOn() {
        final LiveInstallState st = new LiveInstallState(LiveInstallState.Distro.ARCH);
        final ITtyProcess tool = st.run("mkdir /root/a && mkfs.ext4 /dev/sda && mkfs.ext4 /dev/sdb && mount /dev/sdb"
                + " /mnt", this.world(null)).tool();
        final IRestOfALine line = (IRestOfALine) tool;
        tool.begin(100L);
        assertEquals("mkfs.ext4 /dev/sda && mkfs.ext4 /dev/sdb && mount /dev/sdb /mnt", line.lineLeft());
        assertEquals(100L, line.frontSince());

        long now = 100L;
        while (line.lineLeft().startsWith("mkfs.ext4 /dev/sda")) {
            tool.advance(++now, null);
        }
        assertEquals("mkfs.ext4 /dev/sdb && mount /dev/sdb /mnt", line.lineLeft());
        assertEquals(now, line.frontSince());

        // Moved along once, much later, the rest is played to the end all the same.
        tool.advance(now + 100_000L, null);
        assertTrue(tool.over());
        assertTrue(this.type(st, "lsblk").text().contains("/mnt"));
    }

    @Test
    void run_whatNeedsTheTerminalToItself_isToldApart() {
        final LiveInstallState st = new LiveInstallState(LiveInstallState.Distro.ARCH);
        assertTrue(this.type(st, "cd /root && nano notes.txt").text().contains("nano: type it on a line of its own."));
        this.type(st, "mkfs.ext4 /dev/sdb; reboot");
        assertTrue(this.seen().contains("reboot: type it on a line of its own."), this.seen());
        assertTrue(this.type(st, "ls &&").text().contains("syntax error near unexpected token"));
    }

    @Test
    void make_saysItInstallsOnlyWhenItDoes() {
        final LiveInstallState st = this.gentooWithSources();
        this.type(st, "make -j4");
        assertFalse(this.seen().contains("INSTALL"), "building a kernel installs none");
        assertFalse(this.type(st, "make frobnicate").ok());
        assertTrue(this.type(st, "make modules_install").text().contains("INSTALL /lib/modules/"));
        assertEquals("  INSTALL /boot", this.type(st, "make install").text());
    }

    @Test
    void reboot_onArchWithNothingInstalled_namesNoStepOfGentoos() {
        final LiveInstallState st = new LiveInstallState(LiveInstallState.Distro.ARCH);
        final String missing = this.type(st, "reboot").text();
        assertTrue(missing.contains("pacstrap") && !missing.contains("genkernel"), missing);
        assertTrue(this.type(new LiveInstallState(LiveInstallState.Distro.GENTOO), "reboot").text()
                .contains("genkernel"));
    }

    @Test
    void pacman_withNoMirror_namesTheHostItLookedFor() {
        final LiveInstallState st = this.archWithABase();
        this.type(st, "arch-chroot /mnt");
        final LiveInstallState.Env alone = new LiveInstallState.Env(List.of(new LiveInstallState.Device("sda", 20_480),
                new LiveInstallState.Device("sdb", 512_000)), false, 0L, 4, 2000, 4, false, 6_000L, false,
                (typed, byCategory) -> null);
        final String said = st.run("pacman -S vim", alone).text();
        assertTrue(said.contains("Could not resolve host: network"), said);
        assertFalse(said.contains("mainframe"), said);
    }

    @Test
    void umount_takesAMountMadeInTheWrongPlaceAway() {
        final LiveInstallState st = new LiveInstallState(LiveInstallState.Distro.ARCH);
        assertEquals("umount: /mnt: not mounted.", this.type(st, "umount /mnt").text());
        this.type(st, "mkfs.ext4 /dev/sda");
        this.type(st, "mkfs.ext4 /dev/sdb");
        this.type(st, "mount /dev/sda /mnt");
        this.type(st, "cd /mnt");
        assertEquals("umount: /mnt: target is busy.", this.type(st, "umount /mnt").text(), "somebody stands in it");
        this.type(st, "cd");
        assertTrue(this.type(st, "umount /dev/sda").ok(), "by its device as well as by its place");
        assertFalse(this.type(st, "lsblk").text().contains(" /mnt"), "it is nowhere now");
        assertTrue(this.type(st, "mkfs.ext4 /dev/sda").ok(), "so it can be formatted again");
        assertTrue(this.type(st, "mount /dev/sdb /mnt").ok(), "and the other mounted in its place");
        assertTrue(this.type(st, "umount /nowhere").text().contains("no mount point specified"));
        assertTrue(this.type(st, "umount").text().contains("bad usage"));
    }

    /** The end of the handbook: out of the new system, everything unmounted, and the restart takes it as built. */
    @Test
    void umount_ofTheNewSystem_leavesItOnItsDisk() {
        final LiveInstallState st = this.gentooWithSources();
        this.type(st, "exit");
        assertEquals("umount: /mnt/gentoo: target is busy.", this.type(st, "umount /mnt/gentoo").text(),
                "the medium's places are still bound inside it");
        assertTrue(this.type(st, "umount -l /mnt/gentoo/dev{/shm,/pts,}").ok());
        assertTrue(this.type(st, "umount -R /mnt/gentoo").ok());
        assertFalse(this.type(st, "chroot /mnt/gentoo /bin/bash").ok(), "with its disk away there is no shell in it");

        final LiveInstallState back = LiveInstallState.deserialize(st.serialize());
        final String missing = back.run("reboot", this.everyStep()).text();
        assertFalse(missing.contains("no base system") || missing.contains("were not bound"), missing);
        assertEquals("sdb", back.targetDisk(), "the disk it is on is still the one it is on");
        final LiveTurn other = this.type(back, "mkfs.ext4 /dev/sda && mount /dev/sda /mnt/gentoo");
        assertTrue(other.ok() && this.seen().contains("the new system is on /dev/sdb, not on /dev/sda"), this.seen());
        assertEquals("sdb", back.targetDisk());
        assertTrue(this.type(back, "mount /dev/sdb /mnt/gentoo && chroot /mnt/gentoo /bin/bash").ok(),
                "and mounted again it is there to go on with");
    }

    @Test
    void mkfs_overTheUnmountedNewSystem_startsItOver() {
        final LiveInstallState st = this.archWithABase();
        this.type(st, "umount /mnt");
        this.type(st, "mkfs.ext4 /dev/sdb");
        this.type(st, "mount /dev/sdb /mnt");
        assertFalse(this.type(st, "arch-chroot /mnt").ok(), "nothing is on a filesystem just made");
        assertFalse(this.type(st, "ls /mnt").text().contains("etc"));
    }

    @Test
    void lsblkAndBlkid_showWhatIsOnADiskAlready() {
        final LiveInstallState st = new LiveInstallState(LiveInstallState.Distro.ARCH);
        final String disks = this.type(st, "lsblk", FRAMES_DISK).text();
        assertTrue(disks.contains("|-sda1") && disks.contains("512M") && disks.contains("`-sda2"), disks);
        assertFalse(disks.contains("sdb1"), "the other has nothing on it: " + disks);
        final String ids = this.type(st, "blkid", FRAMES_DISK).text();
        assertTrue(ids.contains("/dev/sda2: LABEL=\"System\"") && ids.contains("TYPE=\"ntfs\""), ids);
        assertTrue(ids.contains("/dev/sda1:") && ids.contains("TYPE=\"vfat\""), ids);
        assertEquals(List.of("sda", "sda1", "sda2", "sdb"), st.deviceNames(List.of("sda", "sdb")),
                "and they are there to be named");
    }

    @Test
    void fdisk_opensOnTheTableThereIsAndWarnsBeforeItGoes() {
        final LiveInstallState st = new LiveInstallState(LiveInstallState.Distro.ARCH);
        this.type(st, "fdisk /dev/sda", FRAMES_DISK, "p", "g", "q");
        assertTrue(this.seen().contains("Microsoft basic data") && this.seen().contains("EFI System"), this.seen());
        assertFalse(this.seen().contains("does not contain a recognized partition table"), this.seen());
        assertTrue(this.seen().contains("The device contains 'gpt' signature and it will be removed"), this.seen());
        assertTrue(this.type(st, "lsblk", FRAMES_DISK).text().contains("sda2"), "and left unwritten it is all there");

        this.type(st, "fdisk /dev/sda", FRAMES_DISK, "g", "n 512M", "w");
        final String after = this.type(st, "lsblk", FRAMES_DISK).text();
        assertTrue(after.contains("sda1") && !after.contains("sda2"), "written, it is the session's: " + after);
    }

    @Test
    void fdisk_keepsTheNumbersAndWhatIsOnThePartitionsLeft() {
        final LiveInstallState st = new LiveInstallState(LiveInstallState.Distro.ARCH);
        this.type(st, "fdisk /dev/sda", FRAMES_DISK, "d", "1", "w");
        final String left = this.type(st, "lsblk", FRAMES_DISK).text();
        assertTrue(left.contains("sda2") && !left.contains("sda1"), left);
        final LiveInstallState back = LiveInstallState.deserialize(st.serialize());
        assertTrue(this.type(back, "blkid", FRAMES_DISK).text().contains("LABEL=\"System\""),
                "and what is on it is still known after a load");
        this.type(back, "fdisk /dev/sda", FRAMES_DISK, "n 256M", "p", "q");
        assertTrue(this.seen().contains("Created a new partition 1 "), "the number that is free: " + this.seen());
    }

    @Test
    void fdisk_warnsOfAFilesystemOverTheWholeDiskAndOfOneInUse() {
        final LiveInstallState st = new LiveInstallState(LiveInstallState.Distro.ARCH);
        this.type(st, "mkfs.ext4 /dev/sdb");
        this.type(st, "mount /dev/sdb /mnt");
        this.type(st, "fdisk /dev/sdb", (DiskReport.Disk) null, "q");
        assertTrue(this.seen().contains("The device contains 'ext4' signature"), this.seen());
        assertTrue(this.seen().contains("This disk is currently in use"), this.seen());
        this.type(st, "fdisk /dev/sda", (DiskReport.Disk) null, "q");
        assertFalse(this.seen().contains("signature") || this.seen().contains("in use"), this.seen());
    }

    @Test
    void mkfs_overAWholeDiskThatHadATable_takesItsPartitionsWithIt() {
        final LiveInstallState st = new LiveInstallState(LiveInstallState.Distro.ARCH);
        assertTrue(this.type(st, "mkfs.ext4 /dev/sda", FRAMES_DISK).ok());
        assertFalse(this.type(st, "lsblk", FRAMES_DISK).text().contains("sda1"));
        assertNull(this.type(st, "mount /dev/sda /mnt", FRAMES_DISK).tool());
        assertEquals("sda", st.targetDisk());
    }

    private LiveInstallState archWithABase() {
        final LiveInstallState st = new LiveInstallState(LiveInstallState.Distro.ARCH);
        this.type(st, "mkfs.ext4 /dev/sdb");
        this.type(st, "mount /dev/sdb /mnt");
        this.type(st, "pacstrap -K /mnt base linux linux-firmware");
        return st;
    }

    /** Gentoo as far as standing in the kernel's sources, the medium's places bound in as the handbook has it. */
    private LiveInstallState gentooWithSources() {
        final LiveInstallState st = new LiveInstallState(LiveInstallState.Distro.GENTOO);
        for (final String line : List.of("mkfs.ext4 /dev/sdb", "mount /dev/sdb /mnt/gentoo", "cd /mnt/gentoo", UNPACK,
                "mount --types proc /proc /mnt/gentoo/proc", "mount --rbind /sys /mnt/gentoo/sys",
                "mount --rbind /dev /mnt/gentoo/dev", "mount --bind /run /mnt/gentoo/run",
                "chroot /mnt/gentoo /bin/bash", "emerge-webrsync", "emerge sys-kernel/gentoo-sources",
                "eselect kernel set 1", "cd /usr/src/linux")) {
            assertTrue(this.type(st, line).ok(), () -> line + ": " + this.seen());
        }
        return st;
    }

    private LiveTurn type(final LiveInstallState st, final String line, final String... answers) {
        return this.type(st, line, null, answers);
    }

    /** One line on a machine whose first disk holds {@code held}, and what it leaves running played to its end. */
    private LiveTurn type(final LiveInstallState st, final String line, final DiskReport.Disk held,
                          final String... answers) {
        this.clock += 10L;
        this.watched.clear();
        final LiveTurn turn = st.run(line, this.world(held));
        turn.lines().forEach(said -> this.watched.add(said.text()));
        if (turn.tool() != null) {
            this.play(turn.tool(), answers);
        }
        return turn;
    }

    private void play(final ITtyProcess tool, final String... answers) {
        final Deque<String> told = new ArrayDeque<>(List.of(answers));
        final ITtySink glass = new ITtySink() {
            @Override
            public void line(final CliLine line) {
                LiveShellTest.this.watched.add(line.text());
            }

            @Override
            public void redraw(final CliLine line) {
                LiveShellTest.this.watched.set(LiveShellTest.this.watched.size() - 1, line.text());
            }
        };
        tool.begin(this.clock);
        for (int guard = 0; !tool.over() && guard < 400_000; guard++) {
            tool.advance(this.clock, glass);
            if (tool.asking() != null) {
                tool.answer(told.isEmpty() ? "" : told.pollFirst(), this.clock, glass);
            }
            this.clock++;
        }
        assertTrue(tool.over(), "the tool came to an end");
    }

    private LiveInstallState.Env world(final DiskReport.Disk held) {
        return new LiveInstallState.Env(List.of(new LiveInstallState.Device("sda", 20_480, 1, held),
                new LiveInstallState.Device("sdb", 512_000)), true, this.clock, 4, 2000, 4, false, 6_000L, false,
                (typed, byCategory) -> null);
    }

    private LiveInstallState.Env everyStep() {
        return new LiveInstallState.Env(this.world(null).devices(), true, this.clock, 4, 2000, 4, false, 6_000L, true,
                (typed, byCategory) -> null);
    }

    private String seen() {
        return String.join("\n", this.watched);
    }
}

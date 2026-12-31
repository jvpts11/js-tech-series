/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.firmware.FirmwarePayloads;
import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.OsGating;
import dev.jstech.computers.os.PackageManagerKind;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.boot.BootController;
import dev.jstech.computers.os.boot.BootLines;
import dev.jstech.computers.os.boot.BootSequence;
import dev.jstech.computers.os.disk.DiskLayout;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.PartitionEntry;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.InstallerPage;
import dev.jstech.computers.os.install.InstallerStyle;
import dev.jstech.computers.os.install.OsInstallJob;
import dev.jstech.computers.os.install.OsInstallRunner;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.os.media.MediaReaderBlockEntity;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

import static dev.jstech.tests.testkit.computers.TestShell.text;

/**
 * UNIX System V is the oldest of the systems met at a Unix prompt, and keeps its own habits.
 *
 * <p>It runs where the others cannot, on a machine of the first age, and what tells it from a Linux is older than
 * a Linux: people live under /usr, drives are mounted under /mnt, the kernel is a file at the root, and it says
 * very little on its way up or down.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class UnixGameTests {

    private static final String ARENA = "empty";

    private static final BlockPos WHERE = new BlockPos(2, 2, 2);

    private static final int SETTLE = 4;

    private static final ResourceLocation UNIX = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "unix");
    private static final ResourceLocation MC_DOS = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "mc_dos");

    private UnixGameTests() {
    }

    /** It is a family of its own, runs from the first age, and takes its programs from media alone. */
    @GameTest(template = ARENA)
    public static void unix_runsOnAMachineOfTheFirstAge(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = vintage(helper, WHERE);
        if (computer == null) {
            return;
        }
        helper.assertTrue(computer.installOs(UNIX), "a vintage machine takes it");
        final OsDef system = computer.installedOs();
        helper.assertTrue(system != null && system.platform() == Platform.UNIX,
                "it is its own family: " + (system == null ? "none" : system.platform()));
        helper.assertTrue(OsGating.canInstall(system.minEra(), computer.installedEra()),
                "the first age is where it begins");
        helper.assertTrue(system.packageManager() == PackageManagerKind.NONE,
                "it has no manager that installs from a network");
        helper.assertTrue(BootController.targetForComputer(computer) == BootController.BootTarget.TERMINAL_ONLY,
                "and it comes up at a terminal");
        helper.assertTrue(BootLines.menuFor(computer, 200).isEmpty(), "with no boot menu, which it never had");
        helper.succeed();
    }

    /** It signs itself, counts this machine's memory in bytes, checks its root and says it is ready. */
    @GameTest(template = ARENA)
    public static void boot_countsTheMemoryThatIsInTheMachine(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = vintage(helper, WHERE);
        if (computer == null) {
            return;
        }
        helper.assertTrue(computer.installOs(UNIX), "UNIX installs on the machine");
        final BootSequence up = BootLines.forMachine(computer, helper.getLevel());
        final long total = computer.ramTotalMb() * 1_024_000L;
        helper.assertTrue(has(up, "UNIX System V Release 3.2"), "it signs itself: " + labels(up));
        helper.assertTrue(has(up, "Copyright (c) 1984, 1986, 1987 Bellwether Labs"), "with its maker: " + labels(up));
        helper.assertTrue(has(up, "Total real memory     = " + total),
                "the memory is this machine's, in bytes: " + labels(up));
        helper.assertTrue(has(up, "Available memory      = " + (total - 524_288L)),
                "less what the system keeps for itself: " + labels(up));
        helper.assertTrue(last(up).equals("The system is ready."), "and it ends by saying so: " + last(up));

        helper.assertTrue(last(BootLines.shutdownFor(computer, false)).equals("The system is down."),
                "it stops on the sentence it has always stopped on");
        helper.assertTrue(has(BootLines.shutdownFor(computer, true), "INIT: New run level: 6"),
                "and a restart is run level 6, not 0");
        helper.succeed();
    }

    /** People live under /usr, the kernel is a file at the root, and uname answers as System V does. */
    @GameTest(template = ARENA)
    public static void shell_keepsSystemVsOwnHabits(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = vintage(helper, WHERE);
        if (computer == null) {
            return;
        }
        helper.assertTrue(computer.installOs(UNIX), "UNIX installs on the machine");
        computer.setPowered(true);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    helper.assertTrue(cli.shellFamily() == ShellFamily.POSIX, "its kernel gives the shell Unix verbs");
                    // The prompt names the machine by its hostname, which a new machine is given until one is chosen.
                    helper.assertTrue(("player@" + computer.hostname() + ":~ $").equals(cli.prompt()),
                            "sh stands at home; got " + cli.prompt());
                    final CliShell shell = CliCommands.shellFor(cli, 52);
                    helper.assertTrue("/usr/player".equals(text(shell.run("pwd", cli)).trim()),
                            "home is under /usr; got " + text(shell.run("pwd", cli)));
                    final String root = text(shell.run("ls /", cli));
                    helper.assertTrue(root.contains("usr/") && root.contains("mnt/") && root.contains("unix"),
                            "the root has /usr, /mnt and the kernel in it; got " + root);
                    helper.assertFalse(root.contains("home/") || root.contains("media/"),
                            "and neither /home nor /media, which came later; got " + root);
                    helper.assertTrue(text(shell.run("cat /etc/inittab", cli)).contains("initdefault"),
                            "init's table is where it has always been");
                    shell.run("cd /etc", cli);
                    helper.assertTrue(("player@" + computer.hostname() + ":/etc $").equals(cli.prompt()),
                            "the prompt follows; got " + cli.prompt());
                    shell.run("cd ~", cli);
                    helper.assertTrue(("player@" + computer.hostname() + ":~ $").equals(cli.prompt()),
                            "and ~ is its own home; got " + cli.prompt());
                    // A folder that is not there is said so in a Unix's own words, never the DOS prompt's.
                    final String noCd = text(shell.run("cd nowhere/", cli));
                    helper.assertTrue(noCd.contains("cd: nowhere/: No such file or directory"),
                            "cd names the folder it could not find; got " + noCd);
                    final String noLs = text(shell.run("ls nowhere/", cli));
                    helper.assertTrue(noLs.contains("ls: nowhere/: No such file or directory"),
                            "and ls says so too, where it printed nothing; got " + noLs);
                    final String everything = text(shell.run("uname -a", cli)).trim();
                    helper.assertTrue(everything.startsWith("UNIX " + computer.hostname() + " 3.2 2 IA-"),
                            "uname gives the system, the node, the release, the version and the machine; got "
                                    + everything);
                    helper.assertTrue(text(shell.run("apt install vim", cli)).contains("not found")
                                    && text(shell.run("pkg install vim", cli)).contains("not found"),
                            "and no manager of another family is here");
                })
                .thenSucceed();
    }

    /**
     * Snake comes with UNIX and takes the whole terminal: a Vintage machine runs UNIX with no desktop to open Snake's
     * window in, and the game could not be played on it at all.
     */
    @GameTest(template = ARENA)
    public static void snake_comesWithTheSystemAndTakesTheTerminal(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = vintage(helper, WHERE);
        if (computer == null) {
            return;
        }
        helper.assertTrue(computer.installOs(UNIX), "UNIX installs on the machine");
        computer.setPowered(true);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    final CliShell.Response played = CliCommands.shellFor(cli, 80).run("snake", cli);
                    helper.assertTrue(played.handOver() != null && "snake".equals(played.handOver().editor()),
                            "snake gives the terminal to the game, with nothing installed first; got "
                                    + played.handOver());
                })
                .thenSucceed();
    }

    /**
     * installpkg takes the package on the medium in the drive, which is the only way this system installs
     * anything, and the medium itself is met under /mnt.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void installpkg_installsWhatTheMediumInTheDriveCarries(final GameTestHelper helper) {
        final BlockPos readerPos = WHERE.east();
        helper.setBlock(WHERE, ComputingModule.MAINFRAME.get());
        if (!(helper.getBlockEntity(WHERE) instanceof MainframeBlockEntity machine)) {
            helper.fail("no machine at " + WHERE);
            return;
        }
        TestWorldBuilder.installMainframeBuild(machine);
        machine.uninstallOs();
        // A graphics card gives the machine peripheral ports, which is what the drive beside it links to.
        machine.getInventory().setStackInSlot(MainframeBlockEntity.GPU_SLOTS_START,
                new ItemStack(ComputingModule.GPU_HD_7970.get()));
        helper.assertTrue(machine.installOs(UNIX), "UNIX installs on the machine");
        machine.togglePower();
        helper.setBlock(readerPos, ComputingModule.CD_DRIVE.get());
        if (!(helper.getBlockEntity(readerPos) instanceof MediaReaderBlockEntity reader)) {
            helper.fail("no drive at " + readerPos);
            return;
        }
        final ResourceLocation scc = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "scc");
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 4, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(machine, helper.getLevel());
                    final CliShell shell = CliCommands.shellFor(cli, 52);
                    helper.assertTrue(text(shell.run("installpkg", cli)).contains("no package medium in a drive"),
                            "with nothing in the drive it says so");
                    final ItemStack disc = new ItemStack(ComputingModule.CD_ROM.get());
                    MediaItem.setKind(disc, MediaKind.PROGRAM_INSTALL);
                    MediaItem.setPayload(disc, scc);
                    reader.mediaSlot().setStackInSlot(0, disc);
                    // A program made for every family ships on a disc in the older dialect, so its manifest is .PKG.
                    helper.assertTrue(text(shell.run("ls /mnt/d", cli)).contains("SCC.PKG"),
                            "the medium is met under /mnt; got " + text(shell.run("ls /mnt/d", cli)));
                    final String said = text(shell.run("installpkg", cli));
                    helper.assertTrue(said.contains("Installing the scc package.")
                                    && said.contains("Setting up "),
                            "it takes what the medium carries; got " + said);
                    TestWorldBuilder.finishSetup(machine, helper.getLevel(), helper.absolutePos(WHERE));
                    helper.assertTrue(cli.hasProgram(scc), "and the program is installed");
                    helper.assertTrue(text(shell.run("ls /usr/bin", cli)).contains("scc"),
                            "where System V put such things; got " + text(shell.run("ls /usr/bin", cli)));
                    helper.assertTrue(text(shell.run("installpkg vim", cli)).contains("no such package"),
                            "and a package that is on no medium is refused by name");
                })
                .thenSucceed();
    }

    /**
     * The System V installer asks the disk and the name together, on the same page, in its own style. It never
     * names a disk {@code ada0}: that is bsdinstall's own way of naming one, not this one's.
     */
    @GameTest(template = ARENA)
    public static void sysvInstaller_asksTheDiskAndTheNameOnOnePageInItsOwnStyle(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = vintageWithUnixInstallMedia(helper);
        if (computer == null) {
            return;
        }
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 4, () -> {
                    computer.setNeedsPost(false);
                    helper.assertTrue(FirmwarePayloads.beginInstall(helper.getLevel(), computer, -1L, -1) == null,
                            "the System V installer opens");
                    final InstallerFlow flow = computer.installer();
                    helper.assertTrue(flow != null && flow.style() == InstallerStyle.SYSTEM_V,
                            "in its own style");
                    helper.assertTrue(flow.page() == InstallerPage.SETTINGS,
                            "the disk and the name are asked on one page, the way the first age's installers did");
                    helper.assertFalse(flow.disks().isEmpty(), "the disk is offered");
                    helper.assertFalse("ada0".equals(flow.disks().get(0).label()),
                            "System V names a disk its own way, not bsdinstall's: " + flow.disks().get(0).label());
                })
                .thenSucceed();
    }

    /**
     * The disk this installer offers already carries MC-DOS on a partition over half of it: by default the disk is
     * kept and UNIX goes in the free half beside it, and the inline choice can erase it instead, or be taken back
     * before anything is written. The name the page asks for becomes the machine's, and the installer waits on its
     * last page for the reboot once the copy ends, MC-DOS still on its own partition.
     */
    @GameTest(template = ARENA)
    public static void sysvInstaller_keepsOrErasesTheDiskItAlreadySharesAndKeepsTheNameGiven(
            final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = vintage(helper, WHERE);
        if (computer == null) {
            return;
        }
        helper.assertTrue(computer.installOs(MC_DOS), "MC-DOS is on the machine's one disk already");
        // MC-DOS's partition takes half the disk, as its FDISK could have left it, and the other half is free.
        final ItemStack dosDisk = computer.systemDisk();
        final DiskLayout whole = DiskPartitions.layout(dosDisk);
        DiskPartitions.relayout(dosDisk, whole.resize(1, whole.reachMb() / 2, false, 0L).layout());
        computer.setPowered(true); // installOs above does not power the machine on by itself
        final BlockPos readerPos = WHERE.east();
        helper.setBlock(readerPos, ComputingModule.FLOPPY_DRIVE.get());
        if (!(helper.getBlockEntity(readerPos) instanceof MediaReaderBlockEntity reader)) {
            helper.fail("no drive at " + readerPos);
            return;
        }
        final ItemStack disc = new ItemStack(ComputingModule.FLOPPY_DISK.get());
        MediaItem.setKind(disc, MediaKind.OS_INSTALL);
        MediaItem.setPayload(disc, UNIX);
        reader.mediaSlot().setStackInSlot(0, disc);
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 4, () -> {
                    computer.setNeedsPost(false);
                    helper.assertTrue(FirmwarePayloads.beginInstall(helper.getLevel(), computer, -1L, -1) == null,
                            "the System V installer opens on the machine that already runs MC-DOS");
                    final InstallerFlow flow = computer.installer();
                    helper.assertTrue(flow != null, "the machine opened an installer");
                    final InstallerFlow.Disk disk = flow.target();
                    helper.assertTrue(disk != null && disk.hasSystem() && "MC-DOS".equals(disk.holds()),
                            "the disk already carries MC-DOS: " + disk);
                    helper.assertTrue(flow.eraseSlot() == InstallerFlow.NO_DISK,
                            "by default the disk is kept, UNIX going in its free half");
                    flow.askErase(disk.slot());
                    flow.confirmErase();
                    helper.assertTrue(flow.eraseSlot() == disk.slot(), "choosing 1 erases it on the spot");
                    flow.cancelErase();
                    helper.assertTrue(flow.eraseSlot() == InstallerFlow.NO_DISK,
                            "and choosing 2 afterwards puts it back to sharing the disk");
                    flow.setComputerName("DESK");
                    for (int i = 0; i < flow.style().stages().size() && !flow.started(); i++) {
                        flow.next();
                    }
                    final OsInstallJob job = computer.installing();
                    helper.assertTrue(job != null, "the copy started");
                    for (int i = 0; i <= job.ticksTotal(); i++) {
                        OsInstallRunner.tick(computer, helper.getLevel(), IHostAddress.of(WHERE));
                    }
                    helper.assertTrue("DESK".equalsIgnoreCase(computer.console().computerName()),
                            "the machine took the name it was given; got " + computer.console().computerName());
                    final InstallerFlow after = computer.installer();
                    helper.assertTrue(after != null && after.page() == InstallerPage.DONE,
                            "and the installer waits on its last page for the reboot");
                    final ItemStack written = computer.diskInSlot(0);
                    PartitionEntry unix = null;
                    for (final PartitionEntry partition : DiskPartitions.layout(written).partitions()) {
                        if (OsDisks.systemsOn(DiskPartitions.view(written, partition.number())).has(UNIX)) {
                            unix = partition;
                        }
                    }
                    helper.assertTrue(unix != null && unix.number() != 1 && unix.fs() == FileSystemType.UFS,
                            "UNIX went on a UFS partition of its own: " + unix);
                    helper.assertTrue(OsDisks.systemsOn(DiskPartitions.view(written, 1)).has(MC_DOS),
                            "and MC-DOS is still on its own partition");
                })
                .thenSucceed();
    }

    /** A vintage machine with an empty disk and a floppy drive beside it holding the System V install medium. */
    private static PersonalComputerBlockEntity vintageWithUnixInstallMedia(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = vintage(helper, WHERE);
        if (computer == null) {
            return null;
        }
        computer.setPowered(true);
        final BlockPos readerPos = WHERE.east();
        helper.setBlock(readerPos, ComputingModule.FLOPPY_DRIVE.get());
        if (!(helper.getBlockEntity(readerPos) instanceof MediaReaderBlockEntity reader)) {
            helper.fail("no drive at " + readerPos);
            return null;
        }
        final ItemStack disc = new ItemStack(ComputingModule.FLOPPY_DISK.get());
        MediaItem.setKind(disc, MediaKind.OS_INSTALL);
        MediaItem.setPayload(disc, UNIX);
        reader.mediaSlot().setStackInSlot(0, disc);
        return computer;
    }

    private static boolean has(final BootSequence sequence, final String label) {
        for (final BootSequence.Line line : sequence.lines()) {
            if (line.label().english().equals(label)) {
                return true;
            }
        }
        return false;
    }

    private static String last(final BootSequence sequence) {
        return sequence.lines().isEmpty() ? ""
                : sequence.lines().get(sequence.lines().size() - 1).label().english();
    }

    private static String labels(final BootSequence sequence) {
        final StringBuilder out = new StringBuilder();
        for (final BootSequence.Line line : sequence.lines()) {
            out.append(line.label().english()).append(" | ");
        }
        return out.toString();
    }

    private static PersonalComputerBlockEntity vintage(final GameTestHelper helper, final BlockPos at) {
        helper.setBlock(at, ComputingModule.VINTAGE_PERSONAL_COMPUTER.get());
        if (!(helper.getBlockEntity(at) instanceof PersonalComputerBlockEntity computer)) {
            helper.fail("no vintage personal computer at " + at);
            return null;
        }
        final ItemStackHandler hardware = computer.getHardware();
        hardware.setStackInSlot(PersonalComputerBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(HardwareItems.MOTHERBOARD_BABYAT_VINTAGE.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.CPU_SLOT,
                new ItemStack(HardwareItems.CPU_INTEGRA_486SX.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.RAM_SLOTS_START,
                new ItemStack(HardwareItems.RAM_SIMM_4.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.PSU_SLOT, new ItemStack(HardwareItems.PSU_300.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.DISK_SLOTS_START,
                new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)));
        return computer;
    }
}

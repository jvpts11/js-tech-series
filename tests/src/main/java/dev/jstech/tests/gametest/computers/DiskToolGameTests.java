/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.EraStorage;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.machine.DiskTools;
import dev.jstech.computers.machine.DriveTable;
import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.disk.DiskCommand;
import dev.jstech.computers.os.disk.DiskLayout;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.DiskReport;
import dev.jstech.computers.os.disk.PartitionRole;
import dev.jstech.computers.os.disk.PartitionScheme;
import dev.jstech.computers.os.disk.PartitionTable;
import dev.jstech.computers.os.install.DiskChoices;
import dev.jstech.computers.os.install.InstallPlan;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.program.tty.ITtySink;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.util.Sizes;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.TestCli;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The disk tools (computers/docs/design/storage-devices.md): the machine refuses to delete or format the partition its
 * system runs from, converts only an empty disk, writes a new table erasing the disk, and resizes by the file system's
 * rules; Linux's lsblk, fdisk -l and mkfs, and Frames' DiskPart, say so as their real ones do; and the machine starts
 * next from a volume chosen only when a system is on it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class DiskToolGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos AT = new BlockPos(4, 2, 4);
    private static final ResourceLocation UBUNTU = ResourceLocation.fromNamespaceAndPath("jsc", "ubuntu");
    private static final ResourceLocation FRAMES_10 = ResourceLocation.fromNamespaceAndPath("jsc", "frames_10");

    private DiskToolGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void tools_refuseTheSystemsOwnPartitionAndConvertOnlyAnEmptyDisk(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, FRAMES_10);
        helper.startSequence()
                .thenExecute(() -> {
                    helper.assertTrue(read(pc, DiskCommand.delete(0, 1)).refusal() == DiskReport.Refusal.MOUNTED,
                            "the partition the system runs from is never deleted");
                    helper.assertTrue(read(pc, DiskCommand.format(0, 1, "fat32")).refusal()
                            == DiskReport.Refusal.MOUNTED, "nor formatted");
                    helper.assertTrue(read(pc, DiskCommand.convert(1, PartitionScheme.MBR)).refusal()
                            == DiskReport.Refusal.NOT_EMPTY, "a disk with a partition is not converted");
                    final DiskReport erased = read(pc, DiskCommand.table(1, PartitionScheme.MBR));
                    helper.assertTrue(erased.refusal() == null && erased.disk(1).empty()
                            && erased.disk(1).scheme() == PartitionScheme.MBR, "a new table erases the disk");
                    helper.assertTrue(read(pc, DiskCommand.convert(1, PartitionScheme.GPT)).disk(1).scheme()
                            == PartitionScheme.GPT, "and an empty disk converts");
                    final DiskReport made = read(pc, DiskCommand.create(1, 0L, 1_024L, "exfat"));
                    helper.assertTrue(made.refusal() == null && made.disk(1).parts().size() == 1
                            && made.disk(1).parts().get(0).fileSystem() == FileSystemType.EXFAT,
                            "a partition is made with its file system");
                    helper.assertTrue(read(pc, DiskCommand.table(0, PartitionScheme.GPT)).refusal()
                            == DiskReport.Refusal.MOUNTED, "and the system's own disk is never erased");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void linux_mountedExt4OnlyGrowsAndMkfsRefusesIt(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, UBUNTU);
        helper.startSequence()
                .thenExecute(() -> {
                    final DiskReport.Part root = DiskTools.report(pc, null).disk(0).part(1);
                    helper.assertTrue(root != null && root.mounted(), "the root is mounted");
                    helper.assertTrue(read(pc, DiskCommand.resize(0, 1, root.sizeMb() / 2)).refusal()
                                    == DiskReport.Refusal.SHRINKS_ONLY_UNMOUNTED,
                            "a mounted ext4 shrinks only unmounted");
                    final ServerCliComputer cli = new ServerCliComputer(pc, helper.getLevel());
                    final CliShell shell = CliCommands.shellFor(cli, 80);
                    helper.assertTrue(TestCli.contains(shell.run("mkfs.ext4 /dev/sda1", cli),
                            "is mounted; will not make a filesystem here!"), "mkfs refuses the root");
                    helper.assertTrue(TestCli.contains(shell.run("mkfs.ext4 /dev/sdb1", cli), "done"),
                            "and formats the second disk's partition");
                    helper.assertTrue(DiskPartitions.layout(pc.diskInSlot(1)).find(1).fs() == FileSystemType.EXT4,
                            "which is now ext4");
                    final CliShell.Response lsblk = shell.run("lsblk -f", cli);
                    helper.assertTrue(TestCli.contains(lsblk, "sdb1 ext4") && TestCli.contains(lsblk, " /"),
                            "lsblk lists it, and the root mounted at /");
                    helper.assertTrue(TestCli.contains(shell.run("fdisk -l /dev/sda", cli), "Disklabel type"),
                            "and fdisk -l prints the table");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void diskpart_selectsADiskAndSaysWhyItCannotConvertIt(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, FRAMES_10);
        helper.startSequence()
                .thenExecute(() -> {
                    final ServerCliComputer cli = new ServerCliComputer(pc, helper.getLevel());
                    final CliShell shell = CliCommands.shellFor(cli, 80);
                    final ITtyProcess diskpart = shell.run("diskpart", cli).started();
                    helper.assertTrue(diskpart != null, "diskpart takes the terminal over");
                    final List<String> said = new ArrayList<>();
                    final ITtySink sink = new ITtySink() {
                        @Override
                        public void line(final CliLine line) {
                            said.add(line.text());
                        }

                        @Override
                        public void redraw(final CliLine line) {
                            said.add(line.text());
                        }
                    };
                    diskpart.begin(0L);
                    diskpart.advance(0L, sink);
                    diskpart.answer("list disk", 1L, sink);
                    diskpart.answer("select disk 1", 2L, sink);
                    diskpart.answer("convert gpt", 3L, sink);
                    final String all = String.join("\n", said);
                    helper.assertTrue(all.contains("Disk 1 is now the selected disk."), "selects the disk: " + all);
                    helper.assertTrue(all.contains("Virtual Disk Service error:")
                            && all.contains("Only an empty disk can be converted."), "and says why not: " + all);
                    diskpart.answer("exit", 4L, sink);
                    helper.assertTrue(diskpart.over(), "exit leaves it");
                })
                .thenSucceed();
    }

    /*
     * A volume keeps its letter when a partition is made on the system's disk, as Frames remembers its mounted devices;
     * diskpart lists every volume at its letter and selects one.
     */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void letters_stayWhenAPartitionIsMade_andDiskpartListsVolumes(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, FRAMES_10);
        helper.startSequence()
                .thenExecute(() -> {
                    final String second = DriveTable.placeOf(1, 1);
                    helper.assertTrue(Character.valueOf('D').equals(DriveTable.volumeLetters(pc).get(second)),
                            "the second disk is D:; got " + DriveTable.volumeLetters(pc));
                    final ItemStack disk = pc.diskInSlot(0);
                    final DiskLayout layout = DiskPartitions.layout(disk);
                    final int system = DiskPartitions.written(disk) ? DiskPartitions.table(disk).open()
                            : layout.partitions().getFirst().number();
                    final DiskLayout shrunk = layout.resize(system, layout.find(system).sizeMb() / 2, false, 0L)
                            .layout();
                    final DiskLayout.FreeSpace gap = shrunk.free().getLast();
                    DiskPartitions.relayout(disk, shrunk.create(gap.startMb(), gap.sizeMb(), FileSystemType.NTFS,
                            PartitionRole.DATA).layout());
                    helper.assertTrue(Character.valueOf('D').equals(DriveTable.volumeLetters(pc).get(second)),
                            "a partition made on the first disk leaves the second D:; got "
                                    + DriveTable.volumeLetters(pc));
                    final ServerCliComputer cli = new ServerCliComputer(pc, helper.getLevel());
                    final ITtyProcess diskpart = CliCommands.shellFor(cli, 80).run("diskpart", cli).started();
                    final List<String> said = new ArrayList<>();
                    final ITtySink sink = new ITtySink() {
                        @Override
                        public void line(final CliLine line) {
                            said.add(line.text());
                        }

                        @Override
                        public void redraw(final CliLine line) {
                            said.add(line.text());
                        }
                    };
                    diskpart.begin(0L);
                    diskpart.advance(0L, sink);
                    diskpart.answer("list volume", 1L, sink);
                    diskpart.answer("select volume 0", 2L, sink);
                    diskpart.answer("detail volume", 3L, sink);
                    final String all = String.join("\n", said);
                    helper.assertTrue(all.contains("Volume ###") && all.contains(" D  "),
                            "list volume needs no disk and shows the letters: " + all);
                    helper.assertTrue(all.contains("Volume 0 is the selected volume.")
                            && all.contains("Volume Capacity"), "and a volume is selected and detailed: " + all);
                })
                .thenSucceed();
    }

    /* At Frames' prompt dir takes a wildcard and a file's name, and rd /s /q takes a folder with what is in it. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void dosPrompt_dirTakesWildcardsAndFiles_andRdTakesATree(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, FRAMES_10);
        helper.startSequence()
                .thenExecute(() -> {
                    final ServerCliComputer cli = new ServerCliComputer(pc, helper.getLevel());
                    cli.writeFile("a.txt", "one");
                    helper.assertTrue(cli.writeFile("b.csv", "two").ok(), "a second file, of another kind");
                    cli.makeDir("x");
                    cli.makeDir("x\\y");
                    cli.writeFile("x\\y\\z.txt", "three");
                    final TerminalAt term = new TerminalAt(pc, helper.getLevel());
                    final String texts = term.type("dir *.txt");
                    helper.assertTrue(texts.contains("a.txt") && !texts.contains("b.csv"),
                            "dir *.txt lists the text files alone: " + texts);
                    final String one = term.type("dir b.csv");
                    helper.assertTrue(one.contains("b.csv") && !one.contains("File Not Found"),
                            "dir of one file lists it: " + one);
                    term.type("rd /s /q x");
                    helper.assertTrue(cli.listDisk("").entries().stream()
                                    .noneMatch(entry -> entry.name().equalsIgnoreCase("x")),
                            "rd /s /q takes the folder with what is in it");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void startup_choosesOnlyAVolumeWithASystemAndStartsFromItsDisk(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, FRAMES_10);
        helper.startSequence()
                .thenExecute(() -> {
                    helper.assertTrue(read(pc, DiskCommand.startup(1, 1)).refusal() == DiskReport.Refusal.NO_SYSTEM,
                            "a volume with no system on it is never started from");
                    final DiskReport.Disk own = DiskTools.report(pc, null).disk(0);
                    DiskReport.Part running = null;
                    for (final DiskReport.Part part : own.parts()) {
                        if (part.mounted() && !part.swap()) {
                            running = part;
                        }
                    }
                    helper.assertTrue(running != null, "the system runs from a partition of its own disk");
                    helper.assertTrue(read(pc, DiskCommand.startup(0, running.number())).refusal() == null,
                            "its own volume is chosen");
                    helper.assertTrue(pc.bootDiskSlot() == own.slot(),
                            "and its disk is the one the machine starts from: " + pc.bootDiskSlot());
                })
                .thenSucceed();
    }

    /* A running PC of the Standard with that system, and a second, plain disk beside its own. */
    /**
     * What is free on a partition is what its files leave of its size, in whole megabytes rounded up: a size that is
     * no whole number of items is held in more items than it has room for, and counting from those would call room
     * free that is not there, which a resize would then take away from what the partition holds.
     */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void freeSpace_isWhatTheFilesLeaveOfThePartition(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, FRAMES_10);
        helper.startSequence()
                .thenExecute(() -> {
                    final long perItem = EraStorage.mbPerItem(HardwareRegistry.disk(pc.diskInSlot(1)).era());
                    final long size = perItem * 3 + perItem / 2 + 1;
                    read(pc, DiskCommand.table(1, PartitionScheme.GPT));
                    helper.assertTrue(read(pc, DiskCommand.create(1, 0L, size, "exfat")).refusal() == null,
                            "a partition of " + size + " MB is made");
                    final ItemStack volume = DiskPartitions.view(pc.diskInSlot(1), 1);
                    helper.assertTrue(DiskPartitions.sizeMbOf(volume) == size, "at the size asked for");
                    DiskFilesystem.write(volume, "notes.txt", FileType.TXT, "x".repeat(4_000), Long.MAX_VALUE,
                            FilesystemKind.HIERARCHICAL);
                    final long held = Sizes.ceilDiv(DiskFilesystem.filesWeight(volume) * perItem,
                            StorageKey.MB_EQ_PER_ITEM);
                    helper.assertTrue(held > 0 && DiskPartitions.freeMbOf(volume) == size - held,
                            "free is the size less what the file takes; got " + DiskPartitions.freeMbOf(volume)
                                    + " of " + size + ", the file taking " + held);
                })
                .thenSucceed();
    }

    /* Under UEFI, Setup's New on an empty disk of the old table makes it GPT, the 512 MB EFI system partition first. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void setupNew_underUefiOnAnEmptyMbrDisk_makesTheEfiPartitionFirst(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, FRAMES_10);
        final ItemStack second = pc.diskInSlot(1);
        DiskPartitions.write(second, new PartitionTable(DiskLayout.empty(PartitionScheme.MBR,
                DiskPartitions.layout(second).diskMb()), List.of(), 0));
        final InstallerFlow flow = Installers.beginning(pc, helper.getLevel(), OsRegistry.getOs(FRAMES_10), 1.0);
        helper.assertTrue(flow.facts().scheme() == PartitionScheme.GPT, "a Standard machine starts under UEFI");
        final long start = DiskPartitions.layout(pc.diskInSlot(1)).free().getFirst().startMb();
        helper.assertTrue(Installers.newPartition(pc, flow, 1, start, 0L),
                "New makes a partition on the empty disk");
        final DiskLayout now = DiskPartitions.layout(pc.diskInSlot(1));
        helper.assertTrue(now.scheme() == PartitionScheme.GPT && now.partitions().size() == 2
                        && now.partitions().getFirst().role() == PartitionRole.EFI
                        && now.partitions().getFirst().sizeMb() == InstallPlan.EFI_MB,
                "the disk is GPT, the EFI system partition first and the system's after it; got " + now);
        helper.succeed();
    }

    /*
     * Setup's New with a size typed into its box makes the system's partition that size, after the EFI system
     * partition, and leaves the rest of the disk free for another New.
     */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void setupNew_withASize_makesThePartitionThatSize(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, FRAMES_10);
        final ItemStack second = pc.diskInSlot(1);
        final long diskMb = DiskPartitions.layout(second).diskMb();
        DiskPartitions.write(second, new PartitionTable(DiskLayout.empty(PartitionScheme.MBR, diskMb), List.of(),
                0));
        final InstallerFlow flow = Installers.beginning(pc, helper.getLevel(), OsRegistry.getOs(FRAMES_10), 1.0);
        final long asked = Math.min(4_096L, (diskMb - InstallPlan.EFI_MB) / 2);
        final long start = DiskPartitions.layout(pc.diskInSlot(1)).free().getFirst().startMb();
        helper.assertTrue(Installers.newPartition(pc, flow, 1, start, asked), "New makes a partition of the size");
        final DiskLayout now = DiskPartitions.layout(pc.diskInSlot(1));
        helper.assertTrue(now.partitions().size() == 2 && now.partitions().getLast().sizeMb() == asked,
                "the system's partition is the " + asked + " MB asked for; got " + now);
        helper.assertTrue(!now.free().isEmpty(), "and the rest of the disk is left free; got " + now);
        helper.succeed();
    }

    /*
     * Two systems on one disk each keep their own console: opening the other's partition never writes this one's over
     * it, and coming back finds what was installed here still installed.
     */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void twoSystemsOnOneDisk_eachKeepsWhatWasInstalledOnIt(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, FRAMES_10);
        final ItemStack disk = pc.diskInSlot(0);
        final DiskLayout layout = DiskPartitions.layout(disk);
        final int system = DiskPartitions.written(disk) ? DiskPartitions.table(disk).open()
                : layout.partitions().getFirst().number();
        final DiskLayout.Change shrunk = layout.resize(system, layout.find(system).sizeMb() / 2, false, 0L);
        helper.assertTrue(shrunk.ok(), "the system's partition shrinks: " + shrunk.refusal());
        final DiskLayout.FreeSpace gap = shrunk.layout().free().getLast();
        final DiskLayout.Change two = shrunk.layout().create(gap.startMb(), gap.sizeMb(), FileSystemType.FAT32,
                PartitionRole.DATA);
        helper.assertTrue(two.ok(), "a second partition is made: " + two.refusal());
        DiskPartitions.relayout(disk, two.layout());
        helper.assertTrue(pc.console().install("jsc:ark"), "a program is installed on the system open now");
        pc.setChanged();
        pc.setBootOnce(0, two.number(), null);
        helper.assertTrue(!pc.console().isInstalled("jsc:ark"), "the other partition's console is its own");
        pc.setBootOnce(0, system, null);
        helper.assertTrue(pc.console().isInstalled("jsc:ark"), "and the first system still has what it installed");
        helper.succeed();
    }

    /* Ubuntu's guided page opens on installing beside the system a disk holds, never on erasing it. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void ubuntuSetup_opensOnInstallingAlongsideTheSystemADiskHolds(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, FRAMES_10);
        final InstallerFlow flow = Installers.beginning(pc, helper.getLevel(), OsRegistry.getOs(UBUNTU), 1.0);
        helper.assertTrue(DiskChoices.ubuntuChosen(flow) == DiskChoices.Option.Kind.ALONGSIDE && flow.targetSlot() == 0,
                "it starts beside Frames on disk 0; got " + DiskChoices.ubuntuChosen(flow) + " on disk "
                        + flow.targetSlot());
        helper.succeed();
    }

    private static PersonalComputerBlockEntity withSecondDisk(final GameTestHelper helper,
                                                             final ResourceLocation system) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(AT, system);
        pc.getHardware().setStackInSlot(PersonalComputerBlockEntity.DISK_SLOTS_START + 1,
                new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500)));
        return pc;
    }

    private static DiskReport read(final PersonalComputerBlockEntity pc, final String path) {
        return DiskReport.read(DiskTools.reply(pc, pc.getLevel(), path));
    }
}

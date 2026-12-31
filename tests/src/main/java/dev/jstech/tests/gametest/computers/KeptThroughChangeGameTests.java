/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.machine.DiskTools;
import dev.jstech.computers.machine.PlayerBuilds;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.disk.DiskCommand;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.PartitionScheme;
import dev.jstech.computers.os.disk.ZfsMirrors;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.RemovedFiles;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.os.fs.SystemTree;
import dev.jstech.computers.os.harbor.Container;
import dev.jstech.computers.os.harbor.Harbor;
import dev.jstech.computers.os.install.OsInstallJob;
import dev.jstech.computers.os.install.OsInstallRunner;
import dev.jstech.computers.os.player.PlayerSystem;
import dev.jstech.computers.os.player.PlayerSystems;
import dev.jstech.computers.os.proc.ProcessTable;
import dev.jstech.computers.os.raid.MdArray;
import dev.jstech.computers.os.raid.MdArrays;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliSystems;
import dev.jstech.computers.sigma.SystemFacts;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.LocalStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.GameText;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import dev.jstech.tests.testkit.computers.TestShell;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a computer keeps when something about it changes: an array's items when one of its disks is pulled, a disk
 * nobody chose when the one being installed on is, what a player deleted or wrote again when a system is installed or
 * a mirror repaired beside it, the system started by itself when another is chosen once, another player's build of the
 * same name, and a window's number when another closes; and what a network's reads and holds leave behind.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class KeptThroughChangeGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos AT = new BlockPos(4, 2, 4);
    private static final int SETTLE = 6;
    /* The second disk's bay, beside the one the system is on. */
    private static final int SECOND = 1;
    /* More kinds of item than a studio's grid shows of one read. */
    private static final int KINDS = 300;
    private static final StorageKey DIAMOND = StorageKey.of(Items.DIAMOND);
    private static final ResourceLocation UBUNTU = ResourceLocation.fromNamespaceAndPath("jsc", "ubuntu");
    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath("jsc", "debian");
    private static final ResourceLocation FREEBSD = ResourceLocation.fromNamespaceAndPath("jsc", "freebsd");
    private static final ResourceLocation FRAMES_10 = ResourceLocation.fromNamespaceAndPath("jsc", "frames_10");
    private static final String CALCULATOR = "jsc:calculator";
    private static final String EDITOR = "jsc:editor";
    /* The same players in every run, for a world kept from the last one. */
    private static final UUID ANA = UUID.fromString("3b1f6a52-0000-4000-8000-0000000000a1");
    private static final UUID BRUNO = UUID.fromString("3b1f6a52-0000-4000-8000-0000000000b2");

    private KeptThroughChangeGameTests() {
    }

    /**
     * A disk pulled out of a software mirror leaves its items on the other one, once and not twice; put back, or
     * another in its place, it is no member until it is added.
     */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void mirror_keepsTheItemsOfADiskPulledOut(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, UBUNTU);
        final int bay = PersonalComputerBlockEntity.DISK_SLOTS_START + SECOND;
        helper.assertTrue(new LocalStore(List.of(pc.diskInSlot(SECOND)), () -> { }).insert(DIAMOND, 50L) == 50L,
                "the second disk takes the items");
        final MdArrays.Result made = MdArrays.create(pc, "md0", List.of("sda", "sdb"), 0L);
        helper.assertTrue(made.ok(), "the mirror is made; said " + made.message().english());
        helper.assertTrue(state(pc) == MdArray.State.CLEAN, "and is clean; got " + state(pc));

        final ItemStack pulled = pc.getHardware().extractItem(bay, 1, false);
        helper.assertTrue(held(pc.diskInSlot(0)) == 50L, "the other disk has them; got " + held(pc.diskInSlot(0)));
        helper.assertTrue(held(pulled) == 0L, "and the one pulled no more; got " + held(pulled));
        helper.assertTrue(state(pc) == MdArray.State.DEGRADED, "the mirror runs on one; got " + state(pc));

        pc.getHardware().setStackInSlot(bay, blankDisk());
        helper.assertTrue(state(pc) == MdArray.State.DEGRADED,
                "another disk in the same bay is no member of it; got " + state(pc));
        final MdArrays.Result added = MdArrays.add(pc, "md0", "sdb", 0L);
        helper.assertTrue(added.ok(), "until it is added; said " + added.message().english());
        helper.assertTrue(state(pc) == MdArray.State.REBUILDING, "and its copy rebuilt; got " + state(pc));
        helper.succeed();
    }

    /** A copy whose disk is swapped under it ends there: the system goes on no disk nobody chose. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void install_endsWhenItsDiskIsSwappedAndGoesOnNoOther(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, FRAMES_10);
        pc.setInstalling(new OsInstallJob(DEBIAN.toString(), SECOND, OsInstallJob.NO_READER, 10, 10));
        for (int i = 0; i < 3; i++) {
            OsInstallRunner.tick(pc, helper.getLevel(), pc.hostAddress());
        }
        helper.assertTrue(pc.installing() != null, "the copy is under way");
        pc.getHardware().setStackInSlot(PersonalComputerBlockEntity.DISK_SLOTS_START + SECOND, blankDisk());
        for (int i = 0; i < 20; i++) {
            OsInstallRunner.tick(pc, helper.getLevel(), pc.hostAddress());
        }
        helper.assertTrue(pc.installing() == null, "the copy is over");
        helper.assertTrue(OsDisks.systemsOn(pc.diskInSlot(SECOND)).ids().isEmpty(),
                "the disk put in its place takes no system");
        helper.assertTrue(OsDisks.systemsOn(pc.diskInSlot(0)).has(FRAMES_10)
                && !OsDisks.systemsOn(pc.diskInSlot(0)).has(DEBIAN), "nor does the machine's own disk");
        helper.succeed();
    }

    /** A second system installed on a disk leaves what a player deleted of the first gone; a repair puts it back. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void secondSystem_leavesWhatThePlayerDeletedOfTheFirst(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, FRAMES_10);
        final String lost = SystemTree.files(Platform.FRAMES, false).getFirst().path();
        helper.assertTrue(pc.installOs(FRAMES_10, SECOND), "Frames goes on the second disk");
        helper.assertTrue(RemovedFiles.remove(pc.diskInSlot(SECOND), lost), "one of its files is deleted");
        helper.assertTrue(pc.installOs(UBUNTU, SECOND), "Ubuntu goes beside it");
        helper.assertTrue(RemovedFiles.removed(pc.diskInSlot(SECOND), lost), lost + " stays deleted");
        helper.assertTrue(pc.installOs(FRAMES_10, SECOND), "Frames is installed again over itself");
        helper.assertFalse(RemovedFiles.removed(pc.diskInSlot(SECOND), lost), "which puts it back");
        helper.succeed();
    }

    /** What a player deleted of the system on one partition is that partition's own, whatever goes on another. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void secondPartition_leavesWhatThePlayerDeletedOnTheFirst(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, FRAMES_10);
        ask(pc, DiskCommand.table(SECOND, PartitionScheme.GPT));
        ask(pc, DiskCommand.create(SECOND, 0L, 200_000L, "ntfs"));
        ask(pc, DiskCommand.create(SECOND, 200_000L, 200_000L, "ext4"));
        final String lost = SystemTree.files(Platform.FRAMES, false).getFirst().path();
        DiskPartitions.open(pc.diskInSlot(SECOND), 1);
        helper.assertTrue(pc.installOs(FRAMES_10, SECOND), "Frames goes on the first");
        helper.assertTrue(RemovedFiles.remove(pc.diskInSlot(SECOND), lost), "one of its files is deleted");
        DiskPartitions.open(pc.diskInSlot(SECOND), 2);
        helper.assertFalse(RemovedFiles.removed(pc.diskInSlot(SECOND), lost), "the second misses nothing");
        helper.assertTrue(pc.installOs(UBUNTU, SECOND), "Ubuntu goes on the second");
        DiskPartitions.open(pc.diskInSlot(SECOND), 1);
        helper.assertTrue(RemovedFiles.removed(pc.diskInSlot(SECOND), lost), lost + " stays deleted on the first");
        helper.succeed();
    }

    /** The other system of a disk, chosen for one start, is what starts once: the next start is the default's again. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void bootOnce_leavesTheDisksDefaultAsItWas(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, FRAMES_10);
        ask(pc, DiskCommand.table(SECOND, PartitionScheme.GPT));
        ask(pc, DiskCommand.create(SECOND, 0L, 200_000L, "ntfs"));
        ask(pc, DiskCommand.create(SECOND, 200_000L, 200_000L, "ext4"));
        helper.assertTrue(DiskPartitions.layout(pc.diskInSlot(SECOND)).partitions().size() == 2,
                "the disk has two partitions");
        DiskPartitions.open(pc.diskInSlot(SECOND), 1);
        helper.assertTrue(pc.installOs(FRAMES_10, SECOND), "Frames goes on the first");
        DiskPartitions.open(pc.diskInSlot(SECOND), 2);
        helper.assertTrue(pc.installOs(UBUNTU, SECOND), "Ubuntu, the last installed, on the second");

        pc.setBootOnce(SECOND, 1, null);
        helper.assertTrue(DiskPartitions.table(pc.diskInSlot(SECOND)).open() == 1, "Frames is chosen for one start");
        OsDisks.openForBoot(pc.diskInSlot(SECOND));
        helper.assertTrue(DiskPartitions.table(pc.diskInSlot(SECOND)).open() == 2,
                "the start after it is Ubuntu's again; got partition "
                        + DiskPartitions.table(pc.diskInSlot(SECOND)).open());
        helper.succeed();
    }

    /** A mirror's repair gives back no damaged file over one the player has written at its place since. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void mirrorRepair_leavesAFileWrittenAgainSince(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, FREEBSD);
        ask(pc, DiskCommand.table(SECOND, PartitionScheme.GPT));
        ask(pc, DiskCommand.create(SECOND, 0L, 1_024L, "zfs"));
        ask(pc, DiskCommand.create(SECOND, 1_024L, 1_024L, "zfs"));
        final ItemStack disk = pc.diskInSlot(SECOND);
        ZfsMirrors.pair(disk, 1, disk, 2);
        final ItemStack pool = DiskPartitions.view(disk, 1);
        DriveVolumes.of(pool).corruptFile(new StoredFile("notes.txt", FileType.TXT, "old"));
        DriveVolumes.of(pool).corruptFile(new StoredFile("lost.txt", FileType.TXT, "lost"));
        helper.assertTrue(DiskFilesystem.write(pool, "notes.txt", FileType.TXT, "new", Long.MAX_VALUE,
                FilesystemKind.HIERARCHICAL) == DiskFilesystem.WriteResult.OK, "the player writes the file again");
        ZfsMirrors.scrub(pool, List.of(pc.diskInSlot(0), disk), 0L);
        DiskPartitions.commit(disk, pool);

        final ItemStack healed = DiskPartitions.view(disk, 1);
        helper.assertTrue("new".equals(DiskFilesystem.read(healed, "notes.txt").orElse("")),
                "it is still what the player wrote; got " + DiskFilesystem.read(healed, "notes.txt").orElse("none"));
        helper.assertTrue("lost".equals(DiskFilesystem.read(healed, "lost.txt").orElse("")),
                "and the one nobody wrote again comes back");
        helper.assertTrue(DriveVolumes.peek(healed).corruptedFiles().files().isEmpty(), "with none left damaged");
        helper.succeed();
    }

    /** A system built under the author, name and version of another player's is refused, and theirs left as it is. */
    @GameTest(template = ARENA)
    public static void playerSystem_isNotBuiltOverByAnotherPlayer(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(AT, FRAMES_10);
        final SystemFacts facts = new SystemFacts("Owned OS", "1.0", "Alex", "Standard", "x86", 64,
                SystemFacts.Kernel.OWN, List.of());
        final ResourceLocation id = PlayerSystem.idOf(facts);
        final ICliSystems.Kept first = PlayerBuilds.keepSystem(pc, helper.getLevel(), facts, "owned",
                Map.of("words.txt", "ana"), ANA);
        helper.assertTrue(first.kept(), "its player keeps it; said " + first.failure().english());
        helper.assertFalse(PlayerBuilds.keepSystem(pc, helper.getLevel(), facts, "copied",
                Map.of("words.txt", "bruno"), BRUNO).kept(), "another player's of the same id is refused");
        helper.assertTrue("ana".equals(PlayerSystems.withFiles(id).files().get("words.txt")),
                "and what the world keeps is the first's");
        helper.assertTrue(PlayerBuilds.keepSystem(pc, helper.getLevel(), facts, "owned",
                Map.of("words.txt", "again"), ANA).kept(), "whose player builds it again as they like");
        final CompoundTag saved = PlayerSystems.get(helper.getLevel().getServer()).save(new CompoundTag(),
                helper.getLevel().registryAccess());
        helper.assertFalse(saved.getList("Builders", Tag.TAG_COMPOUND).isEmpty(), "the world keeps whose it is");
        helper.succeed();
    }

    /** Each window's program has a number of its own, the same after another closes, and kill ends the one it names. */
    @GameTest(template = ARENA, timeoutTicks = 1200)
    public static void windows_eachKeepANumberOfTheirOwn(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(AT, DEBIAN);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(pc.isRunning() && !pc.needsPost() && !pc.booting()
                        && !pc.atBootMenu(), "the machine comes up"))
                .thenExecute(() -> {
                    pc.setOpenWindows(List.of(window(CALCULATOR, 1), window(EDITOR, 2)));
                    final int calculator = numberOf(helper, pc, CALCULATOR);
                    final int editor = numberOf(helper, pc, EDITOR);
                    helper.assertTrue(calculator != editor, "two windows, two numbers; both " + editor);
                    TestShell.shell(helper, pc, "kill " + ProcessTable.windowPid(editor, false));
                    helper.assertTrue(pc.openWindows().size() == 1
                                    && pc.openWindows().getFirst().key().equals(CALCULATOR),
                            "ending the second closes it and not the first; open " + pc.openWindows());
                    pc.setOpenWindows(List.of(window(EDITOR, 3), window(CALCULATOR, 1)));
                    helper.assertTrue(numberOf(helper, pc, CALCULATOR) == calculator,
                            "and the first goes by the number it had");
                })
                .thenSucceed();
    }

    /** A QUERY counts and sorts every row of the network's table, however few of them it shows. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void query_readsTheWholeTableBeforeItCounts(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final MainframeBlockEntity mainframe = network.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    int kinds = 0;
                    for (final Item item : BuiltInRegistries.ITEM) {
                        if (item != Items.AIR && kinds < KINDS
                                && network.rack().getServerStorage(0).insert(item, 2L) == 2L) {
                            kinds++;
                        }
                    }
                    helper.assertTrue(kinds == KINDS, "the server holds " + KINDS + " kinds; got " + kinds);
                })
                .thenExecuteAfter(SETTLE, () -> {
                    final IqlEngine.Outcome counted = iql(helper, mainframe, "QUERY COUNT(*) FROM items");
                    helper.assertTrue(counted.ok(), "the query runs; said " + counted.message());
                    final String count = counted.table().rows().getFirst().getFirst().english();
                    helper.assertTrue(count.equals(String.valueOf(KINDS)), "it counts them all; got " + count);
                })
                .thenSucceed();
    }

    /** What an Operation of several steps held for itself is not saved with its Mainframe, which it ends with. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void operationsOwnHolds_areNotSavedPastIt(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        network.seed(Items.IRON_INGOT, 128);
        final MainframeBlockEntity mainframe = network.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(iql(helper, mainframe, "LOCK 10 iron_ingot AS 'mine'").ok(), "a player's lock");
                    // Named as a composed Operation names what it holds as it runs.
                    helper.assertTrue(iql(helper, mainframe, "LOCK 10 iron_ingot AS 'composed-ab12cd34-0-1'").ok(),
                            "and one an Operation took");
                    final CompoundTag saved = mainframe.saveWithoutMetadata(helper.getLevel().registryAccess());
                    helper.assertTrue(saved.getList("ManualLocks", Tag.TAG_COMPOUND).size() == 1,
                            "only the player's is kept; got " + saved.getList("ManualLocks", Tag.TAG_COMPOUND));
                })
                .thenSucceed();
    }

    /** A pattern of many stars that matches nothing is answered at once, and an ordinary one still finds its file. */
    @GameTest(template = ARENA)
    public static void dir_answersAPatternOfManyStars(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(AT, FRAMES_10);
        final String letters = "a".repeat(24);
        helper.assertTrue(new ServerCliComputer(pc, helper.getLevel()).writeFile("C:\\" + letters + ".txt", "x").ok(),
                "a file with a long name");
        helper.assertFalse(TestShell.says(TestShell.shell(helper, pc, "dir " + "*a".repeat(30) + "b"), letters),
                "it does not answer to the pattern");
        helper.assertTrue(TestShell.says(TestShell.shell(helper, pc, "dir *.txt"), letters), "and does to its own");
        helper.succeed();
    }

    /** Containers run with no name asked for take the first number free, and with no limit the memory they need. */
    @GameTest(template = ARENA)
    public static void harbor_namesAndLimitsWhatIsRunWithNeither(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(AT, DEBIAN);
        helper.assertTrue(Harbor.run(pc, "", "webshop", 0, "", 0L).ok()
                && Harbor.run(pc, "", "webshop", 0, "", 0L).ok(), "two of one image run");
        helper.assertTrue(Harbor.stop(pc, "webshop-1", 0L).ok() && Harbor.remove(pc, "webshop-1", 0L).ok(),
                "the first is removed");
        final Harbor.Result third = Harbor.run(pc, "", "webshop", 0, "", 0L);
        helper.assertTrue(third.ok(), "and another runs; said " + GameText.resolve(third.message()));
        helper.assertTrue(Harbor.find(Harbor.containers(pc), "webshop-1") != null, "under the number left free");
        final Harbor.Result index = Harbor.run(pc, "", "itemindex", 0, "", 0L);
        helper.assertTrue(index.ok(), "one that needs more than the usual limit runs too; said "
                + GameText.resolve(index.message()));
        final Container running = Harbor.find(Harbor.containers(pc), "itemindex-1");
        helper.assertTrue(running != null && running.running(), "and stays up; got " + running);
        helper.succeed();
    }

    /* A running computer of that system, and a second, blank disk beside its own. */
    private static PersonalComputerBlockEntity withSecondDisk(final GameTestHelper helper,
                                                             final ResourceLocation system) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(AT, system);
        pc.getHardware().setStackInSlot(PersonalComputerBlockEntity.DISK_SLOTS_START + SECOND, blankDisk());
        return pc;
    }

    private static ItemStack blankDisk() {
        return new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500));
    }

    private static void ask(final PersonalComputerBlockEntity pc, final String path) {
        DiskTools.reply(pc, pc.getLevel(), path);
    }

    /* How many diamonds the disk holds. */
    private static long held(final ItemStack disk) {
        return new LocalStore(List.of(disk), () -> { }).view().getOrDefault(DIAMOND, 0L);
    }

    private static MdArray.State state(final PersonalComputerBlockEntity pc) {
        return MdArrays.views(pc, 0L).getFirst().state();
    }

    private static OpenWindow window(final String program, final int opened) {
        return new OpenWindow(program, 10, 10, 120, 140, false, false, "", 1, opened);
    }

    /* The number the open window of that program goes by on the machine. */
    private static int numberOf(final GameTestHelper helper, final PersonalComputerBlockEntity pc,
                                final String program) {
        final RamLedger.Entry entry = pc.ramLedger().entries().stream()
                .filter(one -> one.kind() == RamLedger.Kind.WINDOW && one.key().equals(program))
                .findFirst().orElse(null);
        helper.assertTrue(entry != null, "the window of " + program + " holds memory of its own");
        return entry.id();
    }

    private static IqlEngine.Outcome iql(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                         final String statement) {
        return NetworkFixtures.runIql(mainframe, new ServerCliComputer(mainframe, helper.getLevel()), statement);
    }
}

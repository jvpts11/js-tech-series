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
import dev.jstech.computers.MediaDevices;
import dev.jstech.computers.advancement.MachineOperators;
import dev.jstech.computers.block.ExtendedCdDriveBlock;
import dev.jstech.computers.blockentity.ClusterManagementComputerBlockEntity;
import dev.jstech.computers.blockentity.ExtendedCdDriveBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.Printer3DBlockEntity;
import dev.jstech.computers.blockentity.UpsBlockEntity;
import dev.jstech.computers.crafting.MultiStagePattern;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.virt.GuestHosts;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.os.virt.VirtualHosts;
import dev.jstech.computers.os.virt.Zones;
import dev.jstech.computers.power.UpsRating;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.villager.ComputerTrades;
import dev.jstech.core.energy.EnergyStore;
import dev.jstech.core.energy.IEnergyPort;
import dev.jstech.core.energy.WrongClass;
import dev.jstech.core.jstechseries.energy.JsEnergy;
import dev.jstech.core.jstechseries.network.NetworkMembers;
import dev.jstech.core.region.ChunkLoaders;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestMachineBlockEntity;
import dev.jstech.tests.TestMachines;
import dev.jstech.tests.testkit.computers.CraftingFixtures;
import dev.jstech.tests.testkit.computers.CraftingRig;
import dev.jstech.tests.testkit.computers.TestComputerEnergy;
import dev.jstech.tests.testkit.computers.TestComputerLoad;
import dev.jstech.tests.testkit.computers.TestFetchCommand;
import dev.jstech.tests.testkit.computers.TestShell;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * What a machine keeps, gives back or lets go of when it stops, is moved, broken, loaded again or fed the wrong line:
 * the chunks its anchor card held, who it is on the network, the tools its jobs left running, the systems of its
 * guests, the item its owner paid for, the disc it was asked to copy and the craft it was in the middle of.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class MachineAftermathGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final BlockPos MACHINE = new BlockPos(2, 2, 2);
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    /* The UPS, facing north as it is placed, and a computer on each side of it, west and east. */
    private static final BlockPos UPS = new BlockPos(3, 2, 2);
    private static final BlockPos WEST_OF_IT = new BlockPos(2, 2, 2);
    private static final BlockPos EAST_OF_IT = new BlockPos(4, 2, 2);
    private static final String ZONE = "web";
    private static final String FILE = "notes.txt";
    /* Lifted as what carries blocks lifts them: quietly, nothing dropped, its block entity gone first. */
    private static final int LIFTED = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS
            | Block.UPDATE_MOVE_BY_PISTON;
    private static final ResourceLocation DEBIAN = system("debian");
    private static final ResourceLocation SOLARIX = system("solarix_10");

    private MachineAftermathGameTests() {
    }

    /** A computer lifted whole by what carries blocks leaves no chunk held where it stood. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void anchorCard_liftedWithItsComputerLetsGo(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos at = helper.absolutePos(MACHINE);
        anchored(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertFalse(ChunkLoaders.loadedFrom(level, at).isEmpty(),
                        "the running computer keeps its chunks"))
                .thenExecute(() -> {
                    level.getChunkAt(at).removeBlockEntity(at);
                    level.setBlock(at, Blocks.AIR.defaultBlockState(), LIFTED);
                    helper.assertTrue(ChunkLoaders.loadedFrom(level, at).isEmpty(),
                            "gone from there, it keeps none of them from there");
                })
                .thenSucceed();
    }

    /** A miner lifted and set down elsewhere is the member of the network it was; one copied with its data is not. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void member_movedKeepsItsNodeAndACopyDrawsItsOwn(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos from = helper.absolutePos(MACHINE);
        final BlockPos to = helper.absolutePos(EAST_OF_IT);
        final BlockPos copy = helper.absolutePos(UPS.south(2));
        helper.setBlock(MACHINE, ComputingModule.ASIC_FORGE_A2.get());
        final BlockState state = helper.getBlockState(MACHINE);
        final NodeUuid[] node = new NodeUuid[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    node[0] = memberNode(level, from);
                    final CompoundTag kept = saved(level, from);
                    level.getChunkAt(from).removeBlockEntity(from);
                    level.setBlock(from, Blocks.AIR.defaultBlockState(), LIFTED);
                    setDown(level, to, state, kept);
                })
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(node[0].equals(memberNode(level, to)), "moved, it is the member it was");
                    setDown(level, copy, state, saved(level, to));
                })
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(node[0].equals(memberNode(level, to)), "and stays it with a copy beside it");
                    helper.assertFalse(node[0].equals(memberNode(level, copy)), "which is another member");
                })
                .thenSucceed();
    }

    /** A tool left in the background is worked to its end with nobody at the terminal, in the time it takes. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void job_runsTheToolItsLineStarts(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(MACHINE, DEBIAN);
        final String id = new ServerCliComputer(pc, helper.getLevel()).nodeId();
        TestFetchCommand.forget(id);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final List<String> said = TestShell.shell(helper, pc, TestFetchCommand.NAME + " &");
                    helper.assertTrue(TestShell.says(said, "[1]"), "it is left with the machine; got " + said);
                })
                .thenExecuteAfter(TestFetchCommand.WORK / 2, () -> helper.assertFalse(TestFetchCommand.fetched(id),
                        "half way through it has done nothing yet"))
                .thenWaitUntil(() -> helper.assertTrue(TestFetchCommand.fetched(id), "and then it has"))
                .thenSucceed();
    }

    /** A job whose tool has started stays on the list while it works, and kill stops it by its number. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void job_isListedWhileItWorksAndStoppedByItsNumber(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(MACHINE, DEBIAN);
        final String id = new ServerCliComputer(pc, helper.getLevel()).nodeId();
        TestFetchCommand.forget(id);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> TestShell.shell(helper, pc, TestFetchCommand.NAME + " &"))
                .thenExecuteAfter(TestFetchCommand.WORK / 2, () -> {
                    final List<String> listed = TestShell.shell(helper, pc, "jobs");
                    helper.assertTrue(listed.stream().anyMatch(line -> line.contains("1") && line.contains("running")
                                    && line.contains(TestFetchCommand.NAME)),
                            "half way through its work it is on the list, running; got " + listed);
                    final List<String> stopped = TestShell.shell(helper, pc, "kill %1");
                    helper.assertFalse(TestShell.says(stopped, "no such job"), "kill finds it; got " + stopped);
                    final List<String> none = TestShell.shell(helper, pc, "jobs");
                    helper.assertFalse(TestShell.says(none, TestFetchCommand.NAME), "and it is gone; got " + none);
                })
                .thenExecuteAfter(TestFetchCommand.WORK * 3, () -> helper.assertFalse(TestFetchCommand.fetched(id),
                        "stopped half way, it never does its work"))
                .thenSucceed();
    }

    /** What a job left running stops with the machine, unfinished. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void job_stopsWithTheMachine(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(MACHINE, DEBIAN);
        final String id = new ServerCliComputer(pc, helper.getLevel()).nodeId();
        TestFetchCommand.forget(id);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> TestShell.shell(helper, pc, TestFetchCommand.NAME + " &"))
                .thenExecuteAfter(TestFetchCommand.WORK / 2, () -> pc.setPowered(false))
                .thenExecuteAfter(TestFetchCommand.WORK * 3, () -> helper.assertFalse(TestFetchCommand.fetched(id),
                        "switched off half way, it never does its work"))
                .thenSucceed();
    }

    /** A zone halted and booted again comes up as it was left, though it goes by another number. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void zone_keepsItsSystemWhileItIsHalted(final GameTestHelper helper) {
        final PersonalComputerBlockEntity machine = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(MACHINE, SOLARIX);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    act(helper, machine, Zones.Verb.CREATE);
                    act(helper, machine, Zones.Verb.INSTALL);
                    act(helper, machine, Zones.Verb.BOOT);
                    helper.assertTrue(inside(machine, zone -> zone.console().setChosenHostname("storefront")),
                            "the zone is given a name of its own");
                    act(helper, machine, Zones.Verb.HALT);
                })
                .thenIdle(40)
                .thenExecute(() -> act(helper, machine, Zones.Verb.BOOT))
                .thenIdle(40)
                .thenExecute(() -> {
                    final String name = inside(machine, zone -> zone.console().chosenHostname());
                    helper.assertTrue(name.equals("storefront"), "and keeps it; got " + name);
                })
                .thenSucceed();
    }

    /** A line of a higher class only keeps a computer from starting, and one burnt by it in an older save is whole. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void computer_isNeverBurntByALineTooHigh(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(MACHINE);
        final EnergyStore store = (EnergyStore) pc.energyPort();
        store.meetWrongClass(WrongClass.BURNS, JsEnergy.MEDIUM, helper.getLevel().getGameTime());
        helper.assertFalse(store.damaged(), "nothing of it burns");
        final CompoundTag saved = new CompoundTag();
        store.save(saved, helper.getLevel().registryAccess());
        saved.getCompound("Energy").putBoolean("damaged", true);
        store.load(saved, helper.getLevel().registryAccess());
        helper.assertFalse(store.damaged(), "and one saved burnt comes back whole");
        helper.succeed();
    }

    /** In an outage the battery carries the computer that runs, whatever has room beside it. */
    @GameTest(template = ARENA, timeoutTicks = 300, batch = TestComputerEnergy.BATCH)
    public static void ups_feedsTheRunningComputerBeforeAnEmptyOne(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final PersonalComputerBlockEntity running = world.placeRunningPersonalComputer(EAST_OF_IT);
        TestComputerLoad.full(helper, running);
        helper.setBlock(UPS, ComputingModule.STANDARD_UPS.get());
        if (!(helper.getBlockEntity(UPS) instanceof UpsBlockEntity ups)) {
            throw new IllegalStateException("no UPS at " + UPS.toShortString());
        }
        final IEnergyPort line = ups.energyPort(Direction.SOUTH);
        final AtomicBoolean feeding = new AtomicBoolean(true);
        helper.onEachTick(() -> {
            if (feeding.get()) {
                TestComputerEnergy.feed(line);
            }
        });
        helper.startSequence()
                .thenExecuteAfter(SETTLE, running::togglePower)
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(running.isRunning(), "fed, the computer runs");
                    ups.setCharge(UpsRating.POWERGUARD_800.batteryJoules());
                    feeding.set(false);
                })
                .thenWaitUntil(() -> helper.assertTrue(ups.reading().onBattery(), "the UPS goes to its battery"))
                // Just placed, its store is empty: it asks for all the UPS puts in.
                .thenExecute(() -> world.placeRunningPersonalComputer(WEST_OF_IT))
                .thenExecuteAfter(80, () -> helper.assertTrue(running.isRunning() && !running.stoppedSuddenly(),
                        "the battery carries the one that runs on"))
                .thenSucceed();
    }

    /** Cancelled while a finished item waits for room, the printer hands the item over: it was paid for. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void printer3d_cancelledWithItsOutputFullGivesTheFinishedItem(final GameTestHelper helper) {
        final Printer3DBlockEntity printer = printer(helper, Printer3DBlockEntity.OUTPUT_FULL, 3);
        for (int slot = 0; slot < Printer3DBlockEntity.OUTPUT_SLOTS; slot++) {
            printer.output().setStackInSlot(slot, new ItemStack(Items.DIRT, 64));
        }
        printer.cancelCurrent();
        helper.assertTrue(printer.jobs().isEmpty(), "the rest of the job is dropped");
        helper.assertItemEntityPresent(Items.DIAMOND, MACHINE, 2.0);
        helper.succeed();
    }

    /** Cancelled while it prints, the printer ends the job with the item already paid, and pays no more. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void printer3d_cancelledWhilePrintingEndsWithTheItemPaid(final GameTestHelper helper) {
        final Printer3DBlockEntity printer = printer(helper, Printer3DBlockEntity.PRINTING, 3);
        printer.cancelCurrent();
        helper.assertTrue(printer.jobs().size() == 1 && printer.jobs().getFirst().copies() == 1,
                "the item it is at is the job's last; got " + printer.jobs());
        helper.assertTrue(printer.phase() == Printer3DBlockEntity.PRINTING, "and it goes on printing it");
        helper.succeed();
    }

    /** Broken in the middle of an item, the printer gives that item back: it was paid as it started. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void printer3d_brokenWhilePrintingGivesTheItemPaid(final GameTestHelper helper) {
        printer(helper, Printer3DBlockEntity.PRINTING, 3);
        helper.setBlock(MACHINE, Blocks.AIR);
        helper.assertItemEntityPresent(Items.DIAMOND, MACHINE, 2.0);
        helper.succeed();
    }

    /** The tower copies the disc it was asked to copy, whatever is in its tray by the time it has read it. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void tower_copiesTheDiscItStartedWith(final GameTestHelper helper) {
        helper.setBlock(MACHINE, MediaDevices.LEGACY_EXTENDED_CD_DRIVE.get().defaultBlockState());
        helper.setBlock(MACHINE.above(), MediaDevices.LEGACY_EXTENDED_CD_DRIVE.get().defaultBlockState()
                .setValue(ExtendedCdDriveBlock.HALF, DoubleBlockHalf.UPPER));
        if (!(helper.getBlockEntity(MACHINE) instanceof ExtendedCdDriveBlockEntity tower)) {
            throw new IllegalStateException("no Extended CD Drive at " + MACHINE.toShortString());
        }
        tower.readTray().setStackInSlot(0, disc("the first"));
        tower.writeTrays().setStackInSlot(0, new ItemStack(ComputingModule.CD_RW.get()));
        tower.copy();
        helper.assertTrue(tower.work() == ExtendedCdDriveBlockEntity.Work.READING, "it starts; " + tower.problem());
        tower.readTray().setStackInSlot(0, disc("another"));
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(tower.work() == ExtendedCdDriveBlockEntity.Work.IDLE,
                        "it finishes"))
                .thenExecute(() -> {
                    final String copied = DiskFilesystem.read(tower.writeTrays().getStackInSlot(0), FILE).orElse("");
                    helper.assertTrue(copied.equals("the first"), "the disc it weighed is the one it wrote; got \""
                            + copied + "\"");
                })
                .thenSucceed();
    }

    /**
     * A pipeline whose bench stage was waiting on a machine when the world was saved makes that stage once: the craft
     * that comes back for it is the stage, not one more beside it.
     */
    @GameTest(template = ARENA, timeoutTicks = 900)
    public static void pipeline_makesItsBenchStageOnceAfterAReload(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
        final CraftingRig rig = CraftingRig.direct(world, net.cc(), TestMachines.KILN.get());
        final ProcessingPattern stone = CraftingRig.pattern(Items.COBBLESTONE, Items.STONE, 600);
        final CompoundTag[] snapshot = new CompoundTag[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.seed(Items.COBBLESTONE, 32);
                    rig.hold(stone);
                    final TestMachineBlockEntity kiln = rig.machine();
                    helper.assertTrue(kiln != null, "the kiln stands");
                    kiln.setTicksPerItem(20);
                })
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(net.mainframe().submitNetworkMultiStage(
                        new MultiStagePattern(List.of(MultiStagePattern.Stage.bench(
                                CraftingFixtures.stoneButtonPattern()))), 4, "test") != null,
                        "the pipeline is taken"))
                .thenExecuteAfter(30, () -> {
                    snapshot[0] = net.mainframe().saveWithoutMetadata(helper.getLevel().registryAccess());
                    helper.assertTrue(waitsOnAMachine(snapshot[0]), "its craft is saved waiting on the kiln: "
                            + snapshot[0].getList("ActiveOperations", Tag.TAG_COMPOUND));
                    world.blockEntity(MAINFRAME, MainframeBlockEntity.class).setRemoved();
                    world.setBlock(MAINFRAME, Blocks.AIR);
                })
                .thenExecuteAfter(4, () -> {
                    world.setBlock(MAINFRAME, ComputingModule.MAINFRAME.get());
                    world.blockEntity(MAINFRAME, MainframeBlockEntity.class).loadWithComponents(snapshot[0],
                            helper.getLevel().registryAccess());
                })
                // Its boot, the wait before a craft is planned again, and room for a second making to show.
                .thenExecuteAfter(500, () -> {
                    final long buttons = net.storage(helper.getLevel()).count(StorageKey.of(Items.STONE_BUTTON));
                    final long left = net.storage(helper.getLevel()).count(StorageKey.of(Items.COBBLESTONE));
                    helper.assertTrue(buttons == 4L, "four buttons were asked for and four are made; got " + buttons);
                    helper.assertTrue(left == 28L, "from four cobblestone; left " + left);
                })
                .thenSucceed();
    }

    /** What a technician pays for an old part is less than any technician sells one of its era for. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void technician_paysLessForAnOldPartThanItIsSoldFor(final GameTestHelper helper) {
        for (int level = 1; level <= 5; level++) {
            helper.assertTrue(ComputerTrades.buysOldFor(level) < ComputerTrades.price(level, 1.0),
                    "a part of level " + level + " is bought for " + ComputerTrades.buysOldFor(level) + " and sold for "
                            + ComputerTrades.price(level, 1.0));
        }
        helper.succeed();
    }

    /* The node the network member standing at {@code at} goes by. */
    private static NodeUuid memberNode(final ServerLevel level, final BlockPos at) {
        return NetworkMembers.at(level, at).orElseThrow(() -> new IllegalStateException("no network member at "
                + at.toShortString())).node();
    }

    private static CompoundTag saved(final ServerLevel level, final BlockPos at) {
        final BlockEntity there = level.getBlockEntity(at);
        if (there == null) {
            throw new IllegalStateException("nothing to save at " + at.toShortString());
        }
        return there.saveWithoutMetadata(level.registryAccess());
    }

    /* Sets {@code state} down at {@code at} with what {@code kept} holds of it, as what carries or copies blocks do. */
    private static void setDown(final ServerLevel level, final BlockPos at, final BlockState state,
                                final CompoundTag kept) {
        level.setBlock(at, state, Block.UPDATE_ALL);
        final BlockEntity there = level.getBlockEntity(at);
        if (there == null) {
            throw new IllegalStateException("nothing stands at " + at.toShortString());
        }
        there.loadWithComponents(kept, level.registryAccess());
    }

    /* A Cluster Management Computer with a Standard Network Anchor Card, switched on and worked by somebody. */
    private static void anchored(final GameTestHelper helper) {
        helper.setBlock(MACHINE, ComputingModule.CLUSTER_MANAGEMENT_COMPUTER.get());
        if (!(helper.getBlockEntity(MACHINE) instanceof ClusterManagementComputerBlockEntity computer)) {
            throw new IllegalStateException("no Cluster Management Computer at " + MACHINE.toShortString());
        }
        final ItemStackHandler hardware = computer.getHardware();
        hardware.setStackInSlot(ClusterManagementComputerBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get()));
        hardware.setStackInSlot(ClusterManagementComputerBlockEntity.CPU_SLOT,
                new ItemStack(HardwareItems.CPU_INTEGRA_CENTRO_C7_4790K.get()));
        hardware.setStackInSlot(ClusterManagementComputerBlockEntity.RAM_SLOTS_START,
                new ItemStack(ComputingModule.RAM_DDR3_8192.get()));
        hardware.setStackInSlot(ClusterManagementComputerBlockEntity.PSU_SLOT,
                new ItemStack(ComputingModule.PSU_650G.get()));
        hardware.setStackInSlot(ClusterManagementComputerBlockEntity.PCIE_SLOTS_START,
                new ItemStack(ComputingModule.NETWORK_ANCHOR_CARD_STANDARD.get()));
        MachineOperators.note(computer, UUID.randomUUID());
        computer.togglePower();
    }

    /* A 3D printer at {@code phase} of the first of {@code copies} diamonds, as one loaded there is. */
    private static Printer3DBlockEntity printer(final GameTestHelper helper, final int phase, final int copies) {
        helper.setBlock(MACHINE, ComputingModule.RATTAN_LAB_X1.get());
        if (!(helper.getBlockEntity(MACHINE) instanceof Printer3DBlockEntity printer)) {
            throw new IllegalStateException("no 3D printer at " + MACHINE.toShortString());
        }
        helper.assertTrue(printer.submit(Items.DIAMOND, copies, helper.absolutePos(MAINFRAME), "wallet") != null,
                "the job goes into the queue");
        final CompoundTag saved = printer.saveWithoutMetadata(helper.getLevel().registryAccess());
        saved.putInt("Phase", phase);
        printer.loadWithComponents(saved, helper.getLevel().registryAccess());
        helper.assertTrue(printer.phase() == phase, "it is at the phase it was saved at");
        return printer;
    }

    /* A CD-RW with one file, holding {@code words}. */
    private static ItemStack disc(final String words) {
        final ItemStack disc = new ItemStack(ComputingModule.CD_RW.get());
        DiskFilesystem.write(disc, FILE, FileType.TXT, words, Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
        return disc;
    }

    /* Whether a craft in the save {@code mainframe} had a step of it running on a machine. */
    private static boolean waitsOnAMachine(final CompoundTag mainframe) {
        final ListTag operations = mainframe.getList("ActiveOperations", Tag.TAG_COMPOUND);
        for (int i = 0; i < operations.size(); i++) {
            if (!operations.getCompound(i).getList("MachineSteps", Tag.TAG_COMPOUND).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static void act(final GameTestHelper helper, final PersonalComputerBlockEntity machine,
                            final Zones.Verb verb) {
        final VirtualHosts.Result done = Zones.act(machine, verb, ZONE, 0, -1);
        helper.assertTrue(done.ok(), verb + " " + ZONE + ": " + done.message().english());
    }

    /* Asks {@code question} of the zone, as the machine it is. */
    private static <T> T inside(final PersonalComputerBlockEntity machine, final Function<IOsHost, T> question) {
        final GuestKey key = GuestKey.zone(Zones.find(Zones.of(machine), ZONE).number());
        final IOsHost guest = GuestHosts.of(machine, key, machine.nodeUuid());
        return guest.asItself(() -> question.apply(guest));
    }

    private static ResourceLocation system(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }
}
